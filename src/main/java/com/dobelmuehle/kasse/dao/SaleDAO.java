package com.dobelmuehle.kasse.dao;

import com.dobelmuehle.kasse.database.DatabaseManager;
import com.dobelmuehle.kasse.model.Sale;
import com.dobelmuehle.kasse.model.SaleItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Sale operations
 */
public class SaleDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(SaleDAO.class);
    private final DatabaseManager databaseManager;
    private final SaleItemDAO saleItemDAO;
    
    public SaleDAO() {
        this.databaseManager = DatabaseManager.getInstance();
        this.saleItemDAO = new SaleItemDAO();
    }
    
    /**
     * Create a new sale with its items in a transaction
     */
    public Sale create(Sale sale) throws SQLException {
        return databaseManager.executeTransaction(connection -> {
            // Generate sale number if not provided
            if (sale.getSaleNumber() == null || sale.getSaleNumber().isEmpty()) {
                sale.setSaleNumber(generateSaleNumber());
            }
            
            // Insert sale record
            String saleSql = """
                INSERT INTO sales (sale_number, total_amount, tax_amount, payment_method, 
                                 payment_received, change_given, cashier_name, notes, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
            
            try (PreparedStatement stmt = connection.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS)) {
                LocalDateTime now = LocalDateTime.now();
                
                stmt.setString(1, sale.getSaleNumber());
                stmt.setBigDecimal(2, sale.getTotalAmount());
                stmt.setBigDecimal(3, sale.getTaxAmount());
                stmt.setString(4, sale.getPaymentMethod());
                stmt.setBigDecimal(5, sale.getPaymentReceived());
                stmt.setBigDecimal(6, sale.getChangeGiven());
                stmt.setString(7, sale.getCashierName());
                stmt.setString(8, sale.getNotes());
                stmt.setTimestamp(9, Timestamp.valueOf(now));
                
                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating sale failed, no rows affected.");
                }
                
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        sale.setId(generatedKeys.getLong(1));
                        sale.setCreatedAt(now);
                    } else {
                        throw new SQLException("Creating sale failed, no ID obtained.");
                    }
                }
            }
            
            // Insert sale items
            for (SaleItem item : sale.getItems()) {
                item.setSaleId(sale.getId());
                saleItemDAO.create(item, connection);
            }
            
            logger.info("Created sale: {} with {} items", sale.getSaleNumber(), sale.getItems().size());
            return sale;
        });
    }
    
    /**
     * Find sale by ID with items
     */
    public Optional<Sale> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM sales WHERE id = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    // Load sale items
                    sale.setItems(saleItemDAO.findBySaleId(id));
                    return Optional.of(sale);
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find sale by sale number
     */
    public Optional<Sale> findBySaleNumber(String saleNumber) throws SQLException {
        String sql = "SELECT * FROM sales WHERE sale_number = ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setString(1, saleNumber);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    // Load sale items
                    sale.setItems(saleItemDAO.findBySaleId(sale.getId()));
                    return Optional.of(sale);
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find sales by date range
     */
    public List<Sale> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        String sql = "SELECT * FROM sales WHERE created_at BETWEEN ? AND ? ORDER BY created_at DESC";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Sale> sales = new ArrayList<>();
                while (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    // Load sale items for each sale
                    sale.setItems(saleItemDAO.findBySaleId(sale.getId()));
                    sales.add(sale);
                }
                return sales;
            }
        }
    }
    
    /**
     * Find recent sales (last N sales)
     */
    public List<Sale> findRecent(int limit) throws SQLException {
        String sql = "SELECT * FROM sales ORDER BY created_at DESC LIMIT ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Sale> sales = new ArrayList<>();
                while (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    // Load sale items for each sale
                    sale.setItems(saleItemDAO.findBySaleId(sale.getId()));
                    sales.add(sale);
                }
                return sales;
            }
        }
    }
    
    /**
     * Find sales by payment method
     */
    public List<Sale> findByPaymentMethod(String paymentMethod) throws SQLException {
        String sql = "SELECT * FROM sales WHERE payment_method = ? ORDER BY created_at DESC";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setString(1, paymentMethod);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<Sale> sales = new ArrayList<>();
                while (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    // Load sale items for each sale
                    sale.setItems(saleItemDAO.findBySaleId(sale.getId()));
                    sales.add(sale);
                }
                return sales;
            }
        }
    }
    
    /**
     * Get sales statistics for today
     */
    public SalesStatistics getTodayStatistics() throws SQLException {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        
        String sql = """
            SELECT 
                COUNT(*) as sale_count,
                COALESCE(SUM(total_amount), 0) as total_revenue,
                COALESCE(SUM(tax_amount), 0) as total_tax,
                COALESCE(AVG(total_amount), 0) as average_sale
            FROM sales 
            WHERE created_at BETWEEN ? AND ?
        """;
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(startOfDay));
            stmt.setTimestamp(2, Timestamp.valueOf(endOfDay));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new SalesStatistics(
                        rs.getLong("sale_count"),
                        rs.getBigDecimal("total_revenue"),
                        rs.getBigDecimal("total_tax"),
                        rs.getBigDecimal("average_sale")
                    );
                }
            }
        }
        
        return new SalesStatistics(0, null, null, null);
    }
    
    /**
     * Generate unique sale number
     */
    private String generateSaleNumber() throws SQLException {
        LocalDateTime now = LocalDateTime.now();
        String datePrefix = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // Find the highest sequence number for today
        String sql = "SELECT MAX(sale_number) FROM sales WHERE sale_number LIKE ?";
        
        try (PreparedStatement stmt = databaseManager.getConnection().prepareStatement(sql)) {
            stmt.setString(1, datePrefix + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String maxSaleNumber = rs.getString(1);
                    if (maxSaleNumber != null && maxSaleNumber.length() >= 12) {
                        try {
                            int sequence = Integer.parseInt(maxSaleNumber.substring(8)) + 1;
                            return datePrefix + String.format("%04d", sequence);
                        } catch (NumberFormatException e) {
                            logger.warn("Could not parse sale number sequence: {}", maxSaleNumber);
                        }
                    }
                }
            }
        }
        
        // Default to sequence 0001 if no sales found for today
        return datePrefix + "0001";
    }
    
    /**
     * Map ResultSet to Sale object
     */
    private Sale mapResultSetToSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getLong("id"));
        sale.setSaleNumber(rs.getString("sale_number"));
        sale.setTotalAmount(rs.getBigDecimal("total_amount"));
        sale.setTaxAmount(rs.getBigDecimal("tax_amount"));
        sale.setPaymentMethod(rs.getString("payment_method"));
        sale.setPaymentReceived(rs.getBigDecimal("payment_received"));
        sale.setChangeGiven(rs.getBigDecimal("change_given"));
        sale.setCashierName(rs.getString("cashier_name"));
        sale.setNotes(rs.getString("notes"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            sale.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return sale;
    }
    
    /**
     * Sales statistics data class
     */
    public static class SalesStatistics {
        private final long saleCount;
        private final java.math.BigDecimal totalRevenue;
        private final java.math.BigDecimal totalTax;
        private final java.math.BigDecimal averageSale;
        
        public SalesStatistics(long saleCount, java.math.BigDecimal totalRevenue, 
                             java.math.BigDecimal totalTax, java.math.BigDecimal averageSale) {
            this.saleCount = saleCount;
            this.totalRevenue = totalRevenue;
            this.totalTax = totalTax;
            this.averageSale = averageSale;
        }
        
        public long getSaleCount() { return saleCount; }
        public java.math.BigDecimal getTotalRevenue() { return totalRevenue; }
        public java.math.BigDecimal getTotalTax() { return totalTax; }
        public java.math.BigDecimal getAverageSale() { return averageSale; }
    }
}
