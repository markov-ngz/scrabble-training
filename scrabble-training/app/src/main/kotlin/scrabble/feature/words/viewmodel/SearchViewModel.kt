package scrabble.feature.words.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import scrabble.feature.words.model.SearchResultUiModel
import scrabble.feature.words.state.SearchResultUiState
import scrabble.feature.words.state.SearchUiState
import scrabble.repository.OrderByType
import scrabble.repository.SearchType
import scrabble.service.SearchWordsService
import javax.inject.Inject

/** Owns the dictionary search flow and its behaviour requirements. */
@HiltViewModel
class SearchViewModel
    @Inject
    constructor(
        private val searchWordsService: SearchWordsService,
    ) : ViewModel() {
        private val mutableSearchUiState = MutableStateFlow(SearchUiState())

        val searchUiState: StateFlow<SearchUiState> = mutableSearchUiState.asStateFlow()

        fun onSearchInputChange(searchInput: String) {
            mutableSearchUiState.update { it.copy(searchInput = searchInput) }
        }

        fun onSearchTypeChange(searchType: SearchType) {
            mutableSearchUiState.update { it.copy(searchType = searchType) }
        }

        fun onOrderByChange(orderBy: OrderByType) {
            mutableSearchUiState.update { it.copy(orderBy = orderBy) }
        }

        fun searchWords() {
            val searchUiState = mutableSearchUiState.value
            if (!searchUiState.isSearchButtonEnabled) return
            val searchedLetters = searchUiState.trimmedSearchInput.map { it.toString() }
            val searchType = searchUiState.searchType
            val orderBy = searchUiState.orderBy
            viewModelScope.launch {
                mutableSearchUiState.update { it.copy(searchResultUiState = SearchResultUiState.Loading) }
                mutableSearchUiState.update {
                    it.copy(
                        searchResultUiState =
                            try {
                                val searchResultUiModels =
                                    searchWordsService
                                        .findByDraw(searchedLetters, searchType, orderBy)
                                        .take(MAX_RESULTS)
                                        .mapIndexed { index, word -> SearchResultUiModel(word = word, rank = index + 1) }
                                if (searchResultUiModels.isEmpty()) {
                                    SearchResultUiState.Empty
                                } else {
                                    SearchResultUiState.Results(searchResultUiModels)
                                }
                            } catch (exception: Exception) {
                                SearchResultUiState.Error
                            },
                    )
                }
            }
        }

        fun resetSearch() {
            mutableSearchUiState.update { it.copy(searchInput = "", searchResultUiState = SearchResultUiState.Idle) }
        }

        companion object {
            const val MAX_RESULTS = 50
        }
    }
