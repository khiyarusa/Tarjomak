#!/usr/bin/env python3
"""Audit accessibility/localization invariants for fa/ru/en."""
import pathlib
import subprocess
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent


def check_xml_parity(paths: list[pathlib.Path]) -> list[str]:
    errors = []
    keysets = []
    for path in paths:
        if not path.is_file():
            errors.append(f"missing {path}")
            keysets.append(set())
            continue
        try:
            tree = ET.parse(path)
        except ET.ParseError as exc:
            errors.append(f"{path}: {exc}")
            keysets.append(set())
            continue
        keysets.append({node.get("name") for node in tree.getroot().findall("string")})
    if len(keysets) == 3:
        base = keysets[0]
        for index, keys in enumerate(keysets[1:], start=1):
            if keys != base:
                errors.append(f"locale {index} key mismatch: missing={sorted(base-keys)[:5]} extra={sorted(keys-base)[:5]}")
        if len(base) < 150:
            errors.append("too few strings for complete fa/ru/en UI")
    return errors


def audit() -> list[str]:
    errors = []
    res = ROOT / "app/src/main/res"
    errors += check_xml_parity([
        res / "values/strings.xml",
        res / "values-fa/strings.xml",
        res / "values-ru/strings.xml",
    ])
    required_files = [
        "app/src/main/res/font/vazirmatn.ttf",
        "app/src/main/assets/licenses/Vazirmatn-OFL.txt",
        "app/src/main/java/com/tarjomak/app/ui/accessibility/AccessibilityPolicy.kt",
        "app/src/main/java/com/tarjomak/app/ui/accessibility/LocalizedFormatting.kt",
        "app/src/main/java/com/tarjomak/app/ui/accessibility/TalkBackFlow.kt",
        "docs/contrast-audit-v2.md",
        "app/src/main/java/com/tarjomak/app/ui/theme/Theme.kt",
        "app/src/main/java/com/tarjomak/app/ui/result/ResultScreen.kt",
        "app/src/main/java/com/tarjomak/app/capture/SuggestionBubbleOverlay.kt",
        "docs/a11y-audit.md",
    ]
    for rel in required_files:
        if not (ROOT / rel).is_file():
            errors.append(f"missing a11y artifact: {rel}")
    policy = (ROOT / "app/src/main/java/com/tarjomak/app/ui/accessibility/AccessibilityPolicy.kt").read_text(encoding="utf-8")
    for needle in ["MIN_TOUCH_DP = 48", "MAX_FONT_SCALE = 2.0f", "REDUCED_MOTION_MAX_MS = 120"]:
        if needle not in policy:
            errors.append(f"AccessibilityPolicy missing {needle}")
    result_screen = (ROOT / "app/src/main/java/com/tarjomak/app/ui/result/ResultScreen.kt").read_text(encoding="utf-8")
    for needle in (
        "localizedBlockDescription(block",
        "a11y_block_description",
        "customActions = blockActions",
        "LocalLayoutDirection provides sourceDirection",
        "LocalLayoutDirection provides targetDirection",
        "LocalizedFormatting.formatNumber",
    ):
        if needle not in result_screen:
            errors.append(f"ResultScreen missing accessibility hook: {needle}")
    theme = (ROOT / "app/src/main/java/com/tarjomak/app/ui/theme/Theme.kt").read_text(encoding="utf-8")
    if "LocalReducedMotion" not in theme or "LocalHighContrast" not in theme:
        errors.append("Theme missing reduced-motion/high-contrast locals")
    bubble = (ROOT / "app/src/main/java/com/tarjomak/app/capture/SuggestionBubbleOverlay.kt").read_text(encoding="utf-8")
    for needle in ("reducedMotion", "contentDescription", "accessibilityLiveRegion", "minimumHeight = (48 * density)"):
        if needle not in bubble:
            errors.append(f"Bubble overlay missing accessibility hook: {needle}")
    strings_text = (ROOT / "app/src/main/res/values/strings.xml").read_text(encoding="utf-8")
    for needle in ("a11y_block_description", "a11y_block_original", "a11y_block_translation", "a11y_block_confidence", "a11y_suggestion_actions"):
        if needle not in strings_text:
            errors.append(f"strings missing localized accessibility key: {needle}")
    # No hardcoded English-only user strings in core screens (heuristic).
    for rel in ["app/src/main/java/com/tarjomak/app/ui/HistoryScreen.kt", "app/src/main/java/com/tarjomak/app/ui/GlossaryScreen.kt"]:
        text = (ROOT / rel).read_text(encoding="utf-8")
        if 'Text("' in text:
            errors.append(f"{rel}: hardcoded Text literal found")
    return errors


def self_test() -> None:
    assert check_xml_parity([
        ROOT / "app/src/main/res/values/strings.xml",
        ROOT / "app/src/main/res/values-fa/strings.xml",
        ROOT / "app/src/main/res/values-ru/strings.xml",
    ]) == []
    print("a11y audit self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    errors = audit()
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("accessibility/localization audit OK")


if __name__ == "__main__":
    main()
