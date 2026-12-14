package scrabble.data.datastore

import scrabble.model.LanguagePreference

/** A persisted training draw with the words already found by the user. */
data class TrainingDrawRecord(
    val draw: List<String>,
    val foundWords: List<String>,
)

/** Persists the generated training draws and their found words of each language. */
interface TrainingProgressStore {
    /** Returns the persisted training draw records of the given language. */
    suspend fun readTrainingDraws(languagePreference: LanguagePreference): List<TrainingDrawRecord>

    /** Saves the training draw records of the given language, replacing the previously stored ones. */
    suspend fun saveTrainingDraws(
        languagePreference: LanguagePreference,
        trainingDrawRecords: List<TrainingDrawRecord>,
    )
}
