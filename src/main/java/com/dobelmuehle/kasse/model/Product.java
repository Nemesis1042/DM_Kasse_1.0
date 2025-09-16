package com.dobelmuehle.kasse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Product entity representing items that can be sold
 */
public class Product {
    
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String barcode;
    private String category;
    private int stockQuantity;
    private BigDecimal taxRate;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Default constructor
    public Product() {
        this.active = true;
        this.taxRate = new BigDecimal("0.19"); // Default German VAT
        this.stockQuantity = 0;
    }
    
    // Constructor for new products
    public Product(String name, BigDecimal price) {
        this();
        this.name = name;
        this.price = price;
    }
    
    // Full constructor
    public Product(Long id, String name, String description, BigDecimal price, 
                   String barcode, String category, int stockQuantity, 
                   BigDecimal taxRate, boolean active, LocalDateTime createdAt, 
                   LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.barcode = barcode;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.taxRate = taxRate;
        this.active = active;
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
    
    public String getBarcode() {
        return barcode;
    }
    
    public void setBarcode(String barcode) {
        this.barcode = barcode;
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
    
    public BigDecimal getTaxRate() {
        return taxRate;
    }
    
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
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
    
    // Utility methods
    public BigDecimal getTaxAmount() {
        return price.multiply(taxRate);
    }
    
    public BigDecimal getPriceIncludingTax() {
        return price.add(getTaxAmount());
    }
    
    public boolean hasBarcode() {
        return barcode != null && !barcode.trim().isEmpty();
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
                ", barcode='" + barcode + '\'' +
                ", category='" + category + '\'' +
                ", active=" + active +
                '}';
    }
}
