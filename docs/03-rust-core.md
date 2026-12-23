# Rust Core

> هسته Rust: منطق قطعی، سریع و تست‌پذیر

## Why Rust

The owner requires Rust. It fits: text/layout algorithms are CPU work with strict latency and memory budgets; deterministic pure functions are unit/property-testable on CI without an emulator; the same core can serve future desktop/iOS. UI stays native Compose because Android overlay/service/permission work is Kotlin-shaped and a Rust UI would hurt quality.

## Crates

- `tarjomak-core`: pure logic, no Android deps.
- `tarjomak-ffi`: UniFFI proc-macro exports, panic boundary (`catch_unwind` → typed error), logging callback.
- `tarjomak-bench`: criterion benches for grouping/normalization/layout.
- Toolchain pinned in `rust-toolchain.toml`; `cargo-ndk` builds arm64-v8a, armeabi-v7a, x86_64; 16 KB page-size alignment flag for Android 15+ (`-Wl,-z,max-page-size=16384`) verified with `readelf` in CI.

## Core APIs (UniFFI)

```rust
fn normalize_text(input: String, direction: Direction) -> NormalizedText
fn group_blocks(blocks: Vec<OcrBlock>, image: ImageSize) -> Vec<TextGroup>
fn protect_placeholders(text: String) -> ProtectedText
fn restore_placeholders(text: String, map: Vec<Placeholder>) -> String
fn apply_glossary(text: String, glossary: Vec<GlossaryEntry>, phase: Phase) -> String
fn fit_layout(groups: Vec<TranslatedGroup>, viewport: Viewport) -> Vec<CardLayout>
fn cache_key(image_hash: String, versions: Versions) -> String
```
All inputs/outputs are plain records/enums; no callbacks except logging; no retained references across calls.

## Rules

- No `unwrap`/`expect` on user data; clippy `-D warnings`; `cargo fmt` gate.
- Fuzz targets for normalization and placeholder restore.
- Determinism: same input → same output, snapshot tests for grouping.
- Memory: streaming where possible; image pixels never enter Rust in v1 (OCR boxes + text only).
