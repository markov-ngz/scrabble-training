package scrabble.feature.words.viewmodel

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
import scrabble.feature.words.state.SearchResultUiState
import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType
import scrabble.service.SearchWordsService

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private class FakeScrabbleWordRepository : ScrabbleWordRepository {
        var wordsByDraw: Map<String, List<String>> = emptyMap()

        var requestedDraw: String? = null
            private set

        var isDictionaryAvailable = true

        override suspend fun findMatchingByDraw(draw: List<String>): List<String> = emptyList()

        override suspend fun existsWord(word: String): Boolean = false

        override suspend fun findByDraw(
            draw: List<String>,
            searchType: SearchType,
            orderBy: OrderByType,
        ): List<String> {
            if (!isDictionaryAvailable) throw IllegalStateException("Dictionary unavailable")
            requestedDraw = draw.joinToString("")
            return wordsByDraw[requestedDraw] ?: emptyList()
        }

        override suspend fun findByRankAndSize(
            rank: Int,
            size: Int,
        ): String = ""

        override suspend fun countBySize(size: Int): Long = 0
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

    private fun searchViewModelWith(fakeScrabbleWordRepository: FakeScrabbleWordRepository): SearchViewModel =
        SearchViewModel(SearchWordsService(fakeScrabbleWordRepository))

    @Test
    fun `searchWords with blank input keeps the idle state`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            val searchViewModel = searchViewModelWith(fakeScrabbleWordRepository)

            searchViewModel.onSearchInputChange("   ")
            searchViewModel.searchWords()
            advanceUntilIdle()

            assertEquals(SearchResultUiState.Idle, searchViewModel.searchUiState.value.searchResultUiState)
            assertEquals(null, fakeScrabbleWordRepository.requestedDraw)
        }

    @Test
    fun `searchWords trims the input and displays ranked results capped at maximum`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            fakeScrabbleWordRepository.wordsByDraw = mapOf("app" to (1..60).map { rank -> "WORD$rank" })
            val searchViewModel = searchViewModelWith(fakeScrabbleWordRepository)

            searchViewModel.onSearchInputChange(" app ")
            searchViewModel.searchWords()
            advanceUntilIdle()

            assertEquals("app", fakeScrabbleWordRepository.requestedDraw)
            val searchResultUiState = searchViewModel.searchUiState.value.searchResultUiState
            assertTrue(searchResultUiState is SearchResultUiState.Results)
            val searchResultUiModels = (searchResultUiState as SearchResultUiState.Results).searchResultUiModels
            assertEquals(SearchViewModel.MAX_RESULTS, searchResultUiModels.size)
            assertEquals(1, searchResultUiModels.first().rank)
            assertEquals("WORD1", searchResultUiModels.first().word)
            assertEquals(SearchViewModel.MAX_RESULTS, searchResultUiModels.last().rank)
        }

    @Test
    fun `searchWords with no match displays the empty state`() =
        runTest(testDispatcher) {
            val searchViewModel = searchViewModelWith(FakeScrabbleWordRepository())

            searchViewModel.onSearchInputChange("app")
            searchViewModel.searchWords()
            advanceUntilIdle()

            assertEquals(SearchResultUiState.Empty, searchViewModel.searchUiState.value.searchResultUiState)
        }

    @Test
    fun `searchWords on dictionary failure displays the error state`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            fakeScrabbleWordRepository.isDictionaryAvailable = false
            val searchViewModel = searchViewModelWith(fakeScrabbleWordRepository)

            searchViewModel.onSearchInputChange("app")
            searchViewModel.searchWords()
            advanceUntilIdle()

            assertEquals(SearchResultUiState.Error, searchViewModel.searchUiState.value.searchResultUiState)
        }

    @Test
    fun `resetSearch clears the input and results but keeps the selected criteria`() =
        runTest(testDispatcher) {
            val fakeScrabbleWordRepository = FakeScrabbleWordRepository()
            fakeScrabbleWordRepository.wordsByDraw = mapOf("APP" to listOf("APPLE"))
            val searchViewModel = searchViewModelWith(fakeScrabbleWordRepository)
            searchViewModel.onSearchInputChange("app")
            searchViewModel.onSearchTypeChange(SearchType.END_WITH)
            searchViewModel.onOrderByChange(OrderByType.SIZE)
            searchViewModel.searchWords()
            advanceUntilIdle()

            searchViewModel.resetSearch()

            val searchUiState = searchViewModel.searchUiState.value
            assertEquals("", searchUiState.searchInput)
            assertEquals(SearchResultUiState.Idle, searchUiState.searchResultUiState)
            assertEquals(SearchType.END_WITH, searchUiState.searchType)
            assertEquals(OrderByType.SIZE, searchUiState.orderBy)
            assertFalse(searchUiState.isSearchButtonEnabled)
            assertTrue(searchUiState.trimmedSearchInput.isEmpty())
        }
}
