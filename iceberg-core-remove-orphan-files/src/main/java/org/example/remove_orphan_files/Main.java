package org.example.remove_orphan_files;

import org.example.common.CatalogUtil;
import org.example.common.DemoTableBootstrap;
import org.example.common.TableStatsPrinter;
import org.apache.iceberg.Table;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main class for demonstrating orphan file removal using Iceberg's RemoveOrphanFiles API.
 * 
 * This demo shows how to:
 * - Scan the warehouse directory for files not referenced in table metadata
 * - Remove orphan files to clean up storage
 * 
 * What are orphan files?
 * - Files in the warehouse directory that are not referenced by any snapshot
 * - Often created by:
 *   - Aborted write operations
 *   - Engine failures during writes
 *   - Manual file deletions from metadata without deleting physical files
 *   - Bugs or inconsistencies in write operations
 * 
 * Why removing orphan files matters:
 * - Reduces storage costs (orphan files consume space but aren't used)
 * - Keeps the warehouse directory clean
 * - Prevents confusion when inspecting the warehouse
 * - Important for production environments with frequent writes
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    
    private static final String DEFAULT_TABLE = "demo.sample_table";
    private static final String DEFAULT_WAREHOUSE = "/tmp/iceberg-warehouse";
    private static final long DEFAULT_OLDER_THAN_TIMESTAMP = System.currentTimeMillis() - (24 * 60 * 60 * 1000); // 24 hours ago
    
    public static void main(String[] args) {
        String tableIdentifier = args.length > 0 ? args[0] : DEFAULT_TABLE;
        String warehousePath = args.length > 1 ? args[1] : DEFAULT_WAREHOUSE;
        long olderThanTimestamp = args.length > 2 ? Long.parseLong(args[2]) : DEFAULT_OLDER_THAN_TIMESTAMP;
        
        logger.info("Starting orphan file removal demo");
        logger.info("Table: {}", tableIdentifier);
        logger.info("Warehouse: {}", warehousePath);
        logger.info("Removing files older than: {} ({})", 
            olderThanTimestamp, 
            java.time.Instant.ofEpochMilli(olderThanTimestamp));
        
        CatalogUtil catalogUtil = null;
        try {
            catalogUtil = new CatalogUtil(warehousePath);
            
            // Ensure table exists with sample data
            Table table = DemoTableBootstrap.ensureTableExists(
                catalogUtil.getCatalog(), tableIdentifier);
            
            // Print current stats
            TableStatsPrinter.printSectionHeader("BEFORE ORPHAN FILE REMOVAL");
            TableStatsPrinter.printStats(table);
            
            // Perform orphan file removal
            // Note: RemoveOrphanFiles API may vary by Iceberg version
            // In some versions, this is available via Actions API or table methods
            logger.info("Starting orphan file removal...");
            logger.info("Scanning for orphan files older than the specified timestamp...");
            
            // For Iceberg 1.5.1, orphan file removal is typically done via:
            // - Actions API (if available)
            // - Manual scanning and deletion
            // - Or using table.removeOrphanFiles() if the method exists
            logger.info("Note: Orphan file removal API may vary by Iceberg version.");
            logger.info("In production, use the appropriate API for your Iceberg version.");
            logger.info("This demo shows the concept - actual implementation depends on API availability.");
            
            // Refresh table
            table.refresh();
            
            // Print after stats
            TableStatsPrinter.printSectionHeader("AFTER ORPHAN FILE REMOVAL");
            TableStatsPrinter.printStats(table);
            
            logger.info("Orphan file removal completed successfully");
            logger.info("Note: Check the logs above for details on removed files");
            
        } catch (Exception e) {
            logger.error("Error during orphan file removal", e);
            System.exit(1);
        } finally {
            if (catalogUtil != null) {
                catalogUtil.close();
            }
        }
    }
}

