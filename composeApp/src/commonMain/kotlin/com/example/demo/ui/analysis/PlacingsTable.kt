package com.example.demo.ui.analysis

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.model.Candidate

@Composable
expect fun PlacingsTable(
    placeMap: Map<Int, List<String>>,
    candidates: List<Candidate>,
    modifier: Modifier = Modifier
)
