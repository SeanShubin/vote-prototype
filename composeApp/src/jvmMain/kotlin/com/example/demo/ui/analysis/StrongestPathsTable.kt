package com.example.demo.ui.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.demo.domain.schulze.VotePathMap

@Composable
actual fun StrongestPathsTable(
    strongestPathMap: VotePathMap,
    modifier: Modifier
) {
    val borderColor = Color(0xFFE5E7EB)
    val headerColor = Color(0xFFF9FAFB)

    // Find the maximum path length to determine column count
    val maxPathLength = strongestPathMap.votePathByPreference.values.maxOfOrNull { path ->
        path.toList().size
    } ?: 1

    Column(modifier = modifier) {
        // Header Row
        Row {
            TableCell("weakest link", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
            // Alternating id and strength columns
            for (i in 0 until maxPathLength) {
                if (i % 2 == 0) {
                    TableCell("id", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
                } else {
                    TableCell("strength", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
                }
            }
        }

        // Data Rows - sorted by weakest link descending, then by beginning candidate
        strongestPathMap.votePathByPreference.values
            .sortedWith(compareBy({ -it.strength }, { it.beginning }))
            .forEach { path ->
                val pathList = path.toList()
                Row {
                    TableCell(path.strength.toString(), isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
                    pathList.forEach { item ->
                        TableCell(item.toString(), isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
                    }
                    // Fill remaining columns if this path is shorter than max
                    repeat(maxPathLength - pathList.size) {
                        TableCell("", isHeader = false, borderColor = borderColor, headerColor = headerColor, width = 80.dp)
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
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            ) else MaterialTheme.typography.bodyMedium
        )
    }
}
