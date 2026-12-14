package scrabble.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavHostController
import ngz.markov.scrabbletraining.R
import scrabble.feature.home.state.HomeUiState
import scrabble.feature.home.ui.component.SearchBar
import scrabble.feature.home.ui.component.WordCheckResult
import scrabble.model.LanguagePreference
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

private val selectableLanguages = listOf(LanguagePreference.ENGLISH, LanguagePreference.FRENCH)

/** Home screen hosting the check-word bar and the language preference selector. */
@Composable fun HomeScreen(
    languagePreference: LanguagePreference,
    onLanguageChange: (LanguagePreference) -> Unit,
    homeUiState: HomeUiState,
    navController: NavHostController,
    onWordInputChange: (String) -> Unit,
    onClearWordInput: () -> Unit,
    onSubmitWord: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.fillMaxSize().padding(ScrabbleSpacing.extraLarge)) {
        Spacer(modifier = Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.small),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "SCRABBLE",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "TRAINING",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(ScrabbleSpacing.extraLarge))

        LanguageSelector(
            selectedLanguage = languagePreference,
            onLanguageChange = onLanguageChange,
        )

        Spacer(modifier = Modifier.height(ScrabbleSpacing.extraLarge))

        Text(
            text = translatedString(R.string.dictionary_version),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
                modifier = Modifier.padding(ScrabbleSpacing.large),
            ) {
                SearchBar(
                    wordInput = homeUiState.wordInput,
                    onWordInputChange = onWordInputChange,
                    onClearWordInput = onClearWordInput,
                    onSubmitWord = onSubmitWord,
                )

                Button(
                    onClick = onSubmitWord,
                    enabled = homeUiState.isCheckButtonEnabled,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = translatedString(R.string.check_word_button),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                if (homeUiState.isChecking) {
                    CircularProgressIndicator()
                } else {
                    homeUiState.checkOutcome?.let { checkOutcome ->
                        WordCheckResult(checkOutcome = checkOutcome)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

/** Persistent English or French language preference selector. */
@Composable
private fun LanguageSelector(
    selectedLanguage: LanguagePreference,
    onLanguageChange: (LanguagePreference) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(ScrabbleSpacing.small)) {
        selectableLanguages.forEach { language ->
            val isSelected = language == selectedLanguage
            val labelRes =
                if (language == LanguagePreference.FRENCH) {
                    R.string.language_french
                } else {
                    R.string.language_english
                }
            if (isSelected) {
                Button(onClick = { onLanguageChange(language) }) {
                    Text(text = translatedString(labelRes), style = MaterialTheme.typography.labelLarge)
                }
            } else {
                OutlinedButton(onClick = { onLanguageChange(language) }) {
                    Text(text = translatedString(labelRes), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
