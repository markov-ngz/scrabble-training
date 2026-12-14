"""Argument parsing for the ``sw-extractor`` CLI."""

import argparse
import logging

LOG_FORMAT = "%(asctime)s - %(name)s - %(levelname)s - %(message)s"


class CLIParser:
    """Build the argparse parser and convert raw args into options."""

    SCRAPE_COMMAND = "scrape"
    PARSE_COMMAND = "parse"
    SQLITE_COMMAND = "build-sqlite"

    @staticmethod
    def build_parser() -> argparse.ArgumentParser:
        parser = argparse.ArgumentParser(
            prog="sw-extractor",
            description="Extract Scrabble words from www.listesdemots.net into a CSV.",
        )
        parser.add_argument(
            "--log-level",
            default="INFO",
            type=str.upper,
            choices=["DEBUG", "INFO", "WARNING", "ERROR", "CRITICAL"],
            help="Logging level (default: INFO).",
        )
        parser.add_argument(
            "--log-format",
            default=LOG_FORMAT,
            help="Logging format string.",
        )
        parser.add_argument(
            "--log-file",
            default=None,
            help="Optional log file path; logs also go to stdout.",
        )

        subparsers = parser.add_subparsers(dest="command", required=True)

        scrape_parser = subparsers.add_parser(
            CLIParser.SCRAPE_COMMAND,
            help="Download HTM pages from listesdemots.net.",
        )
        scrape_parser.add_argument(
            "--output-path",
            type=str,
            required=True,
            help="Directory where HTM files are saved.",
        )

        parse_parser = subparsers.add_parser(
            CLIParser.PARSE_COMMAND,
            help="Parse scraped HTM files and export a words CSV.",
        )
        parse_parser.add_argument(
            "--input-path",
            type=str,
            required=True,
            help="Directory containing the scraped .htm files.",
        )
        parse_parser.add_argument(
            "--output-path",
            type=str,
            required=True,
            help="Directory where the words CSV is written.",
        )

        sqlite_parser = subparsers.add_parser(
            CLIParser.SQLITE_COMMAND,
            help="Build an SQLite database from the words CSV.",
        )
        sqlite_parser.add_argument(
            "--fr-csv-path",
            type=str,
            required=True,
            help="Path to the french words CSV.",
        )

        sqlite_parser.add_argument(
            "--en-csv-path",
            type=str,
            required=True,
            help="Path to the english words CSV.",
        )
        sqlite_parser.add_argument(
            "--sqlite-path",
            type=str,
            required=True,
            help="Path to the SQLite database to create.",
        )

        return parser

    @staticmethod
    def parse(args: list[str]) -> argparse.Namespace:
        """Parse ``args`` and normalize logging fields to configured values."""
        params = CLIParser.build_parser().parse_args(args)
        params.log_level = getattr(logging, params.log_level, logging.INFO)
        return params
