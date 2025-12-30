package com.example.demo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.example.demo.domain.VoteTabulationEngine
import com.example.demo.persistence.createTabulatorRepository
import com.example.demo.ui.VoteTabulatorScreen
import com.example.demo.viewmodel.CandidatesViewModel
import com.example.demo.viewmodel.VoteTabulatorViewModel
import com.example.demo.viewmodel.VotesViewModel

@Composable
actual fun App() {
    MaterialTheme {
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

        VoteTabulatorScreen(viewModel)
    }
}
