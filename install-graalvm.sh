#!/bin/bash
# GraalVM Installation Script for macOS
# Based on: https://www.graalvm.org/latest/getting-started/macos/

set -e

echo "============================================"
echo "GraalVM Installation Script"
echo "============================================"
echo ""

# Check if Homebrew is installed
if ! command -v brew &> /dev/null; then
    echo "❌ Homebrew is not installed."
    echo "   Install it from: https://brew.sh"
    exit 1
fi

echo "📦 Installing GraalVM JDK 25 via Homebrew..."
brew install --cask graalvm-jdk25

echo ""
echo "✅ GraalVM installed successfully!"
echo ""

# Set JAVA_HOME
export JAVA_HOME="/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

echo "🔧 Installing Native Image component..."
gu install native-image

echo ""
echo "✅ Native Image installed!"
echo ""

echo "📋 Verifying installation..."
echo ""
java -version
echo ""
native-image --version

echo ""
echo "============================================"
echo "✅ GraalVM Installation Complete!"
echo "============================================"
echo ""
echo "To make this permanent, add to ~/.zshrc:"
echo ""
echo "  export JAVA_HOME=\"/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home\""
echo "  export PATH=\"\$JAVA_HOME/bin:\$PATH\""
echo ""
echo "Then run: source ~/.zshrc"
echo ""
