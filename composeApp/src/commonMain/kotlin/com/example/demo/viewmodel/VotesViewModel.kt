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
            // Preference column - check for duplicates and handle slide behavior
            val preferenceIndex = columnIndex - 1
            val existingIndex = vote.preferenceOrder.indexOf(candidateIndex)

            if (existingIndex != -1 && existingIndex != preferenceIndex && candidateIndex >= 0) {
                // The candidate index already exists elsewhere in this row, perform slide operation
                val mutablePrefs = vote.preferenceOrder.toMutableList()

                if (existingIndex < preferenceIndex) {
                    // Moving candidate from left to right
                    // Shift everything between existingIndex and preferenceIndex to the left
                    for (i in existingIndex until preferenceIndex) {
                        mutablePrefs[i] = mutablePrefs[i + 1]
                    }
                    mutablePrefs[preferenceIndex] = candidateIndex
                } else {
                    // Moving candidate from right to left (existingIndex > preferenceIndex)
                    // Shift everything between preferenceIndex and existingIndex to the right
                    for (i in existingIndex downTo preferenceIndex + 1) {
                        mutablePrefs[i] = mutablePrefs[i - 1]
                    }
                    mutablePrefs[preferenceIndex] = candidateIndex
                }

                vote.copy(preferenceOrder = mutablePrefs)
            } else {
                // Normal update - no duplicate or same position
                vote.withPreferenceIndex(preferenceIndex, candidateIndex)
            }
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

            // If candidate count increased, append new candidates at the end
            if (newCount > oldCount) {
                // Find which indices are not yet in this vote's preference order
                val usedIndices = filtered.filter { it != -1 }.toSet()
                val unusedIndices = (0 until newCount).filter { it !in usedIndices }

                // Append unused indices in order
                filtered.addAll(unusedIndices)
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

    fun adjustIndicesForDeletedCandidate(deletedIndex: Int) {
        _votes.value = _votes.value.map { vote ->
            val adjustedOrder = vote.preferenceOrder
                .filter { it != deletedIndex }  // Remove deleted candidate from order
                .map { index ->
                    // Shift down indices that were after the deleted one
                    if (index > deletedIndex) index - 1 else index
                }
            vote.copy(preferenceOrder = adjustedOrder)
        }
    }
}
