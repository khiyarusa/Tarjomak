# Translation Engine

> موتور ترجمه آفلاین و مدل‌ها

## Decision

**Bergamot Translator** (Mozilla, MPL-2.0) with int8-quantized Marian student models:
- `en-fa` (≈20.6 MB class, tiny architecture)
- `fa-en` (≈21.9 MB class, tiny architecture)

Each pack = model + lexical shortlist + SentencePiece vocab, SHA-256 pinned in `models/manifest.json`, attribution shipped in-app and in `NOTICE.md`. Exact byte sizes/hashes are recorded at integration time from Mozilla records; docs must never hard-code unverified sizes as promises.

Rejected as primary: ML Kit Translate (models download from Google at runtime, cannot be bundled in APK, adds INTERNET + usage-logging transport — breaks strict offline/privacy). It may exist only as a clearly-labeled optional flavor if the owner later approves. Cloud APIs are out of scope.

## Pack management

- Packs can be: bundled in APK assets (full build), installed from a user-picked file (offline transfer), or delivered as Play asset packs in a store flavor.
- Install = copy to app-private storage → verify SHA-256 → atomic activate → keep previous version for rollback.
- Settings shows pack version, size, direction, delete/repair actions.
- No pack → translation UI explains exactly what is missing and offers import; OCR/copy still work.

## Translation pipeline

1. Sentence segmentation per group (abbreviations, decimals, URLs protected first).
2. Placeholder protection: URLs, emails, phone, numbers+units, codes, @handles, #tags, emoji sequences, `{vars}`, `%s`.
3. Glossary forced terms.
4. Bergamot translate with beam settings tuned per device tier; length cap and repetition guard.
5. Restore placeholders; Persian post-normalization (ZWNJ, punctuation spacing, digit policy setting: keep Latin digits / convert to Persian digits).
6. Quality heuristics: empty output, source-copy output, script-ratio check → mark block “needs review”, keep original prominent.

## Honest quality framing

In-app copy: «ترجمه آفلاین برای متن‌های روزمره خوبه؛ برای متن حساس، متن اصلی رو هم چک کن.» Evaluation: FLORES-style sample + 200 everyday UI/chat sentences reviewed by a Persian speaker; report chrF/BLEU only as regression signals, human adequacy score is the gate (≥ 4/5 median on everyday set).

## Licensing

Bergamot + models MPL-2.0: keep license texts, attribution, and source-availability notes in repo and app. App code license decided by owner before public release; model files are never committed to git (manifest + fetch script for developers, packs built in CI artifacts).
