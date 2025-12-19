package com.example.demo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.demo.ui.table.EditableTable
import com.example.demo.ui.table.rememberCandidatesTableModel
import com.example.demo.ui.table.rememberVotesTableModel
import com.example.demo.viewmodel.VoteTabulatorViewModel
import org.jetbrains.compose.web.dom.*

@Composable
fun VoteTabulatorScreen(viewModel: VoteTabulatorViewModel) {
    val candidateCount by viewModel.candidateCount.collectAsState()
    val votes by viewModel.votesViewModel.votes.collectAsState()
    val totalVotes = votes.sumOf { it.quantity }

    Div(attrs = {
        style {
            property("padding", "16px")
        }
    }) {
        H1 {
            Text("Vote Tabulator")
        }

        // Candidates Table
        H2 {
            Text("Candidates ($candidateCount)")
        }
        EditableTable(
            tableModel = rememberCandidatesTableModel(viewModel.candidatesViewModel)
        )

        // Votes Table
        H2(attrs = {
            style {
                property("margin-top", "24px")
            }
        }) {
            Text("Votes ($totalVotes)")
        }
        EditableTable(
            tableModel = rememberVotesTableModel(
                viewModel.votesViewModel,
                candidateCount
            )
        )
    }
}
