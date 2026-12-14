"""Command objects linking the CLI to the application layer."""

import argparse
from abc import ABC
from pathlib import Path

from scrabble_words_extractor.cli.exceptions import CLIError
from scrabble_words_extractor.cli.parser import CLIParser


class Command(ABC):
    """Base class for CLI commands."""

    @staticmethod
    def from_params(params: argparse.Namespace) -> "Command":

        command: Command | None = None

        if params.command == CLIParser.SCRAPE_COMMAND:
            command: Command = ScrapeCommand(output_path=params.output_path)

        elif params.command == CLIParser.PARSE_COMMAND:
            command = ParseCommand(
                input_path=params.input_path,
                output_path=params.output_path,
            )

        elif params.command == CLIParser.SQLITE_COMMAND:
            command = BuildSqliteCommand(
                fr_csv_path=params.fr_csv_path,
                en_csv_path=params.en_csv_path,
                sqlite_path=params.sqlite_path,
            )

        else:
            raise CLIError(
                f"Unknown command '{params.command}'. "
                "Run 'sw-extractor --help' to view the available commands."
            )
        command.validate()
        return command

    def validate(self) -> None:
        """Apply constraints the arg parser can't express.

        Should always be called before :meth:`execute`.
        """

    def execute(self) -> None:
        raise NotImplementedError("`execute` called on abstract `Command`")


class ScrapeCommand(Command):
    """Download listesdemots.net HTM pages into a directory."""

    def __init__(self, output_path: str) -> None:
        self.output_path = output_path

    def validate(self) -> None:
        if not self.output_path:
            raise CLIError("'--output-path' is required for the scrape command")

    def execute(self) -> None:
        from scrabble_words_extractor.application.scrape_use_case import ScrapeUseCase

        ScrapeUseCase(output_dir=Path(self.output_path)).execute()


class ParseCommand(Command):
    """Parse scraped HTM files and export a words CSV."""

    def __init__(self, input_path: str, output_path: str) -> None:
        self.input_path = input_path
        self.output_path = output_path

    def validate(self) -> None:
        if not self.input_path or not self.output_path:
            raise CLIError(
                "'--input-path' and '--output-path' are required for the parse command"
            )

    def execute(self) -> None:
        from scrabble_words_extractor.application.parse_use_case import ParseHtmlUseCase

        ParseHtmlUseCase(
            input_dir=Path(self.input_path),
            output_dir=Path(self.output_path),
        ).execute()


class BuildSqliteCommand(Command):
    """Build an SQLite database from a words CSV."""

    def __init__(self, fr_csv_path: str, en_csv_path: str, sqlite_path: str) -> None:
        self.fr_csv_path = fr_csv_path
        self.en_csv_path = en_csv_path
        self.sqlite_path = sqlite_path

    def validate(self) -> None:
        if not self.fr_csv_path or not self.en_csv_path or not self.sqlite_path:
            raise CLIError(
                "'--fr-csv-path' and '--en-csv-path' and '--sqlite-path' are required for the build-sqlite command"
            )

    def execute(self) -> None:
        from scrabble_words_extractor.application.sqlite_use_case import (
            BuildSqliteUseCase,
        )

        BuildSqliteUseCase(
            fr_csv_path=Path(self.fr_csv_path),
            en_csv_path=Path(self.en_csv_path),
            sqlite_path=Path(self.sqlite_path),
        ).execute()
