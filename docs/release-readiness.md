# Release readiness — Tarjomak 2.0.0 (stage 79)

## Evidence
- Tag: **`v2.0.0`** at commit `2f76915` (versionCode **3**, versionName **2.0.0**), GitHub Release: https://github.com/khiyarusa/Tarjomak/releases/tag/v2.0.0
- Release workflow: run **51547595821** success (tag push), signed offline release built on GitHub Actions.
- Signed artifacts attached to GitHub Release:
  - `tarjomak-offline-2.0.0-arm64.apk` — **14.21 MB** (14,898,473 bytes), SHA-256 `427db73102260a36786a1c7a5c87f3f8ff096fe6e570ca6f1cbb1b4bf18b9e7b`
  - `tarjomak-offline-2.0.0-arm64.aab` — **21.96 MB** (23,027,150 bytes), SHA-256 `925aa5d59f6180b3473e4a2660c91d8a2f30fe1a09e2287dbf9bbe23fa5d6f69`
  - `SHA256SUMS.txt`, `signature.txt` (`apksigner` Verifies, v2 scheme true), `aab-signature.txt` (`jarsigner` jar verified), `badging.txt` (`versionCode='3' versionName='2.0.0'`, no INTERNET/ACCESS_NETWORK/AD_ID), `mapping.txt` (R8 mapping), `CHANGELOG.md`, fa/ru/en store listings.
- CI on tag commit `2f76915`: run **51547595774** success — changes, docs, benchmarks, visual, rust, android all green; debug arm64 APK **30.36 MB** (+0.74% vs stage-70 30.14 MB, ≤45 MB and ≤+15% gates).
- Native arm64 build on tag commit: run **51547595759** success.
- Device/API Matrix on tag commit: run **51547593860** success — API 26 low-RAM 2 GB en + API 35 en/fa/ru emulators all resumed MainActivity without FATAL; artifact `store-assets` (first-run onboarding screenshots + fa/ru/en listings).
- Visual golden: **504** SVG snapshots (21 screens × fa/ru/en × light/dark × 1.0/1.3/1.6/2.0×), golden check OK; artifact `visual-snapshots`.
- Tests: **115 Kotlin test annotations**, **119 Rust tests**; **409 strings × fa/ru/en** parity; contrast audit 48 pairs 0 AA failures; OCR/translation benchmark fixtures pass; beginner scripted acceptance fa/ru/en × 4 scenarios OK.
- PROGRESS.md has stages 00–79 evidence rows plus final v2 baseline-vs-final summary.
- Docs: release notes `docs/release-notes-2.0.0.md`, CHANGELOG 2.0.0, README.md/fa/ru, store listings & privacy policies fa/ru/en updated; v2 baseline/ADR/DS2/OCR/translation/home/reader/performance/accessibility/CI-matrix/beginner acceptance docs 202–212.

## Offline & privacy verification
- Offline debug/release badging audited: **no INTERNET, ACCESS_NETWORK_STATE, ACCESS_WIFI_STATE or AD_ID** permissions; merged manifest audit green in CI.
- No analytics/ad/tracker SDKs; static quality audit checks forbidden imports and hardcoded UI strings.
- History off by default; screenshots/text stay on-device; online providers are explicit opt-in BYOK with Android Keystore encryption of ciphertext only; no model weights committed.

## Known open gates (honest)
- Offline translation uses the deterministic phrase-table **demo engine**; real MPL-2.0 Bergamot weights are **not bundled** (pack verify/install/rollback plumbing implemented/tested).
- Persian/Cyrillic image OCR and offline direct ru directions remain gated; Latin OCR ready, text/clipboard translation works.
- Physical-device lab checks (weak-phone battery/frame curves, physical TalkBack pass, 200% display QA on hardware, human corpus adequacy review, physical store screenshots, human beginner timing sessions) are **explicit waivers**, not claimed executed here. Automated CI emulator captures and scripted acceptance are labelled as such.

## Rollback / previous version
- Previous signed release `v1.0.0` artifact `tarjomak-offline-1.0.0-arm64.apk` SHA-256 `e3a67da100d96499b3008f1b58e9aa57412e49f935197f0a0a37f613695133e1` remains archived; previous v1 release tag remains untouched.
- Model pack rollback keeps previous version directories (`PackManager`); release artifacts are never rewritten.

## Watch
- Post-release monitoring/triage/hotfix triggers for 2.0.x in `docs/post-release-watch.md`; GitHub Release notes fa/ru/en in `docs/release-notes-2.0.0.md`.
