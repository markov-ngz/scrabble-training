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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ngz.markov.scrabbletraining.R
import scrabble.feature.training.model.TrainingDrawUiModel
import scrabble.feature.training.state.TrainingDrawUiState
import scrabble.feature.training.state.TrainingUiState
import scrabble.feature.training.ui.component.NumberStepper
import scrabble.feature.training.ui.component.TrainingDrawSection
import scrabble.ui.component.ErrorBanner
import scrabble.ui.component.LoadingIndicator
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Custom training draw screen matching the TRAINING wireframe. */
@Composable
fun TrainingDrawScreen(
    trainingUiState: TrainingUiState,
    trainingDrawUiModels: List<TrainingDrawUiModel>,
    onIncrementTileNumber: () -> Unit,
    onDecrementTileNumber: () -> Unit,
    onIncrementDrawCount: () -> Unit,
    onDecrementDrawCount: () -> Unit,
    onGenerateDraws: () -> Unit,
    onAnswerInputChange: (drawIndex: Int, answerInput: String) -> Unit,
    onSubmitAnswer: (drawIndex: Int) -> Unit,
    onRevealSolutions: (drawIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(ScrabbleSpacing.extraLarge).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
    ) {
        Text(text = translatedString(R.string.training_title), style = MaterialTheme.typography.headlineMedium)
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
                modifier = Modifier.padding(ScrabbleSpacing.large),
            ) {
                NumberStepper(
                    label = translatedString(R.string.number_of_tiles),
                    value = trainingUiState.tileNumber,
                    onDecrement = onDecrementTileNumber,
                    onIncrement = onIncrementTileNumber,
                )
                NumberStepper(
                    label = translatedString(R.string.number_of_draws),
                    value = trainingUiState.drawCount,
                    onDecrement = onDecrementDrawCount,
                    onIncrement = onIncrementDrawCount,
                )
                Button(
                    onClick = onGenerateDraws,
                    enabled = trainingUiState.isGenerateButtonEnabled,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = translatedString(R.string.generate_draws), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        when (trainingUiState.trainingDrawUiState) {
            is TrainingDrawUiState.Idle -> Unit
            is TrainingDrawUiState.Loading -> LoadingIndicator()
            is TrainingDrawUiState.Error ->
                ErrorBanner(message = translatedString(R.string.generate_error))
            is TrainingDrawUiState.Ready ->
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
