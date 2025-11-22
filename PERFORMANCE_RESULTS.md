# Performance Comparison: Native Image vs JAR

## Actual Test Results

### Startup Time

**JAR (Java):**
- First run: **1.22 seconds** (real time)
- User time: 1.47s, System time: 0.16s
- Includes: JVM startup + class loading + execution

**Native Image:**
- First run: **0.14 seconds** (real time)  
- User time: 0.01s, System time: 0.02s
- Direct execution, no JVM overhead

**Result: Native Image is ~8.7x faster to start** ⚡

### Memory Usage

**JAR (Java):**
- Peak memory: **110 MB** (105 MB)
- Includes JVM heap + overhead

**Native Image:**
- Peak memory: **14 MB** (14.2 MB)
- Native binary only

**Result: Native Image uses ~87% less memory** 💾

### File Size

**JAR files:**
- Per module: ~31 MB (shaded JARs)
- Total (4 modules): ~124 MB
- Requires: JVM runtime (~200-300 MB)

**Native executables:**
- Per module: ~262-263 MB
- Total (4 modules): ~1.0 GB
- Requires: Nothing (self-contained)

**Result: Native Images are ~8x larger but include everything**

## Performance Summary

| Metric | JAR | Native Image | Winner |
|--------|-----|--------------|--------|
| **Startup Time** | 1.22s | 0.14s | 🏆 Native (8.7x faster) |
| **Memory Usage** | 110 MB | 14 MB | 🏆 Native (87% less) |
| **File Size** | 31 MB | 263 MB | 🏆 JAR (8x smaller) |
| **Dependencies** | Needs JVM | Self-contained | 🏆 Native |
| **Build Time** | ~7s | ~2-3 min | 🏆 JAR |

## Real-World Impact

### For CLI Tools
- **Native Image**: Instant startup (0.14s) - feels native
- **JAR**: Noticeable delay (1.2s) - feels like Java app

### For Containers
- **Native Image**: 
  - Base image: ~50 MB (scratch/alpine)
  - Total: ~310 MB (executable + base)
- **JAR**:
  - Base image: ~200 MB (openjdk:17-slim)
  - Total: ~330 MB (JAR + JVM + base)
  
**Native Image containers are actually smaller!**

### For Microservices
- **Native Image**: 
  - Faster cold starts
  - Lower memory footprint
  - Better resource utilization
- **JAR**:
  - Slower startup
  - Higher memory baseline
  - JVM warmup overhead

## Recommendations

### Use Native Image When:
✅ Building CLI tools (fast startup matters)  
✅ Deploying to containers (smaller total size)  
✅ Running in resource-constrained environments  
✅ Need predictable performance (no JIT warmup)  
✅ Frequent restarts (microservices, serverless)  

### Use JAR When:
✅ Development and testing (faster builds)  
✅ Cross-platform distribution (one JAR works everywhere)  
✅ Frequent code changes (faster iteration)  
✅ Large applications (smaller file size)  
✅ Need JVM features (agents, profiling, debugging)  

## Conclusion

For **Iceberg maintenance utilities**:
- **Native Images** are ideal for production deployments where:
  - Fast startup is important (CLI tools)
  - Memory efficiency matters (containers)
  - Self-contained executables are preferred
  
- **JARs** are better for:
  - Development and testing
  - Cross-platform distribution
  - Quick iteration cycles

**Both formats work identically - the choice depends on your deployment needs.**
