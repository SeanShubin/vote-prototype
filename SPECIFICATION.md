# Vote Tabulator Application Specification

## 1. Overview

### 1.1 Purpose
A cross-platform application for conducting ranked-choice voting using the Schulze method (also known as the Beatpath method). The application allows users to define candidates, record votes with preference rankings, and automatically compute election results.

### 1.2 Platforms
- **Desktop**: Native application for macOS, Windows, Linux (JVM-based)
- **Web Browser**: Interactive web application (Kotlin/JS)
- **Standalone HTML**: Single-file HTML deployment (no server required)

### 1.3 Key Features
- Spreadsheet-style inline editing for candidates and votes
- Real-time validation and result computation
- Persistent storage (file-based on desktop, LocalStorage on web)
- Automatic data synchronization across sessions
- Mobile-friendly input controls
- Duplicate candidate detection and intelligent reordering

## 2. Domain Model

### 2.1 Candidate
Represents a person or option in the election.

**Fields:**
- `id: String` - Unique identifier (user-defined, e.g., "a", "alice", "1")
- `name: String` - Human-readable name (optional, e.g., "Alice Smith")

**Constraints:**
- ID must be unique among all candidates
- Blank candidates are allowed (for editing convenience) but excluded from computation

**Serialization:**
```json
{
  "id": "alice",
  "name": "Alice Smith"
}
```

### 2.2 Vote
Represents a ballot with a quantity (weight) and ranked preferences.

**Fields:**
- `quantity: Int` - Number of identical ballots (must be ≥ 0)
- `preferenceOrder: List<String>` - Ordered list of candidate IDs (most preferred first)

**Constraints:**
- Quantity cannot be negative
- Preference order length must match the number of candidates
- Blank entries ("") are allowed in preference order
- Duplicate candidate IDs within a single vote are allowed but the last occurrence takes precedence

**Serialization:**
```json
{
  "quantity": 5,
  "preferenceOrder": ["alice", "bob", "carol", "", ""]
}
```

**Derived Properties:**
- `totalVotes: Int` - Sum of all vote quantities across all votes

### 2.3 Application State
The complete persisted state of the application.

**Fields:**
- `candidates: List<Candidate>` - All candidates
- `votes: List<Vote>` - All votes

**Serialization:**
```json
{
  "candidates": [
    {"id": "alice", "name": "Alice Smith"},
    {"id": "bob", "name": "Bob Jones"}
  ],
  "votes": [
    {"quantity": 5, "preferenceOrder": ["alice", "bob"]},
    {"quantity": 3, "preferenceOrder": ["bob", "alice"]}
  ]
}
```

## 3. Vote Tabulation Algorithm

### 3.1 Method
Schulze method (Beatpath/CSSD) as described in Markus Schulze's paper "A New Monotonic, Clone-Independent, Reversal Symmetric, and Condorcet-Consistent Single-Winner Election Method".

### 3.2 Algorithm Steps

#### 3.2.1 Validation
Before computation, validate:
1. All candidate IDs in votes exist in the candidates list
2. If validation fails, display error messages and skip computation

**Error Format:**
- "At vote position {N}, candidate id at {M} does not match a candidate"
  - N = 1-indexed vote row number
  - M = 1-indexed preference column number

#### 3.2.2 Preference Matrix Construction
For each pair of candidates (a, b):
- Count votes where candidate `a` appears before candidate `b` in preference order
- Store in matrix: `preferences[a][b] = count`
- Ignore blank entries in preference order

#### 3.2.3 Strongest Path Computation
Use Floyd-Warshall algorithm variant:
```
strongestPaths[i][j] = preferences[i][j]

for k in candidates:
  for i in candidates:
    for j in candidates:
      strongestPaths[i][j] = max(
        strongestPaths[i][j],
        min(strongestPaths[i][k], strongestPaths[k][j])
      )
```

#### 3.2.4 Ranking Determination
For each pair (a, b):
- If `strongestPaths[a][b] > strongestPaths[b][a]`, then `a` beats `b`
- Count wins for each candidate
- Rank candidates by win count (descending)
- Ties result in same rank

### 3.3 Output Data Structures

