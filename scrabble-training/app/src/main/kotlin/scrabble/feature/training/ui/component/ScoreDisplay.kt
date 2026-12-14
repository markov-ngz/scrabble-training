package scrabble.feature.training.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import ngz.markov.scrabbletraining.R
import scrabble.ui.localization.translatedString

/** Found words counter of a single training draw. */
@Composable
fun ScoreDisplay(
    foundWordCount: Int,
    availableWordCount: Int,
) {
    Text(
        text = translatedString(R.string.found_words, foundWordCount, availableWordCount),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}
