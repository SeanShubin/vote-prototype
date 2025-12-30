package com.example.demo.persistence

import com.example.demo.model.VoteTabulatorState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import java.io.File

actual class TabulatorRepository {
    private val file = File(System.getProperty("user.home"), ".vote-tabulator.json")
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    actual suspend fun saveState(state: VoteTabulatorState) {
        withContext(Dispatchers.IO) {
            file.writeText(json.encodeToString(state))
        }
    }

    actual suspend fun loadState(): VoteTabulatorState {
        return withContext(Dispatchers.IO) {
            if (file.exists()) {
                json.decodeFromString(file.readText())
            } else {
                VoteTabulatorState()
            }
        }
    }
}
