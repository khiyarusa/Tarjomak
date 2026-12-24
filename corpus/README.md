# Screenshot quality corpus

- `quality_manifest.json` defines 126 synthetic, dummy-data cases covering 12 domains,
  four directions (en↔fa, en↔ru), light/dark themes, font scales 1.0/1.3/2.0,
  mixed bidi and tiny-font edge cases.
- No personal images or model weights are committed. Raster screenshots are produced
  in the CI/device corpus workflow from synthetic layouts.
- Gates: OCR block recall ≥ 92%, character accuracy ≥ 97%, median box IoU ≥ 0.8;
  MT human adequacy median ≥ 4/5, numeric preservation ≥ 98%.
- Human adequacy review: use `docs/corpus-review-rubric.md`; human review is required
  before enabling any new language direction as "ready".
- Validate locally/CI: `python3 tools/corpus_gate.py --validate-manifest --manifest corpus/quality_manifest.json`
  and `python3 tools/corpus_gate.py --self-test`.
