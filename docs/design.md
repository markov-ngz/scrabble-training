# Design Guide

## 1. General Design Guidelines

### Visual identity

- Style: Clean, minimal, playful and functional.
- Theme: Modern minimalist interface with Scrabble-inspired visual elements.
- Inspiration: Traditional Scrabble letter tiles and board-game aesthetics.
- Primary focus: Word input, letter draws and word discovery.
- Navigation: Persistent bottom navigation bar providing direct access to all four main sections.

### Color palette and visual direction

The application should use a light and neutral visual foundation, complemented by green accents inspired by traditional Scrabble aesthetics.

Green should reinforce the application's identity without dominating the interface or competing with its content.

The preferred direction is a combination of classic Scrabble elements and modern minimalism.

#### Color palette

| Element | Color | Hexadecimal |
|---|---|---|
| Main background | Warm off-white | #F7F6F0 |
| Secondary background | Light sage | #E8EFE7 |
| Primary color | Deep forest green | #315C45 |
| Secondary color | Muted green | #78977D |
| Letter tile background | Warm ivory | #F3E6C8 |
| Letter tile border | Soft brown | #D5C29C |
| Primary text | Dark charcoal | #292D2A |
| Secondary text | Grey | #777C78 |

#### Color usage guidelines

- Use warm off-white as the default background for all main screens.
- Use deep forest green for primary buttons, selected navigation items and important interactive elements.
- Use light sage for secondary containers, cards and highlighted sections.
- Avoid using saturated or dark green as the main background color.
- Avoid using white text on light green backgrounds.
- Maintain sufficient contrast between text, backgrounds and interactive components.
- Use semantic colors consistently for success, errors and warnings.

#### Letter tile design

Letter tiles are a central visual component and should retain the recognizable appearance of traditional Scrabble tiles.

Each tile should have:

- A warm ivory background.
- A subtle border in a light brown tone.
- Slightly rounded corners.
- A dark charcoal uppercase letter.
- A small letter-point indicator in the bottom-right corner, where applicable.
- A subtle shadow to create a physical tile appearance.

Letter tiles should remain visually distinct from their surrounding containers.

For Training and Daily Training screens, draws should be displayed inside clearly separated sections using neutral or light sage backgrounds.

The tiles themselves should remain the primary visual focus.

#### General visual principles

- Prioritize readability and visual hierarchy over decorative elements.
- Keep backgrounds light and avoid excessive use of saturated colors.
- Use green consistently as an accent color rather than applying it indiscriminately.
- Maintain consistent component styling across all four screens.
- Use subtle borders, rounded corners and shadows to distinguish interactive elements.
- Ensure that the letter draws remain visually prominent without making the interface feel crowded.

The final palette and component styling should be validated through visual testing across the four main screens before implementation is finalized.

### General UI rules

- Use consistent spacing and component sizes.
- Use Scrabble-inspired letter tiles for displaying draws.
- Use color sparingly to highlight important information.
- All screens must support loading, empty and error states where applicable.
- Use Material 3 components where appropriate.
- All interactive components must provide visual feedback.
- Support different screen sizes.
- Display a persistent bottom navigation bar on all four main screens.
- Divide the bottom navigation bar into four equal-width sections.
- Each navigation item must display an icon and a label.
- Use temporary emoji icons during prototyping. Replace them with PNG-style icons for the final implementation.
- The selected navigation item must have a distinct visual state.
- Use the defined application color palette consistently across all screens.
- Maintain sufficient contrast between text, backgrounds and interactive components.
- Letter tiles must use a consistent visual style throughout the application.

### Common components

| Component | Description |
|---|---|
| TopAppBar | Screen title and back navigation where applicable |
| BottomNavigationBar | Persistent navigation between the four main screens |
| NavigationItem | Icon and label representing a main application section |
| PrimaryButton | Main screen action |
| SecondaryButton | Secondary action |
| SearchTextField | Word or search criteria input |
| LetterTiles | Displays letters as Scrabble tiles |
| LoadingIndicator | Indicates ongoing operations |
| ErrorBanner | Displays operation errors |
| EmptyState | Displays when no results are available |
| ResultCounter | Displays the number of results or found words |

---

# 2. Wireframes

## 2.1 Home Screen

