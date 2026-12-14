package scrabble.data.repository

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import scrabble.data.datastore.LanguagePreferenceStore
import scrabble.data.db.NaspaWordEntity
import scrabble.data.db.OdsWordEntity
import scrabble.data.db.ScrabbleWordDao
import scrabble.model.LanguagePreference
import scrabble.repository.OrderByType
import scrabble.repository.SearchType

class ScrabbleWordRepositoryImplTest {
    private class FakeLanguagePreferenceStore(
        var languagePreference: LanguagePreference,
    ) : LanguagePreferenceStore {
        override suspend fun readLanguagePreference(): LanguagePreference = languagePreference

        override suspend fun saveLanguagePreference(languagePreference: LanguagePreference) {
            this.languagePreference = languagePreference
        }
    }

    private class FakeScrabbleWordDao : ScrabbleWordDao {
        var lastPattern: String? = null
        var lastMinWordLength: Int? = null
        var lastMaxWordLength: Int? = null
        var lastOrderBySize: Boolean? = null
        var lastQueriedTableName: String? = null

        override suspend fun existsOdsWord(word: String): Boolean {
            lastQueriedTableName = "ods_9_words"
            return word in FRENCH_WORDS
        }

        override suspend fun existsNaspaWord(word: String): Boolean {
            lastQueriedTableName = "naspa_6_words"
            return word in ENGLISH_WORDS
        }

        override suspend fun countOdsWordsBySize(wordSize: Int): Long {
            lastQueriedTableName = "ods_9_words"
            return 42L
        }

        override suspend fun countNaspaWordsBySize(wordSize: Int): Long {
            lastQueriedTableName = "naspa_6_words"
            return 84L
        }

        override suspend fun findOdsWordBySizeRank(
            wordSize: Int,
            sizeRank: Int,
        ): OdsWordEntity? {
            lastQueriedTableName = "ods_9_words"
            return if (wordSize == 7 && sizeRank == 1) OdsWordEntity(id = 1, word = "ANAGRAM", sizeRank = 1) else null
        }

        override suspend fun findNaspaWordBySizeRank(
            wordSize: Int,
            sizeRank: Int,
        ): NaspaWordEntity? {
            lastQueriedTableName = "naspa_6_words"
            return if (wordSize == 7 && sizeRank == 1) NaspaWordEntity(id = 1, word = "ANAGRAM", sizeRank = 1) else null
        }

        override suspend fun findOdsWords(
            pattern: String,
            minWordLength: Int,
            maxWordLength: Int,
            orderBySize: Boolean,
        ): List<String> {
            lastQueriedTableName = "ods_9_words"
            recordFindWords(pattern, minWordLength, maxWordLength, orderBySize)
            return listOf("CAT", "ACT", "CARET")
        }

        override suspend fun findNaspaWords(
            pattern: String,
            minWordLength: Int,
            maxWordLength: Int,
            orderBySize: Boolean,
        ): List<String> {
            lastQueriedTableName = "naspa_6_words"
            recordFindWords(pattern, minWordLength, maxWordLength, orderBySize)
            return listOf("CAT", "ACT", "CARET")
        }

        private fun recordFindWords(
            pattern: String,
            minWordLength: Int,
            maxWordLength: Int,
            orderBySize: Boolean,
        ) {
            lastPattern = pattern
            lastMinWordLength = minWordLength
            lastMaxWordLength = maxWordLength
            lastOrderBySize = orderBySize
        }

        companion object {
            val FRENCH_WORDS = setOf("SCRABBLE", "JETEE", "CU")
            val ENGLISH_WORDS = setOf("SCRABBLE", "JETTIES", "QUZ")
        }
    }

    private val fakeScrabbleWordDao = FakeScrabbleWordDao()

    private val fakeLanguagePreferenceStore = FakeLanguagePreferenceStore(LanguagePreference.FRENCH)

    private val scrabbleWordRepository = ScrabbleWordRepositoryImpl(fakeScrabbleWordDao, fakeLanguagePreferenceStore)

    @Test
    fun findMatchingByDrawKeepsOnlyExactAnagrams() =
        runTest {
            val matching = scrabbleWordRepository.findMatchingByDraw(listOf("C", "A", "T"))

            assertEquals(listOf("CAT", "ACT"), matching)
            assertEquals("[CAT]*", fakeScrabbleWordDao.lastPattern)
            assertEquals(3, fakeScrabbleWordDao.lastMinWordLength)
            assertEquals(3, fakeScrabbleWordDao.lastMaxWordLength)
            assertEquals(false, fakeScrabbleWordDao.lastOrderBySize)
        }

    @Test
    fun existsWordMatchesExactUppercaseWord() =
        runTest {
            assertTrue(scrabbleWordRepository.existsWord("SCRABBLE"))
            assertFalse(scrabbleWordRepository.existsWord("TIRAMISU"))
        }

