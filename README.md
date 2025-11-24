# Iceberg Core Maintenance Demo

A multi-module Maven project demonstrating **core Apache Iceberg maintenance operations** using only the core Java APIs (no Spark, no Flink, no heavy dependencies).

This project is designed to be **GraalVM native-image friendly** by avoiding unnecessary dependencies and keeping the codebase minimal.

## Project Structure

```
iceberg-core-maint-demo/
├── iceberg-core-common/              # Shared utilities
│   ├── CatalogUtil                   # Catalog configuration and table loading
│   ├── TableStatsPrinter             # Statistics printing utilities
│   └── DemoTableBootstrap            # Demo table creation and sample data
├── iceberg-core-rewrite-data-files/  # Data file compaction demo
├── iceberg-core-rewrite-manifests/   # Manifest compaction demo
├── iceberg-core-expire-snapshots/    # Snapshot expiration demo
└── iceberg-core-remove-orphan-files/ # Orphan file removal demo
```

## Prerequisites

- **Java 25** or higher (GraalVM 25.0.1+8.1 recommended for native image builds)
- **Maven 3.6+**
- **Apache Iceberg 1.5.1** (managed via Maven)
- **GraalVM Native Image** (optional, for building native executables)

## Building the Project

Build all modules:

```bash
mvn clean package
```

This will create executable JARs in each module's `target/` directory.

## Module Descriptions

### 1. iceberg-core-common

Shared utilities used by all other modules:

- **CatalogUtil**: Configures and manages Iceberg catalogs (InMemoryCatalog - no Hadoop required)
- **TableStatsPrinter**: Prints table statistics (file counts, sizes, snapshots, manifests)
- **DemoTableBootstrap**: Creates demo tables with sample data for testing

### 2. iceberg-core-rewrite-data-files

Demonstrates **data file compaction** to combine small files into larger, more efficient files.

**Why compact small files?**
- Too many small files create excessive metadata entries
- Poor scan efficiency (many small I/O operations)
- Increased planning overhead
- Higher storage overhead from file headers

**Usage:**

```bash
# With defaults (table: demo.sample_table, warehouse: /tmp/iceberg-warehouse)
java -jar iceberg-core-rewrite-data-files/target/iceberg-core-rewrite-data-files.jar

# With custom arguments
java -jar iceberg-core-rewrite-data-files/target/iceberg-core-rewrite-data-files.jar \
    demo.sample_table \
    /tmp/iceberg-warehouse \
    134217728 \
    10485760
```

**Arguments:**
1. Table identifier (default: `demo.sample_table`)
2. Warehouse path (default: `/tmp/iceberg-warehouse`)
3. Target file size in bytes (default: 128 MB)
4. Small file threshold in bytes (default: 10 MB)

### 3. iceberg-core-rewrite-manifests

Demonstrates **manifest file compaction** to combine small manifests into larger ones.

**What are manifests?**
- Manifests are metadata files that list data files and their properties
- Each snapshot references one or more manifest files
- Too many small manifests can slow down query planning

**Usage:**

```bash
# With defaults
java -jar iceberg-core-rewrite-manifests/target/iceberg-core-rewrite-manifests.jar

# With custom arguments
java -jar iceberg-core-rewrite-manifests/target/iceberg-core-rewrite-manifests.jar \
    demo.sample_table \
    /tmp/iceberg-warehouse
```

**Arguments:**
1. Table identifier (default: `demo.sample_table`)
2. Warehouse path (default: `/tmp/iceberg-warehouse`)

### 4. iceberg-core-expire-snapshots

Demonstrates **snapshot expiration** to remove old snapshots and clean up metadata.

**Time travel vs retention:**
- Snapshots enable time travel queries (querying data at a specific point in time)
- However, keeping all snapshots forever increases storage costs
- ExpireSnapshots removes old snapshots while preserving recent ones

**Usage:**

```bash
# With defaults (retention: 1 day)
java -jar iceberg-core-expire-snapshots/target/iceberg-core-expire-snapshots.jar

# With custom arguments
java -jar iceberg-core-expire-snapshots/target/iceberg-core-expire-snapshots.jar \
    demo.sample_table \
    /tmp/iceberg-warehouse \
    7
```

