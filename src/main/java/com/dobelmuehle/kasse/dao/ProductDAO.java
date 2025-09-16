package com.dobelmuehle.kasse.dao;

import com.dobelmuehle.kasse.database.DatabaseManager;
import com.dobelmuehle.kasse.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Product operations
 */
public class ProductDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductDAO.class);
    private final DatabaseManager databaseManager;
    
    public ProductDAO() {
        this.databaseManager = DatabaseManager.getInstance();
    }
    
    /**
     * Create a new product
     */
    public Product create(Product product) throws SQLException {
        String sql = """
            INSERT INTO products (name, description, price, barcode, category, 
                                stock_quantity, tax_rate, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime now = LocalDateTime.now();
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setString(4, product.getBarcode());
            stmt.setString(5, product.getCategory());
            stmt.setInt(6, product.getStockQuantity());
            stmt.setBigDecimal(7, product.getTaxRate());
            stmt.setBoolean(8, product.isActive());
            stmt.setTimestamp(9, Timestamp.valueOf(now));
            stmt.setTimestamp(10, Timestamp.valueOf(now));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating product failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getLong(1));
                    product.setCreatedAt(now);
                    product.setUpdatedAt(now);
                } else {
                    throw new SQLException("Creating product failed, no ID obtained.");
                }
            }
            
            logger.info("Created product: {}", product.getName());
            return product;
        }
    }
    
    /**
     * Find product by ID
     */
    public Optional<Product> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduct(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find product by barcode
     */
    public Optional<Product> findByBarcode(String barcode) throws SQLException {
        String sql = "SELECT * FROM products WHERE barcode = ? AND active = 1";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setString(1, barcode);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduct(rs));
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Search products by name (case-insensitive)
     */
    public List<Product> searchByName(String searchTerm) throws SQLException {
        String sql = "SELECT * FROM products WHERE name LIKE ? AND active = 1 ORDER BY name";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setString(1, "%" + searchTerm + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
                return products;
            }
        }
    }
    
    /**
     * Find all active products
     */
    public List<Product> findAllActive() throws SQLException {
        String sql = "SELECT * FROM products WHERE active = 1 ORDER BY name";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
                return products;
            }
        }
    }
    
    /**
     * Find products by category
     */
    public List<Product> findByCategory(String category) throws SQLException {
        String sql = "SELECT * FROM products WHERE category = ? AND active = 1 ORDER BY name";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setString(1, category);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Product> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
                return products;
            }
        }
    }
    
    /**
     * Get all distinct categories
     */
    public List<String> getAllCategories() throws SQLException {
        String sql = "SELECT DISTINCT category FROM products WHERE category IS NOT NULL AND active = 1 ORDER BY category";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                List<String> categories = new ArrayList<>();
                while (rs.next()) {
                    categories.add(rs.getString("category"));
                }
                return categories;
            }
        }
    }
    
    /**
     * Update product
     */
    public Product update(Product product) throws SQLException {
        String sql = """
            UPDATE products 
            SET name = ?, description = ?, price = ?, barcode = ?, category = ?, 
                stock_quantity = ?, tax_rate = ?, active = ?, updated_at = ?
            WHERE id = ?
        """;
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            LocalDateTime now = LocalDateTime.now();
            
            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setBigDecimal(3, product.getPrice());
            stmt.setString(4, product.getBarcode());
            stmt.setString(5, product.getCategory());
            stmt.setInt(6, product.getStockQuantity());
            stmt.setBigDecimal(7, product.getTaxRate());
            stmt.setBoolean(8, product.isActive());
            stmt.setTimestamp(9, Timestamp.valueOf(now));
            stmt.setLong(10, product.getId());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating product failed, no rows affected.");
            }
            
            product.setUpdatedAt(now);
            logger.info("Updated product: {}", product.getName());
            return product;
        }
    }
    
    /**
     * Update stock quantity
     */
    public void updateStock(Long productId, int newQuantity) throws SQLException {
        String sql = "UPDATE products SET stock_quantity = ?, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, newQuantity);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, productId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating product stock failed, no rows affected.");
            }
            
            logger.debug("Updated stock for product ID {}: {}", productId, newQuantity);
        }
    }
    
    /**
     * Soft delete product (set active = false)
     */
    public void delete(Long id) throws SQLException {
        String sql = "UPDATE products SET active = 0, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, id);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Deleting product failed, no rows affected.");
            }
            
            logger.info("Deleted product ID: {}", id);
        }
    }
    
    /**
     * Count total active products
     */
    public long countActive() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE active = 1";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Map ResultSet to Product object
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setBarcode(rs.getString("barcode"));
        product.setCategory(rs.getString("category"));
        product.setStockQuantity(rs.getInt("stock_quantity"));
        product.setTaxRate(rs.getBigDecimal("tax_rate"));
        product.setActive(rs.getBoolean("active"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return product;
    }
}
