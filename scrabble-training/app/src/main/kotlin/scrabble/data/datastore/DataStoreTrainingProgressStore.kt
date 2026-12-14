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
import javax.inject.Inject
import javax.inject.Singleton

/** DataStore-backed training progress: the generated draws and their found words, kept per language. */
@Singleton
class DataStoreTrainingProgressStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : TrainingProgressStore {
        private val applicationContext = context.applicationContext
        private val progressDataStoresByLanguage = mutableMapOf<LanguagePreference, DataStore<Preferences>>()

        override suspend fun readTrainingDraws(languagePreference: LanguagePreference): List<TrainingDrawRecord> {
            val storedDraws = progressDataStore(languagePreference).data.first()[DRAWS_KEY] ?: return emptyList()
            return storedDraws.split(DRAW_SEPARATOR).filter { storedDraw -> storedDraw.isNotEmpty() }.map { storedDraw ->
                val drawSections = storedDraw.split(SECTION_SEPARATOR)
                TrainingDrawRecord(
                    draw = drawSections.first().map { letter -> letter.toString() },
                    foundWords = drawSections.last().split(WORD_SEPARATOR).filter { word -> word.isNotEmpty() },
                )
            }
        }

        override suspend fun saveTrainingDraws(
            languagePreference: LanguagePreference,
            trainingDrawRecords: List<TrainingDrawRecord>,
        ) {
            progressDataStore(languagePreference).edit { preferences ->
                if (trainingDrawRecords.isEmpty()) {
                    preferences.clear()
                } else {
                    preferences[DRAWS_KEY] =
                        trainingDrawRecords.joinToString(DRAW_SEPARATOR) { trainingDrawRecord ->
                            trainingDrawRecord.draw.joinToString("") + SECTION_SEPARATOR +
                                trainingDrawRecord.foundWords.joinToString(WORD_SEPARATOR)
                        }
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
            "training_progress_${languagePreference.name.lowercase()}"

        companion object {
            private val DRAWS_KEY = stringPreferencesKey("draws")
            private const val DRAW_SEPARATOR = "|"
            private const val SECTION_SEPARATOR = ";"
            private const val WORD_SEPARATOR = ","
        }
    }
