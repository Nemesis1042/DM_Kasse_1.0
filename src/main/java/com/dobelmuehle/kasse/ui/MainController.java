package com.dobelmuehle.kasse.ui;

import com.dobelmuehle.kasse.config.AppConfig;
import com.dobelmuehle.kasse.dao.ProductDAO;
import com.dobelmuehle.kasse.dao.SaleDAO;
import com.dobelmuehle.kasse.model.Product;
import com.dobelmuehle.kasse.model.Sale;
import com.dobelmuehle.kasse.model.SaleItem;
import com.dobelmuehle.kasse.service.ReceiptPrintService;
import com.dobelmuehle.kasse.service.ItemTicketPrintService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Main controller for the POS interface
 */
public class MainController implements Initializable {
    
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");
    
    // DAOs and Services
    private ProductDAO productDAO;
    private SaleDAO saleDAO;
    private ReceiptPrintService receiptPrintService;
    private ItemTicketPrintService itemTicketPrintService;
    
    // Current sale
    private Sale currentSale;
    private ObservableList<SaleItem> cartItems;
    private ObservableList<Product> productList;
    
    // Timer for status updates
    private Timer statusTimer;
    
    // FXML Controls - Menu
    @FXML private MenuItem menuSettings;
    @FXML private MenuItem menuExit;
    @FXML private MenuItem menuNewSale;
    @FXML private MenuItem menuPrintReceipt;
    @FXML private MenuItem menuDailySales;
    @FXML private MenuItem menuProductReport;
    @FXML private MenuItem menuAbout;
    
    // FXML Controls - Product Search
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ListView<Product> productListView;
    
    // FXML Controls - Shopping Cart
    @FXML private TableView<SaleItem> cartTableView;
    @FXML private TableColumn<SaleItem, String> cartProductColumn;
    @FXML private TableColumn<SaleItem, Integer> cartQuantityColumn;
    @FXML private TableColumn<SaleItem, String> cartPriceColumn;
    @FXML private TableColumn<SaleItem, String> cartTotalColumn;
    @FXML private TableColumn<SaleItem, Void> cartActionColumn;
    @FXML private Button clearCartButton;
    
    // FXML Controls - Totals
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label totalLabel;
    
    // FXML Controls - Payment
    @FXML private ComboBox<String> paymentMethodComboBox;
    @FXML private HBox cashPaymentBox;
    @FXML private TextField cashReceivedField;
    @FXML private Label changeLabel;
    @FXML private Button payButton;
    @FXML private Button newSaleButton;
    
    // FXML Controls - Status Bar
    @FXML private Label statusLabel;
    @FXML private Label dateTimeLabel;
    @FXML private Label salesCountLabel;
    @FXML private Label dailyRevenueLabel;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Initializing MainController");
        
