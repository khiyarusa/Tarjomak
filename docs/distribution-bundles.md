# Distribution bundles (stage 67)

| Bundle | Contents | Size gate | Notes |
|---|---|---|---|
| Lite (offline default) | arm64 APK + SHA256SUMS + signature/badging evidence | ≤ 45 MB APK | No model weights; user imports packs locally |
| Full (offline) | Lite + en-fa/fa-en/en-ru/ru-en MPL-2.0 packs (built/fetched separately) | ≤ 95 MB APK+packs | Weights never committed; checksums pinned per pack manifest |
| Store flavor | Optional downloadable ML Kit Translate/assets (owner approval only) | per-store | Separate flavor, explicit consent; offline flavor never gains INTERNET |

Distribution channels: GitHub direct APK with published SHA-256 and app-private checksums references, Iranian stores (Cafe Bazaar/Myket) with fa-primary listing, Google Play only with owner approval + declarations (`docs/store-declarations-draft.md`). Every artifact includes fa/ru/en changelog and privacy policy links.
