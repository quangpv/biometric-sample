#!/bin/bash

# BiometricSample APK Build Script
# This script builds a debug APK for the BiometricSample Android application

set -e  # Exit on any error

echo "🔨 Building BiometricSample APK..."

# Check if we're in the correct directory
if [ ! -f "settings.gradle.kts" ]; then
    echo "❌ Error: Please run this script from the project root directory"
    exit 1
fi

# Clean previous builds
echo "🧹 Cleaning previous builds..."
./gradlew clean

# Build debug APK
echo "📱 Building debug APK..."
./gradlew assembleDebug

# Check if APK was created successfully
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$APK_PATH" ]; then
    echo "✅ APK built successfully!"
    echo "📁 APK location: $APK_PATH"
    
    # Get APK size
    APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
    echo "📊 APK size: $APK_SIZE"
    
    # Install APK if device is connected
    if command -v adb &> /dev/null; then
        DEVICES=$(adb devices | grep -v "List of devices" | grep "device$" | wc -l)
        if [ "$DEVICES" -gt 0 ]; then
            echo "📱 Installing APK to connected device..."
            adb install -r "$APK_PATH"
            echo "✅ APK installed successfully!"
        else
            echo "ℹ️  No devices connected. APK is ready for manual installation."
        fi
    else
        echo "ℹ️  ADB not found. APK is ready for manual installation."
    fi
else
    echo "❌ Error: APK was not created successfully"
    exit 1
fi

echo "🎉 Build process completed!"
