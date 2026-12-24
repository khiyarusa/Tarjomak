# RC verification checklist (stage 35)

- Signed offline release APK built with ephemeral CI keystore (owner production keystore is supplied only via CI secrets before public release).
- `apksigner verify` passes; v1/v2/v3 signature recorded in workflow evidence.
- `aapt2 dump badging` confirms `com.tarjomak.app`, versionCode 1, versionName `1.0.0-rc1`, and no INTERNET/ACCESS_NETWORK_STATE/AD_ID permissions.
- SHA-256 checksum generated and verified by `tools/verify_rc.py`.
- Changelog in fa/ru/en: `CHANGELOG.md`.
- Device install/upgrade test (adb install then install -r previous build, airplane-mode smoke) is a device-lab step; CI verifies signature/metadata/checksum and records artifacts. Do not claim a device run without logs.
