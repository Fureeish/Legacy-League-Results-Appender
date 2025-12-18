package v2.services

import v2.models.Player
import v2.models.PlayerResult

class SeasonStandingsService {
    fun makeSeasonStandings(preamble: String, fullResults: List<Pair<Player, List<PlayerResult>>>, postamble: String) {
        val columnSeparator = "|"
        val mathMode = "$$"

        val sortedResults = fullResults.sortedBy { (_, results) -> results.sumOf { it.score?.points ?: 0 } }

        sortedResults.joinToString(separator = "\n") { (player, results) ->

        }
    }
}