#!/usr/bin/env bash

# Simple run script for DM Kasse
# This script runs the application with proper JavaFX module path

set -e

echo "=== DM Kasse Run Script ==="

# Configuration
PROJECT_NAME="dm-kasse"
VERSION="1.0.0"
DIST_DIR="dist"
LIB_DIR="lib"

# Check if JAR exists
FAT_JAR="$DIST_DIR/$PROJECT_NAME-$VERSION-fat.jar"

if [ ! -f "$FAT_JAR" ]; then
    echo "JAR file not found: $FAT_JAR"
    echo "Please run ./build.sh first to build the application"
    exit 1
fi

echo "Starting DM Kasse..."
echo "JAR: $FAT_JAR"

# Run with JavaFX modules (required for Java 17+)
java --module-path "$LIB_DIR" \
     --add-modules javafx.controls,javafx.fxml \
     --add-exports javafx.base/com.sun.javafx.runtime=ALL-UNNAMED \
     -Djava.awt.headless=false \
     -Dfile.encoding=UTF-8 \
     -jar "$FAT_JAR" "$@"
