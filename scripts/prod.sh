#!/bin/bash

cd "$(dirname "$0")/.."

# Convert markdown docs first to ensure latest changes
./scripts/convert-docs.sh

./gradlew :composeApp:jsBrowserDistribution