    @Test
    fun existsWordFoldsFrenchAccentsTrimsAndUppercases() =
        runTest {
            assertTrue(scrabbleWordRepository.existsWord(" scràbblé "))
            assertTrue(scrabbleWordRepository.existsWord(" jetée "))
            assertTrue(scrabbleWordRepository.existsWord("çu"))
            assertFalse(scrabbleWordRepository.existsWord("jétées"))
        }

    @Test
    fun existsWordQueriesTheFrenchTableWhenFrenchIsPreferred() =
        runTest {
            fakeLanguagePreferenceStore.languagePreference = LanguagePreference.FRENCH

            scrabbleWordRepository.existsWord("JETEE")

            assertEquals("ods_9_words", fakeScrabbleWordDao.lastQueriedTableName)
        }

    @Test
    fun existsWordQueriesTheEnglishTableWhenEnglishIsPreferred() =
        runTest {
            fakeLanguagePreferenceStore.languagePreference = LanguagePreference.ENGLISH

            scrabbleWordRepository.existsWord("JETTIES")

            assertEquals("naspa_6_words", fakeScrabbleWordDao.lastQueriedTableName)
        }

    @Test
    fun findMatchingByDrawNormalizesFrenchDraw() =
        runTest {
            val matching = scrabbleWordRepository.findMatchingByDraw(listOf("é", "C", "A", "T"))

            assertEquals(emptyList<String>(), matching)
            assertEquals("[ECAT]*", fakeScrabbleWordDao.lastPattern)
            assertEquals(4, fakeScrabbleWordDao.lastMinWordLength)
            assertEquals(4, fakeScrabbleWordDao.lastMaxWordLength)
        }

    @Test
    fun findByDrawTranslatesStartWithSearchTypeToPattern() =
        runTest {
            scrabbleWordRepository.findByDraw(listOf("C", "A"), SearchType.START_WITH, OrderByType.ALPHABETICAL)

            assertEquals("CA*", fakeScrabbleWordDao.lastPattern)
            assertEquals(ScrabbleWordRepositoryImpl.MAX_WORD_LENGTH, fakeScrabbleWordDao.lastMaxWordLength)
            assertEquals(false, fakeScrabbleWordDao.lastOrderBySize)
        }

    @Test
    fun findByDrawTranslatesEndWithSearchTypeToPattern() =
        runTest {
            scrabbleWordRepository.findByDraw(listOf("C", "A"), SearchType.END_WITH, OrderByType.SIZE)

            assertEquals("*CA", fakeScrabbleWordDao.lastPattern)
            assertEquals(true, fakeScrabbleWordDao.lastOrderBySize)
        }

    @Test
    fun findByDrawTranslatesMiddleInSearchTypeToPattern() =
        runTest {
            scrabbleWordRepository.findByDraw(listOf("C", "A"), SearchType.MIDDLE_IN, OrderByType.ALPHABETICAL)

            assertEquals("*CA*", fakeScrabbleWordDao.lastPattern)
        }

    @Test
    fun findByDrawBoundsWithCharsSearchTypeToDrawSize() =
        runTest {
            scrabbleWordRepository.findByDraw(listOf("C", "A", "T"), SearchType.WITH_CHARS, OrderByType.SIZE)

            assertEquals("[CAT]*", fakeScrabbleWordDao.lastPattern)
            assertEquals(3, fakeScrabbleWordDao.lastMaxWordLength)
            assertEquals(true, fakeScrabbleWordDao.lastOrderBySize)
        }

    @Test
    fun findByDrawTranslatesAccentedStartWithSearchTypeToPattern() =
        runTest {
            scrabbleWordRepository.findByDraw(listOf("ç", "a"), SearchType.START_WITH, OrderByType.ALPHABETICAL)

            assertEquals("CA*", fakeScrabbleWordDao.lastPattern)
        }

    @Test
    fun findByDrawWithCharsExpandsLigatureTilesToLetters() =
        runTest {
            scrabbleWordRepository.findByDraw(listOf("œ", "f"), SearchType.WITH_CHARS, OrderByType.SIZE)

            assertEquals("[OEF]*", fakeScrabbleWordDao.lastPattern)
            assertEquals(3, fakeScrabbleWordDao.lastMaxWordLength)
        }

    @Test
    fun findByRankAndSizeMapsZeroBasedRankToFirstSizeRank() =
        runTest {
            val word = scrabbleWordRepository.findByRankAndSize(0, 7)

            assertEquals("ANAGRAM", word)
        }

    @Test
    fun countBySizeQueriesTheTableOfThePreferredLanguage() =
        runTest {
            fakeLanguagePreferenceStore.languagePreference = LanguagePreference.FRENCH
            assertEquals(42L, scrabbleWordRepository.countBySize(7))
            assertEquals("ods_9_words", fakeScrabbleWordDao.lastQueriedTableName)

            fakeLanguagePreferenceStore.languagePreference = LanguagePreference.ENGLISH
            assertEquals(84L, scrabbleWordRepository.countBySize(7))
            assertEquals("naspa_6_words", fakeScrabbleWordDao.lastQueriedTableName)
        }
}
