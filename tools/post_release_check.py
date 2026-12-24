#!/usr/bin/env python3
"""Check post-release watch/hotfix docs and roadmap triage are present."""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
REQUIRED_FILES = [
    "docs/post-release-watch.md",
    "docs/roadmap-v1.1.md",
    ".github/ISSUE_TEMPLATE/bug_report.yml",
]
REQUIRED_SECTIONS = {
    "docs/post-release-watch.md": ["Monitoring", "Hotfix protocol", "Rollback"],
    "docs/roadmap-v1.1.md": ["P0", "P1", "P2"],
}


def validate(files: dict[str, str]) -> list[str]:
    errors = []
    for name in REQUIRED_FILES:
        if name not in files or len(files[name]) < 100:
            errors.append(f"missing/small: {name}")
            continue
        for section in REQUIRED_SECTIONS.get(name, []):
            if section.lower() not in files[name].lower():
                errors.append(f"{name}: missing section {section}")
    return errors


def self_test() -> None:
    assert validate({}) != []
    good = {name: "x" * 200 + " Monitoring Hotfix protocol Rollback P0 P1 P2" for name in REQUIRED_FILES}
    assert validate(good) == []
    print("post-release check self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    files = {}
    for name in REQUIRED_FILES:
        path = ROOT / name
        if path.is_file():
            files[name] = path.read_text(encoding="utf-8")
    errors = validate(files)
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("post-release watch docs OK")


if __name__ == "__main__":
    main()
