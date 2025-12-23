#!/bin/bash

# Navigate to project root (one level up from scripts directory)
cd "$(dirname "$0")/.."

echo "Cleaning generated files..."

# Remove build directories
if [ -d "build" ]; then
    echo "  Removing build/"
    rm -rf build
fi

if [ -d "composeApp/build" ]; then
    echo "  Removing composeApp/build/"
    rm -rf composeApp/build
fi

# Remove Gradle cache
if [ -d ".gradle" ]; then
    echo "  Removing .gradle/"
    rm -rf .gradle
fi

# Remove Kotlin cache
if [ -d ".kotlin" ]; then
    echo "  Removing .kotlin/"
    rm -rf .kotlin
fi

# Remove Kotlin/JS store
if [ -d "kotlin-js-store" ]; then
    echo "  Removing kotlin-js-store/"
    rm -rf kotlin-js-store
fi

# Remove IntelliJ IDEA project files (optional - uncomment if desired)
# if [ -d ".idea" ]; then
#     echo "  Removing .idea/"
#     rm -rf .idea
# fi

echo "✓ Clean complete!"
