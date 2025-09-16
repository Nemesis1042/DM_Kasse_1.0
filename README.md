# DM Kasse 1.0 - Point of Sale System

Ein modernes Kassensystem für die Döbelmühle, entwickelt mit JavaFX und SQLite.

## Features

- ✅ **Produktverwaltung**: Suche nach Name oder Barcode, Kategoriefilterung
- ✅ **Warenkorb**: Intuitive Produktauswahl und Mengenänderung
- ✅ **Zahlungsabwicklung**: Bargeld, Karte, Überweisung
- ✅ **Automatische Berechnung**: MwSt, Wechselgeld, Gesamtsummen
- ✅ **Tagesstatistiken**: Verkaufszahlen und Umsatz in Echtzeit
- ✅ **SQLite Datenbank**: Lokale Datenspeicherung mit automatischer Schema-Migration
- ✅ **Demo-Daten**: Automatisches Seeding mit Testprodukten
- ✅ **Konfigurierbar**: JSON-basierte Einstellungen mit Feature-Toggles
- 🔄 **Barcode-Scanner**: Optional aktivierbar (standardmäßig deaktiviert)
- 🔄 **Belegdruck**: Java Print Service Integration (geplant)
- 🔄 **Windows EXE**: Native Installer mit jpackage (geplant)

## Systemanforderungen

- **Java**: JDK 17 oder höher
- **Maven**: 3.8+ für Build-Prozess (optional - build.sh funktioniert ohne Maven)
- **Betriebssystem**: Windows, macOS, Linux
- **Speicher**: Mindestens 512 MB RAM
- **Festplatte**: 100 MB freier Speicherplatz

## Installation & Entwicklung

### Voraussetzungen installieren

```bash
# Java 21 installieren (Ubuntu/Debian)
sudo apt update
sudo apt install openjdk-21-jdk

# Maven installieren
sudo apt install maven

# Oder mit SDKMAN (empfohlen)
curl -s "https://get.sdkman.io" | bash
sdk install java 21.0.1-tem
sdk install maven
```

### Projekt klonen und starten

```bash
# Repository klonen
git clone git@github.com:Nemesis1042/DM_Kasse_1.0.git
cd DM_Kasse_1.0

# Mit Maven (falls verfügbar)
mvn clean install
mvn javafx:run

# Ohne Maven - mit Build-Script
./build.sh
./run.sh

# Oder direkt mit Java
java --module-path lib --add-modules javafx.controls,javafx.fxml -jar dist/dm-kasse-1.0.0-fat.jar
```

### Tests ausführen

```bash
# Alle Tests ausführen
mvn test

# Nur spezifische Tests
mvn test -Dtest=ProductDAOTest

# Test-Coverage Report
mvn jacoco:report
```

## Projektstruktur

```
DM_Kasse_1.0/
├── src/main/java/com/dobelmuehle/kasse/
│   ├── KasseApplication.java          # Hauptklasse
│   ├── config/                        # Konfiguration
│   │   ├── AppConfig.java            # Konfigurations-Manager
│   │   └── AppSettings.java          # Einstellungen-Datenklasse
│   ├── database/                      # Datenbank
│   │   └── DatabaseManager.java      # SQLite-Verwaltung
│   ├── model/                         # Datenmodelle
│   │   ├── Product.java              # Produkt-Entity
│   │   ├── Sale.java                 # Verkauf-Entity
│   │   └── SaleItem.java             # Verkaufsposition-Entity
│   ├── dao/                          # Data Access Objects
│   │   ├── ProductDAO.java           # Produkt-Datenzugriff
│   │   ├── SaleDAO.java              # Verkauf-Datenzugriff
│   │   └── SaleItemDAO.java          # Verkaufsposition-Datenzugriff
│   ├── service/                      # Business Logic
│   │   └── DataSeedService.java      # Demo-Daten Generator
│   └── ui/                           # Benutzeroberfläche
│       └── MainController.java       # Haupt-UI Controller
├── src/main/resources/
│   ├── fxml/main-view.fxml           # UI-Layout
│   └── simplelogger.properties       # Logging-Konfiguration
├── src/test/java/                    # Unit Tests
├── config/                           # Laufzeit-Konfiguration
│   └── app-config.json              # Anwendungseinstellungen
├── data/                            # Datenbank-Dateien
│   └── kasse.db                     # SQLite-Datenbank
└── logs/                            # Log-Dateien (optional)
```

## Konfiguration

Die Anwendung erstellt automatisch eine Konfigurationsdatei unter `config/app-config.json`:

```json
{
  "barcodeEnabled": false,
  "printReceiptEnabled": true,
  "shopName": "Döbelmühle",
  "shopAddress": "Musterstraße 1\n12345 Musterstadt\nDeutschland",
  "taxRate": 0.19,
  "currency": "EUR",
  "defaultPrinter": "",
  "databasePath": "data/kasse.db",
  "appVersion": "1.0.0",
  "language": "de",
  "theme": "default"
}
```

### Wichtige Einstellungen

- **barcodeEnabled**: Barcode-Scanner aktivieren/deaktivieren
- **shopName/shopAddress**: Geschäftsinformationen für Belege
- **taxRate**: Mehrwertsteuersatz (0.19 = 19%)
- **databasePath**: Pfad zur SQLite-Datenbank

## Verwendung

### Grundlegende Bedienung

1. **Produktsuche**: 
   - Name eingeben oder Barcode scannen
   - Kategorie-Filter verwenden
   - Doppelklick zum Hinzufügen

2. **Warenkorb**:
   - Produkte automatisch hinzugefügt
   - Mengen änderbar
   - Einzelne Artikel entfernbar

