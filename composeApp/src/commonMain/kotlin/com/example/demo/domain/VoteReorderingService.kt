package com.example.demo.domain

import com.example.demo.model.Candidate
import com.example.demo.model.Vote

/**
 * Domain service for vote preference reordering operations.
 * Handles validation and data transformation for UI interactions like
 * drag-drop and arrow buttons.
 */
class VoteReorderingService(
    private val mapper: VoteTabulatorMapper
) {

    /**
     * Result of a reordering operation validation.
     */
    sealed class ReorderResult {
        /**
         * Operation is valid and should proceed.
         * @param candidateIndex The candidate index being moved
         * @param candidateId The candidate ID for display
         */
        data class Valid(
            val candidateIndex: Int,
            val candidateId: String
        ) : ReorderResult()

        /**
         * Operation is invalid and should be ignored.
         * @param reason Description of why the operation is invalid
         */
        data class Invalid(val reason: String) : ReorderResult()
    }

    /**
     * Validates and prepares data for moving a preference within a vote.
     * This handles the business logic for UI reordering operations
     * (drag-drop, arrow buttons, etc.)
     *
     * @param vote The vote being modified
     * @param fromColumn The source column (1-based, 0 is quantity column)
     * @param toColumn The target column (1-based)
     * @param candidates The list of candidates for ID conversion
     * @return ReorderResult indicating if valid and providing necessary data
     */
    fun validateReorder(
        vote: Vote,
        fromColumn: Int,
        toColumn: Int,
        candidates: List<Candidate>
    ): ReorderResult {
        // Validate column indices are in preference columns (not quantity column)
        if (fromColumn <= 0 || toColumn <= 0) {
            return ReorderResult.Invalid("Cannot reorder quantity column")
        }

        // Convert to preference indices (0-based)
        val fromPrefIndex = fromColumn - 1
        val toPrefIndex = toColumn - 1

        // Validate preference indices are within bounds
        if (fromPrefIndex !in vote.preferenceOrder.indices ||
            toPrefIndex !in vote.preferenceOrder.indices) {
            return ReorderResult.Invalid("Column index out of bounds")
        }

        // Get the candidate index being moved
        val candidateIndex = vote.getPreferenceIndex(fromPrefIndex)

        // Convert to candidate ID
        val candidateId = mapper.indexToId(candidateIndex, candidates)

        return ReorderResult.Valid(
            candidateIndex = candidateIndex,
            candidateId = candidateId
        )
    }

    /**
     * Validates and prepares data for moving a preference by arrow buttons.
     * This is a convenience method for single-step moves (left/right arrows).
     *
     * @param vote The vote being modified
     * @param currentColumn The current column (1-based)
     * @param direction -1 for left, +1 for right
     * @param candidates The list of candidates for ID conversion
     * @return ReorderResult indicating if valid and providing necessary data
     */
    fun validateArrowMove(
        vote: Vote,
        currentColumn: Int,
        direction: Int,
        candidates: List<Candidate>
    ): ReorderResult {
        val targetColumn = currentColumn + direction
        return validateReorder(vote, currentColumn, targetColumn, candidates)
    }
}
