package com.example.demo.ui.analysis

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.domain.schulze.VotePathMap
import org.jetbrains.compose.web.dom.*

@Composable
actual fun StrongestPathsTable(
    strongestPathMap: VotePathMap,
    modifier: Modifier
) {
    // Find the maximum path length to determine column count
    val maxPathLength = strongestPathMap.votePathByPreference.values.maxOfOrNull { path ->
        path.toList().size
    } ?: 1

    Table(attrs = {
        classes("analysis-table")
    }) {
        Thead {
            Tr {
                Th { Text("weakest link") }
                // Alternating id and strength columns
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
                        // Fill remaining columns if this path is shorter than max
                        repeat(maxPathLength - pathList.size) {
                            Td { Text("") }
                        }
                    }
                }
        }
    }
}
