package com.example.demo

import androidx.compose.runtime.*
import com.example.demo.persistence.createTabulatorRepository
import com.example.demo.ui.VoteTabulatorScreen
import com.example.demo.viewmodel.VoteTabulatorViewModel
import kotlinx.browser.document

@Composable
actual fun App() {
    val repository = remember { createTabulatorRepository() }
    val viewModel = remember { VoteTabulatorViewModel(repository) }

    // Log deployment timestamp to console
    LaunchedEffect(Unit) {
        val deployTime = document.querySelector("meta[name='deploy-time']")?.getAttribute("content")
        if (deployTime != null) {
            console.log("Vote Tabulator deployed: $deployTime")
        }
    }

    VoteTabulatorScreen(viewModel)
}
