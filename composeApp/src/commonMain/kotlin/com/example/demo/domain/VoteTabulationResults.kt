package com.example.demo.domain

import com.example.demo.domain.schulze.PreferenceMap
import com.example.demo.domain.schulze.VotePathMap

data class VoteTabulationResults(
    val preferenceMap: PreferenceMap?,
    val strongestPathMap: VotePathMap?,
    val placeMap: Map<Int, List<String>>?,
    val errors:List<String>
)
