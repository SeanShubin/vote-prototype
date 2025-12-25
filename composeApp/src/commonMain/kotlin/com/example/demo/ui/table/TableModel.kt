package com.example.demo.ui.table

data class DropdownOption(val value: String, val display: String)

interface TableModel<T> {
    val columnNames: List<String>
    val hasDeleteColumn: Boolean get() = true
    val editMode: Boolean get() = true
    fun getRows(): List<T>
    val rowCount: Int get() = getRows().size + 1  // +1 for blank last row

    fun getCell(rowIndex: Int, columnIndex: Int): String
    fun setCell(rowIndex: Int, columnIndex: Int, value: String)
    fun deleteRow(rowIndex: Int)
    fun isBlankRow(rowIndex: Int): Boolean = rowIndex == getRows().size

    fun isNumberSpinnerColumn(columnIndex: Int): Boolean = false

    // Drag and drop support
    fun isDraggableColumn(columnIndex: Int): Boolean = false
    fun swapCells(rowIndex: Int, fromCol: Int, toCol: Int)
}
