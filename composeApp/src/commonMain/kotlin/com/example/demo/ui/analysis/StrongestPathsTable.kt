package com.example.demo.ui.analysis

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.domain.schulze.VotePathMap

@Composable
expect fun StrongestPathsTable(
    strongestPathMap: VotePathMap,
    modifier: Modifier = Modifier
)
