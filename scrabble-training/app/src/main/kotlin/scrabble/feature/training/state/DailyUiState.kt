package scrabble.feature.training.state

import java.time.LocalDate

/** State of the daily training draw screen: displayed date and load status. */
data class DailyUiState(
    val date: LocalDate = LocalDate.now(),
    val dailyDrawUiState: DailyDrawUiState = DailyDrawUiState.Loading,
) {
    val isResetAnswersButtonEnabled: Boolean = dailyDrawUiState == DailyDrawUiState.Ready
}

/** Load status of the daily training draws. */
sealed interface DailyDrawUiState {
    data object Loading : DailyDrawUiState

    data object Ready : DailyDrawUiState

    data object Error : DailyDrawUiState
}
