# Database setup

Extract french Scrabble words from website `www.listesdemots.net` as a .csv ( hence the "sw-extractor" naming for cli ) to then populate the SQLite database used by Android application.

## Usage

Install deps
```sh
uv sync
``` 

## 1. Extract HTML content
```sh
sw-extractor scrape --output-path output/htm
``` 

## 2. Parse HTML content and output it as a CSV
```sh
sw-extractor parse --input-path output/htm --output-path output/csv/fr_words.csv
```

## 3. Convert to SQLite database

1. Download na scrabble dict available at : `https://github.com/zeisler/scrabble/blob/master/db/dictionary.csv`
2. Add "word" header to match the transformation done for french words
3. Create empty sqlite database 
```sh
sqlite3 scrabble_words.db

# then .quit
```

4. Populate it with english  and french words
```sh
sw-extractor build-sqlite \
    --fr-csv-path output/csv/fr_words.csv \
    --en-csv-path output/csv/en_words.csv \
    --sqlite-path scrabble_words.db
```

4. Verify content 
```sh
# List tables
sqlite3 scrabble_words.db ".tables"

# Count words
sqlite3 scrabble_words.db "SELECT 'fr' as lang, COUNT(*) as ct FROM ods_9_words union all SELECT 'en' as lang, COUNT(*) as ct FROM naspa_6_words ;"

# Check a few words
sqlite3 scrabble_words.db "SELECT * FROM ods_9_words LIMIT 10 ;"

sqlite3 scrabble_words.db "SELECT * FROM naspa_6_words LIMIT 10 ;"
```