# ADR — v2 stage 70 simplification decisions

- **Dead placeholder code removed:** MainShell snackbar/placeholder callback was unused after Home actions were wired; removed to reduce dead code and unused strings path.
- **Batch import moved:** removed from Home (keeps Home at one primary action + two secondary + quiet paste) and exposed under Settings → Advanced; feature remains fully reachable and testable.
- **Baseline instrumentation added to CI:** `tools/baseline_report.py` runs in the Android job after APK assembly and uploads `v2-baseline`; `tools/visual_snapshot.py` runs in a fast Actions job producing deterministic fa/ru/en × light/dark × 1.0x/1.3x SVG snapshots (non-device spec snapshots).
- **No dependency removed in this stage:** `material-icons-extended` and `profileinstaller` are justified; size gate stays enforced and stage 76 re-evaluates shrink/ABI splits.
- **Honesty:** phrase-table demo engine remains labeled; real Bergamot weights are not committed; device-lab budgets remain documented waivers until measured on hardware.
