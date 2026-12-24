#!/usr/bin/env python3
"""Validate the 120+ screenshot corpus manifest and OCR/MT release gates."""
import argparse
import json
import pathlib
import sys

DOMAINS = {
    "messaging", "game", "shopping", "banking-dummy", "study", "settings",
    "maps", "social", "news", "document", "menu", "sign",
}
DIRECTIONS = {"en->fa", "fa->en", "en->ru", "ru->en"}
THEMES = {"light", "dark"}
FONT_SCALES = {1.0, 1.3, 2.0}
MIN_CASES = 120


def validate_manifest(manifest: dict) -> list[str]:
    errors = []
    cases = manifest.get("cases", [])
    if len(cases) < MIN_CASES:
        errors.append(f"expected >= {MIN_CASES} cases, got {len(cases)}")
    ids = set()
    domains = set()
    directions = set()
    themes = set()
    fonts = set()
    for case in cases:
        cid = case.get("id")
        if not cid or cid in ids:
            errors.append(f"duplicate/invalid id: {cid}")
        ids.add(cid)
        domains.add(case.get("domain"))
        directions.add(case.get("direction"))
        themes.add(case.get("theme"))
        fonts.add(case.get("fontScale"))
        if not case.get("dummyData"):
            errors.append(f"{cid}: real/personal data marker is not allowed in committed manifest")
        if not case.get("imageWidth") or not case.get("imageHeight"):
            errors.append(f"{cid}: missing image dimensions")
    if not DOMAINS.issubset(domains):
        errors.append(f"missing domains: {sorted(DOMAINS - domains)}")
    if not DIRECTIONS.issubset(directions):
        errors.append(f"missing directions: {sorted(DIRECTIONS - directions)}")
    if not THEMES.issubset(themes):
        errors.append(f"missing themes: {sorted(THEMES - themes)}")
    if not FONT_SCALES.issubset(fonts):
        errors.append(f"missing font scales: {sorted(FONT_SCALES - fonts)}")
    if not any(c.get("mixedBidi") for c in cases):
        errors.append("no mixed bidi cases")
    if not any(c.get("tinyFont") for c in cases):
        errors.append("no tiny font cases")
    return errors


def validate_report(manifest: dict, report: dict) -> list[str]:
    errors = []
    gates = manifest.get("ocrGates", {})
    mt = manifest.get("mtGates", {})
    ocr = report.get("ocr", {})
    if ocr.get("blockRecall", 0) < gates.get("blockRecall", 0.92):
        errors.append("OCR block recall below gate")
    if ocr.get("charAccuracy", 0) < gates.get("charAccuracy", 0.97):
        errors.append("OCR char accuracy below gate")
    if ocr.get("medianBoxIoU", 0) < gates.get("medianBoxIoU", 0.80):
        errors.append("OCR median box IoU below gate")
    mt_report = report.get("mt", {})
    if mt_report.get("humanAdequacyMedian", 0) < mt.get("humanAdequacyMedian", 4.0):
        errors.append("MT human adequacy median below gate")
    if mt_report.get("numericPreservation", 0) < mt.get("numericPreservation", 0.98):
        errors.append("MT numeric preservation below gate")
    return errors


def self_test() -> None:
    manifest = {
        "ocrGates": {"blockRecall": 0.92, "charAccuracy": 0.97, "medianBoxIoU": 0.80},
        "mtGates": {"humanAdequacyMedian": 4.0, "numericPreservation": 0.98},
    }
    good = {"ocr": {"blockRecall": 0.95, "charAccuracy": 0.985, "medianBoxIoU": 0.86},
            "mt": {"humanAdequacyMedian": 4.2, "numericPreservation": 0.99}}
    bad = {"ocr": {"blockRecall": 0.80, "charAccuracy": 0.90, "medianBoxIoU": 0.5},
           "mt": {"humanAdequacyMedian": 2.5, "numericPreservation": 0.8}}
    assert validate_report(manifest, good) == []
    assert len(validate_report(manifest, bad)) == 5
    print("corpus gate self-test OK")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--manifest")
    parser.add_argument("--report")
    parser.add_argument("--validate-manifest", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    if not args.manifest:
        parser.error("--manifest is required")
    manifest = json.loads(pathlib.Path(args.manifest).read_text(encoding="utf-8"))
    errors = validate_manifest(manifest)
    if args.report:
        report = json.loads(pathlib.Path(args.report).read_text(encoding="utf-8"))
        errors.extend(validate_report(manifest, report))
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print(f"corpus manifest OK: {len(manifest['cases'])} cases")


if __name__ == "__main__":
    main()
