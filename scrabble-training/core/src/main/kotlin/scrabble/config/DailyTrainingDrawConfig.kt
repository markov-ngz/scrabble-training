package scrabble.config

import java.time.LocalDate

object DailyTrainingDrawConfig {
    val tileNumbers: List<Int> = listOf(3, 4, 5, 6, 7)

    /** Deterministic per-date seed, identical for every user on a given day. */
    fun dailySeed(date: LocalDate): Int = date.year * 10000 + date.monthValue * 100 + date.dayOfMonth
}
