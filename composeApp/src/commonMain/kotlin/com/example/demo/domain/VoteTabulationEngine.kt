package com.example.demo.domain

import com.example.demo.domain.schulze.Analysis
import com.example.demo.domain.schulze.Analyzer
import com.example.demo.domain.schulze.AnalyzerImpl
import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.domain.schulze.Vote as DomainVote

interface TabulationEngine {
    fun tabulate(candidates: List<Candidate>, votes: List<Vote>): VoteTabulationResults
    fun validate(candidates: List<Candidate>, votes: List<Vote>): List<String>
}

object VoteTabulationEngine : TabulationEngine {
    override fun tabulate(
        candidates: List<Candidate>,
        votes: List<Vote>
    ): VoteTabulationResults {
        val errors = validate(candidates, votes)
        val result = if(errors.isEmpty()){
            val analyzer: Analyzer = AnalyzerImpl()
            val domainCandidateIds = candidates.map { candidate -> candidate.id }
            // Convert votes from indices to IDs
            val domainVotes = votes.map { vote ->
                val idsOrder = vote.preferenceOrder.map { index ->
                    if (index >= 0 && index < candidates.size) {
                        candidates[index].id
                    } else {
                        ""
                    }
                }
                DomainVote(vote.quantity, idsOrder)
            }
            val analysis = analyzer.analyze(domainCandidateIds, domainVotes)
            VoteTabulationResults(
                analysis.preferenceMap,
                analysis.strongestPathMap,
                analysis.placeMap,
                errors
            )
        } else {
            VoteTabulationResults(
                preferenceMap = null,
                strongestPathMap = null,
                placeMap = null,
                errors = errors
            )
        }
        return result
    }

    override fun validate(
        candidates: List<Candidate>,
        votes: List<Vote>
    ): List<String> {
        val errors = mutableListOf<String>()
        val maxValidIndex = candidates.size - 1

        candidates.forEachIndexed { index, candidate ->
            val position = index + 1
            if(candidate.id.isBlank()) {
                val message = "Candidate id at position $position is blank"
                errors.add(message)
            }
        }
        votes.forEachIndexed { voteIndex, vote ->
            val votePosition = voteIndex + 1
            if(vote.quantity < 1) {
                val message = "Vote at position $votePosition must be greater than 0 (was ${vote.quantity})"
                errors.add(message)
            }
            vote.preferenceOrder.forEachIndexed { orderIndex, candidateIndex ->
                // Check if index is valid (either -1 for empty, or within bounds)
                if(candidateIndex != -1 && (candidateIndex < 0 || candidateIndex > maxValidIndex)) {
                    val candidatePosition = orderIndex + 1
                    val message = "At vote position $votePosition, candidate index at $candidatePosition ($candidateIndex) is out of bounds (max: $maxValidIndex)"
                    errors.add(message)
                }
            }
        }
        return errors
    }
}
