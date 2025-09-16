package com.dobelmuehle.kasse.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Application configuration manager using JSON for persistence
 */
public class AppConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);
    private static final String CONFIG_DIR = "config";
    private static final String CONFIG_FILE = "app-config.json";
    
    private static AppConfig instance;
    private final ObjectMapper objectMapper;
    private AppSettings settings;
    
    private AppConfig() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.settings = new AppSettings(); // Default settings
    }
    
    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }
    
    /**
     * Load configuration from file, create default if not exists
     */
    public void load() throws IOException {
        Path configPath = getConfigPath();
        
        if (Files.exists(configPath)) {
            try {
                logger.info("Loading configuration from: {}", configPath);
                settings = objectMapper.readValue(configPath.toFile(), AppSettings.class);
                logger.info("Configuration loaded successfully");
            } catch (IOException e) {
                logger.warn("Failed to load configuration, using defaults", e);
                settings = new AppSettings();
                save(); // Save default configuration
            }
        } else {
            logger.info("Configuration file not found, creating default configuration");
            settings = new AppSettings();
            save();
        }
    }
    
    /**
     * Save current configuration to file
     */
    public void save() throws IOException {
        Path configPath = getConfigPath();
        
        // Ensure config directory exists
        Files.createDirectories(configPath.getParent());
        
        try {
            objectMapper.writeValue(configPath.toFile(), settings);
            logger.info("Configuration saved to: {}", configPath);
        } catch (IOException e) {
            logger.error("Failed to save configuration", e);
            throw e;
        }
    }
    
    private Path getConfigPath() {
        return Paths.get(CONFIG_DIR, CONFIG_FILE);
    }
    
    // Getters for configuration values
    public boolean isPrintItemTickets() {
        return settings.isPrintItemTickets();
    }
    
    public void setPrintItemTickets(boolean enabled) {
        settings.setPrintItemTickets(enabled);
    }
    
    public String getShopName() {
        return settings.getShopName();
    }
    
    public void setShopName(String shopName) {
        settings.setShopName(shopName);
    }
    
    public String getShopAddress() {
        return settings.getShopAddress();
    }
    
    public void setShopAddress(String shopAddress) {
        settings.setShopAddress(shopAddress);
    }
    
    public double getTaxRate() {
        return settings.getTaxRate();
    }
    
    public void setTaxRate(double taxRate) {
        settings.setTaxRate(taxRate);
    }
    
    public String getCurrency() {
        return settings.getCurrency();
    }
    
    public void setCurrency(String currency) {
        settings.setCurrency(currency);
    }
    
    public String getDefaultPrinter() {
        return settings.getDefaultPrinter();
    }
    
    public void setDefaultPrinter(String printerName) {
        settings.setDefaultPrinter(printerName);
    }
    
    public boolean isPrintReceiptEnabled() {
        return settings.isPrintReceiptEnabled();
    }
    
    public void setPrintReceiptEnabled(boolean enabled) {
        settings.setPrintReceiptEnabled(enabled);
    }
    
    public String getDatabasePath() {
        return settings.getDatabasePath();
    }
    
    public void setDatabasePath(String databasePath) {
        settings.setDatabasePath(databasePath);
    }
    
    // Get the entire settings object for advanced operations
    public AppSettings getSettings() {
        return settings;
    }
}
