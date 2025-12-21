package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.*
import org.jetbrains.compose.web.attributes.AttrsScope
import org.w3c.dom.HTMLTableCellElement
import org.w3c.dom.events.EventTarget

@Composable
actual fun EditableTable(
    tableModel: TableModel<*>,
    modifier: Modifier
) {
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
                        val isDropdown = tableModel.isDropdownColumn(columnIndex)
                        val isNumberSpinner = tableModel.isNumberSpinnerColumn(columnIndex)

                        if (isNumberSpinner) {
                            // Render number spinner cell
                            key("cell-$rowIndex-$columnIndex") {
                                val cellValue = tableModel.getCell(rowIndex, columnIndex)
                                val currentValue = cellValue.toIntOrNull() ?: 0

                                Td(attrs = {
                                    style {
                                        property("padding", "4px")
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
                                        Button(attrs = {
                                            onClick {
                                                val newValue = maxOf(0, currentValue - 1)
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
                                            Text("−")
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
                                }
                            }
                        } else if (isDropdown) {
                            // Render dropdown cell
                            key("cell-$rowIndex-$columnIndex") {
                                val cellValue = tableModel.getCell(rowIndex, columnIndex)
                                val options = tableModel.getDropdownOptions(columnIndex)

                                Td {
                                    Select(attrs = {
                                        onChange { event ->
                                            val newValue = event.target.asDynamic().value as String
                                            tableModel.setCell(rowIndex, columnIndex, newValue)
                                        }
                                        style {
                                            property("width", "100%")
                                            property("padding", "4px")
                                            property("border", "1px solid #e5e7eb")
                                            property("font-size", "14px")
                                        }
                                    }) {
                                        options.forEach { option ->
                                            Option(
                                                value = option.value,
                                                attrs = {
                                                    if (option.value == cellValue) {
                                                        attr("selected", "selected")
                                                    }
                                                }
                                            ) {
                                                Text(option.display)
                                            }
                                        }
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
