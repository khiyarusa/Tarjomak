#!/usr/bin/env python3
"""WCAG AA contrast audit for the four Tarjomak palettes (light/dark/high-contrast)."""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
TOKENS = ROOT / "app/src/main/java/com/tarjomak/app/ui/theme/DesignTokens.kt"

TEXT_PAIRS = [
    ("onBackground", "background"),
    ("onSurface", "surface"),
    ("onPrimary", "primary"),
    ("onSecondary", "secondary"),
    ("onError", "error"),
    ("onSurfaceVariant", "surfaceVariant"),
    ("primary", "background"),
    ("primary", "surface"),
    ("secondary", "background"),
    ("onSurfaceVariant", "surface"),
]
NON_TEXT_PAIRS = [("outline", "background"), ("outline", "surface")]
MIN_TEXT = 4.5
MIN_NON_TEXT = 3.0


def luminance(color: int) -> float:
    r = (color >> 16) & 0xFF
    g = (color >> 8) & 0xFF
    b = color & 0xFF
    channels = []
    for value in (r, g, b):
        srgb = value / 255.0
        channels.append(srgb / 12.92 if srgb <= 0.03928 else ((srgb + 0.055) / 1.055) ** 2.4)
    return 0.2126 * channels[0] + 0.7152 * channels[1] + 0.0722 * channels[2]


def contrast(a: int, b: int) -> float:
    la, lb = luminance(a), luminance(b)
    hi, lo = max(la, lb), min(la, lb)
    return (hi + 0.05) / (lo + 0.05)


def parse_palettes() -> dict[str, dict[str, int]]:
    text = TOKENS.read_text(encoding="utf-8")

    def fields(block: str) -> dict[str, int]:
        return {name: int(value, 16) for name, value in re.findall(r"(\w+)\s*=\s*0x([0-9A-Fa-f]{8})", block)}

    light_match = re.search(r"val Light = TarjomakPalette\((.*?)\n    \)", text, re.S)
    dark_match = re.search(r"val Dark = TarjomakPalette\((.*?)\n    \)", text, re.S)
    assert light_match and dark_match, "palette blocks not found"
    light = fields(light_match.group(1))
    dark = fields(dark_match.group(1))
    hc_light_match = re.search(r"val HighContrastLight = Light\.copy\((.*?)\n    \)", text, re.S)
    hc_dark_match = re.search(r"val HighContrastDark = Dark\.copy\((.*?)\n    \)", text, re.S)
    hc_light = light | fields(hc_light_match.group(1))
    hc_dark = dark | fields(hc_dark_match.group(1))
    return {"light": light, "dark": dark, "hc-light": hc_light, "hc-dark": hc_dark}


def audit() -> tuple[list[tuple[str, str, str, float, float, bool]], list[str]]:
    rows = []
    errors = []
    for palette_name, palette in parse_palettes().items():
        for fg, bg in TEXT_PAIRS:
            ratio = contrast(palette[fg], palette[bg])
            ok = ratio >= MIN_TEXT
            rows.append((palette_name, fg, bg, ratio, MIN_TEXT, ok))
            if not ok:
                errors.append(f"{palette_name}: {fg} on {bg} = {ratio:.2f} < {MIN_TEXT}")
        for fg, bg in NON_TEXT_PAIRS:
            ratio = contrast(palette[fg], palette[bg])
            ok = ratio >= MIN_NON_TEXT
            rows.append((palette_name, fg, bg, ratio, MIN_NON_TEXT, ok))
            if not ok:
                errors.append(f"{palette_name}: {fg} on {bg} = {ratio:.2f} < {MIN_NON_TEXT}")
    return rows, errors


def self_test() -> None:
    assert contrast(0xFFFFFFFF, 0xFF000000) > 20
    assert contrast(0xFF777777, 0xFF777777) == 1.0
    rows, errors = audit()
    assert rows and not errors, errors
    print("contrast audit self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    rows, errors = audit()
    for palette, fg, bg, ratio, gate, ok in rows:
        print(f"{palette:8} {fg:18} on {bg:14} {ratio:5.2f}:1 (>= {gate}) {'OK' if ok else 'FAIL'}")
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print(f"contrast audit OK ({len(rows)} palette pairs, WCAG AA)")


if __name__ == "__main__":
    main()
