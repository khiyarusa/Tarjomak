# Architecture

> معماری کلی: Kotlin/Compose + هسته Rust

## Overview

```
Android app (Kotlin, Jetpack Compose, Material 3)
  UI / overlay bubble / foreground service / MediaStore observer
  OCR adapter (ML Kit bundled Latin; PP-OCR open flavor later)
        │  UniFFI-generated Kotlin bindings
Rust core (tarjomak-core)
  layout grouping · text normalization · placeholder protection
  glossary · translation orchestration · cache · history store logic
        │  FFI
Bergamot translator (C++, MPL-2.0) + int8 Marian models (en-fa, fa-en)
```

Kotlin owns everything Android-shaped. Rust owns deterministic, testable logic and performance-critical text/layout work. The boundary is small, typed and versioned.

## Modules

| Module | Responsibility |
|---|---|
| `app` | Compose UI, navigation, DI wiring |
| `feature-capture` | screenshot observer, bubble, foreground service, share target |
| `feature-translate` | result screen, overlay rendering, block detail |
| `feature-history` | history/favorites/search UI |
| `feature-settings` | language, packs, privacy, bubble behavior |
| `core-ocr` | OCR adapter interface + ML Kit implementation |
| `core-model` | model pack install/verify/activate |
| `rust/tarjomak-core` | grouping, normalization, glossary, cache keys, pipeline state machine |
| `rust/tarjomak-ffi` | UniFFI surface |
| `native/bergamot` | pinned Bergamot build + JNI/FFI shim |

## Data flow

1. Image URI → decode with bounds, downscale policy (long edge ≤ 2560 for OCR, keep original for display).
2. OCR → blocks/lines/elements with normalized boxes (0..1) and confidence.
3. Rust grouping → reading order, paragraph merge, UI-element classification (button/label/body).
4. Protection → URLs, emails, numbers, codes, @handles, placeholders replaced by tokens.
5. Glossary pre-pass → forced terms marked.
6. Bergamot translate per block (batched where API allows), restore placeholders, glossary post-pass.
7. Layout fit → font size, line breaking, card sizing in Rust; Compose renders.
8. Cache by image hash + OCR version + model version + glossary version.

## Threading

- Main thread: UI only.
- OCR: ML Kit task executor; result mapped off-main.
- Rust pipeline: dedicated bounded executor (2 threads weak device, 4 otherwise), cancellable tokens per job.
- Bergamot: single-threaded per model instance initially; measure before parallelizing (memory!).
- Bubble/service: no heavy work; enqueue job id only.

## Error model

Typed errors end-to-end: `PermissionDenied`, `ImageUnreadable`, `OcrEmpty`, `ModelMissing`, `ModelCorrupt`, `TranslationFailed(blockId)`, `Cancelled`, `StorageFull`. UI messages are human fa/en with a fix action; raw errors only in local diagnostics screen.
