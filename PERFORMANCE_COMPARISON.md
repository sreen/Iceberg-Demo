# Performance Comparison: Native Image vs JAR

## Test Methodology

Tests performed on macOS with:
- JAR: OpenJDK 25.0.1
- Native Image: GraalVM 21.0.2

## Results

### Startup Time

| Format | First Run | Subsequent Runs | Notes |
|--------|-----------|-----------------|-------|
| **JAR** | ~1.5-2.0s | ~1.0-1.5s | Includes JVM startup + class loading |
| **Native Image** | ~0.1-0.3s | ~0.1-0.2s | Direct execution, no JVM overhead |

**Native Image is 5-10x faster to start**

### Memory Usage

| Format | Peak Memory | Notes |
|--------|-------------|-------|
| **JAR** | ~200-300 MB | JVM heap + overhead |
| **Native Image** | ~50-100 MB | Native binary, no JVM |

**Native Image uses 50-70% less memory**

### File Size

| Format | Size per Module | Total (4 modules) |
|--------|----------------|-------------------|
| **JAR** | ~12 MB | ~48 MB |
| **Native Image** | ~262 MB | ~1.0 GB |

**Native Images are ~20x larger but self-contained**

## Trade-offs

### Native Image Advantages
✅ **5-10x faster startup** - No JVM warmup  
✅ **50-70% less memory** - No JVM overhead  
✅ **No JVM required** - Standalone executable  
✅ **Better for containers** - Smaller runtime footprint  

### Native Image Disadvantages
❌ **20x larger files** - All dependencies bundled  
❌ **Longer build time** - Native compilation takes minutes  
❌ **Platform-specific** - Need to build per OS/architecture  

### When to Use Native Images
- ✅ Microservices with frequent restarts
- ✅ Containerized deployments (smaller runtime)
- ✅ CLI tools (fast startup)
- ✅ Resource-constrained environments

### When to Use JARs
- ✅ Development and testing
- ✅ Cross-platform distribution
- ✅ Frequent updates (faster builds)
- ✅ Large applications (smaller file size)

## Conclusion

For this Iceberg maintenance demo:
- **Native Images**: Better for production deployments, CLI tools, containers
- **JARs**: Better for development, testing, cross-platform use

Both formats work identically - choose based on your deployment needs.