#### 3.3.1 Preferences Table
Matrix showing head-to-head vote counts.
- Format: `Map<Pair<String, String>, Int>`
- Key: Pair of candidate IDs (from, to)
- Value: Number of voters preferring `from` over `to`

#### 3.3.2 Strongest Paths Table
Matrix showing strongest paths between candidates.
- Format: `Map<Pair<String, String>, Int>`
- Key: Pair of candidate IDs (from, to)
- Value: Strength of strongest path from `from` to `to`

#### 3.3.3 Placings Table
Final ranking of candidates.
- Format: `Map<String, Int>`
- Key: Candidate ID
- Value: Place (1 = winner, higher numbers = lower ranks)

### 3.4 Sample Data
**Candidates:**
```
id: a, name: Alice
id: b, name: Bob
id: c, name: Carol
id: d, name: Dave
id: e, name: Eve
```

**Votes:**
```
quantity: 5, preferences: [a, c, b, e, d]
quantity: 5, preferences: [a, d, e, c, b]
quantity: 8, preferences: [b, e, d, a, c]
quantity: 3, preferences: [c, a, b, e, d]
quantity: 7, preferences: [c, a, e, b, d]
quantity: 2, preferences: [c, b, a, d, e]
quantity: 7, preferences: [d, c, e, b, a]
quantity: 8, preferences: [e, b, a, d, c]
```

## 4. User Interface

### 4.1 Application Layout

```
┌─────────────────────────────────────────┐
│ Vote Tabulator                          │
├─────────────────────────────────────────┤
│ [Clear All Data] [Load Sample Data]     │
├─────────────────────────────────────────┤
│ Candidates (N)                          │
│ ┌─────────────────────────────────────┐ │
│ │ id    │ name            │ [×]       │ │
│ ├───────┼─────────────────┼───────────┤ │
│ │ alice │ Alice Smith     │ [×]       │ │
│ │ bob   │ Bob Jones       │ [×]       │ │
│ │       │                 │           │ │ ← Blank row
│ └─────────────────────────────────────┘ │
├─────────────────────────────────────────┤
│ Votes (Total: M)                        │
│ ┌─────────────────────────────────────┐ │
│ │qty│ 1st │ 2nd │ 3rd │ ...│ [×]     │ │
│ ├───┼─────┼─────┼─────┼────┼─────────┤ │
│ │ 5 │alice│ bob │     │    │ [×]     │ │
│ │ 3 │ bob │alice│     │    │ [×]     │ │
│ │   │     │     │     │    │         │ │ ← Blank row
│ └─────────────────────────────────────┘ │
├─────────────────────────────────────────┤
│ Errors (if any)                         │
│ • At vote position 1, candidate id...  │
├─────────────────────────────────────────┤
│ Placings                                │
│ ┌─────────────────────────────────────┐ │
│ │ Place │ Candidate │ Wins            │ │
│ ├───────┼───────────┼─────────────────┤ │
│ │   1   │  alice    │  3              │ │
│ └─────────────────────────────────────┘ │
├─────────────────────────────────────────┤
│ Preferences                             │
│ (Matrix showing head-to-head counts)    │
├─────────────────────────────────────────┤
│ Strongest Paths                         │
│ (Matrix showing strongest path values)  │
└─────────────────────────────────────────┘
```

### 4.2 Interactive Elements

