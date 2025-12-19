package com.example.demo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.model.VoteTabulatorState
import com.example.demo.persistence.TabulatorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class VoteTabulatorViewModel(
    private val repository: TabulatorRepository
) : ViewModel() {
    val candidatesViewModel = CandidatesViewModel()
    private var _votesViewModel = VotesViewModel(candidateCount = 5)
    val votesViewModel: VotesViewModel get() = _votesViewModel

    private val _candidateCount = MutableStateFlow(5)
    val candidateCount: StateFlow<Int> = _candidateCount.asStateFlow()

    init {
        viewModelScope.launch {
            loadState()
        }

        // Watch candidate count changes
        viewModelScope.launch {
            candidatesViewModel.candidates.collect { candidates ->
                val newCount = candidates.size
                if (newCount != _candidateCount.value && newCount > 0) {
                    _candidateCount.value = newCount
                    _votesViewModel.updateCandidateCount(newCount)
                }
            }
        }

        // Auto-save on changes (with simple debouncing via collecting latest)
        viewModelScope.launch {
            combine(
                candidatesViewModel.candidates,
                _votesViewModel.votes
            ) { candidates, votes ->
                VoteTabulatorState(candidates, votes)
            }.collect { state ->
                repository.saveState(state)
            }
        }
    }

    private suspend fun loadState() {
        val state = repository.loadState()
        candidatesViewModel.setCandidates(state.candidates)
        _votesViewModel.setVotes(state.votes)
    }
}
