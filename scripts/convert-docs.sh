#!/bin/bash
# Convert docs/schulze.md to HTML for web deployment

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
MD_FILE="$PROJECT_ROOT/composeApp/src/webMain/resources/content/schulze.md"
OUTPUT_FILE="$PROJECT_ROOT/composeApp/src/webMain/resources/methodology.html"

# Check if marked is installed
if ! command -v npx &> /dev/null; then
    echo "Error: npx not found. Please install Node.js"
    exit 1
fi

# Convert markdown to HTML using marked-cli
echo "Converting $MD_FILE to HTML..."

# Create HTML with wrapper
cat > "$OUTPUT_FILE" << 'EOF'
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Schulze Voting Method</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
            line-height: 1.6;
            max-width: 800px;
            margin: 40px auto;
            padding: 0 20px;
            color: #333;
        }
        .nav-header {
            position: sticky;
            top: 0;
            background: white;
            padding: 10px 0;
            border-bottom: 2px solid #3498db;
            margin-bottom: 20px;
            z-index: 100;
        }
        .back-link {
            display: inline-block;
            padding: 8px 16px;
            background: #3498db;
            color: white;
            text-decoration: none;
            border-radius: 4px;
            font-weight: 500;
        }
        .back-link:hover {
            background: #2980b9;
            text-decoration: none;
        }
        h1, h2, h3 {
            color: #2c3e50;
            margin-top: 1.5em;
        }
        h1 {
            border-bottom: 2px solid #3498db;
            padding-bottom: 0.3em;
        }
        h2 {
            border-bottom: 1px solid #bdc3c7;
            padding-bottom: 0.2em;
        }
        code {
            background: #f4f4f4;
            padding: 2px 6px;
            border-radius: 3px;
            font-family: 'Courier New', monospace;
        }
        pre {
            background: #f4f4f4;
            padding: 15px;
            border-radius: 5px;
            overflow-x: auto;
        }
        pre code {
            display: block;
            white-space: pre;
        }
        pre code:first-line {
            text-indent: 0;
        }
        blockquote {
            border-left: 4px solid #3498db;
            padding-left: 20px;
            margin-left: 0;
            color: #555;
            font-style: italic;
        }
        a {
            color: #3498db;
            text-decoration: none;
        }
        a:hover {
            text-decoration: underline;
        }
        ul, ol {
            padding-left: 30px;
        }
        li {
            margin: 0.5em 0;
        }
    </style>
</head>
<body>
<div class="nav-header">
    <a href="index.html" class="back-link">← Back to Vote Tabulator</a>
</div>
EOF

# Convert markdown and append to HTML
npx marked < "$MD_FILE" >> "$OUTPUT_FILE"

# Close HTML tags
cat >> "$OUTPUT_FILE" << 'EOF'
</body>
</html>
EOF

echo "✓ Converted to $OUTPUT_FILE"
