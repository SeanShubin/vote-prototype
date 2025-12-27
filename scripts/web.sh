#!/bin/bash
# Run the web version with real HTML tables
# Opens browser automatically at http://localhost:8080

cd "$(dirname "$0")/.."

# Convert markdown docs first to ensure latest changes
./scripts/convert-docs.sh

./gradlew :composeApp:jsBrowserDevelopmentRun
