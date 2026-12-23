# OCR Engine

> تشخیص متن روی دستگاه

## Decision

V1 default: **ML Kit Text Recognition v2, bundled Latin model** (`com.google.mlkit:text-recognition`). Rationale: model statically linked (~4 MB per architecture), works immediately offline, no Play services download, strong on UI screenshots, returns blocks/lines/elements with boxes and confidence. The unbundled Play-services variant is rejected: first use may download and it breaks the offline promise on devices without Play services.

Persian-script OCR (for fa→en screenshots) is **not** covered by ML Kit Latin. Options evaluated in stage 08 spike: PP-OCR Arabic-script model via ONNX Runtime, or Tesseract fas traineddata. Until quality gates pass, fa→en works via clipboard/share text and image import with the best available engine clearly labeled beta.

## Adapter interface

```kotlin
interface OcrEngine {
  suspend fun recognize(image: DecodedImage): OcrResult // blocks, lines, elements, boxes, confidence
  val engineId: String; val version: String
}
```
Engines: `MlKitLatinEngine` (v1), `PpOcrEngine` (open flavor / Persian script), `FakeOcrEngine` (tests). The rest of the app never imports ML Kit types.

## Preprocessing

- Decode bounds first; cap long edge 2560 px for OCR, keep scale factor for box mapping.
- No aggressive binarization for ML Kit (it prefers natural images); optional contrast boost only for PP-OCR/Tesseract path.
- Handle EXIF rotation, wide-gamut, HDR screenshots, transparent PNG (composite on white and on black, pick higher OCR yield if first pass is empty).
- Dark-mode screenshots: ML Kit handles; corpus must include them.

## Quality gates

Golden corpus (≥120 screenshots: UI, game, shopping, chat, banking-like dummy data, study, dark/light, small fonts): block recall ≥ 92%, character accuracy ≥ 97% on body text, median box IoU ≥ 0.8. Regressions block release.

## Failure UX

Empty OCR → friendly empty state with crop/import/share alternatives and tips (zoom, avoid blur). Low-confidence blocks are marked, editable, and excluded from auto-translate only if user setting says so.
