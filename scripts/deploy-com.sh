#!/bin/bash
# Deploy to pairwisevote.com S3 bucket

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
ENV_FILE="$PROJECT_ROOT/secrets/.env"
BUILD_DIR="$PROJECT_ROOT/composeApp/build/dist/js/productionExecutable"
S3_BUCKET="s3://pairwisevote.com"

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
./gradlew :composeApp:jsBrowserDistribution

# Verify build output exists
if [ ! -f "$BUILD_DIR/index.html" ]; then
    echo "Error: Build did not create $BUILD_DIR/index.html"
    exit 1
fi

# Add deployment timestamp to index.html
DEPLOY_TIME=$(date -u +"%Y-%m-%d %H:%M:%S UTC")
INDEX_FILE="$BUILD_DIR/index.html"
# Remove any existing deploy-time meta tags
sed -i.bak '/<meta name="deploy-time"/d' "$INDEX_FILE"
# Add new deploy-time meta tag
sed -i.bak "s|</head>|<meta name=\"deploy-time\" content=\"$DEPLOY_TIME\">\n</head>|" "$INDEX_FILE"
rm "$INDEX_FILE.bak"

echo "Deploying to $S3_BUCKET..."
aws s3 sync "$BUILD_DIR" "$S3_BUCKET" \
    --delete \
    --cache-control "public, max-age=3600" \
    --exclude "*.map" \
    --exclude ".DS_Store"

echo "Invalidating CloudFront cache..."
INVALIDATION_ID=$(aws cloudfront create-invalidation \
    --distribution-id E2I9MMCGMJ1ZXR \
    --paths "/*" \
    --query 'Invalidation.Id' \
    --output text)

echo "✓ Deployed to pairwisevote.com"
echo "✓ CloudFront invalidation created: $INVALIDATION_ID"
echo "Note: Changes will be visible in 1-5 minutes"
