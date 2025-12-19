package com.example.demo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.demo.model.Vote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VotesViewModel(private val candidateCount: Int) : ViewModel() {
    private val _votes = MutableStateFlow<List<Vote>>(emptyList())
    val votes: StateFlow<List<Vote>> = _votes.asStateFlow()

    fun updateCell(rowIndex: Int, columnIndex: Int, value: String) {
        val current = _votes.value.toMutableList()

        // If editing blank row, add new vote
        if (rowIndex == current.size) {
            current.add(Vote(preferenceOrder = List(candidateCount) { "" }))
        }

        val vote = current[rowIndex]
        current[rowIndex] = when (columnIndex) {
            0 -> vote.copy(quantity = value.toIntOrNull() ?: 0)
            else -> vote.withPreference(columnIndex - 1, value)
        }

        // Remove if empty (unless it's the last row)
        if (current[rowIndex].isEmpty && rowIndex < current.size - 1) {
            current.removeAt(rowIndex)
        }

        _votes.value = current
    }

    fun setVotes(votes: List<Vote>) {
        _votes.value = votes
    }

    fun updateCandidateCount(newCount: Int) {
        // Adjust all votes to have correct number of preference columns
        _votes.value = _votes.value.map { vote ->
            val adjusted = vote.preferenceOrder.toMutableList()
            while (adjusted.size < newCount) adjusted.add("")
            while (adjusted.size > newCount) adjusted.removeLast()
            vote.copy(preferenceOrder = adjusted)
        }
    }
}
