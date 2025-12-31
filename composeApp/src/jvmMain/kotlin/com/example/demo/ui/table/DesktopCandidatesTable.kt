package com.example.demo.ui.table

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo.viewmodel.CandidatesViewModel

@Composable
actual fun CandidatesTable(
    viewModel: CandidatesViewModel,
    onDeleteCandidate: (Int) -> Unit,
    modifier: Modifier
) {
    val candidates by viewModel.candidates.collectAsState()
    val rowCount = candidates.size + 1  // +1 for blank last row
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Column(modifier = modifier) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF9FAFB))
                .border(1.dp, Color(0xFFE5E7EB))
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color(0xFFE5E7EB))
                    .padding(8.dp)
            ) {
                Text(
                    text = "id",
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF374151),
                    fontSize = 14.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color(0xFFE5E7EB))
                    .padding(8.dp)
            ) {
                Text(
                    text = "name",
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF374151),
                    fontSize = 14.sp
                )
            }
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .border(1.dp, Color(0xFFE5E7EB))
                    .padding(8.dp)
            ) {
                Text(
                    text = "",
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF374151),
                    fontSize = 14.sp
                )
            }
        }

        // Data rows
        repeat(rowCount) { rowIndex ->
            val isBlankRow = rowIndex == candidates.size

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE5E7EB))
            ) {
                // ID column (column 0)
                val isSelected0 = selectedCell == Pair(rowIndex, 0)
                val cellValue0 = if (isBlankRow) "" else candidates[rowIndex].id

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            if (focusState.hasFocus && !isSelected0) {
                                selectedCell = Pair(rowIndex, 0)
                            }
                        }
                        .clickable { selectedCell = Pair(rowIndex, 0) }
                        .border(1.dp, Color(0xFFE5E7EB))
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (isSelected0) {
                        val focusRequester = remember { FocusRequester() }
                        var textFieldValue by remember(cellValue0) {
                            mutableStateOf(TextFieldValue(cellValue0, selection = TextRange(cellValue0.length)))
                        }

                        TextField(
                            value = textFieldValue,
                            onValueChange = { newValue ->
                                textFieldValue = newValue
                                viewModel.updateCell(rowIndex, 0, newValue.text)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )

                        LaunchedEffect(Unit) {
                            focusRequester.requestFocus()
                        }
                    } else {
                        Text(
                            text = cellValue0,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Name column (column 1)
                val isSelected1 = selectedCell == Pair(rowIndex, 1)
                val cellValue1 = if (isBlankRow) "" else candidates[rowIndex].name

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            if (focusState.hasFocus && !isSelected1) {
                                selectedCell = Pair(rowIndex, 1)
                            }
                        }
                        .clickable { selectedCell = Pair(rowIndex, 1) }
                        .border(1.dp, Color(0xFFE5E7EB))
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (isSelected1) {
                        val focusRequester = remember { FocusRequester() }
                        var textFieldValue by remember(cellValue1) {
                            mutableStateOf(TextFieldValue(cellValue1, selection = TextRange(cellValue1.length)))
                        }

                        TextField(
                            value = textFieldValue,
                            onValueChange = { newValue ->
                                textFieldValue = newValue
                                viewModel.updateCell(rowIndex, 1, newValue.text)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )

                        LaunchedEffect(Unit) {
                            focusRequester.requestFocus()
                        }
                    } else {
                        Text(
                            text = cellValue1,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Delete button column
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .border(1.dp, Color(0xFFE5E7EB))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isBlankRow) {
                        OutlinedButton(
                            onClick = { onDeleteCandidate(rowIndex) },
                            modifier = Modifier.size(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFFDC2626),
                                contentColor = Color.White
                            )
                        ) {
                            Text("×", fontSize = 20.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
