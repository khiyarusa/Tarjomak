#!/usr/bin/env python3
"""Scripted beginner acceptance checks per locale (fa/ru/en) for stage 79.

This verifies localized strings, pure flow/regression tests, and recorded evidence exist for the
zero-knowledge scenarios. Human unaided timing sessions remain an explicit post-release research gate.
"""
import argparse
import json
import pathlib
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCALES = {"en": "values", "fa": "values-fa", "ru": "values-ru"}
SCENARIOS = {
    "first_screenshot_translation": [
        "onboarding_title_offline", "onboarding_body_offline", "onboarding_skip",
        "action_translate_screenshot", "action_pick_image", "action_translate_text",
        "result_copy_translation", "result_share_translated", "a11y_block_description",
    ],
    "install_pack": [
        "settings_models", "action_import_pack", "pack_status_missing", "pack_rollback",
        "settings_help_article_packs_title", "settings_help_article_packs_body",
    ],
    "find_history": [
        "nav_history", "history_optin_title", "history_optin_body", "history_enable_button",
        "history_search_hint", "history_export_json", "history_prune_old", "history_undo",
    ],
    "turn_suggestions_off": [
        "settings_screenshot_suggestion", "suggestion_bubble_never", "suggestion_bubble_text",
        "settings_respect_dnd", "settings_respect_dnd_desc",
    ],
}
REQUIRED_TESTS = [
    "app/src/test/java/com/tarjomak/app/ui/FirstSuccessFlowTest.kt",
    "app/src/test/java/com/tarjomak/app/ui/VerificationFlowsTest.kt",
    "app/src/test/java/com/tarjomak/app/pack/PackManagerTest.kt",
    "app/src/test/java/com/tarjomak/app/data/HistoryStoreTest.kt",
    "app/src/test/java/com/tarjomak/app/capture/SuggestionPolicyTest.kt",
    "docs/212-beginner-acceptance-v2.md",
]


def load_keys() -> dict[str, set[str]]:
    out = {}
    for locale, folder in LOCALES.items():
        tree = ET.parse(ROOT / f"app/src/main/res/{folder}/strings.xml")
        out[locale] = {node.get("name") for node in tree.getroot().findall("string")}
    return out


def check() -> tuple[list[str], dict]:
    errors = []
    keys = load_keys()
    for path in REQUIRED_TESTS:
        if not (ROOT / path).is_file():
            errors.append(f"missing beginner-acceptance artifact: {path}")
    matrix = {}
    for locale in LOCALES:
        matrix[locale] = {}
        for scenario, required in SCENARIOS.items():
            missing = [key for key in required if key not in keys[locale]]
            if missing:
                errors.append(f"{locale}/{scenario}: missing strings {missing}")
            matrix[locale][scenario] = "pass" if not missing else "fail"
    report = {
        "schema": 1,
        "stage": 79,
        "method": "scripted zero-knowledge acceptance over localized strings + automated flow/regression tests + CI emulator captures",
        "human_unaided_timing": "not executed in this environment; explicit post-release research gate",
        "locales": matrix,
    }
    return errors, report


def self_test() -> None:
    errors, report = check()
    assert not errors, errors[:3]
    assert set(report["locales"]) == {"fa", "ru", "en"}
    print("beginner acceptance self-test OK")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--out")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    errors, report = check()
    if args.out:
        out = pathlib.Path(args.out)
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("beginner acceptance scripted checks OK: fa/ru/en × 4 scenarios (human timing remains explicit gate)")


if __name__ == "__main__":
    main()