### Purpose

The Home screen is the main entry point.

It allows users to:
- Check whether a word exists in the dictionary.

### Wireframe

```text
+----------------------------------+
|                                  |
|           S C R A B B L E        |
|            T R A I N I N G       |
|                                  |
|     Language:  [FR] [EN]         |
|                                  |
|   +----------------------------+ |
|   |                            | |
|   |                            | |
|   | +----------------------+   | |
|   |  | Enter a word...   [X]|  | |
|   |  +----------------------+  | |
|   |                            | |
|   |  +----------------------+  | |
|   |  |     CHECK WORD       |  | |
|   |  +----------------------+  | |
|   |                            | |
|   |  ✓ Valid word              | |
|   |   (or ✗ Invalid word)      | |
|   +----------------------------+ |
|                                  |
|                                  |
|                                  |
|                                  |
|                                  |
|----------------------------------|
|  🏠      🔍       📅       🏋️   |
| Home   Search   Daily    Training|
|                 Training         |
+----------------------------------+
```

### Layout requirements

- Center the check-word card horizontally on the screen.
- The app title uses one word per line, centered: SCRABBLE above TRAINING, with a large display style.
- The card contains only the input and the check button; no additional title or helper sentence inside the card.
- The active dictionary version (`"Scrabble Version: ODS9 (FR)"` for French, `"Scrabble Version: NASPA6 (EN)"` for English) is displayed as a secondary text below the card.
- The language preference selector is displayed below the check-word card: two button-styled options (French, English), with the selected option visually distinct (filled primary button) and kept selected.

### Language preference requirements

- The user can select the display language between French and English from the Home screen.
- The language selector options look like buttons; the selected option stays visually selected (filled primary style, the other outlined).
- The language preference is persistent: it survives app restarts and process death.
- The preference applies to all displayed text on all screens and the bottom navigation bar: screen titles, buttons, placeholders, validation and error messages, search mode and ordering labels, draw labels, counters, and the daily challenge date.
- The preference also selects the active dictionary across all features (word check, word search, custom training, and daily challenge): French uses `ODS9 (FR)` (`ods_9_words`) and English uses `NASPA6 (EN)` (`naspa_6_words`).
- The main application title (SCRABBLE TRAINING) is not translated.
- Changing the language immediately updates all visible text without requiring a restart.
- The default language is English when no preference has been stored.

### Behaviour requirements

- The Check button is disabled when the input is empty.
- Trim leading and trailing whitespace before validation. After trimming if there is not char left, nothing should happen.
- Avoid duplicate requests while validation is running.
- Display a loading indicator during validation.
- Display the validation result below the input.
- Changing the input invalidates the previous result.
- Pressing the keyboard's Done/Search action triggers validation.
- Clearing the input removes the previous result.
- The bottom navigation bar remains visible.
- Selecting a navigation item opens its corresponding main screen.
- The Home navigation item is selected by default.

## 2.2 Search Word Screen

### Purpose

Allows users to search the dictionary using different search modes and ordering criteria.

Available search modes:
- startsWith
- endsWith
- middleIn
- withChars

Available ordering:
- alphabetical
- size

Maximum results: 50.

### Wireframe

```text
+----------------------------------+
|              SEARCH WORDS         |
|                                  |
|  Search mode                     |
|  +----------------------------+  |
|  | Starts with             v  |  |
|  +----------------------------+  |
|                                  |
|  Search characters               |
|  +----------------------------+  |
|  | Enter letters...           |  |
|  +----------------------------+  |
|                                  |
|  Order results                   |
|  +----------------------------+  |
|  | Alphabetical             v |  |
|  +----------------------------+  |
|                                  |
|  +----------------------------+  |
|  |          SEARCH            |  |
|  +----------------------------+  |
|                                  |
|  [RESET]                         |
|                                  |
|  --------------------------------|
|                                  |
|  +------------------------------+|
|  |        HOW IT WORKS          ||
|  |                              ||
|  | Starts with: words starting  ||
|  |   with your letters.         ||
|  |   e.g. APP -> APPLE          ||
|  | Ends with: words ending with ||
|  |   your letters.              ||
|  |   e.g. LE -> APPLE            ||
|  | Middle in: words containing   ||
|  |   your letters.               ||
|  |   e.g. PPL -> APPLE            ||
|  | With chars: words formed with ||
|  |   your letters (anagram).     ||
|  |   e.g. AELPP -> APPLE         ||
|  |                              ||
|  | Only the first 50 results are ||
|  | shown.                        ||
|  +------------------------------+|
|                                  |
|----------------------------------|
|  🏠      🔍       📅       🏋️   |
| Home   Search   Daily    Training|
|                 Training         |
+----------------------------------+
```

