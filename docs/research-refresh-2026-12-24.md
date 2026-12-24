# Research refresh gate — 2026-12-24

Re-check of candidates before engine/model/provider deepening (stages 40–69). Official sources were checked again; unverified sizes are never promises.

| Item | Official source checked | License / status | Decision |
|---|---|---|---|
| Bergamot Translator | https://github.com/browsermt/bergamot-translator (pinned commit `9271618ebbdc5d21ac4dc4df9e72beb7ce644774`) | MPL-2.0, active | Keep as default offline engine; model weights fetched/bundled separately with pinned SHA-256 |
| Firefox Translations models | Mozilla Firefox Translations registry metadata | MPL-2.0, en-fa/fa-en/en-ru/ru-en catalog entries | Import metadata in stage 43; no unverified byte sizes as promises |
| ML Kit Text Recognition v2 | https://developers.google.com/ml-kit/vision/text-recognition/v2 | Bundled Latin/CJK/Devanagari/Japanese/Korean; bundled on-device, ML Kit terms | Keep default Latin OCR; remove transitive network permissions in offline manifest; no Persian/Russian script |
| PP-OCR + ONNX Runtime Android | https://huggingface.co/monkt/paddleocr-onnx , https://github.com/jingsongliu/OnnxOCR | Community conversions; verify each model license/shape/hash at integration | Stage 46–48 spike; gate not passed for fa/ru image OCR |
| Tesseract 5 | https://github.com/tesseract-ocr/tesseract , https://github.com/tesseract-ocr/tessdata_fast | Apache-2.0 engine; traineddata per-set license verified at integration | Fallback/ensemble candidate; spike comparison stage 44/47/48 |
| Argos Translate / OPUS-MT + CTranslate2 | https://github.com/argosopentech/argos-translate | Open source; weight licenses vary by pair | Stage 44 go/no-go spike; Android localization/size not assumed |
| ML Kit Translate | https://developers.google.com/ml-kit/language/translation/translation-language-support | Downloadable offline models; Google dependency; requires network for download | Optional store flavor only; never in no-INTERNET offline flavor; stage 45 policy |
| Hy-MT2/3, TranslateGemma, MADLAD-400 | Hugging Face model cards / project pages | Check each card before use; non-commercial excluded from commercial packs | Stage 54 strong-device optional spike only |
| DeepL / Google / Azure / Amazon / LibreTranslate | Provider API docs | BYOK only; no embedded keys | Stages 56–59 adapter framework in Rust, opt-in online flavor later |
| Vazirmatn font | https://github.com/rastikerdar/vazirmatn | OFL-1.1 | Bundled; license in assets/NOTICE |

Privacy invariant re-confirmed: offline flavor has no INTERNET permission, no analytics/ads/trackers; logs/diagnostics contain no OCR/image text.
