package org.example.common;

import org.apache.iceberg.catalog.Catalog;
import org.apache.iceberg.catalog.TableIdentifier;
import org.apache.iceberg.inmemory.InMemoryCatalog;
import org.apache.iceberg.Table;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for configuring and loading Iceberg catalogs and tables.
 * Uses InMemoryCatalog (no Hadoop dependencies required).
 */
public class CatalogUtil {
    private static final Logger logger = LoggerFactory.getLogger(CatalogUtil.class);
    
    private final Catalog catalog;
    
    /**
     * Creates a CatalogUtil with in-memory catalog.
     */
    public CatalogUtil() {
        this.catalog = createCatalog();
    }
    
    /**
     * Creates a CatalogUtil (warehousePath parameter ignored for in-memory catalog).
     * 
     * @param warehousePath Path parameter (ignored for in-memory catalog, kept for API compatibility)
     */
    public CatalogUtil(String warehousePath) {
        logger.info("Using InMemoryCatalog (warehousePath '{}' ignored)", warehousePath);
        this.catalog = createCatalog();
    }
    
    /**
     * Creates and configures an InMemoryCatalog instance.
     * 
     * @return Configured Catalog instance
     */
    private Catalog createCatalog() {
        logger.info("Creating InMemoryCatalog");
        
        Map<String, String> properties = new HashMap<>();
        InMemoryCatalog catalog = new InMemoryCatalog();
        catalog.initialize("inmemory", properties);
        
        return catalog;
    }
    
    /**
     * Loads a table from the catalog.
     * 
     * @param identifier Table identifier in format "database.table" or just "table"
     * @return Table instance
     */
    public Table loadTable(String identifier) {
        logger.info("Loading table: {}", identifier);
        
        TableIdentifier tableId = parseIdentifier(identifier);
        Table table = catalog.loadTable(tableId);
        
        logger.info("Successfully loaded table: {}", identifier);
        return table;
    }
    
    /**
     * Parses a table identifier string into a TableIdentifier.
     * Supports both "database.table" and "table" formats.
     * 
     * @param identifier Table identifier string
     * @return TableIdentifier instance
     */
    private TableIdentifier parseIdentifier(String identifier) {
        String[] parts = identifier.split("\\.");
        if (parts.length == 1) {
            return TableIdentifier.of(parts[0]);
        } else if (parts.length == 2) {
            return TableIdentifier.of(parts[0], parts[1]);
        } else {
            throw new IllegalArgumentException(
                "Invalid table identifier format: " + identifier + 
                ". Expected format: 'table' or 'database.table'");
        }
    }
    
    /**
     * Gets the catalog instance.
     * 
     * @return Catalog instance
     */
    public Catalog getCatalog() {
        return catalog;
    }
    
    /**
     * Gets the warehouse path (returns null for in-memory catalog).
     * 
     * @return Warehouse path (null for in-memory)
     */
    public String getWarehousePath() {
        return null; // In-memory catalog doesn't use a warehouse path
    }
    
    /**
     * Closes the catalog and releases resources.
     */
    public void close() {
        // InMemoryCatalog doesn't require explicit closing
    }
}

