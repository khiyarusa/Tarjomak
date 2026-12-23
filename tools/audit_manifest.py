#!/usr/bin/env python3
"""Audit Android manifests and Gradle dependencies for the offline privacy promise."""
import pathlib
import sys
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"
TOOLS_NS = "{http://schemas.android.com/tools}"
FORBIDDEN_PERMISSIONS = {
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",
    "android.permission.ACCESS_WIFI_STATE",
    "com.google.android.gms.permission.AD_ID",
}
FORBIDDEN_DEPS = (
    "play-services-ads",
    "firebase-analytics",
    "firebase-crashlytics",
    "appsflyer",
    "adjust",
    "facebook-android-sdk",
    "sentry-android",
)

manifest_files = sorted(ROOT.glob("app/src/**/AndroidManifest.xml"))
if not manifest_files:
    print("ERROR: no AndroidManifest.xml found")
    sys.exit(1)

errors = []
for manifest in manifest_files:
    try:
        tree = ET.parse(manifest)
    except ET.ParseError as exc:
        errors.append(f"{manifest.relative_to(ROOT)}: XML parse error: {exc}")
        continue
    for node in tree.getroot().iter("uses-permission"):
        name = node.get(f"{ANDROID_NS}name", "")
        remove = node.get(f"{TOOLS_NS}node") == "remove"
        if name in FORBIDDEN_PERMISSIONS and not remove:
            errors.append(f"{manifest.relative_to(ROOT)} declares {name}")

gradle_files = [ROOT / "app/build.gradle.kts", ROOT / "gradle/libs.versions.toml"]
for gradle_file in gradle_files:
    if not gradle_file.exists():
        continue
    text = gradle_file.read_text(encoding="utf-8").lower()
    for dep in FORBIDDEN_DEPS:
        if dep in text:
            errors.append(f"{gradle_file.relative_to(ROOT)} references forbidden dependency {dep}")

if errors:
    print("\n".join(errors))
    sys.exit(1)

print(f"manifest audit OK ({len(manifest_files)} manifest(s)): no INTERNET, no trackers")
