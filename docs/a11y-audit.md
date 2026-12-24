# Accessibility & localization audit (v2, stage 77)

| Area | Status | Evidence |
|---|---|---|
| TalkBack labels/descriptions | Implemented + JVM scripted flow | Localized per-block description template `a11y_block_description` (original/translation/confidence labels localized fa/ru/en); custom accessibility actions Copy / Share / Retranslate (`blockAccessibilityActions`) on overlay and reader cards; suggestion bubble sets contentDescription, live region, focusable row and 48dp Never target; `TalkBackFlowTest` scripted *suggest → translate → result → copy/share/retranslate*; focus order policy test. Physical TalkBack device pass remains explicit release-lab waiver. |
| Dynamic type / large text | Implemented | sp typography scales with system font scale; `AccessibilityPolicy.clampFontScale(1–2×)`; visual CI snapshots now render 1.0×, 1.3×, 1.6× and 2.0× across fa/ru/en × light/dark (504 SVG artifacts). |
| Reduced motion | Implemented | `LocalReducedMotion` caps durations at 120 ms; shimmer disabled; bubble fade path; light/battery-saver mode disables ambient motion; text/shimmer progress still communicates state without animation. |
| Contrast / color independence | Implemented + CI gate | `tools/contrast_audit.py` checks 48 palette pairs across light, dark, high-contrast light/dark (WCAG AA text ≥4.5:1, non-text ≥3:1): zero failures; report `docs/contrast-audit-v2.md`; status uses icon/text + colour, not colour alone. |
| Touch targets / motor | Implemented | 48dp minimum target tokens/policy, generous spacing, buttons ≥48dp; swipe actions have explicit tap alternatives (suggestion tap/Pause/Never; history explicit delete + undo; crop/result tap). |
| RTL / bidi | Implemented | fa primary RTL, ru/en LTR, locale-aware direction; result original/translation blocks wrapped per source/target language (`LocalizedFormatting.directionForLanguage`, `LocalLayoutDirection`) for mixed fa/en/ru blocks; icons directional only. |
| Numbers / dates / plurals | Implemented | `LocalizedFormatting` formats numbers/percent/dates per locale with Persian digits (۰–۹), Russian dot dates, English month dates; history grouping, confidence, glossary count, storage meter use localized formatting; tests cover fa/ru/en digits and bidi. |
| Languages | Implemented | 100% fa/ru/en key parity (409 strings each) enforced by `check_i18n.py`; no hardcoded English UI labels in checked screens. |
| Haptics / sound | Implemented | Haptic feedback only on slider detents, governed by new Settings switch **off by default** (`SettingsStore.hapticsEnabled`); no sounds; never required for meaning. |
| Cognitive simplicity | Implemented | Localized error messages state what happened and next steps; Help guides searchable offline; one primary action per screen retained. |
| Human device pass | Pending (honest waiver) | Physical TalkBack walkthrough, actual display-size QA at 200% on weak phone remain device-lab gates; CI provides scripted policy/flow tests, contrast audit and 2.0× SVG snapshots. Not claimed as executed here. |

CI runs `tools/a11y_audit.py` and `tools/contrast_audit.py` (both invoked by docs check), and Android unit tests include `AccessibilityPolicyTest`, `LocalizedFormattingTest`, and `TalkBackFlow` scripted flow.
