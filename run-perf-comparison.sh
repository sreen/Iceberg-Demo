#!/bin/bash
# Performance Comparison Script: JAR vs Native Image
# Tests startup time, memory usage, and file sizes

set -e

echo "============================================"
echo "Performance Comparison: JAR vs Native Image"
echo "============================================"
echo ""

# Ensure GraalVM is configured
GRAALVM_HOME="/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home"
if [ -d "$GRAALVM_HOME" ]; then
    export JAVA_HOME="$GRAALVM_HOME"
    export PATH="$JAVA_HOME/bin:$PATH"
fi

# Test module (using rewrite-data-files as example)
MODULE="rewrite-data-files"
JAR_PATH="iceberg-core-${MODULE}/target/iceberg-core-${MODULE}-1.0.0.jar"
NATIVE_PATH="iceberg-${MODULE}"

# Check if JAR exists
if [ ! -f "$JAR_PATH" ]; then
    echo "❌ JAR not found. Building..."
    mvn clean package -DskipTests -q
fi

# Check if native image exists, build if not
if [ ! -f "$NATIVE_PATH" ]; then
    echo "📦 Native image not found. Building..."
    echo ""
    native-image \
        -jar "$JAR_PATH" \
        -H:Name="iceberg-${MODULE}" \
        -H:ReflectionConfigurationFiles=native-image-configs/reflect-config.json \
        --no-fallback \
        -H:IncludeResources=".*" \
        --initialize-at-build-time \
        > /dev/null 2>&1
    
    if [ ! -f "$NATIVE_PATH" ]; then
        echo "❌ Failed to build native image"
        exit 1
    fi
    echo "✓ Native image built"
    echo ""
fi

echo "📊 Running Performance Tests..."
echo ""

# Test parameters
TEST_TABLE="demo.test"
WARMUP_RUNS=2
TEST_RUNS=5

echo "Test Configuration:"
echo "  Module: ${MODULE}"
echo "  Table: ${TEST_TABLE}"
echo "  Warmup runs: ${WARMUP_RUNS}"
echo "  Test runs: ${TEST_RUNS}"
echo ""

# Get file sizes
echo "=== File Sizes ==="
JAR_SIZE=$(ls -lh "$JAR_PATH" | awk '{print $5}')
JAR_SIZE_BYTES=$(stat -f%z "$JAR_PATH" 2>/dev/null || stat -c%s "$JAR_PATH" 2>/dev/null)
JAR_SIZE_MB=$(awk "BEGIN {printf \"%.2f\", $JAR_SIZE_BYTES / 1024 / 1024}")

NATIVE_SIZE=$(ls -lh "$NATIVE_PATH" | awk '{print $5}')
NATIVE_SIZE_BYTES=$(stat -f%z "$NATIVE_PATH" 2>/dev/null || stat -c%s "$NATIVE_PATH" 2>/dev/null)
NATIVE_SIZE_MB=$(awk "BEGIN {printf \"%.2f\", $NATIVE_SIZE_BYTES / 1024 / 1024}")

echo "JAR: ${JAR_SIZE} (${JAR_SIZE_MB} MB)"
echo "Native Image: ${NATIVE_SIZE} (${NATIVE_SIZE_MB} MB)"
echo ""

# Measure startup times
echo "=== Startup Time Comparison ==="
JAR_CMD="java -jar \"$JAR_PATH\" \"$TEST_TABLE\""
NATIVE_CMD="\"$NATIVE_PATH\" \"$TEST_TABLE\""

echo "Testing JAR (Java)..."
# Warmup
for i in $(seq 1 $WARMUP_RUNS); do
    eval "$JAR_CMD" > /dev/null 2>&1 || true
done

# Measure JAR times
JAR_TIMES_FILE="/tmp/jar_times_$$.txt"
> "$JAR_TIMES_FILE"
for i in $(seq 1 $TEST_RUNS); do
    /usr/bin/time -p sh -c "java -jar \"$JAR_PATH\" \"$TEST_TABLE\" > /dev/null 2>&1" 2>&1 | grep "^real" | awk '{print $2}' >> "$JAR_TIMES_FILE" || echo "0.0" >> "$JAR_TIMES_FILE"
