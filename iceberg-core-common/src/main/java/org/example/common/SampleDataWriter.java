package org.example.common;

import org.apache.iceberg.Table;
import org.apache.iceberg.DataFile;
import org.apache.iceberg.DataFiles;
import org.apache.iceberg.FileFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Utility class for writing sample data files to an Iceberg table.
 * Creates multiple small files to demonstrate compaction operations.
 */
public class SampleDataWriter {
    private static final Logger logger = LoggerFactory.getLogger(SampleDataWriter.class);
    
    /**
     * Creates sample data file metadata entries in the table.
     * Since we're using InMemoryCatalog without Hadoop, we create metadata-only entries
     * that simulate data files for testing maintenance operations.
     * 
     * @param table Table instance
     * @param numFiles Number of files to create (default: 5)
     * @param recordsPerFile Number of records per file (default: 100)
     */
    public static void writeSampleData(Table table, int numFiles, int recordsPerFile) {
        Random random = new Random(42); // Fixed seed for reproducibility
        
        logger.info("Creating {} data file entries with {} records each (metadata only for InMemoryCatalog)", 
            numFiles, recordsPerFile);
        
        for (int fileNum = 0; fileNum < numFiles; fileNum++) {
            // Generate a unique file path
            String fileName = String.format("data-%05d.parquet", fileNum);
            String dataPath = table.locationProvider().newDataLocation(fileName);
            
            // Simulate file size (small files for compaction demo)
            // Each record ~1KB, so 100 records = ~100KB
            long simulatedFileSize = recordsPerFile * 1024L;
            
            // Create a data file metadata entry
            DataFile dataFile = DataFiles.builder(table.spec())
                .withPath(dataPath)
                .withFileSizeInBytes(simulatedFileSize)
                .withRecordCount(recordsPerFile)
                .build();
            
            // Append the file metadata to the table
            table.newAppend().appendFile(dataFile).commit();
            
            logger.debug("Created data file entry: {} with {} records (simulated {} bytes)", 
                fileName, recordsPerFile, simulatedFileSize);
        }
        
        logger.info("Successfully created {} data file entries in table", numFiles);
    }
    
    /**
     * Creates multiple snapshots by creating data file entries in batches.
     * Useful for testing snapshot expiration.
     * 
     * @param table Table instance
     * @param numSnapshots Number of snapshots to create
     * @param recordsPerSnapshot Number of records per snapshot
     */
    public static void createMultipleSnapshots(Table table, int numSnapshots, int recordsPerSnapshot) {
        logger.info("Creating {} snapshots with {} records each (metadata only)", 
            numSnapshots, recordsPerSnapshot);
        
        Random random = new Random(42);
        long recordId = 0;
        
        for (int snapshotNum = 0; snapshotNum < numSnapshots; snapshotNum++) {
            // Generate a unique file path
            String fileName = String.format("snapshot-%05d.parquet", snapshotNum);
            String dataPath = table.locationProvider().newDataLocation(fileName);
            
            // Simulate file size
            long simulatedFileSize = recordsPerSnapshot * 1024L;
            
            // Create a data file metadata entry
            DataFile dataFile = DataFiles.builder(table.spec())
                .withPath(dataPath)
                .withFileSizeInBytes(simulatedFileSize)
                .withRecordCount(recordsPerSnapshot)
                .build();
            
            // Append the file metadata to create a new snapshot
            table.newAppend().appendFile(dataFile).commit();
            
            // Small delay to ensure different timestamps
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        logger.info("Successfully created {} snapshots", numSnapshots);
    }
}

