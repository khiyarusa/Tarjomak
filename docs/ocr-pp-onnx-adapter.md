# PP-OCR ONNX adapter (stage 46)

- Implemented deterministic Rust preprocessing geometry (aspect-preserving resize + stride padding) and CTC greedy decode for dictionary tokens; tests in `ppocr::tests`.
- Config pins detector/recognizer model names, limits (960), stride (32), optional angle classifier and script list.
- Runtime adapter target: ONNX Runtime Android (verify license/hash/size in stage 40/45 gates); model weights remain out of git.
- Decision gate remains **closed**: `image_ocr_gate_passed()` is false because stage 07 device quality/latency/license measurements have not been recorded. fa/ru image OCR stays honestly disabled until measured evidence passes.
