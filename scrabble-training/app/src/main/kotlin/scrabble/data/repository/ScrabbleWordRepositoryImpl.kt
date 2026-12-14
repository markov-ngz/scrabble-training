package scrabble.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import scrabble.data.datastore.LanguagePreferenceStore
import scrabble.data.db.ScrabbleWordDao
import scrabble.model.LanguagePreference
import scrabble.repository.OrderByType
import scrabble.repository.ScrabbleWordRepository
import scrabble.repository.SearchType
import scrabble.utils.WordUtils
import javax.inject.Inject
import javax.inject.Singleton

/** Room-backed adapter translating the core repository port to SQL, querying the table of the preferred language. */
@Singleton
class ScrabbleWordRepositoryImpl
    @Inject
    constructor(
        private val scrabbleWordDao: ScrabbleWordDao,
        private val languagePreferenceStore: LanguagePreferenceStore,
    ) : ScrabbleWordRepository {
        override suspend fun findMatchingByDraw(draw: List<String>): List<String> =
            withContext(Dispatchers.IO) {
                val normalizedDraw = WordNormalizer.normalizeLetters(draw)
                val candidates =
                    findWords(
                        allowedLettersPattern(normalizedDraw),
                        normalizedDraw.size,
                        normalizedDraw.size,
                        orderBySize = false,
                    )
                candidates.filter { WordUtils.isExactAnagramOfDraw(normalizedDraw, it) }
            }

        override suspend fun existsWord(word: String): Boolean =
            withContext(Dispatchers.IO) {
                when (readLanguagePreference()) {
                    LanguagePreference.FRENCH -> scrabbleWordDao.existsOdsWord(WordNormalizer.normalizeWord(word))
                    LanguagePreference.ENGLISH -> scrabbleWordDao.existsNaspaWord(WordNormalizer.normalizeWord(word))
                }
            }

        override suspend fun findByDraw(
            draw: List<String>,
            searchType: SearchType,
            orderBy: OrderByType,
        ): List<String> =
            withContext(Dispatchers.IO) {
                val normalizedDraw = WordNormalizer.normalizeLetters(draw)
                val pattern = searchPattern(normalizedDraw, searchType)
                val maxWordLength = if (searchType == SearchType.WITH_CHARS) normalizedDraw.size else MAX_WORD_LENGTH
                findWords(
                    pattern,
                    MIN_WORD_LENGTH,
                    maxWordLength,
                    orderBy == OrderByType.SIZE,
                )
            }

        override suspend fun findByRankAndSize(
            rank: Int,
            size: Int,
        ): String =
            withContext(Dispatchers.IO) {
                when (readLanguagePreference()) {
                    LanguagePreference.FRENCH ->
                        scrabbleWordDao.findOdsWordBySizeRank(
                            wordSize = size,
                            sizeRank = rank + FIRST_SIZE_RANK,
                        )
                    LanguagePreference.ENGLISH ->
                        scrabbleWordDao.findNaspaWordBySizeRank(
                            wordSize = size,
                            sizeRank = rank + FIRST_SIZE_RANK,
                        )
                } ?: throw IllegalArgumentException("No scrabble word with rank $rank and size $size")
            }

        override suspend fun countBySize(size: Int): Long =
            withContext(Dispatchers.IO) {
                when (readLanguagePreference()) {
                    LanguagePreference.FRENCH -> scrabbleWordDao.countOdsWordsBySize(size)
                    LanguagePreference.ENGLISH -> scrabbleWordDao.countNaspaWordsBySize(size)
                }
            }

        private suspend fun findWords(
            pattern: String,
            minWordLength: Int,
            maxWordLength: Int,
            orderBySize: Boolean,
        ): List<String> =
            when (readLanguagePreference()) {
                LanguagePreference.FRENCH ->
                    scrabbleWordDao.findOdsWords(
                        pattern,
                        minWordLength,
                        maxWordLength,
                        orderBySize,
                    )
                LanguagePreference.ENGLISH ->
                    scrabbleWordDao.findNaspaWords(
                        pattern,
                        minWordLength,
                        maxWordLength,
                        orderBySize,
                    )
            }

        private suspend fun readLanguagePreference(): LanguagePreference = languagePreferenceStore.readLanguagePreference()

        private fun searchPattern(
            draw: List<String>,
            searchType: SearchType,
        ): String {
            val letters = draw.joinToString("")
            return when (searchType) {
                SearchType.START_WITH -> "$letters*"
                SearchType.END_WITH -> "*$letters"
                SearchType.MIDDLE_IN -> "*$letters*"
                SearchType.WITH_CHARS -> allowedLettersPattern(draw)
            }
        }

        private fun allowedLettersPattern(draw: List<String>): String =
            draw.distinct().joinToString(separator = "", prefix = "[", postfix = "]*")

        companion object {
            const val MIN_WORD_LENGTH = 1
            const val MAX_WORD_LENGTH = 100
            const val FIRST_SIZE_RANK = 1
        }
    }
