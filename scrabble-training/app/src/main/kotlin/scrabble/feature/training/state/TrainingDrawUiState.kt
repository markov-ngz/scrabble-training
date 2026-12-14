package scrabble.feature.training.state

/** Generation status of the training draws. */
sealed interface TrainingDrawUiState {
    data object Idle : TrainingDrawUiState

    data object Loading : TrainingDrawUiState

    data object Ready : TrainingDrawUiState

    data object Error : TrainingDrawUiState
}
