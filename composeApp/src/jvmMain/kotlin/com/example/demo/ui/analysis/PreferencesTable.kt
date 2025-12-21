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
import com.example.demo.domain.schulze.PreferenceMap

@Composable
actual fun PreferencesTable(
    preferenceMap: PreferenceMap,
    modifier: Modifier
) {
    val borderColor = Color(0xFFE5E7EB)
    val headerColor = Color(0xFFF9FAFB)

    Column(modifier = modifier) {
        // Header Row
        Row {
            TableCell("winner", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
            TableCell("strength", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
            TableCell("loser", isHeader = true, borderColor = borderColor, headerColor = headerColor, width = 120.dp)
        }

        // Data Rows - sorted by winner then strength descending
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
