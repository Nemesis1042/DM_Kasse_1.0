package com.dobelmuehle.kasse.ui;

import com.dobelmuehle.kasse.config.AppConfig;
import com.dobelmuehle.kasse.service.ReceiptPrintService;
import com.dobelmuehle.kasse.service.ItemTicketPrintService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.text.DecimalFormat;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Settings dialog
 */
public class SettingsController implements Initializable {
    
    private static final Logger logger = LoggerFactory.getLogger(SettingsController.class);
    private static final DecimalFormat TAX_FORMAT = new DecimalFormat("0.00");
    
    private AppConfig appConfig;
    private ReceiptPrintService receiptPrintService;
    private ItemTicketPrintService itemTicketPrintService;
    private Stage dialogStage;
    private boolean okClicked = false;
    
    // FXML Controls - General Settings
    @FXML private TextField shopNameField;
    @FXML private TextArea shopAddressArea;
    @FXML private TextField taxRateField;
    @FXML private ComboBox<String> currencyComboBox;
    @FXML private ComboBox<String> languageComboBox;
    @FXML private ComboBox<String> themeComboBox;
    
    // FXML Controls - Feature Toggles
    @FXML private CheckBox printReceiptEnabledCheckBox;
    @FXML private CheckBox printItemTicketsCheckBox;
    
    // FXML Controls - Printer Settings
    @FXML private ComboBox<String> printerComboBox;
    @FXML private Button testPrintButton;
    
    // FXML Controls - Database Settings
    @FXML private TextField databasePathField;
    @FXML private Button browseDatabaseButton;
    
    // FXML Controls - Buttons
    @FXML private Button okButton;
    @FXML private Button cancelButton;
    @FXML private Button resetButton;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Initializing SettingsController");
        
