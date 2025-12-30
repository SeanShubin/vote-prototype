package com.example.demo.persistence

import com.example.demo.model.VoteTabulatorState
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.browser.localStorage

actual class TabulatorRepository {
    private val key = "vote-tabulator-state"
    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
    }

    actual suspend fun saveState(state: VoteTabulatorState) {
        val jsonString = json.encodeToString(state)
        localStorage.setItem(key, jsonString)
    }

    actual suspend fun loadState(): VoteTabulatorState {
        val jsonString = localStorage.getItem(key)
        return if (jsonString != null) {
            json.decodeFromString(jsonString)
        } else {
            VoteTabulatorState()
        }
    }
}
