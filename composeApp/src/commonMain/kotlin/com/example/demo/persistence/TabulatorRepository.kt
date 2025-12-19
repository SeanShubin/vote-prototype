package com.example.demo.persistence

import com.example.demo.model.VoteTabulatorState

interface TabulatorRepository {
    suspend fun saveState(state: VoteTabulatorState)
    suspend fun loadState(): VoteTabulatorState
}

expect fun createTabulatorRepository(): TabulatorRepository
