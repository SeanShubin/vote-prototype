package com.example.demo.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.domain.VoteReorderingService
import com.example.demo.model.Candidate
import com.example.demo.viewmodel.VotesViewModel

@Composable
expect fun VotesTable(
    viewModel: VotesViewModel,
    candidates: List<Candidate>,
    reorderingService: VoteReorderingService,
    editMode: Boolean,
    modifier: Modifier = Modifier
)
