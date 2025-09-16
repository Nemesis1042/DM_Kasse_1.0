package com.dobelmuehle.kasse.service;

import com.dobelmuehle.kasse.config.AppConfig;
import com.dobelmuehle.kasse.model.Product;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for printing individual item tickets/bons
 * Each purchased item gets its own ticket that customers can give to staff
 */
public class ItemTicketPrintService {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemTicketPrintService.class);
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    
    private final AppConfig appConfig;
    
    public ItemTicketPrintService() {
        this.appConfig = AppConfig.getInstance();
    }
    
    /**
     * Print individual tickets for all items in a sale
     */
    public boolean printItemTickets(List<SaleItem> saleItems, String saleNumber) {
        if (!appConfig.isPrintItemTickets()) {
            logger.info("Item ticket printing is disabled in configuration");
            return false;
        }
        
        boolean allSuccessful = true;
        
        for (SaleItem item : saleItems) {
            // Print one ticket for each quantity
            for (int i = 0; i < item.getQuantity(); i++) {
                boolean success = printSingleItemTicket(item, saleNumber, i + 1);
                if (!success) {
                    allSuccessful = false;
                    logger.warn("Failed to print ticket for item: {} (copy {})", item.getProductName(), i + 1);
                }
            }
        }
        
        return allSuccessful;
    }
    
    /**
     * Print a single item ticket
     */
    private boolean printSingleItemTicket(SaleItem item, String saleNumber, int copyNumber) {
        try {
            String ticketText = generateItemTicketText(item, saleNumber, copyNumber);
            return printText(ticketText);
            
        } catch (Exception e) {
            logger.error("Failed to print item ticket for: {}", item.getProductName(), e);
            return false;
        }
    }
    
    /**
     * Generate ticket text for a single item
     */
    private String generateItemTicketText(SaleItem item, String saleNumber, int copyNumber) {
        StringBuilder ticket = new StringBuilder();
        
        // Header
        ticket.append("===================\n");
        ticket.append(centerText("AUSGABE-BON", 19)).append("\n");
        ticket.append(centerText(appConfig.getShopName(), 19)).append("\n");
        ticket.append("===================\n");
        ticket.append("\n");
        
        // Item information
        ticket.append("ARTIKEL:\n");
        ticket.append(centerText(item.getProductName(), 19)).append("\n");
        ticket.append("\n");
        
        // Price information (net price, no tax)
        ticket.append("Preis: ").append(CURRENCY_FORMAT.format(item.getUnitPrice())).append(" €\n");
        
        // Pfand information if applicable
        Product product = getProductFromItem(item);
        if (product != null && product.isHasPfand() && product.getPfand().compareTo(BigDecimal.ZERO) > 0) {
            ticket.append("Pfand: ").append(CURRENCY_FORMAT.format(product.getPfand())).append(" €\n");
            ticket.append("Gesamt: ").append(CURRENCY_FORMAT.format(product.getTotalPrice())).append(" €\n");
        }
        
        ticket.append("\n");
        
        // Sale and time information
        ticket.append("Verkauf: ").append(saleNumber).append("\n");
        ticket.append("Zeit: ").append(LocalDateTime.now().format(TIME_FORMAT)).append("\n");
        
        if (copyNumber > 1) {
            ticket.append("Kopie: ").append(copyNumber).append("\n");
        }
        
        ticket.append("\n");
        
        // Instructions
        ticket.append("-------------------\n");
        ticket.append("Bitte diesen Bon\n");
        ticket.append("bei der Ausgabe\n");
        ticket.append("vorlegen!\n");
        ticket.append("-------------------\n");
        
        return ticket.toString();
    }
    
    /**
     * Helper method to get product details (simplified for now)
     */
    private Product getProductFromItem(SaleItem item) {
        // In a real implementation, you might want to fetch the full product
        // For now, we'll create a minimal product with the available info
        Product product = new Product();
        product.setName(item.getProductName());
        product.setPrice(item.getUnitPrice());
        
        // Check if it's a drink category for Pfand
        if (item.getProductName().toLowerCase().contains("cola") ||
            item.getProductName().toLowerCase().contains("wasser") ||
            item.getProductName().toLowerCase().contains("saft") ||
            item.getProductName().toLowerCase().contains("bier")) {
            product.setPfand(new BigDecimal("0.25")); // Standard Pfand
            product.setHasPfand(true);
            product.setCategory("Getränke");
        }
        
        return product;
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
     * Print text using Java Print Service
     */
    private boolean printText(String text) {
        try {
            // Find available printers
            PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
            
            if (printServices.length == 0) {
                logger.warn("No printers found for item tickets");
                return false;
            }
            
            // Select printer
            PrintService printService = selectPrinter(printServices);
            if (printService == null) {
                logger.warn("No suitable printer found for item tickets");
                return false;
            }
            
            // Create print job
            DocPrintJob printJob = printService.createPrintJob();
            
            // Create document
            InputStream textStream = new ByteArrayInputStream(text.getBytes("UTF-8"));
            DocFlavor flavor = DocFlavor.INPUT_STREAM.AUTOSENSE;
            Doc document = new SimpleDoc(textStream, flavor, null);
            
            // Set print attributes for small tickets
            PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
            attributes.add(new Copies(1));
            // Use smaller paper size for tickets
            attributes.add(MediaSizeName.ISO_A7); // Small ticket size
            
            // Print
            printJob.print(document, attributes);
            
            logger.debug("Item ticket printed successfully");
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to print item ticket", e);
            return false;
        }
    }
    
    /**
     * Select appropriate printer (same logic as receipt printer)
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
     * Test print functionality for item tickets
     */
    public boolean testPrintItemTicket() {
        try {
            String testText = generateTestItemTicket();
            return printText(testText);
        } catch (Exception e) {
            logger.error("Test item ticket print failed", e);
            return false;
        }
    }
    
    /**
     * Generate test item ticket
     */
    private String generateTestItemTicket() {
        StringBuilder ticket = new StringBuilder();
        
        ticket.append("===================\n");
        ticket.append(centerText("TEST-BON", 19)).append("\n");
        ticket.append(centerText(appConfig.getShopName(), 19)).append("\n");
        ticket.append("===================\n");
        ticket.append("\n");
        ticket.append("ARTIKEL:\n");
        ticket.append(centerText("Test-Produkt", 19)).append("\n");
        ticket.append("\n");
        ticket.append("Preis: 2,50 €\n");
        ticket.append("\n");
        ticket.append("Verkauf: TEST-001\n");
        ticket.append("Zeit: ").append(LocalDateTime.now().format(TIME_FORMAT)).append("\n");
        ticket.append("\n");
        ticket.append("-------------------\n");
        ticket.append("Dies ist ein\n");
        ticket.append("Test-Ausgabebon\n");
        ticket.append("-------------------\n");
        
        return ticket.toString();
    }
}
