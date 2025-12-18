package v2.repositories

import v2.models.LeagueID
import v2.models.Player
import v2.models.PlayerResult
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2

class PlayerResultRepository {
    fun getWholeSeasonResultsFrom(seasonDirectory: File): List<Pair<Player, List<PlayerResult>>> {
        val allResults = getResultsFromDirectory(seasonDirectory)
        val lastLeaguesIndex = allResults.maxOfOrNull { it.leagueID.index } ?: 0

        return allResults
            .groupBy { it.player }
            .map { (player, results) ->
                val leagueResultsById = results.associateBy { it.leagueID.index }

                val resultsWithAbsencesMarked = (1..lastLeaguesIndex).map { index ->
                    leagueResultsById[index] ?: PlayerResult(
                        LeagueID(results.first().leagueID.season, index), player, null
                    )
                }

                player to resultsWithAbsencesMarked
            }
    }

    fun getResultsFromDirectory(seasonDirectory: File): List<PlayerResult> =
        seasonDirectory
            .walk()
            .maxDepth(1)
            .filter(this::isSingleLeagueResultFile)
            .flatMap { getResultsFromFile(it) }
            .toList()

    private fun isSingleLeagueResultFile(file: File) =
        file.name.matches(".*League-\\d+-\\d+.md".toRegex())

    fun getResultsFromFile(reportFile: File): List<PlayerResult> =
        reportFile.useLines { lines ->
            val (season, index) = reportFile.name
                .substringAfter("League-")
                .substringBefore(".md")
                .split("-")
                .map(String::toInt)

            val id = LeagueID(season, index)

            lines
                .dropWhile { !isResultsTableRow(it) }
                .drop(2)
                .takeWhile(this::isResultsTableRow)
                .map { PlayerResult.fromLine(id, it) }
                .toList()
        }

    private fun isResultsTableRow(line: String) = line.startsWith("|")
}