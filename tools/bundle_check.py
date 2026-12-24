#!/usr/bin/env python3
"""Validate distribution bundle metadata and docs."""
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent


def validate(data: dict) -> list[str]:
    errors = []
    if data.get("schema") != 1:
        errors.append("schema must be 1")
    bundles = {b.get("id"): b for b in data.get("bundles", [])}
    for required in ("lite", "full"):
        if required not in bundles:
            errors.append(f"missing bundle: {required}")
    lite = bundles.get("lite", {})
    if lite.get("includesModelPacks") is not False:
        errors.append("lite must not include model packs")
    if lite.get("maxApkMb", 999) > 45:
        errors.append("lite gate must be <=45 MB")
    full = bundles.get("full", {})
    if full.get("includesModelPacks") is not True or not full.get("requiredPacks"):
        errors.append("full must include packs list")
    if full.get("maxApkMb", 999) > 95:
        errors.append("full gate must be <=95 MB")
    return errors


def self_test() -> None:
    good = {
        "schema": 1,
        "bundles": [
            {"id": "lite", "includesModelPacks": False, "maxApkMb": 45},
            {"id": "full", "includesModelPacks": True, "requiredPacks": ["en-fa"], "maxApkMb": 95},
        ],
    }
    assert validate(good) == []
    assert validate({"schema": 1, "bundles": []}) != []
    print("bundle check self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    data = json.loads((ROOT / "models/bundles.json").read_text(encoding="utf-8"))
    errors = validate(data)
    if not (ROOT / "docs/distribution-bundles.md").is_file():
        errors.append("missing distribution-bundles.md")
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("distribution bundles metadata OK")


if __name__ == "__main__":
    main()
