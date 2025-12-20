package com.example.demo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.demo.ui.table.EditableTable
import com.example.demo.ui.table.rememberCandidatesTableModel
import com.example.demo.ui.table.rememberVotesTableModel
import com.example.demo.viewmodel.VoteTabulatorViewModel

@Composable
fun VoteTabulatorScreen(viewModel: VoteTabulatorViewModel) {
    val candidateCount by viewModel.candidateCount.collectAsState()
    val votes by viewModel.votesViewModel.votes.collectAsState()
    val totalVotes = votes.sumOf { it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Vote Tabulator",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Action Buttons
        Row(
            modifier = Modifier.padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { viewModel.clearAllData() }) {
                Text("Clear All Data")
            }
            Button(onClick = { viewModel.loadSampleData() }) {
                Text("Load Sample Data")
            }
        }

        // Candidates Table
        Text(
            text = "Candidates ($candidateCount)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        EditableTable(
            tableModel = rememberCandidatesTableModel(viewModel.candidatesViewModel),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Votes Table
        Text(
            text = "Votes ($totalVotes)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        EditableTable(
            tableModel = rememberVotesTableModel(
                viewModel.votesViewModel,
                candidateCount
            )
        )
    }
}
