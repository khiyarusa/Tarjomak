# OCR quality v2 — every script and language (stage 73)

## Engine matrix (generated from measured evidence in Rust `ocr_quality::route_for_script`)
| Script | Engine | Status | Honest note |
|---|---|---|---|
| Latin (en) | ML Kit bundled Latin | Ready | Integrated default; bounds/preprocessing/tests in place |
| Arabic/Persian (fa) | PP-OCR ONNX / Tesseract candidates | **Gated** | Stage-07/47 device quality/latency gates not measured; text/clipboard import available |
| Cyrillic (ru) | PP-OCR East Slavic / Tesseract candidates | **Gated** | Stage-48 device gate not measured; text/clipboard import available |
| CJK / Devanagari / other | not bundled in this APK | Unsupported | Plain message + paste/share path; no garbage output |

## Implemented quality primitives
- Preprocessing decision (`decide_preprocess`): upscale small text (<480px long edge, 2×), bounded deskew ±2.5–15°, binarization only for Tesseract/PP-OCR low-contrast, tiling for >4000px long edge, max edge 2560.
- Script/language per block: `mixed_language` runs + primary/confidence; existing layout/reading order (`layout`, `grouping`, `sentence`) covers RTL/LTR columns/tables/vertical.
- Persian: `arabic_ocr` normalization (ZWNJ, ي/ی, ك/ک, teh-marbuta, tatweel, Persian/Latin digits, RTL row order).
- Russian: `cyrillic_ocr` normalization (ё/е policy, mixed Latin/Cyrillic homoglyph repair upper/lower, digit policy) + `rejoin_hyphenated_lines`.
- Confidence: `calibrate_confidence` + low threshold 0.72, `OcrQualityPolicy` Kotlin calibration applied to result cards; low-confidence blocks marked/tap-to-edit already supported.
- Fallback honesty: gated/unsupported scripts never return garbage; UI points to text paste / explicit online only with consent.

## CI benchmark fixtures (deterministic)
`tools/ocr_benchmark.py` locks CER ≤0.02 / WER ≤0.05 fixtures for Latin/Persian/Cyrillic normalization paths; runs in docs check CI and self-test. Real hand-checked screenshot corpus device metrics remain documented release/device-lab gates (not claimed measured here).

## Corpus growth plan
126-case manifest `corpus/quality_manifest.json` covers 12 domains × 4 directions × light/dark × font scales + bidi/tiny/vertical edges; `tools/corpus_gate.py` enforces recall 92%, char accuracy 97%, IoU 0.8, human adequacy median 4; pipeline/stage-78 workflows run fixtures and publish artifacts.
