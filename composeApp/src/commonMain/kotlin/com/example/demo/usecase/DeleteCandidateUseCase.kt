package com.example.demo.usecase

import com.example.demo.model.Candidate
import com.example.demo.model.Vote

/**
 * Use case for deleting a candidate and adjusting all related votes.
 *
 * This ensures atomic coordination between candidates and votes to maintain
 * referential integrity when a candidate is removed.
 */
class DeleteCandidateUseCase {

    /**
     * Deletes a candidate and adjusts vote indices.
     *
     * @param candidates Current list of candidates
     * @param votes Current list of votes
     * @param candidateIndex Index of candidate to delete (0-based)
     * @return Pair of (updated candidates, updated votes)
     */
    fun deleteCandidate(
        candidates: List<Candidate>,
        votes: List<Vote>,
        candidateIndex: Int
    ): DeleteCandidateResult {
        // Validate index
        if (candidateIndex !in candidates.indices) {
            return DeleteCandidateResult.InvalidIndex(candidateIndex, candidates.size)
        }

        // Remove candidate
        val newCandidates = candidates.toMutableList().apply {
            removeAt(candidateIndex)
        }

        // Adjust all votes to remove the deleted candidate and shift indices
        val newVotes = votes.map { vote ->
            val adjustedOrder = vote.preferenceOrder
                .filter { it != candidateIndex }  // Remove deleted candidate
                .map { index ->
                    // Shift down indices that were after the deleted one
                    if (index > candidateIndex) index - 1 else index
                }
            vote.copy(preferenceOrder = adjustedOrder)
        }

        return DeleteCandidateResult.Success(newCandidates, newVotes)
    }

    sealed class DeleteCandidateResult {
        data class Success(
            val candidates: List<Candidate>,
            val votes: List<Vote>
        ) : DeleteCandidateResult()

        data class InvalidIndex(
            val index: Int,
            val candidateCount: Int
        ) : DeleteCandidateResult()
    }
}
