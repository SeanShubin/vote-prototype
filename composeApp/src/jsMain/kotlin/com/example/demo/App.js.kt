package com.example.demo

import androidx.compose.runtime.*
import com.example.demo.persistence.createTabulatorRepository
import com.example.demo.ui.VoteTabulatorScreen
import com.example.demo.viewmodel.VoteTabulatorViewModel

@Composable
actual fun App() {
    val repository = remember { createTabulatorRepository() }
    val viewModel = remember { VoteTabulatorViewModel(repository) }

    VoteTabulatorScreen(viewModel)
}
