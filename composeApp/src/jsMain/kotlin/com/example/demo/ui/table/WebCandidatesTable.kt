package com.example.demo.ui.table

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.demo.viewmodel.CandidatesViewModel
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.*
import org.w3c.dom.HTMLTableCellElement
import org.w3c.dom.events.EventTarget

@Composable
actual fun CandidatesTable(
    viewModel: CandidatesViewModel,
    modifier: Modifier
) {
    val candidates by viewModel.candidates.collectAsState()
    val rowCount = candidates.size + 1  // +1 for blank last row

    Table(attrs = {
        classes("editable-table")
    }) {
        // Header
        Thead {
            Tr {
                Th { Text("id") }
                Th { Text("name") }
                Th(attrs = {
                    style {
                        property("width", "60px")
                    }
                }) {
                    Text("")
                }
            }
        }

        // Body
        Tbody {
            repeat(rowCount) { rowIndex ->
                val isBlankRow = rowIndex == candidates.size

                Tr {
                    // ID column
                    key("cell-$rowIndex-0") {
                        val cellValue = if (isBlankRow) "" else candidates[rowIndex].id
                        Td(attrs = {
                            contentEditable(true)
                            attr("data-row", rowIndex.toString())
                            attr("data-col", "0")
                        }) {
                            DisposableEffect(cellValue) {
                                val element = scopeElement as HTMLTableCellElement

                                if (element.textContent != cellValue) {
                                    element.textContent = cellValue
                                }

                                val inputListener: (dynamic) -> Unit = { event ->
                                    val target = event.target as? EventTarget
                                    val cellTarget = target.unsafeCast<HTMLTableCellElement?>()
                                    val newValue = cellTarget?.textContent ?: ""
                                    viewModel.updateCell(rowIndex, 0, newValue)
                                }

                                val focusListener: (dynamic) -> Unit = { _ ->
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

                    // Name column
                    key("cell-$rowIndex-1") {
                        val cellValue = if (isBlankRow) "" else candidates[rowIndex].name
                        Td(attrs = {
                            contentEditable(true)
                            attr("data-row", rowIndex.toString())
                            attr("data-col", "1")
                        }) {
                            DisposableEffect(cellValue) {
                                val element = scopeElement as HTMLTableCellElement

                                if (element.textContent != cellValue) {
                                    element.textContent = cellValue
                                }

                                val inputListener: (dynamic) -> Unit = { event ->
                                    val target = event.target as? EventTarget
                                    val cellTarget = target.unsafeCast<HTMLTableCellElement?>()
                                    val newValue = cellTarget?.textContent ?: ""
                                    viewModel.updateCell(rowIndex, 1, newValue)
                                }

                                val focusListener: (dynamic) -> Unit = { _ ->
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

                    // Delete button column
                    Td(attrs = {
                        style {
                            property("width", "60px")
                            property("text-align", "center")
                            property("padding", "4px")
                        }
                    }) {
                        if (!isBlankRow) {
                            Button(attrs = {
                                onClick {
                                    viewModel.deleteCandidate(rowIndex)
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
