#!/usr/bin/env python3
"""Verify fa/ru/en string parity and basic hard-coded text hygiene."""
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res"
LOCALES = {
    "en": RES / "values/strings.xml",
    "fa": RES / "values-fa/strings.xml",
    "ru": RES / "values-ru/strings.xml",
}
PLACEHOLDER = re.compile(r"%(\d+\$)?[sd]")

errors = []
keys_by_locale = {}
for locale, path in LOCALES.items():
    if not path.exists():
        errors.append(f"missing {path.relative_to(ROOT)}")
        continue
    try:
        tree = ET.parse(path)
    except ET.ParseError as exc:
        errors.append(f"{path.relative_to(ROOT)}: XML parse error: {exc}")
        continue
    keys = {}
    for node in tree.getroot().findall("string"):
        name = node.get("name")
        value = "".join(node.itertext()).strip()
        if not name:
            errors.append(f"{path.relative_to(ROOT)}: string without name")
            continue
        if not value:
            errors.append(f"{path.relative_to(ROOT)}: empty string {name}")
        keys[name] = sorted(PLACEHOLDER.findall(value))
    keys_by_locale[locale] = keys

if keys_by_locale:
    base_locale = "en"
    base = set(keys_by_locale.get(base_locale, {}))
    for locale, keys in keys_by_locale.items():
        missing = sorted(base - set(keys))
        extra = sorted(set(keys) - base)
        for name in missing:
            errors.append(f"{locale}: missing translation for {name}")
        for name in extra:
            errors.append(f"{locale}: extra key not in {base_locale}: {name}")
        if locale != base_locale:
            for name in sorted(base & set(keys)):
                if keys.get(name) != keys_by_locale[base_locale].get(name):
                    errors.append(f"{locale}: placeholder mismatch for {name}")

# Every R.string.* reference in Kotlin must exist in the base strings file.
known = set(keys_by_locale.get("en", {}))
for source in sorted((ROOT / "app/src/main/java").rglob("*.kt")):
    text = source.read_text(encoding="utf-8")
    for key in re.findall(r"R\.string\.([A-Za-z0-9_]+)", text):
        if key not in known:
            errors.append(f"{source.relative_to(ROOT)}: unknown R.string.{key}")

if errors:
    print("\n".join(errors))
    sys.exit(1)
print(f"i18n check OK ({len(known)} strings x {len(keys_by_locale)} locales)")
