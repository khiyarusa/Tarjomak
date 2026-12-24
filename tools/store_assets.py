#!/usr/bin/env python3
"""Assemble fa/ru/en store listing assets from CI emulator screenshots + listing docs."""
import argparse
import hashlib
import json
import pathlib
import re
import shutil
import struct
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCALES = ("fa", "ru", "en")


def png_size(data: bytes) -> tuple[int, int]:
    if len(data) < 24 or data[:8] != b"\x89PNG\r\n\x1a\n" or data[12:16] != b"IHDR":
        raise ValueError("not a PNG")
    width, height = struct.unpack(">II", data[16:24])
    return width, height


def collect(screens_dir: pathlib.Path, out_dir: pathlib.Path) -> dict:
    found: dict[str, list[pathlib.Path]] = {locale: [] for locale in LOCALES}
    for path in sorted(screens_dir.rglob("*.png")):
        match = re.search(r"emulator-(\d+)-(fa|ru|en)(?:-[a-z0-9-]+)?\.png$", path.name)
        if match:
            found[match.group(2)].append(path)
    assets = []
    missing = []
    (out_dir / "store-listings").mkdir(parents=True, exist_ok=True)
    for locale in LOCALES:
        listing_src = ROOT / f"docs/store-listing-{locale}.md"
        if listing_src.is_file():
            shutil.copy2(listing_src, out_dir / "store-listings" / f"{locale}.md")
        candidates = sorted(
            found[locale],
            key=lambda p: (
                -int(re.search(r"emulator-(\d+)-", p.name).group(1)),
                0 if p.name.endswith("-home.png") else 1,
                p.name,
            ),
        )
        if not candidates:
            missing.append(locale)
            continue
        source = candidates[0]
        data = source.read_bytes()
        width, height = png_size(data)
        locale_dir = out_dir / "screenshots" / locale
        locale_dir.mkdir(parents=True, exist_ok=True)
        target = locale_dir / "home.png"
        target.write_bytes(data)
        assets.append({
            "locale": locale,
            "file": str(target.relative_to(out_dir)),
            "source": source.name,
            "width": width,
            "height": height,
            "bytes": len(data),
            "sha256": hashlib.sha256(data).hexdigest(),
            "origin": "GitHub Actions Android emulator (CI), not physical device",
        })
    if missing:
        raise SystemExit(f"missing emulator screenshots for locales: {missing}")
    unique_hashes = {a["sha256"] for a in assets}
    if len(unique_hashes) != len(LOCALES):
        raise SystemExit("identical screenshots across locales: locale switch likely failed")
    manifest = {
        "schema": 1,
        "stage": 78,
        "locales": list(LOCALES),
        "assets": assets,
        "note": "Home screens captured on CI Android emulator after dismissing onboarding; store copy from docs/store-listing-*.md. Physical-device store screenshot review remains a release gate.",
    }
    (out_dir / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return manifest


def self_test() -> None:
    # Minimal PNG signature + IHDR width/height = 360x640.
    fake = b"\x89PNG\r\n\x1a\n" + b"\x00\x00\x00\x0dIHDR" + struct.pack(">II", 360, 640)
    assert png_size(fake) == (360, 640)
    try:
        png_size(b"not-a-png")
        raise AssertionError("invalid PNG accepted")
    except ValueError:
        pass
    assert re.search(r"emulator-(\d+)-(fa|ru|en)(?:-[a-z0-9-]+)?\.png$", "emulator-35-fa.png")
    print("store assets self-test OK")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("--screenshots")
    parser.add_argument("--out", default=str(ROOT / "build/store-assets"))
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    if not args.screenshots:
        parser.error("--screenshots is required")
    manifest = collect(pathlib.Path(args.screenshots), pathlib.Path(args.out))
    print(f"store assets: {len(manifest['assets'])} locales -> {args.out}")


if __name__ == "__main__":
    main()
