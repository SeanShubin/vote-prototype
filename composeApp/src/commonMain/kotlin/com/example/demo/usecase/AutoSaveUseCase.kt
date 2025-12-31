package com.example.demo.usecase

import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.model.VoteTabulatorState
import com.example.demo.persistence.TabulatorRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AutoSaveUseCase(
    private val repository: TabulatorRepository
) {
    @OptIn(FlowPreview::class)
    fun startAutoSave(
        candidates: StateFlow<List<Candidate>>,
        votes: StateFlow<List<Vote>>,
        scope: CoroutineScope
    ) {
        combine(candidates, votes) { candidatesList, votesList ->
            VoteTabulatorState(candidatesList, votesList)
        }
            .drop(1) // Skip initial emission to avoid save-on-load
            .debounce(500) // Debounce to avoid excessive writes
            .onEach { state ->
                try {
                    repository.saveState(state)
                } catch (e: Exception) {
                    // Log error but don't crash the collector
                    println("AutoSaveUseCase: Failed to save state - ${e.message}")
                }
            }
            .catch { e ->
                // Catch any flow errors to prevent collector crash
                println("AutoSaveUseCase: Flow error - ${e.message}")
            }
            .launchIn(scope)
    }
}
