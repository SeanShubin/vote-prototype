#!/bin/bash
# Deploy to pairwisevote.org S3 bucket

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
ENV_FILE="$PROJECT_ROOT/secrets/.env"
BUILD_DIR="$PROJECT_ROOT/composeApp/build/dist/js/productionExecutable"
S3_BUCKET="s3://pairwisevote.org"

# Load AWS credentials
if [ ! -f "$ENV_FILE" ]; then
    echo "Error: $ENV_FILE not found"
    exit 1
fi

source "$ENV_FILE"

# Export for AWS CLI
export AWS_ACCESS_KEY_ID
export AWS_SECRET_ACCESS_KEY
export AWS_REGION

echo "Building production bundle..."
cd "$PROJECT_ROOT"
./gradlew :composeApp:jsBrowserProductionWebpack

echo "Deploying to $S3_BUCKET..."
aws s3 sync "$BUILD_DIR" "$S3_BUCKET" \
    --delete \
    --cache-control "public, max-age=3600" \
    --exclude "*.map" \
    --exclude ".DS_Store"

echo "✓ Deployed to pairwisevote.org"
echo "Note: CloudFront cache may take 5-15 minutes to update"
