# Architecture

```
scrabble-android/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/
│   └── libs.versions.toml
│
│
│── core/                                           # kotlin("jvm") — zero Android deps
│   ├── build.gradle.kts                            # plugins { kotlin("jvm") } + coroutines only
│   └── src/
│       ├── main/kotlin/scrabble/
│       │   ├── repository/
│       │   │   └── ScrabbleWordRepository.kt       # interface + SearchType + OrderByType enums
│       │   ├── service/
│       │   ├── service/
│       │   │   ├── TrainingDrawService.kt           # generateTrainingDraws(tileNumbers, random), checkAnswer(draw, word)
│       │   │   └── SearchWordsService.kt            # findByDraw() — repository query + WITH_CHARS anagram filtering
│       │   ├── model/
│       │   │   ├── TrainingDraw.kt                  # data class(draw: List<String>, availableWords: List<String>) — words never hidden
│       │   │   └── CheckedDrawAnswer.kt             # data class(draw, result, missing: List<String>) — for reveal/score
│       │   ├── config/
│       │   │   └── DailyTrainingDrawConfig.kt       # static daily draw content: tileNumbers [3..7] — not user data
│       │   └── utils/
│       │       └── WordUtils.kt                     # isExactAnagramOfDraw (exact tiles)
│
│
└── app/                                             # Android application module
    ├── build.gradle.kts                             # depends on :core; Compose, Hilt, KSP, DataStore
    └── src/
        ├── main/
        │   ├── kotlin/scrabble/
        │   │   │
        │   │   ├── ScrabbleApp.kt                   # @HiltAndroidApp — DI bootstrap
        │   │   ├── MainActivity.kt                  # single Activity, edge-to-edge, hosts NavHost
        │   │   │
        │   │   ├── navigation/
        │   │   │   ├── NavGraph.kt                  # NavHost + all composable() destinations
        │   │   │   ├── Screen.kt                    # sealed class of typed route strings
        │   │   │   └── NavExtensions.kt             # navigateSingleTop, popBackStack helpers
        │   │   │
        │   │   ├── ui/
        │   │   │   ├── theme/
        │   │   │   │   ├── Theme.kt                 # MaterialTheme wrapper, light/dark schemes
        │   │   │   │   ├── Color.kt                 # palette tokens
        │   │   │   │   ├── Type.kt                  # TextStyle scale
        │   │   │   │   └── Shape.kt                 # corner radius tokens
        │   │   │   └── component/                   # shared Composables across features
        │   │   │       ├── ErrorBanner.kt
        │   │   │       ├── LoadingIndicator.kt
        │   │   │       └── BottomNavBar.kt
        │   │   │
        │   │   ├── feature/
        │   │   │   │
        │   │   │   ├── home/
        │   │   │   │   ├── ui/
        │   │   │   │   │   ├── HomeScreen.kt
        │   │   │   │   │   └── component/
        │   │   │   │   │       ├── SearchBar.kt
        │   │   │   │   │       └── WordCheckResult.kt
        │   │   │   │   ├── viewmodel/
        │   │   │   │   │   └── HomeViewModel.kt
        │   │   │   │   └── state/
        │   │   │   │       └── HomeUiState.kt
        │   │   │   ├── training/                    # draw generation + answer checking
        │   │   │   │   ├── ui/
        │   │   │   │   │   ├── TrainingDrawScreen.kt      # stateless Composable
        │   │   │   │   │   ├── DailyDrawScreen.kt         # stateless Composable
        │   │   │   │   │   └── component/
        │   │   │   │   │       ├── DrawTiles.kt           # letter tile row
        │   │   │   │   │       ├── AnswerInput.kt         # text field + submit button
        │   │   │   │   │       ├── SolutionList.kt        # revealed word list (hidden/shown)
        │   │   │   │   │       └── ScoreDisplay.kt        # found / total counter
        │   │   │   │   ├── viewmodel/
        │   │   │   │   │   ├── TrainingDrawViewModel.kt   # calls TrainingDrawService; UI-state only (found words, revealed flags)
        │   │   │   │   │   └── DailyDrawViewModel.kt      # seed derived from current date; answers persisted per day
        │   │   │   │   ├── state/
        │   │   │   │   │   ├── TrainingDrawUiState.kt     # sealed: Idle | Loading | Ready | Error
        │   │   │   │   │   └── DailyDrawUiState.kt         # sealed: Loading | Ready | Error — no Idle, no config
        │   │   │   │   └── model/
        │   │   │   │       ├── TrainingDrawUiModel.kt     # display strings, no core types leaked
        │   │   │   │       └── DailyDrawUiModel.kt
        │   │   │   │
        │   │   │   └── words/                       # dictionary lookup + search
        │   │   │       ├── ui/
        │   │   │       │   ├── WordSearchScreen.kt         # stateless Composable
        │   │   │       │   └── component/
        │   │   │       │       ├── SearchResultItem.kt    # one word row
        │   │   │       │       └── SearchFilterBar.kt     # SearchType + OrderBy pickers
        │   │   │       ├── viewmodel/
        │   │   │       │   └── SearchViewModel.kt         # calls SearchWordsService (query + filtering in core)
        │   │   │       ├── state/
        │   │   │       │   └── SearchUiState.kt           # sealed: Idle | Loading | Results | Empty | Error
        │   │   │       └── model/
        │   │   │           └── SearchResultUiModel.kt     # word string + display metadata
        │   │   │
        │   │   ├── data/
        │   │   │   ├── db/
        │   │   │   │   ├── DictionaryDatabase.kt          # copies asset scrabble_words.db if missing/empty, opens read-only SQLiteDatabase
        │   │   │   │   └── ScrabbleWordDao.kt             # raw SQL queries
        │   │   │   ├── repository/
        │   │   │   │   └── ScrabbleWordRepositoryImpl.kt  # implements core port, dispatches to Dao
        │   │   │   └── datastore/
        │   │   │       └── DailyTrainingProgressStore.kt # DataStore: found answers keyed by date, cleared on rollover
        │   │   │
        │   │   └── di/
        │   │       ├── RepositoryModule.kt                # @Binds ScrabbleWordRepository → Impl
        │   │       └── ServiceModule.kt                   # @Provides TrainingDrawService (needs repo)
        │   │
        │   ├── assets/
        │   │   └── scrabble_words.db                      # pre-built read-only SQLite word corpus
        │   │
        │   ├── res/
        │   │   ├── values/
        │   │   │   ├── strings.xml
        │   │   │   └── themes.xml
        │   │   └── drawable/
        │   │       └── ic_launcher_foreground.xml
        │   │
        │   └── AndroidManifest.xml
        │
        ├── test/kotlin/scrabble/                          # JVM tests — no emulator
        │   ├── feature/
        │   │   ├── training/viewmodel/
        │   │   │   ├── TrainingDrawViewModelTest.kt       # fake TrainingDrawService, coroutine test
        │   │   │   └── DailyDrawViewModelTest.kt          # fixed date via fake clock + fake progress store
        │   │   └── words/viewmodel/
        │   │       ├── WordCheckViewModelTest.kt          # fake repository
        │   │       └── SearchViewModelTest.kt             # fake SearchWordsService
        │   └── data/repository/
        │       └── ScrabbleWordRepositoryImplTest.kt      # fake DAO, mapping assertion
        │
        └── androidTest/kotlin/scrabble/                   # instrumented — emulator/device
            ├── data/db/
            │   └── ScrabbleWordDaoTest.kt                 # in-memory Room DB, real SQL assertions (rank 0-based)
            └── EndToEndTest.kt                            # Hilt test rule + Compose UI assertions
```