done
# Calculate statistics from times (already in seconds)
JAR_TIME=$(awk '{sum+=$1; count++} END {if(count>0) printf "%.3f", sum/count; else print "0.000"}' "$JAR_TIMES_FILE")
JAR_MIN=$(awk 'BEGIN{min=999} {if($1<min && $1>0) min=$1} END {if(min==999) print "0.000"; else printf "%.3f", min}' "$JAR_TIMES_FILE")
JAR_MAX=$(awk 'BEGIN{max=0} {if($1>max) max=$1} END {printf "%.3f", max}' "$JAR_TIMES_FILE")
rm -f "$JAR_TIMES_FILE"

echo "  Average: ${JAR_TIME}s"
echo "  Min: ${JAR_MIN}s, Max: ${JAR_MAX}s"
echo ""

echo "Testing Native Image..."
# Warmup
for i in $(seq 1 $WARMUP_RUNS); do
    eval "$NATIVE_CMD" > /dev/null 2>&1 || true
done

# Measure Native times
NATIVE_TIMES_FILE="/tmp/native_times_$$.txt"
> "$NATIVE_TIMES_FILE"
for i in $(seq 1 $TEST_RUNS); do
    /usr/bin/time -p sh -c "\"$NATIVE_PATH\" \"$TEST_TABLE\" > /dev/null 2>&1" 2>&1 | grep "^real" | awk '{print $2}' >> "$NATIVE_TIMES_FILE" || echo "0.0" >> "$NATIVE_TIMES_FILE"
done
# Calculate statistics from times (already in seconds)
NATIVE_TIME=$(awk '{sum+=$1; count++} END {if(count>0) printf "%.3f", sum/count; else print "0.000"}' "$NATIVE_TIMES_FILE")
NATIVE_MIN=$(awk 'BEGIN{min=999} {if($1<min && $1>0) min=$1} END {if(min==999) print "0.000"; else printf "%.3f", min}' "$NATIVE_TIMES_FILE")
NATIVE_MAX=$(awk 'BEGIN{max=0} {if($1>max) max=$1} END {printf "%.3f", max}' "$NATIVE_TIMES_FILE")
rm -f "$NATIVE_TIMES_FILE"

echo "  Average: ${NATIVE_TIME}s"
echo "  Min: ${NATIVE_MIN}s, Max: ${NATIVE_MAX}s"
echo ""

SPEEDUP=$(awk "BEGIN {if($NATIVE_TIME > 0) printf \"%.2f\", $JAR_TIME / $NATIVE_TIME; else print \"N/A\"}")
echo "Speedup: ${SPEEDUP}x faster (Native vs JAR)"
echo ""

# Measure memory usage
echo "=== Memory Usage Comparison ==="
echo "Measuring memory for JAR (Java)..."
JAR_MEM_FILE="/tmp/jar_mem_$$.txt"
> "$JAR_MEM_FILE"
for i in $(seq 1 3); do
    /usr/bin/time -l java -jar "$JAR_PATH" "$TEST_TABLE" > /dev/null 2>&1 2>&1 | grep "maximum resident set size" | awk '{print $1}' >> "$JAR_MEM_FILE" || echo "0" >> "$JAR_MEM_FILE"
done
JAR_MEM_BYTES=$(awk 'BEGIN{max=0} {if($1>max && $1>0) max=$1} END {print max}' "$JAR_MEM_FILE")
if [ -z "$JAR_MEM_BYTES" ] || [ "$JAR_MEM_BYTES" = "0" ]; then
    JAR_MEM="N/A"
else
    JAR_MEM=$(awk -v bytes="$JAR_MEM_BYTES" 'BEGIN {printf "%.1f", bytes / 1024 / 1024}')
fi
rm -f "$JAR_MEM_FILE"
echo "  Peak memory: ${JAR_MEM} MB"
echo ""

