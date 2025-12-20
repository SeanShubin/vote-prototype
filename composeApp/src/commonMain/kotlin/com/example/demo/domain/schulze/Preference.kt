package com.example.demo.domain.schulze

/**
 * Represents a pairwise preference between two candidates.
 * In the Schulze method, this captures how many voters prefer one candidate over another.
 *
 * This is derived data - computed from votes and candidates, not persisted.
 *
 * @property winner The candidate ID that wins this pairwise comparison
 * @property loser The candidate ID that loses this pairwise comparison
 * @property strength The number of voters who prefer winner over loser
 */
data class Preference(
    val winner: String,
    val loser: String,
    val strength: Int
)