3. **Bezahlung**:
   - Zahlungsart wählen
   - Bei Bargeld: Erhaltenen Betrag eingeben
   - Wechselgeld wird automatisch berechnet

4. **Verkauf abschließen**:
   - "Bezahlen" klicken
   - Verkaufsnummer wird generiert
   - Statistiken werden aktualisiert

### Tastenkürzel

- **F1**: Neuer Verkauf
- **F2**: Warenkorb leeren
- **F3**: Produktsuche fokussieren
- **Enter**: In Suchfeld = Suche ausführen
- **Esc**: Aktuellen Vorgang abbrechen

### Demo-Daten

Die Anwendung erstellt automatisch Demo-Produkte in verschiedenen Kategorien:

- **Getränke**: Kaffee, Tee, Softdrinks
- **Snacks**: Croissants, Sandwiches, Obst
- **Süßwaren**: Schokolade, Gummibärchen
- **Medien**: Zeitungen, Magazine
- **Sonstiges**: Regenschirm, Schreibwaren

## Build & Deployment

### JAR-Datei erstellen

```bash
# Fat JAR mit allen Dependencies
mvn clean package

# Ausführbare JAR
java -jar target/dm-kasse-1.0.0.jar
```

### Windows EXE erstellen (geplant)

```bash
# Custom JRE erstellen
mvn clean package -Pjlink

# Windows Installer
mvn jpackage:jpackage -Pwindows
```

Die EXE wird unter `target/dist/` erstellt.

### Docker Container (optional)

```dockerfile
FROM openjdk:21-jre-slim
COPY target/dm-kasse-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## Datenbank

### Schema

Die SQLite-Datenbank enthält folgende Tabellen:

- **products**: Produktstammdaten
- **sales**: Verkaufstransaktionen  
- **sale_items**: Einzelne Verkaufspositionen
- **settings**: Laufzeit-Einstellungen
- **schema_version**: Versionsverwaltung

### Backup

```bash
# Datenbank sichern
cp data/kasse.db data/kasse_backup_$(date +%Y%m%d).db

# Oder mit SQLite
sqlite3 data/kasse.db ".backup data/backup.db"
```

### Migration

Das Schema wird automatisch bei Anwendungsstart aktualisiert. Manuelle Migration:

```sql
-- Neue Spalte hinzufügen
ALTER TABLE products ADD COLUMN new_field TEXT;

-- Version aktualisieren
INSERT INTO schema_version (version) VALUES (2);
```

## Logging

Logs werden über SLF4J Simple Logger ausgegeben:

```bash
# Log-Level ändern (simplelogger.properties)
org.slf4j.simpleLogger.defaultLogLevel=debug

# In Datei loggen
org.slf4j.simpleLogger.logFile=logs/kasse.log
```

## Troubleshooting

### Häufige Probleme

**Anwendung startet nicht**
```bash
# Java-Version prüfen
java -version

# JavaFX verfügbar?
java --list-modules | grep javafx
```

**Datenbank-Fehler**
```bash
# Berechtigungen prüfen
ls -la data/
chmod 755 data/
chmod 644 data/kasse.db
```

**UI wird nicht angezeigt**
```bash
# Display-Variable setzen (Linux)
export DISPLAY=:0

# Headless-Modus deaktivieren
java -Djava.awt.headless=false -jar target/dm-kasse-1.0.0.jar
```

### Debug-Modus

```bash
# Ausführliche Logs
java -Dorg.slf4j.simpleLogger.defaultLogLevel=debug -jar target/dm-kasse-1.0.0.jar

# JavaFX Debug
java -Djavafx.verbose=true -jar target/dm-kasse-1.0.0.jar
```

## Entwicklung

### Code-Style

- **Java**: Oracle Code Conventions
- **Formatierung**: 4 Spaces, keine Tabs
- **Kommentare**: Javadoc für öffentliche APIs
- **Tests**: JUnit 5, mindestens 80% Coverage

### Git Workflow

```bash
# Feature Branch
git checkout -b feature/neue-funktion
git commit -m "feat: neue Funktion implementiert"
git push origin feature/neue-funktion

# Pull Request erstellen
# Nach Review: Merge in main
```

### Commit Messages

```
feat: neue Funktion hinzugefügt
fix: Bug in Zahlungsabwicklung behoben
docs: README aktualisiert
test: Unit Tests für ProductDAO
refactor: Code-Struktur verbessert
```

## Roadmap

### Version 1.1 (geplant)
- [ ] Belegdruck-Funktionalität
- [ ] Einstellungs-Dialog
- [ ] Verkaufsberichte
- [ ] Produktverwaltung-UI

### Version 1.2 (geplant)
- [ ] Barcode-Scanner Integration
- [ ] Kundenverwaltung
- [ ] Rabatt-System
- [ ] Export-Funktionen

### Version 2.0 (Zukunft)
- [ ] Web-Interface
- [ ] Multi-User Support
- [ ] Cloud-Synchronisation
- [ ] Mobile App

## Support

Bei Fragen oder Problemen:

1. **Issues**: GitHub Issues verwenden
2. **Dokumentation**: Diese README und Code-Kommentare
3. **Logs**: Debug-Logs aktivieren und mitschicken
4. **System-Info**: Java-Version, OS, Hardware

## Lizenz

Dieses Projekt ist für die interne Verwendung bei Döbelmühle entwickelt.

## Changelog

### v1.0.0 (2025-01-16)
- ✅ Grundlegende POS-Funktionalität
- ✅ SQLite-Datenbank mit Auto-Migration
- ✅ JavaFX-Benutzeroberfläche
- ✅ Demo-Daten und Tests
- ✅ Konfigurationssystem
- ✅ Logging-Integration

---

**Entwickelt mit ❤️ für Döbelmühle**
