"""Build an SQLite database from the words CSV."""

import csv
import logging
import sqlite3
import unicodedata
from pathlib import Path

logger = logging.getLogger(__name__)

FR_WORDS_TABLE_NAME = "ods_9_words"
EN_WORDS_TABLE_NAME = "naspa_6_words"
WORDS_CSV_HEADER = "word"


class BuildSqliteUseCase:
    """Read the words CSV and write the words into an SQLite database."""

    def __init__(
        self,
        fr_csv_path: Path,
        en_csv_path: Path,
        sqlite_path: Path,
    ) -> None:
        self._fr_csv_path = fr_csv_path
        self._en_csv_path = en_csv_path
        self._sqlite_path = sqlite_path

    def execute(self) -> None:
        """Create the words table and insert every CSV word with its size rank."""
        # French
        french_words = self._read_words(self._fr_csv_path)
        size_ranks = self._compute_size_ranks(french_words)

        self._write_words_to_database(
            french_words, FR_WORDS_TABLE_NAME, size_ranks, self._sqlite_path
        )

        # English
        english_words = self._read_words(self._en_csv_path)
        size_ranks = self._compute_size_ranks(english_words)

        self._write_words_to_database(
            english_words, EN_WORDS_TABLE_NAME, size_ranks, self._sqlite_path
        )

    def _read_words(self, csv_path: Path) -> list[str]:
        with csv_path.open("r", encoding="utf-8", newline="") as csv_file:
            reader = csv.DictReader(csv_file)
            if reader.fieldnames != [WORDS_CSV_HEADER]:
                raise ValueError(
                    f"Unexpected CSV header {reader.fieldnames}, "
                    f"expected ['{WORDS_CSV_HEADER}']"
                )
            words = [self._standardize_words(row[WORDS_CSV_HEADER]) for row in reader]

        logger.info("Read %d words from %s", len(words), csv_path)
        return words

    def _compute_size_ranks(self, words: list[str]) -> dict[str, int]:
        """Return the alphabetical rank of each word within its size."""
        size_ranks: dict[str, int] = {}
        alphabetical_by_size: dict[int, list[str]] = {}
        for word in words:
            alphabetical_by_size.setdefault(len(word), []).append(word)

        for size_words in alphabetical_by_size.values():
            for rank, word in enumerate(sorted(size_words), start=1):
                size_ranks[word] = rank

        return size_ranks

    def _write_words_to_database(
        self,
        words: list[str],
        table_name: str,
        size_ranks: dict[str, int],
        sqlite_path: Path,
    ) -> None:
        sqlite_path.parent.mkdir(parents=True, exist_ok=True)

        with sqlite3.connect(sqlite_path) as sqlite_connection:
            sqlite_connection.execute(
                f"""
                DROP TABLE IF EXISTS {table_name}
                """
            )
            sqlite_connection.execute(
                f"""
                CREATE TABLE {table_name} (
                    id INTEGER PRIMARY KEY,
                    word TEXT NOT NULL UNIQUE,
                    size_rank INTEGER NOT NULL
                )
                """
            )
            sqlite_connection.executemany(
                f"INSERT INTO {table_name} (word, size_rank) VALUES (?, ?)",
                [(word, size_ranks[word]) for word in words],
            )

        logger.info(
            "Wrote %d words to %s",
            len(words),
            sqlite_path,
        )

    def _standardize_words(self, word: str) -> str:
        """
        Standardize a word: trim whitespace, remove accents and combining
        marks, fold ligatures, and convert to uppercase.

        Examples:
            " jetée " -> "JETEE"
            "çu"      -> "CU"
            "œuvre"   -> "OEUVRE"
            "Æther"   -> "AETHER"
        """
        ligatures = {
            "Œ": "OE",
            "Æ": "AE",
        }

        normalized = unicodedata.normalize("NFD", word.strip())
        normalized = "".join(
            char for char in normalized if unicodedata.category(char) != "Mn"
        ).upper()

        return "".join(ligatures.get(char, char) for char in normalized)
