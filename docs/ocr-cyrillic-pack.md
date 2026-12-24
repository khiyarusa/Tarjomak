# Russian/Cyrillic OCR pack (stage 48)

- Tuning implemented in Rust `cyrillic_ocr`: ё/е normalization, mixed Latin/Cyrillic homoglyph repair adjacent to Cyrillic context, digit policy (Latin/Persian), whitespace collapse, Cyrillic ratio detector.
- Candidate engines: PP-OCR East Slavic recognizer and Tesseract 5 `rus` fallback (weights/licenses verified at integration; never committed).
- Mixed-script screenshots: per-block script detection and Latin-protection rules prevent corrupting English tokens inside Russian text.
- Gate **closed**: `russian_image_pack_enabled()` is false; requires device measurements (recall ≥92%, char accuracy ≥97%, IoU ≥0.8, p50 ≤800 ms) and size/RSS budgets. ru→en text import remains available honestly labeled.
