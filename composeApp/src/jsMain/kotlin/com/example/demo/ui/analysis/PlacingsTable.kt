package com.example.demo.ui.analysis

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.model.Candidate
import org.jetbrains.compose.web.dom.*

@Composable
actual fun PlacingsTable(
    placeMap: Map<Int, List<String>>,
    candidates: List<Candidate>,
    modifier: Modifier
) {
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
}
