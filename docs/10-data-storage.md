# Data & Storage

> داده‌ها و ذخیره‌سازی

## Stores

- Settings: DataStore (proto or preferences) with migration tests.
- History/glossary: Room (SQLite) with SQLCipher evaluated; if encryption adds risk/size, rely on app-private + backup exclusion + biometric gate, decision recorded in ADR.
- Cache: LRU disk cache keyed by Rust cache_key, cap 100 MB default, user-clearable.
- Packs: app-private files with manifest + version dirs.

## Schemas

HistoryItem(id, createdAt, direction, imageRef?, originalText, translatedText, favorite, ocrVersion, modelVersion). GlossaryEntry(id, source, target, direction, caseSensitive, createdAt). Image retention in history is a separate opt-in toggle (default: text only, no image).

## Backup & transfer

No cloud backup of history/glossary by default. Manual export/import glossary (JSON) and history text (JSON) via file picker; import validates schema and size caps.
