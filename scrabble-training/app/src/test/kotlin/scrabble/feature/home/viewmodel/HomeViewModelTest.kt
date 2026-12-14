package scrabble.feature.home.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import scrabble.feature.home.state.WordCheckOutcome
import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val knownWords = setOf("SCRABBLE")

    private val fakeScrabbleWordRepository =
        object : ScrabbleWordRepository {
            var existsWordCallCount = 0

            override suspend fun findMatchingByDraw(draw: List<String>): List<String> = emptyList()

            override suspend fun existsWord(word: String): Boolean {
                existsWordCallCount++
                return word.uppercase() in knownWords
            }

            override suspend fun findByDraw(
                draw: List<String>,
                searchType: SearchType,
                orderBy: OrderByType,
            ): List<String> = emptyList()

            override suspend fun findByRankAndSize(
                rank: Int,
                size: Int,
            ): String = ""

            override suspend fun countBySize(size: Int): Long = 0L
        }

    @Before
    fun setUp() {
        Dispatchers.setMain(kotlinx.coroutines.test.UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `submitWord with dictionary word sets valid outcome`() =
        runTest {
            val homeViewModel = HomeViewModel(fakeScrabbleWordRepository)

            homeViewModel.onWordInputChange("scrabble")
            homeViewModel.submitWord()
            advanceUntilIdle()

            assertEquals(WordCheckOutcome.VALID, homeViewModel.homeUiState.value.checkOutcome)
            assertEquals(1, fakeScrabbleWordRepository.existsWordCallCount)
        }

    @Test
    fun `submitWord with unknown word sets invalid outcome`() =
        runTest {
            val homeViewModel = HomeViewModel(fakeScrabbleWordRepository)

            homeViewModel.onWordInputChange("quz")
            homeViewModel.submitWord()
            advanceUntilIdle()

            assertEquals(WordCheckOutcome.INVALID, homeViewModel.homeUiState.value.checkOutcome)
        }

    @Test
    fun `submitWord with blank input triggers no repository call`() =
        runTest {
            val homeViewModel = HomeViewModel(fakeScrabbleWordRepository)

            homeViewModel.onWordInputChange("   ")
            homeViewModel.submitWord()
            advanceUntilIdle()

            assertEquals(0, fakeScrabbleWordRepository.existsWordCallCount)
            assertNull(homeViewModel.homeUiState.value.checkOutcome)
        }

    @Test
    fun `changing input invalidates previous result`() =
        runTest {
            val homeViewModel = HomeViewModel(fakeScrabbleWordRepository)

            homeViewModel.onWordInputChange("scrabble")
            homeViewModel.submitWord()
            advanceUntilIdle()
            homeViewModel.onWordInputChange("scrabbl")

            assertNull(homeViewModel.homeUiState.value.checkOutcome)
        }

    @Test
    fun `check button disabled when input empty or checking`() =
        runTest {
            val homeViewModel = HomeViewModel(fakeScrabbleWordRepository)

            assertFalse(homeViewModel.homeUiState.value.isCheckButtonEnabled)

            homeViewModel.onWordInputChange("scrabble")
            assertTrue(homeViewModel.homeUiState.value.isCheckButtonEnabled)
        }
}
