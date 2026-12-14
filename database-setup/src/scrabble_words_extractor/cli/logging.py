import logging
import sys


def configure_logging(
    log_level: int | str, log_format: str, log_file: str | None = None
) -> logging.Logger:
    """Configure logging to stdout and, optionally, to a file.

    Returns:
        Configured logger instance.
    """
    if isinstance(log_level, str):
        log_level = getattr(logging, log_level.upper(), logging.INFO)

    logger = logging.getLogger("scrabble_words_extractor")
    logger.setLevel(log_level)
    logger.handlers.clear()

    formatter = logging.Formatter(log_format)

    if log_file is not None:
        file_handler = logging.FileHandler(log_file, mode="w")
        file_handler.setLevel(log_level)
        file_handler.setFormatter(formatter)
        logger.addHandler(file_handler)

    stream_handler = logging.StreamHandler(sys.stdout)
    stream_handler.setLevel(log_level)
    stream_handler.setFormatter(formatter)
    logger.addHandler(stream_handler)

    return logger
