# Tarjomak v2 Mega Plan — stages 70-79

> Queued huge update. Do not start until stages 00-69 are verified complete
> (pushed commits + green CI + PROGRESS evidence). Then merge these docs to `main`
> and run stages 70-79 in order at High thinking. Building agent codes;
> Muse writes docs, gives orders, supervises.

## Non-negotiable rules (every stage)
- The building agent codes; Muse only writes documentation, gives orders, and supervises.
- Thinking level: **High** for the whole v2 run. Small steps, short reasoning per step, no silent multi-hour thinking.
- Heavy work runs on **GitHub Actions**, never as a long local build on app-01: full Android builds,
  Rust cross-compiles, native Bergamot/OCR builds, screenshot rendering, benchmark corpora, APK/AAB
  packaging, lint, and release artifact production all belong in CI. The local machine only edits,
  runs fast targeted checks, commits, and pushes.
- A stage is done **only** with: (1) a pushed implementation commit on `main`, (2) green CI on that
  exact commit, and (3) an evidence row in `PROGRESS.md` naming commit, CI run, tests, and artifacts.
  The agent's own claim, a local pass, or a screenshot alone never counts.
- Never disturb, delete, or rewrite history of stages 00-69 work. v2 builds on top of the verified
  00-69 result; if 00-69 evidence is incomplete, finish/verify that first and record the gap honestly.
- Persian is the primary language; Russian and English are complete first-class locales, not partial
  translations. Every new string ships in fa + ru + en in the same commit or the stage is not done.
- Creator credit is discreet: `Amin · Telegram @mozrd` at the very end of About only. Nowhere else:
  not on Home, not in onboarding, not in the overlay, not in notifications, not in store screenshots
  as a headline.
- No inflated numbers, no stub screens presented as finished, no fake quality claims. If a language,
  OCR script, or model pack is not measured, the UI says so plainly and the docs record it as such.
- Offline-first promise stays honest: core screenshot -> OCR -> translation works with airplane mode
  on for installed packs; online providers are optional, opt-in, BYOK where applicable, and clearly
  labelled before any text leaves the device.
- Privacy: screenshots and recognized text never leave the device except through an explicit,
  user-visible online translation action. No analytics SDKs, no ad SDKs, no silent uploads, no
  crash reporter that sends image or text content.
- Weak phones are the reference device, not the flagship: 2-3 GB RAM, slow eMMC, 720p, Android Go
  class hardware must stay smooth, cool, and battery-friendly (budgets in the mega plan).
- Every button, chip, toggle, card, and list row gets a deliberate micro-interaction (press, state
  change, success, error) that is lively but interruptible, respects reduced-motion, and never blocks
  input. Animation is communication, not decoration that delays the user.
- Spacious and uncluttered beats dense and clever: one primary action per screen, generous padding,
  advanced power hidden behind progressive disclosure until the moment it is needed.

## 1. Why v2 exists
Stages 00-69 build Tarjomak: a Persian-first (Russian + English complete) offline screenshot translator for Android — take a screenshot, get a polite suggestion, OCR on device, translate on device with installed packs, read/copy/share the result. v2 is the owner's mega update applied to every project: tidier, cleaner, lighter, optimized, stronger, more advanced, with a very lively UI, many active graphic animations, spacious uncluttered screens, and a beautiful professional finish. For Tarjomak that means the everyday screenshot flow must feel instant and delightful, OCR/translation quality must be measurably better in every offered language online and offline, and the app must stay light and battery-friendly on weak phones.

### Checklist
- [ ] Stages 00-69 build Tarjomak: a Persian-first (Russian + English complete) offline screenshot translator for Android — take a screenshot, get a polite suggestion, OCR on device, translate on device with installed packs, read/copy/share the result.
- [ ] v2 is the owner's mega update applied to every project: tidier, cleaner, lighter, optimized, stronger, more advanced, with a very lively UI, many active graphic animations, spacious uncluttered screens, and a beautiful professional finish.
- [ ] For Tarjomak that means the everyday screenshot flow must feel instant and delightful, OCR/translation quality must be measurably better in every offered language online and offline, and the app must stay light and battery-friendly on weak phones.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 2. Product principles
Persian first, ru/en equal. Offline-first and honest about it. One primary action per screen. Advanced power hidden until needed. Animation communicates state, never delays results. Privacy by architecture, not by promise. Weak phones are the reference device. No inflated numbers, no stubs as features, no jargon in UI. Creator credit discreet at the very end of About only: Amin · Telegram @mozrd.

