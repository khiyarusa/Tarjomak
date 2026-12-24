#!/usr/bin/env python3
"""Verify store/direct release support docs exist and contain required disclosures."""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
REQUIRED = [
    "docs/store-listing-fa.md",
    "docs/store-listing-en.md",
    "docs/store-listing-ru.md",
    "docs/privacy-policy-fa.md",
    "docs/privacy-policy-en.md",
    "docs/privacy-policy-ru.md",
    "docs/support-faq.md",
    "docs/screenshots-plan.md",
]


def self_test() -> None:
    assert "docs/store-listing-fa.md" in REQUIRED
    assert "privacy" in REQUIRED[3]
    print("listing check self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    errors = []
    for rel in REQUIRED:
        path = ROOT / rel
        if not path.is_file() or path.stat().st_size < 100:
            errors.append(f"missing or too small: {rel}")
    for policy in ("docs/privacy-policy-fa.md", "docs/privacy-policy-en.md", "docs/privacy-policy-ru.md"):
        text = (ROOT / policy).read_text(encoding="utf-8").lower() if (ROOT / policy).exists() else ""
        if "internet" not in text and "интернет" not in text and "اینترنت" not in text:
            errors.append(f"{policy}: missing no-internet disclosure")
        if "history" not in text and "история" not in text and "تاریخچه" not in text:
            errors.append(f"{policy}: missing history disclosure")
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("release listing/support docs OK")


if __name__ == "__main__":
    main()
