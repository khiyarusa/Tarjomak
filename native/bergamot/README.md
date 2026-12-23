# Bergamot native build (pinned)

- Upstream: `browsermt/bergamot-translator` (MPL-2.0)
- Pinned commit: `9271618ebbdc5d21ac4dc4df9e72beb7ce644774` (see `bergamot.lock.json`)
- Target: Android `arm64-v8a`, API 26+, 16 KB page-size alignment linker flag
- Heavy build script: `build-android.sh` (run on GitHub Actions, not the weak coordinator server)
- Model files are never committed; packs are handled by `models/manifest.json` and stages 12–14.

The Rust `tarjomak-ffi` crate exposes the translator smoke surface (`bergamot_pinned_commit`,
`bergamot_smoke_translate`) and the typed `Translator` trait. The deterministic smoke fixture
verifies the FFI round-trip before real model packs are installed.
