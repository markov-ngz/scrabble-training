package scrabble.feature.words.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import ngz.markov.scrabbletraining.R
import scrabble.feature.words.state.SearchResultUiState
import scrabble.feature.words.state.SearchUiState
import scrabble.feature.words.ui.component.SearchFilterBar
import scrabble.feature.words.ui.component.SearchGuideCard
import scrabble.feature.words.ui.component.SearchResultItem
import scrabble.feature.words.viewmodel.SearchViewModel
import scrabble.repository.OrderByType
import scrabble.repository.SearchType
import scrabble.ui.component.EmptyState
import scrabble.ui.component.ErrorBanner
import scrabble.ui.component.LoadingIndicator
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Dictionary search screen matching the SEARCH WORDS wireframe. */
@Composable
fun WordSearchScreen(
    searchUiState: SearchUiState,
    onSearchInputChange: (String) -> Unit,
    onSearchTypeChange: (SearchType) -> Unit,
    onOrderByChange: (OrderByType) -> Unit,
    onSearch: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(ScrabbleSpacing.extraLarge).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
    ) {
        Text(text = translatedString(R.string.search_words_title), style = MaterialTheme.typography.headlineMedium)
        SearchFilterBar(
            searchType = searchUiState.searchType,
            orderBy = searchUiState.orderBy,
            onSearchTypeChange = onSearchTypeChange,
            onOrderByChange = onOrderByChange,
        )
        OutlinedTextField(
            value = searchUiState.searchInput,
            onValueChange = onSearchInputChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = translatedString(R.string.enter_letters_placeholder)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(ScrabbleSpacing.small),
        ) {
            Button(
                onClick = onSearch,
                enabled = searchUiState.isSearchButtonEnabled,
                modifier = Modifier.weight(1f),
            ) {
                Text(text = translatedString(R.string.search_button), style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(onClick = onReset) {
                Text(text = translatedString(R.string.reset_button), style = MaterialTheme.typography.labelLarge)
            }
        }
        when (val searchResultUiState = searchUiState.searchResultUiState) {
            is SearchResultUiState.Idle -> SearchGuideCard()
            is SearchResultUiState.Loading -> {
                SearchResultHeading()
                LoadingIndicator()
            }
            is SearchResultUiState.Error -> {
                SearchResultHeading()
                ErrorBanner(message = translatedString(R.string.search_error))
            }
            is SearchResultUiState.Empty -> {
                SearchResultHeading()
                EmptyState(message = translatedString(R.string.no_results))
            }
            is SearchResultUiState.Results -> {
                SearchResultHeading()
                searchResultUiState.searchResultUiModels.forEach { searchResultUiModel ->
                    SearchResultItem(searchResultUiModel = searchResultUiModel)
                }
                Spacer(modifier = Modifier.height(ScrabbleSpacing.small))
                Text(
                    text =
                        translatedString(
                            R.string.showing_results,
                            searchResultUiState.searchResultUiModels.size,
                            SearchViewModel.MAX_RESULTS,
                        ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SearchResultHeading() {
    Text(
        text = translatedString(R.string.results_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}
