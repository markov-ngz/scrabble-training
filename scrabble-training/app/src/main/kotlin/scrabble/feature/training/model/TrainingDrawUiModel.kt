package scrabble.feature.training.model

/** A single training draw with its per-draw answer and reveal state. */
data class TrainingDrawUiModel(
    val drawIndex: Int,
    val draw: List<String>,
    val availableWords: List<String>,
    val isRevealed: Boolean = false,
    val answerInput: String = "",
    val foundWords: List<String> = emptyList(),
    val isCheckingAnswer: Boolean = false,
    val answerOutcome: TrainingAnswerOutcome? = null,
)
