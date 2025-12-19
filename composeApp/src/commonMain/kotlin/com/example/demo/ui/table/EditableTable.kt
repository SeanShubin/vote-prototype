package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun EditableTable(
    tableModel: TableModel<*>,
    modifier: Modifier = Modifier
)
