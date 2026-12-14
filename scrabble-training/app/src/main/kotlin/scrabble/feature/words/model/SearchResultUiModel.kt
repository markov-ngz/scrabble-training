package scrabble.feature.words.model

/** A single dictionary search result ready for display. */
data class SearchResultUiModel(
    val word: String,
    val rank: Int,
)
