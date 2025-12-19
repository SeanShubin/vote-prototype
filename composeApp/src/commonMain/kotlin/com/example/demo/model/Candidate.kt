package com.example.demo.model

import kotlinx.serialization.Serializable

@Serializable
data class Candidate(
    val id: String = "",
    val name: String = ""
) {
    val isEmpty: Boolean get() = id.isBlank() && name.isBlank()
}
