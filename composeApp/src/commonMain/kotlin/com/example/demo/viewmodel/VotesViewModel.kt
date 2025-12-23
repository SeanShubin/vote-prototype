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

        val updatedVote = if (columnIndex == 0) {
            // Quantity column - simple update
            vote.copy(quantity = value.toIntOrNull() ?: 0)
        } else {
            // Preference column - check for duplicates and handle slide behavior
            val preferenceIndex = columnIndex - 1
            val existingIndex = vote.preferenceOrder.indexOf(value)

            if (existingIndex != -1 && existingIndex != preferenceIndex && value.isNotBlank()) {
                // The value already exists elsewhere in this row, perform slide operation
                val mutablePrefs = vote.preferenceOrder.toMutableList()

                if (existingIndex < preferenceIndex) {
                    // Moving value from left to right
                    // Shift everything between existingIndex and preferenceIndex to the left
                    for (i in existingIndex until preferenceIndex) {
                        mutablePrefs[i] = mutablePrefs[i + 1]
                    }
                    mutablePrefs[preferenceIndex] = value
                } else {
                    // Moving value from right to left (existingIndex > preferenceIndex)
                    // Shift everything between preferenceIndex and existingIndex to the right
                    for (i in existingIndex downTo preferenceIndex + 1) {
                        mutablePrefs[i] = mutablePrefs[i - 1]
                    }
                    mutablePrefs[preferenceIndex] = value
                }

                vote.copy(preferenceOrder = mutablePrefs)
            } else {
                // Normal update - no duplicate or same position
                vote.withPreference(preferenceIndex, value)
            }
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

    fun setVotes(votes: List<Vote>, validCandidateIds: Set<String> = emptySet()) {
        _votes.value = votes.map { vote ->
            // Filter out invalid candidate IDs if provided
            val filtered = if (validCandidateIds.isNotEmpty()) {
                vote.preferenceOrder.filter { id ->
                    id.isBlank() || validCandidateIds.contains(id)
                }
            } else {
                vote.preferenceOrder
            }

            // Trim to current candidate count when loading
            val adjusted = if (filtered.size > candidateCount) {
                filtered.take(candidateCount)
            } else {
                filtered
            }

            vote.copy(preferenceOrder = adjusted)
        }
    }

    fun updateCandidateCount(newCount: Int, validCandidateIds: Set<String>) {
        candidateCount = newCount
        // Adjust all votes to have correct number of preference columns
        _votes.value = _votes.value.map { vote ->
            // First, filter out any invalid candidate IDs (deleted candidates)
            val filtered = vote.preferenceOrder.filter { id ->
                id.isBlank() || validCandidateIds.contains(id)
            }.toMutableList()

            // Then adjust size to match new count
            while (filtered.size < newCount) filtered.add("")
            while (filtered.size > newCount) filtered.removeLast()

            vote.copy(preferenceOrder = filtered)
        }
    }

    fun deleteVote(index: Int) {
        val current = _votes.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _votes.value = current
        }
    }

    fun addVote(candidateIds: List<String>) {
        val current = _votes.value.toMutableList()
        // Shuffle candidate IDs to randomize order
        val randomizedOrder = candidateIds.shuffled()
        // Pad with empty strings if needed to match candidate count
        val paddedOrder = if (randomizedOrder.size < candidateCount) {
            randomizedOrder + List(candidateCount - randomizedOrder.size) { "" }
        } else {
            randomizedOrder.take(candidateCount)
        }
        current.add(Vote(quantity = 1, preferenceOrder = paddedOrder))
        _votes.value = current
    }
}
