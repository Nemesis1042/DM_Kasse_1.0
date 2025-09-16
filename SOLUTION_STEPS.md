# JavaFX NixOS - Step-by-Step Solution

## The Problem
JavaFX applications cannot run on NixOS with the current build approach because:
1. The fat JAR breaks JavaFX's module system
2. Native libraries have glibc conflicts
3. Maven exec plugin doesn't have proper JavaFX configuration

## What You Need to Do Now

### Step 1: Add JavaFX to Your NixOS System
Add this to your NixOS configuration file (`/etc/nixos/configuration.nix`):

```nix
environment.systemPackages = with pkgs; [
  # ... your existing packages ...
  openjdk17
  openjfx17
  gtk3
  glib
  xorg.libX11
  xorg.libXext
  mesa
];
```

Then rebuild your system:
```bash
sudo nixos-rebuild switch
```

### Step 2: Use the JavaFX Maven Plugin Instead
Replace your current Maven run command with:

```bash
mvn javafx:run
```

This uses the JavaFX Maven plugin which properly handles module paths.

### Step 3: Alternative - Use the Fixed Run Script
If the Maven approach still doesn't work, use this simple script:

```bash
#!/run/current-system/sw/bin/bash
# Save as run-system.sh

echo "=== Running with System JavaFX ==="

# Build with Maven first
mvn clean compile

# Run with system JavaFX
java --module-path /usr/share/openjfx/lib \
     --add-modules javafx.controls,javafx.fxml \
     -Dprism.order=sw \
     -cp target/classes:$(find lib -name "*.jar" | grep -v javafx | tr '\n' ':') \
     com.dobelmuehle.kasse.KasseApplication
```

### Step 4: If System Approach Doesn't Work
Use nix-shell with proper JavaFX:

```bash
#!/run/current-system/sw/bin/bash
# Save as run-nix.sh

nix-shell -p openjdk17 openjfx17 gtk3 --run '
    JAVAFX_LIB=$(find /nix/store -name "*openjfx*" -path "*/lib" | head -1)
    
    if [ -z "$JAVAFX_LIB" ]; then
        echo "JavaFX not found in nix store"
        exit 1
    fi
    
    echo "Using JavaFX from: $JAVAFX_LIB"
    
    mvn clean compile
    
    java --module-path "$JAVAFX_LIB" \
         --add-modules javafx.controls,javafx.fxml \
         -Dprism.order=sw \
         -cp target/classes:$(find lib -name "*.jar" | grep -v javafx | tr "\n" ":") \
         com.dobelmuehle.kasse.KasseApplication
'
```

## Quick Test
Try this command right now to test if system JavaFX works:

```bash
mvn javafx:run
```

If that fails, try:
```bash
chmod +x run-system.sh && ./run-system.sh
```

## Why This Works
- Uses external JavaFX modules (not embedded in JAR)
- Proper module path configuration
- Software rendering for compatibility
- Avoids the fat JAR module system issues

The key is **never using the fat JAR** for JavaFX applications on NixOS.
