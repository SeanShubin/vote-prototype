package com.example.demo.domain

import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.model.VoteTabulatorState

/**
 * Provides sample data for demonstration and testing purposes.
 * This keeps demo data separate from production ViewModels and business logic.
 */
class SampleDataProvider {

    /**
     * Returns a sample dataset with 5 candidates and 8 votes.
     * Uses the NATO phonetic alphabet for candidate names.
     */
    fun getSampleData(): VoteTabulatorState {
        val sampleCandidates = listOf(
            Candidate("a", "Alfa"),
            Candidate("b", "Bravo"),
            Candidate("c", "Charlie"),
            Candidate("d", "Delta"),
            Candidate("e", "Echo")
        )

        // Sample votes use indices (0=a, 1=b, 2=c, 3=d, 4=e)
        val sampleVotes = listOf(
            Vote(5, listOf(0, 2, 1, 4, 3)),  // a, c, b, e, d
            Vote(5, listOf(0, 3, 4, 2, 1)),  // a, d, e, c, b
            Vote(8, listOf(1, 4, 3, 0, 2)),  // b, e, d, a, c
            Vote(3, listOf(2, 0, 1, 4, 3)),  // c, a, b, e, d
            Vote(7, listOf(2, 0, 4, 1, 3)),  // c, a, e, b, d
            Vote(2, listOf(2, 1, 0, 3, 4)),  // c, b, a, d, e
            Vote(7, listOf(3, 2, 4, 1, 0)),  // d, c, e, b, a
            Vote(8, listOf(4, 1, 0, 3, 2))   // e, b, a, d, c
        )

        return VoteTabulatorState(sampleCandidates, sampleVotes)
    }
}
