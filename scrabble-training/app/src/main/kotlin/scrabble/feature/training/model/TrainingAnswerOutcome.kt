package scrabble.feature.training.model

/** Feedback of the last submitted answer for a draw. */
enum class TrainingAnswerOutcome {
    VALID,
    INVALID,
    DUPLICATE,
}
