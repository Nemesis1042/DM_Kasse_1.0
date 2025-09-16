package com.dobelmuehle.kasse.dao;

import com.dobelmuehle.kasse.config.AppConfig;
import com.dobelmuehle.kasse.database.DatabaseManager;
import com.dobelmuehle.kasse.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for ProductDAO
 */
class ProductDAOTest {
    
    private ProductDAO productDAO;
    private DatabaseManager databaseManager;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() throws SQLException, IOException {
        // Set up temporary database
        String testDbPath = tempDir.resolve("test.db").toString();
        AppConfig.getInstance().setDatabasePath(testDbPath);
        
        // Initialize database
        databaseManager = DatabaseManager.getInstance();
        databaseManager.initialize();
        
        // Initialize DAO
        productDAO = new ProductDAO();
    }
    
    @Test
    void testCreateAndFindProduct() throws SQLException {
        // Create a test product
        Product product = new Product();
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(new BigDecimal("9.99"));
        product.setBarcode("1234567890");
        product.setCategory("Test Category");
        product.setStockQuantity(10);
        
        // Save product
        Product savedProduct = productDAO.create(product);
        
        // Verify product was saved
        assertNotNull(savedProduct.getId());
        assertEquals("Test Product", savedProduct.getName());
        assertEquals(new BigDecimal("9.99"), savedProduct.getPrice());
        
        // Find product by ID
        Optional<Product> foundProduct = productDAO.findById(savedProduct.getId());
        assertTrue(foundProduct.isPresent());
        assertEquals("Test Product", foundProduct.get().getName());
    }
    
    @Test
    void testFindByBarcode() throws SQLException {
        // Create a test product with barcode
        Product product = new Product();
        product.setName("Barcode Product");
        product.setPrice(new BigDecimal("5.50"));
        product.setBarcode("9876543210");
        
        productDAO.create(product);
        
        // Find by barcode
        Optional<Product> foundProduct = productDAO.findByBarcode("9876543210");
        assertTrue(foundProduct.isPresent());
        assertEquals("Barcode Product", foundProduct.get().getName());
        
        // Test non-existent barcode
        Optional<Product> notFound = productDAO.findByBarcode("0000000000");
        assertFalse(notFound.isPresent());
    }
    
    @Test
    void testSearchByName() throws SQLException {
        // Create test products
        Product product1 = new Product("Coffee", new BigDecimal("2.50"));
        Product product2 = new Product("Tea", new BigDecimal("2.00"));
        Product product3 = new Product("Hot Coffee", new BigDecimal("3.00"));
        
        productDAO.create(product1);
        productDAO.create(product2);
        productDAO.create(product3);
        
        // Search for "Coffee"
        List<Product> results = productDAO.searchByName("Coffee");
        assertEquals(2, results.size());
        
        // Search for "Tea"
        results = productDAO.searchByName("Tea");
        assertEquals(1, results.size());
        assertEquals("Tea", results.get(0).getName());
    }
    
    @Test
    void testFindAllActive() throws SQLException {
        // Create test products
        Product activeProduct = new Product("Active Product", new BigDecimal("1.00"));
        Product inactiveProduct = new Product("Inactive Product", new BigDecimal("2.00"));
        inactiveProduct.setActive(false);
        
        productDAO.create(activeProduct);
        productDAO.create(inactiveProduct);
        
        // Find all active products
        List<Product> activeProducts = productDAO.findAllActive();
        
        // Should only return active products
        assertEquals(1, activeProducts.size());
        assertEquals("Active Product", activeProducts.get(0).getName());
    }
    
    @Test
    void testUpdateProduct() throws SQLException {
        // Create a test product
        Product product = new Product("Original Name", new BigDecimal("10.00"));
        Product savedProduct = productDAO.create(product);
        
        // Update the product
        savedProduct.setName("Updated Name");
        savedProduct.setPrice(new BigDecimal("15.00"));
        
        Product updatedProduct = productDAO.update(savedProduct);
        
        // Verify update
        assertEquals("Updated Name", updatedProduct.getName());
        assertEquals(new BigDecimal("15.00"), updatedProduct.getPrice());
        
        // Verify in database
        Optional<Product> foundProduct = productDAO.findById(savedProduct.getId());
        assertTrue(foundProduct.isPresent());
        assertEquals("Updated Name", foundProduct.get().getName());
        assertEquals(new BigDecimal("15.00"), foundProduct.get().getPrice());
    }
    
    @Test
    void testCountActive() throws SQLException {
        // Initially should be 0
        assertEquals(0, productDAO.countActive());
        
        // Add some products
        productDAO.create(new Product("Product 1", new BigDecimal("1.00")));
        productDAO.create(new Product("Product 2", new BigDecimal("2.00")));
        
        Product inactiveProduct = new Product("Inactive", new BigDecimal("3.00"));
        inactiveProduct.setActive(false);
        productDAO.create(inactiveProduct);
        
        // Should count only active products
        assertEquals(2, productDAO.countActive());
    }
}
