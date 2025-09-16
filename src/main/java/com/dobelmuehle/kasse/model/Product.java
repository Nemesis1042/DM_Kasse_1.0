package com.dobelmuehle.kasse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Product entity representing items that can be sold
 * Prices are net prices (no tax calculations)
 */
public class Product {
    
    private Long id;
    private String name;
    private String description;
    private BigDecimal price; // Net price (final price, no tax)
    private String category;
    private int stockQuantity;
    private boolean active;
    private BigDecimal pfand; // Deposit amount for drinks
    private boolean hasPfand; // Whether this product has deposit
    private String barcode; // Product barcode
    private BigDecimal taxRate; // Tax rate (e.g., 0.19 for 19%)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Default constructor
    public Product() {
        this.active = true;
        this.stockQuantity = 0;
        this.pfand = BigDecimal.ZERO;
        this.hasPfand = false;
    }
    
    // Constructor for new products
    public Product(String name, BigDecimal price) {
        this();
        this.name = name;
        this.price = price;
    }
    
    // Constructor with Pfand support
    public Product(String name, BigDecimal price, BigDecimal pfand) {
        this(name, price);
        this.pfand = pfand;
        this.hasPfand = pfand != null && pfand.compareTo(BigDecimal.ZERO) > 0;
    }
    
    // Full constructor
    public Product(Long id, String name, String description, BigDecimal price, 
                   String category, int stockQuantity, boolean active, 
                   BigDecimal pfand, boolean hasPfand,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.active = active;
        this.pfand = pfand;
        this.hasPfand = hasPfand;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public int getStockQuantity() {
        return stockQuantity;
    }
    
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public BigDecimal getPfand() {
        return pfand;
    }
    
    public void setPfand(BigDecimal pfand) {
        this.pfand = pfand;
        this.hasPfand = pfand != null && pfand.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public boolean isHasPfand() {
        return hasPfand;
    }
    
    public void setHasPfand(boolean hasPfand) {
        this.hasPfand = hasPfand;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getBarcode() {
        return barcode;
    }
    
    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
    
    public BigDecimal getTaxRate() {
        return taxRate;
    }
    
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    
    // Utility methods
    
    /**
     * Get total price including Pfand (deposit)
     */
    public BigDecimal getTotalPrice() {
        if (hasPfand && pfand != null) {
            return price.add(pfand);
        }
        return price;
    }
    
    /**
     * Check if this is a drink with deposit
     */
    public boolean isDrinkWithPfand() {
        return hasPfand && "Getränke".equalsIgnoreCase(category);
    }
    
    /**
     * Get display name with Pfand info
     */
    public String getDisplayName() {
        if (hasPfand && pfand != null && pfand.compareTo(BigDecimal.ZERO) > 0) {
            return name + " (+ " + pfand + "€ Pfand)";
        }
        return name;
    }
    
    public boolean isInStock() {
        return stockQuantity > 0;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", pfand=" + pfand +
                ", hasPfand=" + hasPfand +
                ", active=" + active +
                '}';
    }
}
