# PROGRESS

## Documentation phase
- [x] Product, requirements, architecture, OCR, translation, screenshot-detection, UI, privacy, performance, testing, release docs
- [x] Stages 00–39 (small stages)
- [x] 15 agent skills in `.opencode/skills/`
- [ ] Implementation stages 00–69 (in progress; evidence below)

## Evidence log
| Date | Item | Commit | CI | Notes |
|---|---|---|---|---|
| docs | Initial exhaustive docs | _filled at push_ | _filled at push_ | Agent intentionally not launched |

- Owner additions documented: fa primary + ru/en, animations everywhere, modern menu, GitHub Actions heavy work, optimization, edge cases, lessons from past projects. Skills now 20.

- Deepening 2026-12-24: docs 40–52, stages 00–69, skills 28, all-languages routing, offline quality, online BYOK, OCR ensemble, packs, prerequisites, evaluation.

## Implementation stages (00–69)
A stage is done only with pushed implementation commit + green CI + evidence here.

| Stage | Scope | Commit | CI | Evidence / tests |
|---|---|---|---|---|
| 00 | Repo, CI and docs skeleton | ec0674a | run 51443726403 success | docs check OK; manifest audit OK; Rust fmt/clippy/test OK (2 tests); Android lint+unit+assembleOfflineDebug OK; APK artifact uploaded |
| 01 | Design tokens and theme | c232f4e | run 51444937172 success | Vazirmatn variable font + OFL asset; light/dark/high-contrast palettes with WCAG contrast checks; typography, 20–28dp shapes, motion tokens; fa/ru/en strings skeleton; Kotlin DesignTokensTest 4 tests OK |
| 02 | Compose app shell | cd7273b | run 51445966252 success | 4-destination animated bottom nav, 3-card onboarding with replay, settings with fa/ru/en language + reduced-motion persistence, RTL/LTR switch, placeholder empty/action states; tools/check_i18n.py in CI (61 strings x 3 locales); AppLanguageTest 3 tests + DesignTokensTest OK |
| 03 | Rust core bootstrap | 06f3e01 | CI run 51448047710 success; Build run 51448047723 success | `tarjomak-ffi` UniFFI 0.28.3 proc-macro hello/version/contract API; cargo fmt/clippy/test (4 Rust tests + 3 Kotlin CoreContractTest); arm64 cargo-ndk release library + generated Kotlin bindings artifacts in Build workflow |
| 04 | Image import paths | 08a6366 + lint fixes caac996, a93edb1 | run 51450497867 success | Photo Picker + ACTION_SEND image/text share target + explicit clipboard read; decode bounds policy (12k edge/64MP cap, power-of-two sample to 2560, EXIF rotation/flip, OOM guard), preview and human fa/ru/en error/retry states; ImageBoundsPolicyTest 4 tests + existing 13 Kotlin tests OK |
| 05 | OCR adapter + ML Kit bundled | 93617df + 58111df | run 51452696982 success | OcrEngine interface + full block/line/element normalized box models + confidence clamping; MlKitLatinEngine (text-recognition 16.0.1) + FakeOcrEngine; ML Kit transitive INTERNET/ACCESS_NETWORK_STATE explicitly removed via tools:node="remove" and merged-manifest audit added to CI (clean); OcrAdapterTest 4 tests OK |
| 06 | OCR result model, mapping and corpus harness v1 | 12a4a37 | CI run 51453761422 success; Build run 51453761449 success | Rust `ocr` contract (normalized boxes, clamp confidence, validate, counts; 6 Rust tests) + Kotlin OcrResultValidator + corpus harness v1 fixture (3 cases/4 blocks/2 lines/3 elements) + HomeScreen ML Kit OCR summary with fa/ru/en states; Android lint/unit tests OK |
| 07 | Persian-script OCR spike | 1e9bf42 | run 51454808765 success | Honest evaluation report `docs/ocr-persian-spike.md` (PP-OCR ONNX vs Tesseract candidates, protocol, gates); manifest updated with OCR engines/decision gates; Kotlin OcrScriptGates (Latin READY; Arabic/Cyrillic DISABLED until measured gate) + OcrScriptGateTest 2 tests OK; text import remains available |
| 08 | Text normalization in Rust | bc76f8e | CI run 51455860697 success; Build run 51455860611 success | NFKC + Persian letter mapping, tatweel removal, whitespace collapse, ZWNJ cleanup, punctuation spacing, digit policy (Latin/Persian incl. Arabic-Indic); 4 unit + 4 proptest property tests; Rust 14 tests total; CI path filters added for rust/android jobs |
| 09 | Placeholder protection | bdc24c1 | CI run 51456777967 success (android skipped by path filter); Build run 51456778018 success | Rust protect/restore for emails, URLs/domains, phone/numbers incl. Persian/Arabic digits, template/printf vars, handles/tags, code tokens; collision-safe prefixes; 6 unit + 2 proptest round-trip/unique-token properties; 21 Rust tests OK |
| 10 | Block grouping and reading order | b7ca4eb | CI run 51457528983 success; Build run 51457529127 success | Rust deterministic row reading order LTR/RTL, title/button/label/body classification, aligned paragraph merge, union bounds; golden snapshot fixture (ui-ltr + rtl-row) plus empty/RTL ordering tests; 24 Rust tests OK |
| 11 | Bergamot native build | 5ab73a3 | CI run 51458272976 success; Build run 51458273089 success | Pinned upstream commit 9271618 (lock + MPL-2.0), arm64/NDK/16KB CMake build script (`native/bergamot/build-android.sh`) syntax-validated in Build workflow; Rust `Translator` trait + typed errors + FFI `bergamot_pinned_commit`/`bergamot_smoke_translate` smoke tests (27 core + 3 ffi tests); arm64 `libtarjomak_ffi.so` built. Note: full upstream C++ compile depends on model packs (stages 12–14) and is not claimed executed here |
| 12 | Model pack format and manifest | 61628bc | CI run 51459284380 success; Build run 51459284415 success | Rust pack manifest parse/validate + SHA-256 verify (4 tests, 31 core total); Kotlin PackManager copy→verify→atomic activate with rollback/delete, zip-slip/size caps and temp cleanup; Settings UI pack list/import/rollback with fa/ru/en errors; PackManagerTest 5 tests; Android lint/unit OK; merged manifest clean |
| 13 | en→fa pack integration | 0bcd3c4 + dbde8d3 | run 51460633223 success | Pack import + optional bundled asset (`packs/en-fa.zip` release-only, auto-install) + `tools/build_pack.py` pack builder with CI self-test; `EnFaTranslator` API (typed failures, PACK_MISSING, needsReview fallback) + 20-case quality fixture/harness; TranslationApiTest 3 tests; note: deterministic phrase-table demo until real MPL-2.0 Bergamot weights are fetched/bundled (weights never committed) |
| 14 | fa→en pack integration | 1d32a40 | run 51461457699 success | Bundled fa-en asset install path; FaEnTranslator API (typed errors/PACK_MISSING/needsReview); direction persisted in SettingsStore + Home pill switch EN_FA↔FA_EN with fa/ru/en labels; 20-case fa→en quality fixture/harness; FaEnTranslationTest 4 tests; manifest fa-en status updated; note: deterministic phrase-table demo until real MPL-2.0 weights are fetched/bundled |
| 15 | Translation pipeline orchestration | f2551f7 | CI run 51462906310 success; Build run 51462906293 success | Rust segmentation (decimals/abbreviations/Persian, proptest), cache key, job phases/progress (+6 tests, 34 core tests); Kotlin TranslationPipeline Flow progressive events, placeholder/glossary hooks, in-memory LRU cache, cancellation, partial failure; TranslationPipelineTest 5 tests; Android lint/unit OK |
| 16 | Result overlay rendering | 8511dbd + e1e7715 | run 51464318911 success | Full-screen `ResultScreen` with aspect-fit image, OCR-box anchored translation cards, pinch zoom/pan (1–4×), tap block → Material3 bottom sheet (original/translation/confidence/low-confidence/needs-review), system back handling; Home runs progressive pipeline over OCR blocks and offers View overlay; fa/ru/en strings; Android lint/unit OK |
| 17 | Compare modes | 90b22ef + 6d4d773 | run 51465994859 success | Overlay/Slider/Text-list modes with haptic detents at 0/50/100%, hold-to-peek original, slider clip rendering; ExportPlanner pixel layout + ResultExporter metadata-free PNG rendering with Persian layout; FileProvider share action and fa/ru/en error strings; ExportPlannerTest 3 tests; Android lint/unit OK; merged manifest clean |
