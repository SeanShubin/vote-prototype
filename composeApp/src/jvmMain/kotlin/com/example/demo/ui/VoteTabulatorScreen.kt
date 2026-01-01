package com.example.demo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.demo.ui.table.CandidatesTable
import com.example.demo.ui.table.VotesTable
import com.example.demo.viewmodel.VoteTabulatorViewModel

@Composable
fun VoteTabulatorScreen(
    viewModel: VoteTabulatorViewModel,
    reorderingService: com.example.demo.domain.VoteReorderingService
) {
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
        CandidatesTable(
            viewModel = viewModel.candidatesViewModel,
            onDeleteCandidate = { index -> viewModel.deleteCandidate(index) },
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Votes Table
        Text(
            text = "Votes ($totalVotes)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        VotesTable(
            viewModel = viewModel.votesViewModel,
            candidates = candidates,
            reorderingService = reorderingService,
            editMode = votesEditMode,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (votesEditMode) {
                Button(onClick = {
                    val candidateIndices = (0 until candidateCount).toList()
                    viewModel.votesViewModel.addVote(candidateIndices)
                }) {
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
                // Placings table inline
                val candidateMap = candidates.associateBy { it.id }
                val borderColor = Color(0xFFE5E7EB)
                val headerColor = Color(0xFFF9FAFB)
                Column(modifier = Modifier.padding(bottom = 24.dp)) {
                    Row {
                        TableCell("place", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
                        TableCell("id", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
                        TableCell("name", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 200.dp)
                    }
                    placeMap.keys.sorted().forEach { place ->
                        val candidateIds = placeMap[place] ?: emptyList()
                        candidateIds.forEach { candidateId ->
                            val candidate = candidateMap[candidateId]
                            val placeText = when (place) {
                                1 -> "1st"
                                2 -> "2nd"
                                3 -> "3rd"
                                else -> "${place}th"
                            }
                            Row {
                                TableCell(placeText, isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
                                TableCell(candidateId, isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
                                TableCell(candidate?.name ?: "", isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 200.dp)
                            }
                        }
                    }
                }

                // Preferences
                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                // Preferences table inline
                Column(modifier = Modifier.padding(bottom = 24.dp)) {
                    Row {
                        TableCell("winner", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
                        TableCell("strength", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
                        TableCell("loser", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
                    }
                    preferenceMap.map.entries
                        .sortedWith(compareBy({ it.key.winner }, { -it.value }))
                        .forEach { (preference, strength) ->
                            Row {
                                TableCell(preference.winner, isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
                                TableCell(strength.toString(), isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
                                TableCell(preference.loser, isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
                            }
                        }
                }

                // Strongest Paths
                Text(
                    text = "Strongest Paths",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                // Strongest Paths table inline
                val maxPathLength = strongestPathMap.votePathByPreference.values.maxOfOrNull { path ->
                    path.toList().size
                } ?: 1
                Column {
                    Row {
                        TableCell("weakest link", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
                        for (i in 0 until maxPathLength) {
                            if (i % 2 == 0) {
                                TableCell("id", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
                            } else {
                                TableCell("strength", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
                            }
                        }
                    }
                    strongestPathMap.votePathByPreference.values
                        .sortedWith(compareBy({ -it.strength }, { it.beginning }))
                        .forEach { path ->
                            val pathList = path.toList()
                            Row {
                                TableCell(path.strength.toString(), isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
                                pathList.forEach { item ->
                                    TableCell(item.toString(), isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
                                }
                                repeat(maxPathLength - pathList.size) {
                                    TableCell("", isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
                                }
                            }
                        }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    isHeader: Boolean,
    borderColor: Color,
    headerColor: Color,
    width: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .width(width)
            .border(1.dp, borderColor)
            .background(if (isHeader) headerColor else Color.White)
            .padding(8.dp)
    ) {
        Text(
            text = text,
            style = if (isHeader) MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            ) else MaterialTheme.typography.bodyMedium
        )
    }
}
