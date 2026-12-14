package scrabble.feature.training.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ngz.markov.scrabbletraining.R
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Words already found by the user for a single training draw. */
@Composable
fun FoundWordList(foundWords: List<String>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.extraSmall),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (foundWords.isNotEmpty()) {
            Text(
                text = translatedString(R.string.submitted_words),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        foundWords.forEach { foundWord ->
            Text(
                text = foundWord,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = ScrabbleSpacing.small),
            )
        }
    }
}
