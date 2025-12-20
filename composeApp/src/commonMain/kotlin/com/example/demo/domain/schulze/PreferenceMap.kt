package com.example.demo.domain.schulze
class PreferenceMap(val map: Map<Preference, Int>) {
    operator fun plus(that: PreferenceMap): PreferenceMap {
        val keys:Set<Preference> = (this.map.keys + that.map.keys).toSet()
        val newMap:Map<Preference, Int> = keys.associateWith { key ->
            val a:Int = this.map[key] ?: 0
            val b:Int = that.map[key] ?: 0
            a + b
        }
        return PreferenceMap(newMap)
    }

    companion object {
        val empty = PreferenceMap(emptyMap())
    }
}
