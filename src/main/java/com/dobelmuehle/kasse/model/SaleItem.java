package com.dobelmuehle.kasse.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * SaleItem entity representing individual items within a sale
 */
public class SaleItem {
    
    private Long id;
    private Long saleId;
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private BigDecimal taxRate;
    
    // Default constructor
    public SaleItem() {
        this.quantity = 1;
        this.unitPrice = BigDecimal.ZERO;
        this.totalPrice = BigDecimal.ZERO;
        this.taxRate = new BigDecimal("0.19"); // Default German VAT
    }
    
    // Constructor for new sale items
    public SaleItem(Product product, int quantity) {
        this();
        this.productId = product.getId();
        this.productName = product.getName();
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
        this.taxRate = product.getTaxRate();
        calculateTotalPrice();
    }
    
    // Constructor with basic info
    public SaleItem(Long productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal taxRate) {
        this();
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.taxRate = taxRate;
        calculateTotalPrice();
    }
    
    // Full constructor
    public SaleItem(Long id, Long saleId, Long productId, String productName, 
                    int quantity, BigDecimal unitPrice, BigDecimal totalPrice, BigDecimal taxRate) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.taxRate = taxRate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getSaleId() {
        return saleId;
    }
    
    public void setSaleId(Long saleId) {
        this.saleId = saleId;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateTotalPrice();
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public BigDecimal getTaxRate() {
        return taxRate;
    }
    
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    
    // Utility methods
    public void calculateTotalPrice() {
        if (unitPrice != null && quantity > 0) {
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            this.totalPrice = BigDecimal.ZERO;
        }
    }
    
    public BigDecimal getSubtotalPrice() {
        return totalPrice.divide(BigDecimal.ONE.add(taxRate), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    public BigDecimal getTaxAmount() {
        BigDecimal subtotal = getSubtotalPrice();
        return totalPrice.subtract(subtotal);
    }
    
    public BigDecimal getUnitPriceExcludingTax() {
        return unitPrice.divide(BigDecimal.ONE.add(taxRate), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    public void increaseQuantity() {
        setQuantity(quantity + 1);
    }
    
    public void decreaseQuantity() {
        if (quantity > 1) {
            setQuantity(quantity - 1);
        }
    }
    
    public boolean canDecreaseQuantity() {
        return quantity > 1;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SaleItem saleItem = (SaleItem) o;
        return Objects.equals(id, saleItem.id) || 
               (Objects.equals(productId, saleItem.productId) && Objects.equals(saleId, saleItem.saleId));
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, productId, saleId);
    }
    
    @Override
    public String toString() {
        return "SaleItem{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
}
