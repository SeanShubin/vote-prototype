package com.example.demo.domain.schulze

data class Vote(
    val quantity: Int,
    val ids: List<String>
) {
    init {
        require(ids.all { it.isNotBlank() }) { "candidate id must not be blank" }
    }

    fun toPreferenceMap(): PreferenceMap {
        val map = ids.indices.flatMap { indexA ->
            (indexA + 1..<ids.size).map { indexB ->
                Preference(ids[indexA], ids[indexB]) to quantity
            }
        }.toMap()
        return PreferenceMap(map)
    }
}