        try {
            // Initialize DAOs and Services
            productDAO = new ProductDAO();
            saleDAO = new SaleDAO();
            receiptPrintService = new ReceiptPrintService();
            itemTicketPrintService = new ItemTicketPrintService();
            
            // Initialize collections
            cartItems = FXCollections.observableArrayList();
            productList = FXCollections.observableArrayList();
            
            // Initialize UI components
            initializeProductSearch();
            initializeShoppingCart();
            initializePayment();
            initializeStatusBar();
            
            // Start new sale
            startNewSale();
            
            // Load initial data
            loadProducts();
            loadCategories();
            updateDailyStatistics();
            
            logger.info("MainController initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize MainController", e);
            showErrorAlert("Initialisierungsfehler", "Die Anwendung konnte nicht initialisiert werden: " + e.getMessage());
        }
    }
    
    private void initializeProductSearch() {
        // Set up product list view
        productListView.setItems(productList);
        productListView.setCellFactory(new Callback<ListView<Product>, ListCell<Product>>() {
            @Override
            public ListCell<Product> call(ListView<Product> param) {
                return new ListCell<Product>() {
                    @Override
                    protected void updateItem(Product product, boolean empty) {
                        super.updateItem(product, empty);
                        if (empty || product == null) {
                            setText(null);
                        } else {
                            setText(String.format("%s - %s €", 
                                product.getName(), 
                                CURRENCY_FORMAT.format(product.getPrice())));
                        }
                    }
                };
            }
        });
        
        // Set up category combo box
        categoryComboBox.getItems().add("Alle Kategorien");
        categoryComboBox.setValue("Alle Kategorien");
    }
    
    private void initializeShoppingCart() {
        // Set up table columns
        cartProductColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        cartQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        
        cartPriceColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(CURRENCY_FORMAT.format(cellData.getValue().getUnitPrice()) + " €"));
        
        cartTotalColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(CURRENCY_FORMAT.format(cellData.getValue().getTotalPrice()) + " €"));
        
        // Set up action column with remove button
        cartActionColumn.setCellFactory(new Callback<TableColumn<SaleItem, Void>, TableCell<SaleItem, Void>>() {
            @Override
            public TableCell<SaleItem, Void> call(TableColumn<SaleItem, Void> param) {
                return new TableCell<SaleItem, Void>() {
                    private final Button removeButton = new Button("Entfernen");
                    
                    {
                        removeButton.setOnAction(event -> {
                            SaleItem item = getTableView().getItems().get(getIndex());
                            removeFromCart(item);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(removeButton);
                        }
                    }
                };
            }
        });
        
        cartTableView.setItems(cartItems);
    }
    
    private void initializePayment() {
        // Set up payment methods
        paymentMethodComboBox.getItems().addAll("Bargeld", "Karte", "Überweisung");
        paymentMethodComboBox.setValue("Bargeld");
        
        // Show/hide cash payment fields based on payment method
        paymentMethodComboBox.setOnAction(event -> {
            boolean isCash = "Bargeld".equals(paymentMethodComboBox.getValue());
            cashPaymentBox.setVisible(isCash);
            cashPaymentBox.setManaged(isCash);
        });
        
        // Initially show cash payment fields
        cashPaymentBox.setVisible(true);
        cashPaymentBox.setManaged(true);
    }
    
    private void initializeStatusBar() {
        // Start timer for status updates
        statusTimer = new Timer(true);
        statusTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> updateDateTime());
            }
        }, 0, 1000); // Update every second
        
        updateDateTime();
    }
    
    private void startNewSale() {
        currentSale = new Sale();
        currentSale.setPaymentMethod("Bargeld");
        cartItems.clear();
        updateTotals();
        clearPaymentFields();
        setStatus("Neuer Verkauf gestartet");
    }
    
    private void loadProducts() {
        try {
            List<Product> products = productDAO.findAllActive();
            productList.clear();
            productList.addAll(products);
            logger.debug("Loaded {} products", products.size());
        } catch (SQLException e) {
            logger.error("Failed to load products", e);
            showErrorAlert("Fehler", "Produkte konnten nicht geladen werden: " + e.getMessage());
        }
    }
    
    private void loadCategories() {
        try {
            List<String> categories = productDAO.getAllCategories();
            categoryComboBox.getItems().clear();
            categoryComboBox.getItems().add("Alle Kategorien");
            categoryComboBox.getItems().addAll(categories);
            categoryComboBox.setValue("Alle Kategorien");
        } catch (SQLException e) {
            logger.error("Failed to load categories", e);
        }
    }
    
    private void updateTotals() {
        currentSale.recalculateTotals();
        
        BigDecimal subtotal = currentSale.getSubtotalAmount();
        BigDecimal tax = currentSale.getTaxAmount();
        BigDecimal total = currentSale.getTotalAmount();
        
        subtotalLabel.setText(CURRENCY_FORMAT.format(subtotal) + " €");
        taxLabel.setText(CURRENCY_FORMAT.format(tax) + " €");
        totalLabel.setText(CURRENCY_FORMAT.format(total) + " €");
        
        // Update pay button state
        payButton.setDisable(cartItems.isEmpty());
    }
    
    private void updateDailyStatistics() {
        try {
            SaleDAO.SalesStatistics stats = saleDAO.getTodayStatistics();
            salesCountLabel.setText("Verkäufe heute: " + stats.getSaleCount());
            
            if (stats.getTotalRevenue() != null) {
                dailyRevenueLabel.setText("Umsatz heute: " + CURRENCY_FORMAT.format(stats.getTotalRevenue()) + " €");
            } else {
                dailyRevenueLabel.setText("Umsatz heute: 0,00 €");
            }
        } catch (SQLException e) {
            logger.error("Failed to update daily statistics", e);
        }
    }
    
    private void updateDateTime() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
        dateTimeLabel.setText(dateTime);
    }
    
    private void setStatus(String message) {
        statusLabel.setText(message);
        logger.info("Status: {}", message);
    }
    
    private void clearPaymentFields() {
        cashReceivedField.clear();
        changeLabel.setText("0,00 €");
    }
    
    private void addToCart(Product product) {
        // Check if product is already in cart
        Optional<SaleItem> existingItem = cartItems.stream()
            .filter(item -> item.getProductId().equals(product.getId()))
            .findFirst();
        
        if (existingItem.isPresent()) {
            // Increase quantity
            SaleItem item = existingItem.get();
            item.increaseQuantity();
        } else {
            // Add new item
            SaleItem newItem = new SaleItem(product, 1);
            cartItems.add(newItem);
            currentSale.addItem(newItem);
        }
        
        updateTotals();
        setStatus("Produkt hinzugefügt: " + product.getName());
    }
    
    private void removeFromCart(SaleItem item) {
        cartItems.remove(item);
        currentSale.removeItem(item);
        updateTotals();
        setStatus("Produkt entfernt: " + item.getProductName());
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
    private void onSearchKeyReleased(KeyEvent event) {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadProducts();
            return;
        }
        
        try {
            // Search by name only (no barcode functionality)
            List<Product> searchResults = productDAO.searchByName(searchTerm);
            
            productList.clear();
            productList.addAll(searchResults);
            
        } catch (SQLException e) {
            logger.error("Search failed", e);
            showErrorAlert("Suchfehler", "Die Suche konnte nicht durchgeführt werden: " + e.getMessage());
        }
    }
    
    @FXML
    private void onSearchClicked() {
        onSearchKeyReleased(null);
    }
    
    @FXML
    private void onCategoryChanged() {
        String selectedCategory = categoryComboBox.getValue();
        
        try {
            List<Product> products;
            if ("Alle Kategorien".equals(selectedCategory)) {
                products = productDAO.findAllActive();
            } else {
                products = productDAO.findByCategory(selectedCategory);
            }
            
            productList.clear();
            productList.addAll(products);
            
        } catch (SQLException e) {
            logger.error("Category filter failed", e);
            showErrorAlert("Filterfehler", "Die Kategoriefilterung konnte nicht durchgeführt werden: " + e.getMessage());
        }
    }
    
    @FXML
    private void onProductSelected(MouseEvent event) {
        if (event.getClickCount() == 2) { // Double click
            Product selectedProduct = productListView.getSelectionModel().getSelectedItem();
            if (selectedProduct != null) {
                addToCart(selectedProduct);
            }
        }
    }
    
    @FXML
    private void onClearCartClicked() {
        cartItems.clear();
        currentSale.clearItems();
        updateTotals();
        setStatus("Warenkorb geleert");
    }
    
    @FXML
    private void onCashReceivedChanged() {
        String cashText = cashReceivedField.getText().replace(",", ".");
        try {
            BigDecimal cashReceived = new BigDecimal(cashText);
            BigDecimal total = currentSale.getTotalAmount();
            BigDecimal change = cashReceived.subtract(total);
            
            if (change.compareTo(BigDecimal.ZERO) >= 0) {
                changeLabel.setText(CURRENCY_FORMAT.format(change) + " €");
            } else {
                changeLabel.setText("Zu wenig!");
            }
        } catch (NumberFormatException e) {
            changeLabel.setText("0,00 €");
        }
    }
    
    @FXML
    private void onPayClicked() {
        if (cartItems.isEmpty()) {
            showErrorAlert("Fehler", "Der Warenkorb ist leer!");
            return;
        }
        
        try {
            // Set payment details
            currentSale.setPaymentMethod(paymentMethodComboBox.getValue());
            
            if ("Bargeld".equals(currentSale.getPaymentMethod())) {
                String cashText = cashReceivedField.getText().replace(",", ".");
                if (cashText.isEmpty()) {
                    showErrorAlert("Fehler", "Bitte geben Sie den erhaltenen Betrag ein!");
                    return;
                }
                
                BigDecimal cashReceived = new BigDecimal(cashText);
                if (cashReceived.compareTo(currentSale.getTotalAmount()) < 0) {
                    showErrorAlert("Fehler", "Der erhaltene Betrag ist zu gering!");
                    return;
                }
                
                currentSale.setPaymentReceived(cashReceived);
                currentSale.calculateChange();
            }
            
            // Save sale
            currentSale.setItems(List.copyOf(cartItems));
            Sale savedSale = saleDAO.create(currentSale);
            
            setStatus("Verkauf abgeschlossen: " + savedSale.getSaleNumber());
            
            // Print receipt if enabled
            boolean receiptPrinted = false;
            if (AppConfig.getInstance().isPrintReceiptEnabled()) {
                receiptPrinted = receiptPrintService.printReceipt(savedSale);
                if (!receiptPrinted) {
                    showErrorAlert("Druckfehler", "Der Beleg konnte nicht gedruckt werden. Bitte prüfen Sie die Druckereinstellungen.");
                }
            }
            
            // Print individual item tickets if enabled
            boolean itemTicketsPrinted = false;
            if (AppConfig.getInstance().isPrintItemTickets()) {
                itemTicketsPrinted = itemTicketPrintService.printItemTickets(savedSale.getItems(), savedSale.getSaleNumber());
                if (!itemTicketsPrinted) {
                    showErrorAlert("Druckfehler", "Die Ausgabe-Bons konnten nicht gedruckt werden. Bitte prüfen Sie die Druckereinstellungen.");
                }
            }
            
            // Show completion dialog
            String message = "Verkaufsnummer: " + savedSale.getSaleNumber() + 
                           "\nGesamtbetrag: " + CURRENCY_FORMAT.format(savedSale.getTotalAmount()) + " €";
            if (receiptPrinted) {
                message += "\n\nBeleg wurde gedruckt.";
            } else if (AppConfig.getInstance().isPrintReceiptEnabled()) {
                message += "\n\nBeleg konnte nicht gedruckt werden.";
            }
            
            if (itemTicketsPrinted) {
                message += "\nAusgabe-Bons wurden gedruckt.";
            } else if (AppConfig.getInstance().isPrintItemTickets()) {
                message += "\nAusgabe-Bons konnten nicht gedruckt werden.";
            }
            
            showInfoAlert("Verkauf abgeschlossen", message);
            
            // Update statistics
            updateDailyStatistics();
            
            // Start new sale
            startNewSale();
            
        } catch (Exception e) {
            logger.error("Payment failed", e);
            showErrorAlert("Zahlungsfehler", "Die Zahlung konnte nicht verarbeitet werden: " + e.getMessage());
        }
    }
    
    @FXML
    private void onNewSaleClicked() {
        if (!cartItems.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Neuer Verkauf");
            alert.setHeaderText("Warenkorb ist nicht leer");
            alert.setContentText("Möchten Sie wirklich einen neuen Verkauf starten? Der aktuelle Warenkorb wird geleert.");
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                startNewSale();
            }
        } else {
            startNewSale();
        }
    }
    
    // Menu Event Handlers
    
    @FXML
    private void onSettingsClicked() {
        try {
            // Load the settings dialog FXML
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/fxml/settings-dialog.fxml"));
            
            // Create the dialog stage
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Einstellungen");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(statusLabel.getScene().getWindow());
            dialogStage.setResizable(true);
            
            Scene scene = new Scene(loader.load(), 600, 500);
            dialogStage.setScene(scene);
            
            // Get the controller and set the dialog stage
            SettingsController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            
            // Show the dialog and wait for user response
            dialogStage.showAndWait();
            
            // Check if settings were saved
            if (controller.isOkClicked()) {
                setStatus("Einstellungen gespeichert");
                // Reload categories in case shop settings changed
                loadCategories();
            }
            
        } catch (Exception e) {
            logger.error("Failed to open settings dialog", e);
            showErrorAlert("Fehler", "Der Einstellungsdialog konnte nicht geöffnet werden: " + e.getMessage());
        }
    }
    
    @FXML
    private void onExitClicked() {
        Platform.exit();
    }
    
    @FXML
    private void onPrintReceiptClicked() {
        if (currentSale == null || currentSale.getId() == null) {
            showErrorAlert("Fehler", "Kein abgeschlossener Verkauf zum Drucken vorhanden.");
            return;
        }
        
        try {
            boolean success = receiptPrintService.printReceipt(currentSale);
            if (success) {
                showInfoAlert("Beleg gedruckt", "Der Beleg wurde erfolgreich gedruckt.");
            } else {
                showErrorAlert("Druckfehler", "Der Beleg konnte nicht gedruckt werden. Bitte prüfen Sie die Druckereinstellungen.");
            }
        } catch (Exception e) {
            logger.error("Failed to print receipt", e);
            showErrorAlert("Druckfehler", "Fehler beim Drucken: " + e.getMessage());
        }
    }
    
    @FXML
    private void onDailySalesClicked() {
        // TODO: Show daily sales report
        showInfoAlert("Tagesumsatz", "Tagesumsatzbericht wird in einer zukünftigen Version implementiert.");
    }
    
    @FXML
    private void onProductReportClicked() {
        // TODO: Show product report
        showInfoAlert("Produktbericht", "Produktbericht wird in einer zukünftigen Version implementiert.");
    }
    
    @FXML
    private void onAboutClicked() {
        showInfoAlert("Über DM Kasse", 
            "DM Kasse - Point of Sale System\n" +
            "Version 1.0.0\n\n" +
            "Entwickelt für Döbelmühle\n" +
            "© 2025");
    }
    
    // Cleanup
    public void shutdown() {
        if (statusTimer != null) {
            statusTimer.cancel();
        }
    }
}
