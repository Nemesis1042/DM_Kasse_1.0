#!/run/current-system/sw/bin/bash

echo "=== DM Kasse Maven Solution for NixOS ==="
echo "Building and running with proper JavaFX module configuration..."

# Check if we should use the fixed POM
if [ -f "pom-fixed.xml" ]; then
    echo "Using fixed POM configuration..."
    POM_FILE="pom-fixed.xml"
else
    echo "Using original POM configuration..."
    POM_FILE="pom.xml"
fi

# Use nix-shell with Maven, OpenJDK 17, and JavaFX
nix-shell -p maven openjdk17 openjfx17 gtk3 glib xorg.libX11 xorg.libXext mesa --run "
    echo 'Setting up Maven environment with JavaFX...'
    
    # Find JavaFX modular SDK path
    JAVAFX_PATH=\$(find /nix/store -name '*openjfx-modular-sdk*' -type d 2>/dev/null | head -1)
    
    if [ -n \"\$JAVAFX_PATH\" ] && [ -d \"\$JAVAFX_PATH/lib\" ]; then
        JAVAFX_LIB=\"\$JAVAFX_PATH/lib\"
        echo \"Found JavaFX at: \$JAVAFX_LIB\"
    else
        echo \"ERROR: JavaFX modular SDK not found!\"
        echo \"Available JavaFX paths:\"
        find /nix/store -name '*openjfx*' -type d 2>/dev/null | head -5
        exit 1
    fi
    
    # Set environment for software rendering
    export PRISM_ORDER=sw
    export PRISM_VERBOSE=true
    export JAVAFX_MACOS=false
    
    # Maven options for JavaFX
    export MAVEN_OPTS=\"--add-modules javafx.controls,javafx.fxml --module-path \$JAVAFX_LIB\"
    
    echo \"Java version:\"
    java -version
    echo \"\"
    echo \"Maven version:\"
    mvn -version
    echo \"\"
    
    # Clean and compile
    echo \"Step 1: Clean and compile...\"
    mvn -f $POM_FILE clean compile
    
    if [ \$? -ne 0 ]; then
        echo \"ERROR: Compilation failed!\"
        exit 1
    fi
    
    # Package (creates regular JAR, not fat JAR)
    echo \"Step 2: Package application...\"
    mvn -f $POM_FILE package -DskipTests
    
    if [ \$? -ne 0 ]; then
        echo \"ERROR: Packaging failed!\"
        exit 1
    fi
    
    # Run with proper JavaFX module path
    echo \"Step 3: Running application with JavaFX modules...\"
    echo \"Command: java --module-path \$JAVAFX_LIB --add-modules javafx.controls,javafx.fxml -Dprism.order=sw -Djava.awt.headless=false -cp target/classes:target/lib/* com.dobelmuehle.kasse.KasseApplication\"
    echo \"\"
    
    java --module-path \"\$JAVAFX_LIB\" \
         --add-modules javafx.controls,javafx.fxml \
         -Dprism.order=sw \
         -Djava.awt.headless=false \
         -Dprism.verbose=true \
         -cp \"target/classes:target/lib/*\" \
         com.dobelmuehle.kasse.KasseApplication
"
