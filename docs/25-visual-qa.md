# Visual QA checklist (v2, stage 78)

## Automated artifacts on every CI run
1. `visual` job generates deterministic token/localization snapshots:
   **21 screens × fa/ru/en × light/dark × 1.0×/1.3×/1.6×/2.0× = 504 SVG** files.
2. `tools/visual_snapshot.py --check-golden` compares every file against committed
   `tools/visual_golden.json`; any changed/missing/extra snapshot fails the job with the diff list.
3. To approve a visual change after human review in all three locales:
   `python3 tools/visual_snapshot.py --out build/visual-snapshots --approve-golden "<review reason>"`
   and commit `tools/visual_golden.json` + the reason. Blanket auto-accept is not allowed.
4. Artifact `visual-snapshots` is uploaded for every run.

## What a human reviews before approving a golden change
- **fa RTL**: Vazirmatn font, mirrored layout, Persian digits/date, no clipped descenders, creator credit only at end of About.
- **ru/en LTR**: no leftover Persian/developer text, consistent terminology, line breaks not awkward.
- **Light/dark/high-contrast**: text contrast ≥ WCAG AA (automated `contrast_audit.py`), status not conveyed by colour alone.
- **Large text 1.3× / 1.6× / 2.0×**: no overlapping cards, no button label cut off, primary action still visible and reachable.
- **States**: empty/loading/success/error/honesty labels (demo engine, missing packs, gated scripts) still visible.
- **Animation**: static snapshots cannot prove timing; reviewers check animation tests/tokens and reduced-motion variants in code review.

## Emulator screenshots (real runtime)
- Manual `Device/API Matrix` workflow (`matrix.yml`) boots API 26 low-RAM (2 GB) + API 35 emulators,
  installs the CI-built offline debug APK, sets app locale fa-IR / ru-RU / en-US, launches MainActivity,
  fails on crash/resumed-activity mismatch, and uploads home screenshots + `logcat.txt` + `dumpsys.txt`.
- `store-assets` job assembles fa/ru/en emulator home screenshots + store listing copy and hashes into
  artifact `store-assets`.
- These are **emulator** screenshots, not physical-device captures; physical device visual/QA pass
  remains a release-lab gate and is recorded honestly.

## Tools
- Generator/checker: `tools/visual_snapshot.py`
- Golden: `tools/visual_golden.json`
- CI: `.github/workflows/ci.yml` (`visual` job)
- Emulator matrix: `.github/workflows/matrix.yml`
