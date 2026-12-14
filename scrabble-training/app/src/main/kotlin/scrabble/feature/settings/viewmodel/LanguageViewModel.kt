package scrabble.feature.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import scrabble.data.datastore.LanguagePreferenceStore
import scrabble.model.LanguagePreference
import javax.inject.Inject

/** Owns the persisted display language preference of the application. */
@HiltViewModel
class LanguageViewModel
    @Inject
    constructor(
        private val languagePreferenceStore: LanguagePreferenceStore,
    ) : ViewModel() {
        private val mutableLanguagePreference = MutableStateFlow(LanguagePreference.FRENCH)

        val languagePreference: StateFlow<LanguagePreference> = mutableLanguagePreference.asStateFlow()

        init {
            viewModelScope.launch { mutableLanguagePreference.value = languagePreferenceStore.readLanguagePreference() }
        }

        fun onLanguageChange(languagePreference: LanguagePreference) {
            mutableLanguagePreference.value = languagePreference
            viewModelScope.launch { languagePreferenceStore.saveLanguagePreference(languagePreference) }
        }
    }
