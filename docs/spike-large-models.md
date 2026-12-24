# Spike 54 — Large offline models on strong devices

Candidates evaluated: Hy-MT2/Hy-MT3 1.8B, TranslateGemma 4B, MADLAD-400, Index-Translate.
Constraints: optional strong-device only (8 GB+ RAM), user-consented size/download/battery/thermal gates, license verified per model card, non-commercial weights excluded from commercial packs, never default UI, never downloaded implicitly.

## Decision (2026-12-24)
**Spike policy implemented, not enabled.** No model weights are committed or loaded. Runtime gate in Rust `large_model::evaluate_large_model` blocks when RAM < max(minDeviceRam, 2×working RAM), storage lacks size+512 MB, device is thermally hot, battery saver is on, or license/commercial flags are unverified. Device-lab quality/latency/RSS measurements and explicit owner approval are required before offering this tier.
