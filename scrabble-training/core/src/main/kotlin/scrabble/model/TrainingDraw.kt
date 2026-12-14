package scrabble.model

data class TrainingDraw(
    val draw: List<String>,
    val availableWords: List<String>,
)