        try {
            appConfig = AppConfig.getInstance();
            receiptPrintService = new ReceiptPrintService();
            itemTicketPrintService = new ItemTicketPrintService();
            
            initializeControls();
            loadCurrentSettings();
            
            logger.info("SettingsController initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize SettingsController", e);
            showErrorAlert("Initialisierungsfehler", "Die Einstellungen konnten nicht geladen werden: " + e.getMessage());
        }
    }
    
    private void initializeControls() {
        // Currency options
        currencyComboBox.getItems().addAll("EUR", "USD", "CHF", "GBP");
        
        // Language options
        languageComboBox.getItems().addAll("de", "en", "fr", "es");
        
        // Theme options
        themeComboBox.getItems().addAll("default", "dark", "light");
        
        // Load available printers
        loadAvailablePrinters();
        
        // Set up validation
        setupValidation();
    }
    
    private void loadAvailablePrinters() {
        try {
            List<String> printers = receiptPrintService.getAvailablePrinters();
            printerComboBox.getItems().clear();
            printerComboBox.getItems().add("(Systemstandard)");
            printerComboBox.getItems().addAll(printers);
        } catch (Exception e) {
            logger.warn("Failed to load available printers", e);
            printerComboBox.getItems().clear();
            printerComboBox.getItems().add("(Keine Drucker gefunden)");
        }
    }
    
    private void setupValidation() {
        // Tax rate validation
        taxRateField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*([.,]\\d*)?")) {
                taxRateField.setText(oldValue);
            }
        });
        
        // Shop name validation
        shopNameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 50) {
                shopNameField.setText(oldValue);
            }
        });
    }
    
    private void loadCurrentSettings() {
        // General settings
        shopNameField.setText(appConfig.getShopName());
        shopAddressArea.setText(appConfig.getShopAddress());
        taxRateField.setText(TAX_FORMAT.format(appConfig.getTaxRate() * 100)); // Convert to percentage
        currencyComboBox.setValue(appConfig.getCurrency());
        languageComboBox.setValue(appConfig.getSettings().getLanguage());
        themeComboBox.setValue(appConfig.getSettings().getTheme());
        
        // Feature toggles
        printReceiptEnabledCheckBox.setSelected(appConfig.isPrintReceiptEnabled());
        printItemTicketsCheckBox.setSelected(appConfig.isPrintItemTickets());
        
        // Printer settings
        String defaultPrinter = appConfig.getDefaultPrinter();
        if (defaultPrinter == null || defaultPrinter.isEmpty()) {
            printerComboBox.setValue("(Systemstandard)");
        } else {
            printerComboBox.setValue(defaultPrinter);
        }
        
        // Database settings
        databasePathField.setText(appConfig.getDatabasePath());
        
        // Enable/disable printer controls based on print setting
        updatePrinterControlsState();
    }
    
    private void updatePrinterControlsState() {
        boolean printEnabled = printReceiptEnabledCheckBox.isSelected();
        printerComboBox.setDisable(!printEnabled);
        testPrintButton.setDisable(!printEnabled);
    }
    
    private boolean validateSettings() {
        StringBuilder errors = new StringBuilder();
        
        // Validate shop name
        if (shopNameField.getText().trim().isEmpty()) {
            errors.append("- Shop-Name darf nicht leer sein\n");
        }
        
        // Validate tax rate
        try {
            String taxText = taxRateField.getText().replace(",", ".");
            double taxRate = Double.parseDouble(taxText);
            if (taxRate < 0 || taxRate > 100) {
                errors.append("- Steuersatz muss zwischen 0 und 100% liegen\n");
            }
        } catch (NumberFormatException e) {
            errors.append("- Ungültiger Steuersatz\n");
        }
        
        // Validate database path
        if (databasePathField.getText().trim().isEmpty()) {
            errors.append("- Datenbankpfad darf nicht leer sein\n");
        }
        
        if (errors.length() > 0) {
            showErrorAlert("Validierungsfehler", "Bitte korrigieren Sie folgende Fehler:\n\n" + errors.toString());
            return false;
        }
        
        return true;
    }
    
    private void saveSettings() {
        try {
            // General settings
            appConfig.setShopName(shopNameField.getText().trim());
            appConfig.setShopAddress(shopAddressArea.getText());
            
            // Convert percentage back to decimal
            String taxText = taxRateField.getText().replace(",", ".");
            double taxPercentage = Double.parseDouble(taxText);
            appConfig.setTaxRate(taxPercentage / 100.0);
            
            appConfig.setCurrency(currencyComboBox.getValue());
            appConfig.getSettings().setLanguage(languageComboBox.getValue());
            appConfig.getSettings().setTheme(themeComboBox.getValue());
            
            // Feature toggles
            appConfig.setPrintReceiptEnabled(printReceiptEnabledCheckBox.isSelected());
            appConfig.setPrintItemTickets(printItemTicketsCheckBox.isSelected());
            
            // Printer settings
            String selectedPrinter = printerComboBox.getValue();
            if ("(Systemstandard)".equals(selectedPrinter)) {
                appConfig.setDefaultPrinter("");
            } else {
                appConfig.setDefaultPrinter(selectedPrinter);
            }
            
            // Database settings
            appConfig.setDatabasePath(databasePathField.getText().trim());
            
            // Save to file
            appConfig.save();
            
            logger.info("Settings saved successfully");
            
        } catch (Exception e) {
            logger.error("Failed to save settings", e);
            showErrorAlert("Speicherfehler", "Die Einstellungen konnten nicht gespeichert werden: " + e.getMessage());
            throw new RuntimeException("Failed to save settings", e);
        }
    }
    
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Event Handlers
    
    @FXML
    private void onPrintReceiptEnabledChanged() {
        updatePrinterControlsState();
    }
    
    @FXML
    private void onTestPrintClicked() {
        try {
            boolean success = receiptPrintService.testPrint();
            if (success) {
                showInfoAlert("Testdruck", "Der Testdruck wurde erfolgreich ausgeführt.");
            } else {
                showErrorAlert("Testdruck fehlgeschlagen", "Der Testdruck konnte nicht ausgeführt werden. Bitte prüfen Sie die Druckereinstellungen.");
            }
        } catch (Exception e) {
            logger.error("Test print failed", e);
            showErrorAlert("Testdruck-Fehler", "Fehler beim Testdruck: " + e.getMessage());
        }
    }
    
    @FXML
    private void onBrowseDatabaseClicked() {
        // TODO: Implement file chooser for database path
        showInfoAlert("Datenbankpfad", "Dateiauswahl wird in einer zukünftigen Version implementiert.");
    }
    
    @FXML
    private void onOkClicked() {
        if (validateSettings()) {
            try {
                saveSettings();
                okClicked = true;
                dialogStage.close();
            } catch (Exception e) {
                // Error already shown in saveSettings()
            }
        }
    }
    
    @FXML
    private void onCancelClicked() {
        dialogStage.close();
    }
    
    @FXML
    private void onResetClicked() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Einstellungen zurücksetzen");
        alert.setHeaderText("Alle Einstellungen zurücksetzen?");
        alert.setContentText("Möchten Sie wirklich alle Einstellungen auf die Standardwerte zurücksetzen?");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                resetToDefaults();
            }
        });
    }
    
    private void resetToDefaults() {
        // Reset to default values
        shopNameField.setText("Döbelmühle");
        shopAddressArea.setText("Musterstraße 1\n12345 Musterstadt\nDeutschland");
        taxRateField.setText("19,00");
        currencyComboBox.setValue("EUR");
        languageComboBox.setValue("de");
        themeComboBox.setValue("default");
        
        printReceiptEnabledCheckBox.setSelected(true);
        printItemTicketsCheckBox.setSelected(true);
        
        printerComboBox.setValue("(Systemstandard)");
        databasePathField.setText("data/kasse.db");
        
        updatePrinterControlsState();
    }
    
    // Public methods
    
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }
    
    public boolean isOkClicked() {
        return okClicked;
    }
}
