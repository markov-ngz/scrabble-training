package scrabble.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import scrabble.model.LanguagePreference
import scrabble.model.languagePreferenceFromName
import javax.inject.Inject
import javax.inject.Singleton

/** DataStore-backed language preference of the application display language. */
@Singleton
class DataStoreLanguagePreferenceStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : LanguagePreferenceStore {
        private val languagePreferenceDataStore = context.languagePreferenceDataStore

        override val languagePreferenceFlow: Flow<LanguagePreference> =
            languagePreferenceDataStore.data.map { preferences -> languagePreferenceFromName(preferences[LANGUAGE_KEY]) }

        override suspend fun readLanguagePreference(): LanguagePreference = languagePreferenceFlow.first()

        override suspend fun saveLanguagePreference(languagePreference: LanguagePreference) {
            languagePreferenceDataStore.edit { preferences -> preferences[LANGUAGE_KEY] = languagePreference.name }
        }

        companion object {
            private val Context.languagePreferenceDataStore by preferencesDataStore(name = "language_preference")
            private val LANGUAGE_KEY = stringPreferencesKey("language")
        }
    }
