# Beta review — local crash/ANR and UX audit (stage 36)

No telemetry or crash upload exists by design; this review is a manual code/test audit recorded in-repo.

## Fixed blockers/high issues
- **Bounds/memory (crash):** bounds-first decode, 12k edge / 64 MP source caps, power-of-two sampling to tier OCR edge, OOM guard, `ImageBoundsPolicyTest`.
- **Main-thread I/O (ANR):** image decode/OCR/export/history/glossary/pack work off main via `Dispatchers.IO`; undo/cache operations bounded.
- **Offline privacy regression:** ML Kit transitive `INTERNET`/`ACCESS_NETWORK_STATE` stripped with `tools:node="remove"` and merged-manifest CI audit.
- **Process-death race:** job journal restore no longer overwrites incoming share intents; journal expires after 24 h and is cleared on success/failure.
- **Suggestion abuse:** frequency cap (20 s), own-app foreground suppression, quiet hours, pause today, notification fallback.

## UX polish
- Creator corner added only at the very end of About in small discreet text: “Amin · Telegram @mozrd” / «اَمین · تلگرام @mozrd».
- Result bottom sheet, text-list mode and TalkBack descriptions keep original + translation available.

## Open medium/low
- Physical-device macrobenchmark and battery numbers require device lab (tracked in `BetaReview.issues` as open medium; not claimed measured).
