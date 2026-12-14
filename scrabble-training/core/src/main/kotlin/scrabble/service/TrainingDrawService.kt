package scrabble.service

import scrabble.model.CheckedDrawAnswer
import scrabble.model.TrainingDraw
import scrabble.repository.ScrabbleWordRepository
import scrabble.utils.WordUtils
import kotlin.random.Random

class TrainingDrawService(
    private val scrabbleWordRepository: ScrabbleWordRepository,
) {
    /** Generates one draw per entry of [tileNumbers], all drawn from the single [random] sequence. */
    suspend fun generateTrainingDraws(
        tileNumbers: List<Int>,
        random: Random,
    ): List<TrainingDraw> =
        tileNumbers.map { tileNumber ->
            val wordCountBySize = scrabbleWordRepository.countBySize(tileNumber)
            require(wordCountBySize > 0) { "No scrabble words of size $tileNumber in the dictionary" }

            val wordRank = random.nextInt(wordCountBySize.toInt())
            val drawnWord = scrabbleWordRepository.findByRankAndSize(wordRank, tileNumber)
            val draw = drawnWord.map { it.toString() }.shuffled(random)
            val availableWords = scrabbleWordRepository.findMatchingByDraw(draw)
            TrainingDraw(draw, availableWords)
        }

    /** Rebuilds a training draw from its letters, recomputing the words available from it. */
    suspend fun buildTrainingDraw(draw: List<String>): TrainingDraw = TrainingDraw(draw, scrabbleWordRepository.findMatchingByDraw(draw))

    /** Checks a single answer against the draw: valid dictionary word, exact anagram of the tiles. */
    suspend fun checkAnswer(
        draw: List<String>,
        word: String,
    ): CheckedDrawAnswer {
        val normalizedAnswer = word.uppercase()
        val isExactAnagram = WordUtils.isExactAnagramOfDraw(draw, normalizedAnswer)
        val isValidWord = isExactAnagram && scrabbleWordRepository.existsWord(normalizedAnswer)
        val missing =
            if (isValidWord) {
                emptyList()
            } else {
                scrabbleWordRepository.findMatchingByDraw(draw).filterNot { it.uppercase() == normalizedAnswer }
            }
        return CheckedDrawAnswer(draw, isValidWord, missing)
    }
}
