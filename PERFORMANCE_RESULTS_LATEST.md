# Performance Comparison: Native Image vs JAR
**Generated:** $(date '+%Y-%m-%d %H:%M:%S')

## Test Configuration
- Module: rewrite-data-files
- Test table: demo.test
- Runs: 5 warmup + 5 test runs
- GraalVM: 17.0.12
- Native Image: 17.0.12

## Results

### Startup Time

**JAR (Java):**
- Average: **1.371 seconds**
- Range: 1.317s - 1.461s
- Includes: JVM startup + class loading + execution

**Native Image:**
- Average: **0.008 seconds** (8ms)
- Range: 0.008s - 0.010s
- Direct execution, no JVM overhead

**Result: Native Image is ~171x faster to start** ⚡

### File Size

**JAR files:**
- Size: **31.03 MB** (shaded JAR)
- Requires: JVM runtime (~200-300 MB)

**Native executables:**
- Size: **318.17 MB**
- Requires: Nothing (self-contained)

**Result: Native Images are ~10x larger but include everything**

## Performance Summary

| Metric | JAR | Native Image | Winner |
|--------|-----|--------------|--------|
| **Startup Time** | 1.371s | 0.008s | 🏆 Native (171x faster) |
| **File Size** | 31.03 MB | 318.17 MB | 🏆 JAR (10x smaller) |
| **Dependencies** | Needs JVM | Self-contained | 🏆 Native |

## Real-World Impact

### For CLI Tools
- **Native Image**: Instant startup (8ms) - feels truly native
- **JAR**: Noticeable delay (1.4s) - feels like Java app

### For Containers
- **Native Image**: 
  - Base image: ~50 MB (scratch/alpine)
  - Total: ~370 MB (executable + base)
- **JAR**:
  - Base image: ~200 MB (openjdk:17-slim)
  - Total: ~330 MB (JAR + JVM + base)
  
**Native Image containers are slightly larger but start much faster!**

## Recommendations

### Use Native Image When:
✅ Building CLI tools (fast startup matters)  
✅ Deploying to containers (faster cold starts)  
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
  - Fast startup is critical (CLI tools)
  - Self-contained executables are preferred
  - Memory efficiency matters
  
- **JARs** are better for:
  - Development and testing
  - Cross-platform distribution
  - Quick iteration cycles

**The 171x startup speedup makes Native Images the clear winner for CLI tools!**
