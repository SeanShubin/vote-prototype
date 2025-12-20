package com.example.demo.domain

import com.example.demo.domain.schulze.*
import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.domain.schulze.Vote as DomainVote

object VoteTabulationEngine {
    fun tabulate(
        votes: List<Vote>,
        candidates: List<Candidate>
    ): Analysis {
        val analyzer: Analyzer = AnalyzerImpl()
        val domainCandidateIds = candidates.map { candidate -> candidate.id }
        val domainVotes = votes.map { vote ->
            DomainVote(vote.quantity, vote.preferenceOrder)
        }
        val analysis = analyzer.analyze(domainCandidateIds, domainVotes)
        return analysis
    }
}
