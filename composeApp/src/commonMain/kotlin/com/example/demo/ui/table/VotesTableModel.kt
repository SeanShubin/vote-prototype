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
    override val hasDeleteColumn: Boolean = true
    override val rowCount: Int get() = getRows().size  // No blank row for votes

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

    override fun isNumberSpinnerColumn(columnIndex: Int): Boolean {
        return columnIndex == 0  // Quantity column uses number spinner
    }

    override fun isDraggableColumn(columnIndex: Int): Boolean {
        return columnIndex > 0  // All preference columns are draggable
    }

    override fun swapCells(rowIndex: Int, fromCol: Int, toCol: Int) {
        if (fromCol == toCol) return

        // Get the value from the source column
        val value = getCell(rowIndex, fromCol)

        // Set it to the destination column
        // The existing duplicate slide logic in VotesViewModel.updateCell will handle the swap
        viewModel.updateCell(rowIndex, toCol, value)
    }

    fun addVote() {
        val candidateIds = candidates.map { it.id }.filter { it.isNotBlank() }
        viewModel.addVote(candidateIds)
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