After a search returns results, the guide card is replaced by the results list:

```text
|  RESULTS                         |
|                                  |
|  1. APPLE                        |
|  2. APPLICATION                  |
|  3. APPLY                        |
|  4. ...                          |
|                                  |
|  Showing 3 of 50 results         |
|                                  |
|----------------------------------|
|  🏠      🔍       📅       🏋️   |
| Home   Search   Daily    Training|
|                 Training         |
+----------------------------------+
```

### Layout requirements

### Behaviour requirements

- Default search mode: startsWith.
- Default ordering: alphabetical.
- Maximum results: 50.
- Search is executed only when the user presses Search.
- Search input must not be empty.
- Reset clears the search input and currently displayed results.
- Reset must NOT change the selected search mode or ordering.
- Changing search criteria does not automatically execute another search.
- Results are cleared when a new search starts.
- Display a loading indicator while searching.
- Display an informative message when no results are found.
- Handle database errors with an appropriate error message.
- The bottom navigation bar remains visible.
- The Search navigation item is selected.
- When no search has been run yet, the results area shows the "HOW IT WORKS" guide card: one line per search mode with a short sentence and an example, plus the notice "Only the first 50 results are shown.". - It is replaced by the results list once a search returns results.

### Search mode descriptions

| Mode | Description |
|---|---|
| startsWith | Finds words starting with the entered characters. |
| endsWith | Finds words ending with the entered characters. |
| middleIn | Finds words containing the entered characters. |
| withChars | Finds words that can be formed using the entered characters, subject to the application's anagram rules. |

### Sorting descriptions

| Order | Description |
|---|---|
| alphabetical | Sorts words alphabetically. |
| size | Sorts words by word length. |

For size ordering, use a consistent secondary alphabetical ordering when lengths are equal.

## 2.3 Training Draw Screen

### Purpose

Allows users to generate custom training draws and train their ability to find valid words.

Users can configure:
- The number of letters per draw.
- The number of draws to generate.

Maximum number of draws: 7.

### Wireframe

```text
+----------------------------------+
|              TRAINING            |
|                                  |
|  Number of tiles                 |
|          [-]  [ 7 ]  [+]         |
|                                  |
|  Number of draws                 |
|          [-]  [ 3 ]  [+]         |
|                                  |
|  +----------------------------+  |
|  |      GENERATE DRAWS        |  |
|  +----------------------------+  |
|                                  |
|  --------------------------------|
|                                  |
|  +----------------------------+  |
|  | DRAW 1                     |  |
|  |   [A] [R] [T] [E] [S] [N] [O]|
|  |                            |  |
|  |  Enter a word...       [X]  |  |
|  |  [SUBMIT]                  |  |
|  |                            |  |
|  |  Submitted words:          |  |
|  |  RATE                      |  |
|  |  TENS                      |  |
|  |                            |  |
|  |  Found words: 2 / 10        |  |
|  |                            |  |
|  |  [REVEAL SOLUTIONS]        |  |
|  +----------------------------+  |
|                                  |
|  --------------------------------|
|                                  |
|  +----------------------------+  |
|  | DRAW 2                     |  |
|  |   [P] [L] [A] [N] [E] [T] [S]|
|  |                            |  |
|  |  Enter a word...       [X]  |  |
|  |  [SUBMIT]                  |  |
|  |                            |  |
|  |  Found words: 0 / 8         |  |
|  |                            |  |
|  |  [REVEAL SOLUTIONS]        |  |
|  +----------------------------+  |
|                                  |
|  --------------------------------|
|                                  |
|  +----------------------------+  |
|  | DRAW 3                     |  |
|  |   [C] [A] [R] [D] [S] [E] [T]|
|  |                            |  |
|  |  Enter a word...       [X]  |  |
|  |  [SUBMIT]                  |  |
|  |                            |  |
|  |  Found words: 0 / 12        |  |
|  |                            |  |
|  |  [REVEAL SOLUTIONS]        |  |
|  +----------------------------+  |
|                                  |
|----------------------------------|
|  🏠      🔍       📅       🏋️   |
| Home   Search   Daily    Training|
|                 Training         |
+----------------------------------+
```

