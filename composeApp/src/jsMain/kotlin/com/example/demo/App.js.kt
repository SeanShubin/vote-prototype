package com.example.demo

import androidx.compose.runtime.*
import com.example.demo.domain.VoteTabulationEngine
import com.example.demo.persistence.createTabulatorRepository
import com.example.demo.ui.VoteTabulatorScreen
import com.example.demo.viewmodel.CandidatesViewModel
import com.example.demo.viewmodel.VoteTabulatorViewModel
import com.example.demo.viewmodel.VotesViewModel
import kotlinx.browser.document

@Composable
actual fun App() {
    val repository = remember { createTabulatorRepository() }
    val candidatesViewModel = remember { CandidatesViewModel() }
    val votesViewModel = remember { VotesViewModel(initialCandidateCount = 0) }
    val tabulationEngine = remember { VoteTabulationEngine }
    val viewModel = remember {
        VoteTabulatorViewModel(
            repository = repository,
            candidatesViewModel = candidatesViewModel,
            votesViewModel = votesViewModel,
            tabulationEngine = tabulationEngine
        )
    }

    // Log deployment timestamp to console
    LaunchedEffect(Unit) {
        val deployTime = document.querySelector("meta[name='deploy-time']")?.getAttribute("content")
        if (deployTime != null) {
            console.log("Vote Tabulator deployed: $deployTime")
        }
    }

    VoteTabulatorScreen(viewModel)
}
