package com.example.demo.domain

import com.example.demo.domain.schulze.*
import com.example.demo.model.Candidate
import com.example.demo.model.Vote

/**
 * Facade for the complete vote tabulation process.
 * Coordinates the full pipeline from votes to final rankings.
 *
 * This provides a single entry point for the ViewModel to use,
 * hiding the internal details of the Schulze calculation steps.
 */
object VoteTabulationEngine {

    /**
     * Complete tabulation result containing all intermediate and final data.
     */
    data class TabulationResult(
        val preferences: List<Preference>,
        val strongestPaths: List<StrongestPath>,
        val placings: List<Placing>
    )

    /**
     * Execute the complete Schulze method tabulation.
     *
     * @param votes Ranked votes from all voters
     * @param candidates All candidates in the election
     * @return Complete tabulation result with preferences, paths, and placings
     */
    fun tabulate(
        votes: List<Vote>,
        candidates: List<Candidate>
    ): TabulationResult {
        // Step 1: Calculate pairwise preferences
        val preferences = SchulzeCalculator.calculatePreferences(votes, candidates)

        // Step 2: Find strongest paths
        val strongestPaths = SchulzeCalculator.calculateStrongestPaths(preferences)

        // Step 3: Determine final placings
        val placings = SchulzeCalculator.calculatePlacings(strongestPaths, candidates)

        return TabulationResult(
            preferences = preferences,
            strongestPaths = strongestPaths,
            placings = placings
        )
    }
}
