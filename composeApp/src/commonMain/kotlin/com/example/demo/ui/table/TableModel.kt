package com.example.demo.ui.table

interface TableModel<T> {
    val columnNames: List<String>
    val hasDeleteColumn: Boolean get() = true
    fun getRows(): List<T>
    val rowCount: Int get() = getRows().size + 1  // +1 for blank last row

    fun getCell(rowIndex: Int, columnIndex: Int): String
    fun setCell(rowIndex: Int, columnIndex: Int, value: String)
    fun deleteRow(rowIndex: Int)
    fun isBlankRow(rowIndex: Int): Boolean = rowIndex == getRows().size
}
