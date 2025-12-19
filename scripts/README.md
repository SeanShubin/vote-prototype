# Run Scripts

Simple scripts to launch the vote tabulator application.

## Desktop Version
```bash
./scripts/run-desktop.sh
```
- Launches the desktop application with hot reload
- Uses Compose UI (Column/Row with TextField editing)
- Persists data to `~/.vote-tabulator.json`

## Web Version
```bash
./scripts/run-web.sh
```
- Launches the web application in development mode
- Opens browser automatically at http://localhost:8080
- Uses real HTML `<table>` elements with `contentEditable` cells
- Persists data to browser LocalStorage
