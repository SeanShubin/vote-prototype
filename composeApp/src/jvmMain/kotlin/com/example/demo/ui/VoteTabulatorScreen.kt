package com.example.demo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.demo.ui.analysis.PlacingsTable
import com.example.demo.ui.analysis.PreferencesTable
import com.example.demo.ui.analysis.StrongestPathsTable
import com.example.demo.ui.table.EditableTable
import com.example.demo.ui.table.rememberCandidatesTableModel
import com.example.demo.ui.table.rememberVotesTableModel
import com.example.demo.viewmodel.VoteTabulatorViewModel

@Composable
fun VoteTabulatorScreen(viewModel: VoteTabulatorViewModel) {
    val candidateCount by viewModel.candidateCount.collectAsState()
    val votes by viewModel.votesViewModel.votes.collectAsState()
    val candidates by viewModel.candidatesViewModel.candidates.collectAsState()
    val tabulationResults by viewModel.tabulationResults.collectAsState()
    val votesEditMode by viewModel.votesEditMode.collectAsState()
    val totalVotes = votes.sumOf { it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
                Text("Clear All")
            }
            Button(onClick = { viewModel.loadSampleData() }) {
                Text("Load Sample")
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
        val votesTableModel = rememberVotesTableModel(
            viewModel.votesViewModel,
            candidateCount,
            candidates,
            votesEditMode
        )
        EditableTable(
            tableModel = votesTableModel,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (votesEditMode) {
                Button(onClick = { votesTableModel.addVote() }) {
                    Text("Add Vote")
                }
            }
            Button(onClick = { viewModel.toggleVotesEditMode() }) {
                Text(if (votesEditMode) "View" else "Edit")
            }
        }

        // Error or Results Section
        if (tabulationResults.errors.isNotEmpty()) {
            // Display errors
            Column(modifier = Modifier.padding(top = 24.dp)) {
                Text(
                    text = "Errors",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                tabulationResults.errors.forEach { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }

        // Display results if no errors
        val placeMap = tabulationResults.placeMap
        val preferenceMap = tabulationResults.preferenceMap
        val strongestPathMap = tabulationResults.strongestPathMap

        if (tabulationResults.errors.isEmpty() &&
            placeMap != null &&
            preferenceMap != null &&
            strongestPathMap != null) {
            // Display results
            Column(modifier = Modifier.padding(top = 24.dp)) {
                // Placings
                Text(
                    text = "Placings",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                PlacingsTable(
                    placeMap = placeMap,
                    candidates = candidates,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Preferences
                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                PreferencesTable(
                    preferenceMap = preferenceMap,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Strongest Paths
                Text(
                    text = "Strongest Paths",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                StrongestPathsTable(
                    strongestPathMap = strongestPathMap
                )
            }
        }
    }
}