### Checklist
- [ ] Persian first, ru/en equal.
- [ ] Offline-first and honest about it.
- [ ] One primary action per screen.
- [ ] Advanced power hidden until needed.
- [ ] Animation communicates state, never delays results.
- [ ] Privacy by architecture, not by promise.
- [ ] Weak phones are the reference device.
- [ ] No inflated numbers, no stubs as features, no jargon in UI.
- [ ] Creator credit discreet at the very end of About only: Amin · Telegram @mozrd.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 3. Scope of stages 70-79
70 truth audit/baseline/simplification; 71 design system 2.0 spacious+lively+animated; 72 home/onboarding/screenshot-suggestion UX; 73 OCR quality all scripts; 74 translation quality offline packs + online BYOK; 75 overlay/reader/history/glossary/settings; 76 lightness/battery/weak-phone performance; 77 accessibility + complete fa/ru/en RTL; 78 screenshot CI/device matrix/heavy GitHub Actions; 79 hardening/beginner acceptance/Release 2.0. Each stage file is the contract; this plan is the map.

### Checklist
- [ ] 70 truth audit/baseline/simplification.
- [ ] 71 design system 2.0 spacious+lively+animated.
- [ ] 72 home/onboarding/screenshot-suggestion UX.
- [ ] 73 OCR quality all scripts.
- [ ] 74 translation quality offline packs + online BYOK.
- [ ] 75 overlay/reader/history/glossary/settings.
- [ ] 76 lightness/battery/weak-phone performance.
- [ ] 77 accessibility + complete fa/ru/en RTL.
- [ ] 78 screenshot CI/device matrix/heavy GitHub Actions.
- [ ] 79 hardening/beginner acceptance/Release 2.0.
- [ ] Each stage file is the contract.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 4. Spacious lively animated UI (every button)
Spacing scale, 20-24dp screen padding, 48dp targets, 20-28dp radii, one primary action per screen, progressive disclosure. Motion tokens 80/150/250/400ms with spring presets; every button/chip/toggle/card/row has press, loading, success, and error micro-interactions; animated bottom-nav indicator, shared-axis screen transitions, bubble-to-sheet spring, OCR block reveal, translation per-block reveal, copy confirmation, pack progress, gentle empty-state loops paused off-screen/battery-saver. All interruptible, reduced-motion safe, 60fps on low-tier profile, nothing over 400ms on the screenshot-to-result path.

### Checklist
- [ ] Spacing scale, 20-24dp screen padding, 48dp targets, 20-28dp radii, one primary action per screen, progressive disclosure.
- [ ] Motion tokens 80/150/250/400ms with spring presets.
- [ ] every button/chip/toggle/card/row has press, loading, success, and error micro-interactions.
- [ ] animated bottom-nav indicator, shared-axis screen transitions, bubble-to-sheet spring, OCR block reveal, translation per-block reveal, copy confirmation, pack progress, gentle empty-state loops paused off-screen/battery-saver.
- [ ] All interruptible, reduced-motion safe, 60fps on low-tier profile, nothing over 400ms on the screenshot-to-result path.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 5. Screenshot suggestion UX
Cheapest reliable screenshot detection, debounce, ignore own/duplicate/excluded-app screenshots, respect DND/focus, small bubble/pill with gentle entrance + visible auto-dismiss + swipe-away + not-now/never-for-this-app, no sound/vibration by default, tap goes straight to OCR with screenshot visible and blocks highlighting progressively, cancel always available, honest failure states with next steps, crop-region re-OCR.

### Checklist
- [ ] Cheapest reliable screenshot detection, debounce, ignore own/duplicate/excluded-app screenshots, respect DND/focus, small bubble/pill with gentle entrance + visible auto-dismiss + swipe-away + not-now/never-for-this-app, no sound/vibration by default, tap goes straight to OCR with screenshot visible and blocks highlighting progressively, cancel always available, honest failure states with next steps, crop-region re-OCR.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 6. OCR quality, all languages
Per-script engine matrix (ML Kit, PP-OCR ONNX, Tesseract only where measured better), preprocessing, layout/reading-order for RTL+LTR columns/tables/chat, per-block script/language ID for mixed screenshots, fa specifics (ZWNJ, ي/ی, ك/ک, digits), ru specifics (ё, hyphenation), calibrated confidence with tap-to-correct, hand-checked corpus per script in CI with CER/WER gates, honest unsupported-script handling.

