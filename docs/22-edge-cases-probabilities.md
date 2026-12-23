# Edge Cases & Probabilities Matrix

> همه احتمال‌ها و حالت‌های لبه‌ای که باید فکرش را کرده باشیم.

| # | Case | Behavior |
|---|---|---|
| 1 | Screenshot of banking app | Works offline; history off default; FLAG_SECURE setting; no log of text |
| 2 | Screenshot while Tarjomak foreground | No bubble (own app), result still available manually |
| 3 | Our exported translated image saved | Classifier excludes own exports; no suggestion loop |
| 4 | Burst of 10 screenshots | Debounce, one bubble for latest, queue others in history-inbox |
| 5 | Partial photo access | Explain suggestion needs full access; share/import unaffected |
| 6 | Overlay permission revoked mid-use | Fallback notification; health screen shows fix |
| 7 | OEM kills service | Health check detects, guidance for autostart/battery, restart on app open |
| 8 | Huge image (8K) / tiny image | Bounds decode, caps, upscale small text region crop suggestion |
| 9 | Rotated / EXIF / HDR / transparent PNG | Normalize rotation; composite transparent on light+dark, pick better OCR |
| 10 | No text / only Persian text in en→fa | Friendly empty state, direction switch suggestion |
| 11 | Mixed fa+en+numbers+URLs | Placeholder protection, bidi-safe rendering, glossary |
| 12 | Code screenshot | Preserve code tokens, monospace block detail, warn MT may distort code |
| 13 | Model pack missing/corrupt/old | OCR+copy still work; repair/import UI; rollback |
| 14 | Storage full | Cache eviction first, clear error with fix action |
| 15 | Process death during translate | Job state restored, resume or clean restart, no duplicate bubble |
| 16 | Call/fullscreen video when screenshot taken | Delay/suppress bubble per setting, notification fallback |
| 17 | Dark mode, tiny fonts, low contrast | Corpus covers; confidence marks; crop/zoom tips |
| 18 | RTL/LTR mirroring bugs | Visual QA fa/ru/en, animation mid-frames |
| 19 | Clipboard contains password-like text | Translate only on explicit tap; never store in history by default |
| 20 | User dismisses bubble repeatedly | Frequency cap, pause today, never nag; settings to disable |
| 21 | fa→ru pivot quality | Labeled two-step, original prominent, glossary both legs |
| 22 | Russian plural/grammar in UI | Quantity strings, human-reviewed ru strings |
| 23 | Device without Play services | Bundled OCR, no INTERNET, direct APK works |
| 24 | Android version differences 8–16 | Permission matrix tests, MediaStore behavior per API level |
