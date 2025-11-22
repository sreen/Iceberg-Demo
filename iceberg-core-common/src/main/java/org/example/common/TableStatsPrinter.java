package org.example.common;

import org.apache.iceberg.Table;
import org.apache.iceberg.Snapshot;
import org.apache.iceberg.ManifestFiles;
import org.apache.iceberg.io.CloseableIterable;
import org.apache.iceberg.ManifestFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Utility class for printing table statistics.
 * Provides methods to display data file counts, sizes, snapshot counts, and manifest counts.
 */
public class TableStatsPrinter {
    private static final Logger logger = LoggerFactory.getLogger(TableStatsPrinter.class);
    
    /**
     * Prints comprehensive statistics about the table.
     * 
     * @param table Table instance
     */
    public static void printStats(Table table) {
        printDataFileStats(table);
        printSnapshotStats(table);
        printManifestStats(table);
    }
    
    /**
     * Prints statistics about data files.
     * 
     * @param table Table instance
     */
    public static void printDataFileStats(Table table) {
        Snapshot currentSnapshot = table.currentSnapshot();
        if (currentSnapshot == null) {
            logger.info("No current snapshot - table is empty");
            return;
        }
        
        long totalDataFiles = 0;
        long totalDataSize = 0;
        
        List<ManifestFile> manifests = currentSnapshot.dataManifests(table.io());
        for (ManifestFile manifest : manifests) {
            try (CloseableIterable<org.apache.iceberg.DataFile> dataFiles = 
                 ManifestFiles.read(manifest, table.io())) {
                for (org.apache.iceberg.DataFile dataFile : dataFiles) {
                    totalDataFiles++;
                    totalDataSize += dataFile.fileSizeInBytes();
                }
            } catch (Exception e) {
                logger.error("Error reading data files from manifest", e);
            }
        }
        
        double avgFileSizeMB = totalDataFiles > 0 ? 
            (totalDataSize / (1024.0 * 1024.0)) / totalDataFiles : 0.0;
        
        logger.info("=== Data File Statistics ===");
        logger.info("Total data files: {}", totalDataFiles);
        logger.info("Total data size: {} bytes ({} MB)", 
            totalDataSize, String.format("%.2f", totalDataSize / (1024.0 * 1024.0)));
        logger.info("Average file size: {} MB", String.format("%.2f", avgFileSizeMB));
    }
    
    /**
     * Prints statistics about snapshots.
     * 
     * @param table Table instance
     */
    public static void printSnapshotStats(Table table) {
        Iterable<Snapshot> snapshotsIter = table.snapshots();
        int snapshotCount = 0;
        for (Snapshot snapshot : snapshotsIter) {
            snapshotCount++;
        }
        
        logger.info("=== Snapshot Statistics ===");
        logger.info("Total snapshots: {}", snapshotCount);
        
        if (snapshotCount > 0) {
            Snapshot current = table.currentSnapshot();
            if (current != null) {
                logger.info("Current snapshot ID: {}", current.snapshotId());
                logger.info("Current snapshot timestamp: {}", current.timestampMillis());
            }
        }
    }
    
    /**
     * Prints statistics about manifest files.
     * 
     * @param table Table instance
     */
    public static void printManifestStats(Table table) {
        Snapshot currentSnapshot = table.currentSnapshot();
        if (currentSnapshot == null) {
            logger.info("No manifests - table is empty");
            return;
        }
        
        long dataManifestCount = 0;
        long deleteManifestCount = 0;
        
        List<ManifestFile> dataManifests = currentSnapshot.dataManifests(table.io());
        dataManifestCount = dataManifests.size();
        
        List<ManifestFile> deleteManifests = currentSnapshot.deleteManifests(table.io());
        deleteManifestCount = deleteManifests.size();
        
        logger.info("=== Manifest Statistics ===");
        logger.info("Data manifests: {}", dataManifestCount);
        logger.info("Delete manifests: {}", deleteManifestCount);
        logger.info("Total manifests: {}", dataManifestCount + deleteManifestCount);
    }
    
    /**
     * Prints a simple before/after comparison header.
     * 
     * @param label Label for the section (e.g., "BEFORE" or "AFTER")
     */
    public static void printSectionHeader(String label) {
        logger.info("");
        logger.info("========== {} ==========", label);
        logger.info("");
    }
}

