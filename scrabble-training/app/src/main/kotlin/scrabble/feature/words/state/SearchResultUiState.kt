package scrabble.feature.words.state

import scrabble.feature.words.model.SearchResultUiModel

/** Outcome of a dictionary search. */
sealed interface SearchResultUiState {
    data object Idle : SearchResultUiState

    data object Loading : SearchResultUiState

    data class Results(
        val searchResultUiModels: List<SearchResultUiModel>,
    ) : SearchResultUiState

    data object Empty : SearchResultUiState

    data object Error : SearchResultUiState
}
