package com.example.demo.ui.table

interface TableModel<T> {
    val columnNames: List<String>
    fun getRows(): List<T>
    val rowCount: Int get() = getRows().size + 1  // +1 for blank last row

    fun getCell(rowIndex: Int, columnIndex: Int): String
    fun setCell(rowIndex: Int, columnIndex: Int, value: String)
    fun isBlankRow(rowIndex: Int): Boolean = rowIndex == getRows().size
}
