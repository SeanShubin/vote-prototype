package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.viewmodel.CandidatesViewModel

@Composable
expect fun CandidatesTable(
    viewModel: CandidatesViewModel,
    onDeleteCandidate: (Int) -> Unit,
    modifier: Modifier = Modifier
)
