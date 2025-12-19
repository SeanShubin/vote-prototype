package com.example.demo.model

import kotlinx.serialization.Serializable

@Serializable
data class Vote(
    val quantity: Int = 0,
    val preferenceOrder: List<String> = emptyList()
) {
    val isEmpty: Boolean get() = quantity == 0 && preferenceOrder.all { it.isBlank() }

    fun getPreference(index: Int): String =
        preferenceOrder.getOrNull(index) ?: ""

    fun withPreference(index: Int, candidateId: String): Vote {
        val newList = preferenceOrder.toMutableList()
        while (newList.size <= index) newList.add("")
        newList[index] = candidateId
        return copy(preferenceOrder = newList)
    }
}