### `core/` tests

```
core/src/test/kotlin/scrabble/
├── service/
│   ├── TrainingDrawServiceTest.kt       # fixed seed → deterministic draw assertion (pins Random sequence)
│   └── SearchWordsServiceTest.kt        # WITH_CHARS filtering, other modes pass-through
└── utils/
    └── WordUtilsTest.kt                 # isFormableFromDraw + isExactAnagramOfDraw edge cases
```

---

## What each file contains and why

### Placement rule (why a service vs. the ViewModel)

The dividing line is **not** testability — a ViewModel is a plain JVM-testable class too. The rule is:

> Logic lives in `:core` when it is **shared by more than one screen** or encodes an **invariant that must hold regardless of UI** (e.g. daily draw determinism). Everything else — input validation, UI state, found-word tracking, reveal flags — lives in the ViewModel.

Applying the rule:

| Logic | Placement | Reason |
|---|---|---|
| Draw generation loop + seed handling | `TrainingDrawService` (core) | Consumed by both `TrainingDrawViewModel` and `DailyDrawViewModel`; deterministic-seed contract is a domain invariant |
| Answer checking | `TrainingDrawService` (core) | Same two consumers; validity rules (dictionary + constructible from draw) are UI-independent |
| Search + anagram filtering | `SearchWordsService` (core) | What counts as a match is a business rule, same nature as the generation rules |
| Word hiding / reveal | ViewModel | Pure presentation: the domain model always carries real words; the VM holds `revealed` flags |
| Duplicate-answer rejection, counters | ViewModel | Per-screen session state |


