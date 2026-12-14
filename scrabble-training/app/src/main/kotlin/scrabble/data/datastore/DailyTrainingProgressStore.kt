package scrabble.data.datastore

import scrabble.model.LanguagePreference
import java.time.LocalDate

/** Persists the daily training answers of each language, keyed by date. */
interface DailyTrainingProgressStore {
    /** Returns today's found words per draw index for the given language, clearing any record attached to another date. */
    suspend fun readFoundWords(
        today: LocalDate,
        languagePreference: LanguagePreference,
    ): Map<Int, List<String>>

    /** Saves the found words of every draw for the given date and language. */
    suspend fun saveFoundWords(
        date: LocalDate,
        languagePreference: LanguagePreference,
        foundWordsByDrawIndex: Map<Int, List<String>>,
    )
}
