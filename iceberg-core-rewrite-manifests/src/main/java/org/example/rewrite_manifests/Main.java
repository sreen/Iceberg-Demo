package org.example.rewrite_manifests;

import org.example.common.CatalogUtil;
import org.example.common.DemoTableBootstrap;
import org.example.common.TableStatsPrinter;
import org.apache.iceberg.Table;
import org.apache.iceberg.RewriteManifests;
import org.apache.iceberg.io.CloseableIterable;
import org.apache.iceberg.ManifestFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Main class for demonstrating manifest file compaction using Iceberg's RewriteManifests API.
 * 
 * This demo shows how to:
 * - Identify manifest files that should be compacted
 * - Use RewriteManifests to combine small manifests into larger ones
 * - Improve planning performance by reducing manifest count
 * 
 * What are manifests?
 * - Manifests are metadata files that list data files and their properties
 * - Each snapshot references one or more manifest files
 * - Too many small manifests can slow down query planning
 * - Manifest rewrites combine multiple manifests into fewer, larger ones
 * 
 * How too many manifests affect planning performance:
 * - Each manifest must be read during query planning
 * - More manifests = more I/O operations
 * - More manifests = more memory usage during planning
 * - Larger manifests are more efficient to read and process
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    
    private static final String DEFAULT_TABLE = "demo.sample_table";
    private static final String DEFAULT_WAREHOUSE = "/tmp/iceberg-warehouse";
    
    public static void main(String[] args) {
        String tableIdentifier = args.length > 0 ? args[0] : DEFAULT_TABLE;
        String warehousePath = args.length > 1 ? args[1] : DEFAULT_WAREHOUSE;
        
        logger.info("Starting manifest rewrite demo");
        logger.info("Table: {}", tableIdentifier);
        logger.info("Warehouse: {}", warehousePath);
        
        CatalogUtil catalogUtil = null;
        try {
            catalogUtil = new CatalogUtil(warehousePath);
            
            // Ensure table exists with sample data
            Table table = DemoTableBootstrap.ensureTableExists(
                catalogUtil.getCatalog(), tableIdentifier);
            
            // Print before stats
            TableStatsPrinter.printSectionHeader("BEFORE MANIFEST REWRITE");
            TableStatsPrinter.printManifestStats(table);
            
            if (table.currentSnapshot() == null) {
                logger.info("Table has no snapshots, nothing to rewrite");
                return;
            }
            
            // Get current manifests
            List<ManifestFile> currentManifests = table.currentSnapshot().dataManifests(table.io());
            
            logger.info("Current number of data manifests: {}", currentManifests.size());
            
            if (currentManifests.size() <= 1) {
                logger.info("Only {} manifest(s) found. No rewrite needed.", currentManifests.size());
                return;
            }
            
            // Perform manifest rewrite
            logger.info("Starting manifest rewrite operation...");
            RewriteManifests rewriteManifests = table.rewriteManifests();
            
            // RewriteManifests will automatically combine manifests
            // In a real scenario, you might want to specify which manifests to combine
            // For this demo, we'll rewrite all manifests
            rewriteManifests.commit();
            
            // Refresh table to get updated snapshot
            table.refresh();
            
            // Print after stats
            TableStatsPrinter.printSectionHeader("AFTER MANIFEST REWRITE");
            TableStatsPrinter.printManifestStats(table);
            
            logger.info("Manifest rewrite completed successfully");
            
        } catch (Exception e) {
            logger.error("Error during manifest rewrite", e);
            System.exit(1);
        } finally {
            if (catalogUtil != null) {
                catalogUtil.close();
            }
        }
    }
}

