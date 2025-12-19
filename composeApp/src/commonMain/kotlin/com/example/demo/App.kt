package com.example.demo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.example.demo.persistence.createTabulatorRepository
import com.example.demo.ui.VoteTabulatorScreen
import com.example.demo.viewmodel.VoteTabulatorViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        val repository = remember { createTabulatorRepository() }
        val viewModel = remember { VoteTabulatorViewModel(repository) }

        VoteTabulatorScreen(viewModel)
    }
}