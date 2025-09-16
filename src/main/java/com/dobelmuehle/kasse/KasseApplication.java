package com.dobelmuehle.kasse;

import com.dobelmuehle.kasse.config.AppConfig;
import com.dobelmuehle.kasse.database.DatabaseManager;
import com.dobelmuehle.kasse.service.DataSeedService;
import com.dobelmuehle.kasse.ui.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Main JavaFX Application class for DM Kasse POS System
 */
public class KasseApplication extends Application {
    
    private static final Logger logger = LoggerFactory.getLogger(KasseApplication.class);
    
    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Starting DM Kasse Application");
        
        try {
            // Initialize configuration
            AppConfig.getInstance().load();
            logger.info("Configuration loaded successfully");
            
            // Initialize database
            DatabaseManager.getInstance().initialize();
            logger.info("Database initialized successfully");
            
            // Seed demo data if needed
            DataSeedService dataSeedService = new DataSeedService();
            dataSeedService.seedDemoData();
            
            // Load main UI
            FXMLLoader fxmlLoader = new FXMLLoader(KasseApplication.class.getResource("/fxml/main-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1200, 800);
            
            // Configure stage
            stage.setTitle("DM Kasse - Point of Sale System v1.0.0");
            stage.setScene(scene);
            stage.setMinWidth(1000);
            stage.setMinHeight(700);
            stage.show();
            
            // Set up shutdown hook
            stage.setOnCloseRequest(event -> {
                logger.info("Application shutdown requested");
                shutdown();
            });
            
            logger.info("Application started successfully");
            
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            throw new RuntimeException("Application startup failed", e);
        }
    }
    
    private void shutdown() {
        try {
            // Save configuration
            AppConfig.getInstance().save();
            logger.info("Configuration saved");
            
            // Close database connections
            DatabaseManager.getInstance().close();
            logger.info("Database connections closed");
            
        } catch (Exception e) {
            logger.error("Error during application shutdown", e);
        }
    }
    
    public static void main(String[] args) {
        logger.info("DM Kasse POS System starting...");
        launch();
    }
}
