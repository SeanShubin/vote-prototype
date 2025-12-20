package com.example.demo.domain.schulze

data class Analysis(
    val preferenceMap: PreferenceMap,
    val strongestPathMap: VotePathMap,
    val placeMap: Map<Int, List<String>>
)
