package scrabble.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Opens the read-only prebuilt dictionary database, copying the shipped asset if missing or empty. */
@Singleton
class DictionaryDatabase
    @Inject
    constructor(
        @ApplicationContext private val applicationContext: Context,
    ) {
        val readableDatabase: SQLiteDatabase by lazy {
            SQLiteDatabase.openDatabase(
                databaseFile().path,
                null,
                SQLiteDatabase.OPEN_READONLY,
            )
        }

        private fun databaseFile(): File {
            val databaseFile = applicationContext.getDatabasePath(DATABASE_NAME)
            if (databaseFile.exists() && databaseFile.length() > 0L) return databaseFile
            databaseFile.parentFile?.mkdirs()
            val temporaryDatabaseFile = File(databaseFile.parentFile, "$DATABASE_NAME$TEMPORARY_FILE_SUFFIX")
            applicationContext.assets.open(DATABASE_NAME).use { assetStream ->
                temporaryDatabaseFile.outputStream().use { assetStream.copyTo(it) }
            }
            File(databaseFile.parentFile, "$DATABASE_NAME$WRITE_AHEAD_LOG_SUFFIX").delete()
            File(databaseFile.parentFile, "$DATABASE_NAME$SHARED_MEMORY_SUFFIX").delete()
            databaseFile.delete()
            check(temporaryDatabaseFile.renameTo(databaseFile)) { "Failed to move temporary database to ${databaseFile.path}" }
            return databaseFile
        }

        companion object {
            const val DATABASE_NAME = "scrabble_words.db"
            private const val TEMPORARY_FILE_SUFFIX = ".tmp"
            private const val WRITE_AHEAD_LOG_SUFFIX = "-wal"
            private const val SHARED_MEMORY_SUFFIX = "-shm"
        }
    }
