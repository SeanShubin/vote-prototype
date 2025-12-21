package com.example.demo.ui.analysis

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.demo.domain.schulze.PreferenceMap
import org.jetbrains.compose.web.dom.*

@Composable
actual fun PreferencesTable(
    preferenceMap: PreferenceMap,
    modifier: Modifier
) {
    Table(attrs = {
        classes("analysis-table")
    }) {
        Thead {
            Tr {
                Th { Text("winner") }
                Th { Text("strength") }
                Th { Text("loser") }
            }
        }
        Tbody {
            preferenceMap.map.entries
                .sortedWith(compareBy({ it.key.winner }, { -it.value }))
                .forEach { (preference, strength) ->
                    Tr {
                        Td { Text(preference.winner) }
                        Td { Text(strength.toString()) }
                        Td { Text(preference.loser) }
                    }
                }
        }
    }
}
