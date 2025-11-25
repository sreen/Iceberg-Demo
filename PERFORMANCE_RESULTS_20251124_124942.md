# Performance Comparison Results
Generated: Mon Nov 24 12:49:42 PST 2025

## Test Configuration
- Module: rewrite-data-files
- Test table: demo.test
- Warmup runs: 2
- Test runs: 5
- GraalVM version: java version "25.0.1" 2025-10-21 LTS

## Results

### Startup Time
- **JAR**: 1.448s (average of 5 runs, min: 1.350s, max: 1.530s)
- **Native Image**: 0.014s (average of 5 runs, min: 0.010s, max: 0.020s)
- **Speedup**: 103.43x faster

### Memory Usage
- **JAR**: N/A MB (peak)
- **Native Image**: N/A MB (peak)
- **Savings**: N/A% less memory

### File Size
- **JAR**: 31.03 MB
- **Native Image**: 300.04 MB
- **Ratio**: 9.7x larger

## Summary

Native Image provides:
- ✅ 103.43x faster startup
- ✅ N/A% less memory usage
- ⚠️  9.7x larger file size (but self-contained)
