package scrabble.feature.home.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import ngz.markov.scrabbletraining.R
import scrabble.feature.home.state.WordCheckOutcome
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Validation result box displayed below the check-word input. */
@Composable
fun WordCheckResult(
    checkOutcome: WordCheckOutcome,
    modifier: Modifier = Modifier,
) {
    val isValid = checkOutcome == WordCheckOutcome.VALID
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isValid) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
            modifier = Modifier.padding(ScrabbleSpacing.large),
        ) {
            Icon(
                painter =
                    painterResource(
                        if (isValid) R.drawable.ic_symbol_check_circle else R.drawable.ic_symbol_close,
                    ),
                contentDescription = null,
                tint =
                    if (isValid) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
            )
            Text(
                text =
                    if (isValid) {
                        translatedString(R.string.valid_word)
                    } else {
                        translatedString(R.string.invalid_word)
                    },
                style = MaterialTheme.typography.titleMedium,
                color =
                    if (isValid) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
            )
        }
    }
}
