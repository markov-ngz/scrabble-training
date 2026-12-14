package scrabble.service

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType
import java.util.LinkedList

class SearchWordsServiceTest {
    private lateinit var repository: RecordingRepository
    private lateinit var searchWordsService: SearchWordsService

    private inner class RecordingRepository : ScrabbleWordRepository {
        val findByDrawCalls = mutableListOf<Triple<List<String>, SearchType, OrderByType>>()
        private val responses = LinkedList<List<String>>()

        fun enqueueResponse(words: List<String>) {
            responses.add(words)
        }

        override suspend fun findMatchingByDraw(draw: List<String>): List<String> = error("Unexpected call")

        override suspend fun existsWord(word: String): Boolean = error("Unexpected call")

        override suspend fun findByDraw(
            draw: List<String>,
            searchType: SearchType,
            orderBy: OrderByType,
        ): List<String> {
            findByDrawCalls.add(Triple(draw, searchType, orderBy))
            return responses.remove()
        }

        override suspend fun findByRankAndSize(
            rank: Int,
            size: Int,
        ): String = error("Unexpected call")

        override suspend fun countBySize(size: Int): Long = error("Unexpected call")
    }

    @Before
    fun setUp() {
        repository = RecordingRepository()
        searchWordsService = SearchWordsService(repository)
    }

    @Test
    fun `WITH_CHARS keeps only words formable from exact tiles draw`() =
        runTest {
            repository.enqueueResponse(listOf("ABCDE", "ABC", "ABX"))

            val results =
                searchWordsService.findByDraw(
                    draw = listOf("C", "B", "A", "D", "E"),
                    searchType = SearchType.WITH_CHARS,
                    orderBy = OrderByType.ALPHABETICAL,
                )

            assertEquals(listOf("ABCDE"), results)
        }

    @Test
    fun `WITH_CHARS keeps only words using exactly the draw tiles`() =
        runTest {
            repository.enqueueResponse(listOf("CAB", "AB", "CABD"))

            val results =
                searchWordsService.findByDraw(
                    draw = listOf("A", "B", "C"),
                    searchType = SearchType.WITH_CHARS,
                    orderBy = OrderByType.SIZE,
                )

            assertEquals(listOf("CAB"), results)
        }

    @Test
    fun `START_WITH results pass through untouched`() =
        runTest {
            repository.enqueueResponse(listOf("SCRABBLE", "SCORE"))

            val results =
                searchWordsService.findByDraw(
                    draw = listOf("S", "C"),
                    searchType = SearchType.START_WITH,
                    orderBy = OrderByType.ALPHABETICAL,
                )

            assertEquals(listOf("SCRABBLE", "SCORE"), results)
        }

    @Test
    fun `MIDDLE_IN results pass through untouched`() =
        runTest {
            repository.enqueueResponse(listOf("PASTE", "MASTER"))

            val results =
                searchWordsService.findByDraw(
                    draw = listOf("A", "S", "T"),
                    searchType = SearchType.MIDDLE_IN,
                    orderBy = OrderByType.SIZE,
                )

            assertEquals(listOf("PASTE", "MASTER"), results)
        }

    @Test
    fun `query arguments forwarded to repository`() =
        runTest {
            repository.enqueueResponse(emptyList())

            searchWordsService.findByDraw(listOf("Q", "U"), SearchType.END_WITH, OrderByType.SIZE)

            assertEquals(
                Triple(listOf("Q", "U"), SearchType.END_WITH, OrderByType.SIZE),
                repository.findByDrawCalls.single(),
            )
        }
}