### Checklist
- [ ] Per-script engine matrix (ML Kit, PP-OCR ONNX, Tesseract only where measured better), preprocessing, layout/reading-order for RTL+LTR columns/tables/chat, per-block script/language ID for mixed screenshots, fa specifics (ZWNJ, ي/ی, ك/ک, digits), ru specifics (ё, hyphenation), calibrated confidence with tap-to-correct, hand-checked corpus per script in CI with CER/WER gates, honest unsupported-script handling.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 7. Translation quality, online and offline
Measured pair matrix with engine/size/licence per pair; atomic pack install/verify/rollback, resume/delta downloads; automatic source detection, per-block routing, labelled pivots; normalization, placeholder protection, segmentation, glossary, fa/ru/en post-editing; optional BYOK online providers with Keystore-backed keys, privacy/cost transparency, engine badge per result, offline fallback; evaluation harness in CI with regression thresholds; bounded cache; alternatives/dictionary view for short text.

### Checklist
- [ ] Measured pair matrix with engine/size/licence per pair.
- [ ] atomic pack install/verify/rollback, resume/delta downloads.
- [ ] automatic source detection, per-block routing, labelled pivots.
- [ ] normalization, placeholder protection, segmentation, glossary, fa/ru/en post-editing.
- [ ] optional BYOK online providers with Keystore-backed keys, privacy/cost transparency, engine badge per result, offline fallback.
- [ ] evaluation harness in CI with regression thresholds.
- [ ] alternatives/dictionary view for short text.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 8. fa/ru/en and RTL
100% string completeness in CI, plural/number/date formatting, full RTL mirroring with bidi-safe mixed text, per-block direction, Vazirmatn + matching Cyrillic/Latin type, plain-language terms (one word per concept), every screen screenshot-reviewed in each locale including large-font.

### Checklist
- [ ] 100% string completeness in CI, plural/number/date formatting, full RTL mirroring with bidi-safe mixed text, per-block direction, Vazirmatn + matching Cyrillic/Latin type, plain-language terms (one word per concept), every screen screenshot-reviewed in each locale including large-font.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 9. Accessibility
TalkBack labels/order/custom actions for the full suggest->translate->copy flow, large text 1.3-2.0x without clipping, reduced-motion/off animation modes preserving meaning, WCAG AA contrast + high-contrast theme, status never by colour alone, 48dp targets, no precision-drag-only actions, optional subtle haptics.

### Checklist
- [ ] TalkBack labels/order/custom actions for the full suggest->translate->copy flow, large text 1.3-2.0x without clipping, reduced-motion/off animation modes preserving meaning, WCAG AA contrast + high-contrast theme, status never by colour alone, 48dp targets, no precision-drag-only actions, optional subtle haptics.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 10. Performance budgets (weak phones)
Reference: 2-3GB RAM, 720p, slow storage. Budgets to measure at stage 70 and enforce by stage 76/78: cold start to interactive, screenshot->suggestion latency, suggestion->first OCR block, full OCR+translation for a typical chat screenshot, idle RAM, peak RAM during OCR, APK/AAB + installed size per ABI, watcher/bubble simulated-hour battery drain, frame jank in scripted navigation/overlay animation. Exact numbers are set from the stage-70 baseline report and then treated as gates; regressions fail CI.

### Checklist
- [ ] Reference: 2-3GB RAM, 720p, slow storage.
- [ ] Budgets to measure at stage 70 and enforce by stage 76/78: cold start to interactive, screenshot->suggestion latency, suggestion->first OCR block, full OCR+translation for a typical chat screenshot, idle RAM, peak RAM during OCR, APK/AAB + installed size per ABI, watcher/bubble simulated-hour battery drain, frame jank in scripted navigation/overlay animation.
- [ ] Exact numbers are set from the stage-70 baseline report and then treated as gates.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 11. Lightness and battery
Baseline profiles, lazy init, no models at launch, bounded image decode/bitmap reuse, cheapest watcher mechanism, no polling/wakelocks beyond the visible suggestion, per-ABI splits + shrinking, blur/glass auto-reduced on low tier, WorkManager only with constraints, zero network offline, Android Go/low-RAM mode still fully functional.

