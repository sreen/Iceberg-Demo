#!/bin/bash
# Setup script to configure GraalVM for this project
# Based on: https://www.graalvm.org/latest/getting-started/macos/

set -e

GRAALVM_HOME="/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home"

echo "============================================"
echo "GraalVM Project Setup"
echo "============================================"
echo ""

# Check if GraalVM is installed
if [ ! -d "$GRAALVM_HOME" ]; then
    echo "❌ GraalVM not found at $GRAALVM_HOME"
    echo "   Please install GraalVM first:"
    echo "   brew install --cask graalvm-jdk25"
    exit 1
fi

echo "✓ GraalVM found at: $GRAALVM_HOME"
echo ""

# Set JAVA_HOME to GraalVM
export JAVA_HOME="$GRAALVM_HOME"
export PATH="$JAVA_HOME/bin:$PATH"

echo "📋 Current Java version:"
java -version 2>&1 | head -3
echo ""

# Check for native-image
if command -v native-image &> /dev/null; then
    echo "✓ Native Image installed:"
    native-image --version
else
    echo "⚠️  Native Image not found. Installing..."
    gu install native-image
    echo "✓ Native Image installed"
fi

echo ""
echo "============================================"
echo "✅ GraalVM Setup Complete!"
echo "============================================"
echo ""
echo "To make this permanent, add to ~/.zshrc:"
echo ""
echo "  export JAVA_HOME=\"$GRAALVM_HOME\""
echo "  export PATH=\"\$JAVA_HOME/bin:\$PATH\""
echo ""
echo "Then run: source ~/.zshrc"
echo ""
echo "To use in this terminal session, run:"
echo "  source setup-graalvm.sh"
echo ""
