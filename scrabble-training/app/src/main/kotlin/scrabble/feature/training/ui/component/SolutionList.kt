package scrabble.feature.training.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import scrabble.ui.theme.ScrabbleSpacing

/** Revealed solutions of a single training draw. */
@Composable
fun SolutionList(availableWords: List<String>) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.extraSmall),
            modifier = Modifier.padding(ScrabbleSpacing.medium),
        ) {
            availableWords.forEach { availableWord ->
                Text(
                    text = availableWord,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
