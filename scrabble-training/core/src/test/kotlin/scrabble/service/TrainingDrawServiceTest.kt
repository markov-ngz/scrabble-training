package scrabble.service

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType
import scrabble.utils.WordUtils
import kotlin.random.Random

class TrainingDrawServiceTest {
    private class FakeScrabbleWordRepository(
        private val dictionary: List<String>,
    ) : ScrabbleWordRepository {
        val existingWords = mutableSetOf<String>()

        override suspend fun findMatchingByDraw(draw: List<String>): List<String> =
            dictionary.filter { WordUtils.isExactAnagramOfDraw(draw, it) }

        override suspend fun existsWord(word: String): Boolean = existingWords.contains(word)

        override suspend fun findByDraw(
            draw: List<String>,
            searchType: SearchType,
            orderBy: OrderByType,
        ): List<String> = error("Unexpected call")

        override suspend fun findByRankAndSize(
            rank: Int,
            size: Int,
        ): String = dictionary.filter { it.length == size }[rank]

        override suspend fun countBySize(size: Int): Long = dictionary.count { it.length == size }.toLong()
    }

    private val dictionary = listOf("AB", "AC", "AD", "AE", "AF", "AG", "AH", "AI")

    private lateinit var repository: FakeScrabbleWordRepository
    private lateinit var trainingDrawService: TrainingDrawService

    @Before
    fun setUp() {
        repository = FakeScrabbleWordRepository(dictionary)
        repository.existingWords.addAll(dictionary)
        trainingDrawService = TrainingDrawService(repository)
    }

    @Test
    fun `generated draws are shuffled permutations of the drawn words`() =
        runTest {
            val anagramDictionary = listOf("STREAM", "MASTER", "MART")
            val anagramRepository = FakeScrabbleWordRepository(anagramDictionary)
            anagramRepository.existingWords.addAll(anagramDictionary)
            val anagramTrainingDrawService = TrainingDrawService(anagramRepository)

            val trainingDraws = anagramTrainingDrawService.generateTrainingDraws(tileNumbers = listOf(6, 6, 6), random = Random(7))

            trainingDraws.forEach { trainingDraw ->
                val drawnWord = trainingDraw.availableWords.first()
                assertEquals(
                    drawnWord.groupingBy { it.toString() }.eachCount(),
                    trainingDraw.draw.groupingBy { it }.eachCount(),
                )
            }
        }

    @Test
    fun `fixed seed produces deterministic draws`() =
        runTest {
            val firstRun = trainingDrawService.generateTrainingDraws(tileNumbers = listOf(2, 2, 2), random = Random(42))
            val secondRun = trainingDrawService.generateTrainingDraws(tileNumbers = listOf(2, 2, 2), random = Random(42))

            assertEquals(firstRun, secondRun)
        }

    @Test
    fun `generated draws are backed by real exact anagram words`() =
        runTest {
            val trainingDraws = trainingDrawService.generateTrainingDraws(tileNumbers = listOf(2, 2), random = Random(7))

            trainingDraws.forEach { trainingDraw ->
                assertTrue(trainingDraw.availableWords.isNotEmpty())
                assertTrue(trainingDraw.availableWords.all { WordUtils.isExactAnagramOfDraw(trainingDraw.draw, it) })
            }
        }

    @Test
    fun `rank 0 is reachable with a fixed seed`() =
        runTest {
            val drawsFromAllSeeds =
                (0..200).map { seed ->
                    trainingDrawService.generateTrainingDraws(tileNumbers = listOf(2), random = Random(seed)).single()
                }

            assertTrue(drawsFromAllSeeds.any { trainingDraw -> trainingDraw.draw == listOf("A", "B") })
        }

    @Test
    fun `empty dictionary size rejected`() =
        runTest {
            val emptyRepository = FakeScrabbleWordRepository(emptyList())

            val generationResult =
                runCatching {
                    TrainingDrawService(emptyRepository).generateTrainingDraws(tileNumbers = listOf(3), random = Random(1))
                }

            assertTrue(generationResult.isFailure)
        }

    @Test
    fun `checkAnswer accepts valid word formable from draw`() =
        runTest {
            val checkedDrawAnswer = trainingDrawService.checkAnswer(draw = listOf("B", "A"), word = "ab")

            assertTrue(checkedDrawAnswer.result)
            assertTrue(checkedDrawAnswer.missing.isEmpty())
        }

    @Test
    fun `checkAnswer rejects dictionary word not formable from draw`() =
        runTest {
            val checkedDrawAnswer = trainingDrawService.checkAnswer(draw = listOf("A", "B"), word = "AC")

            assertFalse(checkedDrawAnswer.result)
            assertTrue(checkedDrawAnswer.missing.isNotEmpty())
        }

    @Test
    fun `checkAnswer rejects formable word absent from dictionary`() =
        runTest {
            repository.existingWords.remove("AB")

            val checkedDrawAnswer = trainingDrawService.checkAnswer(draw = listOf("A", "B"), word = "AB")

            assertFalse(checkedDrawAnswer.result)
        }

    @Test
    fun `checkAnswer reveals remaining words on failure`() =
        runTest {
            val checkedDrawAnswer = trainingDrawService.checkAnswer(draw = listOf("A", "B"), word = "ZZ")

            assertFalse(checkedDrawAnswer.result)
            assertEquals(listOf("AB"), checkedDrawAnswer.missing)
        }
}
