# Domain Layer

This package contains pure business logic with **no dependencies** on UI, persistence, or framework code.

## Structure

```
domain/
├── schulze/                  # Schulze method implementation
│   ├── Preference.kt         # Pairwise preference data
│   ├── StrongestPath.kt      # Path strength data
│   ├── Placing.kt            # Final ranking data
│   └── SchulzeCalculator.kt  # Pure algorithm implementation
└── VoteTabulationEngine.kt   # Facade for complete tabulation
```

## Principles

### Pure Functions
All functions in this layer are **pure**:
- ✅ Deterministic: same input → same output
- ✅ No side effects: no state mutation, no I/O
- ✅ No dependencies: no Compose, ViewModel, Flow, etc.
- ✅ Easily testable: simple input/output verification

### Example
```kotlin
// Pure function - just math
val preferences = SchulzeCalculator.calculatePreferences(votes, candidates)

// NOT in domain layer:
// - StateFlow, MutableState (ViewModel concern)
// - @Composable (UI concern)
// - File I/O, networking (persistence concern)
```

## Testing

Domain logic is the easiest to test:

```kotlin
@Test
fun `calculates correct winner`() {
    val votes = listOf(...)
    val candidates = listOf(...)

    val result = SchulzeCalculator.calculatePreferences(votes, candidates)

    assertEquals(expected, result)
}
```

No mocking, no UI testing, no complex setup!

## Schulze Method

The Schulze method is a Condorcet voting system that:
1. Calculates pairwise preferences from ranked ballots
2. Finds strongest paths between candidates (Floyd-Warshall variant)
3. Determines winner as candidate with strongest beatpath vs all others

Reference: https://en.wikipedia.org/wiki/Schulze_method

## Integration with ViewModel

The ViewModel orchestrates when/how to call domain functions:

```kotlin
class VoteTabulatorViewModel : ViewModel() {
    val placings: StateFlow<List<Placing>> =
        combine(candidates, votes) { c, v ->
            VoteTabulationEngine.tabulate(v, c).placings
        }.stateIn(...)
}
```

Domain layer = "what to calculate"
ViewModel layer = "when to calculate"
UI layer = "how to display"
