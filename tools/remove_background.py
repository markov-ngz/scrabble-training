"""
Remove a specific color from a background from a given image

Needs Pillow library to be installed.
"""

from pathlib import Path
from typing import TypeAlias

from PIL import Image


RGBColor: TypeAlias = tuple[int, int, int]


def main() -> None:
    process_images(
        path=Path("./input"),
        background=(247, 246, 240),
        tolerance=1,
        output_dir=Path("./output"),
    )


def process_images(
    path: Path,
    background: RGBColor,
    tolerance: float,
    output_dir: Path,
) -> list[Path]:
    images = list_images(path)
    output_dir.mkdir(parents=True, exist_ok=True)

    outputs = []

    for image_path in images:
        image = remove_background(
            image=image_path,
            background=background,
            tolerance=tolerance,
        )

        output_path = output_dir / f"{image_path.stem}.png"
        image.save(output_path, format="PNG")
        outputs.append(output_path)

    return outputs


def list_images(path: Path) -> list[Path]:
    extensions = {".png", ".jpg", ".jpeg", ".webp", ".bmp"}

    if path.is_file():
        if path.suffix.lower() not in extensions:
            raise ValueError(f"Unsupported image format: {path}")
        return [path]

    if path.is_dir():
        return sorted(
            file
            for file in path.iterdir()
            if file.is_file() and file.suffix.lower() in extensions
        )

    raise FileNotFoundError(path)


def remove_background(
    image: Image.Image,
    background: RGBColor,
    tolerance: float,
) -> Image.Image:
    img = Image.open(image).convert("RGBA")

    pixels = img.load()

    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = pixels[x, y]

            distance = (
                (r - background[0]) ** 2
                + (g - background[1]) ** 2
                + (b - background[2]) ** 2
            ) ** 0.5

            if distance <= tolerance:
                pixels[x, y] = (r, g, b, 0)

    return img


if __name__ == "__main__":
    main()
