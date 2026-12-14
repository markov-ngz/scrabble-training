package scrabble.data.db

import android.database.sqlite.SQLiteDatabase
import javax.inject.Inject
import javax.inject.Singleton

/** Read-only access to the prebuilt "ods_9_words" and "naspa_6_words" dictionary tables. */
@Singleton
class ScrabbleWordDao
    @Inject
    constructor(
        private val dictionaryDatabase: DictionaryDatabase,
    ) {
        private val readableDatabase: SQLiteDatabase get() = dictionaryDatabase.readableDatabase

        suspend fun existsOdsWord(word: String): Boolean = existsWord(ODS_TABLE, word)

        suspend fun existsNaspaWord(word: String): Boolean = existsWord(NASPA_TABLE, word)

        suspend fun countOdsWordsBySize(wordSize: Int): Long = countWordsBySize(ODS_TABLE, wordSize)

        suspend fun countNaspaWordsBySize(wordSize: Int): Long = countWordsBySize(NASPA_TABLE, wordSize)

        suspend fun findOdsWordBySizeRank(
            wordSize: Int,
            sizeRank: Int,
        ): String? = findWordBySizeRank(ODS_TABLE, wordSize, sizeRank)

        suspend fun findNaspaWordBySizeRank(
            wordSize: Int,
            sizeRank: Int,
        ): String? = findWordBySizeRank(NASPA_TABLE, wordSize, sizeRank)

        suspend fun findOdsWords(
            pattern: String,
            minWordLength: Int,
            maxWordLength: Int,
            orderBySize: Boolean,
        ): List<String> = findWords(ODS_TABLE, pattern, minWordLength, maxWordLength, orderBySize)

        suspend fun findNaspaWords(
            pattern: String,
            minWordLength: Int,
            maxWordLength: Int,
            orderBySize: Boolean,
        ): List<String> = findWords(NASPA_TABLE, pattern, minWordLength, maxWordLength, orderBySize)

        private fun existsWord(
            tableName: String,
            word: String,
        ): Boolean =
            readableDatabase
                .rawQuery("SELECT EXISTS(SELECT 1 FROM $tableName WHERE word = ?)", arrayOf(word))
                .use { cursor -> cursor.moveToFirst() && cursor.getLong(0) == EXISTING_WORD }

        private fun countWordsBySize(
            tableName: String,
            wordSize: Int,
        ): Long =
            readableDatabase
                .rawQuery("SELECT COUNT(*) FROM $tableName WHERE length(word) = CAST(? AS INTEGER)", arrayOf(wordSize.toString()))
                .use { cursor -> cursor.moveToFirst().let { cursor.getLong(0) } }

        private fun findWordBySizeRank(
            tableName: String,
            wordSize: Int,
            sizeRank: Int,
        ): String? =
            readableDatabase
                .rawQuery(
                    "SELECT word FROM $tableName WHERE length(word) = CAST(? AS INTEGER) AND size_rank = CAST(? AS INTEGER) LIMIT 1",
                    arrayOf(wordSize.toString(), sizeRank.toString()),
                ).use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(WORD_COLUMN_INDEX) else null
                }

        private fun findWords(
            tableName: String,
            pattern: String,
            minWordLength: Int,
            maxWordLength: Int,
            orderBySize: Boolean,
        ): List<String> {
            val ordering =
                if (orderBySize) {
                    "ORDER BY length(word), word"
                } else {
                    "ORDER BY word"
                }
            return readableDatabase
                .rawQuery(
                    "SELECT word FROM $tableName WHERE word GLOB ? AND length(word) BETWEEN CAST(? AS INTEGER) AND CAST(? AS INTEGER) $ordering",
                    arrayOf(pattern, minWordLength.toString(), maxWordLength.toString()),
                ).use { cursor ->
                    val words = mutableListOf<String>()
                    while (cursor.moveToNext()) words.add(cursor.getString(WORD_COLUMN_INDEX))
                    words
                }
        }

        companion object {
            private const val ODS_TABLE = "ods_9_words"
            private const val NASPA_TABLE = "naspa_6_words"
            private const val WORD_COLUMN_INDEX = 0
            private const val EXISTING_WORD = 1L
        }
    }
