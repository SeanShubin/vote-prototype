package com.example.demo.model

import kotlinx.serialization.Serializable

@Serializable
data class Vote(
    val quantity: Int = 0,
    val preferenceOrder: List<Int> = emptyList()  // Stores candidate indices, not IDs
) {
    val isEmpty: Boolean get() = quantity == 0 && preferenceOrder.all { it == -1 }

    fun getPreferenceIndex(index: Int): Int =
        preferenceOrder.getOrNull(index) ?: -1

    fun withPreferenceIndex(index: Int, candidateIndex: Int): Vote {
        val newList = preferenceOrder.toMutableList()
        while (newList.size <= index) newList.add(-1)
        newList[index] = candidateIndex
        return copy(preferenceOrder = newList)
    }
}
