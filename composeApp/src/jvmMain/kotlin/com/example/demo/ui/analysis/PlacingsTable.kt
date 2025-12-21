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
import com.example.demo.model.Candidate

@Composable
actual fun PlacingsTable(
    placeMap: Map<Int, List<String>>,
    candidates: List<Candidate>,
    modifier: Modifier
) {
    val candidateMap = candidates.associateBy { it.id }
    val borderColor = Color(0xFFE5E7EB)
    val headerColor = Color(0xFFF9FAFB)

    Column(modifier = modifier) {
        // Header Row
        Row {
            TableCell("place", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
            TableCell("id", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 100.dp)
            TableCell("name", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 200.dp)
        }

        // Data Rows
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
