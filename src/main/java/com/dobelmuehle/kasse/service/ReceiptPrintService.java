package com.dobelmuehle.kasse.service;

import com.dobelmuehle.kasse.config.AppConfig;
import com.dobelmuehle.kasse.model.Sale;
import com.dobelmuehle.kasse.model.SaleItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.print.attribute.standard.MediaSizeName;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for printing receipts using Java Print Service
 */
public class ReceiptPrintService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReceiptPrintService.class);
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    
    private final AppConfig appConfig;
    
    public ReceiptPrintService() {
        this.appConfig = AppConfig.getInstance();
    }
    
    /**
     * Print receipt for a sale
     */
    public boolean printReceipt(Sale sale) {
        if (!appConfig.isPrintReceiptEnabled()) {
            logger.info("Receipt printing is disabled in configuration");
            return false;
        }
        
        try {
            String receiptText = generateReceiptText(sale);
            return printText(receiptText);
            
        } catch (Exception e) {
            logger.error("Failed to print receipt for sale: {}", sale.getSaleNumber(), e);
            return false;
        }
    }
    
    /**
     * Generate receipt text content
     */
    private String generateReceiptText(Sale sale) {
        StringBuilder receipt = new StringBuilder();
        
        // Header
        receipt.append("=====================================\n");
        receipt.append(centerText(appConfig.getShopName(), 37)).append("\n");
        receipt.append("=====================================\n");
        
        // Shop address
        String[] addressLines = appConfig.getShopAddress().split("\n");
        for (String line : addressLines) {
            receipt.append(centerText(line.trim(), 37)).append("\n");
        }
        receipt.append("\n");
        
        // Sale information
        receipt.append("Verkaufsnummer: ").append(sale.getSaleNumber()).append("\n");
        receipt.append("Datum: ").append(sale.getCreatedAt().format(DATE_FORMAT)).append("\n");
        if (sale.getCashierName() != null && !sale.getCashierName().isEmpty()) {
            receipt.append("Kassierer: ").append(sale.getCashierName()).append("\n");
        }
        receipt.append("-------------------------------------\n");
        
        // Items
        for (SaleItem item : sale.getItems()) {
            receipt.append(formatItemLine(item)).append("\n");
        }
        
        receipt.append("-------------------------------------\n");
        
        // Totals
        BigDecimal subtotal = sale.getSubtotalAmount();
        BigDecimal tax = sale.getTaxAmount();
        BigDecimal total = sale.getTotalAmount();
        
        receipt.append(formatTotalLine("Zwischensumme:", subtotal)).append("\n");
        receipt.append(formatTotalLine("MwSt (19%):", tax)).append("\n");
        receipt.append("=====================================\n");
        receipt.append(formatTotalLine("GESAMT:", total)).append("\n");
        receipt.append("=====================================\n");
        
        // Payment information
        receipt.append("Zahlungsart: ").append(sale.getPaymentMethod()).append("\n");
        
        if ("Bargeld".equals(sale.getPaymentMethod()) && sale.getPaymentReceived() != null) {
            receipt.append(formatTotalLine("Erhalten:", sale.getPaymentReceived())).append("\n");
            if (sale.getChangeGiven() != null && sale.getChangeGiven().compareTo(BigDecimal.ZERO) > 0) {
                receipt.append(formatTotalLine("Rückgeld:", sale.getChangeGiven())).append("\n");
            }
        }
        
        receipt.append("\n");
        
        // Footer
        receipt.append(centerText("Vielen Dank für Ihren Einkauf!", 37)).append("\n");
        receipt.append(centerText("Besuchen Sie uns wieder!", 37)).append("\n");
        receipt.append("\n");
        receipt.append("=====================================\n");
        
        return receipt.toString();
    }
    
    /**
     * Format item line for receipt
     */
    private String formatItemLine(SaleItem item) {
        String name = truncateText(item.getProductName(), 20);
        String quantity = String.valueOf(item.getQuantity());
        String price = CURRENCY_FORMAT.format(item.getTotalPrice()) + " €";
        
        // Format: "Product Name    2x    5.50 €"
        return String.format("%-20s %2sx %10s", name, quantity, price);
    }
    
    /**
     * Format total line for receipt
     */
    private String formatTotalLine(String label, BigDecimal amount) {
        String amountStr = CURRENCY_FORMAT.format(amount) + " €";
        return String.format("%-25s %11s", label, amountStr);
    }
    
    /**
     * Center text within specified width
     */
    private String centerText(String text, int width) {
        if (text.length() >= width) {
            return text.substring(0, width);
        }
        
        int padding = (width - text.length()) / 2;
        StringBuilder centered = new StringBuilder();
        
        for (int i = 0; i < padding; i++) {
            centered.append(" ");
        }
        centered.append(text);
        
        while (centered.length() < width) {
            centered.append(" ");
        }
        
        return centered.toString();
    }
    
    /**
     * Truncate text to specified length
     */
    private String truncateText(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * Print text using Java Print Service
     */
    private boolean printText(String text) {
        try {
            // Find available printers
            PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
            
            if (printServices.length == 0) {
                logger.warn("No printers found");
                return false;
            }
            
            // Select printer
            PrintService printService = selectPrinter(printServices);
            if (printService == null) {
                logger.warn("No suitable printer found");
                return false;
            }
            
            logger.info("Using printer: {}", printService.getName());
            
            // Create print job
            DocPrintJob printJob = printService.createPrintJob();
            
            // Create document
            InputStream textStream = new ByteArrayInputStream(text.getBytes("UTF-8"));
            DocFlavor flavor = DocFlavor.INPUT_STREAM.AUTOSENSE;
            Doc document = new SimpleDoc(textStream, flavor, null);
            
            // Set print attributes
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            attributes.add(MediaSizeName.ISO_A4); // Can be changed to receipt paper size
            
            // Print
            printJob.print(document, attributes);
            
            logger.info("Receipt printed successfully");
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to print receipt", e);
            return false;
        }
    }
    
    /**
     * Select appropriate printer
     */
    private PrintService selectPrinter(PrintService[] printServices) {
        String defaultPrinter = appConfig.getDefaultPrinter();
        
        // Try to find configured default printer
        if (defaultPrinter != null && !defaultPrinter.isEmpty()) {
            for (PrintService service : printServices) {
                if (service.getName().equals(defaultPrinter)) {
                    return service;
                }
            }
            logger.warn("Configured printer '{}' not found", defaultPrinter);
        }
        
        // Try to find system default printer
        PrintService defaultService = PrintServiceLookup.lookupDefaultPrintService();
        if (defaultService != null) {
            return defaultService;
        }
        
        // Use first available printer
        if (printServices.length > 0) {
            return printServices[0];
        }
        
        return null;
    }
    
    /**
     * Get list of available printers
     */
    public List<String> getAvailablePrinters() {
        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        return java.util.Arrays.stream(printServices)
                .map(PrintService::getName)
                .toList();
    }
    
    /**
     * Test print functionality
     */
    public boolean testPrint() {
        try {
            String testText = generateTestReceipt();
            return printText(testText);
        } catch (Exception e) {
            logger.error("Test print failed", e);
            return false;
        }
    }
    
    /**
     * Generate test receipt
     */
    private String generateTestReceipt() {
        StringBuilder receipt = new StringBuilder();
        
        receipt.append("=====================================\n");
        receipt.append(centerText("TEST BELEG", 37)).append("\n");
        receipt.append(centerText(appConfig.getShopName(), 37)).append("\n");
        receipt.append("=====================================\n");
        receipt.append("\n");
        receipt.append("Dies ist ein Test-Beleg.\n");
        receipt.append("Wenn Sie diesen Text lesen können,\n");
        receipt.append("funktioniert der Drucker korrekt.\n");
        receipt.append("\n");
        receipt.append("Datum: ").append(java.time.LocalDateTime.now().format(DATE_FORMAT)).append("\n");
        receipt.append("\n");
        receipt.append("=====================================\n");
        
        return receipt.toString();
    }
}
