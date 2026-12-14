package scrabble.feature.training.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ngz.markov.scrabbletraining.R
import scrabble.feature.training.model.TrainingDrawUiModel
import scrabble.feature.training.state.DailyDrawUiState
import scrabble.feature.training.state.DailyUiState
import scrabble.feature.training.ui.component.TrainingDrawSection
import scrabble.feature.training.viewmodel.DailyDrawViewModel
import scrabble.ui.component.ErrorBanner
import scrabble.ui.component.LoadingIndicator
import scrabble.ui.localization.localizedDate
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Daily training draw screen matching the DAILY TRAINING wireframe. */
@Composable
fun DailyDrawScreen(
    dailyUiState: DailyUiState,
    trainingDrawUiModels: List<TrainingDrawUiModel>,
    onReloadDailyDraws: () -> Unit,
    onResetAnswers: () -> Unit,
    onAnswerInputChange: (drawIndex: Int, answerInput: String) -> Unit,
    onSubmitAnswer: (drawIndex: Int) -> Unit,
    onRevealSolutions: (drawIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(ScrabbleSpacing.extraLarge).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
    ) {
        Text(text = translatedString(R.string.daily_challenge_title), style = MaterialTheme.typography.headlineMedium)
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.small),
                modifier = Modifier.padding(ScrabbleSpacing.large),
            ) {
                Text(
                    text = localizedDate(dailyUiState.date, DailyDrawViewModel.DAILY_DATE_PATTERN),
                    style = MaterialTheme.typography.bodyLarge,
                )
                OutlinedButton(
                    onClick = onResetAnswers,
                    enabled = dailyUiState.isResetAnswersButtonEnabled,
                ) {
                    Text(text = translatedString(R.string.reset_answers), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        when (dailyUiState.dailyDrawUiState) {
            is DailyDrawUiState.Loading -> LoadingIndicator()
            is DailyDrawUiState.Error -> {
                ErrorBanner(message = translatedString(R.string.daily_error))
                Button(
                    onClick = onReloadDailyDraws,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = translatedString(R.string.retry), style = MaterialTheme.typography.labelLarge)
                }
            }
            is DailyDrawUiState.Ready ->
                trainingDrawUiModels.forEach { trainingDrawUiModel ->
                    TrainingDrawSection(
                        trainingDrawUiModel = trainingDrawUiModel,
                        onAnswerInputChange = onAnswerInputChange,
                        onSubmitAnswer = onSubmitAnswer,
                        onRevealSolutions = onRevealSolutions,
                    )
                }
        }
    }
}
