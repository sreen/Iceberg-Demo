package org.example.common;

import org.apache.iceberg.Schema;
import org.apache.iceberg.Table;
import org.apache.iceberg.catalog.Catalog;
import org.apache.iceberg.catalog.Namespace;
import org.apache.iceberg.catalog.SupportsNamespaces;
import org.apache.iceberg.catalog.TableIdentifier;
import org.apache.iceberg.types.Types;
import org.apache.iceberg.PartitionSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for bootstrapping a demo table with sample data.
 * Creates a table if it doesn't exist and writes a few small files for demonstration.
 */
public class DemoTableBootstrap {
    private static final Logger logger = LoggerFactory.getLogger(DemoTableBootstrap.class);
    
    private static final Schema DEMO_SCHEMA = new Schema(
        Types.NestedField.required(1, "id", Types.LongType.get()),
        Types.NestedField.optional(2, "category", Types.StringType.get()),
        Types.NestedField.optional(3, "ts", Types.TimestampType.withZone()),
        Types.NestedField.optional(4, "value", Types.DoubleType.get())
    );
    
    /**
     * Ensures a demo table exists, creating it if necessary.
     * If the table is empty, writes some sample data files.
     * 
     * @param catalog Catalog instance
     * @param identifier Table identifier
     * @return Table instance
     */
    public static Table ensureTableExists(Catalog catalog, String identifier) {
        TableIdentifier tableId = parseIdentifier(identifier);
        Table table;
        
        try {
            // Try to load the table
            table = catalog.loadTable(tableId);
            logger.info("Table {} already exists", identifier);
        } catch (Exception e) {
            // Table doesn't exist, create it
            logger.info("Table {} does not exist, creating it", identifier);
            
            // Ensure namespace exists (required for InMemoryCatalog)
            if (tableId.namespace() != null && tableId.namespace().levels().length > 0) {
                if (catalog instanceof SupportsNamespaces) {
                    try {
                        ((SupportsNamespaces) catalog).createNamespace(tableId.namespace());
                        logger.debug("Created namespace: {}", tableId.namespace());
                    } catch (Exception nsException) {
                        // Namespace might already exist, ignore
                        logger.debug("Namespace {} may already exist", tableId.namespace());
                    }
                }
            }
            
            PartitionSpec spec = PartitionSpec.unpartitioned();
            Map<String, String> properties = new HashMap<>();
            
            table = catalog.createTable(tableId, DEMO_SCHEMA, spec, properties);
            logger.info("Created table: {}", identifier);
        }
        
        // Write sample data if table is empty
        if (table.currentSnapshot() == null) {
            logger.info("Table is empty, writing sample data files...");
            SampleDataWriter.writeSampleData(table, 5, 100);
        }
        
        return table;
    }
    
    /**
     * Parses a table identifier string into a TableIdentifier.
     * 
     * @param identifier Table identifier string
     * @return TableIdentifier instance
     */
    private static TableIdentifier parseIdentifier(String identifier) {
        String[] parts = identifier.split("\\.");
        if (parts.length == 1) {
            return TableIdentifier.of(parts[0]);
        } else if (parts.length == 2) {
            return TableIdentifier.of(parts[0], parts[1]);
        } else {
            throw new IllegalArgumentException(
                "Invalid table identifier format: " + identifier);
        }
    }
    
    /**
     * Gets the demo schema.
     * 
     * @return Schema instance
     */
    public static Schema getDemoSchema() {
        return DEMO_SCHEMA;
    }
}

