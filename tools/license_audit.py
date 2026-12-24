#!/usr/bin/env python3
"""Audit Gradle/Cargo/model dependencies, licenses and offline privacy rules."""
import argparse
import json
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
ALLOWED_GRADLE_LIBS = {
    "androidx-core-ktx": "Apache-2.0",
    "androidx-lifecycle-runtime-ktx": "Apache-2.0",
    "androidx-activity-compose": "Apache-2.0",
    "androidx-exifinterface": "Apache-2.0",
    "mlkit-text-recognition": "ML Kit Terms (bundled on-device)",
    "androidx-compose-bom": "Apache-2.0",
    "androidx-compose-ui": "Apache-2.0",
    "androidx-compose-ui-graphics": "Apache-2.0",
    "androidx-compose-ui-tooling": "Apache-2.0",
    "androidx-compose-ui-tooling-preview": "Apache-2.0",
    "androidx-compose-material3": "Apache-2.0",
    "androidx-compose-animation": "Apache-2.0",
    "androidx-compose-material-icons-extended": "Apache-2.0",
    "androidx-profileinstaller": "Apache-2.0",
    "junit": "EPL-1.0",
    "json": "Public Domain / JSON",
}
ALLOWED_CRATES = {
    "tarjomak-core", "tarjomak-ffi", "uniffi", "unicode-normalization",
    "regex", "serde", "serde_json", "sha2", "aho-corasick", "proptest", "ed25519-dalek",
}
FORBIDDEN_LICENSE_MARKERS = ("AGPL", "GPL-3", "NONCOMMERCIAL", "NON-COMMERCIAL", "CC-BY-NC")
FORBIDDEN_DEPS = (
    "play-services-ads", "firebase-analytics", "firebase-crashlytics",
    "appsflyer", "adjust", "facebook-android-sdk", "sentry-android",
)


def validate_gradle_libs(libraries: dict, used: set[str]) -> list[str]:
    errors = []
    for key in sorted(used):
        if key not in libraries:
            errors.append(f"used Gradle library missing from catalog: {key}")
        elif key not in ALLOWED_GRADLE_LIBS:
            errors.append(f"Gradle library not license-reviewed: {key}")
    return errors


def validate_licenses(licenses: list[str]) -> list[str]:
    errors = []
    for value in licenses:
        upper = value.upper()
        for marker in FORBIDDEN_LICENSE_MARKERS:
            if marker in upper:
                errors.append(f"disallowed license marker {marker}: {value}")
        if not value.strip():
            errors.append("empty license field")
    return errors


def validate_model_manifest(manifest: dict) -> list[str]:
    errors = []
    for pack in manifest.get("packs", []):
        lic = pack.get("license", "")
        if "MPL-2.0" not in lic:
            errors.append(f"pack {pack.get('id')} license not reviewed: {lic}")
        errors.extend(validate_licenses([lic]))
    return errors


def self_test() -> None:
    libs = {k: v for k, v in ALLOWED_GRADLE_LIBS.items()}
    assert validate_gradle_libs(libs, {"androidx-core-ktx", "junit"}) == []
    assert validate_gradle_libs(libs, {"unknown-lib"})
    assert validate_licenses(["MPL-2.0", "Apache-2.0"]) == []
    assert validate_licenses(["AGPL-3.0-only"])
    assert validate_model_manifest({"packs": [{"id": "en-fa", "license": "MPL-2.0"}]}) == []
    assert validate_model_manifest({"packs": [{"id": "bad", "license": "CC-BY-NC"}]})
    print("license audit self-test OK")


def audit_repo() -> list[str]:
    errors = []
    toml = (ROOT / "gradle/libs.versions.toml").read_text(encoding="utf-8")
    libraries: set[str] = set()
    plugins: set[str] = set()
    section = ""
    for line in toml.splitlines():
        stripped = line.strip()
        if stripped.startswith("[") and stripped.endswith("]"):
            section = stripped.strip("[]")
            continue
        match = re.match(r"^([a-z0-9-]+)\s*=\s*\{", stripped)
        if match:
            if section == "libraries":
                libraries.add(match.group(1))
            elif section == "plugins":
                plugins.add(match.group(1))
    app_gradle = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
    used = set()
    for alias in re.findall(r"libs\.([a-z0-9.]+)", app_gradle):
        if alias.startswith("plugins."):
            continue
        key = alias.replace(".", "-")
        used.add(key)
    errors.extend(validate_gradle_libs(libraries, used))
    lowered = (toml + "\n" + app_gradle).lower()
    for dep in FORBIDDEN_DEPS:
        if dep in lowered:
            errors.append(f"forbidden dependency referenced: {dep}")
    manifest = json.loads((ROOT / "models/manifest.json").read_text(encoding="utf-8"))
    errors.extend(validate_model_manifest(manifest))
    # No model weights committed (check git-tracked files only).
    try:
        tracked = subprocess.check_output(["git", "ls-files"], cwd=ROOT, text=True).splitlines()
        for rel in tracked:
            if rel.endswith((".bin", ".spm")) and not rel.endswith("outputFiles.bin"):
                errors.append(f"model/weight file must not be committed: {rel}")
    except Exception:
        pass
    # Cargo dependencies stay in the reviewed crate set.
    cargo_files = [ROOT / "rust/tarjomak-core/Cargo.toml", ROOT / "rust/tarjomak-ffi/Cargo.toml"]
    for cargo in cargo_files:
        in_deps = False
        for raw in cargo.read_text(encoding="utf-8").splitlines():
            line = raw.strip()
            if line.startswith("["):
                in_deps = line in ("[dependencies]", "[dev-dependencies]")
                continue
            if in_deps and line and not line.startswith("#") and "=" in line:
                name = line.split("=", 1)[0].strip().strip('"')
                if name not in ALLOWED_CRATES:
                    errors.append(f"unreviewed Rust crate {name} in {cargo.relative_to(ROOT)}")
    notice = (ROOT / "NOTICE.md").read_text(encoding="utf-8")
    if ("MPL-2.0" not in notice and "Mozilla Public License 2.0" not in notice) or "Vazirmatn" not in notice:
        errors.append("NOTICE.md missing required attribution")
    return errors


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    errors = audit_repo()
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("license/dependency audit OK")


if __name__ == "__main__":
    main()
