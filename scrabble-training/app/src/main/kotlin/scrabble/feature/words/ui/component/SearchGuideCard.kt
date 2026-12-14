package scrabble.feature.words.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ngz.markov.scrabbletraining.R
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

private data class SearchModeGuideEntry(
    val searchModeLabelRes: Int,
    val descriptionLabelRes: Int,
    val exampleLabelRes: Int,
)

private val searchModeGuideEntries =
    listOf(
        SearchModeGuideEntry(R.string.search_mode_start_with, R.string.guide_start_with, R.string.guide_example_start_with),
        SearchModeGuideEntry(R.string.search_mode_end_with, R.string.guide_end_with, R.string.guide_example_end_with),
        SearchModeGuideEntry(R.string.search_mode_middle_in, R.string.guide_middle_in, R.string.guide_example_middle_in),
        SearchModeGuideEntry(R.string.search_mode_with_chars, R.string.guide_with_chars, R.string.guide_example_with_chars),
    )

/** Guide card explaining the available search modes, shown while no search has run. */
@Composable
fun SearchGuideCard(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
            modifier = Modifier.padding(ScrabbleSpacing.large),
        ) {
            Text(
                text = translatedString(R.string.how_it_works),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.small)) {
                searchModeGuideEntries.forEach { searchModeGuideEntry ->
                    Column {
                        Text(
                            text = translatedString(searchModeGuideEntry.searchModeLabelRes),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text =
                                "${translatedString(searchModeGuideEntry.descriptionLabelRes)} " +
                                    translatedString(searchModeGuideEntry.exampleLabelRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                text = translatedString(R.string.result_limit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
