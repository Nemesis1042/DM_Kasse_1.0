package com.dobelmuehle.kasse.dao;

import com.dobelmuehle.kasse.database.DatabaseManager;
import com.dobelmuehle.kasse.model.SaleItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for SaleItem operations
 */
public class SaleItemDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(SaleItemDAO.class);
    private final DatabaseManager databaseManager;
    
    public SaleItemDAO() {
        this.databaseManager = DatabaseManager.getInstance();
    }
    
    /**
     * Create a new sale item (used within transaction)
     */
    public SaleItem create(SaleItem saleItem, Connection connection) throws SQLException {
        String sql = """
            INSERT INTO sale_items (sale_id, product_id, product_name, quantity, 
                                  unit_price, total_price, tax_rate)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, saleItem.getSaleId());
            stmt.setLong(2, saleItem.getProductId());
            stmt.setString(3, saleItem.getProductName());
            stmt.setInt(4, saleItem.getQuantity());
            stmt.setBigDecimal(5, saleItem.getUnitPrice());
            stmt.setBigDecimal(6, saleItem.getTotalPrice());
            stmt.setBigDecimal(7, saleItem.getTaxRate());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating sale item failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    saleItem.setId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Creating sale item failed, no ID obtained.");
                }
            }
            
            logger.debug("Created sale item: {} x {}", saleItem.getQuantity(), saleItem.getProductName());
            return saleItem;
        }
    }
    
    /**
     * Create a new sale item (standalone)
     */
    public SaleItem create(SaleItem saleItem) throws SQLException {
        return create(saleItem, databaseManager.getConnection());
    }
    
    /**
     * Find all sale items for a specific sale
     */
    public List<SaleItem> findBySaleId(Long saleId) throws SQLException {
        String sql = "SELECT * FROM sale_items WHERE sale_id = ? ORDER BY id";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, saleId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<SaleItem> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(mapResultSetToSaleItem(rs));
                }
                return items;
            }
        }
    }
    
    /**
     * Find sale items by product ID (for reporting)
     */
    public List<SaleItem> findByProductId(Long productId) throws SQLException {
        String sql = "SELECT * FROM sale_items WHERE product_id = ? ORDER BY id DESC";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, productId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<SaleItem> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(mapResultSetToSaleItem(rs));
                }
                return items;
            }
        }
    }
    
    /**
     * Get top selling products (by quantity)
     */
    public List<ProductSalesInfo> getTopSellingProducts(int limit) throws SQLException {
        String sql = """
            SELECT product_id, product_name, 
                   SUM(quantity) as total_quantity,
                   COUNT(*) as sale_count,
                   SUM(total_price) as total_revenue
            FROM sale_items 
            GROUP BY product_id, product_name 
            ORDER BY total_quantity DESC 
            LIMIT ?
        """;
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<ProductSalesInfo> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(new ProductSalesInfo(
                        rs.getLong("product_id"),
                        rs.getString("product_name"),
                        rs.getInt("total_quantity"),
                        rs.getInt("sale_count"),
                        rs.getBigDecimal("total_revenue")
                    ));
                }
                return products;
            }
        }
    }
    
    /**
     * Get product sales summary for a date range
     */
    public List<ProductSalesInfo> getProductSalesSummary(java.time.LocalDateTime startDate, 
                                                        java.time.LocalDateTime endDate) throws SQLException {
        String sql = """
            SELECT si.product_id, si.product_name, 
                   SUM(si.quantity) as total_quantity,
                   COUNT(DISTINCT si.sale_id) as sale_count,
                   SUM(si.total_price) as total_revenue
            FROM sale_items si
            JOIN sales s ON si.sale_id = s.id
            WHERE s.created_at BETWEEN ? AND ?
            GROUP BY si.product_id, si.product_name 
            ORDER BY total_quantity DESC
        """;
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<ProductSalesInfo> products = new ArrayList<>();
                while (rs.next()) {
                    products.add(new ProductSalesInfo(
                        rs.getLong("product_id"),
                        rs.getString("product_name"),
                        rs.getInt("total_quantity"),
                        rs.getInt("sale_count"),
                        rs.getBigDecimal("total_revenue")
                    ));
                }
                return products;
            }
        }
    }
    
    /**
     * Update sale item quantity and recalculate totals
     */
    public SaleItem updateQuantity(Long saleItemId, int newQuantity) throws SQLException {
        // First get the current sale item
        SaleItem saleItem = findById(saleItemId);
        if (saleItem == null) {
            throw new SQLException("Sale item not found: " + saleItemId);
        }
        
        // Update quantity and recalculate
        saleItem.setQuantity(newQuantity);
        saleItem.calculateTotalPrice();
        
        String sql = "UPDATE sale_items SET quantity = ?, total_price = ? WHERE id = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, saleItem.getQuantity());
            stmt.setBigDecimal(2, saleItem.getTotalPrice());
            stmt.setLong(3, saleItemId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Updating sale item failed, no rows affected.");
            }
            
            logger.debug("Updated sale item quantity: {} -> {}", saleItemId, newQuantity);
            return saleItem;
        }
    }
    
    /**
     * Delete sale item
     */
    public void delete(Long saleItemId) throws SQLException {
        String sql = "DELETE FROM sale_items WHERE id = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, saleItemId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Deleting sale item failed, no rows affected.");
            }
            
            logger.debug("Deleted sale item: {}", saleItemId);
        }
    }
    
    /**
     * Find sale item by ID
     */
    private SaleItem findById(Long id) throws SQLException {
        String sql = "SELECT * FROM sale_items WHERE id = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSaleItem(rs);
                }
            }
        }
        
        return null;
    }
    
    /**
     * Map ResultSet to SaleItem object
     */
    private SaleItem mapResultSetToSaleItem(ResultSet rs) throws SQLException {
        return new SaleItem(
            rs.getLong("id"),
            rs.getLong("sale_id"),
            rs.getLong("product_id"),
            rs.getString("product_name"),
            rs.getInt("quantity"),
            rs.getBigDecimal("unit_price"),
            rs.getBigDecimal("total_price"),
            rs.getBigDecimal("tax_rate")
        );
    }
    
    /**
     * Product sales information data class
     */
    public static class ProductSalesInfo {
        private final Long productId;
        private final String productName;
        private final int totalQuantity;
        private final int saleCount;
        private final java.math.BigDecimal totalRevenue;
        
        public ProductSalesInfo(Long productId, String productName, int totalQuantity, 
                              int saleCount, java.math.BigDecimal totalRevenue) {
            this.productId = productId;
            this.productName = productName;
            this.totalQuantity = totalQuantity;
            this.saleCount = saleCount;
            this.totalRevenue = totalRevenue;
        }
        
        public Long getProductId() { return productId; }
        public String getProductName() { return productName; }
        public int getTotalQuantity() { return totalQuantity; }
        public int getSaleCount() { return saleCount; }
        public java.math.BigDecimal getTotalRevenue() { return totalRevenue; }
        
        @Override
        public String toString() {
            return "ProductSalesInfo{" +
                    "productName='" + productName + '\'' +
                    ", totalQuantity=" + totalQuantity +
                    ", saleCount=" + saleCount +
                    ", totalRevenue=" + totalRevenue +
                    '}';
        }
    }
}
