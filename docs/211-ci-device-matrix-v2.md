# Screenshot CI, device matrix and heavy GitHub Actions verification (stage 78)

## Screenshot golden CI
- `tools/visual_snapshot.py` generates deterministic design-token/localization SVG snapshots for 21 screens × fa/ru/en × light/dark × 1.0/1.3/1.6/2.0× = **504 files**, including home, onboarding, settings, history, glossary, result/reader, crop, batch, privacy, language picker, packs, about, component gallery, suggestion bubble, settings search, active history/glossary.
- `tools/visual_golden.json` stores SHA-256 for every snapshot + approval reason. `ci.yml` `visual` job runs `--check-golden`; changed/missing/extra file fails with diff list. Approval requires explicit `--approve-golden "reason"` after review (process in `docs/25-visual-qa.md`); no blanket auto-accept. Artifact `visual-snapshots` uploaded every run.
- Golden baseline approved for stage-78 after stage-77 locale/RTL/large-text review; deterministic hashes ensure future diffs fail until reviewed.

## UI/flow regression coverage
Existing JVM suites cover policies, OCR, packs, privacy, translation, permissions, settings, accessibility; new `VerificationFlowsTest` consolidates onboarding → image bounds/OCR→translation→copy, history CRUD/favorite/undo/export/import, glossary CRUD/conflict, settings search, and TalkBack suggestion→translate→result→copy/share/retranslate. Existing `SuggestionPolicyTest`, `PackManagerTest`, `BatchQueueTest`, `PrivacyTest`, `GlossaryStoreTest`, `HistoryStoreTest`, `SettingsSearchTest`, `FirstSuccessFlowTest` cover suggestion accept/dismiss/never, pack install/rollback, manual import, glossary/history CRUD, settings search and privacy deletion. Physical Touch/TalkBack instrumentation remains device-lab waiver.
- All **115 Kotlin test annotations** (Android unit job) and **119 Rust tests** (Rust workspace job) run in CI; stage-78 full CI also ran visual/docs/benchmarks and Android/Rust jobs green.

## OCR / translation benchmark jobs
- `ci.yml` `benchmarks` job runs:
  - `tools/ocr_benchmark.py` — deterministic Latin/Persian/Cyrillic fixtures, thresholds CER ≤0.02 / WER ≤0.05, self-test;
  - `tools/translation_eval.py` — fixture pairs en↔fa, en→ru, pivot fa→ru, char-F1 ≥0.7, token ≥0.95, numeric ≥0.98;
  - `corpus/quality_manifest.json` 126-case structural validation via `corpus_gate.py`;
  - `tools/benchmark_report.py` aggregates all results + perf policy simulation into `benchmark-report` artifact and writes a run summary (`$GITHUB_STEP_SUMMARY`).
- Honest status: real-device OCR CER/WER and human adequacy rubric remain explicit release/device-lab gates; CI fixtures prevent normalization/metric regressions and publish artifacts.

## Device / API matrix (GitHub Actions)
- `.github/workflows/matrix.yml` (manual heavy workflow) builds the offline arm64 debug APK once, then runs KVM-accelerated emulator matrix in parallel:
  - `api26-lowram-en`: API 26, 2 GB RAM, x86_64, en-US;
  - `api35-en`, `api35-fa`, `api35-ru`: API 35, 3 GB RAM, per-app locale set via `cmd locale set-app-locales` for fa-IR/ru-RU.
- Emulator script installs APK, force-stops, launches `MainActivity` with `-W`, asserts resumed activity is `com.tarjomak.app`, captures `emulator-<api>-<locale>.png`, dumps logcat/dumpsys, and fails on `FATAL EXCEPTION`/`Process: com.tarjomak.app`. Uploads artifacts per matrix leg.
- `store-assets` job downloads all emulator screenshots, validates PNG headers, picks latest API per locale, hashes them, copies fa/ru/en listing docs into `build/store-assets` and uploads `store-assets` artifact.
- These are CI emulator screenshots/smoke checks, explicitly not physical-device claims; physical low-RAM/TalkBack/battery gates stay documented waivers.

## Static quality
- Android lint + unit tests + assemble offline debug with Gradle cache; Rust fmt/clippy/test; merged-manifest privacy audit; license/dependency audit; i18n parity; docs links/stages/skills; APK size budget; `tools/static_quality_check.py` (no TODO/FIXME, no debug println/Log, no forbidden analytics/ads SDK imports, hardcoded `Text("...")` literals check, trailing newline/CRLF, machine-count, manifest INTERNET removal, visual golden exists).
- detekt/ktlint not added (no plugin in catalog, would add Gradle/plugin resolution cost/flakiness); style is enforced by compiler + static quality script + existing lint. This is recorded honestly.

## Release pipeline
- `release.yml` resolves version from Gradle, builds signed offline **APK + AAB** with R8 minify/resource shrink, verifies APK (`apksigner`), AAB (`jarsigner`), badging/version/offline permissions (`verify_rc.py`), writes SHA-256 for both, captures R8 `mapping.txt`, copies `CHANGELOG.md` and fa/ru/en store listings, and uploads signed artifacts + mapping + checksums for 90 days. No secrets needed for fork CI; release uses ephemeral RC key or documented owner keystore env vars.
- Store assets generated from emulator screenshots are uploaded by matrix workflow; physical-device store screenshot review remains release gate.

## Flakiness, speed and cost
- No retries on gates; matrix `fail-fast: false` with logs/screenshots on failure; 45 min timeout. Quarantine policy: issue + expiry only, none active.
- Caching: `gradle/actions/setup-gradle@v4`, `Swatinem/rust-cache@v2`; heavy work only on Actions; path filters skip unnecessary Android/Rust jobs while docs/visual run always; matrix build shared once then fan-out.
- Stage-78 evidence: CI run `51540157742` full suite 1m53s (Gradle cache restored successfully + cache hits; Rust cache restored); visual/docs/benchmarks ~6-10s; Matrix run `51543302698` total ~3m27s (build 1m09s, 4 emulators 1m27-1m39s parallel, store-assets 9s); Release run `51543306238` signed RC 1m35s. Recorded in PROGRESS.md.

## Regression / budgets
- Stage-70 baseline: debug arm64 30.14 MB; stage-76/78 actual 30.34 MB (+0.68%, ≤45 MB and ≤+15% gates); visual artifact grew from 180 → 252 → **504** SVGs with 4 font scales; strings 409×3 parity; Rust tests 119; Kotlin test annotations 115 (all existing + new flow/accessibility tests).
- Full suite includes stages 00–69 suites plus v2 stages 70–78; nothing dropped.
