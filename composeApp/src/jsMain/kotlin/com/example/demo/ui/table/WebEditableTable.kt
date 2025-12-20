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
            }
        }
    }
}
