#!/usr/bin/env python3
"""Verify RC APK checksum, signing output, badging/version and offline permissions."""
import argparse
import hashlib
import pathlib
import re
import sys

EXPECTED_PACKAGE = "com.tarjomak.app"
EXPECTED_VERSION_NAME = "2.0.0"
EXPECTED_VERSION_CODE = "3"
FORBIDDEN_PERMISSIONS = ("android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE", "com.google.android.gms.permission.AD_ID")


def verify_badging(text: str) -> list[str]:
    errors = []
    if f"package: name='{EXPECTED_PACKAGE}'" not in text:
        errors.append("badging missing expected package")
    if f"versionName='{EXPECTED_VERSION_NAME}'" not in text:
        errors.append("badging missing expected versionName")
    if f"versionCode='{EXPECTED_VERSION_CODE}'" not in text:
        errors.append("badging missing expected versionCode")
    for permission in FORBIDDEN_PERMISSIONS:
        if permission in text:
            errors.append(f"forbidden permission in badging: {permission}")
    return errors


def verify_signature(text: str) -> list[str]:
    errors = []
    if "Verifies" not in text:
        errors.append("apksigner did not report Verifies")
    if "Verified using v2 scheme (APK Signature Scheme v2): true" not in text and "Verified using v1 scheme" not in text:
        errors.append("no verified signature scheme found")
    return errors


def verify_checksum(apk: pathlib.Path, sums_text: str) -> list[str]:
    if not apk.is_file():
        return ["APK missing"]
    digest = hashlib.sha256(apk.read_bytes()).hexdigest()
    expected = sums_text.split()[0] if sums_text.strip() else ""
    if digest != expected:
        return [f"checksum mismatch: {digest} != {expected}"]
    return []


def self_test() -> None:
    good_badging = "package: name='com.tarjomak.app' versionCode='3' versionName='2.0.0'"
    assert verify_badging(good_badging) == []
    assert verify_badging("package: name='com.other' versionCode='3' versionName='2.0.0'")
    assert verify_badging(good_badging + " uses-permission: name='android.permission.INTERNET'")
    good_sig = "Verifies\nVerified using v2 scheme (APK Signature Scheme v2): true"
    assert verify_signature(good_sig) == []
    assert verify_signature("DOES NOT VERIFY")
    print("verify_rc self-test OK")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--self-test", action="store_true")
    parser.add_argument("apk", nargs="?")
    parser.add_argument("sums", nargs="?")
    parser.add_argument("badging", nargs="?")
    parser.add_argument("signature", nargs="?")
    args = parser.parse_args()
    if args.self_test:
        self_test()
        return
    if not all([args.apk, args.sums, args.badging, args.signature]):
        parser.error("apk, sums, badging, signature are required")
    errors = []
    errors += verify_checksum(pathlib.Path(args.apk), pathlib.Path(args.sums).read_text(encoding="utf-8"))
    errors += verify_badging(pathlib.Path(args.badging).read_text(encoding="utf-8"))
    errors += verify_signature(pathlib.Path(args.signature).read_text(encoding="utf-8"))
    if errors:
        print("\n".join(errors))
        sys.exit(1)
    print("RC verification OK")


if __name__ == "__main__":
    main()
