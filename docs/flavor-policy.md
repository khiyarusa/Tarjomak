# Flavor policy — offline vs optional downloadable ML Kit Translate

- **offline (default, no INTERNET):** only bundled on-device engines (Bergamot light offline, plus later open/flagship offline tiers). `mlkit-translate` is rejected by `flavor::allowed_in_offline_flavor`.
- **store-optional (separate, opt-in, owner-approved only):** may offer downloadable ML Kit Translate languages with explicit privacy labels: download uses network; processing runs on device afterwards; model terms are Google ML Kit terms; never enabled silently and never included in the offline APK.
- Downloadable language entries show approximate size as a label, not a promise; consent occurs before download.
- CI keeps the offline merged manifest free of INTERNET/ACCESS_NETWORK_STATE/AD_ID regardless of optional flavor planning.
