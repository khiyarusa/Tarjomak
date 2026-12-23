# Persian-script OCR spike — evaluation report and decision gate

> تاریخ ثبت: 2026-12-23 · مرحله 07 · وضعیت: دروازه هنوز باز نشده است (تصمیم صادقانه، بدون ادعای کیفیت اثبات‌نشده)

## Question

Can we enable **fa→en image OCR** as a first-class direction without breaking the
offline/privacy/size/latency promises? ML Kit's bundled Latin recognizer does not
cover Persian/Arabic script, so an additional on-device engine is required.

## Candidates

| Candidate | Runtime / license | Strengths | Risks / open checks |
|---|---|---|---|
| PP-OCRv5/v6 via ONNX Runtime Android (RapidOCR-style pipeline) | `onnxruntime-android` (MIT), PP-OCR models (verify each model license/source at integration); docs point to `monkt/paddleocr-onnx` and `OnnxOCR` | Strong scene/UI text detection + Arabic-script recognition, single pipeline for fa/ar/ur and later Cyrillic | Detector + recognizer + dictionary preprocessing; model size per script; ONNX Runtime adds APK size; must verify every weight license and pin SHA-256 |
| Tesseract 5 with `fas` traineddata | Apache-2.0 engine; traineddata from tessdata_fast/best (verify chosen set license and SHA-256) | Mature, broad language coverage, compact `fast` data; useful fallback/ensemble vote | Weaker on busy/dark/low-contrast screenshots; preprocessing (binarization, RTL line segmentation) matters; JNI/native size |
| ML Kit text recognition (Latin/CJK/Devanagari/Japanese/Korean) | Bundled, on-device; ML Kit terms | Fast, already integrated for Latin | No Persian or Russian script model; not a candidate for fa image OCR |

## Benchmark protocol (to run on a real device and in CI fixtures)

1. Golden set: at least 40 Persian screenshots (chat, settings, shopping, study,
   dark/light, tiny fonts, mixed fa+en+numbers+URLs) plus 20 Russian/Cyrillic
   screens for the later Cyrillic gate. Dummy data only; no personal images.
2. For each candidate measure on a 3 GB-class device (airplane mode):
   - block recall (target ≥ 92%), character accuracy/CER on body text (target ≥ 97%
     character accuracy), median box IoU (target ≥ 0.8);
   - end-to-end OCR latency p50/p95 on the same corpus (budget: ≤ 800 ms p50 typical
     screenshot, p95 tracked);
   - peak RSS and APK/asset size contribution against the 45 MB arm64 and 95 MB
     full-pack budgets;
   - cold-start impact and battery/thermal note.
3. Human Persian review of 30 recognized/translated samples before enabling the
   direction in the picker; no machine-translated UI labels shipped without review.

## Decision gate

**fa→en image OCR is enabled only when all of these are recorded with dated evidence:**

- [ ] candidate commit/tag + model SHA-256 + license text verified from official source;
- [ ] block recall ≥ 92%, character accuracy ≥ 97%, median box IoU ≥ 0.8 on the Persian golden set;
- [ ] p50 OCR latency within budget on a 3 GB device, no OOM, graceful cancellation;
- [ ] size contribution fits budgets; models never committed to git (manifest + fetch script);
- [ ] offline airplane-mode test with no INTERNET permission and no telemetry;
- [ ] human Persian review passed and UI labels fa/ru/en complete.

## Current decision (stage 07)

- **Latin image OCR:** enabled by default via bundled ML Kit Latin (`mlkit-latin-bundled`).
- **Persian/Arabic-script image OCR:** **disabled / beta-gated**. The gate above has
  not been measured on a device in this stage; therefore the app does not claim
  fa image OCR. fa→en remains available through clipboard/share **text** import, and
  the UI labels image OCR honestly until the gate passes.
- **Russian/Cyrillic image OCR:** disabled until the dedicated Cyrillic pack stage
  (48) and the same measurement protocol pass.
- Candidate implementation work is tracked for stages 46–48 (PP-OCR ONNX adapter,
  Persian/Arabic pack, Russian/Cyrillic pack); this report is the decision record
  for stage 07 and must be updated with measured numbers, not estimates.

## Sources checked for this snapshot

- ML Kit text recognition language support: https://developers.google.com/ml-kit/vision/text-recognition/v2
- PP-OCR ONNX community conversions: https://huggingface.co/monkt/paddleocr-onnx and https://github.com/jingsongliu/OnnxOCR (verify license/weights at integration)
- Tesseract OCR: https://github.com/tesseract-ocr/tesseract and https://github.com/tesseract-ocr/tessdata_fast
- Architecture/OCR requirements: `docs/04-ocr.md`, `docs/24-language-matrix-ocr-models.md`, `docs/40-research-2026-ocr-translation.md`
