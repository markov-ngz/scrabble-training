# Scrabble Training

Take your Scrabble skills to the next level!

With this android application, train your vocabulary in French and English with daily challenges, custom letter draws and word search tools.

**Features:**
- Daily challenges with increasing difficulty.
- Custom training draws to sharpen your skills.
- Instantly check whether a word is valid.
- Discover words from letters, patterns or combinations.

Fully offline, with French and English dictionaries included.

If you enjoy the project, consider giving it a star !

**Table of contents**
- [UI components](#ui-components)
  - [English](#english)
  - [French](#french)
- [Repository structure](#repository-structure)
  - [Documentation](#documentation)
  - [Applicative](#applicative)
- [Install guide](#install-guide)
- [Notes](#notes)

## UI components

### English

<p align="center">
<img src="docs/assets/screenshots_en.png" width="80%" style="border-radius: 15px" alt="Home en screen">
</p>

### French

<p align="center">
<img src="docs/assets/screenshots_fr.png" width="80%" style="border-radius: 15px" alt="Home fr screen">
</p>

## Repository structure

**Documentation**

|Content | Path |
|---|---|
| Architecture | [docs/architecture.md](./docs/architecture.md) |
| Design ( wireframe, application behavior ) | [docs/design.md](./docs/design.md) |
| Database structure | [docs/database.md](./docs/database.md)|

**Applicative**

|Content | Path |
|---|---|
| Android application | [./scrabble-training](./scrabble-training/) |
| Database setup | [./database-setup/](./database-setup/) |
| Tool removing an image's background|[`tools/remove_background.py`](./tools/remove_background.py) |
| Tool generating the Scrabble tiles | [`tools/scrabble_tile_generator.py`](./tools/scrabble_tile_generator.py) |


## Install guide

1. Setup database by following procedure at [`database-setup`](./database-setup/)
2. Build application 
```sh
cd scrabble-training
./gradlew assembleDebug
```

Packaged application should be available at : `app/build/outputs/apk/debug/`
```sh
ls app/build/outputs/apk/debug/
app-debug.apk  output-metadata.json
```

3. Install on your phone<br>
Connect your phone and add the `.apk` file to a folder available.
Then install it.
