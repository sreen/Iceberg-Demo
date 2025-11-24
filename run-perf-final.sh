#!/bin/bash
# Performance comparison using date timestamps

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
JAR_SUM=0
for i in {1..5}; do
    START=$(date +%s.%N)
    java -jar "$JAR_PATH" "$TEST_TABLE" > /dev/null 2>&1
    END=$(date +%s.%N)
    DURATION=$(echo "$END - $START" | bc)
    echo "  Run $i: ${DURATION}s"
    JAR_SUM=$(echo "$JAR_SUM + $DURATION" | bc)
done
JAR_AVG=$(echo "scale=3; $JAR_SUM / 5" | bc)

echo ""
echo "Native Image times:"
NATIVE_SUM=0
for i in {1..5}; do
    START=$(date +%s.%N)
    "$NATIVE_PATH" "$TEST_TABLE" > /dev/null 2>&1
    END=$(date +%s.%N)
    DURATION=$(echo "$END - $START" | bc)
    echo "  Run $i: ${DURATION}s"
    NATIVE_SUM=$(echo "$NATIVE_SUM + $DURATION" | bc)
done
NATIVE_AVG=$(echo "scale=3; $NATIVE_SUM / 5" | bc)

SPEEDUP=$(echo "scale=2; $JAR_AVG / $NATIVE_AVG" | bc)

echo ""
echo "=== Results ==="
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
