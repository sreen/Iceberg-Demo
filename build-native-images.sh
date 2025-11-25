#!/bin/bash
# Build native images for all Iceberg maintenance modules
# Requires GraalVM with native-image component

set -e

# Ensure GraalVM is being used
GRAALVM_HOME="/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home"
if [ -d "$GRAALVM_HOME" ]; then
    export JAVA_HOME="$GRAALVM_HOME"
    export PATH="$JAVA_HOME/bin:$PATH"
    echo "Using GraalVM: $JAVA_HOME"
    java -version 2>&1 | head -1
    echo ""
fi

# Check for native-image
if ! command -v native-image &> /dev/null; then
    echo "❌ native-image not found. Installing..."
    gu install native-image
fi

echo "Building native images for Iceberg maintenance demos..."
echo "Native Image version: $(native-image --version 2>&1 | head -1)"
echo ""

# Build the project first
echo "Step 1: Building JARs..."
mvn clean package -DskipTests -q
echo "✓ JARs built"
echo ""

# Build native images
MODULES=("expire-snapshots" "rewrite-data-files" "rewrite-manifests" "remove-orphan-files")

for module in "${MODULES[@]}"; do
    echo "Building native image for iceberg-core-${module}..."
    native-image \
        --no-fallback \
        -H:ReflectionConfigurationFiles=native-image-configs/reflect-config.json \
        -H:IncludeResources=".*" \
        --initialize-at-build-time \
        -H:Name=iceberg-${module} \
        -jar iceberg-core-${module}/target/iceberg-core-${module}-1.0.0.jar > /dev/null 2>&1
    
    if [ -f "iceberg-${module}" ]; then
        SIZE=$(ls -lh iceberg-${module} | awk '{print $5}')
        echo "✓ Built iceberg-${module} (${SIZE})"
    else
        echo "✗ Failed to build iceberg-${module}"
    fi
done

echo ""
echo "Native images built successfully!"
echo ""
echo "Executables:"
ls -lh iceberg-* 2>/dev/null | grep -v ".jar" | grep -v "target" | awk '{print "  " $9 " (" $5 ")"}'

