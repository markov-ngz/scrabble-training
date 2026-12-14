package scrabble.feature.words.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import scrabble.feature.words.model.SearchResultUiModel
import scrabble.ui.theme.ScrabbleSpacing

/** One dictionary search result row. */
@Composable
fun SearchResultItem(searchResultUiModel: SearchResultUiModel) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(vertical = ScrabbleSpacing.extraSmall),
    ) {
        Column(modifier = Modifier.padding(ScrabbleSpacing.medium)) {
            Text(
                text = "${searchResultUiModel.rank}. ${searchResultUiModel.word}",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
