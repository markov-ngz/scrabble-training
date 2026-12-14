package scrabble.data.datastore

import kotlinx.coroutines.flow.Flow
import scrabble.model.LanguagePreference

/** Persists the selected display language of the application. */
interface LanguagePreferenceStore {
    /** Emits the persisted language preference and every subsequent change. */
    val languagePreferenceFlow: Flow<LanguagePreference>

    /** Returns the persisted language preference. */
    suspend fun readLanguagePreference(): LanguagePreference

    /** Saves the selected language preference. */
    suspend fun saveLanguagePreference(languagePreference: LanguagePreference)
}
