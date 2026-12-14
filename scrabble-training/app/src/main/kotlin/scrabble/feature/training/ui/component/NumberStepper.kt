package scrabble.feature.training.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ngz.markov.scrabbletraining.R
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Increment and decrement controls with the current value of one configuration setting. */
@Composable
fun NumberStepper(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f),
        )
        FilledTonalIconButton(onClick = onDecrement) {
            Icon(
                painter = painterResource(R.drawable.ic_symbol_remove),
                contentDescription = translatedString(R.string.decrease_value, label),
            )
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        FilledTonalIconButton(onClick = onIncrement) {
            Icon(
                painter = painterResource(R.drawable.ic_symbol_add),
                contentDescription = translatedString(R.string.increase_value, label),
            )
        }
    }
}
