package scrabble.service

import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType
import scrabble.utils.WordUtils

class SearchWordsService(
    private val scrabbleWordRepository: ScrabbleWordRepository,
) {
    /** Runs the repository query, keeping only words using exactly the draw tiles for [SearchType.WITH_CHARS]. */
    suspend fun findByDraw(
        draw: List<String>,
        searchType: SearchType,
        orderBy: OrderByType,
    ): List<String> {
        val words = scrabbleWordRepository.findByDraw(draw, searchType, orderBy)
        if (searchType != SearchType.WITH_CHARS) return words
        return words.filter { WordUtils.isExactAnagramOfDraw(draw, it) }
    }
}
