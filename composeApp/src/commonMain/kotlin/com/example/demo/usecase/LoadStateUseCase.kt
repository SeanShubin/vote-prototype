package com.example.demo.usecase

import com.example.demo.model.VoteTabulatorState
import com.example.demo.persistence.TabulatorRepository

class LoadStateUseCase(
    private val repository: TabulatorRepository
) {
    suspend fun loadState(): VoteTabulatorState {
        return try {
            repository.loadState()
        } catch (e: Exception) {
            println("LoadStateUseCase: Failed to load state - ${e.message}")
            VoteTabulatorState()
        }
    }
}
