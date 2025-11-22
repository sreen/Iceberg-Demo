package org.example.expire_snapshots;

import org.example.common.CatalogUtil;
import org.example.common.DemoTableBootstrap;
import org.example.common.TableStatsPrinter;
import org.apache.iceberg.Table;
import org.apache.iceberg.ExpireSnapshots;
import org.apache.iceberg.Snapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Main class for demonstrating snapshot expiration using Iceberg's ExpireSnapshots API.
 * 
 * This demo shows how to:
 * - List existing snapshots
 * - Expire snapshots older than a specified cutoff time
 * - Clean up old metadata files
 * 
 * Time travel vs retention:
 * - Snapshots enable time travel queries (querying data at a specific point in time)
 * - However, keeping all snapshots forever increases storage costs
 * - ExpireSnapshots removes old snapshots while preserving recent ones
 * - You can configure retention based on your time travel requirements
 * 
 * How snapshot expiration helps:
 * - Removes old snapshot metadata files
 * - Removes data files that are no longer referenced by any snapshot
 * - Reduces storage costs
 * - Keeps the table metadata clean and efficient
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    
    private static final String DEFAULT_TABLE = "demo.sample_table";
    private static final String DEFAULT_WAREHOUSE = "/tmp/iceberg-warehouse";
    private static final long DEFAULT_RETENTION_DAYS = 1;
    
    public static void main(String[] args) {
        String tableIdentifier = args.length > 0 ? args[0] : DEFAULT_TABLE;
        String warehousePath = args.length > 1 ? args[1] : DEFAULT_WAREHOUSE;
        long retentionDays = args.length > 2 ? Long.parseLong(args[2]) : DEFAULT_RETENTION_DAYS;
        
        logger.info("Starting snapshot expiration demo");
        logger.info("Table: {}", tableIdentifier);
        logger.info("Warehouse: {}", warehousePath);
        logger.info("Retention period: {} days", retentionDays);
        
        CatalogUtil catalogUtil = null;
        try {
            catalogUtil = new CatalogUtil(warehousePath);
            
            // Ensure table exists with sample data
            Table table = DemoTableBootstrap.ensureTableExists(
                catalogUtil.getCatalog(), tableIdentifier);
            
            // Print before stats
            TableStatsPrinter.printSectionHeader("BEFORE EXPIRATION");
            TableStatsPrinter.printSnapshotStats(table);
            
            Iterable<Snapshot> snapshotsIter = table.snapshots();
            int snapshotCount = 0;
            for (Snapshot snapshot : snapshotsIter) {
                snapshotCount++;
            }
            logger.info("Total snapshots before expiration: {}", snapshotCount);
            
            if (snapshotCount == 0) {
                logger.info("No snapshots to expire");
                return;
            }
            
            // Print snapshot details
            logger.info("Snapshot details:");
            for (Snapshot snapshot : table.snapshots()) {
                logger.info("  Snapshot ID: {}, Timestamp: {} ({})", 
                    snapshot.snapshotId(),
                    snapshot.timestampMillis(),
                    Instant.ofEpochMilli(snapshot.timestampMillis()));
            }
            
            // Calculate expiration cutoff time
            long cutoffTimestamp = Instant.now()
                .minus(retentionDays, ChronoUnit.DAYS)
                .toEpochMilli();
            
            logger.info("Expiring snapshots older than: {} ({})", 
                cutoffTimestamp, Instant.ofEpochMilli(cutoffTimestamp));
            
            // Perform expiration
            logger.info("Starting snapshot expiration...");
            ExpireSnapshots expireSnapshots = table.expireSnapshots();
            expireSnapshots.expireOlderThan(cutoffTimestamp);
            
            // Optionally, keep the last N snapshots regardless of age
            // expireSnapshots.retainLast(10);
            
            expireSnapshots.commit();
            
            // Refresh table to get updated snapshot list
            table.refresh();
            
            // Print after stats
            TableStatsPrinter.printSectionHeader("AFTER EXPIRATION");
            TableStatsPrinter.printSnapshotStats(table);
            
            int remainingSnapshotCount = 0;
            for (Snapshot snapshot : table.snapshots()) {
                remainingSnapshotCount++;
            }
            logger.info("Total snapshots after expiration: {}", remainingSnapshotCount);
            logger.info("Expired {} snapshot(s)", snapshotCount - remainingSnapshotCount);
            
            logger.info("Snapshot expiration completed successfully");
            
        } catch (Exception e) {
            logger.error("Error during snapshot expiration", e);
            System.exit(1);
        } finally {
            if (catalogUtil != null) {
                catalogUtil.close();
            }
        }
    }
}

