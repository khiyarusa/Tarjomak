# Security & privacy audit (stage 66)

| Threat | Control | Test/evidence |
|---|---|---|
| Malicious image/decoder | Bounds-first decode, 12k edge/64MP caps, sampling, OOM guard | `ImageBoundsPolicyTest`, `docs/22-edge-cases-probabilities.md` |
| Tampered pack | SHA-256 per file + Ed25519 signed envelope, atomic activate/rollback | Rust `pack`, `pack_v2`, Kotlin `PackManagerTest` |
| Log/OCR text leakage | `redact_log_line` redacts URLs/emails/numbers/secrets + cap; `log_leaks_text` guard; diagnostics contain no OCR/image bytes | Rust `security` tests, Kotlin `PrivacyTest` |
| Backup leakage | `allowBackup=false`, data extraction rules exclude all domains | manifest/res audit |
| Clipboard leakage | explicit tap only, never background poll | `ClipboardImporter` |
| Offline network regression | manifest merge removes INTERNET/ACCESS_NETWORK_STATE/WIFI/AD_ID; merged audit in CI | `audit_manifest.py`, merged-manifest CI step |
| Online key leakage | config rejects raw secrets, only keystore ref, redacted label, offline flavor forbidden | Rust `online` tests |
| Overlay/bubble abuse | frequency caps, own-app suppression, pause today, notification fallback | `SuggestionPolicyTest` |

Human device security review and final store declarations remain release checks (`docs/store-declarations-draft.md`).
