package com.example.demo.persistence

import com.example.demo.model.VoteTabulatorState
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.browser.localStorage

actual fun createTabulatorRepository(): TabulatorRepository =
    LocalStorageTabulatorRepository()

class LocalStorageTabulatorRepository : TabulatorRepository {
    private val key = "vote-tabulator-state"
    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
    }

    override suspend fun saveState(state: VoteTabulatorState) {
        val jsonString = json.encodeToString(state)
        localStorage.setItem(key, jsonString)
    }

    override suspend fun loadState(): VoteTabulatorState {
        val jsonString = localStorage.getItem(key)
        return if (jsonString != null) {
            json.decodeFromString(jsonString)
        } else {
            VoteTabulatorState()
        }
    }
}
