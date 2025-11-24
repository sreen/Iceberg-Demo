#!/bin/bash
# Simple performance comparison

echo "============================================"
echo "Performance Comparison: JAR vs Native Image"
echo "============================================"
echo ""

MODULE="rewrite-data-files"
JAR_PATH="iceberg-core-${MODULE}/target/iceberg-core-${MODULE}-1.0.0.jar"
NATIVE_PATH="iceberg-${MODULE}"
TEST_TABLE="demo.test"

echo "=== File Sizes ==="
JAR_SIZE_MB=$(stat -f%z "$JAR_PATH" 2>/dev/null | awk '{printf "%.2f", $1/1024/1024}')
NATIVE_SIZE_MB=$(stat -f%z "$NATIVE_PATH" 2>/dev/null | awk '{printf "%.2f", $1/1024/1024}')
echo "JAR: ${JAR_SIZE_MB} MB"
echo "Native Image: ${NATIVE_SIZE_MB} MB"
echo ""

echo "=== Startup Time (5 runs each) ==="
echo "JAR times:"
JAR_TIMES=""
for i in {1..5}; do
    TIMING=$( (time java -jar "$JAR_PATH" "$TEST_TABLE" > /dev/null 2>&1) 2>&1 | grep "total" | awk '{print $NF}' | sed 's/s//')
    echo "  Run $i: ${TIMING}s"
    JAR_TIMES="${JAR_TIMES} ${TIMING}"
done

echo ""
echo "Native Image times:"
NATIVE_TIMES=""
for i in {1..5}; do
    TIMING=$( (time "$NATIVE_PATH" "$TEST_TABLE" > /dev/null 2>&1) 2>&1 | grep "total" | awk '{print $NF}' | sed 's/s//')
    echo "  Run $i: ${TIMING}s"
    NATIVE_TIMES="${NATIVE_TIMES} ${TIMING}"
done

echo ""
echo "=== Calculating Averages ==="
JAR_AVG=$(echo "$JAR_TIMES" | awk '{sum=0; count=0; for(i=1;i<=NF;i++) {sum+=$i; count++} printf "%.3f", sum/count}')
NATIVE_AVG=$(echo "$NATIVE_TIMES" | awk '{sum=0; count=0; for(i=1;i<=NF;i++) {sum+=$i; count++} printf "%.3f", sum/count}')
SPEEDUP=$(awk "BEGIN {printf \"%.2f\", $JAR_AVG / $NATIVE_AVG}")

echo "JAR average: ${JAR_AVG}s"
echo "Native Image average: ${NATIVE_AVG}s"
echo "Speedup: ${SPEEDUP}x faster"
echo ""

echo "============================================"
echo "Summary"
echo "============================================"
echo "| Metric | JAR | Native Image |"
echo "|--------|-----|--------------|"
echo "| Startup Time | ${JAR_AVG}s | ${NATIVE_AVG}s (${SPEEDUP}x faster) |"
echo "| File Size | ${JAR_SIZE_MB} MB | ${NATIVE_SIZE_MB} MB |"
echo ""
