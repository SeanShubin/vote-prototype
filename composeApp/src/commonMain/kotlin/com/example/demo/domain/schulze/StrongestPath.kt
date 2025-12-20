package com.example.demo.domain.schulze

/**
 * Represents the strongest path between two candidates in the Schulze method.
 * Uses the Floyd-Warshall-like algorithm to find the path with the maximum minimum edge.
 *
 * This is derived data - computed from preferences, not persisted.
 *
 * @property from Starting candidate ID
 * @property to Ending candidate ID
 * @property strength The strength of the weakest link in this strongest path
 * @property path The sequence of candidate IDs along this path (optional, for display)
 */
data class StrongestPath(
    val from: String,
    val to: String,
    val strength: Int,
    val path: List<String> = emptyList()
)
