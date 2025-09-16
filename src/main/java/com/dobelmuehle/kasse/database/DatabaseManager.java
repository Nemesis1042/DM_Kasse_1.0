package com.dobelmuehle.kasse.database;

import com.dobelmuehle.kasse.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * SQLite database manager with automatic schema initialization and migration
 */
public class DatabaseManager {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static final int CURRENT_SCHEMA_VERSION = 2;
    
    private static DatabaseManager instance;
    private Connection connection;
    private String databasePath;
    
    private DatabaseManager() {
    }
    
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    /**
     * Initialize database connection and schema
     */
    public void initialize() throws SQLException, IOException {
        this.databasePath = AppConfig.getInstance().getDatabasePath();
        
        // Ensure database directory exists
        Path dbPath = Paths.get(databasePath);
        Files.createDirectories(dbPath.getParent());
        
        // Connect to database
        String jdbcUrl = "jdbc:sqlite:" + databasePath;
        connection = DriverManager.getConnection(jdbcUrl);
        
        // Enable foreign keys
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        
        logger.info("Connected to SQLite database: {}", databasePath);
        
        // Initialize or migrate schema
        initializeSchema();
    }
    
    /**
     * Initialize database schema if not exists, or migrate if needed
     */
    private void initializeSchema() throws SQLException {
        int currentVersion = getDatabaseVersion();
        
        if (currentVersion == 0) {
            logger.info("Creating initial database schema");
            createInitialSchema();
            setDatabaseVersion(CURRENT_SCHEMA_VERSION);
        } else if (currentVersion < CURRENT_SCHEMA_VERSION) {
            logger.info("Migrating database from version {} to {}", currentVersion, CURRENT_SCHEMA_VERSION);
            migrateSchema(currentVersion, CURRENT_SCHEMA_VERSION);
        } else {
            logger.info("Database schema is up to date (version {})", currentVersion);
        }
    }
    
    /**
     * Create initial database schema
     */
    private void createInitialSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            
            // Products table
            stmt.execute("""
                CREATE TABLE products (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    description TEXT,
                    price DECIMAL(10,2) NOT NULL,
                    barcode TEXT UNIQUE,
                    category TEXT,
                    stock_quantity INTEGER DEFAULT 0,
                    tax_rate DECIMAL(5,4) DEFAULT 0.19,
                    active BOOLEAN DEFAULT 1,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Sales table
            stmt.execute("""
                CREATE TABLE sales (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    sale_number TEXT UNIQUE NOT NULL,
                    total_amount DECIMAL(10,2) NOT NULL,
                    tax_amount DECIMAL(10,2) NOT NULL,
                    payment_method TEXT NOT NULL,
                    payment_received DECIMAL(10,2),
                    change_given DECIMAL(10,2),
                    cashier_name TEXT,
                    notes TEXT,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Sale items table
            stmt.execute("""
                CREATE TABLE sale_items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    sale_id INTEGER NOT NULL,
                    product_id INTEGER NOT NULL,
                    product_name TEXT NOT NULL,
                    quantity INTEGER NOT NULL,
                    unit_price DECIMAL(10,2) NOT NULL,
                    total_price DECIMAL(10,2) NOT NULL,
                    tax_rate DECIMAL(5,4) NOT NULL,
                    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
                    FOREIGN KEY (product_id) REFERENCES products(id)
                )
            """);
            
            // Settings table for runtime configuration
            stmt.execute("""
                CREATE TABLE settings (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL,
                    description TEXT,
                    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Schema version table
            stmt.execute("""
                CREATE TABLE schema_version (
                    version INTEGER PRIMARY KEY,
                    applied_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);
            
            // Create indexes for better performance
            stmt.execute("CREATE INDEX idx_products_name ON products(name)");
            stmt.execute("CREATE INDEX idx_products_category ON products(category)");
            stmt.execute("CREATE INDEX idx_sales_date ON sales(created_at)");
            stmt.execute("CREATE INDEX idx_sales_number ON sales(sale_number)");
            stmt.execute("CREATE INDEX idx_sale_items_sale_id ON sale_items(sale_id)");
            
            logger.info("Initial database schema created successfully");
        }
    }
    
    /**
     * Get current database schema version
     */
    private int getDatabaseVersion() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Check if schema_version table exists
            ResultSet rs = stmt.executeQuery("""
                SELECT name FROM sqlite_master 
                WHERE type='table' AND name='schema_version'
            """);
            
            if (!rs.next()) {
                return 0; // No schema version table means version 0
            }
            
            // Get the highest version number
            rs = stmt.executeQuery("SELECT MAX(version) as version FROM schema_version");
            if (rs.next()) {
                return rs.getInt("version");
            }
            return 0;
        }
    }
    
    /**
     * Set database schema version
     */
    private void setDatabaseVersion(int version) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(
                "INSERT OR REPLACE INTO schema_version (version) VALUES (?)")) {
            stmt.setInt(1, version);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Migrate database schema
     */
    private void migrateSchema(int fromVersion, int toVersion) throws SQLException {
        logger.info("Migrating database from version {} to {}", fromVersion, toVersion);
        
        // Migration from version 1 to 2: Remove barcode/tax, add Pfand support
        if (fromVersion == 1 && toVersion >= 2) {
            migrateToVersion2();
        }
        
        setDatabaseVersion(toVersion);
        logger.info("Database migration completed successfully");
    }
    
    /**
     * Migration to version 2: Remove barcode/tax fields, add Pfand support
     */
    private void migrateToVersion2() throws SQLException {
        logger.info("Applying migration to version 2: Adding Pfand support, removing barcode/tax");
        
        try (Statement stmt = connection.createStatement()) {
            // Add new Pfand columns to products table
            stmt.execute("ALTER TABLE products ADD COLUMN pfand DECIMAL(10,2) DEFAULT 0.00");
            stmt.execute("ALTER TABLE products ADD COLUMN has_pfand BOOLEAN DEFAULT 0");
            
            // Update existing products to detect drinks and add Pfand
            stmt.execute("""
                UPDATE products 
                SET pfand = 0.25, has_pfand = 1 
                WHERE LOWER(name) LIKE '%cola%' 
                   OR LOWER(name) LIKE '%wasser%' 
                   OR LOWER(name) LIKE '%saft%' 
                   OR LOWER(name) LIKE '%bier%'
                   OR LOWER(category) = 'getränke'
            """);
            
            // Note: We cannot drop columns in SQLite easily, so we'll leave barcode and tax_rate
            // but they won't be used by the application anymore
            
            logger.info("Migration to version 2 completed: Added Pfand support");
        }
    }
    
    /**
     * Get database connection
     */
    public Connection getConnection() {
        return connection;
    }
    
    /**
     * Close database connection
     */
    public void close() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }
    
    /**
     * Execute a transaction with automatic rollback on error
     */
    public <T> T executeTransaction(TransactionCallback<T> callback) throws SQLException {
        connection.setAutoCommit(false);
        try {
            T result = callback.execute(connection);
            connection.commit();
            return result;
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
    
    /**
     * Functional interface for transaction callbacks
     */
    @FunctionalInterface
    public interface TransactionCallback<T> {
        T execute(Connection connection) throws SQLException;
    }
}
