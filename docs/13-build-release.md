# Build & Release

> ساخت، CI و انتشار

## Build

Gradle Kotlin DSL, version catalog, JDK 17, Android Gradle Plugin pinned, Rust via cargo-ndk + UniFFI codegen Gradle task, Bergamot native build pinned by commit with reproducible flags. Flavors: `offline` (default, no INTERNET), `store` (asset packs; still no analytics). Build types: debug, benchmark, release (R8, signing via owner keystore, never in repo).

## CI (GitHub Actions)

Jobs: docs-check, rust (fmt/clippy/test/bench-smoke), android-lint-unit, assemble offline arm64, manifest-audit, apk-size, corpus-smoke (fake OCR/model fixtures). Heavy emulator tests nightly/manual. Artifacts: APKs per ABI, mapping files, size report.

## Release

Semantic versioning, fa/en changelog, signed APK + AAB, checksums, model pack manifest in release notes, rollback plan (previous APK + pack versions retained). Direct-download page text fa/en with honest offline/quality framing.
