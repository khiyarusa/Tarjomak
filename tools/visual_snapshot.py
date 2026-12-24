#!/usr/bin/env python3
"""Generate CI visual-spec snapshot SVG set (screens x fa/ru/en x light/dark x font scale).

These are deterministic design-token/localization snapshots rendered on GitHub Actions for
visual diff/QA; they are not claimed as physical-device screenshots.
"""
import argparse
import hashlib
import html
import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCALES = {
    "en": ROOT / "app/src/main/res/values/strings.xml",
    "fa": ROOT / "app/src/main/res/values-fa/strings.xml",
    "ru": ROOT / "app/src/main/res/values-ru/strings.xml",
}
SCREENS = [
    ("home", "nav_home", ["home_title", "home_subtitle", "action_translate_screenshot", "action_pick_image", "action_translate_text"]),
    ("onboarding1", "onboarding_title_offline", ["onboarding_body_offline", "onboarding_skip", "onboarding_next"]),
    ("onboarding2", "onboarding_title_suggestion", ["onboarding_body_suggestion", "onboarding_skip", "onboarding_next"]),
    ("onboarding3", "onboarding_title_sample", ["onboarding_body_sample", "onboarding_skip", "onboarding_start"]),
    ("settings", "settings_title", ["settings_language", "settings_privacy", "settings_appearance", "settings_about"]),
    ("history", "nav_history", ["history_optin_title", "history_optin_body", "history_enable_button"]),
    ("glossary", "nav_glossary", ["glossary_empty_title", "glossary_empty_body", "glossary_add"]),
    ("result", "result_title", ["result_original_label", "result_translation_label", "result_share_translated"]),
    ("text_translate", "text_translate_title", ["text_input_hint", "text_translate_action", "text_translate_title"]),
    ("crop", "crop_title", ["crop_hint", "crop_translate_regions", "crop_clear"]),
    ("batch", "batch_title", ["batch_choose", "batch_results_title", "batch_empty"]),
    ("privacy", "privacy_dashboard_title", ["privacy_permissions_title", "privacy_delete_button", "privacy_diagnostics_title"]),
    ("language_picker", "language_picker_title", ["language_picker_quality_note", "language_picker_status_ready", "language_picker_status_planned"]),
    ("packs", "settings_models", ["pack_status_missing", "action_import_pack", "pack_rollback"]),
    ("about", "settings_about", ["settings_about_version", "quality_note", "about_creator"]),
    ("component_gallery", "gallery_title", ["gallery_spacing_note", "gallery_primary", "gallery_loading"]),
    ("suggestion_bubble", "suggestion_bubble_text", ["suggestion_notification_body", "action_translate", "action_dismiss"]),
    ("reader", "result_title", ["result_original_label", "result_translation_label", "result_copy_translation"]),
    ("settings_search", "settings_search_hint", ["settings_language_desc", "settings_help", "settings_section_translation"]),
    ("history_active", "nav_history", ["history_storage_usage", "history_export_json", "history_prune_old"]),
    ("glossary_active", "nav_glossary", ["glossary_active_chip", "glossary_search_hint", "glossary_conflict_replace"]),
]


def load_strings() -> dict[str, dict[str, str]]:
    out = {}
    for locale, path in LOCALES.items():
        tree = ET.parse(path)
        out[locale] = {
            node.get("name"): "".join(node.itertext()).strip()
            for node in tree.getroot().findall("string")
        }
    return out


def load_palettes() -> dict[str, dict[str, str]]:
    text = (ROOT / "app/src/main/java/com/tarjomak/app/ui/theme/DesignTokens.kt").read_text(encoding="utf-8")
    palettes = {}
    for name in ("Light", "Dark"):
        match = re.search(rf"val {name} = TarjomakPalette\((.*?)\n    \)", text, re.S)
        block = match.group(1) if match else ""
        values = dict(re.findall(r"(\w+) = 0x([0-9A-Fa-f]{8})", block))
        palettes[name.lower()] = values
    fallback = {"primary": "FF00695C", "onPrimary": "FFFFFFFF", "secondary": "FFA85B16",
                "background": "FFFFFBF4", "onBackground": "FF1B2422", "surface": "FFFFFFFF",
                "onSurface": "FF17201E", "surfaceVariant": "FFE3EFEC", "onSurfaceVariant": "FF3F4D49"}
    for key in ("light", "dark"):
        for k, v in fallback.items():
            palettes.setdefault(key, {}).setdefault(k, v)
    return palettes


