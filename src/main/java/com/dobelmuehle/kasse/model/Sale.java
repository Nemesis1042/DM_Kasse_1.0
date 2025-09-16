package com.dobelmuehle.kasse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Sale entity representing a completed transaction
 */
public class Sale {
    
    private Long id;
    private String saleNumber;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private String paymentMethod;
    private BigDecimal paymentReceived;
    private BigDecimal changeGiven;
    private String cashierName;
    private String notes;
    private LocalDateTime createdAt;
    private List<SaleItem> items;
    
    // Default constructor
    public Sale() {
        this.items = new ArrayList<>();
        this.totalAmount = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.paymentReceived = BigDecimal.ZERO;
        this.changeGiven = BigDecimal.ZERO;
    }
    
    // Constructor for new sales
    public Sale(String saleNumber, String paymentMethod) {
        this();
        this.saleNumber = saleNumber;
        this.paymentMethod = paymentMethod;
    }
    
    // Full constructor
    public Sale(Long id, String saleNumber, BigDecimal totalAmount, BigDecimal taxAmount,
                String paymentMethod, BigDecimal paymentReceived, BigDecimal changeGiven,
                String cashierName, String notes, LocalDateTime createdAt) {
        this();
        this.id = id;
        this.saleNumber = saleNumber;
        this.totalAmount = totalAmount;
        this.taxAmount = taxAmount;
        this.paymentMethod = paymentMethod;
        this.paymentReceived = paymentReceived;
        this.changeGiven = changeGiven;
        this.cashierName = cashierName;
        this.notes = notes;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSaleNumber() {
        return saleNumber;
    }
    
    public void setSaleNumber(String saleNumber) {
        this.saleNumber = saleNumber;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getTaxAmount() {
        return taxAmount;
    }
    
    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public BigDecimal getPaymentReceived() {
        return paymentReceived;
    }
    
    public void setPaymentReceived(BigDecimal paymentReceived) {
        this.paymentReceived = paymentReceived;
    }
    
    public BigDecimal getChangeGiven() {
        return changeGiven;
    }
    
    public void setChangeGiven(BigDecimal changeGiven) {
        this.changeGiven = changeGiven;
    }
    
    public String getCashierName() {
        return cashierName;
    }
    
    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public List<SaleItem> getItems() {
        return items;
    }
    
    public void setItems(List<SaleItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        recalculateTotals();
    }
    
    // Utility methods
    public void addItem(SaleItem item) {
        items.add(item);
        recalculateTotals();
    }
    
    public void removeItem(SaleItem item) {
        items.remove(item);
        recalculateTotals();
    }
    
    public void clearItems() {
        items.clear();
        recalculateTotals();
    }
    
    public int getTotalItemCount() {
        return items.stream().mapToInt(SaleItem::getQuantity).sum();
    }
    
    public BigDecimal getSubtotalAmount() {
        return totalAmount.subtract(taxAmount);
    }
    
    public void recalculateTotals() {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        
        for (SaleItem item : items) {
            subtotal = subtotal.add(item.getTotalPrice());
            tax = tax.add(item.getTaxAmount());
        }
        
        this.totalAmount = subtotal.add(tax);
        this.taxAmount = tax;
    }
    
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    public boolean requiresChange() {
        return paymentReceived != null && paymentReceived.compareTo(totalAmount) > 0;
    }
    
    public void calculateChange() {
        if (paymentReceived != null && paymentReceived.compareTo(totalAmount) >= 0) {
            this.changeGiven = paymentReceived.subtract(totalAmount);
        } else {
            this.changeGiven = BigDecimal.ZERO;
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sale sale = (Sale) o;
        return Objects.equals(id, sale.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Sale{" +
                "id=" + id +
                ", saleNumber='" + saleNumber + '\'' +
                ", totalAmount=" + totalAmount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", itemCount=" + items.size() +
                ", createdAt=" + createdAt +
                '}';
    }
}
