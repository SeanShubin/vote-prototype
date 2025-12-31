package com.example.demo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.domain.TabulationEngine
import com.example.demo.domain.VoteTabulationResults
import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.usecase.AutoSaveUseCase
import com.example.demo.usecase.DeleteCandidateUseCase
import com.example.demo.usecase.LoadStateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VoteTabulatorViewModel(
    private val autoSaveUseCase: AutoSaveUseCase,
    private val loadStateUseCase: LoadStateUseCase,
    private val deleteCandidateUseCase: DeleteCandidateUseCase,
    val candidatesViewModel: CandidatesViewModel,
    val votesViewModel: VotesViewModel,
    private val tabulationEngine: TabulationEngine
) : ViewModel() {

    private val _candidateCount = MutableStateFlow(0)
    val candidateCount: StateFlow<Int> = _candidateCount.asStateFlow()

    private val _votesEditMode = MutableStateFlow(true)
    val votesEditMode: StateFlow<Boolean> = _votesEditMode.asStateFlow()

    fun toggleVotesEditMode() {
        _votesEditMode.value = !_votesEditMode.value
    }

    val tabulationResults: StateFlow<VoteTabulationResults> = combine(
        candidatesViewModel.candidates,
        votesViewModel.votes
    ) { candidates, votes ->
        val nonEmptyCandidates = candidates.filter { !it.isEmpty }
        val nonEmptyVotes = votes.filter { !it.isEmpty }
        // Engine now handles conversion from indices to IDs
        tabulationEngine.tabulate(nonEmptyCandidates, nonEmptyVotes)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VoteTabulationResults(null, null, null, emptyList())
    )

    init {
        viewModelScope.launch {
            loadState()
        }

        // Watch candidate count changes (for non-deletion changes like adding)
        viewModelScope.launch {
            candidatesViewModel.candidates.collect { candidates ->
                val newCount = candidates.size
                val maxCandidateIndex = candidates.size

                if (newCount != _candidateCount.value) {
                    _candidateCount.value = newCount
                    votesViewModel.updateCandidateCount(newCount, maxCandidateIndex)
                }
            }
        }

        // Start auto-save with proper debouncing and error handling
        autoSaveUseCase.startAutoSave(
            candidatesViewModel.candidates,
            votesViewModel.votes,
            viewModelScope
        )
    }

    private suspend fun loadState() {
        val state = loadStateUseCase.loadState()
        candidatesViewModel.setCandidates(state.candidates)
        val maxCandidateIndex = state.candidates.size
        // Update candidate count in VotesViewModel before setting votes
        votesViewModel.updateCandidateCount(maxCandidateIndex, maxCandidateIndex)
        votesViewModel.setVotes(state.votes, maxCandidateIndex)
    }

    fun clearAllData() {
        candidatesViewModel.setCandidates(emptyList())
        votesViewModel.setVotes(emptyList())
    }

    fun deleteCandidate(index: Int) {
        val result = deleteCandidateUseCase.deleteCandidate(
            candidates = candidatesViewModel.candidates.value,
            votes = votesViewModel.votes.value,
            candidateIndex = index
        )

        when (result) {
            is DeleteCandidateUseCase.DeleteCandidateResult.Success -> {
                candidatesViewModel.setCandidates(result.candidates)
                val newCandidateCount = result.candidates.size
                votesViewModel.setVotes(result.votes, newCandidateCount)
                _candidateCount.value = newCandidateCount
            }
            is DeleteCandidateUseCase.DeleteCandidateResult.InvalidIndex -> {
                println("DeleteCandidate failed: Invalid index ${result.index}, candidate count is ${result.candidateCount}")
            }
        }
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
        votesViewModel.updateCandidateCount(maxCandidateIndex, maxCandidateIndex)
        votesViewModel.setVotes(sampleVotes, maxCandidateIndex)
    }
}
