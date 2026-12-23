# Testing Strategy

> استراتژی تست

## Layers

- Rust: unit, property (proptest), snapshot grouping, fuzz normalization/placeholders, criterion benches.
- Kotlin: unit (classifier, state machines), Robolectric where useful, Compose UI tests fa/en RTL/LTR.
- Instrumented: permission flows, share target, bubble (overlay test harness), foreground service lifecycle.
- Golden corpus: ≥120 screenshots with expected blocks/translations reviewed by Persian speaker; OCR + translation regression report per release.
- Manual device lab: weak (3 GB), mid, flagship; Xiaomi/Samsung/Pixel; Android 8/11/13/14/15/16 as available.

## Release gates

CI green (Rust + Android + docs), airplane-mode E2E, manifest permission audit, APK size gate, corpus thresholds, TalkBack pass, privacy checklist signed in PROGRESS.md. A stage is done only with pushed commit + green CI + evidence in PROGRESS; agent claims alone never count.
