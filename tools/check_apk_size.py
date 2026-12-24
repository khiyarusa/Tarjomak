#!/usr/bin/env python3
"""Fail CI when the offline debug APK exceeds the agreed size gate."""
import pathlib
import sys

if len(sys.argv) != 3:
    print("usage: check_apk_size.py <apk> <max_mb>")
    sys.exit(2)
apk = pathlib.Path(sys.argv[1])
max_mb = float(sys.argv[2])
if not apk.is_file():
    print(f"APK not found: {apk}")
    sys.exit(1)
size = apk.stat().st_size
mb = size / (1024 * 1024)
print(f"APK size: {mb:.2f} MB ({apk.name}); budget {max_mb:.1f} MB")
if mb > max_mb:
    print("APK size gate FAILED")
    sys.exit(1)
print("APK size gate OK")
