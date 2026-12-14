package scrabble.feature.training.state

/** State of the custom training draw screen: configuration and generated draws. */
data class TrainingUiState(
    val tileNumber: Int = DEFAULT_TILE_NUMBER,
    val drawCount: Int = DEFAULT_DRAW_COUNT,
    val trainingDrawUiState: TrainingDrawUiState = TrainingDrawUiState.Idle,
) {
    val isGenerateButtonEnabled: Boolean = trainingDrawUiState !is TrainingDrawUiState.Loading

    companion object {
        const val MIN_TILE_NUMBER = 2
        const val MAX_TILE_NUMBER = 15
        const val DEFAULT_TILE_NUMBER = 7
        const val MIN_DRAW_COUNT = 1
        const val MAX_DRAW_COUNT = 7
        const val DEFAULT_DRAW_COUNT = 3
    }
}
