package com.example.demo

import androidx.compose.runtime.*
import com.example.demo.domain.PreferenceOrderService
import com.example.demo.domain.SampleDataProvider
import com.example.demo.domain.VoteReorderingService
import com.example.demo.domain.VoteTabulationEngine
import com.example.demo.domain.VoteTabulatorMapper
import com.example.demo.persistence.TabulatorRepository
import com.example.demo.ui.VoteTabulatorScreen
import com.example.demo.usecase.AutoSaveUseCase
import com.example.demo.usecase.DeleteCandidateUseCase
import com.example.demo.usecase.LoadStateUseCase
import com.example.demo.viewmodel.CandidatesViewModel
import com.example.demo.viewmodel.VoteTabulatorViewModel
import com.example.demo.viewmodel.VotesViewModel
import kotlinx.browser.document

@Composable
actual fun App() {
    val repository = remember { TabulatorRepository() }
    val autoSaveUseCase = remember { AutoSaveUseCase(repository) }
    val loadStateUseCase = remember { LoadStateUseCase(repository) }
    val deleteCandidateUseCase = remember { DeleteCandidateUseCase() }
    val sampleDataProvider = remember { SampleDataProvider() }
    val preferenceOrderService = remember { PreferenceOrderService() }
    val mapper = remember { VoteTabulatorMapper() }
    val reorderingService = remember { VoteReorderingService(mapper) }
    val candidatesViewModel = remember { CandidatesViewModel() }
    val votesViewModel = remember { VotesViewModel(initialCandidateCount = 0, preferenceOrderService) }
    val tabulationEngine = remember { VoteTabulationEngine(mapper) }
    val viewModel = remember {
        VoteTabulatorViewModel(
            autoSaveUseCase = autoSaveUseCase,
            loadStateUseCase = loadStateUseCase,
            deleteCandidateUseCase = deleteCandidateUseCase,
            sampleDataProvider = sampleDataProvider,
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

    VoteTabulatorScreen(viewModel, reorderingService)
}
