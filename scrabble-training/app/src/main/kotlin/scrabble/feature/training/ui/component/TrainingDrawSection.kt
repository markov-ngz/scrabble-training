package scrabble.feature.training.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ngz.markov.scrabbletraining.R
import scrabble.feature.training.model.TrainingAnswerOutcome
import scrabble.feature.training.model.TrainingDrawUiModel
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** One training draw block: tiles, answer input, feedback, counter and reveal action. */
@Composable
fun TrainingDrawSection(
    trainingDrawUiModel: TrainingDrawUiModel,
    onAnswerInputChange: (drawIndex: Int, answerInput: String) -> Unit,
    onSubmitAnswer: (drawIndex: Int) -> Unit,
    onRevealSolutions: (drawIndex: Int) -> Unit,
) {
    val drawIndex = trainingDrawUiModel.drawIndex
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(ScrabbleSpacing.medium),
            modifier = Modifier.padding(ScrabbleSpacing.large),
        ) {
            Text(text = translatedString(R.string.draw_label, drawIndex + 1), style = MaterialTheme.typography.titleMedium)
            DrawTiles(draw = trainingDrawUiModel.draw)
            AnswerInput(
                trainingDrawUiModel = trainingDrawUiModel,
                onAnswerInputChange = { answerInput -> onAnswerInputChange(drawIndex, answerInput) },
                onSubmitAnswer = { onSubmitAnswer(drawIndex) },
            )
            trainingDrawUiModel.answerOutcome?.let { answerOutcome ->
                Text(
                    text = answerOutcome.displayLabel(),
                    style = MaterialTheme.typography.labelLarge,
                    color =
                        if (answerOutcome == TrainingAnswerOutcome.VALID) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
            FoundWordList(foundWords = trainingDrawUiModel.foundWords)
            ScoreDisplay(
                foundWordCount = trainingDrawUiModel.foundWords.size,
                availableWordCount = trainingDrawUiModel.availableWords.size,
            )
            OutlinedButton(onClick = { onRevealSolutions(drawIndex) }) {
                Text(text = translatedString(R.string.reveal_solutions), style = MaterialTheme.typography.labelLarge)
            }
            if (trainingDrawUiModel.isRevealed) {
                SolutionList(availableWords = trainingDrawUiModel.availableWords)
            }
        }
    }
}

@Composable
private fun TrainingAnswerOutcome.displayLabel(): String =
    when (this) {
        TrainingAnswerOutcome.VALID -> translatedString(R.string.outcome_valid)
        TrainingAnswerOutcome.INVALID -> translatedString(R.string.outcome_invalid)
        TrainingAnswerOutcome.DUPLICATE -> translatedString(R.string.outcome_duplicate)
    }
