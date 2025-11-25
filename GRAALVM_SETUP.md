# GraalVM Setup Guide

This guide explains how to set up and use GraalVM with this Iceberg demo project.

## Installation

### macOS (via Homebrew - Recommended)

```bash
# Install GraalVM JDK 25
brew install --cask graalvm-jdk25

# Verify installation
/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home/bin/java -version
```

### Manual Installation

Follow the official guide: https://www.graalvm.org/latest/getting-started/macos/

## Configuration

### Quick Setup (Recommended)

Run the setup script:

```bash
source setup-graalvm.sh
```

This will:
- Set `JAVA_HOME` to GraalVM
- Add GraalVM to `PATH`
- Install native-image component (if needed)
- Verify the installation

### Manual Setup

1. **Set JAVA_HOME**:
   ```bash
   export JAVA_HOME="/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home"
   export PATH="$JAVA_HOME/bin:$PATH"
   ```

2. **Install Native Image**:
   ```bash
   gu install native-image
   ```

3. **Verify**:
   ```bash
   java -version        # Should show "GraalVM"
   native-image --version
   ```

### Permanent Setup

Add to your `~/.zshrc` (or `~/.bash_profile`):

```bash
export JAVA_HOME="/Library/Java/JavaVirtualMachines/graalvm-jdk-25.0.1+8.1/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
```

Then reload:
```bash
source ~/.zshrc
```

## Building Native Images

### Build All Modules

```bash
./build-native-images.sh
```

This script:
1. Ensures GraalVM is configured
2. Builds all JARs with Maven
3. Creates native images for all maintenance modules
4. Reports file sizes

### Build Individual Module

```bash
# Build JAR first
mvn clean package -DskipTests

# Build native image
native-image \
    -jar iceberg-core-rewrite-data-files/target/iceberg-core-rewrite-data-files-1.0.0.jar \
    -H:Name=rewrite-data-files \
    -H:ReflectionConfigurationFiles=native-image-configs/reflect-config.json \
    --no-fallback
```

## Current Versions

- **GraalVM**: 25.0.1+8.1 (JDK 25)
- **Native Image**: 8.1
- **Java**: 25

## Troubleshooting

### "native-image: command not found"

Install the native-image component:
```bash
gu install native-image
```

### "JAVA_HOME not set correctly"

Run the setup script:
```bash
source setup-graalvm.sh
```

### Build fails with reflection errors

Ensure `native-image-configs/reflect-config.json` is included:
```bash
native-image -H:ReflectionConfigurationFiles=native-image-configs/reflect-config.json ...
```

### Xcode command line tools required

On macOS, native-image requires Xcode command line tools:
```bash
xcode-select --install
```

## References

- [GraalVM Documentation](https://www.graalvm.org/latest/docs/)
- [Native Image Guide](https://www.graalvm.org/latest/reference-manual/native-image/)
- [GraalVM macOS Installation](https://www.graalvm.org/latest/getting-started/macos/)

