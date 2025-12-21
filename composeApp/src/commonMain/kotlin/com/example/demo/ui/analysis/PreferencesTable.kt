package com.example.demo.ui.analysis

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.domain.schulze.PreferenceMap

@Composable
expect fun PreferencesTable(
    preferenceMap: PreferenceMap,
    modifier: Modifier = Modifier
)
