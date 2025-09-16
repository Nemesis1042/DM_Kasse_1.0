# How to Run DM Kasse

## 🚀 Quick Start Guide

### **Option 1: Using Maven (Recommended)**

If you have Maven installed:

```bash
# Build and run the application
mvn clean javafx:run
```

### **Option 2: Using the Run Script**

```bash
# Make the script executable
chmod +x run.sh

# Run the application
./run.sh
```

### **Option 3: Manual Build and Run**

```bash
# 1. Build the application
chmod +x build.sh
./build.sh

# 2. Run the JAR file
java -jar dist/dm-kasse-1.0.0-fat.jar
```

## 📋 Prerequisites

### **Required:**
- **Java 17 or higher** installed
- **Linux/Unix system** (the scripts are designed for Linux)

### **Optional:**
- **Maven** (for easier building and running)

## 🔧 Installation Steps

### **1. Check Java Version**
```bash
java -version
```
Make sure you have Java 17 or higher.

### **2. Clone/Download the Project**
Make sure you're in the project directory:
```bash
cd /home/arkatosh/Documents/Dobelmuehle/DM_Kasse_1.0
```

### **3. Run the Application**
Choose one of the options above.

## 🎯 What Happens When You Run

1. **Database Setup**: The application automatically creates a SQLite database in `data/kasse.db`
2. **Demo Data**: Sample products are automatically loaded
3. **UI Opens**: The main POS interface opens
4. **Ready to Use**: You can immediately start making sales

## 🛠️ Troubleshooting

### **If Maven is not found:**
```bash
# Install Maven (Ubuntu/Debian)
sudo apt update
sudo apt install maven

# Or use the build script instead
./build.sh
```

### **If Java is not found:**
```bash
# Install Java 17 (Ubuntu/Debian)
sudo apt update
sudo apt install openjdk-17-jdk
```

### **If the scripts don't work:**
```bash
# Make them executable
chmod +x build.sh run.sh

# Then try again
./run.sh
```

### **If JavaFX is missing:**
The build script automatically downloads JavaFX dependencies, so use:
```bash
./build.sh
java -jar dist/dm-kasse-1.0.0-fat.jar
```

## 📱 Using the Application

### **Main Features:**
1. **Search Products**: Type product names in the search field
2. **Add to Cart**: Double-click products to add them to the cart
3. **Complete Sale**: Click "Bezahlen" to complete a purchase
4. **Print Tickets**: Individual item tickets are printed automatically
5. **Settings**: Use the menu to configure printing and other options

### **Settings Configuration:**
- Go to **Menu → Einstellungen**
- Enable/disable receipt printing
- Enable/disable individual item tickets
- Configure printer settings

## 🎫 New Features

- ✅ **Individual Item Tickets**: Each item gets its own pickup ticket
- ✅ **Pfand Support**: Drinks automatically include deposit (0.25€)
- ✅ **Net Prices**: No tax calculations, prices are final
- ❌ **No Barcode**: Simple name-based search only

## 📞 Support

If you encounter issues:
1. Check the console output for error messages
2. Verify Java version is 17 or higher
3. Make sure you have write permissions in the project directory
4. Try the manual build process if scripts fail

## 🎉 Ready to Use!

The application is now ready for production use at Döbelmühle with all the requested modifications!
