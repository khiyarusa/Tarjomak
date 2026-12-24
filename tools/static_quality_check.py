#!/usr/bin/env python3
"""Lightweight static quality audit: hardcoded strings, stubs/logs, forbidden SDKs, line endings."""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
APP_KT = ROOT / "app/src/main/java"
RUST = ROOT / "rust/tarjomak-core/src"
FORBIDDEN_IMPORTS = (
    "com.google.firebase",
    "com.google.android.gms.ads",
    "com.appsflyer",
    "com.facebook.appevents",
    "io.sentry",
    "com.adjust.sdk",
    "com.google.android.gms.analytics",
)
UI_DIRS = [
    ROOT / "app/src/main/java/com/tarjomak/app/ui",
]


def audit() -> list[str]:
    errors = []
    kt_files = sorted(APP_KT.rglob("*.kt"))
    if len(kt_files) < 50:
        errors.append(f"unexpectedly few Kotlin files: {len(kt_files)}")
    for path in kt_files:
        rel = path.relative_to(ROOT)
        text = path.read_text(encoding="utf-8")
        if "\r\n" in text:
            errors.append(f"{rel}: CRLF line endings")
        if not text.endswith("\n"):
            errors.append(f"{rel}: missing trailing newline")
        if re.search(r"\b(TODO|FIXME)\b", text):
            errors.append(f"{rel}: TODO/FIXME marker in production code")
        if "println(" in text or "System.out." in text:
            errors.append(f"{rel}: debug println in production code")
        if re.search(r"\bLog\.[dviwe]\(", text):
            errors.append(f"{rel}: Android Log call in production code")
        for needle in FORBIDDEN_IMPORTS:
            if needle in text:
                errors.append(f"{rel}: forbidden analytics/ad SDK import {needle}")
        # Hardcoded user-visible Text("...") in UI screens (allow short glyphs/separators only).
        if any(path.is_relative_to(d) for d in UI_DIRS):
            for match in re.finditer(r'(?<![A-Za-z0-9_])Text\(\s*"([^"]+)"', text):
                literal = match.group(1)
                if literal not in ("Aa",) and any(ch.isalpha() for ch in literal):
                    errors.append(f"{rel}: hardcoded Text literal {literal!r}")
    for path in sorted(RUST.rglob("*.rs")):
        rel = path.relative_to(ROOT)
        text = path.read_text(encoding="utf-8")
        if "\r\n" in text:
            errors.append(f"{rel}: CRLF line endings")
        if re.search(r"\b(TODO|FIXME)\b", text):
            errors.append(f"{rel}: TODO/FIXME marker")
    manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
    if '<uses-permission android:name="android.permission.INTERNET" tools:node="remove"' not in manifest:
        errors.append("manifest missing explicit INTERNET removal")
    if (ROOT / "tools/visual_golden.json").is_file() is False:
        errors.append("visual golden file missing")
    return errors


def self_test() -> None:
    errors = audit()
    assert errors == [], errors[:5]
    print("static quality check self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    errors = audit()
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    kt_count = len(list(APP_KT.rglob("*.kt")))
    rust_count = len(list(RUST.rglob("*.rs")))
    print(f"static quality audit OK ({kt_count} Kotlin files, {rust_count} Rust core files)")


if __name__ == "__main__":
    main()
