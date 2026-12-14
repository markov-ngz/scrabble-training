"""
Generate Scrabble tiles used by Jetpack application.
"""

from pathlib import Path
from xml.etree.ElementTree import Element, SubElement, ElementTree, indent

OUTPUT_DIRECTORY = "../scrabble-training/app/src/main/res/layout/"

TILE_VALUES = {
    "A": 1,
    "B": 3,
    "C": 3,
    "D": 2,
    "E": 1,
    "F": 4,
    "G": 2,
    "H": 4,
    "I": 1,
    "J": 8,
    "K": 10,
    "L": 1,
    "M": 2,
    "N": 1,
    "O": 1,
    "P": 3,
    "Q": 8,
    "R": 1,
    "S": 1,
    "T": 1,
    "U": 1,
    "V": 4,
    "W": 10,
    "X": 10,
    "Y": 10,
    "Z": 10,
}

TILE_WIDTH = "36dp"
TILE_HEIGHT = "36dp"
TILE_ELEVATION = "2dp"
LETTER_SIZE = "22sp"
SCORE_SIZE = "8sp"
SCORE_MARGIN_END = "3dp"
SCORE_MARGIN_BOTTOM = "1dp"


def generate_tile_files(output_directory: Path) -> None:
    """Generate individual Android XML layouts for all defined tiles."""

    output_directory.mkdir(parents=True, exist_ok=True)

    for letter, score in TILE_VALUES.items():
        tile_layout = create_tile_layout(letter, score)

        tree = ElementTree(tile_layout)
        indent(tree, space="\t", level=0)
        tree.write(
            output_directory / f"tile_{letter.lower()}.xml",
            encoding="utf-8",
            xml_declaration=True,
        )


def create_tile_layout(letter: str, score: int) -> Element:
    """Create an Android XML layout for a Scrabble letter tile."""

    root = Element(
        "FrameLayout",
        {
            "xmlns:android": "http://schemas.android.com/apk/res/android",
            "android:layout_width": TILE_WIDTH,
            "android:layout_height": TILE_HEIGHT,
            "android:background": "@drawable/scrabble_tile_background",
            "android:elevation": TILE_ELEVATION,
            "android:contentDescription": f"Letter {letter}, {score} points",
        },
    )

    SubElement(
        root,
        "TextView",
        {
            "android:layout_width": "match_parent",
            "android:layout_height": "match_parent",
            "android:gravity": "center",
            "android:text": letter,
            "android:textColor": "@color/scrabble_text_primary",
            "android:textSize": LETTER_SIZE,
            "android:textStyle": "",
        },
    )

    SubElement(
        root,
        "TextView",
        {
            "android:layout_width": "wrap_content",
            "android:layout_height": "wrap_content",
            "android:layout_gravity": "bottom|end",
            "android:layout_marginEnd": SCORE_MARGIN_END,
            "android:layout_marginBottom": SCORE_MARGIN_BOTTOM,
            "android:text": str(score),
            "android:textColor": "@color/scrabble_text_secondary",
            "android:textSize": SCORE_SIZE,
            "android:textStyle": "bold",
        },
    )

    return root


if __name__ == "__main__":
    generate_tile_files(Path(OUTPUT_DIRECTORY))
