# Performance Comparison Results
Generated: Mon Nov 24 12:15:48 PST 2025

## Test Configuration
- Module: rewrite-data-files
- Test table: demo.test
- Warmup runs: 2
- Test runs: 5
- GraalVM version: java version "17.0.12" 2024-07-16 LTS

## Results

### Startup Time
- **JAR**: 0.000s (average of 5 runs, min: 0.000s, max: 0.000s)
- **Native Image**: 0.000s (average of 5 runs, min: 0.000s, max: 0.000s)
- **Speedup**: N/Ax faster

### Memory Usage
- **JAR**: N/A MB (peak)
- **Native Image**: N/A MB (peak)
- **Savings**: N/A% less memory

### File Size
- **JAR**: 31.03 MB
- **Native Image**: 318.17 MB
- **Ratio**: 10.3x larger

## Summary

Native Image provides:
- ✅ N/Ax faster startup
- ✅ N/A% less memory usage
- ⚠️  10.3x larger file size (but self-contained)
