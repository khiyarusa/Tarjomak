# Tarjomak — ترجمک

**Offline screenshot translator for Android.** Take a screenshot with English text, tap the friendly suggestion bubble, read Persian on the same image — fully on-device, no account, no server, no per-use cost. Persian RTL is primary; Russian and English are complete first-class locales.

## Highlights (2.0.0)
- Calm Home with one primary screenshot action, optional text/paste tools and manual crop/batch.
- Opt-in screenshot suggestions: DND/focus-aware bubble with timer, swipe dismiss, Pause today, Never.
- Result reader: overlay cards, slider, hold-to-peek, stacked/side-by-side text with synced highlight, find, copy/share/print, OCR edit/retranslate/undo, save to history.
- History (opt-in) with day grouping, filters, favorites, export, storage meter, prune and undo; personal glossary with search/filter, per-pair terms, conflict resolution, import/export.
- Searchable grouped settings, offline Help guides, privacy center, high-contrast/reduced-motion/light mode, optional haptics off by default.
- OCR: bundled Latin ML Kit ready; preprocessing/confidence policy; Persian/Cyrillic image OCR honestly gated; text/clipboard path works.
- Translation: offline phrase-table demo engine for en↔fa with placeholder/glossary/pivot pipeline and pack verify/install/rollback plumbing; optional online providers BYOK with Android Keystore storage.
- Rust core + Kotlin/Jetpack Compose lively UI. Main offline build declares **no INTERNET permission**, no analytics/ads/trackers.

## Honest status
2.0.0 is complete through stages 70–79 (see `PROGRESS.md`). Real MPL-2.0 Bergamot weights are **not bundled/committed**; offline translation currently uses the deterministic phrase-table demo engine and pack infrastructure is ready for signed packs. Physical-device checks (weak-phone macrobenchmarks/battery, TalkBack device pass, human adequacy corpus review, physical store screenshots) remain explicit release-lab gates documented in `PROGRESS.md` and `docs/release-notes-2.0.0.md`.

## Docs
Start with `docs/00-product-vision.md`, then `docs/01-requirements.md`, `docs/release-notes-2.0.0.md`, and `AGENTS.md`. Architecture/ADR notes for v2: `docs/203-v2-simplification-adr.md`, `docs/204-design-system-v2.md`, `docs/209-lightness-battery-v2.md`, `docs/210-accessibility-localization-v2.md`, `docs/211-ci-device-matrix-v2.md`.

Languages: Persian (primary, RTL), Russian, English.
