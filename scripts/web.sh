#!/bin/bash
# Run the web version with real HTML tables
# Opens browser automatically at http://localhost:8080

cd "$(dirname "$0")/.."
./gradlew :composeApp:jsBrowserDevelopmentRun
