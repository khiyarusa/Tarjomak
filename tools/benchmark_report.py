#!/usr/bin/env python3
"""Aggregate deterministic OCR/translation/corpus/perf benchmark results for CI artifacts + summary."""
import argparse
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import ocr_benchmark  # noqa: E402
import perf_gate  # noqa: E402
import translation_eval  # noqa: E402


def build_report() -> dict:
    ocr_cases = []
    for name, case in ocr_benchmark.CASES.items():
        c = ocr_benchmark.cer(case["reference"], case["hypothesis"])
        w = ocr_benchmark.wer(case["reference"], case["hypothesis"])
        ocr_cases.append({
            "script": name,
            "cer": round(c, 4),
            "wer": round(w, 4),
            "max_cer": case["max_cer"],
            "max_wer": case["max_wer"],
            "pass": c <= case["max_cer"] and w <= case["max_wer"],
        })
    translation_report, translation_errors = translation_eval.evaluate()
    manifest_path = ROOT / "corpus/quality_manifest.json"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    golden = json.loads((ROOT / "tools/visual_golden.json").read_text(encoding="utf-8"))
    return {
        "schema": 1,
        "stage": 78,
        "ocr": {
            "engine_matrix": {
                "latin": "mlkit-latin-bundled (ready)",
                "arabic_persian": "PP-OCR ONNX/Tesseract candidates (gated, not measured on device)",
                "cyrillic": "PP-OCR East Slavic/Tesseract candidates (gated, not measured on device)",
            },
            "fixtures": ocr_cases,
            "all_pass": all(case["pass"] for case in ocr_cases),
            "note": "deterministic normalization fixtures + corpus gates; real-device OCR CER/WER remains device-lab gate",
        },
        "translation": {
            **translation_report,
            "all_pass": not translation_errors,
            "errors": translation_errors,
            "note": "fixture pairs en<->fa, en->ru, pivot fa->ru; human adequacy rubric remains gate",
        },
        "corpus": {
            "manifest_cases": len(manifest.get("cases", manifest if isinstance(manifest, list) else [])),
            "gate": "recall>=0.92, char_accuracy>=0.97, IoU>=0.8, human adequacy median>=4",
        },
        "performance": {
            "watcher_hour": perf_gate.simulate_watcher_hour(3600),
            "soak": perf_gate.simulate_soak(),
            "apk_baseline_bytes": perf_gate.BASELINE_APK_BYTES,
        },
        "visual_golden": {
            "artifact_count": golden.get("artifact_count"),
            "reason": golden.get("reason"),
        },
    }


def summary_markdown(report: dict) -> str:
    ocr = ", ".join(f"{c['script']} CER={c['cer']:.3f}/WER={c['wer']:.3f}" for c in report["ocr"]["fixtures"])
    tr = report["translation"]
    return "\n".join([
        "### Tarjomak stage-78 benchmark summary",
        f"- OCR fixtures: {ocr} — {'PASS' if report['ocr']['all_pass'] else 'FAIL'}",
        f"- Translation fixtures: cases={tr['cases']} char-F1={tr['mean_char_f1']:.2f} "
        f"token={tr['token_preservation']:.2f} numeric={tr['numeric_preservation']:.2f} — "
        f"{'PASS' if tr['all_pass'] else 'FAIL'}",
        f"- Corpus manifest cases: {report['corpus']['manifest_cases']}",
        f"- Visual golden snapshots: {report['visual_golden']['artifact_count']}",
        f"- Watcher hour simulation: suggestions={report['performance']['watcher_hour']['suggestions_shown']} "
        f"polling={report['performance']['watcher_hour']['polling_loops']} wakelocks={report['performance']['watcher_hour']['wakelocks']}",
        "- Honest gate: real-device OCR/MT accuracy and human adequacy review remain device-lab/release gates.",
        "",
    ])


def self_test() -> None:
    report = build_report()
    assert report["ocr"]["all_pass"] and report["translation"]["all_pass"]
    assert "PASS" in summary_markdown(report)
    print("benchmark report self-test OK")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--out")
    parser.add_argument("--summary-out")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    report = build_report()
    text = json.dumps(report, ensure_ascii=False, indent=2) + "\n"
    if args.out:
        out = pathlib.Path(args.out)
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(text, encoding="utf-8")
    if args.summary_out:
        pathlib.Path(args.summary_out).write_text(summary_markdown(report), encoding="utf-8")
    print(text)
    if not report["ocr"]["all_pass"] or not report["translation"]["all_pass"]:
        print("benchmark gates FAILED")
        sys.exit(1)
    print("benchmark report OK")


if __name__ == "__main__":
    main()
