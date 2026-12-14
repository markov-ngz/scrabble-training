package scrabble.feature.training.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import ngz.markov.scrabbletraining.R
import scrabble.feature.training.model.TrainingDrawUiModel
import scrabble.ui.localization.translatedString
import scrabble.ui.theme.ScrabbleSpacing

/** Answer input and submit button of a single training draw. */
@Composable
fun AnswerInput(
    trainingDrawUiModel: TrainingDrawUiModel,
    onAnswerInputChange: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ScrabbleSpacing.small),
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = trainingDrawUiModel.answerInput,
            onValueChange = onAnswerInputChange,
            placeholder = { Text(text = translatedString(R.string.enter_word_placeholder)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, autoCorrectEnabled = false),
            keyboardActions = KeyboardActions(onDone = { onSubmitAnswer() }),
            modifier = Modifier.weight(1f),
        )
        Button(
            onClick = onSubmitAnswer,
            enabled = !trainingDrawUiModel.isCheckingAnswer && trainingDrawUiModel.answerInput.isNotBlank(),
        ) {
            Text(text = translatedString(R.string.submit))
        }
    }
}
