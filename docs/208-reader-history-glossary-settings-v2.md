# Result reader, history, glossary and settings catalog (stage 75)

## Result reader / overlay
- Overlay keeps pinch/drag zoom/pan, tap block sheet, hold-to-peek original, detents/haptics, undo edit history, per-block retranslate and low-confidence edit.
- Reader adds persisted text size (`SettingsStore.resultFontScale`, 85–125–100% cycle) and persisted layout toggle **Stacked / Side by side** with synced highlight of the selected block in both language columns; find-in-result filters blocks; selection is enabled for copy.
- Result sheet: copy original/translation, save to history, edit OCR/retranslate, share text, share translated PNG, and **Print** via Android `PrintManager` text-PDF adapter (`ResultPrintAdapter`, paginated A4, RTL-aware).
- Honest failure labels remain for export/edit failures; overlay drag/zoom resets safely rather than corrupting saved state.

## History
- Day grouping (Today / Yesterday / date), search, favorites chip, direction chips (all / EN→FA / FA→EN).
- Export JSON via storage access framework; prune entries older than 30 days with confirm; storage meter from actual history file size; single-delete undo restores favorite flag; delete-all confirm; opt-in and biometric lock unchanged.
- Store tests cover direction filter, undo restore, export/import round trip, prune and size reporting.

## Glossary
- Search + direction filters (All / Any / EN→FA / FA→EN), active count, per-entry "Applied automatically" indicator, direction selection in editor.
- Explicit conflict resolution dialog compares existing vs new (`existing → target`, `new → target`) with **Keep existing** or **Replace with new**; store `replaceConflict` covered by test; import/export unchanged.

## Settings catalog / help / privacy
- DS2 `SettingsV2Screen` groups sections (Languages, Accessibility, Screenshot suggestions, Storage & packs, Privacy & history, Translation, Advanced, About) with live search across section titles and descriptions, no-results message, reset-to-defaults above About.
- Offline Help screen with searchable guides (suggestions, packs, glossary, privacy) in fa/ru/en; Privacy center opens dashboard; appearance options; About ends with the single small creator credit (About text only).
- Legacy monolithic Settings composable removed to avoid duplicate About/credit copy.
- Visual snapshots extended with settings search, active history and active glossary (21 screens → 252 SVG artifacts fa/ru/en × light/dark × 1.0/1.3x).
