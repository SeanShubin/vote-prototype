package com.example.demo.domain

import com.example.demo.domain.schulze.Analysis
import com.example.demo.domain.schulze.Analyzer
import com.example.demo.domain.schulze.AnalyzerImpl
import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.domain.schulze.Vote as DomainVote

object VoteTabulationEngine {
    fun tabulate(
        candidates: List<Candidate>,
        votes: List<Vote>
    ): VoteTabulationResults {
        val errors = validate(candidates, votes)
        val result = if(errors.isEmpty()){
            val analyzer: Analyzer = AnalyzerImpl()
            val domainCandidateIds = candidates.map { candidate -> candidate.id }
            val domainVotes = votes.map { vote ->
                DomainVote(vote.quantity, vote.preferenceOrder)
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

    fun validate(
        candidates: List<Candidate>,
        votes: List<Vote>
    ): List<String> {
        val errors = mutableListOf<String>()
        val candidateIds = candidates.map { it.id }.toSet()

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
            vote.preferenceOrder.forEachIndexed { orderIndex, id ->
                if(!candidateIds.contains(id)) {
                    val candidatePosition = orderIndex + 1
                    val message = "At vote position $votePosition, candidate id at $candidatePosition does not match a candidate"
                    errors.add(message)
                }
            }
        }
        return errors
    }
}
