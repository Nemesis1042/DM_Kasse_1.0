#!/usr/bin/env bash

# Simple build script for DM Kasse (without Maven)
# This script downloads dependencies and compiles the project manually

set -e

echo "=== DM Kasse Build Script ==="

# Configuration
PROJECT_NAME="dm-kasse"
VERSION="1.0.0"
MAIN_CLASS="com.dobelmuehle.kasse.KasseApplication"
SRC_DIR="src/main/java"
RESOURCES_DIR="src/main/resources"
TEST_SRC_DIR="src/test/java"
BUILD_DIR="build"
LIB_DIR="lib"
DIST_DIR="dist"

# Create directories
mkdir -p $BUILD_DIR/classes
mkdir -p $BUILD_DIR/test-classes
mkdir -p $LIB_DIR
mkdir -p $DIST_DIR

echo "Created build directories"

# Download dependencies if they don't exist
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

echo "Downloading dependencies..."

# JavaFX (platform-specific)
JAVAFX_VERSION="21.0.1"
OS=$(uname -s | tr '[:upper:]' '[:lower:]')
ARCH=$(uname -m)

case $OS in
    linux)
        JAVAFX_PLATFORM="linux"
        ;;
    darwin)
        JAVAFX_PLATFORM="mac"
        ;;
    mingw*|cygwin*|msys*)
        JAVAFX_PLATFORM="win"
        ;;
    *)
        JAVAFX_PLATFORM="linux"
        ;;
esac

# Download JavaFX (platform-specific)
download_jar "https://repo1.maven.org/maven2/org/openjfx/javafx-controls/$JAVAFX_VERSION/javafx-controls-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar" "javafx-controls-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar"
download_jar "https://repo1.maven.org/maven2/org/openjfx/javafx-fxml/$JAVAFX_VERSION/javafx-fxml-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar" "javafx-fxml-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar"
download_jar "https://repo1.maven.org/maven2/org/openjfx/javafx-base/$JAVAFX_VERSION/javafx-base-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar" "javafx-base-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar"
download_jar "https://repo1.maven.org/maven2/org/openjfx/javafx-graphics/$JAVAFX_VERSION/javafx-graphics-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar" "javafx-graphics-$JAVAFX_VERSION-$JAVAFX_PLATFORM.jar"

# SQLite JDBC
download_jar "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.44.1.0/sqlite-jdbc-3.44.1.0.jar" "sqlite-jdbc-3.44.1.0.jar"

# SLF4J
download_jar "https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar" "slf4j-api-2.0.9.jar"
download_jar "https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar" "slf4j-simple-2.0.9.jar"

# Jackson JSON
download_jar "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.16.0/jackson-databind-2.16.0.jar" "jackson-databind-2.16.0.jar"
download_jar "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.16.0/jackson-core-2.16.0.jar" "jackson-core-2.16.0.jar"
download_jar "https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.16.0/jackson-annotations-2.16.0.jar" "jackson-annotations-2.16.0.jar"

# JUnit (for tests)
download_jar "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter/5.10.1/junit-jupiter-5.10.1.jar" "junit-jupiter-5.10.1.jar"
download_jar "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-api/5.10.1/junit-jupiter-api-5.10.1.jar" "junit-jupiter-api-5.10.1.jar"
download_jar "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-engine/5.10.1/junit-jupiter-engine-5.10.1.jar" "junit-jupiter-engine-5.10.1.jar"

echo "Dependencies downloaded"

# Build classpath
echo "Building classpath..."
CLASSPATH=""
for jar in $LIB_DIR/*.jar; do
    if [ -z "$CLASSPATH" ]; then
        CLASSPATH="$jar"
    else
        CLASSPATH="$CLASSPATH:$jar"
    fi
done

echo "Classpath: $CLASSPATH"

echo "Compiling main sources..."
# Compile main sources
find $SRC_DIR -name "*.java" -print0 | xargs -0 javac -cp "$CLASSPATH" -d $BUILD_DIR/classes

echo "Copying resources..."
# Copy resources
if [ -d "$RESOURCES_DIR" ]; then
    cp -r $RESOURCES_DIR/* $BUILD_DIR/classes/
fi

echo "Creating JAR..."
# Create JAR
cd $BUILD_DIR/classes

# Create manifest file
cat > manifest.mf << EOF
Manifest-Version: 1.0
Main-Class: $MAIN_CLASS
Class-Path: $(ls ../../$LIB_DIR/*.jar | xargs -I {} basename {} | tr '\n' ' ')

EOF

# Create JAR with manifest
jar cfm "../../$DIST_DIR/$PROJECT_NAME-$VERSION.jar" manifest.mf .

cd ../..

echo "Creating fat JAR..."
# Create fat JAR with all dependencies
cd $BUILD_DIR
mkdir -p fat-jar
cd fat-jar

# Extract all JARs
for jar in ../../$LIB_DIR/*.jar; do
    jar xf "$jar"
done

# Copy our classes
cp -r ../classes/* .

# Create manifest file for fat JAR
cat > fat-manifest.mf << EOF
Manifest-Version: 1.0
Main-Class: $MAIN_CLASS

EOF

# Create fat JAR with manifest
jar cfm "../../$DIST_DIR/$PROJECT_NAME-$VERSION-fat.jar" fat-manifest.mf .

cd ../..

echo "Build completed successfully!"
echo "JAR files created in $DIST_DIR/"
echo "- $PROJECT_NAME-$VERSION.jar (requires libs in classpath)"
echo "- $PROJECT_NAME-$VERSION-fat.jar (standalone)"
echo ""
echo "To run the application:"
echo "java -jar $DIST_DIR/$PROJECT_NAME-$VERSION-fat.jar"
