package com.example.demo.domain.schulze

class AnalyzerImpl : Analyzer {
    override fun analyze(
        candidateIds: List<String>,
        votes: List<Vote>
    ): Analysis {
        val preferenceMap = countVotes(votes)
        val strongestPathMap = findStrongestPaths(candidateIds, preferenceMap)
        val place = 1
        val placeMap = sortWinners(emptyMap(), place, candidateIds, strongestPathMap)
        return Analysis(preferenceMap, strongestPathMap, placeMap)
    }

    private fun countVotes(
        votes: List<Vote>
    ): PreferenceMap {
        return votes.map { it.toPreferenceMap() }.fold(PreferenceMap.empty) { a, b ->
            a + b
        }
    }

    private fun findStrongestPaths(candidateIds: List<String>, preferenceMap: PreferenceMap): VotePathMap {
        val initial = VotePathMap.create(candidateIds, preferenceMap)
        val final = candidateIds.fold(initial) { acc, candidateId ->
            acc.checkIndirectRoute(candidateId)
        }
        return final
    }

    private fun sortWinners(
        placeMap: Map<Int, List<String>>,
        place: Int,
        remainingCandidateIds: List<String>,
        votePathMap: VotePathMap
    ): Map<Int, List<String>> {
        if (remainingCandidateIds.isEmpty()) {
            return placeMap
        }
        val tiedForPlace = remainingCandidateIds.filter { votePathMap.isUndefeated(it, remainingCandidateIds) }
        val newRemainingCandidateIds = remainingCandidateIds.filter { !tiedForPlace.contains(it) }
        val newPlace = place + tiedForPlace.size
        val placeEntry = place to tiedForPlace
        val newPlaceMap = placeMap + placeEntry
        return sortWinners(newPlaceMap, newPlace, newRemainingCandidateIds, votePathMap)
    }
}
