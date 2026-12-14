package scrabble.data.db

import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScrabbleWordDaoTest {
    private lateinit var appDatabase: AppDatabase
    private lateinit var scrabbleWordDao: ScrabbleWordDao

    @Before
    fun setUpAppDatabase() {
        appDatabase =
            Room
                .databaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    AppDatabase::class.java,
                    AppDatabase.DATABASE_NAME,
                ).createFromAsset(AppDatabase.DATABASE_NAME)
                .allowMainThreadQueries()
                .build()
        scrabbleWordDao = appDatabase.scrabbleWordDao()
    }

    @After
    fun closeAppDatabase() {
        appDatabase.close()
    }

    @Test
    fun existsWordFindsDictionaryWordInBothTables() =
        runTest {
            assertTrue(scrabbleWordDao.existsOdsWord("AA"))
            assertFalse(scrabbleWordDao.existsOdsWord("TIRAMISUXX"))
            assertTrue(scrabbleWordDao.existsNaspaWord("AA"))
            assertFalse(scrabbleWordDao.existsNaspaWord("TIRAMISUXX"))
        }

    @Test
    fun countBySizeMatchesEachDictionary() =
        runTest {
            assertEquals(81L, scrabbleWordDao.countOdsWordsBySize(2))
            assertEquals(96L, scrabbleWordDao.countNaspaWordsBySize(2))
        }

    @Test
    fun findBySizeRankIsZeroBasedInBothTables() =
        runTest {
            val firstOdsWord = scrabbleWordDao.findOdsWordBySizeRank(wordSize = 2, sizeRank = 1)
            val firstNaspaWord = scrabbleWordDao.findNaspaWordBySizeRank(wordSize = 2, sizeRank = 1)

            assertEquals("AA", firstOdsWord?.word)
            assertEquals("AA", firstNaspaWord?.word)
        }

    @Test
    fun findWordsFiltersOnGlobPatternAndDrawSizeInBothTables() =
        runTest {
            val formableFromCatInOds = scrabbleWordDao.findOdsWords("[CAT]*", 1, 3, orderBySize = false)
            val formableFromCatInNaspa = scrabbleWordDao.findNaspaWords("[CAT]*", 1, 3, orderBySize = false)

            assertTrue(formableFromCatInOds.contains("ACE"))
            assertTrue(formableFromCatInOds.none { it.length > 3 })
            assertTrue(formableFromCatInNaspa.contains("CAT"))
            assertTrue(formableFromCatInNaspa.none { it.length > 3 })
        }

    @Test
    fun findWordsOrdersBySizeThenWordWhenSizeOrderingInBothTables() =
        runTest {
            val orderedOdsWords = scrabbleWordDao.findOdsWords("[CAT]*", 1, 10, orderBySize = true)
            val orderedNaspaWords = scrabbleWordDao.findNaspaWords("[CAT]*", 1, 10, orderBySize = true)

            assertEquals(orderedOdsWords.sortedWith(compareBy({ it.length }, { it })), orderedOdsWords)
            assertEquals(orderedNaspaWords.sortedWith(compareBy({ it.length }, { it })), orderedNaspaWords)
        }
}
