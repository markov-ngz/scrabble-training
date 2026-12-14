package scrabble.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import scrabble.model.LanguagePreference
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** DataStore-backed daily progress: one record of date plus found words per draw index, kept per language. */
@Singleton
class DataStoreDailyTrainingProgressStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : DailyTrainingProgressStore {
        private val applicationContext = context.applicationContext
        private val progressDataStoresByLanguage = mutableMapOf<LanguagePreference, DataStore<Preferences>>()

        override suspend fun readFoundWords(
            today: LocalDate,
            languagePreference: LanguagePreference,
        ): Map<Int, List<String>> {
            val progress = progressDataStore(languagePreference).data.first()
            val storedDate = progress[DATE_KEY]
            if (storedDate == null || storedDate != today.toString()) {
                progressDataStore(languagePreference).edit { preferences -> preferences.clear() }
                return emptyMap()
            }
            val storedAnswers = progress[ANSWERS_KEY] ?: return emptyMap()
            return storedAnswers
                .split(DRAW_SEPARATOR)
                .mapIndexed { drawIndex, drawAnswers ->
                    drawIndex to drawAnswers.split(WORD_SEPARATOR).filter { it.isNotEmpty() }
                }.toMap()
        }

        override suspend fun saveFoundWords(
            date: LocalDate,
            languagePreference: LanguagePreference,
            foundWordsByDrawIndex: Map<Int, List<String>>,
        ) {
            progressDataStore(languagePreference).edit { preferences ->
                preferences[DATE_KEY] = date.toString()
                preferences[ANSWERS_KEY] =
                    foundWordsByDrawIndex.keys.sorted().joinToString(DRAW_SEPARATOR) { drawIndex ->
                        foundWordsByDrawIndex[drawIndex].orEmpty().joinToString(WORD_SEPARATOR)
                    }
            }
        }

        private fun progressDataStore(languagePreference: LanguagePreference) =
            progressDataStoresByLanguage.getOrPut(languagePreference) {
                PreferenceDataStoreFactory.create(
                    scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
                    produceFile = {
                        applicationContext.preferencesDataStoreFile(progressDataStoreName(languagePreference))
                    },
                )
            }

        private fun progressDataStoreName(languagePreference: LanguagePreference): String =
            "daily_training_progress_${languagePreference.name.lowercase()}"

        companion object {
            private val DATE_KEY = stringPreferencesKey("date")
            private val ANSWERS_KEY = stringPreferencesKey("answers")
            private const val DRAW_SEPARATOR = "|"
            private const val WORD_SEPARATOR = ","
        }
    }
