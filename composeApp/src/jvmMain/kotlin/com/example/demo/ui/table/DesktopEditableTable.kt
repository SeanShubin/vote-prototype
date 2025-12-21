package com.example.demo.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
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
            if (tableModel.hasDeleteColumn) {
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .border(1.dp, Color(0xFFE5E7EB))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "",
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
                    val isDropdown = tableModel.isDropdownColumn(columnIndex)
                    val isNumberSpinner = tableModel.isNumberSpinnerColumn(columnIndex)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { focusState ->
                                if (focusState.hasFocus && !isSelected) {
                                    selectedCell = Pair(rowIndex, columnIndex)
                                }
                            }
                            .clickable { selectedCell = Pair(rowIndex, columnIndex) }
                            .border(1.dp, Color(0xFFE5E7EB))
                            .padding(4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (isNumberSpinner) {
                            // Render number spinner
                            val currentValue = cellValue.toIntOrNull() ?: 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val newValue = maxOf(0, currentValue - 1)
                                        tableModel.setCell(rowIndex, columnIndex, newValue.toString())
                                    },
                                    modifier = Modifier.size(32.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("−", fontSize = 18.sp)
                                }

                                Text(
                                    text = cellValue,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )

                                OutlinedButton(
                                    onClick = {
                                        val newValue = currentValue + 1
                                        tableModel.setCell(rowIndex, columnIndex, newValue.toString())
                                    },
                                    modifier = Modifier.size(32.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("+", fontSize = 18.sp)
                                }
                            }
                        } else if (isDropdown) {
                            // Render dropdown
                            var expanded by remember { mutableStateOf(false) }
                            val options = tableModel.getDropdownOptions(columnIndex)
                            val selectedOption = options.find { it.value == cellValue }

                            Box {
                                OutlinedButton(
                                    onClick = { expanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(8.dp)
                                ) {
                                    Text(
                                        text = selectedOption?.display ?: "",
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                }

                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    options.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option.display) },
                                            onClick = {
                                                tableModel.setCell(rowIndex, columnIndex, option.value)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        } else if (isSelected) {
                            // Render text field for non-dropdown columns
                            val focusRequester = remember { FocusRequester() }
                            var textFieldValue by remember {
                                mutableStateOf(
                                    TextFieldValue(
                                        text = cellValue,
                                        selection = TextRange(0, cellValue.length)
                                    )
                                )
                            }

                            TextField(
                                value = textFieldValue,
                                onValueChange = { newValue ->
                                    textFieldValue = newValue
                                    tableModel.setCell(rowIndex, columnIndex, newValue.text)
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
                            // Render static text
                            val textFocusRequester = remember { FocusRequester() }
                            Text(
                                text = cellValue,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .focusRequester(textFocusRequester)
                                    .focusable(),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Delete button column
                if (tableModel.hasDeleteColumn) {
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .border(1.dp, Color(0xFFE5E7EB))
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!tableModel.isBlankRow(rowIndex)) {
                            Button(
                                onClick = {
                                    tableModel.deleteRow(rowIndex)
                                    selectedCell = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFDC2626)
                                ),
                                modifier = Modifier.size(40.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("×", fontSize = 20.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
