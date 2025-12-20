package com.example.demo.domain.schulze

interface Analyzer {
    fun analyze(
        candidateIds: List<String>,
        votes: List<Vote>
    ): Analysis
}
