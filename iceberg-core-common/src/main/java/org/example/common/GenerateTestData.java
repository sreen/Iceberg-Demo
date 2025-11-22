package org.example.common;

import org.apache.iceberg.Table;
import org.apache.iceberg.catalog.Catalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Standalone utility to generate test data for Iceberg maintenance demos.
 * 
 * Usage:
 *   java -cp ... org.example.common.GenerateTestData <table-identifier> [num-files] [records-per-file] [num-snapshots]
 * 
 * Examples:
 *   Generate 5 files with 100 records each:
 *     GenerateTestData demo.sample_table 5 100
 *   
 *   Generate 10 snapshots with 50 records each:
 *     GenerateTestData demo.sample_table 1 50 10
 */
public class GenerateTestData {
    private static final Logger logger = LoggerFactory.getLogger(GenerateTestData.class);
    
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: GenerateTestData <table-identifier> [num-files] [records-per-file] [num-snapshots]");
            System.err.println("Example: GenerateTestData demo.sample_table 5 100");
            System.exit(1);
        }
        
        String tableIdentifier = args[0];
        int numFiles = args.length > 1 ? Integer.parseInt(args[1]) : 5;
        int recordsPerFile = args.length > 2 ? Integer.parseInt(args[2]) : 100;
        int numSnapshots = args.length > 3 ? Integer.parseInt(args[3]) : 0;
        
        logger.info("Generating test data for table: {}", tableIdentifier);
        logger.info("Files: {}, Records per file: {}, Snapshots: {}", numFiles, recordsPerFile, numSnapshots);
        
        CatalogUtil catalogUtil = null;
        try {
            catalogUtil = new CatalogUtil();
            
            // Ensure table exists
            Table table = DemoTableBootstrap.ensureTableExists(
                catalogUtil.getCatalog(), tableIdentifier);
            
            // Write sample data files
            if (numSnapshots > 0) {
                // Create multiple snapshots
                SampleDataWriter.createMultipleSnapshots(table, numSnapshots, recordsPerFile);
            } else {
                // Create files in a single snapshot
                SampleDataWriter.writeSampleData(table, numFiles, recordsPerFile);
            }
            
            // Print statistics
            TableStatsPrinter.printStats(table);
            
            logger.info("Test data generation completed successfully");
            
        } catch (Exception e) {
            logger.error("Error generating test data", e);
            System.exit(1);
        } finally {
            if (catalogUtil != null) {
                catalogUtil.close();
            }
        }
    }
}

