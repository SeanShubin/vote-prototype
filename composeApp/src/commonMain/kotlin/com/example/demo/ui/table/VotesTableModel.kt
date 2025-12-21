package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.demo.model.Candidate
import com.example.demo.model.Vote
import com.example.demo.viewmodel.VotesViewModel

class VotesTableModel(
    private val viewModel: VotesViewModel,
    private val candidateCount: Int,
    private val candidates: List<Candidate>,
    private val rowsProvider: () -> List<Vote>
) : TableModel<Vote> {
    override val columnNames: List<String> =
        listOf("quantity") + List(candidateCount) { "id" }

    override fun getRows(): List<Vote> = rowsProvider()

    override fun getCell(rowIndex: Int, columnIndex: Int): String {
        if (isBlankRow(rowIndex)) return ""
        val vote = getRows()[rowIndex]
        return when (columnIndex) {
            0 -> vote.quantity.toString()
            else -> vote.getPreference(columnIndex - 1)
        }
    }

    override fun setCell(rowIndex: Int, columnIndex: Int, value: String) {
        viewModel.updateCell(rowIndex, columnIndex, value)
    }

    override fun deleteRow(rowIndex: Int) {
        viewModel.deleteVote(rowIndex)
    }

    override fun isDropdownColumn(columnIndex: Int): Boolean {
        return columnIndex > 0  // All columns except quantity are dropdowns
    }

    override fun getDropdownOptions(columnIndex: Int): List<DropdownOption> {
        if (columnIndex == 0) return emptyList()

        // Include empty option at the beginning
        val options = mutableListOf(DropdownOption("", ""))

        // Add all candidates
        candidates.forEach { candidate ->
            if (candidate.id.isNotBlank()) {
                val display = if (candidate.name.isNotBlank()) {
                    "${candidate.id} - ${candidate.name}"
                } else {
                    candidate.id
                }
                options.add(DropdownOption(candidate.id, display))
            }
        }

        return options
    }

    override fun isNumberSpinnerColumn(columnIndex: Int): Boolean {
        return columnIndex == 0  // Quantity column uses number spinner
    }
}

@Composable
fun rememberVotesTableModel(
    viewModel: VotesViewModel,
    candidateCount: Int,
    candidates: List<Candidate>
): VotesTableModel {
    val votes by viewModel.votes.collectAsState()
    return VotesTableModel(viewModel, candidateCount, candidates) { votes }
}
