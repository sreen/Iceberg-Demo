# Generating Test Data for Iceberg Maintenance Demos

## Overview

The demo now automatically generates sample data when creating tables. This allows you to test the maintenance operations with realistic scenarios.

## Automatic Data Generation

When you run any maintenance demo, it will automatically:
- Create the table if it doesn't exist
- Generate 5 data files with 100 records each (if table is empty)
- Each file is ~100KB (simulated size for InMemoryCatalog)

## Manual Data Generation

You can also generate test data manually using the `GenerateTestData` utility:

### Basic Usage

```bash
# Generate 5 files with 100 records each
java -cp iceberg-core-common/target/iceberg-core-common-1.0.0.jar:... \
  org.example.common.GenerateTestData demo.my_table 5 100
```

### Create Multiple Snapshots

```bash
# Create 10 snapshots with 50 records each (for testing expiration)
java -cp iceberg-core-common/target/iceberg-core-common-1.0.0.jar:... \
  org.example.common.GenerateTestData demo.my_table 1 50 10
```

## Using with Maintenance Demos

### Test Data File Compaction

```bash
# Creates table with 5 small files, then shows compaction
java -jar iceberg-core-rewrite-data-files/target/iceberg-core-rewrite-data-files-1.0.0.jar \
  demo.compact_test
```

### Test Snapshot Expiration

```bash
# Creates table with data, then expires old snapshots
java -jar iceberg-core-expire-snapshots/target/iceberg-core-expire-snapshots-1.0.0.jar \
  demo.expire_test 7
```

### Test Manifest Rewrite

```bash
# Creates table with multiple manifests, then rewrites them
java -jar iceberg-core-rewrite-manifests/target/iceberg-core-rewrite-manifests-1.0.0.jar \
  demo.manifest_test
```

## Note on InMemoryCatalog

Since we're using `InMemoryCatalog` (no Hadoop), the data files are **metadata-only entries**. This means:
- ✅ File metadata is created (paths, sizes, record counts)
- ✅ Snapshots are created properly
- ✅ Maintenance operations work correctly
- ❌ Actual Parquet files are not written (would require Hadoop)

This is sufficient for testing and demonstrating the maintenance APIs.

## Sample Data Schema

The generated data uses this schema:
- `id`: long (sequential)
- `category`: string (A, B, C, D, E)
- `ts`: timestamp (random dates within last 30 days)
- `value`: double (random 0-1000)

