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
                    Th(attrs = {
                        style {
                            property("width", "60px")
                        }
                    }) {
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

                        Td(attrs = {
                            style {
                                property("padding", "4px")
                            }
                        }) {
                            if (editMode) {
                                Div(attrs = {
                                    style {
                                        property("display", "flex")
                                        property("align-items", "center")
                                        property("justify-content", "space-between")
                                        property("gap", "4px")
                                    }
                                }) {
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
                                        style {
                                            property("width", "32px")
                                            property("height", "32px")
                                            property("padding", "0")
                                            property("border", "1px solid #e5e7eb")
                                            property("background", "white")
                                            property("cursor", if (canDecrement) "pointer" else "not-allowed")
                                            property("font-size", "18px")
                                            property("display", "flex")
                                            property("align-items", "center")
                                            property("justify-content", "center")
                                            property("opacity", if (canDecrement) "1" else "0.5")
                                        }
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
                                        style {
                                            property("text-align", "center")
                                            property("font-size", "14px")
                                            property("border", "none")
                                            property("outline", "none")
                                            property("padding", "4px")
                                        }
                                    })

                                    Button(attrs = {
                                        onClick {
                                            val newValue = currentValue + 1
                                            viewModel.updateCell(rowIndex, 0, -1, newValue.toString())
                                        }
                                        style {
                                            property("width", "32px")
                                            property("height", "32px")
                                            property("padding", "0")
                                            property("border", "1px solid #e5e7eb")
                                            property("background", "white")
                                            property("cursor", "pointer")
                                            property("font-size", "18px")
                                            property("display", "flex")
                                            property("align-items", "center")
                                            property("justify-content", "center")
                                        }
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

                                    style {
                                        property("cursor", "move")
                                        property("user-select", "none")
                                        property("padding", "4px")
                                        if (isDragging) {
                                            property("background-color", "#d3d3d3")
                                        } else if (isDragOver) {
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
                                                // Swap within same row
                                                val fromCandidateIndex = vote.getPreferenceIndex(fromCol - 1)
                                                val candidateId = if (fromCandidateIndex >= 0 && fromCandidateIndex < candidates.size) {
                                                    candidates[fromCandidateIndex].id
                                                } else {
                                                    ""
                                                }
                                                viewModel.updateCell(rowIndex, columnIndex, fromCandidateIndex, candidateId)
                                            }
                                        }

                                        draggedCell = null
                                        dragOverCell = null
                                    }
                                }) {
                                    Div(attrs = {
                                        style {
                                            property("display", "flex")
                                            property("align-items", "center")
                                            property("justify-content", "space-between")
                                            property("gap", "4px")
                                        }
                                    }) {
                                        // Left arrow
                                        val canMoveLeft = columnIndex > 1
                                        Button(attrs = {
                                            if (!canMoveLeft) {
                                                attr("disabled", "disabled")
                                            }
                                            onClick { event ->
                                                if (canMoveLeft) {
                                                    event.stopPropagation()
                                                    val fromCandidateIndex = vote.getPreferenceIndex(prefIndex)
                                                    val candidateId = if (fromCandidateIndex >= 0 && fromCandidateIndex < candidates.size) {
                                                        candidates[fromCandidateIndex].id
                                                    } else {
                                                        ""
                                                    }
                                                    viewModel.updateCell(rowIndex, columnIndex - 1, fromCandidateIndex, candidateId)
                                                }
                                            }
                                            style {
                                                property("width", "24px")
                                                property("height", "24px")
                                                property("padding", "0")
                                                property("border", "1px solid #e5e7eb")
                                                property("background", "white")
                                                property("cursor", if (canMoveLeft) "pointer" else "not-allowed")
                                                property("font-size", "14px")
                                                property("display", "flex")
                                                property("align-items", "center")
                                                property("justify-content", "center")
                                                property("opacity", if (canMoveLeft) "1" else "0.5")
                                            }
                                        }) {
                                            Text("←")
                                        }

                                        Span(attrs = {
                                            style {
                                                property("flex", "1")
                                                property("text-align", "center")
                                                property("font-size", "14px")
                                            }
                                        }) {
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
                                                    val fromCandidateIndex = vote.getPreferenceIndex(prefIndex)
                                                    val candidateId = if (fromCandidateIndex >= 0 && fromCandidateIndex < candidates.size) {
                                                        candidates[fromCandidateIndex].id
                                                    } else {
                                                        ""
                                                    }
                                                    viewModel.updateCell(rowIndex, columnIndex + 1, fromCandidateIndex, candidateId)
                                                }
                                            }
                                            style {
                                                property("width", "24px")
                                                property("height", "24px")
                                                property("padding", "0")
                                                property("border", "1px solid #e5e7eb")
                                                property("background", "white")
                                                property("cursor", if (canMoveRight) "pointer" else "not-allowed")
                                                property("font-size", "14px")
                                                property("display", "flex")
                                                property("align-items", "center")
                                                property("justify-content", "center")
                                                property("opacity", if (canMoveRight) "1" else "0.5")
                                            }
                                        }) {
                                            Text("→")
                                        }
                                    }
                                }
                            } else {
                                // View mode
                                Td(attrs = {
                                    style {
                                        property("padding", "8px")
                                    }
                                }) {
                                    Text(cellValue)
                                }
                            }
                        }
                    }

                    // Delete button column
                    if (editMode) {
                        Td(attrs = {
                            style {
                                property("width", "60px")
                                property("text-align", "center")
                                property("padding", "4px")
                            }
                        }) {
                            Button(attrs = {
                                onClick {
                                    viewModel.deleteVote(rowIndex)
                                }
                                style {
                                    property("width", "40px")
                                    property("height", "40px")
                                    property("background", "#dc2626")
                                    property("color", "white")
                                    property("border", "none")
                                    property("border-radius", "4px")
                                    property("cursor", "pointer")
                                    property("font-size", "20px")
                                    property("line-height", "1")
                                    property("padding", "0")
                                }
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
