package scrabble.repository

enum class SearchType { START_WITH, END_WITH, MIDDLE_IN, WITH_CHARS }

enum class OrderByType { ALPHABETICAL, SIZE }

interface ScrabbleWordRepository {
    suspend fun findMatchingByDraw(draw: List<String>): List<String>

    suspend fun existsWord(word: String): Boolean

    suspend fun findByDraw(
        draw: List<String>,
        searchType: SearchType,
        orderBy: OrderByType,
    ): List<String>

    suspend fun findByRankAndSize(
        rank: Int,
        size: Int,
    ): String

    suspend fun countBySize(size: Int): Long
}
