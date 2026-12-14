package scrabble.feature.training.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import scrabble.feature.training.model.TrainingAnswerOutcome
import scrabble.feature.training.model.TrainingDrawUiModel
import scrabble.model.TrainingDraw
import scrabble.service.TrainingDrawService

/** Holds the generated draws and owns every per-draw answer operation shared by the training features. */
class TrainingDrawSession(
    private val trainingDrawService: TrainingDrawService,
) {
    private val mutableTrainingDrawUiModels = MutableStateFlow<List<TrainingDrawUiModel>>(emptyList())

    val trainingDrawUiModels: StateFlow<List<TrainingDrawUiModel>> = mutableTrainingDrawUiModels.asStateFlow()

    fun setDraws(trainingDraws: List<TrainingDraw>) {
        mutableTrainingDrawUiModels.value =
            trainingDraws.mapIndexed { drawIndex, trainingDraw ->
                TrainingDrawUiModel(
                    drawIndex = drawIndex,
                    draw = trainingDraw.draw,
                    availableWords = trainingDraw.availableWords,
                )
            }
    }

    fun restoreFoundWords(foundWordsByDrawIndex: Map<Int, List<String>>) {
        updateAll { trainingDrawUiModel ->
            trainingDrawUiModel.copy(foundWords = foundWordsByDrawIndex[trainingDrawUiModel.drawIndex] ?: emptyList())
        }
    }

    fun resetFoundWords() {
        updateAll { it.copy(foundWords = emptyList(), answerOutcome = null) }
    }

    fun onAnswerInputChange(
        drawIndex: Int,
        answerInput: String,
    ) {
        updateDraw(drawIndex) { it.copy(answerInput = answerInput, answerOutcome = null) }
    }

    suspend fun submitAnswer(drawIndex: Int) {
        val trainingDrawUiModel = findDraw(drawIndex) ?: return
        if (trainingDrawUiModel.isCheckingAnswer) return
        val trimmedAnswer = trainingDrawUiModel.answerInput.trim()
        if (trimmedAnswer.isEmpty()) return
        val uppercaseAnswer = trimmedAnswer.uppercase()
        updateDraw(drawIndex) { it.copy(isCheckingAnswer = true, answerOutcome = null) }
        val answerOutcome =
            when {
                trainingDrawUiModel.foundWords.any { it.uppercase() == uppercaseAnswer } -> TrainingAnswerOutcome.DUPLICATE
                else ->
                    if (trainingDrawService.checkAnswer(trainingDrawUiModel.draw, uppercaseAnswer).result) {
                        TrainingAnswerOutcome.VALID
                    } else {
                        TrainingAnswerOutcome.INVALID
                    }
            }
        updateDraw(drawIndex) {
            it.copy(
                isCheckingAnswer = false,
                answerInput = "",
                answerOutcome = answerOutcome,
                foundWords =
                    if (answerOutcome == TrainingAnswerOutcome.VALID) {
                        it.foundWords + uppercaseAnswer
                    } else {
                        it.foundWords
                    },
            )
        }
    }

    fun revealSolutions(drawIndex: Int) {
        updateDraw(drawIndex) { it.copy(isRevealed = true) }
    }

    private fun findDraw(drawIndex: Int): TrainingDrawUiModel? = mutableTrainingDrawUiModels.value.firstOrNull { it.drawIndex == drawIndex }

    private fun updateAll(update: (TrainingDrawUiModel) -> TrainingDrawUiModel) {
        mutableTrainingDrawUiModels.update { trainingDrawUiModels -> trainingDrawUiModels.map(update) }
    }

    private fun updateDraw(
        drawIndex: Int,
        update: (TrainingDrawUiModel) -> TrainingDrawUiModel,
    ) {
        mutableTrainingDrawUiModels.update { trainingDrawUiModels ->
            trainingDrawUiModels.map { if (it.drawIndex == drawIndex) update(it) else it }
        }
    }
}
