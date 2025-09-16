package com.dobelmuehle.kasse.config;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Application settings data class for JSON serialization
 */
public class AppSettings {
    
    // Feature toggles
    @JsonProperty("printReceiptEnabled")
    private boolean printReceiptEnabled = true;
    
    @JsonProperty("printItemTickets")
    private boolean printItemTickets = true; // Print individual tickets for each item
    
    // Shop information
    @JsonProperty("shopName")
    private String shopName = "Döbelmühle";
    
    @JsonProperty("shopAddress")
    private String shopAddress = "Musterstraße 1\n12345 Musterstadt\nDeutschland";
    
    @JsonProperty("taxRate")
    private double taxRate = 0.19; // 19% German VAT
    
    @JsonProperty("currency")
    private String currency = "EUR";
    
    // Printer settings
    @JsonProperty("defaultPrinter")
    private String defaultPrinter = "";
    
    // Database settings
    @JsonProperty("databasePath")
    private String databasePath = "data/kasse.db";
    
    // Application settings
    @JsonProperty("appVersion")
    private String appVersion = "1.0.0";
    
    @JsonProperty("language")
    private String language = "de";
    
    @JsonProperty("theme")
    private String theme = "default";
    
    // Default constructor for Jackson
    public AppSettings() {
    }
    
    // Getters and Setters
    public boolean isPrintReceiptEnabled() {
        return printReceiptEnabled;
    }
    
    public void setPrintReceiptEnabled(boolean printReceiptEnabled) {
        this.printReceiptEnabled = printReceiptEnabled;
    }
    
    public boolean isPrintItemTickets() {
        return printItemTickets;
    }
    
    public void setPrintItemTickets(boolean printItemTickets) {
        this.printItemTickets = printItemTickets;
    }
    
    public String getShopName() {
        return shopName;
    }
    
    public void setShopName(String shopName) {
        this.shopName = shopName;
    }
    
    public String getShopAddress() {
        return shopAddress;
    }
    
    public void setShopAddress(String shopAddress) {
        this.shopAddress = shopAddress;
    }
    
    public double getTaxRate() {
        return taxRate;
    }
    
    public void setTaxRate(double taxRate) {
        this.taxRate = taxRate;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public String getDefaultPrinter() {
        return defaultPrinter;
    }
    
    public void setDefaultPrinter(String defaultPrinter) {
        this.defaultPrinter = defaultPrinter;
    }
    
    public String getDatabasePath() {
        return databasePath;
    }
    
    public void setDatabasePath(String databasePath) {
        this.databasePath = databasePath;
    }
    
    public String getAppVersion() {
        return appVersion;
    }
    
    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
    
    public String getTheme() {
        return theme;
    }
    
    public void setTheme(String theme) {
        this.theme = theme;
    }
    
    @Override
    public String toString() {
        return "AppSettings{" +
                "printReceiptEnabled=" + printReceiptEnabled +
                ", printItemTickets=" + printItemTickets +
                ", shopName='" + shopName + '\'' +
                ", shopAddress='" + shopAddress + '\'' +
                ", taxRate=" + taxRate +
                ", currency='" + currency + '\'' +
                ", defaultPrinter='" + defaultPrinter + '\'' +
                ", databasePath='" + databasePath + '\'' +
                ", appVersion='" + appVersion + '\'' +
                ", language='" + language + '\'' +
                ", theme='" + theme + '\'' +
                '}';
    }
}
