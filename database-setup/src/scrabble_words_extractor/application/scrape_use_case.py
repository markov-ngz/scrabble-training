"""Scrape HTM pages from listesdemots.net to disk."""

import logging
import random
import time
from pathlib import Path

from scrabble_words_extractor.application.exceptions import ScrapeError
from scrabble_words_extractor.application.http_client import HttpClient

logger = logging.getLogger(__name__)


class ScrapeUseCase:
    """Download all HTM pages for the words and save them to disk."""

    FIRST_PAGE_URL = "https://www.listesdemots.net/touslesmotstaille.htm"
    PAGE_URL_TEMPLATE = (
        "https://www.listesdemots.net/touslesmotstaillepage{page_number}.htm"
    )
    FILENAME_TEMPLATE = "touslesmotstaillepage{page_number}.htm"

    LAST_PAGE_NUMBER = 1549  # inclusive, per upstream site ,then 501 to x

    def __init__(self, output_dir: Path, http_client: HttpClient | None = None) -> None:
        self._output_dir = output_dir
        self._http_client = http_client or HttpClient()

    def execute(self) -> None:
        """Download the first page, then every paged page, into ``output_dir``."""
        self._output_dir.mkdir(parents=True, exist_ok=True)

        logger.info("Scraping first page to %s", self._output_dir)
        content = self._http_client.get(self.FIRST_PAGE_URL)
        self._save_page(1, content)

        # Handle first page as url differs from usual
        content = self._http_client.get(self.FIRST_PAGE_URL)
        self._save_page(1, content)

        # Loop from second page
        for page_number in range(2, self.LAST_PAGE_NUMBER + 1):
            url = self.PAGE_URL_TEMPLATE.format(page_number=page_number)
            logger.info("Scraping %s", url)
            content = self._http_client.get(url)
            self._save_page(page_number, content)
            # Be polite: random pause between requests.
            time.sleep(random.random())

    def _save_page(self, page_number: int, content: bytes) -> None:
        path = self._output_dir / self.FILENAME_TEMPLATE.format(page_number=page_number)
        try:
            path.write_bytes(content)
        except OSError as exc:
            raise ScrapeError(f"Cannot write {path}: {exc}") from exc
