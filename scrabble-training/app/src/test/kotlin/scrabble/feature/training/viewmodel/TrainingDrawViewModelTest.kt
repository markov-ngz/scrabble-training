package scrabble.feature.training.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import scrabble.feature.training.model.TrainingAnswerOutcome
import scrabble.feature.training.state.TrainingDrawUiState
import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType
import scrabble.service.TrainingDrawService

@OptIn(ExperimentalCoroutinesApi::class)
class TrainingDrawViewModelTest {
    private class FakeScrabbleWordRepository : ScrabbleWordRepository {
        var drawnWord: String = "ART"

        var availableWords: List<String> = listOf("ART", "RAT")

        var validWords: Set<String> = setOf("RAT")

        var isDictionaryAvailable = true

        override suspend fun findMatchingByDraw(draw: List<String>): List<String> = availableWords

        override suspend fun existsWord(word: String): Boolean = word in validWords

        override suspend fun findByDraw(
            draw: List<String>,
            searchType: SearchType,
            orderBy: OrderByType,
        ): List<String> = emptyList()

        override suspend fun findByRankAndSize(
            rank: Int,
            size: Int,
        ): String = drawnWord

        override suspend fun countBySize(size: Int): Long = if (isDictionaryAvailable) 1 else 0
    }

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun trainingDrawViewModelWith(fakeScrabbleWordRepository: FakeScrabbleWordRepository): TrainingDrawViewModel =
        TrainingDrawViewModel(TrainingDrawService(fakeScrabbleWordRepository))

    @Test
    fun `configuration starts at defaults and stays within supported limits`() {
        val trainingDrawViewModel = trainingDrawViewModelWith(FakeScrabbleWordRepository())
        val initialTrainingUiState = trainingDrawViewModel.trainingUiState.value
        assertEquals(7, initialTrainingUiState.tileNumber)
        assertEquals(3, initialTrainingUiState.drawCount)

        repeat(10) { trainingDrawViewModel.incrementDrawCount() }
        repeat(10) { trainingDrawViewModel.incrementTileNumber() }
        assertEquals(7, trainingDrawViewModel.trainingUiState.value.drawCount)
        assertEquals(15, trainingDrawViewModel.trainingUiState.value.tileNumber)

        repeat(15) { trainingDrawViewModel.decrementDrawCount() }
        repeat(15) { trainingDrawViewModel.decrementTileNumber() }
        val trainingUiState = trainingDrawViewModel.trainingUiState.value
        assertEquals(1, trainingUiState.drawCount)
        assertEquals(2, trainingUiState.tileNumber)
    }

    @Test
    fun `generateDraws displays the generated draws hidden by default`() =
        runTest(testDispatcher) {
            val trainingDrawViewModel = trainingDrawViewModelWith(FakeScrabbleWordRepository())

            trainingDrawViewModel.generateDraws()
            advanceUntilIdle()

            assertEquals(TrainingDrawUiState.Ready, trainingDrawViewModel.trainingUiState.value.trainingDrawUiState)
            val trainingDrawUiModels = trainingDrawViewModel.trainingDrawUiModels.value
            assertEquals(3, trainingDrawUiModels.size)
            assertEquals(mapOf("A" to 1, "R" to 1, "T" to 1), trainingDrawUiModels[0].draw.groupingBy { it }.eachCount())
            assertEquals(2, trainingDrawUiModels[0].availableWords.size)
            assertEquals(0, trainingDrawUiModels[0].foundWords.size)
            assertFalse(trainingDrawUiModels[0].isRevealed)
        }

    @Test
    fun `generateDraws on dictionary failure displays the error state`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            fakeScrabbleWordRepository.isDictionaryAvailable = false
            val trainingDrawViewModel = trainingDrawViewModelWith(fakeScrabbleWordRepository)

            trainingDrawViewModel.generateDraws()
            advanceUntilIdle()