echo "Measuring memory for Native Image..."
NATIVE_MEM_FILE="/tmp/native_mem_$$.txt"
> "$NATIVE_MEM_FILE"
for i in $(seq 1 3); do
    /usr/bin/time -l "$NATIVE_PATH" "$TEST_TABLE" > /dev/null 2>&1 2>&1 | grep "maximum resident set size" | awk '{print $1}' >> "$NATIVE_MEM_FILE" || echo "0" >> "$NATIVE_MEM_FILE"
done
NATIVE_MEM_BYTES=$(awk 'BEGIN{max=0} {if($1>max && $1>0) max=$1} END {print max}' "$NATIVE_MEM_FILE")
if [ -z "$NATIVE_MEM_BYTES" ] || [ "$NATIVE_MEM_BYTES" = "0" ]; then
    NATIVE_MEM="N/A"
else
    NATIVE_MEM=$(awk -v bytes="$NATIVE_MEM_BYTES" 'BEGIN {printf "%.1f", bytes / 1024 / 1024}')
fi
rm -f "$NATIVE_MEM_FILE"
echo "  Peak memory: ${NATIVE_MEM} MB"
echo ""

# Calculate memory savings if both are available
if [ "$JAR_MEM" != "N/A" ] && [ "$NATIVE_MEM" != "N/A" ]; then
    MEM_SAVINGS=$(awk "BEGIN {printf \"%.1f\", (($JAR_MEM - $NATIVE_MEM) / $JAR_MEM) * 100}")
    echo "Memory savings: ${MEM_SAVINGS}% (Native vs JAR)"
else
    MEM_SAVINGS="N/A"
fi
echo ""

# Calculate file size ratio
FILE_SIZE_RATIO=$(awk "BEGIN {if($JAR_SIZE_MB > 0) printf \"%.1f\", $NATIVE_SIZE_MB / $JAR_SIZE_MB; else print \"N/A\"}")

# Generate results summary
echo "============================================"
echo "Performance Summary"
echo "============================================"
echo ""
echo "| Metric | JAR | Native Image | Improvement |"
echo "|--------|-----|--------------|-------------|"
echo "| **Startup Time** | ${JAR_TIME}s | ${NATIVE_TIME}s | ${SPEEDUP}x faster |"
echo "| **Memory Usage** | ${JAR_MEM} MB | ${NATIVE_MEM} MB | ${MEM_SAVINGS}% less |"
echo "| **File Size** | ${JAR_SIZE_MB} MB | ${NATIVE_SIZE_MB} MB | ${FILE_SIZE_RATIO}x larger |"
echo ""

# Save results to file
RESULTS_FILE="PERFORMANCE_RESULTS_$(date +%Y%m%d_%H%M%S).md"
cat > "$RESULTS_FILE" << EOF
# Performance Comparison Results
Generated: $(date)

## Test Configuration
- Module: ${MODULE}
- Test table: ${TEST_TABLE}
- Warmup runs: ${WARMUP_RUNS}
- Test runs: ${TEST_RUNS}
- GraalVM version: $(java -version 2>&1 | head -1)

## Results

### Startup Time
- **JAR**: ${JAR_TIME}s (average of ${TEST_RUNS} runs, min: ${JAR_MIN}s, max: ${JAR_MAX}s)
- **Native Image**: ${NATIVE_TIME}s (average of ${TEST_RUNS} runs, min: ${NATIVE_MIN}s, max: ${NATIVE_MAX}s)
- **Speedup**: ${SPEEDUP}x faster

### Memory Usage
- **JAR**: ${JAR_MEM} MB (peak)
- **Native Image**: ${NATIVE_MEM} MB (peak)
- **Savings**: ${MEM_SAVINGS}% less memory

### File Size
- **JAR**: ${JAR_SIZE_MB} MB
- **Native Image**: ${NATIVE_SIZE_MB} MB
- **Ratio**: ${FILE_SIZE_RATIO}x larger

## Summary

Native Image provides:
- ✅ ${SPEEDUP}x faster startup
- ✅ ${MEM_SAVINGS}% less memory usage
- ⚠️  ${FILE_SIZE_RATIO}x larger file size (but self-contained)
EOF

echo "✅ Results saved to: ${RESULTS_FILE}"
echo ""
