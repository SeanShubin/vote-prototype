package com.example.demo.model

import kotlinx.serialization.Serializable

@Serializable
data class VoteTabulatorState(
    val candidates: List<Candidate> = emptyList(),
    val votes: List<Vote> = emptyList()
)
