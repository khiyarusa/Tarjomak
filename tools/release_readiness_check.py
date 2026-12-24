#!/usr/bin/env python3
"""Check final stage evidence in PROGRESS and release readiness docs."""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent


def validate(progress: str, docs: set[str]) -> list[str]:
    errors = []
    for stage in range(69):
        key = f"| {stage:02d} |"
        if key not in progress:
            errors.append(f"PROGRESS missing stage {stage:02d} evidence row")
    for required in ("docs/release-readiness.md", "docs/post-release-watch.md", "docs/roadmap-v1.1.md"):
        if required not in docs:
            errors.append(f"missing release doc: {required}")
    if "v1.0.0" not in progress or "1.0.0" not in progress:
        errors.append("PROGRESS missing 1.0.0 release evidence")
    return errors


def self_test() -> None:
    progress = "\n".join(f"| {i:02d} | test |" for i in range(69)) + "\nv1.0.0 run success"
    docs = {"docs/release-readiness.md", "docs/post-release-watch.md", "docs/roadmap-v1.1.md"}
    assert validate(progress, docs) == []
    assert validate("| 00 | x |", docs) != []
    print("release readiness self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    progress = (ROOT / "PROGRESS.md").read_text(encoding="utf-8")
    docs = {
        "docs/release-readiness.md",
        "docs/post-release-watch.md",
        "docs/roadmap-v1.1.md",
    }
    docs = {d for d in docs if (ROOT / d).is_file()}
    errors = validate(progress, docs)
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("release readiness evidence OK")


if __name__ == "__main__":
    main()
