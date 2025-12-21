package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.demo.model.Vote
import com.example.demo.viewmodel.VotesViewModel

class VotesTableModel(
    private val viewModel: VotesViewModel,
    private val candidateCount: Int,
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
}

@Composable
fun rememberVotesTableModel(
    viewModel: VotesViewModel,
    candidateCount: Int
): VotesTableModel {
    val votes by viewModel.votes.collectAsState()
    return VotesTableModel(viewModel, candidateCount) { votes }
}
