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
    override val editMode: Boolean,
    private val rowsProvider: () -> List<Vote>
) : TableModel<Vote> {
    override val columnNames: List<String> =
        listOf("quantity") + List(candidateCount) { "id" }
    override val hasDeleteColumn: Boolean = editMode
    override val rowCount: Int get() = getRows().size  // No blank row for votes

    override fun getRows(): List<Vote> = rowsProvider()

    override fun getCell(rowIndex: Int, columnIndex: Int): String {
        if (isBlankRow(rowIndex)) return ""
        val vote = getRows()[rowIndex]
        return when (columnIndex) {
            0 -> vote.quantity.toString()
            else -> {
                val candidateIndex = vote.getPreferenceIndex(columnIndex - 1)
                if (candidateIndex >= 0 && candidateIndex < candidates.size) {
                    candidates[candidateIndex].id
                } else {
                    ""
                }
            }
        }
    }

    override fun setCell(rowIndex: Int, columnIndex: Int, value: String) {
        // Convert candidate ID to index
        val candidateIndex = if (columnIndex == 0) {
            -1  // Quantity column
        } else {
            candidates.indexOfFirst { it.id == value }
        }
        viewModel.updateCell(rowIndex, columnIndex, candidateIndex, value)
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

        // Get the candidate index from the source column
        val vote = getRows()[rowIndex]
        val candidateIndex = vote.getPreferenceIndex(fromCol - 1)

        // Set it to the destination column
        // The existing duplicate slide logic in VotesViewModel.updateCell will handle the swap
        val candidateId = if (candidateIndex >= 0 && candidateIndex < candidates.size) {
            candidates[candidateIndex].id
        } else {
            ""
        }
        viewModel.updateCell(rowIndex, toCol, candidateIndex, candidateId)
    }

    fun addVote() {
        // Create list of candidate indices (0 until candidateCount)
        val candidateIndices = (0 until candidateCount).toList()
        viewModel.addVote(candidateIndices)
    }
}

@Composable
fun rememberVotesTableModel(
    viewModel: VotesViewModel,
    candidateCount: Int,
    candidates: List<Candidate>,
    editMode: Boolean
): VotesTableModel {
    val votes by viewModel.votes.collectAsState()
    return VotesTableModel(viewModel, candidateCount, candidates, editMode) { votes }
}