### Behaviour requirements

- Default number of tiles: 7.
- Default number of draws: 3.
- Maximum number of draws: 7.
- The number of tiles applies to every generated draw.
- Both values can be changed using increment/decrement controls or direct numeric input.
- Prevent values outside the supported limits.
- Generate creates the configured number of new draws.
- No Reset button is required.
- Each draw maintains its own answer input and found-word list.
- Users submit one word at a time.
- Prevent duplicate answers within the same draw.
- Reject words that are not valid dictionary entries.
- Reject words that cannot be constructed from the current draw.
- Clear the answer input after submission.
- Update the found-word counter after a valid answer.
- Display the words already found for a draw between the answer input and the found-word counter, so the user knows which words were already submitted.
- Each draw has its own Reveal Solutions button.
- Revealing solutions affects only the selected draw.
- Solutions are hidden by default.
- The bottom navigation bar remains visible.
- The Training navigation item is selected.
- Each draw is displayed inside a card with a visible boundary, so draws are clearly separated.
- Cards use a light background distinct from the screen background.


### UI states

| State | Display |
|---|---|
| Idle | Configuration available, no generated draws. |
| Loading | Generation progress indicator. |
| Ready | Generated draws displayed. |
| Answer submitted | Validation feedback, updated counter and found-word list. |
| Solutions revealed | Solutions displayed for the selected draw. |
| Error | Error banner with retry option. |

## 2.4 Daily Challenge Screen

### Purpose

Provides a predefined daily training session.

The draws are generated deterministically using a daily seed.

The daily training session consists of five draws with increasing difficulty: 3, 4, 5, 6 and 7 tiles.

Answers found by the user are attached to the current day: they persist across sessions for the same date, and are cleared when the date changes.

Users cannot manually generate the daily draws.

### Wireframe

```text
+----------------------------------+
|          DAILY CHALLENGE         |
|                                  |
|       +------------------------+ |
|       |  Sunday, 06 December   | |
|       |                        | |
|       |    [RESET ANSWERS]     | |
|       +------------------------+ |
|                                  |
|  --------------------------------|
|                                  |
|  DRAW 1                          |
|                                  |
|   [R] [T] [A]                    |
|                                  |
|  Enter a word...          [X]    |
|  [SUBMIT]                        |
|                                  |
|  Submitted words:               |
|  RATE                            |
|  TENS                            |
|                                  |
|  Found words: 2 / 10             |
|                                  |
|  [REVEAL SOLUTIONS]              |
|                                  |
|  --------------------------------|
|                                  |
|  DRAW 2                          |
|                                  |
|   [P] [L] [A] [N]                |
|                                  |
|  Enter a word...          [X]    |
|  [SUBMIT]                        |
|                                  |
|  Found words: 0 / 8              |
|                                  |
|  [REVEAL SOLUTIONS]              |
|                                  |
|  --------------------------------|
|                                  |
|  DRAW 3                          |
|                                  |
|   [A] [R] [T] [E] [S]            |
|                                  |
|  Enter a word...          [X]    |
|  [SUBMIT]                        |
|                                  |
|  Found words: 0 / 12             |
|                                  |
|  [REVEAL SOLUTIONS]              |
|                                  |
|  --------------------------------|
|                                  |
|  DRAW 4                          |
|                                  |
|   [P] [L] [A] [N] [E] [T]        |
|                                  |
|  Enter a word...          [X]    |
|  [SUBMIT]                        |
|                                  |
|  Found words: 0 / 9              |
|                                  |
|  [REVEAL SOLUTIONS]              |
|                                  |
|  --------------------------------|
|                                  |
|  DRAW 5                          |
|                                  |
|   [C] [A] [R] [D] [S] [E] [T]    |
|                                  |
|  Enter a word...          [X]    |
|  [SUBMIT]                        |
|                                  |
|  Found words: 0 / 14             |
|                                  |
|  [REVEAL SOLUTIONS]              |
|                                  |
|----------------------------------|
|  🏠      🔍       📅       🏋️   |
| Home   Search   Daily    Training|
|                 Training         |
+----------------------------------+
```

