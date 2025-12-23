# Run Scripts

Simple scripts to launch the vote tabulator application.

## Desktop Version
```bash
./scripts/desktop.sh
```
- Launches the desktop application with hot reload
- Uses Compose UI (Column/Row with TextField editing)
- Persists data to `~/.vote-tabulator.json`

## Web Version
```bash
./scripts/web.sh
```
- Launches the web application in development mode
- Opens browser automatically at http://localhost:8080
- Uses real HTML `<table>` elements with `contentEditable` cells
- Persists data to browser LocalStorage

## Standalone HTML Version
```bash
./scripts/standalone.sh
```
- Builds a single standalone HTML file
- Creates `composeApp/build/dist/standalone.html` with all JS and CSS inlined
- Can be opened directly in any browser (no server required)
- Persists data to browser LocalStorage

## Clean Build Artifacts
```bash
./scripts/clean.sh
```
- Removes all generated build files
- Deletes: `build/`, `.gradle/`, `.kotlin/`, `kotlin-js-store/`
- Does not remove user data (`~/.vote-tabulator.json`)
- Run this to start fresh or free up disk space