**Arguments:**
1. Table identifier (default: `demo.sample_table`)
2. Warehouse path (default: `/tmp/iceberg-warehouse`)
3. Retention period in days (default: 1)

### 5. iceberg-core-remove-orphan-files

Demonstrates **orphan file removal** to clean up files not referenced by any snapshot.

**What are orphan files?**
- Files in the warehouse directory that are not referenced by any snapshot
- Often created by aborted writes, engine failures, or inconsistencies
- Consume storage space but aren't used

**Usage:**

```bash
# With defaults (remove files older than 24 hours)
java -jar iceberg-core-remove-orphan-files/target/iceberg-core-remove-orphan-files.jar

# With custom arguments
java -jar iceberg-core-remove-orphan-files/target/iceberg-core-remove-orphan-files.jar \
    demo.sample_table \
    /tmp/iceberg-warehouse \
    1609459200000
```

**Arguments:**
1. Table identifier (default: `demo.sample_table`)
2. Warehouse path (default: `/tmp/iceberg-warehouse`)
3. Older than timestamp in milliseconds (default: 24 hours ago)

## Example Workflow

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Run data file rewrite:**
   ```bash
   java -jar iceberg-core-rewrite-data-files/target/iceberg-core-rewrite-data-files.jar
   ```

3. **Run manifest rewrite:**
   ```bash
   java -jar iceberg-core-rewrite-manifests/target/iceberg-core-rewrite-manifests.jar
   ```

4. **Expire old snapshots:**
   ```bash
   java -jar iceberg-core-expire-snapshots/target/iceberg-core-expire-snapshots.jar demo.sample_table /tmp/iceberg-warehouse 7
   ```

5. **Remove orphan files:**
   ```bash
   java -jar iceberg-core-remove-orphan-files/target/iceberg-core-remove-orphan-files.jar
   ```

## GraalVM Native Image Compatibility

This project is designed to be compatible with **GraalVM native-image** compilation:

- ✅ **No Spark dependencies** - Uses only core Iceberg APIs
- ✅ **No Flink dependencies** - Pure Java implementation
- ✅ **No Hadoop dependencies** - Uses InMemoryCatalog (pure Java)
- ✅ **Minimal dependencies** - Only essential Iceberg and logging libraries

### Setting Up GraalVM

1. **Install GraalVM** (if not already installed):
   ```bash
   brew install --cask graalvm-jdk25
   ```

2. **Configure GraalVM for this project**:
   ```bash
   source setup-graalvm.sh
   ```
   
   Or manually:
   ```bash
   export JAVA_HOME="/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home"
   export PATH="$JAVA_HOME/bin:$PATH"
   ```

3. **Install Native Image component**:
   ```bash
   gu install native-image
   ```

### Building Native Images

Use the provided script to build all native images:

```bash
./build-native-images.sh
```

Or build individually:

```bash
# Build native image for a module (example)
native-image -jar iceberg-core-rewrite-data-files/target/iceberg-core-rewrite-data-files.jar \
    -H:Name=rewrite-data-files \
    -H:ReflectionConfigurationFiles=native-image-configs/reflect-config.json \
    --no-fallback
```

**Note:** The project includes reflection configuration in `native-image-configs/reflect-config.json` for Iceberg classes.

## Dependencies

- **Apache Iceberg 1.5.1** (api, core, common only - **no Hadoop dependencies**)
- **SLF4J 2.0.9** (logging API)
- **Logback 1.4.14** (logging implementation)

## Configuration

The project uses an **InMemoryCatalog** which requires no Hadoop dependencies. This makes it perfect for:
- GraalVM native-image compilation
- Minimal dependency footprint
- Pure Java implementations

Note: The warehouse path parameter is accepted for API compatibility but is ignored since InMemoryCatalog is in-memory only.

## License

This is a demo project for educational purposes. Apache Iceberg is licensed under the Apache License 2.0.

## Contributing

This is a demonstration project. For production use, consider:
- Adding proper error handling and retries
- Implementing more sophisticated rewrite strategies
- Adding configuration files (instead of hardcoded defaults)
- Adding unit tests
- Adding integration with scheduling systems (e.g., cron, Airflow)

## References

- [Apache Iceberg Documentation](https://iceberg.apache.org/)
- [Iceberg Java API](https://iceberg.apache.org/javadoc/latest/)
- [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/)

