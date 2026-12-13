# Fast File & Log Search Engine

A lightweight Java command-line search tool for indexing and querying text and log files with exact matching, prefix lookup via a Trie, per-file frequency ranking, and extension filtering.

## Features

- **Recursive File Scanning (`FileScanner`):** Traverses directories using `Files.walk`, filters regular files, normalizes tokens to lowercase, and records each hit as a `TokenHit(word, filePath, lineNumber)` while skipping unreadable files with a warning.
- **Extension Filtering (`--ext`):** Restricts scanning to specific comma-separated file extensions (such as `log` or `log,txt`), case-insensitively.
- **Exact & Prefix Search (`InvertedIndex` + `Trie`):** Uses a `HashMap` inverted index for exact word lookups and a character `Trie` for prefix queries (`--mode exact|prefix`).
- **File-Frequency Ranking:** Aggregates matches per file path and sorts matching files in descending order of hit count using a `LinkedHashMap`.
- **Timing Metrics:** Reports token count, index build duration, and query execution time in milliseconds.

## Current Limitations & Future Improvements :- 
- Single-token queries: Currently searches single normalized words/prefixes rather than multi-word phrases or boolean (AND/OR) expressions.

- In-memory index: Builds the index fresh on each CLI invocation rather than persisting or incrementally updating it on disk.

- Basic CLI flag parsing: Expects --dir and --query values and limits line output to the first 25 hits.

## Project Structure

```text
fast-file-search/
├── src/
│   └── com/
│       └── search/
│           ├── FileScanner.java
│           ├── Trie.java
│           ├── InvertedIndex.java
│           └── SearchCli.java
├── sample_logs/
├── .gitattributes
└── README.md

