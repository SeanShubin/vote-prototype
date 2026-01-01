package com.example.demo.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo.model.Candidate
import com.example.demo.viewmodel.VotesViewModel

data class DesktopVotesCellPosition(val row: Int, val col: Int)

@Composable
actual fun VotesTable(
    viewModel: VotesViewModel,
    candidates: List<Candidate>,
    reorderingService: com.example.demo.domain.VoteReorderingService,
    editMode: Boolean,
    modifier: Modifier
) {
    val votes by viewModel.votes.collectAsState()
    val candidateCount = candidates.size
    val columnNames = listOf("quantity") + List(candidateCount) { "id" }
    var draggedCell by remember { mutableStateOf<DesktopVotesCellPosition?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }
    var cellWidth by remember { mutableStateOf(150f) }
    var dragOverCol by remember { mutableStateOf<Int?>(null) }

    // Calculate drag target column
    LaunchedEffect(dragOffset, draggedCell) {
        dragOverCol = if (draggedCell != null) {
            val offsetCells = (dragOffset / cellWidth).toInt()
            val calculatedCol = draggedCell!!.col + offsetCells
            if (calculatedCol > 0 && calculatedCol < columnNames.size) {
                calculatedCol
            } else {
                null
            }
        } else {
            null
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
            columnNames.forEach { columnName ->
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
            if (editMode) {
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
        repeat(votes.size) { rowIndex ->
            val vote = votes[rowIndex]

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE5E7EB))
            ) {
                // Quantity column (column 0) - number spinner
                val cellValue = vote.quantity.toString()
                val currentValue = cellValue.toIntOrNull() ?: 1

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color(0xFFE5E7EB))
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (editMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val newValue = maxOf(1, currentValue - 1)
                                    viewModel.updateCell(rowIndex, 0, -1, newValue.toString())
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
                                            viewModel.updateCell(rowIndex, 0, -1, newValue)
                                        } else if (newValue.isEmpty()) {
                                            viewModel.updateCell(rowIndex, 0, -1, newValue)
                                        }
                                    },
                                    modifier = Modifier
                                        .wrapContentWidth()
                                        .onFocusChanged { focusState ->
                                            if (!focusState.hasFocus && cellValue.isEmpty()) {
                                                viewModel.updateCell(rowIndex, 0, -1, "1")
                                            }
                                        },
                                    textStyle = androidx.compose.ui.text.TextStyle(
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
                                    viewModel.updateCell(rowIndex, 0, -1, newValue.toString())
                                },
                                modifier = Modifier.size(32.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("+", fontSize = 18.sp)
                            }
                        }
                    } else {
                        Text(
                            text = cellValue,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Preference columns (columns 1+) - draggable
                repeat(candidateCount) { prefIndex ->
                    val columnIndex = prefIndex + 1
                    val candidateIndex = vote.getPreferenceIndex(prefIndex)
                    val cellValue = if (candidateIndex >= 0 && candidateIndex < candidates.size) {
                        candidates[candidateIndex].id
                    } else {
                        ""
                    }

                    if (editMode) {
                        val position = DesktopVotesCellPosition(rowIndex, columnIndex)
                        val isDragging = draggedCell == position
                        val isDragOver = draggedCell != null &&
                                         draggedCell!!.row == rowIndex &&
                                         dragOverCol == columnIndex
                        val interactionSource = remember { MutableInteractionSource() }
                        val isHovered by interactionSource.collectIsHoveredAsState()

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { coordinates ->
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

                                            val targetCol = if (from != null) {
                                                val offsetCells = (dragOffset / cellWidth).toInt()
                                                val calculatedCol = from.col + offsetCells

                                                if (calculatedCol > 0 &&
                                                    calculatedCol < columnNames.size) {
                                                    calculatedCol
                                                } else {
                                                    null
                                                }
                                            } else {
                                                null
                                            }

                                            if (from != null && targetCol != null && from.col != targetCol) {
                                                val result = reorderingService.validateReorder(
                                                    vote = vote,
                                                    fromColumn = from.col,
                                                    toColumn = targetCol,
                                                    candidates = candidates
                                                )
                                                if (result is com.example.demo.domain.VoteReorderingService.ReorderResult.Valid) {
                                                    viewModel.updateCell(from.row, targetCol, result.candidateIndex, result.candidateId)
                                                }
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
                                val canMoveLeft = columnIndex > 1
                                OutlinedButton(
                                    onClick = {
                                        val result = reorderingService.validateArrowMove(
                                            vote = vote,
                                            currentColumn = columnIndex,
                                            direction = -1,
                                            candidates = candidates
                                        )
                                        if (result is com.example.demo.domain.VoteReorderingService.ReorderResult.Valid) {
                                            viewModel.updateCell(rowIndex, columnIndex - 1, result.candidateIndex, result.candidateId)
                                        }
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
                                val canMoveRight = columnIndex < columnNames.size - 1
                                OutlinedButton(
                                    onClick = {
                                        val result = reorderingService.validateArrowMove(
                                            vote = vote,
                                            currentColumn = columnIndex,
                                            direction = 1,
                                            candidates = candidates
                                        )
                                        if (result is com.example.demo.domain.VoteReorderingService.ReorderResult.Valid) {
                                            viewModel.updateCell(rowIndex, columnIndex + 1, result.candidateIndex, result.candidateId)
                                        }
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
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color(0xFFE5E7EB))
                                .padding(4.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = cellValue,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }

                // Delete button column
                if (editMode) {
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .border(1.dp, Color(0xFFE5E7EB))
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.deleteVote(rowIndex) },
                            modifier = Modifier.size(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFFDC2626),
                                contentColor = Color.White
                            )
                        ) {
                            Text("×", fontSize = 20.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
