package com.example.demo.domain.schulze

data class VotePathMap(val candidateIds: List<String>, val votePathByPreference: Map<Preference, VotePath>) {
    fun checkIndirectRoute(candidateId: String): VotePathMap {
        val newVotePathByPreference = votePathByPreference.map { (preference, currentPath) ->
            val entry = Pair(preference, currentPath)
            val (winnerId, loserId) = preference
            if (candidateId == winnerId || candidateId == loserId) {
                entry
            } else {
                val routeTo = Preference(winnerId, candidateId)
                val routeFrom = Preference(candidateId, loserId)
                val pathTo = votePathByPreference[routeTo] ?: VotePath.default(routeTo)
                val pathFrom = votePathByPreference[routeFrom] ?: VotePath.default(routeFrom)
                val newPath = if (pathTo.overlaps(pathFrom)) {
                    currentPath
                } else {
                    val possiblePath = pathTo + pathFrom
                    if (possiblePath.strength > currentPath.strength) {
                        possiblePath
                    } else {
                        currentPath
                    }
                }
                preference to newPath
            }
        }.toMap()
        return VotePathMap(candidateIds, newVotePathByPreference)
    }

    fun isUndefeated(candidateId: String, competitorIds: List<String>): Boolean {
        return competitorIds.all { competitorId ->
            val winPreference = Preference(candidateId, competitorId)
            val losePreference = Preference(competitorId, candidateId)
            val winPath = votePathByPreference[winPreference]
            val losePath = votePathByPreference[losePreference]
            val winStrength = winPath?.strength ?: 0
            val loseStrength = losePath?.strength ?: 0
            winStrength >= loseStrength
        }
    }

    companion object {
        fun create(candidateIds: List<String>, preferenceMap: PreferenceMap): VotePathMap {
            val map = candidateIds.flatMap { winnerId ->
                candidateIds.filter { it != winnerId }.map { loserId ->
                    val preference = Preference(winnerId, loserId)
                    val quantity = preferenceMap.map[preference] ?: 0
                    val votePath = VotePath.create(preference, quantity)
                    preference to votePath
                }
            }.toMap()
            return VotePathMap(candidateIds, map)
        }
    }
}
