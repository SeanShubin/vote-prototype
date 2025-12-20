package com.example.demo.domain.schulze

data class VotePath(val beginning: String, val remain: List<VotePathPart>) {
    init {
        require(remain.isNotEmpty()) { "Path must connect to something" }
        val candidates = listOf(beginning) + remain.map { it.candidateId }
        require(candidates.size == candidates.distinct().size) {
            val candidatesString = candidates.joinToString(",", "'", "'")
            "Path must not contain duplicates: $candidatesString"
        }
    }

    val strength: Int get() = remain.map { it.quantity }.min()

    data class VotePathPart(val quantity: Int, val candidateId: String)

    val ending: String get() = remain.last().candidateId

    fun toList(): List<Any> {
        val result = mutableListOf<Any>()
        result.add(beginning)
        remain.forEach {
            result.add(it.quantity)
            result.add(it.candidateId)
        }
        return result
    }

    operator fun plus(that: VotePath): VotePath {
        require(ending == that.beginning) { "Ending of first connection must match beginning of second connection" }
        return VotePath(beginning, this.remain + that.remain)
    }

    fun overlaps(that: VotePath): Boolean {
        val thisExceptLast = listOf(beginning) + this.remain.map { it.candidateId }.dropLast(1)
        val thatExceptFirst = that.remain.map { it.candidateId }
        val all = thisExceptLast + thatExceptFirst
        return all.size != all.distinct().size
    }

    companion object {
        fun default(preference: Preference): VotePath {
            val beginning = preference.winner
            val ending = preference.loser
            val quantity = 0
            val votePathPart = VotePathPart(quantity, ending)
            val remain = listOf(votePathPart)
            return VotePath(beginning, remain)
        }

        fun create(preference: Preference, quantity: Int): VotePath {
            val beginning = preference.winner
            val ending = preference.loser
            val votePathPart = VotePathPart(quantity, ending)
            val remain = listOf(votePathPart)
            return VotePath(beginning, remain)
        }
    }
}
