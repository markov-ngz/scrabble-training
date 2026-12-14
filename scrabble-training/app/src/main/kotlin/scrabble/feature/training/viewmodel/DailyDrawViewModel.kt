package scrabble.feature.training.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import scrabble.config.DailyTrainingDrawConfig
import scrabble.data.datastore.DailyTrainingProgressStore
import scrabble.data.datastore.LanguagePreferenceStore
import scrabble.feature.training.session.TrainingDrawSession
import scrabble.feature.training.state.DailyDrawUiState
import scrabble.feature.training.state.DailyUiState
import scrabble.service.TrainingDrawService
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlin.random.Random

/** Owns the daily training draw of the preferred language: deterministic per-date generation and persisted answers. */
@HiltViewModel
class DailyDrawViewModel
    @Inject
    constructor(
        private val trainingDrawService: TrainingDrawService,
        private val dailyTrainingProgressStore: DailyTrainingProgressStore,
        private val languagePreferenceStore: LanguagePreferenceStore,
        private val clock: Clock,
    ) : ViewModel() {
        private val trainingDrawSession = TrainingDrawSession(trainingDrawService)

        val trainingDrawUiModels = trainingDrawSession.trainingDrawUiModels

        private val mutableDailyUiState = MutableStateFlow(DailyUiState())

        val dailyUiState: StateFlow<DailyUiState> = mutableDailyUiState.asStateFlow()

        private var today: LocalDate = LocalDate.now(clock)

        fun loadDailyDraws() {
            today = LocalDate.now(clock)
            val todaySeed = DailyTrainingDrawConfig.dailySeed(today)
            viewModelScope.launch {
                mutableDailyUiState.update { it.copy(dailyDrawUiState = DailyDrawUiState.Loading) }
                mutableDailyUiState.update {
                    it.copy(
                        date = today,
                        dailyDrawUiState =
                            try {
                                val languagePreference = languagePreferenceStore.readLanguagePreference()
                                val foundWordsByDrawIndex =
                                    dailyTrainingProgressStore.readFoundWords(today, languagePreference)
                                trainingDrawSession.setDraws(
                                    trainingDrawService.generateTrainingDraws(
                                        DailyTrainingDrawConfig.tileNumbers,
                                        Random(todaySeed),
                                    ),
                                )
                                trainingDrawSession.restoreFoundWords(foundWordsByDrawIndex)
                                DailyDrawUiState.Ready
                            } catch (exception: Exception) {
                                DailyDrawUiState.Error
                            },
                    )
                }
            }
        }

        fun onAnswerInputChange(
            drawIndex: Int,
            answerInput: String,
        ) = trainingDrawSession.onAnswerInputChange(drawIndex, answerInput)

        fun submitAnswer(drawIndex: Int) {
            viewModelScope.launch {
                trainingDrawSession.submitAnswer(drawIndex)
                saveProgress()
            }
        }

        fun revealSolutions(drawIndex: Int) = trainingDrawSession.revealSolutions(drawIndex)

        fun resetAnswers() {
            trainingDrawSession.resetFoundWords()
            viewModelScope.launch { saveProgress() }
        }

        private suspend fun saveProgress() {
            val foundWordsByDrawIndex =
                trainingDrawSession.trainingDrawUiModels.value.associate { trainingDrawUiModel ->
                    trainingDrawUiModel.drawIndex to trainingDrawUiModel.foundWords
                }
            val languagePreference = languagePreferenceStore.readLanguagePreference()
            dailyTrainingProgressStore.saveFoundWords(today, languagePreference, foundWordsByDrawIndex)
        }

        companion object {
            const val DAILY_DATE_PATTERN = "EEEE, dd MMMM"
        }
    }
