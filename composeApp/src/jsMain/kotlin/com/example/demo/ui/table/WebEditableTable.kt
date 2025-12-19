package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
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
            }
        }

        // Body
        Tbody {
            repeat(tableModel.rowCount) { rowIndex ->
                Tr {
                    repeat(tableModel.columnNames.size) { columnIndex ->
                        // Use key to ensure proper identity for each cell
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

                                    val listener: (dynamic) -> Unit = { event ->
                                        val target = event.target as? EventTarget
                                        val cellTarget = target.unsafeCast<HTMLTableCellElement?>()
                                        val newValue = cellTarget?.textContent ?: ""
                                        tableModel.setCell(rowIndex, columnIndex, newValue)
                                    }
                                    element.addEventListener("input", listener)

                                    onDispose {
                                        element.removeEventListener("input", listener)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
