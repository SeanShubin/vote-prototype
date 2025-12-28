package com.example.demo.ui.table

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.dom.*
import org.w3c.dom.HTMLTableCellElement
import org.w3c.dom.events.EventTarget

data class CellPosition(val row: Int, val col: Int)

@Composable
actual fun EditableTable(
    tableModel: TableModel<*>,
    modifier: Modifier
) {
    var draggedCell by remember { mutableStateOf<CellPosition?>(null) }
    var dragOverCell by remember { mutableStateOf<CellPosition?>(null) }
    Table(attrs = {
        classes("editable-table")
    }) {
        // Header
        Thead {
            Tr {
                tableModel.columnNames.forEach { columnName ->
                    Th { Text(columnName) }
                }
                if (tableModel.hasDeleteColumn) {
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
            repeat(tableModel.rowCount) { rowIndex ->
                Tr {
                    repeat(tableModel.columnNames.size) { columnIndex ->
                        val isNumberSpinner = tableModel.isNumberSpinnerColumn(columnIndex)

                        if (isNumberSpinner) {
                            // Render number spinner cell
                            key("cell-$rowIndex-$columnIndex") {
                                val cellValue = tableModel.getCell(rowIndex, columnIndex)
                                val currentValue = cellValue.toIntOrNull() ?: 1

                                Td(attrs = {
                                    style {
                                        property("padding", "4px")
                                    }
                                }) {
                                    if (tableModel.editMode) {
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
                                                        tableModel.setCell(rowIndex, columnIndex, newValue.toString())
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
                                                        tableModel.setCell(rowIndex, columnIndex, newValue)
                                                    } else if (newValue.isEmpty()) {
                                                        // Allow empty while typing
                                                        tableModel.setCell(rowIndex, columnIndex, newValue)
                                                    }
                                                }
                                                onFocusOut {
                                                    // If empty on blur, reset to 1
                                                    if (cellValue.isEmpty() || cellValue.toIntOrNull() == null || cellValue.toInt() < 1) {
                                                        tableModel.setCell(rowIndex, columnIndex, "1")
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
                                                    tableModel.setCell(rowIndex, columnIndex, newValue.toString())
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
                                        // View mode: just show the value
                                        Text(cellValue)
                                    }
                                }
                            }
                        } else if (tableModel.isDraggableColumn(columnIndex)) {
                            // Render draggable (non-editable) cell with arrow buttons
                            key("cell-$rowIndex-$columnIndex") {
                                val cellValue = tableModel.getCell(rowIndex, columnIndex)

                                if (tableModel.editMode) {
                                    val position = CellPosition(rowIndex, columnIndex)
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
                                            // Only set background-color when dragging/dragOver to allow CSS hover to work
                                            if (isDragging) {
                                                property("background-color", "#d3d3d3")
                                            } else if (isDragOver) {
                                                property("background-color", "#add8e6")
                                            }
                                        }

                                        // Drag start
                                        onDragStart { event ->
                                            draggedCell = position
                                            event.dataTransfer?.effectAllowed = "move"
                                            event.dataTransfer?.setData("text/plain", "$rowIndex,$columnIndex")
                                        }

                                        // Drag end
                                        onDragEnd {
                                            draggedCell = null
                                            dragOverCell = null
                                        }

                                        // Drag over - must prevent default to allow drop
                                        onDragOver { event ->
                                            event.preventDefault()
                                            if (tableModel.isDraggableColumn(columnIndex)) {
                                                dragOverCell = position
                                            }
                                        }

                                        // Drag leave
                                        onDragLeave {
                                            dragOverCell = null
                                        }

                                        // Drop
                                        onDrop { event ->
                                            event.preventDefault()

                                            val fromData = event.dataTransfer?.getData("text/plain")
                                            val parts = fromData?.split(",")
                                            if (parts != null && parts.size == 2) {
                                                val fromRow = parts[0].toIntOrNull()
                                                val fromCol = parts[1].toIntOrNull()

                                                if (fromRow != null && fromCol != null &&
                                                    fromRow == rowIndex &&
                                                    tableModel.isDraggableColumn(fromCol) &&
                                                    tableModel.isDraggableColumn(columnIndex)) {
                                                    // Swap cells within same row
                                                    tableModel.swapCells(rowIndex, fromCol, columnIndex)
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
                                            val canMoveLeft = columnIndex > 1 && tableModel.isDraggableColumn(columnIndex - 1)
                                            Button(attrs = {
                                                if (!canMoveLeft) {
                                                    attr("disabled", "disabled")
                                                }
                                                onClick { event ->
                                                    if (canMoveLeft) {
                                                        event.stopPropagation()
                                                        tableModel.swapCells(rowIndex, columnIndex, columnIndex - 1)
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
                                            val canMoveRight = columnIndex < tableModel.columnNames.size - 1 &&
                                                               tableModel.isDraggableColumn(columnIndex + 1)
                                            Button(attrs = {
                                                if (!canMoveRight) {
                                                    attr("disabled", "disabled")
                                                }
                                                onClick { event ->
                                                    if (canMoveRight) {
                                                        event.stopPropagation()
                                                        tableModel.swapCells(rowIndex, columnIndex, columnIndex + 1)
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
                                    // View mode: just show the value
                                    Td(attrs = {
                                        style {
                                            property("padding", "8px")
                                        }
                                    }) {
                                        Text(cellValue)
                                    }
                                }
                            }
                        } else {
                            // Render editable text cell
                            key("cell-$rowIndex-$columnIndex") {
                                val cellValue = tableModel.getCell(rowIndex, columnIndex)
                                Td(attrs = {
                                    contentEditable(true)
                                    attr("data-row", rowIndex.toString())
                                    attr("data-col", columnIndex.toString())
                                }) {
                                    // Setup element and event listener
                                    DisposableEffect(cellValue) {
                                        val element = scopeElement as HTMLTableCellElement

                                        // Set initial content - only if different to avoid cursor jumping
                                        if (element.textContent != cellValue) {
                                            element.textContent = cellValue
                                        }

                                        val inputListener: (dynamic) -> Unit = { event ->
                                            val target = event.target as? EventTarget
                                            val cellTarget = target.unsafeCast<HTMLTableCellElement?>()
                                            val newValue = cellTarget?.textContent ?: ""
                                            tableModel.setCell(rowIndex, columnIndex, newValue)
                                        }

                                        val focusListener: (dynamic) -> Unit = { _ ->
                                            // Select all text when cell gains focus
                                            val selection = window.asDynamic().getSelection()
                                            val range = document.asDynamic().createRange()
                                            range.selectNodeContents(element)
                                            selection.removeAllRanges()
                                            selection.addRange(range)
                                        }

                                        element.addEventListener("input", inputListener)
                                        element.addEventListener("focus", focusListener)

                                        onDispose {
                                            element.removeEventListener("input", inputListener)
                                            element.removeEventListener("focus", focusListener)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Delete button column
                    if (tableModel.hasDeleteColumn) {
                        Td(attrs = {
                            style {
                                property("width", "60px")
                                property("text-align", "center")
                                property("padding", "4px")
                            }
                        }) {
                            if (!tableModel.isBlankRow(rowIndex)) {
                                Button(attrs = {
                                    onClick {
                                        tableModel.deleteRow(rowIndex)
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
}
