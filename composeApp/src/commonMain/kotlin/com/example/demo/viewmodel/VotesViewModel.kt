package com.example.demo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.demo.domain.PreferenceOrderService
import com.example.demo.model.Vote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VotesViewModel(
    initialCandidateCount: Int,
    private val preferenceOrderService: PreferenceOrderService
) : ViewModel() {
    private var candidateCount: Int = initialCandidateCount
    private val _votes = MutableStateFlow<List<Vote>>(emptyList())
    val votes: StateFlow<List<Vote>> = _votes.asStateFlow()

    fun updateCell(rowIndex: Int, columnIndex: Int, candidateIndex: Int, displayValue: String) {
        val current = _votes.value.toMutableList()

        // If editing blank row, add new vote
        if (rowIndex == current.size) {
            current.add(Vote(preferenceOrder = List(candidateCount) { -1 }))
        }

        val vote = current[rowIndex]

        val updatedVote = if (columnIndex == 0) {
            // Quantity column - simple update
            vote.copy(quantity = displayValue.toIntOrNull() ?: 0)
        } else {
            // Preference column - use service to handle reordering logic
            val preferenceIndex = columnIndex - 1
            val updatedOrder = preferenceOrderService.updatePreference(
                currentOrder = vote.preferenceOrder,
                targetPosition = preferenceIndex,
                candidateIndex = candidateIndex
            )
            vote.copy(preferenceOrder = updatedOrder)
        }

        // Trim preference order to current candidate count
        current[rowIndex] = if (updatedVote.preferenceOrder.size > candidateCount) {
            updatedVote.copy(preferenceOrder = updatedVote.preferenceOrder.take(candidateCount))
        } else {
            updatedVote
        }

        // Remove if empty (no votes should be removed automatically now)
        // Votes are only removed via delete button

        _votes.value = current
    }

    fun setVotes(votes: List<Vote>, maxCandidateIndex: Int = -1) {
        _votes.value = votes.map { vote ->
            // Filter out invalid candidate indices if provided
            val filtered = if (maxCandidateIndex >= 0) {
                vote.preferenceOrder.filter { index ->
                    index == -1 || index < maxCandidateIndex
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

    fun updateCandidateCount(newCount: Int, maxCandidateIndex: Int) {
        val oldCount = candidateCount
        candidateCount = newCount

        // Adjust all votes to have correct number of preference columns
        _votes.value = _votes.value.map { vote ->
            // First, filter out any invalid candidate indices (deleted candidates)
            val filtered = vote.preferenceOrder.filter { index ->
                index == -1 || index < maxCandidateIndex
            }.toMutableList()

            // If candidate count increased, append the NEW candidate indices
            if (newCount > oldCount) {
                // Only append the newly added candidates (from oldCount to newCount)
                for (newIndex in oldCount until newCount) {
                    filtered.add(newIndex)
                }
            }

            // Trim if count decreased (shouldn't happen after deletions, but safe)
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

    fun addVote(candidateIndices: List<Int>) {
        val current = _votes.value.toMutableList()
        // Shuffle candidate indices to randomize order
        val randomizedOrder = candidateIndices.shuffled()
        // Pad with -1 if needed to match candidate count
        val paddedOrder = if (randomizedOrder.size < candidateCount) {
            randomizedOrder + List(candidateCount - randomizedOrder.size) { -1 }
        } else {
            randomizedOrder.take(candidateCount)
        }
        current.add(Vote(quantity = 1, preferenceOrder = paddedOrder))
        _votes.value = current
    }
}
