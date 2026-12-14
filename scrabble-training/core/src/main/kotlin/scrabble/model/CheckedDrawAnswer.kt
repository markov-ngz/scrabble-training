package scrabble.model

data class CheckedDrawAnswer(
    val draw: List<String>,
    val result: Boolean,
    val missing: List<String>,
)
