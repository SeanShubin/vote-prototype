package com.example.demo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.domain.VoteTabulationEngine
import com.example.demo.domain.VoteTabulationResults
import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.model.VoteTabulatorState
import com.example.demo.persistence.TabulatorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VoteTabulatorViewModel(
    private val repository: TabulatorRepository
) : ViewModel() {
    val candidatesViewModel = CandidatesViewModel()
    private var _votesViewModel = VotesViewModel(initialCandidateCount = 0)
    val votesViewModel: VotesViewModel get() = _votesViewModel

    private val _candidateCount = MutableStateFlow(0)
    val candidateCount: StateFlow<Int> = _candidateCount.asStateFlow()

    private val _votesEditMode = MutableStateFlow(true)
    val votesEditMode: StateFlow<Boolean> = _votesEditMode.asStateFlow()

    fun toggleVotesEditMode() {
        _votesEditMode.value = !_votesEditMode.value
    }

    val tabulationResults: StateFlow<VoteTabulationResults> = combine(
        candidatesViewModel.candidates,
        _votesViewModel.votes
    ) { candidates, votes ->
        val nonEmptyCandidates = candidates.filter { !it.isEmpty }
        val nonEmptyVotes = votes.filter { !it.isEmpty }
        // Engine now handles conversion from indices to IDs
        VoteTabulationEngine.tabulate(nonEmptyCandidates, nonEmptyVotes)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VoteTabulationResults(null, null, null, emptyList())
    )

    init {
        viewModelScope.launch {
            loadState()
        }

        // Watch candidate count changes and handle deletions
        viewModelScope.launch {
            var previousCandidates = candidatesViewModel.candidates.value
            candidatesViewModel.candidates.collect { candidates ->
                val newCount = candidates.size
                val oldCount = previousCandidates.size

                // Detect if a candidate was deleted
                if (newCount == oldCount - 1) {
                    // Find which index was deleted by comparing the lists
                    val deletedIndex = findDeletedIndex(previousCandidates, candidates)
                    if (deletedIndex != null) {
                        _votesViewModel.adjustIndicesForDeletedCandidate(deletedIndex)
                    }
                }

                val maxCandidateIndex = candidates.size
                if (newCount != _candidateCount.value) {
                    _candidateCount.value = newCount
                    _votesViewModel.updateCandidateCount(newCount, maxCandidateIndex)
                }

                previousCandidates = candidates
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
        val maxCandidateIndex = state.candidates.size
        // Update candidate count in VotesViewModel before setting votes
        _votesViewModel.updateCandidateCount(maxCandidateIndex, maxCandidateIndex)
        _votesViewModel.setVotes(state.votes, maxCandidateIndex)
    }

    fun clearAllData() {
        candidatesViewModel.setCandidates(emptyList())
        _votesViewModel.setVotes(emptyList())
    }

    fun loadSampleData() {
        val sampleCandidates = listOf(
            Candidate("a", "Alfa"),
            Candidate("b", "Bravo"),
            Candidate("c", "Charlie"),
            Candidate("d", "Delta"),
            Candidate("e", "Echo")
        )

        // Sample votes now use indices (0=a, 1=b, 2=c, 3=d, 4=e)
        val sampleVotes = listOf(
            Vote(5, listOf(0, 2, 1, 4, 3)),  // a, c, b, e, d
            Vote(5, listOf(0, 3, 4, 2, 1)),  // a, d, e, c, b
            Vote(8, listOf(1, 4, 3, 0, 2)),  // b, e, d, a, c
            Vote(3, listOf(2, 0, 1, 4, 3)),  // c, a, b, e, d
            Vote(7, listOf(2, 0, 4, 1, 3)),  // c, a, e, b, d
            Vote(2, listOf(2, 1, 0, 3, 4)),  // c, b, a, d, e
            Vote(7, listOf(3, 2, 4, 1, 0)),  // d, c, e, b, a
            Vote(8, listOf(4, 1, 0, 3, 2))   // e, b, a, d, c
        )

        candidatesViewModel.setCandidates(sampleCandidates)
        val maxCandidateIndex = sampleCandidates.size
        // Update candidate count in VotesViewModel before setting votes
        _votesViewModel.updateCandidateCount(maxCandidateIndex, maxCandidateIndex)
        _votesViewModel.setVotes(sampleVotes, maxCandidateIndex)
    }

    private fun findDeletedIndex(oldList: List<Candidate>, newList: List<Candidate>): Int? {
        // Compare lists position by position to find where they differ
        for (i in newList.indices) {
            // If the candidates at position i are different, the deletion happened at i
            if (oldList[i] != newList[i]) {
                return i
            }
        }
        // If all positions matched, the last candidate was deleted
        return if (oldList.size > newList.size) oldList.size - 1 else null
    }
}
