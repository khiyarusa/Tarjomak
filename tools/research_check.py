#!/usr/bin/env python3
"""Validate dated research refresh metadata and license gates."""
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent


def validate(data: dict) -> list[str]:
    errors = []
    if not data.get("checkedAt"):
        errors.append("missing checkedAt")
    sources = data.get("sources", [])
    if len(sources) < 6:
        errors.append("expected at least 6 sources")
    ids = set()
    for source in sources:
        sid = source.get("id")
        if not sid or sid in ids:
            errors.append(f"duplicate/invalid id: {sid}")
        ids.add(sid)
        if not source.get("url", "").startswith("https://"):
            errors.append(f"{sid}: URL must be official https")
        if not source.get("license"):
            errors.append(f"{sid}: missing license")
    for invariant in ("no INTERNET in offline flavor", "models never committed"):
        if invariant not in data.get("invariants", []):
            errors.append(f"missing invariant: {invariant}")
    return errors


def self_test() -> None:
    good = {
        "checkedAt": "2026-12-24",
        "sources": [{"id": f"s{i}", "url": "https://example.org", "license": "MIT"} for i in range(6)],
        "invariants": ["no INTERNET in offline flavor", "models never committed"],
    }
    assert validate(good) == []
    assert validate({}) != []
    print("research check self-test OK")


def main() -> None:
    if "--self-test" in sys.argv:
        self_test()
        return
    data = json.loads((ROOT / "models/research-verification.json").read_text(encoding="utf-8"))
    errors = validate(data)
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("research refresh metadata OK")


if __name__ == "__main__":
    main()
