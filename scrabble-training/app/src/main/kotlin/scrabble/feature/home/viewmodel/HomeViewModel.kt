package scrabble.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import scrabble.feature.home.state.HomeUiState
import scrabble.feature.home.state.WordCheckOutcome
import scrabble.repository.ScrabbleWordRepository
import javax.inject.Inject

/** Owns the Home screen check-word flow and its behaviour requirements. */
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val scrabbleWordRepository: ScrabbleWordRepository,
    ) : ViewModel() {
        private val mutableHomeUiState = MutableStateFlow(HomeUiState())

        val homeUiState: StateFlow<HomeUiState> = mutableHomeUiState.asStateFlow()

        fun onWordInputChange(wordInput: String) {
            mutableHomeUiState.update { it.copy(wordInput = wordInput, checkOutcome = null) }
        }

        fun submitWord() {
            val homeUiState = mutableHomeUiState.value
            if (!homeUiState.isCheckButtonEnabled) return
            val submittedWord = homeUiState.trimmedWordInput
            viewModelScope.launch {
                mutableHomeUiState.update { it.copy(isChecking = true, checkOutcome = null) }
                val wordExists = scrabbleWordRepository.existsWord(submittedWord)
                mutableHomeUiState.update {
                    it.copy(
                        isChecking = false,
                        checkOutcome = if (wordExists) WordCheckOutcome.VALID else WordCheckOutcome.INVALID,
                    )
                }
            }
        }
    }
