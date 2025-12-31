package com.example.demo.domain

import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.domain.schulze.Vote as DomainVote

/**
 * Maps between model-layer representations (using indices) and domain-layer
 * representations (using candidate IDs).
 *
 * The model layer uses integer indices to reference candidates because it's
 * efficient for UI operations and updates. The domain layer uses string IDs
 * because it's more stable and explicit for business logic.
 */
class VoteTabulatorMapper {

    /**
     * Converts a candidate index to a candidate ID.
     *
     * @param index The 0-based index into the candidates list
     * @param candidates The list of candidates
     * @return The candidate ID, or empty string if index is invalid
     */
    fun indexToId(index: Int, candidates: List<Candidate>): String {
        return if (index >= 0 && index < candidates.size) {
            candidates[index].id
        } else {
            ""
        }
    }

    /**
     * Converts a candidate ID to a candidate index.
     *
     * @param id The candidate ID
     * @param candidates The list of candidates
     * @return The 0-based index, or -1 if ID not found
     */
    fun idToIndex(id: String, candidates: List<Candidate>): Int {
        return candidates.indexOfFirst { it.id == id }
    }

    /**
     * Converts model-layer votes (with indices) to domain-layer votes (with IDs).
     *
     * @param votes List of votes using candidate indices
     * @param candidates List of candidates for index-to-ID mapping
     * @return List of domain votes using candidate IDs
     */
    fun votesToDomain(votes: List<Vote>, candidates: List<Candidate>): List<DomainVote> {
        return votes.map { vote ->
            val idsOrder = vote.preferenceOrder.map { index ->
                indexToId(index, candidates)
            }
            DomainVote(vote.quantity, idsOrder)
        }
    }
}
