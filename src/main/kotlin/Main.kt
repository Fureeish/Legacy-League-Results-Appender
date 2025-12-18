import java.io.File

import models.LeagueStandingsPlayerRecord
import models.SeasonStandingsPlayerRecord
import v2.repositories.PlayerResultRepository

const val MATH_MODE = "$$"
const val COLUMN_SEPARATOR = "|"

fun main() {
    val playerRepository = PlayerResultRepository()

    val allResults = playerRepository.getWholeSeasonResultsFrom(
        File("""C:\Users\fk\WebstormProjects\lordsoflegacy.github.io\_posts\Season 2""")
    )

    allResults.forEach { (player, results) ->
        print("$player ")
        println(results.joinToString(separator = COLUMN_SEPARATOR) { "${it.score}" })
    }
}

fun firstVersion() {
    val playerSeasonStandingsPath = """..."""
    val newestLeagueStandingsPath = """..."""
    val seasonNumber = 2

    val preamble = getPreamble(playerSeasonStandingsPath)
    val playerSeasonStandings = getPlayerStandings(playerSeasonStandingsPath, SeasonStandingsPlayerRecord)
    val playerLeagueStandings = getPlayerStandings(newestLeagueStandingsPath, LeagueStandingsPlayerRecord)
    val links = getLinks(playerSeasonStandingsPath)

    addNewScoreColumnToAllPlayers(playerSeasonStandings)
    val numberOfLeaguesSoFar = playerSeasonStandings.first().scores.size

    for (newLeagueResult in playerLeagueStandings) {
        /*
         * I'm using `contains` rather than `==` for comparing names
         * because sometimes the file with standings contains some extra HTML
         * for meme purposes.
         */
        val seasonRecord = playerSeasonStandings.find {
            it.nameAndSurname.contains(newLeagueResult.nameAndSurname)
        } ?: run {
            val emptyScoresForAllLeaguesPlayedSoFar = MutableList<Int?>(numberOfLeaguesSoFar) { null }
            val standingsForNewPlayer = SeasonStandingsPlayerRecord(
                newLeagueResult.nameAndSurname, emptyScoresForAllLeaguesPlayedSoFar
            )

            playerSeasonStandings.add(standingsForNewPlayer)

            standingsForNewPlayer
        }

        seasonRecord.scores.let { it[it.lastIndex] = newLeagueResult.pointsScored }
    }

    playerSeasonStandings.sort()

    val firstRow = getColumnNames(numberOfLeaguesSoFar, seasonNumber)
    val secondRow = getColumnAlignments(numberOfLeaguesSoFar)

    val newFileContent = buildString {
        append(preamble.joinToString(separator = "\n", postfix = "\n"))

        append("$firstRow\n")
        append("$secondRow\n")
        for ((index, player) in playerSeasonStandings.withIndex()) {
            append("$COLUMN_SEPARATOR $MATH_MODE ${index + 1}. $MATH_MODE $player\n")

        }
        append("\n")
        append(links.joinToString(separator = "\n", postfix = "\n"))

        append("[league-$seasonNumber-$numberOfLeaguesSoFar]: ../Legacy-League-$seasonNumber-$numberOfLeaguesSoFar\n")
        append("\n")
        append("---\n")
        append("\n")
    }

    File(playerSeasonStandingsPath).writeText(newFileContent)
}

fun getPreamble(path: String) = File(path)
    .useLines { lines ->
        lines.take(16).toList()
    }

fun getLinks(path: String) = File(path)
    .useLines { lines ->
        lines
            .dropWhile { it.isEmpty() || it.first() != '|' }
            .dropWhile { it.isNotEmpty() && it.first() == '|' }
            .drop(1)
            .takeWhile(String::isNotEmpty)
            .toList()
    }

private fun getColumnNames(numberOfLeaguesSoFar: Int, seasonNumber: Int): String {
    val columns = mutableListOf("Place", "Name and surname", "Total points")
    columns += (1..numberOfLeaguesSoFar)
        .map { "[$it][league-$seasonNumber-$it]" }
        .toList()

    return columns.joinToString(
        prefix = COLUMN_SEPARATOR,
        postfix = COLUMN_SEPARATOR,
        separator = COLUMN_SEPARATOR
    )
}

fun getColumnAlignments(numberOfLeaguesSoFar: Int): String {
    val alignments = mutableListOf(":-:", "-")
    alignments += (0..numberOfLeaguesSoFar)
        .map { ":-:" }
        .toList()

    return alignments.joinToString(
        prefix = COLUMN_SEPARATOR,
        postfix = COLUMN_SEPARATOR,
        separator = COLUMN_SEPARATOR
    )
}

private fun addNewScoreColumnToAllPlayers(playerSeasonStandings: List<SeasonStandingsPlayerRecord>) {
    playerSeasonStandings.forEach { it.scores += null }
}

private fun <T> getPlayerStandings(path: String, factory: FactoryFor<T>): MutableList<T> {
    return File(path).useLines { lines ->
        lines
            .filter { it.startsWith(COLUMN_SEPARATOR) }
            .drop(2)
            .map(factory::fromLine)
            .toMutableList()
    }
}