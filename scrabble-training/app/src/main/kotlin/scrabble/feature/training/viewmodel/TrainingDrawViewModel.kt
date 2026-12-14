package scrabble.feature.training.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import scrabble.data.datastore.LanguagePreferenceStore
import scrabble.data.datastore.TrainingDrawRecord
import scrabble.data.datastore.TrainingProgressStore
import scrabble.feature.training.model.TrainingDrawUiModel
import scrabble.feature.training.session.TrainingDrawSession
import scrabble.feature.training.state.TrainingDrawUiState
import scrabble.feature.training.state.TrainingUiState
import scrabble.model.LanguagePreference
import scrabble.model.TrainingDraw
import scrabble.service.TrainingDrawService
import javax.inject.Inject
import kotlin.random.Random

/** Owns the custom training draws of each language: generation, answers and persistence stay independent per language. */
@HiltViewModel
class TrainingDrawViewModel
    @Inject
    constructor(
        private val trainingDrawService: TrainingDrawService,
        private val languagePreferenceStore: LanguagePreferenceStore,
        private val trainingProgressStore: TrainingProgressStore,
    ) : ViewModel() {
        private val trainingDrawSessionsByLanguage = LanguagePreference.entries.associateWith { TrainingDrawSession(trainingDrawService) }
        private val trainingUiStatesByLanguage = LanguagePreference.entries.associateWith { MutableStateFlow(TrainingUiState()) }
        private val mutableCurrentLanguage = MutableStateFlow(LanguagePreference.ENGLISH)

        val trainingDrawUiModels: StateFlow<List<TrainingDrawUiModel>> =
            mutableCurrentLanguage
                .flatMapLatest { languagePreference -> trainingDrawSessionsByLanguage.getValue(languagePreference).trainingDrawUiModels }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLISECONDS),
                    initialValue = emptyList(),
                )

        val trainingUiState: StateFlow<TrainingUiState> =
            mutableCurrentLanguage
                .flatMapLatest { languagePreference -> trainingUiStatesByLanguage.getValue(languagePreference) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLISECONDS),
                    initialValue = TrainingUiState(),
                )

        init {
            viewModelScope.launch {
                languagePreferenceStore.languagePreferenceFlow.collect { languagePreference ->
                    mutableCurrentLanguage.value = languagePreference
                    restoreTrainingDraws(languagePreference)
                }
            }
        }

        fun incrementTileNumber() = changeTileNumber(delta = 1)

        fun decrementTileNumber() = changeTileNumber(delta = -1)

        fun incrementDrawCount() = changeDrawCount(delta = 1)

        fun decrementDrawCount() = changeDrawCount(delta = -1)

        fun generateDraws() {
            val languagePreference = mutableCurrentLanguage.value
            val trainingUiState = trainingUiStatesByLanguage.getValue(languagePreference).value
            if (!trainingUiState.isGenerateButtonEnabled) return
            val tileNumbers = List(trainingUiState.drawCount) { trainingUiState.tileNumber }
            val trainingDrawSession = trainingDrawSessionsByLanguage.getValue(languagePreference)
            val mutableTrainingUiState = trainingUiStatesByLanguage.getValue(languagePreference)
            viewModelScope.launch {
                mutableTrainingUiState.update { it.copy(trainingDrawUiState = TrainingDrawUiState.Loading) }
                mutableTrainingUiState.update {
                    it.copy(
                        trainingDrawUiState =
                            try {
                                trainingDrawSession.setDraws(trainingDrawService.generateTrainingDraws(tileNumbers, Random.Default))
                                saveTrainingDraws(languagePreference, trainingDrawSession)
                                TrainingDrawUiState.Ready
                            } catch (exception: Exception) {
                                TrainingDrawUiState.Error
                            },
                    )
                }
            }
        }

        fun onAnswerInputChange(
            drawIndex: Int,
            answerInput: String,
        ) = trainingDrawSessionsByLanguage.getValue(mutableCurrentLanguage.value).onAnswerInputChange(drawIndex, answerInput)

        fun submitAnswer(drawIndex: Int) {
            val languagePreference = mutableCurrentLanguage.value
            val trainingDrawSession = trainingDrawSessionsByLanguage.getValue(languagePreference)
            viewModelScope.launch {
                trainingDrawSession.submitAnswer(drawIndex)
                saveTrainingDraws(languagePreference, trainingDrawSession)
            }
        }

        fun revealSolutions(drawIndex: Int) =
            trainingDrawSessionsByLanguage.getValue(mutableCurrentLanguage.value).revealSolutions(drawIndex)

        private suspend fun restoreTrainingDraws(languagePreference: LanguagePreference) {
            val trainingDrawSession = trainingDrawSessionsByLanguage.getValue(languagePreference)
            val mutableTrainingUiState = trainingUiStatesByLanguage.getValue(languagePreference)
            if (trainingDrawSession.trainingDrawUiModels.value.isNotEmpty()) return
            val trainingDrawRecords = trainingProgressStore.readTrainingDraws(languagePreference)
            if (trainingDrawRecords.isEmpty()) {
                mutableTrainingUiState.update { it.copy(trainingDrawUiState = TrainingDrawUiState.Idle) }
                return
            }
            try {
                val trainingDraws =
                    trainingDrawRecords.map { trainingDrawRecord ->
                        TrainingDraw(
                            draw = trainingDrawRecord.draw,
                            availableWords = trainingDrawService.buildTrainingDraw(trainingDrawRecord.draw).availableWords,
                        )
                    }
                trainingDrawSession.setDraws(trainingDraws)
                trainingDrawSession.restoreFoundWords(
                    trainingDrawRecords
                        .mapIndexed { drawIndex, trainingDrawRecord ->
                            drawIndex to
                                trainingDrawRecord.foundWords
                        }.toMap(),
                )
                mutableTrainingUiState.update { it.copy(trainingDrawUiState = TrainingDrawUiState.Ready) }
            } catch (exception: Exception) {
                mutableTrainingUiState.update { it.copy(trainingDrawUiState = TrainingDrawUiState.Error) }
            }
        }

        private suspend fun saveTrainingDraws(
            languagePreference: LanguagePreference,
            trainingDrawSession: TrainingDrawSession,
        ) {
            val trainingDrawRecords =
                trainingDrawSession.trainingDrawUiModels.value.map { trainingDrawUiModel ->
                    TrainingDrawRecord(draw = trainingDrawUiModel.draw, foundWords = trainingDrawUiModel.foundWords)
                }
            trainingProgressStore.saveTrainingDraws(languagePreference, trainingDrawRecords)
        }

        private fun changeTileNumber(delta: Int) {
            mutableTrainingUiState().update {
                it.copy(
                    tileNumber = (it.tileNumber + delta).coerceIn(TrainingUiState.MIN_TILE_NUMBER, TrainingUiState.MAX_TILE_NUMBER),
                )
            }
        }

        private fun changeDrawCount(delta: Int) {
            mutableTrainingUiState().update {
                it.copy(
                    drawCount = (it.drawCount + delta).coerceIn(TrainingUiState.MIN_DRAW_COUNT, TrainingUiState.MAX_DRAW_COUNT),
                )
            }
        }

        private fun mutableTrainingUiState(): MutableStateFlow<TrainingUiState> =
            trainingUiStatesByLanguage.getValue(mutableCurrentLanguage.value)

        companion object {
            private const val STOP_TIMEOUT_MILLISECONDS = 5_000L
        }
    }
