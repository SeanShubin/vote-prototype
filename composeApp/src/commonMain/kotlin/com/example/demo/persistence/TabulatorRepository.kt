package com.example.demo.persistence

import com.example.demo.model.VoteTabulatorState

expect class TabulatorRepository() {
    suspend fun saveState(state: VoteTabulatorState)
    suspend fun loadState(): VoteTabulatorState
}