### Behaviour requirements

- Generate five daily draws with 3, 4, 5, 6 and 7 tiles respectively.
- Use a deterministic seed based on the current date.
- All users should receive the same daily draws for the same date and dictionary version.
- Automatically load the current day's draws.
- Do not provide a Generate button.
- Found answers are attached to the current date and selected language/dictionary: they survive app restarts and process death within the same day, and each dictionary keeps its own daily progress.
- If the date changes, the previous day's answers are cleared: the new day starts with empty answers.
- A Reset Answers button clears all found answers of the current day.
- Reset Answers does not change the daily draws themselves.
- Users submit one word at a time.
- Prevent duplicate answers within the same draw.
- Validate submitted words against the dictionary and current draw.
- Clear the answer input after submission.
- Update the found-word counter after a valid answer.
- Display the words already found for a draw between the answer input and the found-word counter, so the user knows which words were already submitted.
- Each draw has its own Reveal Solutions button.
- Revealing solutions affects only the selected draw.
- Solutions are hidden by default.
- The bottom navigation bar remains visible.
- The Daily Training navigation item is selected.

### UI states

| State | Display |
|---|---|
| Loading | Loading indicator while daily draws are prepared. |
| Ready | Five daily draws displayed with the persisted answers of the day. |
| Answer submitted | Validation feedback, updated counter and found-word list. |
| Answers reset | All found-word counters back to zero for the day. |
| Solutions revealed | Solutions displayed for the selected draw. |
| Error | Error message with retry option. |

---

# 3. Navigation

## Navigation structure

The application uses a persistent bottom navigation bar to provide direct access to its four main sections.

Users can switch between Home, Search, Daily Training and Training from any main screen without having to return to Home first.

```text
+------------------------------------------------+
|                                                |
|                   HOME                         |
|                                                |
+------------------------------------------------+
                       |
                       |
              BOTTOM NAVIGATION
                       |
        +--------------+--------------+
        |              |              |
        v              v              v
      HOME           SEARCH       DAILY CHALLENGE
        |              |              |
        |              |              |
        +--------------+--------------+
                       |
                       v
                    TRAINING
```

### Bottom navigation bar specification

The bottom navigation bar must be displayed persistently on all four main screens.

It must contain exactly four equally sized navigation items, arranged horizontally.

| Position | Section | Prototype icon | Final icon |
|---|---|---|---|
| 1 | Home | 🏠 | PNG home icon |
| 2 | Search | 🔍 | PNG search icon |
| 3 | Daily Training | 📅 | PNG calendar icon |
| 4 | Training | 🏋️ | PNG dumbbell icon |

### Navigation requirements

- All four navigation items must have equal width.
- Each item must display an icon above or alongside its text label.
- Icons must be centered within their respective navigation items.
- Use emojis initially to simplify prototyping and avoid creating assets prematurely.
- Replace emojis with PNG-style icons for the final implementation.
- Use a consistent icon style, size and visual weight across all four items.
- The active screen must have a visually distinct selected navigation item.
- Tapping a navigation item must navigate directly to its corresponding screen.
- Navigation must work from every main screen.
- The bottom navigation bar must remain visible during navigation between main screens.
- Switching between main screens should not require returning to Home.
- Preserve relevant screen state when switching between navigation destinations where appropriate.
- Account for system navigation insets and screen safe areas.

### Navigation destinations

| Navigation item | Destination | Navigation type |
|---|---|---|
| Home | Home Screen | Navigate |
| Search | Search Word Screen | Navigate |
| Daily Training | Daily Challenge Screen | Navigate |
| Training | Training Draw Screen | Navigate |

Use a single Activity with Jetpack Compose Navigation.

Use a Material 3 NavigationBar or an equivalent custom composable.

---

# 4. Screen and Visual Components

## Home

