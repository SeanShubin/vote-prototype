package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.demo.model.Candidate
import com.example.demo.viewmodel.CandidatesViewModel

class CandidatesTableModel(
    private val viewModel: CandidatesViewModel,
    private val rowsProvider: () -> List<Candidate>
) : TableModel<Candidate> {
    override val columnNames = listOf("id", "name")

    override fun getRows(): List<Candidate> = rowsProvider()

    override fun getCell(rowIndex: Int, columnIndex: Int): String {
        if (isBlankRow(rowIndex)) return ""
        val candidate = getRows()[rowIndex]
        return when (columnIndex) {
            0 -> candidate.id
            1 -> candidate.name
            else -> ""
        }
    }

    override fun setCell(rowIndex: Int, columnIndex: Int, value: String) {
        viewModel.updateCell(rowIndex, columnIndex, value)
    }

    override fun deleteRow(rowIndex: Int) {
        viewModel.deleteCandidate(rowIndex)
    }

    override fun swapCells(rowIndex: Int, fromCol: Int, toCol: Int) {
        // No-op for candidates table
    }
}

@Composable
fun rememberCandidatesTableModel(viewModel: CandidatesViewModel): CandidatesTableModel {
    val candidates by viewModel.candidates.collectAsState()
    return CandidatesTableModel(viewModel) { candidates }
}
