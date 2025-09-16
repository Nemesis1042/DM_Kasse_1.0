package com.dobelmuehle.kasse.service;

import com.dobelmuehle.kasse.dao.ProductDAO;
import com.dobelmuehle.kasse.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * Service for seeding the database with demo data
 */
public class DataSeedService {
    
    private static final Logger logger = LoggerFactory.getLogger(DataSeedService.class);
    private final ProductDAO productDAO;
    
    public DataSeedService() {
        this.productDAO = new ProductDAO();
    }
    
    /**
     * Seed the database with demo products if it's empty
     */
    public void seedDemoData() {
        try {
            long productCount = productDAO.countActive();
            
            if (productCount == 0) {
                logger.info("Database is empty, seeding with demo data...");
                seedProducts();
                logger.info("Demo data seeding completed successfully");
            } else {
                logger.info("Database already contains {} products, skipping demo data seeding", productCount);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to seed demo data", e);
            throw new RuntimeException("Demo data seeding failed", e);
        }
    }
    
    /**
     * Seed demo products
     */
    private void seedProducts() throws SQLException {
        List<Product> demoProducts = createDemoProducts();
        
        for (Product product : demoProducts) {
            try {
                productDAO.create(product);
                logger.debug("Created demo product: {}", product.getName());
            } catch (SQLException e) {
                logger.error("Failed to create demo product: {}", product.getName(), e);
                throw e;
            }
        }
        
        logger.info("Created {} demo products", demoProducts.size());
    }
    
    /**
     * Create list of demo products
     */
    private List<Product> createDemoProducts() {
        return Arrays.asList(
            // Beverages
            createProduct("Kaffee", "Frisch gebrühter Kaffee", new BigDecimal("2.50"), "4001234567890", "Getränke", 100),
            createProduct("Cappuccino", "Kaffee mit Milchschaum", new BigDecimal("3.20"), "4001234567891", "Getränke", 100),
            createProduct("Espresso", "Starker italienischer Kaffee", new BigDecimal("2.00"), "4001234567892", "Getränke", 100),
            createProduct("Latte Macchiato", "Milchkaffee mit Schichten", new BigDecimal("3.80"), "4001234567893", "Getränke", 100),
            createProduct("Tee", "Verschiedene Teesorten", new BigDecimal("2.20"), "4001234567894", "Getränke", 80),
            createProduct("Heisse Schokolade", "Cremige heisse Schokolade", new BigDecimal("3.50"), "4001234567895", "Getränke", 50),
            createProduct("Cola", "Erfrischende Cola 0,33l", new BigDecimal("2.80"), "4001234567896", "Getränke", 120),
            createProduct("Orangensaft", "Frischer Orangensaft 0,25l", new BigDecimal("3.00"), "4001234567897", "Getränke", 60),
            createProduct("Mineralwasser", "Stilles Mineralwasser 0,5l", new BigDecimal("1.80"), "4001234567898", "Getränke", 200),
            createProduct("Apfelschorle", "Apfelsaft mit Mineralwasser 0,33l", new BigDecimal("2.50"), "4001234567899", "Getränke", 80),
            
            // Snacks
            createProduct("Croissant", "Buttriges französisches Croissant", new BigDecimal("2.20"), "4001234567900", "Snacks", 30),
            createProduct("Muffin Blaubeere", "Saftiger Blaubeermuffin", new BigDecimal("2.80"), "4001234567901", "Snacks", 25),
            createProduct("Sandwich Schinken", "Sandwich mit Schinken und Käse", new BigDecimal("4.50"), "4001234567902", "Snacks", 20),
            createProduct("Bagel Lachs", "Bagel mit Räucherlachs", new BigDecimal("5.80"), "4001234567903", "Snacks", 15),
            createProduct("Pretzel", "Salzige Laugenbretzel", new BigDecimal("1.50"), "4001234567904", "Snacks", 40),
            createProduct("Cookies", "Chocolate Chip Cookies (3 Stück)", new BigDecimal("3.20"), "4001234567905", "Snacks", 35),
            createProduct("Apfel", "Frischer roter Apfel", new BigDecimal("1.20"), "4001234567906", "Snacks", 50),
            createProduct("Banane", "Reife Banane", new BigDecimal("0.80"), "4001234567907", "Snacks", 60),
            
            // Süsswaren
            createProduct("Schokolade", "Vollmilchschokolade 100g", new BigDecimal("2.50"), "4001234567908", "Süsswaren", 45),
            createProduct("Gummibärchen", "Bunte Gummibärchen 200g", new BigDecimal("1.80"), "4001234567909", "Süsswaren", 30),
            createProduct("Bonbons", "Verschiedene Bonbons 150g", new BigDecimal("2.20"), "4001234567910", "Süsswaren", 25),
            createProduct("Kaugummi", "Pfefferminz Kaugummi", new BigDecimal("1.50"), "4001234567911", "Süsswaren", 40),
            
            // Zeitschriften & Bücher
            createProduct("Tageszeitung", "Aktuelle Tageszeitung", new BigDecimal("2.00"), "4001234567912", "Medien", 20),
            createProduct("Magazin", "Lifestyle Magazin", new BigDecimal("4.50"), "4001234567913", "Medien", 15),
            createProduct("Postkarte", "Postkarte mit lokalem Motiv", new BigDecimal("1.00"), "4001234567914", "Medien", 100),
            
            // Sonstiges
            createProduct("Regenschirm", "Kompakter Regenschirm", new BigDecimal("12.90"), "4001234567915", "Sonstiges", 10),
            createProduct("Taschentücher", "Packung Papiertaschentücher", new BigDecimal("1.20"), "4001234567916", "Sonstiges", 50),
            createProduct("Kugelschreiber", "Blauer Kugelschreiber", new BigDecimal("1.50"), "4001234567917", "Sonstiges", 30),
            createProduct("Notizblock", "Kleiner Notizblock", new BigDecimal("2.80"), "4001234567918", "Sonstiges", 20),
            createProduct("Geschenkgutschein 10€", "Geschenkgutschein im Wert von 10€", new BigDecimal("10.00"), null, "Gutscheine", 0),
            createProduct("Geschenkgutschein 25€", "Geschenkgutschein im Wert von 25€", new BigDecimal("25.00"), null, "Gutscheine", 0)
        );
    }
    
    /**
     * Helper method to create a product
     */
    private Product createProduct(String name, String description, BigDecimal price, 
                                String barcode, String category, int stock) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setBarcode(barcode);
        product.setCategory(category);
        product.setStockQuantity(stock);
        product.setTaxRate(new BigDecimal("0.19")); // 19% German VAT
        product.setActive(true);
        return product;
    }
    
    /**
     * Force seed demo data (even if products exist)
     */
    public void forceSeedDemoData() {
        try {
            logger.info("Force seeding demo data...");
            seedProducts();
            logger.info("Force demo data seeding completed successfully");
        } catch (SQLException e) {
            logger.error("Failed to force seed demo data", e);
            throw new RuntimeException("Force demo data seeding failed", e);
        }
    }
}
