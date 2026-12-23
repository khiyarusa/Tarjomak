# Product Vision

> چشم‌انداز محصول: ترجمه اسکرین‌شات، آفلاین، خصوصی و سریع

## Promise

Tarjomak (ترجمک) turns any screenshot containing English text into readable Persian **on the phone itself**. The user takes a screenshot in any app, a small friendly bubble suggests «ترجمه کنم؟», one tap opens the screenshot with Persian cards placed over the original English blocks. No account, no server, no per-use cost, and the main build declares **no INTERNET permission**.

The reverse direction (Persian screenshot → English) uses the same pipeline with the fa→en pack and is a first-class direction, not an afterthought.

## Who it is for

- Iranian users who meet English UI, game, shopping, banking, study and social screenshots every day.
- Users on weak or old phones, expensive mobile data, filtered/unreliable networks, or no Google Play services.
- Privacy-sensitive users: banking, chat, work and personal screenshots must never leave the device.
- Learners who want original + translation side by side, tappable blocks, copy and a personal glossary.

## Non-goals

- No cloud translation, no account, no ads, no analytics SDK, no crash-report upload.
- No claim of perfect translation: offline models are good for everyday text, weaker for idiom, poetry, legal/medical precision. The UI always keeps the original one tap away.
- No accessibility-service screen scraping in v1 (policy and trust risk). Screenshot detection uses MediaStore observation with explicit permission, plus share/import paths that need no broad permission.
- No iOS in v1; architecture keeps the Rust core portable.

## Success criteria

| Metric | Target |
|---|---|
| Screenshot → suggestion bubble | ≤ 1.5 s after image appears in MediaStore (p50, mid phone) |
| Tap bubble → translated overlay (typical UI screenshot, ≤ 40 blocks) | ≤ 4 s p50, ≤ 8 s p95 on 3 GB RAM device |
| Cold start to usable home | ≤ 1.2 s p50 |
| APK (arm64, without translation packs) | ≤ 45 MB |
| en→fa pack | ≈ 21 MB class (Bergamot tiny), verified at build time |
| Network calls in main flavor | 0; manifest has no INTERNET permission |
| Crash-free sessions (local, opt-in counters only) | ≥ 99.5% in internal testing |
| Beginner first success | install → sample screenshot translated in ≤ 2 minutes without help |

## Product principles

1. **Offline is the feature**, not a fallback.
2. **Original always visible**: translation never destroys evidence; hold to peek, slider to compare.
3. **One tap from screenshot**: suggestion, not interruption; dismiss is permanent-respecting.
4. **Honest quality**: confidence hints, glossary fixes, editable OCR text.
5. **Alive but calm UI**: spring motion, color, haptics; never noisy, never blocking.
6. **Weak-phone first**: budgets are release gates, not aspirations.