#### 4.2.1 Action Buttons
**Clear All Data:**
- Red button (background: #dc2626)
- Removes all candidates and votes
- No confirmation dialog (data is auto-saved)

**Load Sample Data:**
- Blue button (background: #2563eb)
- Loads predefined sample data (see section 3.4)
- Overwrites existing data

#### 4.2.2 Candidates Table

**Columns:**
1. `id` - Text input, unique identifier
2. `name` - Text input, display name
3. Delete button - Red "×" button

**Editing Behavior:**
- Click any cell to edit inline
- Tab/Enter moves to next cell
- Always show one blank row at bottom
- When blank row is edited, a new blank row appears below
- Empty candidates (blank id AND blank name) are automatically removed (except the last blank row)
- Deleting a candidate immediately removes it and updates votes table

**Desktop Implementation:**
- Material3 TextField for text input
- OutlinedButton for delete with red color scheme

**Web Implementation:**
- HTML `<table>` with `contenteditable="true"` cells
- HTML `<button>` for delete with inline CSS styling

#### 4.2.3 Votes Table

**Columns:**
1. `quantity` - Number spinner (increment/decrement buttons)
2. `1st`, `2nd`, `3rd`, ... `Nth` - Dropdown selectors for candidates (N = number of candidates)
3. Delete button - Red "×" button

**Number Spinner (Quantity Column):**
- Display current value in center
- "−" button on left (decrements, minimum 0)
- "+" button on right (increments)
- Mobile-friendly touch targets

**Candidate Dropdowns (Preference Columns):**
- Show options as: `{id} - {name}` (e.g., "alice - Alice Smith")
- Store only the candidate ID as the value
- Include blank option at top (allows deselecting)
- If candidate has no name, show only ID

**Dynamic Column Behavior:**
- Number of preference columns equals number of candidates
- When candidates are added/removed, preference columns adjust automatically
- When a candidate is deleted, their ID is removed from all votes

**Duplicate Candidate Handling:**
When selecting a candidate that already exists in the same vote row:
- The duplicate "slides" to the new position
- Values between the old and new position shift to fill the gap

**Examples:**
```
Initial: [a, b, c, d, e]
Change position 2 (c) to "a":
Result: [b, c, a, d, e]
Explanation: Original "a" moves right, "b" and "c" slide left

Initial: [a, b, c, d, e]
Change position 2 (c) to "d":
Result: [a, b, d, c, e]
Explanation: "d" moves left, "c" slides right

Initial: [a, b, c, d, e]
Change position 0 (a) to "d":
Result: [d, a, b, c, e]
Explanation: "d" moves to front, "a", "b", "c" slide right
```

**Editing Behavior:**
- Always show one blank row at bottom
- When blank row is edited, a new blank row appears below
- Empty votes (quantity = 0 and all preferences blank) are automatically removed (except the last blank row)

#### 4.2.4 Results Display

**Conditional Rendering:**
- If validation errors exist: Show errors only
- If no errors: Show all three result tables

**Error Display:**
- Red heading: "Errors" (color: #dc2626)
- Each error on separate line in red text

**Placings Table:**
- Columns: Place, Candidate (show id and name), Wins
- Sorted by place (ascending)
- If candidates have same win count, they share the same place

**Preferences Table:**
- Square matrix with candidate IDs as row/column headers
- Cell [i,j] shows: "Number of voters preferring candidate i over candidate j"
- Diagonal cells are not meaningful (candidate vs itself)

**Strongest Paths Table:**
- Square matrix with candidate IDs as row/column headers
- Cell [i,j] shows: "Strength of strongest path from candidate i to candidate j"
- Used to determine final rankings

### 4.3 Real-time Updates
- Results recompute automatically when candidates or votes change
- No "Calculate" or "Submit" button required
- Debounced auto-save (500ms delay) prevents excessive persistence operations

## 5. Persistence

### 5.1 Desktop (JVM)
**Storage Location:** `~/.vote-tabulator.json` (user's home directory)

**Format:** JSON with pretty printing

**Behavior:**
- Auto-save on data change (500ms debounce)
- Auto-load on application start
- If file doesn't exist or is corrupt, start with empty state

### 5.2 Web (Browser)
**Storage Location:** `localStorage` with key `"vote-tabulator-state"`

**Format:** JSON string

**Behavior:**
- Auto-save on data change (500ms debounce)
- Auto-load on page load
- If key doesn't exist or is corrupt, start with empty state
- Subject to browser storage limits (typically 5-10 MB)

### 5.3 Standalone HTML
Same as Web (uses browser LocalStorage)

## 6. Architecture

### 6.1 Technology Stack

**Build System:**
- Gradle 8.10
- Kotlin 2.2.21
- Compose Multiplatform 1.9.3

**UI Frameworks:**
- Desktop: Compose for Desktop (Material3)
- Web: Compose HTML (DOM-based)

**State Management:**
- Kotlin Coroutines with StateFlow
- Reactive streams with `combine()` operator

**Serialization:**
- kotlinx.serialization 1.7.3 (JSON)

### 6.2 Source Structure

```
composeApp/
├── src/
│   ├── commonMain/
│   │   ├── kotlin/com/example/demo/
│   │   │   ├── AppConfig.kt
│   │   │   ├── model/
│   │   │   │   ├── Candidate.kt
│   │   │   │   ├── Vote.kt
│   │   │   │   └── VoteTabulatorState.kt
│   │   │   ├── viewmodel/
│   │   │   │   ├── CandidatesViewModel.kt
│   │   │   │   ├── VotesViewModel.kt
│   │   │   │   └── VoteTabulatorViewModel.kt
│   │   │   ├── computation/
│   │   │   │   ├── VoteTabulationEngine.kt
│   │   │   │   └── VoteTabulationResults.kt
│   │   │   ├── persistence/
│   │   │   │   └── TabulatorRepository.kt
│   │   │   └── ui/
│   │   │       ├── table/
│   │   │       │   ├── TableModel.kt
│   │   │       │   ├── CandidatesTableModel.kt
│   │   │       │   ├── VotesTableModel.kt
│   │   │       │   └── EditableTable.kt (expect)
│   │   │       └── analysis/
│   │   │           ├── PlacingsTable.kt (expect)
│   │   │           ├── PreferencesTable.kt (expect)
│   │   │           └── StrongestPathsTable.kt (expect)
│   │   └── resources/ (if any)
│   ├── jvmMain/
│   │   └── kotlin/com/example/demo/
│   │       ├── main.kt
│   │       ├── persistence/
│   │       │   └── TabulatorRepository.jvm.kt
│   │       └── ui/
│   │           ├── VoteTabulatorScreen.kt
│   │           ├── table/
│   │           │   └── DesktopEditableTable.kt (actual)
│   │           └── analysis/
│   │               ├── PlacingsTable.kt (actual)
│   │               ├── PreferencesTable.kt (actual)
│   │               └── StrongestPathsTable.kt (actual)
│   ├── jsMain/
│   │   └── kotlin/com/example/demo/
│   │       ├── persistence/
│   │       │   └── TabulatorRepository.js.kt
│   │       └── ui/
│   │           ├── VoteTabulatorScreen.kt
│   │           ├── table/
│   │           │   └── EditableTable.kt (actual)
│   │           └── analysis/
│   │               ├── PlacingsTable.kt (actual)
│   │               ├── PreferencesTable.kt (actual)
│   │               └── StrongestPathsTable.kt (actual)
│   └── webMain/
│       ├── kotlin/com/example/demo/
│       │   └── main.kt
│       └── resources/
│           ├── index.html
│           └── styles.css
└── build.gradle.kts
```

### 6.3 Module Responsibilities

#### commonMain - Shared Logic
- **AppConfig**: Application-wide constants (APP_TITLE)
- **model**: Serializable data classes
- **viewmodel**: State management and business logic
- **computation**: Vote tabulation algorithm implementation
- **persistence**: Repository interface (expect declarations)
- **ui/table**: Table abstraction layer and models
- **ui/analysis**: Result display components (expect declarations)

#### jvmMain - Desktop Platform
- **main.kt**: Application entry point using Compose Desktop
- **persistence**: File-based repository implementation
- **ui**: Material3-based UI components (TextField, Button, Column, Row)
- Window title set to AppConfig.APP_TITLE

#### jsMain - Web Platform Implementation
- **persistence**: LocalStorage-based repository implementation
- **ui**: HTML DOM-based UI components (contenteditable tables, HTML select dropdowns)

#### webMain - Web Runtime
- **main.kt**: Browser entry point, sets document.title, calls renderComposable
- **resources/index.html**: Dev server template (references external JS/CSS)
- **resources/styles.css**: Browser styles for HTML elements

### 6.4 Key Design Patterns

#### Expect/Actual
Platform-specific implementations:
```kotlin
// commonMain
expect fun createTabulatorRepository(): TabulatorRepository
@Composable
expect fun EditableTable(tableModel: TableModel<*>, modifier: Modifier)

// jvmMain
actual fun createTabulatorRepository() = FileTabulatorRepository()
@Composable
actual fun EditableTable(...) { /* Material3 implementation */ }

// jsMain
actual fun createTabulatorRepository() = LocalStorageTabulatorRepository()
@Composable
actual fun EditableTable(...) { /* HTML DOM implementation */ }
```

#### ViewModel Architecture
```
VoteTabulatorViewModel
  ├─ CandidatesViewModel
  │    └─ StateFlow<List<Candidate>>
  ├─ VotesViewModel
  │    └─ StateFlow<List<Vote>>
  └─ Derived StateFlows:
       ├─ candidateCount
       ├─ tabulationResults (computed from candidates + votes)
       └─ Auto-save trigger (combines all state)
```

#### Table Model Pattern
```
TableModel<T> interface
  ├─ columnNames: List<String>
  ├─ rowCount: Int
  ├─ getCell(row, col): String
  ├─ setCell(row, col, value)
  ├─ deleteRow(index)
  ├─ isDropdownColumn(col): Boolean
  ├─ getDropdownOptions(col): List<DropdownOption>
  └─ isNumberSpinnerColumn(col): Boolean

Implementations:
  ├─ CandidatesTableModel (wraps CandidatesViewModel)
  └─ VotesTableModel (wraps VotesViewModel)
```

## 7. Build and Deployment

### 7.1 Desktop Build
**Command:** `./gradlew run`

**Output:** Native application window

**Hot Reload:** Enabled via compose-hot-reload plugin

**Packaging:**
- `./gradlew createDistributable` - Platform-specific package
- Formats: DMG (macOS), MSI (Windows), DEB (Linux)

### 7.2 Web Development Build
**Command:** `./gradlew jsBrowserDevelopmentRun`

**Output:**
- Webpack dev server at http://localhost:8080
- Serves `webMain/resources/index.html` with external JS/CSS references
- Live reload on code changes

**Files Served:**
- `/index.html` (from webMain/resources)
- `/composeApp.js` (compiled Kotlin/JS)
- `/styles.css` (from webMain/resources)

### 7.3 Standalone HTML Build
**Command:** `./gradlew bundleWeb`

**Output:** `build/standalone.html` (single file)

**Process:**
1. `jsBrowserDistribution` task compiles production JS to `build/dist/js/productionExecutable/app.js`
2. `bundleWeb` task:
   - Reads compiled `app.js`
   - Reads `webMain/resources/styles.css`
   - Generates HTML with inlined JS and CSS
   - Sets title from AppConfig.APP_TITLE (parsed from source)

**Template:**
```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>${appTitle}</title>
    <style>${cssContent}</style>
</head>
<body>
    <div id="root"></div>
    <script>${jsContent}</script>
</body>
</html>
```

### 7.4 Configuration Files

#### gradle/libs.versions.toml
```toml
[versions]
kotlin = "2.2.21"
compose = "1.9.3"
kotlinxSerialization = "1.7.3"

[libraries]
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinxSerialization" }
androidx-lifecycle-viewmodelCompose = { module = "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose", version = "2.8.0" }
androidx-lifecycle-runtimeCompose = { module = "org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose", version = "2.8.0" }
kotlinx-coroutinesSwing = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-swing", version = "1.9.0" }

[plugins]
kotlinMultiplatform = { id = "org.jetbrains.kotlin.multiplatform", version.ref = "kotlin" }
composeMultiplatform = { id = "org.jetbrains.compose", version.ref = "compose" }
composeCompiler = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
composeHotReload = { id = "org.jetbrains.compose-hot-reload", version = "1.0.0" }
kotlinxSerialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

#### composeApp/build.gradle.kts
Key sections:
```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    jvm()
    js {
        browser {
            webpackTask {
                mainOutputFileName = "app.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.serialization.json)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
        }
        jsMain.dependencies {
            implementation(compose.html.core)
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.example.demo.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.demo"
            packageVersion = "1.0.0"
        }
    }
}

// Custom task for standalone HTML
tasks.register<BundleWebTask>("bundleWeb") {
    dependsOn("jsBrowserDistribution")
    jsFile.set(layout.buildDirectory.file("dist/js/productionExecutable/app.js"))
    cssFile.set(file("src/webMain/resources/styles.css"))
    outputFile.set(layout.buildDirectory.file("standalone.html"))
    appTitle.set(extractAppTitleFromSource())
}
```

## 8. Validation Rules

### 8.1 Candidate Validation
- No validation on candidates themselves
- Empty candidates (blank id and name) are allowed but filtered out during computation

### 8.2 Vote Validation
- Quantity must be non-negative integer
- Each candidate ID in preferenceOrder must exist in candidates list
- Blank entries ("") in preference order are allowed and ignored during computation

### 8.3 Computation Validation
Before running Schulze algorithm:
1. Check that all non-blank candidate IDs in votes exist in candidates list
2. If any invalid IDs found, stop computation and show errors
3. Only compute if validation passes

## 9. Sample Data Details

When "Load Sample Data" is clicked, load this exact data:

**Candidates:**
```
{ id: "a", name: "Alice" }
{ id: "b", name: "Bob" }
{ id: "c", name: "Carol" }
{ id: "d", name: "Dave" }
{ id: "e", name: "Eve" }
```

**Votes:**
```
{ quantity: 5, preferenceOrder: ["a", "c", "b", "e", "d"] }
{ quantity: 5, preferenceOrder: ["a", "d", "e", "c", "b"] }
{ quantity: 8, preferenceOrder: ["b", "e", "d", "a", "c"] }
{ quantity: 3, preferenceOrder: ["c", "a", "b", "e", "d"] }
{ quantity: 7, preferenceOrder: ["c", "a", "e", "b", "d"] }
{ quantity: 2, preferenceOrder: ["c", "b", "a", "d", "e"] }
{ quantity: 7, preferenceOrder: ["d", "c", "e", "b", "a"] }
{ quantity: 8, preferenceOrder: ["e", "b", "a", "d", "c"] }
```

**Expected Results:**
```
Placings:
  Place 1: e (4 wins)
  Place 2: a (3 wins)
  Place 3: c (2 wins)
  Place 4: b (1 win)
  Place 5: d (0 wins)
```

## 10. Styling

### 10.1 Color Scheme

**Desktop (Material3):**
- Uses default Material3 color scheme
- Error text: MaterialTheme.colorScheme.error

**Web (Custom CSS):**
- Clear All Data button: background #dc2626, color white
- Load Sample Data button: background #2563eb, color white
- Delete row buttons: background #dc2626, color white
- Error text: color #dc2626
- Button hover: slight opacity change (0.9)

### 10.2 Layout Spacing
- Page padding: 16px
- Section spacing: 24px between major sections
- Button spacing: 8px gap between buttons
- Table cell padding: 8px

### 10.3 Typography

**Desktop:**
- Title: MaterialTheme.typography.headlineMedium
- Section headers: MaterialTheme.typography.titleMedium
- Body text: MaterialTheme.typography.bodyMedium

**Web:**
- Title: `<H1>` default styling
- Section headers: `<H2>` with margin-top: 24px
- Body text: default `<p>` or `<div>` styling

### 10.4 Table Styling (Web)
```css
table {
    border-collapse: collapse;
    width: 100%;
}

th, td {
    border: 1px solid #ddd;
    padding: 8px;
    text-align: left;
}

th {
    background-color: #f2f2f2;
    font-weight: bold;
}

button {
    padding: 8px 16px;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
}

select, input {
    width: 100%;
    padding: 4px;
    border: 1px solid #ccc;
    border-radius: 4px;
}
```

## 11. Technical Constraints

### 11.1 Browser Compatibility
- Modern browsers with ES6+ support
- LocalStorage API required
- Tested on: Chrome, Firefox, Safari, Edge

### 11.2 Performance
- Auto-save debounced to 500ms to prevent excessive I/O
- Result computation is synchronous (runs on UI thread)
- For large datasets (>100 candidates), computation may block UI briefly

### 11.3 Storage Limits
- Desktop: Limited by disk space (JSON file)
- Web: Limited by browser LocalStorage quota (typically 5-10 MB)
- No explicit warning when approaching limits

## 12. Future Considerations (Not Implemented)

The following features are NOT part of the current specification but may be considered for future versions:

- Import/Export functionality (CSV, JSON)
- Undo/Redo support
- Keyboard shortcuts
- Accessibility improvements (ARIA labels, screen reader support)
- Mobile-responsive layout optimization
- Multi-language support (i18n)
- Dark mode theme
- Animation and transitions
- Comparison of multiple voting methods
- Visualization of vote flow (Sankey diagrams)
- Export results as PDF or images

## 13. Version Information

**Current Version:** 1.0.0

**Dependencies:**
- Kotlin: 2.2.21
- Compose Multiplatform: 1.9.3
- kotlinx.serialization: 1.7.3
- Gradle: 8.10

**Last Updated:** December 2025

---

## Appendix A: Complete API Reference

### A.1 Data Models

#### Candidate
```kotlin
@Serializable
data class Candidate(
    val id: String = "",
    val name: String = ""
)
```

#### Vote
```kotlin
@Serializable
data class Vote(
    val quantity: Int = 0,
    val preferenceOrder: List<String> = emptyList()
) {
    fun getPreference(index: Int): String
    fun withPreference(index: Int, candidateId: String): Vote
}
```

#### VoteTabulatorState
```kotlin
@Serializable
data class VoteTabulatorState(
    val candidates: List<Candidate> = emptyList(),
    val votes: List<Vote> = emptyList()
)
```

#### VoteTabulationResults
```kotlin
data class VoteTabulationResults(
    val errors: List<String> = emptyList(),
    val placeMap: Map<String, Int>? = null,
    val preferenceMap: Map<Pair<String, String>, Int>? = null,
    val strongestPathMap: Map<Pair<String, String>, Int>? = null
)
```

### A.2 ViewModels

#### CandidatesViewModel
```kotlin
class CandidatesViewModel {
    val candidates: StateFlow<List<Candidate>>

    fun updateCell(rowIndex: Int, columnIndex: Int, value: String)
    fun deleteCandidate(index: Int)
}
```

#### VotesViewModel
```kotlin
class VotesViewModel {
    val votes: StateFlow<List<Vote>>

    fun updateCell(rowIndex: Int, columnIndex: Int, value: String)
    fun updateCandidateCount(newCount: Int, validCandidateIds: Set<String>)
    fun deleteVote(index: Int)
}
```

#### VoteTabulatorViewModel
```kotlin
class VoteTabulatorViewModel(repository: TabulatorRepository) {
    val candidatesViewModel: CandidatesViewModel
    val votesViewModel: VotesViewModel
    val candidateCount: StateFlow<Int>
    val tabulationResults: StateFlow<VoteTabulationResults>

    fun loadSampleData()
    fun clearAllData()
}
```

### A.3 Persistence

#### TabulatorRepository
```kotlin
interface TabulatorRepository {
    suspend fun loadState(): VoteTabulatorState?
    suspend fun saveState(state: VoteTabulatorState)
}

expect fun createTabulatorRepository(): TabulatorRepository
```

### A.4 Table Models

#### TableModel
```kotlin
interface TableModel<T> {
    val columnNames: List<String>
    val rows: List<T>
    val rowCount: Int
    val hasDeleteColumn: Boolean

    fun getCell(rowIndex: Int, columnIndex: Int): String
    fun setCell(rowIndex: Int, columnIndex: Int, value: String)
    fun deleteRow(rowIndex: Int)
    fun isDropdownColumn(columnIndex: Int): Boolean
    fun getDropdownOptions(columnIndex: Int): List<DropdownOption>
    fun isNumberSpinnerColumn(columnIndex: Int): Boolean
}

data class DropdownOption(
    val value: String,
    val display: String
)
```

#### CandidatesTableModel
```kotlin
class CandidatesTableModel(viewModel: CandidatesViewModel) : TableModel<Candidate> {
    override val columnNames = listOf("id", "name")
    // ... implementation
}
```

#### VotesTableModel
```kotlin
class VotesTableModel(
    viewModel: VotesViewModel,
    candidateCount: Int,
    candidates: List<Candidate>
) : TableModel<Vote> {
    override val columnNames: List<String>  // ["quantity", "1st", "2nd", ...]
    // ... implementation
}
```

### A.5 Computation Engine

#### VoteTabulationEngine
```kotlin
object VoteTabulationEngine {
    fun validate(
        candidates: List<Candidate>,
        votes: List<Vote>
    ): List<String>

    fun computePreferenceMap(
        candidates: List<Candidate>,
        votes: List<Vote>
    ): Map<Pair<String, String>, Int>

    fun computeStrongestPaths(
        candidates: List<Candidate>,
        preferenceMap: Map<Pair<String, String>, Int>
    ): Map<Pair<String, String>, Int>

    fun computePlaces(
        candidates: List<Candidate>,
        strongestPathMap: Map<Pair<String, String>, Int>
    ): Map<String, Int>

    fun tabulate(
        candidates: List<Candidate>,
        votes: List<Vote>
    ): VoteTabulationResults
}
```

## Appendix B: File Manifest

Complete list of source files required:

```
composeApp/build.gradle.kts
composeApp/src/commonMain/kotlin/com/example/demo/AppConfig.kt
composeApp/src/commonMain/kotlin/com/example/demo/App.kt
composeApp/src/commonMain/kotlin/com/example/demo/model/Candidate.kt
composeApp/src/commonMain/kotlin/com/example/demo/model/Vote.kt
composeApp/src/commonMain/kotlin/com/example/demo/model/VoteTabulatorState.kt
composeApp/src/commonMain/kotlin/com/example/demo/viewmodel/CandidatesViewModel.kt
composeApp/src/commonMain/kotlin/com/example/demo/viewmodel/VotesViewModel.kt
composeApp/src/commonMain/kotlin/com/example/demo/viewmodel/VoteTabulatorViewModel.kt
composeApp/src/commonMain/kotlin/com/example/demo/computation/VoteTabulationEngine.kt
composeApp/src/commonMain/kotlin/com/example/demo/computation/VoteTabulationResults.kt
composeApp/src/commonMain/kotlin/com/example/demo/persistence/TabulatorRepository.kt
composeApp/src/commonMain/kotlin/com/example/demo/ui/table/TableModel.kt
composeApp/src/commonMain/kotlin/com/example/demo/ui/table/CandidatesTableModel.kt
composeApp/src/commonMain/kotlin/com/example/demo/ui/table/VotesTableModel.kt
composeApp/src/commonMain/kotlin/com/example/demo/ui/table/EditableTable.kt
composeApp/src/commonMain/kotlin/com/example/demo/ui/analysis/PlacingsTable.kt
composeApp/src/commonMain/kotlin/com/example/demo/ui/analysis/PreferencesTable.kt
composeApp/src/commonMain/kotlin/com/example/demo/ui/analysis/StrongestPathsTable.kt
composeApp/src/jvmMain/kotlin/com/example/demo/main.kt
composeApp/src/jvmMain/kotlin/com/example/demo/persistence/TabulatorRepository.jvm.kt
composeApp/src/jvmMain/kotlin/com/example/demo/ui/VoteTabulatorScreen.kt
composeApp/src/jvmMain/kotlin/com/example/demo/ui/table/DesktopEditableTable.kt
composeApp/src/jvmMain/kotlin/com/example/demo/ui/analysis/PlacingsTable.kt
composeApp/src/jvmMain/kotlin/com/example/demo/ui/analysis/PreferencesTable.kt
composeApp/src/jvmMain/kotlin/com/example/demo/ui/analysis/StrongestPathsTable.kt
composeApp/src/jsMain/kotlin/com/example/demo/persistence/TabulatorRepository.js.kt
composeApp/src/jsMain/kotlin/com/example/demo/ui/VoteTabulatorScreen.kt
composeApp/src/jsMain/kotlin/com/example/demo/ui/table/EditableTable.kt
composeApp/src/jsMain/kotlin/com/example/demo/ui/analysis/PlacingsTable.kt
composeApp/src/jsMain/kotlin/com/example/demo/ui/analysis/PreferencesTable.kt
composeApp/src/jsMain/kotlin/com/example/demo/ui/analysis/StrongestPathsTable.kt
composeApp/src/webMain/kotlin/com/example/demo/main.kt
composeApp/src/webMain/resources/index.html
composeApp/src/webMain/resources/styles.css
gradle/libs.versions.toml
settings.gradle.kts
gradlew
gradlew.bat
gradle/wrapper/gradle-wrapper.properties
gradle/wrapper/gradle-wrapper.jar
```

Total: 38 source/config files (excluding Gradle wrapper binaries)
