# Accessibility & localization audit (stage 65)

| Area | Status | Evidence |
|---|---|---|
| TalkBack labels/descriptions | Implemented | Icon content descriptions; result card original+translation+confidence semantics; tests `AccessibilityPolicyTest` |
| Dynamic type | Implemented | Vazirmatn sp typography; `AccessibilityPolicy.clampFontScale(1–2×)` policy test |
| Reduced motion | Implemented | In-app `LocalReducedMotion`, 120 ms fade cap, bubble overlay reduced-motion path, animations gated |
| Contrast | Implemented | Light/dark/high-contrast palettes WCAG 4.5 checks in `DesignTokensTest`; high-contrast toggle |
| Touch targets | Implemented | 48dp min target policy + button heightIn min sizes |
| RTL/LTR | Implemented | fa RTL primary, ru/en LTR, direction-switch mirroring; strings parity fa/ru/en (290 keys each) |
| Languages | Implemented | Complete fa/ru/en strings checked by `check_i18n.py` and `a11y_audit.py` |
| Human device pass | Pending | TalkBack + visual QA on physical devices is a release-lab gate; not claimed as executed here |

CI runs `tools/a11y_audit.py` (invoked from docs check) and `tools/check_i18n.py`.