### `core/`

**`ScrabbleWordRepository.kt`** — The interface plus its parameter types. `SearchType` and `OrderByType` live here because they are part of the port contract, not Android-specific. The DAO receives them as arguments and translates them to SQL — the core module never touches SQL.

**`TrainingDrawService.kt`** — Owns the generation loop and answer checking. Injected with the repository port and a `Random` instance (see randomness section below).

**`SearchWordsService.kt`** — `findByDraw(draw, searchType, orderBy)`. Calls the repository, then applies `WordUtils.isExactAnagramOfDraw` **only for `WITH_CHARS`** (words using exactly the draw tiles — same letters, same counts). For `START_WITH`/`END_WITH`/`MIDDLE_IN` the draw is a substring of every result, so the basecode's blanket filter was dead code for those modes. Placing this in core (rather than absorbing it into `SearchViewModel` "because it is thin") keeps the layering rule consistent.

**`TrainingDraw.kt` / `CheckedDrawAnswer.kt`** — The two domain models. No `ScrabbleWord` wrapper — the repository already returns `String`, which is the correct type for a dictionary lookup.

**`DailyTrainingDrawConfig.kt`** — Static definition of the daily draw *content*: `tileNumbers = [3, 4, 5, 6, 7]` (five draws, increasing difficulty, one draw per tile count) and `dailySeed(date) = year * 10000 + month * 100 + day`. . User answers are **not** configuration and live in the app's progress store (see below).

**`WordUtils.kt`** — One pure function. `isExactAnagramOfDraw(draw, word): Boolean` — true if `word` uses exactly the tiles of `draw` (same letters, same counts); used for `WITH_CHARS` search and for training answers (a training answer must be an exact anagram of the draw). 

**Randomness — no custom PRNG.** Kotlin does: `kotlin.random.Random(seed)` is stdlib, seedable, and returns a deterministic sequence for a given seed. `Random(seed).nextInt(count)` avoid a `mulberry32` + `getRandomRank`, and if tile shuffling is ever needed, `List.shuffled(random)` a `fisherYates` algorithm implementation. All randomness flows through an injected `Random`.

- Custom training: `Random.Default` (or time-seeded) — nondeterministic is fine.
- Daily draw: one `Random(dailySeed)` instance for the whole five-draw batch (draw selection and tile shuffling consume the same sequence in fixed order), so all users get the same draws for a date.

One caveat: Kotlin does not formally guarantee that a seed produces the same sequence *across future stdlib versions*. Accepted here — the app pins a single stdlib version at build time and `TrainingDrawServiceTest` asserts against a fixed seed, so any behavioral change is caught at CI. Porting mulberry32 to buy a frozen algorithm would introduce untested custom crypto-style code for a guarantee this app does not need.

---

### `app/data/`

**`DictionaryDatabase.kt`** — `@Singleton` wrapper around Android's `SQLiteDatabase` (`OPEN_READONLY`). Copies `scrabble_words.db` from `assets/` into the app's database directory when missing or empty, and reuses the existing file across subsequent launches and rebuilds.

**`ScrabbleWordDao.kt`** — `@Singleton` DAO querying `ods_9_words` (French) and `naspa_6_words` (English) via `DictionaryDatabase.readableDatabase` using raw SQL with `CAST(? AS INTEGER)` for integer bind parameters.

**`ScrabbleWordRepositoryImpl.kt`** — Thin adapter. Translates `SearchType`/`OrderByType` to SQL `GLOB` patterns and `ORDER BY` clauses. Calls the DAO on `Dispatchers.IO` via `withContext`. No logic — only translation.

