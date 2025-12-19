#!/bin/bash
# Run the desktop version with hot reload enabled

cd "$(dirname "$0")/.."
./gradlew :composeApp:run
