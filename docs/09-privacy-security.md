# Privacy & Security

> حریم خصوصی و امنیت

## Guarantees

- Offline flavor: no INTERNET permission; verify in CI by manifest inspection.
- No analytics, ads, trackers, or third-party SDKs that phone home. ML Kit bundled OCR is on-device; document its terms in NOTICE.
- Screenshots processed in memory/app-private cache; temp copies deleted after session unless user saves to history.
- History off by default; when on, stored app-private, excluded from cloud backup (`allowBackup=false` or data-extraction rules), delete-all one tap, optional biometric lock for history.
- Export strips EXIF/metadata. Logs never contain image bytes or OCR text; diagnostics export is user-initiated and redacted.

## Threats & mitigations

| Threat | Mitigation |
|---|---|
| Malicious image (decoder exploit) | Platform decoder, bounds-first decode, size caps, fuzz corpus |
| Model pack tampering | SHA-256 manifest, atomic install, rollback |
| Overlay abuse perception | Bubble only after screenshot, frequency caps, easy pause/stop, honest notification |
| Shoulder surfing history | History off default, biometric option, FLAG_SECURE setting |
| Clipboard leakage | Clipboard read only on explicit tap/shortcut, never background polling |

## Store policy notes

READ_MEDIA_IMAGES + overlay + foreground service are sensitive: prepare Play declaration video/text, prominent disclosure, and a zero-permission mode. For Iranian stores/direct APK, same honesty applies. Privacy policy page (fa/en) shipped in repo `docs/privacy-policy-fa.md` / `-en.md` before release.
