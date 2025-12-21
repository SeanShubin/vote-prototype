package com.example.demo.viewmodel

import androidx.lifecycle.ViewModel
import com.example.demo.model.Candidate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CandidatesViewModel : ViewModel() {
    private val _candidates = MutableStateFlow<List<Candidate>>(emptyList())
    val candidates: StateFlow<List<Candidate>> = _candidates.asStateFlow()

    fun updateCell(rowIndex: Int, columnIndex: Int, value: String) {
        val current = _candidates.value.toMutableList()

        // If editing blank row, add new candidate
        if (rowIndex == current.size) {
            current.add(Candidate())
        }

        val candidate = current[rowIndex]
        current[rowIndex] = when (columnIndex) {
            0 -> candidate.copy(id = value)
            1 -> candidate.copy(name = value)
            else -> candidate
        }

        // Remove if both fields are empty (unless it's the last row)
        if (current[rowIndex].isEmpty && rowIndex < current.size - 1) {
            current.removeAt(rowIndex)
        }

        _candidates.value = current
    }

    fun setCandidates(candidates: List<Candidate>) {
        _candidates.value = candidates
    }

    fun deleteCandidate(index: Int) {
        val current = _candidates.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _candidates.value = current
        }
    }
}
