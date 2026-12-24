# Persian/Arabic OCR pack tuning (stage 47)

## Tuning implemented
- Diacritic stripping for matching (configurable), Arabic yeh/kaf/teh-marbuta normalization, ZWNJ preservation, whitespace collapse, Persian/Latin digit policy.
- RTL line ordering: top rows first, right-to-left inside rows; boxes normalized to unit square.
- Comparison plan: PP-OCRv5/v6 Arabic rec vs Tesseract 5 `fas` traineddata on the Persian slice of the 126-case corpus; evaluate recall/char accuracy/IoU/latency/size/license.

## Comparison status
| Candidate | Tuning support | Measured Persian accuracy | Decision |
|---|---|---|---|
| PP-OCR ONNX Arabic | preprocess/CTC/normalization ready | **not measured on device** | gate closed |
| Tesseract fas | normalization/line ordering ready; binarization planned in runtime | **not measured on device** | fallback candidate, gate closed |

`ScriptPackGate::passes()` requires device measurement and thresholds (recall ≥92%, char accuracy ≥97%, IoU ≥0.8, p50 ≤800 ms). `persian_image_pack_enabled()` stays false; fa→en text import remains available. Do not claim Persian image OCR quality until recorded.
