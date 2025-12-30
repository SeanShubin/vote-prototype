package com.example.demo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.demo.ui.table.CandidatesTable
import com.example.demo.ui.table.VotesTable
import com.example.demo.viewmodel.VoteTabulatorViewModel
import org.jetbrains.compose.web.dom.*

@Composable
fun VoteTabulatorScreen(viewModel: VoteTabulatorViewModel) {
    val candidateCount by viewModel.candidateCount.collectAsState()
    val votes by viewModel.votesViewModel.votes.collectAsState()
    val candidates by viewModel.candidatesViewModel.candidates.collectAsState()
    val tabulationResults by viewModel.tabulationResults.collectAsState()
    val votesEditMode by viewModel.votesEditMode.collectAsState()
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
                Text("Clear All")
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
                Text("Load Sample")
            }
            Button(attrs = {
                onClick {
                    kotlinx.browser.window.location.href = "methodology.html"
                }
                style {
                    property("padding", "8px 16px")
                    property("background", "#16a34a")
                    property("color", "white")
                    property("border", "none")
                    property("border-radius", "4px")
                    property("cursor", "pointer")
                    property("font-size", "14px")
                }
            }) {
                Text("Methodology")
            }
        }

        // Candidates Table
        H2 {
            Text("Candidates ($candidateCount)")
        }
        CandidatesTable(
            viewModel = viewModel.candidatesViewModel
        )

        // Votes Table
        H2(attrs = {
            style {
                property("margin-top", "24px")
            }
        }) {
            Text("Votes ($totalVotes)")
        }
        VotesTable(
            viewModel = viewModel.votesViewModel,
            candidates = candidates,
            editMode = votesEditMode
        )
        Div(attrs = {
            style {
                property("margin-top", "8px")
                property("margin-bottom", "24px")
                property("display", "flex")
                property("gap", "8px")
            }
        }) {
            if (votesEditMode) {
                Button(attrs = {
                    onClick {
                        val candidateIndices = (0 until candidateCount).toList()
                        viewModel.votesViewModel.addVote(candidateIndices)
                    }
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
                    Text("Add Vote")
                }
            }
            Button(attrs = {
                onClick { viewModel.toggleVotesEditMode() }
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
                Text(if (votesEditMode) "View" else "Edit")
            }
        }

        // Error or Results Section
        if (tabulationResults.errors.isNotEmpty()) {
            // Display errors
            Div(attrs = {
                style {
                    property("margin-top", "24px")
                }
            }) {
                H2(attrs = {
                    style {
                        property("color", "#dc2626")
                    }
                }) {
                    Text("Errors")
                }
                tabulationResults.errors.forEach { error ->
                    Div(attrs = {
                        style {
                            property("color", "#dc2626")
                            property("margin", "4px 0")
                        }
                    }) {
                        Text(error)
                    }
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
            Div(attrs = {
                style {
                    property("margin-top", "24px")
                }
            }) {
                // Placings
                H2 {
                    Text("Placings")
                }
                // Placings table inline
                val candidateMap = candidates.associateBy { it.id }
                Table(attrs = {
                    classes("analysis-table")
                }) {
                    Thead {
                        Tr {
                            Th { Text("place") }
                            Th { Text("id") }
                            Th { Text("name") }
                        }
                    }
                    Tbody {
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
                                Tr {
                                    Td { Text(placeText) }
                                    Td { Text(candidateId) }
                                    Td { Text(candidate?.name ?: "") }
                                }
                            }
                        }
                    }
                }

                // Preferences
                H2(attrs = {
                    style {
                        property("margin-top", "24px")
                    }
                }) {
                    Text("Preferences")
                }
                // Preferences table inline
                Table(attrs = {
                    classes("analysis-table")
                }) {
                    Thead {
                        Tr {
                            Th { Text("winner") }
                            Th { Text("strength") }
                            Th { Text("loser") }
                        }
                    }
                    Tbody {
                        preferenceMap.map.entries
                            .sortedWith(compareBy({ it.key.winner }, { -it.value }))
                            .forEach { (preference, strength) ->
                                Tr {
                                    Td { Text(preference.winner) }
                                    Td { Text(strength.toString()) }
                                    Td { Text(preference.loser) }
                                }
                            }
                    }
                }

                // Strongest Paths
                H2(attrs = {
                    style {
                        property("margin-top", "24px")
                    }
                }) {
                    Text("Strongest Paths")
                }
                // Strongest Paths table inline
                val maxPathLength = strongestPathMap.votePathByPreference.values.maxOfOrNull { path ->
                    path.toList().size
                } ?: 1
                Table(attrs = {
                    classes("analysis-table")
                }) {
                    Thead {
                        Tr {
                            Th { Text("weakest link") }
                            for (i in 0 until maxPathLength) {
                                if (i % 2 == 0) {
                                    Th { Text("id") }
                                } else {
                                    Th { Text("strength") }
                                }
                            }
                        }
                    }
                    Tbody {
                        strongestPathMap.votePathByPreference.values
                            .sortedWith(compareBy({ -it.strength }, { it.beginning }))
                            .forEach { path ->
                                val pathList = path.toList()
                                Tr {
                                    Td { Text(path.strength.toString()) }
                                    pathList.forEach { item ->
                                        Td { Text(item.toString()) }
                                    }
                                    repeat(maxPathLength - pathList.size) {
                                        Td { Text("") }
                                    }
                                }
                            }
                    }
                }
            }
        }

        // Deployment timestamp footer
        Div(attrs = {
            style {
                property("position", "fixed")
                property("bottom", "8px")
                property("right", "8px")
                property("font-size", "11px")
                property("color", "#999")
                property("pointer-events", "none")
            }
        }) {
            val deployTime = kotlinx.browser.document.querySelector("meta[name='deploy-time']")?.getAttribute("content")
            if (deployTime != null) {
                Text("Deployed: $deployTime")
            }
        }
    }
}