**Daily progress — DataStore, keyed by date.** The daily seed is still a pure function of the date (`year * 10000 + month * 100 + day`), recomputed on each load — caching it would only add a stale-state risk (midnight rollover, timezone). Found answers are now **persisted per day** (design.md §2.4): `DailyTrainingProgressStore` (app `data/datastore/`, DataStore Preferences) stores one record: the date plus the found-word list per draw index. Rules:

- Read on daily screen load: if the stored date is today, the found words are restored; if it is another date (first launch of the day or rollover), the record is overwritten with today and empty lists — yesterday's answers are gone, as they belong to yesterday's draws.
- Every valid answer and every Reset Answers writes the record synchronously with the ViewModel state.
- Only found words are persisted; reveal flags and transient input are session state and are not stored.
- Custom training progress is still not persisted — persistence is scoped to the daily feature because its draws are reproducible by seed; custom draws are not.

---

### `app/feature/home/`

The Home screen (design.md §2.1) is the entry point that embeds the word-check mechanism. `HomeViewModel` calls `ScrabbleWordRepository.existsWord` directly.

**`HomeViewModel.kt`** — Owns the check-word flow and enforces every behaviour requirement of design.md §2.1:

- Check submission — called on Check button press and on the keyboard Done/Search action.
- Input trimming — leading and trailing whitespace is stripped before validation; an input that is empty after trimming triggers no repository call and leaves the result untouched.
- Duplicate-request suppression — while a validation is in flight, further submissions are ignored.
- Result invalidation — changing the input clears the previous result; clearing the input removes it.

**`HomeUiState.kt`** — Holds the check-bar state: input text, `Checking` / `Valid` / `Invalid` outcome, and `enabled` flag for the Check button (disabled while the input is empty after trimming or a check is running). The loading state drives the validation indicator required by design.md.

**`ui/component/`** — `SearchBar.kt` is the check-word input (placeholder "Enter a word...", clear action); `WordCheckResult.kt` renders the ✓ Valid / ✗ Invalid box below the input. `HomeScreen.kt` is the stateless Composable wiring these to the ViewModel state and the navigation rows (dictionary search, daily training, custom training).

### `app/feature/training/viewmodel/`

**`TrainingDrawViewModel.kt`** — Calls `TrainingDrawService.generateTrainingDraws()`. Maps `TrainingDraw` to `TrainingDrawUiModel`, masks `availableWords` in the UI state (`revealed = false` per draw), tracks found words and rejects duplicate answers. On Reveal Solutions it flips the flag on the already-loaded words — no re-query needed.

**`DailyDrawViewModel.kt`** — Computes today's seed from the date (injected clock, testable), calls `TrainingDrawService.generateTrainingDraws(DailyTrainingDrawConfig.tileNumbers, Random(todaySeed))`, and restores the day's found answers from `DailyTrainingProgressStore`. On a date change the store record is rolled over to the new day with empty answers. Exposes `resetAnswers()` (Reset Answers button): clears the found words of all five draws in state and in the store — the draws themselves are untouched. No Idle state and no configuration: generation is automatic on load; Error offers retry (reload).

---

### `app/feature/words/viewmodel/`

**`SearchViewModel.kt`** — Calls `SearchWordsService.findByDraw()` and maps results to the UI model. The anagram rule itself stays in core (see placement rule); the ViewModel only owns search form state and result display.

---

### `app/di/`

**`ServiceModule.kt`** — Both services take constructor arguments (`ScrabbleWordRepository` for `SearchWordsService`; repository + `Random` factory for `TrainingDrawService`). Hilt cannot auto-discover them without a `@Provides` or `@Binds` because they are defined in `:core`, which has no Hilt dependency. This module provides them explicitly.


---

## Dependency graph

```
:core       →  nothing (kotlin stdlib + coroutines only)
:app        →  :core
                 Hilt, Compose, DataStore, Navigation
```

## Package convention (replaces module enforcement between features)

```
# words package must not import training package and vice versa
scrabble.feature.training.**  ←✗→  scrabble.feature.words.**

# both may import freely
scrabble.feature.*            → scrabble.data.**
scrabble.feature.*            → (types from :core transitively)
```