def color(value: str) -> str:
    return "#" + value[-6:]


def render_svg(screen_id: str, title: str, lines: list[str], locale: str, theme: str,
               font_scale: float, palette: dict[str, str]) -> str:
    rtl = locale == "fa"
    direction = "rtl" if rtl else "ltr"
    anchor = "end" if rtl else "start"
    x_text = 338 if rtl else 22
    bg = color(palette["background"])
    surface = color(palette["surface"])
    primary = color(palette["primary"])
    on_primary = color(palette["onPrimary"])
    on_bg = color(palette["onBackground"])
    on_surface = color(palette["onSurface"])
    variant = color(palette["surfaceVariant"])
    secondary = color(palette["secondary"])
    parts = [
        f'<svg xmlns="http://www.w3.org/2000/svg" width="360" height="640" viewBox="0 0 360 640">',
        f'<g direction="{direction}">',
        f'<rect width="360" height="640" fill="{bg}"/>',
        f'<defs><linearGradient id="hdr" x1="0" y1="0" x2="1" y2="1">'
        f'<stop offset="0%" stop-color="{primary}"/><stop offset="100%" stop-color="{secondary}"/>'
        f'</linearGradient></defs>',
        f'<rect x="16" y="20" width="328" height="150" rx="24" fill="url(#hdr)"/>',
        f'<text x="{x_text}" y="72" text-anchor="{anchor}" font-family="Vazirmatn,DejaVu Sans,sans-serif" '
        f'font-size="{int(26*font_scale)}" font-weight="700" fill="{on_primary}">{html.escape(title)}</text>',
        f'<text x="{x_text}" y="104" text-anchor="{anchor}" font-family="Vazirmatn,DejaVu Sans,sans-serif" '
        f'font-size="{int(12*font_scale)}" fill="{on_primary}" opacity="0.9">{html.escape(screen_id)} · {locale} · {theme}</text>',
    ]
    y = 202
    for index, line in enumerate(lines[:4]):
        height = 82 + (16 if font_scale > 1.1 else 0)
        parts.append(f'<rect x="16" y="{y}" width="328" height="{height}" rx="22" fill="{surface}" stroke="{variant}" stroke-width="1"/>')
        parts.append(f'<text x="{x_text}" y="{y + 34}" text-anchor="{anchor}" font-family="Vazirmatn,DejaVu Sans,sans-serif" '
                     f'font-size="{int(14*font_scale)}" fill="{on_surface}">{html.escape(line[:52])}</text>')
        if index == 0:
            parts.append(f'<rect x="{16 if rtl else 16}" y="{y + 48}" width="120" height="24" rx="12" fill="{primary}"/>')
        y += height + 12
        if y > 520:
            break
    # bottom navigation
    nav = ["nav_home", "nav_history", "nav_glossary", "nav_settings"]
    strings = load_strings()[locale]
    for i, key in enumerate(nav):
        nx = 28 + i * 86
        fill = primary if i == 0 else color(palette["onSurfaceVariant"])
        parts.append(f'<circle cx="{nx + 16}" cy="590" r="5" fill="{fill}"/>')
        parts.append(f'<text x="{nx + 16}" y="614" text-anchor="middle" font-family="Vazirmatn,DejaVu Sans,sans-serif" '
                     f'font-size="10" fill="{fill}">{html.escape(strings.get(key, key))}</text>')
    parts.append('</g></svg>')
    return "\n".join(parts)


