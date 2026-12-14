"""Application-wide exceptions."""


class ApplicationError(Exception):
    """Base class for application errors."""


class ScrapeError(ApplicationError):
    """Raised when fetching or saving a page fails."""


class ParseError(ApplicationError):
    """Raised when reading or parsing an HTM page fails."""