### Checklist
- [ ] Baseline profiles, lazy init, no models at launch, bounded image decode/bitmap reuse, cheapest watcher mechanism, no polling/wakelocks beyond the visible suggestion, per-ABI splits + shrinking, blur/glass auto-reduced on low tier, WorkManager only with constraints, zero network offline, Android Go/low-RAM mode still fully functional.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 12. Privacy and security
Screenshots/text stay on device except explicit labelled online actions; no analytics/ad SDKs; keys in Keystore-backed storage; pack signature/hash verification; manifest/permission audit each stage; privacy center with export/delete-all; honest data-safety declarations.

### Checklist
- [ ] Screenshots/text stay on device except explicit labelled online actions.
- [ ] keys in Keystore-backed storage.
- [ ] pack signature/hash verification.
- [ ] manifest/permission audit each stage.
- [ ] privacy center with export/delete-all.
- [ ] honest data-safety declarations.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 13. Heavy GitHub Actions
Full Android+Rust+native builds, screenshot rendering, OCR/translation corpora, device/API matrix, lint/static analysis, size/i18n/manifest gates, release artifacts — all on Actions with caching and path filters. app-01 edits, runs fast checks, commits, pushes. A stage is done only with pushed commit + green CI on that SHA + PROGRESS evidence.

### Checklist
- [ ] Full Android+Rust+native builds, screenshot rendering, OCR/translation corpora, device/API matrix, lint/static analysis, size/i18n/manifest gates, release artifacts — all on Actions with caching and path filters.
- [ ] app-01 edits, runs fast checks, commits, pushes.
- [ ] A stage is done only with pushed commit + green CI on that SHA + PROGRESS evidence.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 14. Screenshots and visual QA in CI
Every screen x fa/ru/en x light/dark x font scale plus overlay/bubble/result states as golden screenshots; diffs fail until reviewed; human visual-QA checklist per stage; store assets generated from real screenshots.

### Checklist
- [ ] Every screen x fa/ru/en x light/dark x font scale plus overlay/bubble/result states as golden screenshots.
- [ ] human visual-QA checklist per stage.
- [ ] store assets generated from real screenshots.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 15. Acceptance
Zero-knowledge beginner scenarios per locale (first screenshot translation in airplane mode, pack install, history, suggestion off) unaided within budget; full CI matrix green; budgets met or honestly waived with numbers; Release 2.0.0 from a green commit with artifacts/checksums and fa/ru/en notes; creator credit only at end of About, grep-verified.

### Checklist
- [ ] Zero-knowledge beginner scenarios per locale (first screenshot translation in airplane mode, pack install, history, suggestion off) unaided within budget.
- [ ] budgets met or honestly waived with numbers.
- [ ] Release 2.0.0 from a green commit with artifacts/checksums and fa/ru/en notes.
- [ ] creator credit only at end of About, grep-verified.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## 16. Risks
Over-animation delaying results or draining battery; crowding by incremental buttons; locale drift; silent push/CI failure (verify SHA + run); model licensing (never commit weights); weak-phone blindness; online-provider privacy/cost surprises; screenshot-detection false positives annoying users into disabling the core feature.

### Checklist
- [ ] Over-animation delaying results or draining battery.
- [ ] crowding by incremental buttons.
- [ ] silent push/CI failure (verify SHA + run).
- [ ] model licensing (never commit weights).
- [ ] online-provider privacy/cost surprises.
- [ ] screenshot-detection false positives annoying users into disabling the core feature.
- [ ] Verified in fa, ru, and en (screenshots attached as CI artifacts).
- [ ] Verified on the low-tier/weak-phone profile, not only a fast emulator.
- [ ] Numbers recorded against the stage-70 baseline; regressions explained or fixed.
- [ ] PROGRESS.md evidence updated only after pushed commit + green CI on that SHA.

## Stage map
- Stage 70: Truth audit, baseline and ruthless simplification — `docs/stages/stage-70.md`
- Stage 71: Design system 2.0 — spacious, lively, animated everywhere — `docs/stages/stage-71.md`
- Stage 72: Home, onboarding and the screenshot-suggestion experience — `docs/stages/stage-72.md`
- Stage 73: OCR quality for every script and language — `docs/stages/stage-73.md`
- Stage 74: Translation quality — offline packs and online providers — `docs/stages/stage-74.md`
- Stage 75: Overlay, reader, history, glossary and settings — power without clutter — `docs/stages/stage-75.md`
- Stage 76: Lightness, battery and weak-phone performance — `docs/stages/stage-76.md`
- Stage 77: Accessibility and complete fa/ru/en localization — `docs/stages/stage-77.md`
- Stage 78: Screenshot CI, device matrix and heavy GitHub Actions verification — `docs/stages/stage-78.md`
- Stage 79: Final hardening, beginner acceptance and Release 2.0 — `docs/stages/stage-79.md`

