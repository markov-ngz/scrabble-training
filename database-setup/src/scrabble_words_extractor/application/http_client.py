"""Minimal HTTP client with retry handling."""

import logging
import random
import time

import requests

from scrabble_words_extractor.application.exceptions import ScrapeError

logger = logging.getLogger(__name__)


class HttpClient:
    """Fetch URLs with basic retry and backoff."""

    def __init__(
        self,
        timeout: float = 30.0,
        max_retries: int = 3,
        session: requests.Session | None = None,
    ) -> None:
        self._timeout = timeout
        self._max_retries = max_retries
        self._session = session or requests.Session()

    def get(self, url: str) -> bytes:
        """GET a URL and return its raw content.

        Retries on network/server errors with random backoff,
        then raises :class:`ScrapeError`.
        """
        last_error: Exception | None = None
        for attempt in range(1, self._max_retries + 1):
            try:
                response = self._session.get(url, timeout=self._timeout)
                response.raise_for_status()
                return response.content
            except requests.RequestException as exc:
                last_error = exc
                logger.warning(
                    "GET %s failed (attempt %d/%d): %s",
                    url,
                    attempt,
                    self._max_retries,
                    exc,
                )
                time.sleep(random.random())
        raise ScrapeError(f"Failed to fetch {url}: {last_error}") from last_error
