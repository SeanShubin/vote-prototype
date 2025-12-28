#!/bin/bash
# Deploy to both pairwisevote.org and pairwisevote.com

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "========================================="
echo "Deploying to pairwisevote.org"
echo "========================================="
"$SCRIPT_DIR/deploy-org.sh"

echo ""
echo "========================================="
echo "Deploying to pairwisevote.com"
echo "========================================="
"$SCRIPT_DIR/deploy-com.sh"

echo ""
echo "========================================="
echo "✓ Both deployments complete"
echo "========================================="
