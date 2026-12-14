package scrabble.feature.home.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import ngz.markov.scrabbletraining.R
import scrabble.ui.localization.translatedString

/** Check-word input bar of the Home screen. */
@Composable
fun SearchBar(
    wordInput: String,
    onWordInputChange: (String) -> Unit,
    onClearWordInput: () -> Unit,
    onSubmitWord: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = wordInput,
        onValueChange = onWordInputChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(text = translatedString(R.string.check_word_placeholder)) },
        singleLine = true,
        trailingIcon = {
            if (wordInput.isNotEmpty()) {
                IconButton(onClick = onClearWordInput) {
                    Icon(
                        painter = painterResource(R.drawable.ic_symbol_close),
                        contentDescription = translatedString(R.string.clear_input),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
        keyboardActions = KeyboardActions(onSearch = { onSubmitWord() }),
    )
}