## Appendix 1 — Full screen catalog (all rebuilt on design system 2.0)

- 1. Home — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 2. Onboarding card 1 — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 3. Onboarding card 2 — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 4. Onboarding card 3 — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 5. Permission explanation sheet — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 6. Screenshot suggestion bubble — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 7. Suggestion expanded pill — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 8. OCR progress over screenshot — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 9. Result bottom sheet — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 10. Full-screen reader — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 11. Crop/region selector — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 12. Manual image import — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 13. Manual text input — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 14. Language pair picker — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 15. Source language picker — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 16. Target language picker — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 17. History list — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 18. History detail — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 19. Favourites — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 20. Glossary list — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 21. Glossary editor — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 22. Model packs list — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 23. Pack detail/download — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 24. Online providers list — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 25. Provider key entry — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 26. Settings root — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 27. Settings: Translation — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 28. Settings: Screenshot suggestion — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 29. Settings: Appearance — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 30. Settings: Languages — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 31. Settings: Storage and packs — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 32. Settings: Privacy — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 33. Settings: Accessibility — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 34. Help index — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 35. Help article — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 36. About — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 37. Privacy center — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 38. Error: no text found — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 39. Error: unsupported script — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 40. Error: missing pack — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 41. Error: low confidence — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 42. Empty history — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 43. Empty glossary — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 44. Search in history — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.
- 45. Search in settings — spacious layout, one primary action, animated states, fa/ru/en, light/dark/high-contrast, large-font safe.

## Appendix 2 — Full animation catalog (every button/control)

- Primary button press scale+ripple — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Secondary/tonal button press — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- FAB morph to progress — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Chip select spring — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Segmented control indicator slide — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Switch thumb spring + track colour — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Slider thumb grow on grab — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Bottom nav indicator + icon morph — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Screen shared-axis transition — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Bubble entrance spring — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Bubble auto-dismiss progress ring/bar — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Bubble -> result sheet shared element — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- OCR block highlight reveal stagger — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Scanning shimmer over image — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Translation per-block fade/slide reveal — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Copy confirmation check morph — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Share/save confirmation — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Delete swipe + undo snackbar slide — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Pack download progress + speed/ETA — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Pack install success morph — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Language picker selection — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Pair swap button rotate/flip — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- History item enter/exit — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Empty-state gentle loop (pausable) — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Error shake once, subtle — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Loading skeleton shimmer — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Pull-to-refresh where applicable — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Reader block sync highlight — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Crop handle drag feedback — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.
- Settings row expand/collapse — duration/easing/spring from motion tokens; reduced-motion fallback; battery-saver reduction.

## Appendix 3 — Edge-case catalog

- Screenshot is 64MP / extremely tall scrolling capture.
- Screenshot contains only an image, no text.
- Screenshot is mostly fa with embedded en UI labels.
- Screenshot is mostly ru with embedded en brand names.
- Mixed RTL+LTR lines with numbers and URLs.
- Very small font (chat timestamps).
- Low contrast text on photo background.
- Dark-mode screenshot translated in light-mode app.
- Screenshot taken while Tarjomak itself is foreground.
- Two screenshots taken within one second.
- Screenshot deleted before suggestion is tapped.
- Storage full during pack download.
- Pack download interrupted by network loss.
- Corrupt/truncated pack file import.
- User revokes overlay/media permission mid-flow.
- Battery saver enabled mid-OCR.
- Do Not Disturb / focus mode active.
- Excluded app screenshot.
- History at pruning limit.
- Glossary term conflicts with placeholder token.
- Online provider timeout / 429 / invalid key.
- Airplane mode toggled mid-translation.
- Process killed during OCR, relaunched from recents.
- Font scale changed while result sheet is open.
- Locale switched fa->ru->en without restart.
- TalkBack enabled during suggestion appearance.
- One-handed use, primary action reachable by thumb.
- Copy/share target app unavailable.
- Clipboard contains sensitive text (never auto-read without explicit action).
- Screenshot of a password/OTP screen (never suggest/store by default policy).

