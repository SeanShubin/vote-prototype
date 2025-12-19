package com.example.demo.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
actual fun EditableTable(
    tableModel: TableModel<*>,
    modifier: Modifier
) {
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val rows = tableModel.getRows()

    Column(modifier = modifier) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF9FAFB))
                .border(1.dp, Color(0xFFE5E7EB))
        ) {
            tableModel.columnNames.forEach { columnName ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color(0xFFE5E7EB))
                        .padding(8.dp)
                ) {
                    Text(
                        text = columnName,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF374151),
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Data rows
        repeat(tableModel.rowCount) { rowIndex ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE5E7EB))
            ) {
                repeat(tableModel.columnNames.size) { columnIndex ->
                    val isSelected = selectedCell == Pair(rowIndex, columnIndex)
                    val cellValue = tableModel.getCell(rowIndex, columnIndex)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedCell = Pair(rowIndex, columnIndex) }
                            .border(1.dp, Color(0xFFE5E7EB))
                            .padding(4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (isSelected) {
                            val focusRequester = remember { FocusRequester() }

                            TextField(
                                value = cellValue,
                                onValueChange = { newValue ->
                                    tableModel.setCell(rowIndex, columnIndex, newValue)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester),
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                )
                            )

                            LaunchedEffect(Unit) {
                                focusRequester.requestFocus()
                            }
                        } else {
                            Text(
                                text = cellValue,
                                modifier = Modifier.padding(8.dp),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
