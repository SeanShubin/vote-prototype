package com.example.demo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.demo.model.Vote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VotesViewModel(initialCandidateCount: Int) : ViewModel() {
    private var candidateCount: Int = initialCandidateCount
    private val _votes = MutableStateFlow<List<Vote>>(emptyList())
    val votes: StateFlow<List<Vote>> = _votes.asStateFlow()

    fun updateCell(rowIndex: Int, columnIndex: Int, value: String) {
        val current = _votes.value.toMutableList()

        // If editing blank row, add new vote
        if (rowIndex == current.size) {
            current.add(Vote(preferenceOrder = List(candidateCount) { "" }))
        }

        val vote = current[rowIndex]
        val updatedVote = when (columnIndex) {
            0 -> vote.copy(quantity = value.toIntOrNull() ?: 0)
            else -> vote.withPreference(columnIndex - 1, value)
        }

        // Trim preference order to current candidate count
        current[rowIndex] = if (updatedVote.preferenceOrder.size > candidateCount) {
            updatedVote.copy(preferenceOrder = updatedVote.preferenceOrder.take(candidateCount))
        } else {
            updatedVote
        }

        // Remove if empty (unless it's the last row)
        if (current[rowIndex].isEmpty && rowIndex < current.size - 1) {
            current.removeAt(rowIndex)
        }

        _votes.value = current
    }

    fun setVotes(votes: List<Vote>) {
        _votes.value = votes.map { vote ->
            // Trim to current candidate count when loading
            if (vote.preferenceOrder.size > candidateCount) {
                vote.copy(preferenceOrder = vote.preferenceOrder.take(candidateCount))
            } else {
                vote
            }
        }
    }

    fun updateCandidateCount(newCount: Int) {
        candidateCount = newCount
        // Adjust all votes to have correct number of preference columns
        _votes.value = _votes.value.map { vote ->
            val adjusted = vote.preferenceOrder.toMutableList()
            while (adjusted.size < newCount) adjusted.add("")
            while (adjusted.size > newCount) adjusted.removeLast()
            vote.copy(preferenceOrder = adjusted)
        }
    }

    fun deleteVote(index: Int) {
        val current = _votes.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _votes.value = current
        }
    }
}
