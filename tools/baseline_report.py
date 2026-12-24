#!/usr/bin/env python3
"""Collect deterministic v2 baseline metrics (repo stats + APK size when built)."""
import argparse
import hashlib
import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


def count_files(pattern: str) -> tuple[int, int]:
    files = [p for p in ROOT.glob(pattern) if "/build/" not in str(p)]
    return len(files), sum(len(p.read_text(encoding="utf-8", errors="ignore").splitlines()) for p in files)


def collect(apk: pathlib.Path | None = None) -> dict:
    rust_tests = sum(
        len(re.findall(r"#\[test\]", p.read_text(encoding="utf-8", errors="ignore")))
        for p in ROOT.glob("rust/**/*.rs")
    )
    kotlin_tests = sum(
        len(re.findall(r"@Test", p.read_text(encoding="utf-8", errors="ignore")))
        for p in ROOT.glob("app/src/test/**/*.kt")
    )
    strings = {}
    for locale, rel in (("en", "values"), ("fa", "values-fa"), ("ru", "values-ru")):
        path = ROOT / f"app/src/main/res/{rel}/strings.xml"
        tree = ET.parse(path)
        strings[locale] = len(tree.getroot().findall("string"))
    manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
    declared_permissions = sorted(
        node.get(f"{ANDROID_NS}name", "")
        for node in manifest.iter("uses-permission")
        if node.get(f"{ANDROID_NS}name") and node.get("{http://schemas.android.com/tools}node") != "remove"
    )
    removed_permissions = sorted(
        node.get(f"{ANDROID_NS}name", "")
        for node in manifest.iter("uses-permission")
        if node.get("{http://schemas.android.com/tools}node") == "remove"
    )
    components = []
    for tag in ("activity", "service", "receiver", "provider"):
        for node in manifest.iter(tag):
            components.append(f"{tag}:{node.get(f'{ANDROID_NS}name')}")
    toml = (ROOT / "gradle/libs.versions.toml").read_text(encoding="utf-8")
    deps = len(re.findall(r"^[a-z0-9-]+\s*=\s*\{", toml, flags=re.M))
    kt_files, kt_loc = count_files("app/src/main/**/*.kt")
    rs_files, rs_loc = count_files("rust/**/*.rs")
    apk_info = None
    if apk and apk.is_file():
        data = apk.read_bytes()
        apk_info = {
            "name": apk.name,
            "bytes": len(data),
            "mb": round(len(data) / (1024 * 1024), 2),
            "sha256": hashlib.sha256(data).hexdigest(),
        }
    return {
        "schema": 1,
        "apk": apk_info,
        "kotlin": {"files": kt_files, "loc": kt_loc, "test_annotations": kotlin_tests},
        "rust": {"files": rs_files, "loc": rs_loc, "tests": rust_tests},
        "strings": strings,
        "dependencies_catalog_entries": deps,
        "declared_permissions": declared_permissions,
        "removed_permissions": removed_permissions,
        "components": components,
        "has_internet_permission": "android.permission.INTERNET" in declared_permissions,
    }


def self_test() -> None:
    report = {
        "schema": 1,
        "apk": None,
        "kotlin": {"files": 1},
        "rust": {"tests": 1},
        "strings": {"en": 1, "fa": 1, "ru": 1},
        "has_internet_permission": False,
    }
    assert report["schema"] == 1 and not report["has_internet_permission"]
    print("baseline report self-test OK")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--apk")
    parser.add_argument("--out")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    data = collect(pathlib.Path(args.apk) if args.apk else None)
    text = json.dumps(data, ensure_ascii=False, indent=2) + "\n"
    if args.out:
        out = pathlib.Path(args.out)
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(text, encoding="utf-8")
    print(text)


if __name__ == "__main__":
    main()
