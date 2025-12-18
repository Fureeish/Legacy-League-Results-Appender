package v2.models

data class PlayerResult(
    val leagueID: LeagueID,
    val player: Player,
    val wins: Int,
    val losses: Int,
    val draws: Int
) {
    companion object {
        fun fromLine(id: LeagueID, line: String): PlayerResult {
            // e.g. | $$ 7. $$  | Filip Kwiatkowski          | $$ 2-2-0 $$ | Affinity           |

            val (nameAndSurname, result) = line.split("|").subList(2, 4)
            val (wins, losses, draws) = Regex("\\d-\\d-\\d").find(result)!!
                .groupValues
                .map(String::toInt)

            return PlayerResult(id, Player(nameAndSurname), wins, losses, draws)
        }
    }
}
