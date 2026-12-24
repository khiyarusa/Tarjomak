# Build & Release (v2 update, stage 78)

> ساخت، CI و انتشار

## Build
Gradle Kotlin DSL, version catalog, JDK 17, Android Gradle Plugin pinned, Rust via cargo-ndk + UniFFI codegen Gradle task. Flavors: `offline` (default, no INTERNET) and `store` (asset packs; still no analytics). Build types: debug, release (R8 minify + resource shrink, signing via environment-provided owner/RC keystore, never in repo). ABI: arm64-v8a via Gradle ABI splits for APK and `bundle.abi.enableSplit` for AAB; no model weights committed.

## CI (GitHub Actions)
- `ci.yml`:
  - `changes`: path-filter output so Rust-only or docs-only work stays fast.
  - `docs`: docs links/stages/skills, manifest audit, i18n parity, pack builder, corpus gate, license audit, release/post-release/research/listing checks, a11y, contrast, OCR/translation/perf/static-quality/benchmark self-tests.
  - `rust`: `cargo fmt --check`, `clippy -D warnings`, `cargo test --workspace` with Rust cache.
  - `android`: Gradle cache; lint + JVM unit tests + offline debug APK; merged-manifest privacy audit; APK ≤45 MB gate; stage-76 size/growth policy gate; uploads `tarjomak-offline-debug`, `v2-baseline`, `perf-stage76`.
  - `benchmarks`: deterministic OCR CER/WER + translation char-F1/token/numeric + corpus + perf fixtures, writes JSON + `$GITHUB_STEP_SUMMARY`, uploads `benchmark-report`.
  - `visual`: self-test + generate 504 SVG snapshots + golden diff gate, uploads `visual-snapshots`.
- `build.yml`: native arm64 UniFFI library/build only when Rust/native paths change.
- `matrix.yml` (manual heavy workflow): builds debug APK once, then KVM-accelerated emulator matrix:
  API 26 low-RAM 2 GB en, API 35 en/fa/ru; installs APK, sets per-app locale on API 35, launches MainActivity, requires resumed app, captures home PNG/logcat/dumpsys, fails on FATAL EXCEPTION; uploads emulator screenshots; downstream `store-assets` job assembles fa/ru/en assets + hashes.
- `release.yml`: manual/tag signed release builds **APK + AAB + R8 mapping**, verifies APK signature with `apksigner`, AAB signature with `jarsigner`, badging/version/offline permissions with `verify_rc.py`, writes `SHA256SUMS.txt` (APK+AAB), copies CHANGELOG + store listings, uploads all artifacts for 90 days.

## Flakiness and caching discipline
- No automatic test retries on gates; matrix uses `fail-fast: false`, 45-minute timeout and uploads failure logs. Flaky gate is fixed, not ignored; any quarantine requires issue + expiry (none currently).
- Gradle action cache + Rust cache; heavy emulator/release/native runs are GitHub Actions only, never the 2 GB dev host.
- Path filters keep coverage honest: app/gradle/tools/ci changes run Android; Rust changes run Rust+native as applicable; docs/visual always run.

## Release
Semantic versioning, fa/ru/en changelog/listing, signed APK + AAB, SHA-256 sums, R8 mapping, model pack manifest in release notes, rollback plan (previous APK + pack versions retained). Direct-download page text fa/ru/en with honest offline/quality framing. Physical-device store screenshot review remains a release gate; CI emulator home screenshots and 504 deterministic visual snapshots are attached as evidence.
