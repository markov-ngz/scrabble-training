package scrabble.feature.words.state

import scrabble.repository.OrderByType
import scrabble.repository.SearchType

/** State of the dictionary search form and its displayed outcome. */
data class SearchUiState(
    val searchInput: String = "",
    val searchType: SearchType = SearchType.START_WITH,
    val orderBy: OrderByType = OrderByType.ALPHABETICAL,
    val searchResultUiState: SearchResultUiState = SearchResultUiState.Idle,
) {
    val trimmedSearchInput: String = searchInput.trim()

    val isSearchButtonEnabled: Boolean = trimmedSearchInput.isNotEmpty() && searchResultUiState !is SearchResultUiState.Loading
}