def generate(out_dir: pathlib.Path) -> dict:
    strings = load_strings()
    palettes = load_palettes()
    out_dir.mkdir(parents=True, exist_ok=True)
    count = 0
    for screen_id, title_key, body_keys in SCREENS:
        for locale in ("fa", "ru", "en"):
            for theme in ("light", "dark"):
                for font_scale in (1.0, 1.3, 1.6, 2.0):
                    title = strings[locale].get(title_key, title_key)
                    lines = [strings[locale].get(key, key) for key in body_keys]
                    svg = render_svg(screen_id, title, lines, locale, theme, font_scale, palettes[theme])
                    name = f"{screen_id}-{locale}-{theme}-{str(font_scale).replace('.', '_')}x.svg"
                    (out_dir / name).write_text(svg, encoding="utf-8")
                    count += 1
    manifest = {
        "generator": "tools/visual_snapshot.py",
        "kind": "design-token/localization SVG snapshots (non-device)",
        "screens": len(SCREENS),
        "locales": ["fa", "ru", "en"],
        "themes": ["light", "dark"],
        "fontScales": [1.0, 1.3, 1.6, 2.0],
        "viewport": "360x640 small-phone",
        "artifacts": count,
    }
    (out_dir / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return manifest


def self_test() -> None:
    strings = load_strings()
    palettes = load_palettes()
    svg_fa = render_svg("home", strings["fa"].get("nav_home", "خانه"), ["الف"], "fa", "light", 1.0, palettes["light"])
    svg_en = render_svg("home", strings["en"].get("nav_home", "Home"), ["A"], "en", "light", 1.0, palettes["light"])
    assert 'direction="rtl"' in svg_fa
    assert 'direction="rtl"' not in svg_en
    assert "Vazirmatn" in svg_fa
    print("visual snapshot self-test OK")


GOLDEN_PATH = ROOT / "tools/visual_golden.json"


def output_hashes(out_dir: pathlib.Path) -> dict[str, str]:
    hashes = {}
    for path in sorted(out_dir.glob("*.svg")):
        hashes[path.name] = hashlib.sha256(path.read_bytes()).hexdigest()
    return hashes


def approve_golden(out_dir: pathlib.Path, reason: str) -> None:
    if not reason.strip():
        raise SystemExit("--approve-golden requires a non-empty reason")
    data = {
        "schema": 1,
        "reason": reason.strip(),
        "artifact_count": len(output_hashes(out_dir)),
        "files": output_hashes(out_dir),
    }
    GOLDEN_PATH.write_text(json.dumps(data, ensure_ascii=False, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    print(f"visual golden approved ({data['artifact_count']} files): {data['reason']}")


def check_golden(out_dir: pathlib.Path) -> list[str]:
    if not GOLDEN_PATH.is_file():
        return [f"missing golden file: {GOLDEN_PATH}"]
    golden = json.loads(GOLDEN_PATH.read_text(encoding="utf-8"))
    expected = golden.get("files", {})
    actual = output_hashes(out_dir)
    errors = []
    missing = sorted(set(expected) - set(actual))
    extra = sorted(set(actual) - set(expected))
    changed = sorted(name for name in set(expected) & set(actual) if expected[name] != actual[name])
    if missing:
        errors.append(f"missing snapshots: {missing[:5]} (+{max(0, len(missing) - 5)})")
    if extra:
        errors.append(f"unexpected snapshots: {extra[:5]} (+{max(0, len(extra) - 5)})")
    if changed:
        errors.append(f"changed snapshots: {changed[:5]} (+{max(0, len(changed) - 5)})")
    if golden.get("artifact_count") != len(actual):
        errors.append(f"artifact count {len(actual)} != golden {golden.get('artifact_count')}")
    if not golden.get("reason"):
        errors.append("golden approval reason is missing")
    if errors:
        errors.append("visual golden diff requires review; run `python3 tools/visual_snapshot.py --out build/visual-snapshots --approve-golden \"reason\"` after reviewing fa/ru/en screenshots")
    else:
        print(f"visual golden OK ({len(actual)} snapshots; reason: {golden.get('reason')})")
    return errors


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--out", default=str(ROOT / "build/visual-snapshots"))
    parser.add_argument("--approve-golden", metavar="REASON")
    parser.add_argument("--check-golden", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    out_dir = pathlib.Path(args.out)
    manifest = generate(out_dir)
    print(f"visual snapshots: {manifest['artifacts']} artifacts -> {args.out}")
    if args.approve_golden:
        approve_golden(out_dir, args.approve_golden)
    if args.check_golden:
        errors = check_golden(out_dir)
        if errors:
            print("\n".join(errors))
            raise SystemExit(1)


if __name__ == "__main__":
    main()
