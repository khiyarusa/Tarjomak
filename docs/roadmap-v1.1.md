# Roadmap v1.1 triage (after 1.0.0)

| Priority | Item | Why / evidence gate |
|---|---|---|
| P0 | Real MPL-2.0 Bergamot model pack fetch/bundle pipeline + pinned SHA-256s | Current 1.0 offline engine is a deterministic phrase-table demo; real weights were not bundled/committed |
| P0 | Human adequacy review on 120+ corpus (fa/ru native speakers) | `docs/corpus-review-rubric.md` gate ≥4/5 not yet measured/recorded |
| P0 | Device-lab macrobenchmark + weak 3 GB thermal/battery run | Stage 31/36 device numbers pending; policies/CI gates already in place |
| P1 | Stages 40–69 deepening: registry/routing, Bergamot catalog, Argos/PP-OCR spikes, ensemble, large models, quality modes, online BYOK adapters, pack manager v2, evaluation harness | Docs 40–52 already approved as staged plan |
| P1 | Russian/Cyrillic OCR + en↔ru/fa↔ru pivot quality gates | Script gate currently disables ru image OCR honestly |
| P2 | Camera import, export PDF/side-by-side, favorites/history import/export | FR-14/FR-15 and docs 10 |
| P2 | Store asset packs flavor (owner approval) | Keep offline flavor no-INTERNET unchanged |

All items require: stage spec, fa/ru/en strings, tests, privacy/size/performance budgets, pushed commit and green CI.
