package com.example.demo.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.LocalTextStyle

data class DeskCellPosition(val row: Int, val col: Int)

@Composable
actual fun EditableTable(
    tableModel: TableModel<*>,
    modifier: Modifier
) {
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var draggedCell by remember { mutableStateOf<DeskCellPosition?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }
    var cellWidth by remember { mutableStateOf(150f) }
    val rows = tableModel.getRows()

    // Calculate which column we're dragging over based on offset (for visual feedback)
    val dragOverCol = draggedCell?.let { dragged ->
        val offsetCells = (dragOffset / cellWidth).toInt()
        val targetCol = dragged.col + offsetCells
        if (targetCol >= 0 && targetCol < tableModel.columnNames.size &&
            tableModel.isDraggableColumn(targetCol)) {
            targetCol
        } else {
            dragged.col
        }
    }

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
                            val currentValue = cellValue.toIntOrNull() ?: 1
                            if (tableModel.editMode) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val newValue = maxOf(1, currentValue - 1)
                                            tableModel.setCell(rowIndex, columnIndex, newValue.toString())
                                        },
                                        modifier = Modifier.size(32.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        enabled = currentValue > 1
                                    ) {
                                        Text("−", fontSize = 18.sp)
                                    }

                                    Box(
                                        modifier = Modifier.widthIn(min = 40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BasicTextField(
                                            value = cellValue,
                                            onValueChange = { newValue ->
                                                val parsed = newValue.toIntOrNull()
                                                if (parsed != null && parsed >= 1) {
                                                    tableModel.setCell(rowIndex, columnIndex, newValue)
                                                } else if (newValue.isEmpty()) {
                                                    // Allow empty while typing, will revert to 1 on blur
                                                    tableModel.setCell(rowIndex, columnIndex, newValue)
                                                }
                                            },
                                            modifier = Modifier
                                                .wrapContentWidth()
                                                .onFocusChanged { focusState ->
                                                    if (!focusState.hasFocus && cellValue.isEmpty()) {
                                                        tableModel.setCell(rowIndex, columnIndex, "1")
                                                    }
                                                },
                                            textStyle = LocalTextStyle.current.copy(
                                                fontSize = 14.sp,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            ),
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                        )
                                    }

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
                            } else {
                                // View mode: just show the value
                                Text(
                                    text = cellValue,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        } else if (tableModel.isDraggableColumn(columnIndex)) {
                            // Render draggable (non-editable) cell with arrow buttons
                            if (tableModel.editMode) {
                                val position = DeskCellPosition(rowIndex, columnIndex)
                                val isDragging = draggedCell == position
                                val isDragOver = draggedCell != null &&
                                                 draggedCell!!.row == rowIndex &&
                                                 dragOverCol == columnIndex
                                val interactionSource = remember { MutableInteractionSource() }
                                val isHovered by interactionSource.collectIsHoveredAsState()

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { coordinates ->
                                            // Capture actual cell width
                                            cellWidth = coordinates.size.width.toFloat()
                                        }
                                        .hoverable(interactionSource)
                                        .background(when {
                                            isDragging -> Color(0xFFD3D3D3)
                                            isDragOver -> Color(0xFFADD8E6)
                                            isHovered -> Color(0xFFF3F4F6)
                                            else -> Color.White
                                        })
                                        .pointerInput(position) {
                                            detectDragGestures(
                                                onDragStart = {
                                                    draggedCell = position
                                                    dragOffset = 0f
                                                },
                                                onDragEnd = {
                                                    val from = draggedCell

                                                    // Calculate target column from accumulated drag offset
                                                    val targetCol = if (from != null) {
                                                        val offsetCells = (dragOffset / cellWidth).toInt()
                                                        val calculatedCol = from.col + offsetCells

                                                        if (calculatedCol >= 0 &&
                                                            calculatedCol < tableModel.columnNames.size &&
                                                            tableModel.isDraggableColumn(calculatedCol)) {
                                                            calculatedCol
                                                        } else {
                                                            null
                                                        }
                                                    } else {
                                                        null
                                                    }

                                                    if (from != null && targetCol != null && from.col != targetCol) {
                                                        tableModel.swapCells(from.row, from.col, targetCol)
                                                    }

                                                    draggedCell = null
                                                    dragOffset = 0f
                                                },
                                                onDragCancel = {
                                                    draggedCell = null
                                                    dragOffset = 0f
                                                },
                                                onDrag = { _, dragAmount ->
                                                    dragOffset += dragAmount.x
                                                }
                                            )
                                        }
                                        .border(1.dp, Color(0xFFE5E7EB))
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Left arrow
                                        val canMoveLeft = columnIndex > 1 && tableModel.isDraggableColumn(columnIndex - 1)
                                        OutlinedButton(
                                            onClick = {
                                                tableModel.swapCells(rowIndex, columnIndex, columnIndex - 1)
                                            },
                                            modifier = Modifier.size(24.dp),
                                            contentPadding = PaddingValues(0.dp),
                                            enabled = canMoveLeft
                                        ) {
                                            Text("←", fontSize = 14.sp)
                                        }

                                        Text(
                                            text = cellValue,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            color = if (isDragging) Color.Gray else Color.Black
                                        )

                                        // Right arrow
                                        val canMoveRight = columnIndex < tableModel.columnNames.size - 1 &&
                                                           tableModel.isDraggableColumn(columnIndex + 1)
                                        OutlinedButton(
                                            onClick = {
                                                tableModel.swapCells(rowIndex, columnIndex, columnIndex + 1)
                                            },
                                            modifier = Modifier.size(24.dp),
                                            contentPadding = PaddingValues(0.dp),
                                            enabled = canMoveRight
                                        ) {
                                            Text("→", fontSize = 14.sp)
                                        }
                                    }
                                }
                            } else {
                                // View mode: just show the value
                                Text(
                                    text = cellValue,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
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
