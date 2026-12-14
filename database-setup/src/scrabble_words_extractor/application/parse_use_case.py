"""Parse scraped HTM pages and export the words as a CSV."""

import csv
import logging
from pathlib import Path

from bs4 import BeautifulSoup

from scrabble_words_extractor.application.exceptions import ParseError

logger = logging.getLogger(__name__)

WORDS_FILENAME = "words.csv"


class ParseHtmlUseCase:
    """Read every HTM file in an input directory and export a word-per-row CSV."""

    def __init__(
        self,
        input_dir: Path,
        output_dir: Path,
    ) -> None:
        self._input_dir = input_dir
        self._output_dir = output_dir

    def execute(self) -> None:
        """Aggregate words from all ``*.htm`` files and write the CSV."""
        htm_paths = sorted(self._input_dir.glob("*.htm"))
        if not htm_paths:
            raise FileNotFoundError()

        words = self._parse_all_words(htm_paths)

        logger.info("")

        self._write_words_to_disk(words, self._output_dir)

    def _parse_all_words(self, htm_paths: list[Path]) -> list[str]:

        words: list[str] = []
        seen: set[str] = set()
        for htm_path in htm_paths:
            for word in self._parse_words(htm_path):
                if word not in seen:
                    seen.add(word)
                    words.append(word)

        return words

    def _parse_words(self, htm_path: Path) -> list[str]:
        """Return the words contained in the HTM file at ``htm_path``."""
        try:
            html_content = htm_path.read_text(encoding="utf-8")
        except OSError as exc:
            raise ParseError(f"Cannot read HTM file {htm_path}: {exc}") from exc

        soup = BeautifulSoup(html_content, "html.parser")
        mt_spans = soup.find_all("span", class_="mt")

        words: list[str] = []
        for span in mt_spans:
            # .split() handles multiple spaces and trims whitespace.
            words.extend(span.get_text().split())

        logger.debug("Parsed %d words from %s", len(words), htm_path)
        return words

    def _write_words_to_disk(self, words: list[str], output_dir: Path) -> None:

        self._output_dir.mkdir(parents=True, exist_ok=True)

        output_path = self._output_dir / WORDS_FILENAME

        with output_path.open("w", encoding="utf-8", newline="") as csv_file:
            writer = csv.writer(csv_file)
            writer.writerow(["word"])
            writer.writerows([word] for word in words)

        logger.info("Wrote %d unique words to %s", len(words), output_path)