            assertEquals(TrainingDrawUiState.Error, trainingDrawViewModel.trainingUiState.value.trainingDrawUiState)
        }

    @Test
    fun `submitAnswer accepts valid words and clears the answer input`() =
        runTest(testDispatcher) {
            val trainingDrawViewModel = trainingDrawViewModelWith(FakeScrabbleWordRepository())
            trainingDrawViewModel.generateDraws()
            advanceUntilIdle()

            trainingDrawViewModel.onAnswerInputChange(0, " rat ")
            trainingDrawViewModel.submitAnswer(0)
            advanceUntilIdle()

            val trainingDrawUiModel = trainingDrawViewModel.trainingDrawUiModels.value[0]
            assertEquals(listOf("RAT"), trainingDrawUiModel.foundWords)
            assertEquals(TrainingAnswerOutcome.VALID, trainingDrawUiModel.answerOutcome)
            assertEquals("", trainingDrawUiModel.answerInput)
        }

    @Test
    fun `submitAnswer rejects duplicate answers within the same draw`() =
        runTest(testDispatcher) {
            val trainingDrawViewModel = trainingDrawViewModelWith(FakeScrabbleWordRepository())
            trainingDrawViewModel.generateDraws()
            advanceUntilIdle()

            trainingDrawViewModel.onAnswerInputChange(0, "rat")
            trainingDrawViewModel.submitAnswer(0)
            advanceUntilIdle()
            trainingDrawViewModel.onAnswerInputChange(0, "rat")
            trainingDrawViewModel.submitAnswer(0)
            advanceUntilIdle()

            val trainingDrawUiModel = trainingDrawViewModel.trainingDrawUiModels.value[0]
            assertEquals(TrainingAnswerOutcome.DUPLICATE, trainingDrawUiModel.answerOutcome)
            assertEquals(listOf("RAT"), trainingDrawUiModel.foundWords)
        }

    @Test
    fun `submitAnswer rejects invalid dictionary words`() =
        runTest(testDispatcher) {
            val trainingDrawViewModel = trainingDrawViewModelWith(FakeScrabbleWordRepository())
            trainingDrawViewModel.generateDraws()
            advanceUntilIdle()

            trainingDrawViewModel.onAnswerInputChange(0, "xyz")
            trainingDrawViewModel.submitAnswer(0)
            advanceUntilIdle()

            val trainingDrawUiModel = trainingDrawViewModel.trainingDrawUiModels.value[0]
            assertEquals(TrainingAnswerOutcome.INVALID, trainingDrawUiModel.answerOutcome)
            assertTrue(trainingDrawUiModel.foundWords.isEmpty())
        }

    @Test
    fun `submitAnswer rejects words not constructible from the draw`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            fakeScrabbleWordRepository.validWords = setOf("PLANET")
            val trainingDrawViewModel = trainingDrawViewModelWith(fakeScrabbleWordRepository)
            trainingDrawViewModel.generateDraws()
            advanceUntilIdle()

            trainingDrawViewModel.onAnswerInputChange(0, "planet")
            trainingDrawViewModel.submitAnswer(0)
            advanceUntilIdle()

            val trainingDrawUiModel = trainingDrawViewModel.trainingDrawUiModels.value[0]
            assertEquals(TrainingAnswerOutcome.INVALID, trainingDrawUiModel.answerOutcome)
        }

    @Test
    fun `revealSolutions reveals only the selected draw`() =
        runTest(testDispatcher) {
            val trainingDrawViewModel = trainingDrawViewModelWith(FakeScrabbleWordRepository())
            trainingDrawViewModel.generateDraws()
            advanceUntilIdle()

            trainingDrawViewModel.revealSolutions(1)

            val trainingDrawUiModels = trainingDrawViewModel.trainingDrawUiModels.value
            assertFalse(trainingDrawUiModels[0].isRevealed)
            assertTrue(trainingDrawUiModels[1].isRevealed)
        }
}
