#!/usr/bin/env bash

# Fixed build script for DM Kasse (without embedding JavaFX)
set -e

echo "=== DM Kasse Fixed Build Script ==="

# Configuration
PROJECT_NAME="dm-kasse"
VERSION="1.0.0"
MAIN_CLASS="com.dobelmuehle.kasse.KasseApplication"
SRC_DIR="src/main/java"
RESOURCES_DIR="src/main/resources"
BUILD_DIR="build"
LIB_DIR="lib"
DIST_DIR="dist"

# Create directories
mkdir -p $BUILD_DIR/classes
mkdir -p $LIB_DIR
mkdir -p $DIST_DIR

echo "Created build directories"

# Download dependencies (excluding JavaFX)
download_jar() {
    local url=$1
    local filename=$2
    
    if [ ! -f "$LIB_DIR/$filename" ]; then
        echo "Downloading $filename..."
        curl -L -o "$LIB_DIR/$filename" "$url"
    else
        echo "$filename already exists"
    fi
}

echo "Downloading non-JavaFX dependencies..."

# SQLite JDBC
download_jar "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/sqlite-jdbc-3.44.1.0.jar" "sqlite-jdbc-3.44.1.0.jar"

# SLF4J
download_jar "https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar" "slf4j-api-2.0.9.jar"
download_jar "https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar" "slf4j-simple-2.0.9.jar"

# Jackson JSON
download_jar "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.16.0/jackson-databind-2.16.0.jar" "jackson-databind-2.16.0.jar"
download_jar "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.16.0/jackson-core-2.16.0.jar" "jackson-core-2.16.0.jar"
download_jar "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.16.0/jackson-annotations-2.16.0.jar" "jackson-annotations-2.16.0.jar"

echo "Dependencies downloaded (JavaFX excluded)"

# Build classpath (without JavaFX)
echo "Building classpath..."
CLASSPATH=""
for jar in $LIB_DIR/*.jar; do
    if [ -z "$CLASSPATH" ]; then
        CLASSPATH="$jar"
    else
        CLASSPATH="$CLASSPATH:$jar"
    fi
done

echo "Compiling with external JavaFX..."
# We'll use nix-provided JavaFX for compilation
nix-shell -p openjdk17 openjfx17 --run "
    JAVAFX_PATH=\$(find /nix/store -name '*openjfx-modular-sdk*' -type d 2>/dev/null | head -1)
    if [ -n \"\$JAVAFX_PATH\" ] && [ -d \"\$JAVAFX_PATH/lib\" ]; then
        JAVAFX_LIB=\"\$JAVAFX_PATH/lib\"
        echo \"Found JavaFX at: \$JAVAFX_LIB\"
        find $SRC_DIR -name \"*.java\" -print0 | xargs -0 javac --module-path \"\$JAVAFX_LIB\" --add-modules javafx.controls,javafx.fxml -cp \"$CLASSPATH\" -d $BUILD_DIR/classes
    else
        echo \"JavaFX not found, compilation may fail\"
        find $SRC_DIR -name \"*.java\" -print0 | xargs -0 javac -cp \"$CLASSPATH\" -d $BUILD_DIR/classes
    fi
"

echo "Copying resources..."
if [ -d "$RESOURCES_DIR" ]; then
    cp -r $RESOURCES_DIR/* $BUILD_DIR/classes/
fi

echo "Creating JAR without JavaFX..."
cd $BUILD_DIR/classes

# Create manifest file
cat > manifest.mf << MANIFEST_EOF
Manifest-Version: 1.0
Main-Class: $MAIN_CLASS
Class-Path: $(ls ../../$LIB_DIR/*.jar | xargs -I {} basename {} | tr '\n' ' ')

MANIFEST_EOF

# Create JAR with manifest (without JavaFX)
jar cfm "../../$DIST_DIR/$PROJECT_NAME-$VERSION-no-javafx.jar" manifest.mf .

cd ../..

echo "Build completed successfully!"
echo "JAR file created: $DIST_DIR/$PROJECT_NAME-$VERSION-no-javafx.jar"
echo "This JAR requires JavaFX to be provided via module path"