| Component | Interaction | Expected behaviour |
|---|---|---|
| App title | None | Displays Scrabble-inspired branding. |
| Search input | Text input | Accepts a word. |
| Clear button | Click | Clears input and result. |
| Check button | Click | Checks dictionary existence. |
| Validation result | Automatic | Displays valid/invalid status. |
| Language selector | Click | Selects and persists the display language (French or English). |
| Dictionary version | None | Displays the dictionary used for validation. |
| Bottom navigation | Click | Provides access to all four main screens. |

## Search Word

| Component | Interaction | Expected behaviour |
|---|---|---|
| Search mode selector | Click | Selects search mode. |
| Search input | Text input | Accepts search characters. |
| Order selector | Click | Selects alphabetical or size ordering. |
| Search button | Click | Executes search. |
| Reset button | Click | Clears input and displayed results, preserving search mode and ordering. |
| Results list | Scroll | Displays matching words. |
| Result counter | Automatic | Displays number of results. |
| Empty state | Automatic | Displays when no results exist. |
| Bottom navigation | Click | Provides access to all four main screens. |

## Daily Challenge

| Component | Interaction | Expected behaviour |
|---|---|---|
| Date display | None | Displays daily challenge date. |
| Letter tiles | None | Displays predefined letters. |
| Answer input | Text input | Accepts one proposed word. |
| Submit button | Click | Validates the answer. |
| Found words counter | Automatic | Updates found/total count. |
| Reveal Solutions button | Click | Reveals solutions for that draw only. |
| Bottom navigation | Click | Provides access to all four main screens. |

## Training Draw

| Component | Interaction | Expected behaviour |
|---|---|---|
| Tile count selector | +/- or numeric input | Changes number of tiles. |
| Draw count selector | +/- or numeric input | Changes number of draws, maximum 7. |
| Generate button | Click | Generates the configured number of draws. |
| Letter tiles | None | Displays generated letters. |
| Answer input | Text input | Accepts one proposed word. |
| Clear button | Click | Clears the current answer input. |
| Submit button | Click | Validates the answer. |
| Found words counter | Automatic | Updates found/total count. |
| Reveal Solutions button | Click | Reveals solutions for that draw only. |
| Bottom navigation | Click | Provides access to all four main screens. |

---

# 5. Acceptance Criteria

The frontend implementation is considered complete when:

1. All four screens are implemented.
2. All navigation paths work correctly.
3. A persistent bottom navigation bar is displayed on all four main screens.
4. The bottom navigation bar contains exactly four equally sized sections.
5. The navigation items are Home, Search, Daily Training and Training, in that order.
6. Each navigation item displays an icon and a text label.
7. Emoji icons are used during initial prototyping.
8. Emoji icons are replaced with consistent PNG-style icons for the final implementation.
9. The selected navigation item has a distinct visual state.
10. Users can navigate directly between all four main screens without returning to Home.
11. The Home screen provides integrated word validation.
12. Search filters and ordering work as specified.
13. Search results are limited to 50.
14. Search Reset clears the input and results without changing the selected search mode or ordering.
15. Custom training supports configurable tile and draw counts.
16. Custom training supports a maximum of seven draws.
17. Custom training has no Reset button.
18. Each training draw has its own answer input and submission action.
19. Each training draw has its own Reveal Solutions button.
20. Daily training generates five deterministic draws with 3, 4, 5, 6 and 7 tiles.
21. Daily training has no manual generation. Its Reset Answers button clears the day's found answers, and answers are cleared automatically when the date changes.
22. Daily answers persist across sessions within the same day.
23. Each daily draw has its own answer input, submission action and Reveal Solutions button.
24. Solutions are revealed independently for each draw.
25. All screens handle loading, empty and error states appropriately.
26. All screens follow the same design system.
27. UI interactions behave consistently with the specified requirements.
28. Navigation respects system insets and screen safe areas.
29. Relevant screen state is preserved when switching between main navigation destinations where appropriate.
30. All screens follow the defined color palette and visual identity.
31. Letter tiles use consistent Scrabble-inspired styling across both Training screens.
32. Text and interactive components maintain sufficient visual contrast.
33. The Home screen provides a persistent language preference selector offering French and English.
34. The selected language applies to all screens (titles, buttons, placeholders, messages, navigation labels), except the main SCRABBLE TRAINING title.
35. The language preference persists across app restarts and the selected option remains visually selected.