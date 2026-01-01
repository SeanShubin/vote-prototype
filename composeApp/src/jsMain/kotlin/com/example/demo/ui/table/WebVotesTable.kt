package com.example.demo.ui.table

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.demo.model.Candidate
import com.example.demo.viewmodel.VotesViewModel
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.dom.*

data class VotesCellPosition(val row: Int, val col: Int)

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
    var draggedCell by remember { mutableStateOf<VotesCellPosition?>(null) }
    var dragOverCell by remember { mutableStateOf<VotesCellPosition?>(null) }

    Table(attrs = {
        classes("editable-table")
    }) {
        // Header
        Thead {
            Tr {
                columnNames.forEach { columnName ->
                    Th { Text(columnName) }
                }
                if (editMode) {
                    Th(attrs = { classes("delete-column-header") }) {
                        Text("")
                    }
                }
            }
        }

        // Body
        Tbody {
            repeat(votes.size) { rowIndex ->
                val vote = votes[rowIndex]

                Tr {
                    // Quantity column (column 0) - number spinner
                    key("cell-$rowIndex-0") {
                        val cellValue = vote.quantity.toString()
                        val currentValue = cellValue.toIntOrNull() ?: 1

                        Td(attrs = { classes("quantity-cell") }) {
                            if (editMode) {
                                Div(attrs = { classes("spinner-container") }) {
                                    val canDecrement = currentValue > 1
                                    Button(attrs = {
                                        if (!canDecrement) {
                                            attr("disabled", "disabled")
                                        }
                                        onClick {
                                            if (canDecrement) {
                                                val newValue = maxOf(1, currentValue - 1)
                                                viewModel.updateCell(rowIndex, 0, -1, newValue.toString())
                                            }
                                        }
                                        classes("spinner-btn")
                                    }) {
                                        Text("−")
                                    }

                                    Input(type = InputType.Text, attrs = {
                                        value(cellValue)
                                        attr("inputmode", "numeric")
                                        attr("pattern", "[0-9]*")
                                        attr("size", maxOf(3, cellValue.length).toString())
                                        onInput { event ->
                                            val newValue = (event.target as? org.w3c.dom.HTMLInputElement)?.value ?: ""
                                            val parsed = newValue.toIntOrNull()
                                            if (parsed != null && parsed >= 1) {
                                                viewModel.updateCell(rowIndex, 0, -1, newValue)
                                            } else if (newValue.isEmpty()) {
                                                viewModel.updateCell(rowIndex, 0, -1, newValue)
                                            }
                                        }
                                        onFocusOut {
                                            if (cellValue.isEmpty() || cellValue.toIntOrNull() == null || cellValue.toInt() < 1) {
                                                viewModel.updateCell(rowIndex, 0, -1, "1")
                                            }
                                        }
                                        classes("spinner-input")
                                    })

                                    Button(attrs = {
                                        onClick {
                                            val newValue = currentValue + 1
                                            viewModel.updateCell(rowIndex, 0, -1, newValue.toString())
                                        }
                                        classes("spinner-btn")
                                    }) {
                                        Text("+")
                                    }
                                }
                            } else {
                                Text(cellValue)
                            }
                        }
                    }

                    // Preference columns (columns 1+) - draggable
                    repeat(candidateCount) { prefIndex ->
                        val columnIndex = prefIndex + 1
                        key("cell-$rowIndex-$columnIndex") {
                            val candidateIndex = vote.getPreferenceIndex(prefIndex)
                            val cellValue = if (candidateIndex >= 0 && candidateIndex < candidates.size) {
                                candidates[candidateIndex].id
                            } else {
                                ""
                            }

                            if (editMode) {
                                val position = VotesCellPosition(rowIndex, columnIndex)
                                val isDragging = draggedCell == position
                                val isDragOver = dragOverCell == position

                                Td(attrs = {
                                    attr("draggable", "true")
                                    attr("data-row", rowIndex.toString())
                                    attr("data-col", columnIndex.toString())
                                    classes("draggable-cell")

                                    if (isDragging) {
                                        style {
                                            property("background-color", "#d3d3d3")
                                        }
                                    } else if (isDragOver) {
                                        style {
                                            property("background-color", "#add8e6")
                                        }
                                    }

                                    onDragStart { event ->
                                        draggedCell = position
                                        event.dataTransfer?.effectAllowed = "move"
                                        event.dataTransfer?.setData("text/plain", "$rowIndex,$columnIndex")
                                    }

                                    onDragEnd {
                                        draggedCell = null
                                        dragOverCell = null
                                    }

                                    onDragOver { event ->
                                        event.preventDefault()
                                        dragOverCell = position
                                    }

                                    onDragLeave {
                                        dragOverCell = null
                                    }

                                    onDrop { event ->
                                        event.preventDefault()

                                        val fromData = event.dataTransfer?.getData("text/plain")
                                        val parts = fromData?.split(",")
                                        if (parts != null && parts.size == 2) {
                                            val fromRow = parts[0].toIntOrNull()
                                            val fromCol = parts[1].toIntOrNull()

                                            if (fromRow != null && fromCol != null &&
                                                fromRow == rowIndex &&
                                                fromCol > 0 && columnIndex > 0) {
                                                // Reorder within same row
                                                val result = reorderingService.validateReorder(
                                                    vote = vote,
                                                    fromColumn = fromCol,
                                                    toColumn = columnIndex,
                                                    candidates = candidates
                                                )
                                                if (result is com.example.demo.domain.VoteReorderingService.ReorderResult.Valid) {
                                                    viewModel.updateCell(rowIndex, columnIndex, result.candidateIndex, result.candidateId)
                                                }
                                            }
                                        }

                                        draggedCell = null
                                        dragOverCell = null
                                    }
                                }) {
                                    Div(attrs = { classes("arrow-container") }) {
                                        // Left arrow
                                        val canMoveLeft = columnIndex > 1
                                        Button(attrs = {
                                            if (!canMoveLeft) {
                                                attr("disabled", "disabled")
                                            }
                                            onClick { event ->
                                                if (canMoveLeft) {
                                                    event.stopPropagation()
                                                    val result = reorderingService.validateArrowMove(
                                                        vote = vote,
                                                        currentColumn = columnIndex,
                                                        direction = -1,
                                                        candidates = candidates
                                                    )
                                                    if (result is com.example.demo.domain.VoteReorderingService.ReorderResult.Valid) {
                                                        viewModel.updateCell(rowIndex, columnIndex - 1, result.candidateIndex, result.candidateId)
                                                    }
                                                }
                                            }
                                            classes("arrow-btn")
                                        }) {
                                            Text("←")
                                        }

                                        Span(attrs = { classes("cell-value") }) {
                                            Text(cellValue)
                                        }

                                        // Right arrow
                                        val canMoveRight = columnIndex < candidateCount
                                        Button(attrs = {
                                            if (!canMoveRight) {
                                                attr("disabled", "disabled")
                                            }
                                            onClick { event ->
                                                if (canMoveRight) {
                                                    event.stopPropagation()
                                                    val result = reorderingService.validateArrowMove(
                                                        vote = vote,
                                                        currentColumn = columnIndex,
                                                        direction = 1,
                                                        candidates = candidates
                                                    )
                                                    if (result is com.example.demo.domain.VoteReorderingService.ReorderResult.Valid) {
                                                        viewModel.updateCell(rowIndex, columnIndex + 1, result.candidateIndex, result.candidateId)
                                                    }
                                                }
                                            }
                                            classes("arrow-btn")
                                        }) {
                                            Text("→")
                                        }
                                    }
                                }
                            } else {
                                // View mode
                                Td(attrs = { classes("view-mode-cell") }) {
                                    Text(cellValue)
                                }
                            }
                        }
                    }

                    // Delete button column
                    if (editMode) {
                        Td(attrs = { classes("delete-cell") }) {
                            Button(attrs = {
                                onClick {
                                    viewModel.deleteVote(rowIndex)
                                }
                                classes("delete-btn")
                            }) {
                                Text("×")
                            }
                        }
                    }
                }
            }
        }
    }
}
