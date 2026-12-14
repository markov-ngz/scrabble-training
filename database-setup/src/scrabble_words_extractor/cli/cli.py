"""Entry point and orchestration for the ``sw-extractor`` CLI."""

import logging
import sys

from scrabble_words_extractor.cli.commands import Command
from scrabble_words_extractor.cli.exceptions import CLIError
from scrabble_words_extractor.cli.logging import configure_logging
from scrabble_words_extractor.cli.parser import CLIParser

logger = logging.getLogger(__name__)


class ScrabbleWordsExtractorCLI:
    """Parse CLI arguments, configure logging, and run the requested command."""

    @staticmethod
    def execute(args: list[str] | None = None) -> None:
        if args is None:
            args = sys.argv[1:]

        if not args:
            CLIParser.build_parser().print_help()
            return

        try:
            params = CLIParser.parse(args)

            configure_logging(
                log_level=params.log_level,
                log_format=params.log_format,
                log_file=params.log_file,
            )

            command = Command.from_params(params)
            command.execute()

        except CLIError:
            logger.exception(
                "%s",
            )
            sys.exit(1)
        except Exception:
            logger.exception("Unexpected error: %s")
            sys.exit(2)


def main() -> None:
    ScrabbleWordsExtractorCLI.execute()


if __name__ == "__main__":
    main()
