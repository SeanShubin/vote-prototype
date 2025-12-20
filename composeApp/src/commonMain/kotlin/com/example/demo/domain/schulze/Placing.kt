package com.example.demo.domain.schulze

/**
 * Represents the final placing/ranking of a candidate.
 *
 * This is derived data - computed from strongest paths, not persisted.
 *
 * @property place The ranking position (1 = first place, 2 = second place, etc.)
 * @property candidateId The candidate's unique identifier
 * @property candidateName The candidate's display name (for convenience)
 */
data class Placing(
    val place: Int,
    val candidateId: String,
    val candidateName: String
)
