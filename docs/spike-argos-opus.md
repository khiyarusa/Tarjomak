# Spike 44 — Argos Translate / OPUS-MT with CTranslate2 on Android

## Question
Can Argos/OPUS-MT + CTranslate2 replace or complement Bergamot on Android arm64 within privacy, size, memory, latency, and license budgets?

## What was verified
- Upstream project and open-source availability checked (see `docs/research-refresh-2026-12-24.md`).
- License varies per model pair; each weight must be verified before use; non-commercial weights excluded from commercial packs.
- CTranslate2 Android packaging is not assumed; JNI/native build, ABI size, int8 support and memory need a device spike.

## Decision (2026-12-24)
**NO-GO for default; spike deferred.** No measured device metrics exist yet, so `spikes::evaluate_spike` returns `InsufficientEvidence` (never Go without measurement). Bergamot remains the default offline engine. Re-open with a device-lab report containing APK delta, peak RSS, p95 latency, quality and per-pair license evidence.

## Budgets to pass
- APK delta ≤ 25 MB arm64, peak RSS ≤ 450 MB weak device, p95 ≤ 8 s typical screenshot, quality gate ≥ 0.7 before human review, license verified.
