package scrabble.feature.home.state

/** State of the Home screen check-word bar. */
data class HomeUiState(
    val wordInput: String = "",
    val isChecking: Boolean = false,
    val checkOutcome: WordCheckOutcome? = null,
) {
    val trimmedWordInput: String = wordInput.trim()

    val isCheckButtonEnabled: Boolean = trimmedWordInput.isNotEmpty() && !isChecking
}
