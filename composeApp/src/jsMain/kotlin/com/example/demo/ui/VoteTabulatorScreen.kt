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

        // Action Buttons
        Div(attrs = {
            style {
                property("margin-bottom", "16px")
                property("display", "flex")
                property("gap", "8px")
            }
        }) {
            Button(attrs = {
                onClick { viewModel.clearAllData() }
                style {
                    property("padding", "8px 16px")
                    property("background", "#dc2626")
                    property("color", "white")
                    property("border", "none")
                    property("border-radius", "4px")
                    property("cursor", "pointer")
                    property("font-size", "14px")
                }
            }) {
                Text("Clear All Data")
            }
            Button(attrs = {
                onClick { viewModel.loadSampleData() }
                style {
                    property("padding", "8px 16px")
                    property("background", "#2563eb")
                    property("color", "white")
                    property("border", "none")
                    property("border-radius", "4px")
                    property("cursor", "pointer")
                    property("font-size", "14px")
                }
            }) {
                Text("Load Sample Data")
            }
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