## Appendix 4 — Test/benchmark catalog (GitHub Actions)

- Unit: normalization fa (ZWNJ, ي/ی, ك/ک, tatweel, digits).
- Unit: normalization ru (ё, hyphenation, quotes).
- Unit: placeholder protect/restore round-trip property.
- Unit: reading order RTL rows.
- Unit: reading order LTR columns.
- Unit: block grouping title/body/button.
- Unit: pack manifest verify + hash mismatch.
- Unit: pack atomic install/rollback.
- Unit: translation cache key invalidation on glossary change.
- Unit: routing mixed-language blocks.
- UI: onboarding skip + replay.
- UI: suggestion accept -> result -> copy.
- UI: suggestion dismiss / not-now / never-for-app.
- UI: manual image translation offline.
- UI: manual text translation offline.
- UI: pair picker fa/ru/en.
- UI: history search/pin/delete-undo.
- UI: glossary add/edit/export/import.
- UI: settings search.
- UI: privacy clear history/cache.
- UI: TalkBack suggest->translate->copy flow.
- Screenshot: every screen fa light.
- Screenshot: every screen fa dark.
- Screenshot: every screen ru light/dark.
- Screenshot: every screen en light/dark.
- Screenshot: large font fa/ru/en.
- Benchmark: OCR corpus Latin CER/WER.
- Benchmark: OCR corpus Cyrillic CER/WER.
- Benchmark: OCR corpus Arabic/Persian CER/WER.
- Benchmark: translation fa<->en evaluation set.
- Benchmark: translation ru<->en evaluation set.
- Benchmark: translation fa<->ru evaluation set.
- Perf: cold start low-tier profile.
- Perf: screenshot->suggestion latency.
- Perf: OCR+translation typical chat screenshot.
- Perf: idle RAM + watcher battery simulated hour.
- Size: APK/AAB per ABI budget gate.
- Manifest: permissions + offline flavour network audit.
- i18n: 100% fa/ru/en string completeness.
- A11y: contrast audit AA all screens.

## Appendix 5 — Language/script catalog rules

- fa (Persian): primary UI, RTL, Vazirmatn, ZWNJ, Persian digits option, Arabic-script OCR measured before claimed.
- ru (Russian): complete UI, Cyrillic OCR, ё policy documented, ru<->en and fa<->ru pairs measured.
- en (English): complete UI, Latin OCR, en<->fa bundled essentials, en<->ru pack/online measured.
- Every additional OCR script: engine, corpus CER/WER, model size, licence recorded before UI claims support.
- Every additional translation pair: engine (offline pack/online/pivot-labelled), evaluation score, pack size, licence.
- Mixed-language screenshots: per-block detection and routing, never force one language on whole image.
- Unsupported script/pair: plain honest message + next step, never garbage output presented as translation.

## Appendix 6 — Acceptance scenarios (beginner, unaided)

- [ ] [fa] First screenshot translation in airplane mode, result copied (<60s).
- [ ] [fa] Install an offline pack and translate with it.
- [ ] [fa] Find yesterday's translation in history and share it.
- [ ] [fa] Turn screenshot suggestion off, then back on.
- [ ] [fa] Add a glossary term and see it applied.
- [ ] [fa] Switch app language and theme.
- [ ] [fa] Clear history/cache in privacy center.
- [ ] [fa] Translate a cropped region of a screenshot.
- [ ] [ru] First screenshot translation in airplane mode, result copied (<60s).
- [ ] [ru] Install an offline pack and translate with it.
- [ ] [ru] Find yesterday's translation in history and share it.
- [ ] [ru] Turn screenshot suggestion off, then back on.
- [ ] [ru] Add a glossary term and see it applied.
- [ ] [ru] Switch app language and theme.
- [ ] [ru] Clear history/cache in privacy center.
- [ ] [ru] Translate a cropped region of a screenshot.
- [ ] [en] First screenshot translation in airplane mode, result copied (<60s).
- [ ] [en] Install an offline pack and translate with it.
- [ ] [en] Find yesterday's translation in history and share it.
- [ ] [en] Turn screenshot suggestion off, then back on.
- [ ] [en] Add a glossary term and see it applied.
- [ ] [en] Switch app language and theme.
- [ ] [en] Clear history/cache in privacy center.
- [ ] [en] Translate a cropped region of a screenshot.
