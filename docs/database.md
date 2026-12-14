# Database

The application ships a pre-built read-only SQLite database at `scrabble-training/app/src/main/assets/scrabble_words.db`, opened at runtime by `DictionaryDatabase` (`SQLiteDatabase.OPEN_READONLY`).

## Tables

The database contains two tables with identical schemas:

- `ods_9_words`: French dictionary (ODS 9)
- `naspa_6_words`: English dictionary (NASPA 6)

Schema:

```sql
id INTEGER PRIMARY KEY,
word TEXT NOT NULL UNIQUE,
size_rank INTEGER NOT NULL
```

## Datasources

- **French (`ods_9_words`)**: Scraped from `www.listesdemots.net`.
- **English (`naspa_6_words`)**: Sourced from `https://github.com/zeisler/scrabble/blob/master/db/dictionary.csv`.

## Generation (`database-setup`)

The SQLite file is generated using the `sw-extractor` Python CLI in `database-setup/` (managed with `uv`):

1. Scrapes French word lists.
2. Parses HTML into CSV.
3. Populates `ods_9_words` and `naspa_6_words` in `scrabble_words.db`.

See [database-setup/README.md](../database-setup/README.md) for full setup and verification commands.
