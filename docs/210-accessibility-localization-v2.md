# Accessibility and complete fa/ru/en localization (stage 77)

## Localization parity and formatting
- `tools/check_i18n.py` enforces identical key sets across `values`, `values-fa`, `values-ru`: **409 strings × 3 locales** at stage end.
- `LocalizedFormatting` adds pure locale formatting:
  - numbers/percent: grouping per locale; Persian digits ۰–۹ for `fa` (ASCII and Arabic-Indic input normalized);
  - dates: `fa` yyyy/MM/dd with Persian digits, `ru` dd.MM.yyyy, `en` MMM d, yyyy;
  - bidi direction per language signal (`fa/ar/he/ur` RTL, others LTR).
- Applied in history grouping/storage, glossary active count, result confidence, and TalkBack block description. Unit tests cover fa/ru/en output and bidi.
- Every new string and placeholder change shipped with fa + ru + en in the same commit (`a11y_block_description`, `a11y_suggestion_actions`, `settings_haptics`, `settings_haptics_desc`; `%1$d`→`%1$s` for localized confidence/count displays).

## RTL/bidi per block
- App layout mirrors for Persian UI via Compose `LocalLayoutDirection` and `supportsRtl=true`.
- Result reader/sheet/overlay wraps **original** block text in the source language direction and **translation** in target language direction, so an English block in a Persian translation keeps LTR punctuation/order and a Persian block keeps RTL; mixed URLs/numbers stay bidi-safe via platform text layout.
- Directional icons only mirrored by layout direction; non-directional icons have localized content descriptions.

## TalkBack
- Result cards expose localized descriptions built from `a11y_block_description` + `a11y_block_original` + `a11y_block_translation` + `a11y_block_confidence` (no hardcoded English semantics).
- Overlay and reader cards expose **custom accessibility actions**: Copy translation, Share, Retranslate, reusing localized labels and the same block state/undo path.
- Suggestion bubble announces localized text + actions via live region, contentDescription, focusable row; explicit **Never** target is ≥48dp.
- `TalkBackFlow` scripted flow test covers *suggestion → translate → result → copy/share/retranslate* and action availability; `a11y_audit.py` verifies semantics hooks exist.
- Honest limit: physical-device TalkBack walkthrough remains a device-lab waiver; CI JVM scripted flow + semantics audit are not claimed as a hardware TalkBack test.

## Large text, reduced motion, contrast, motor
- Typography is `sp` based and scales with Android font scale; policy clamps visual scaling to 1–2×; visual snapshots now generated at **1.0×, 1.3×, 1.6×, 2.0×** across fa/ru/en × light/dark = **504 SVG artifacts**.
- Reduced motion caps motion at 120ms, disables shimmer/ambient animations, keeps text/shimmer progress labels so state meaning survives; light/battery mode also disables ambient animation.
- Contrast audit (`docs/contrast-audit-v2.md`): 48 palette pairs across light/dark/high-contrast light/high-contrast dark, **0 AA failures**; outline non-text ≥3:1; status uses text/icon + colour.
- 48dp min touch targets/spacing; swipe-to-dismiss has tap alternatives; primary actions remain reachable.
- Haptics: optional Settings toggle **off by default**, only slider detent feedback gated by setting; no sounds; never required to understand state.

## Localization QA
- Screenshot set generated in CI as `visual-snapshots` (504 files) for every screen including settings search, history active, glossary active, reader, suggestion bubble, component gallery; fa RTL uses Vazirmatn.
- Human reading of every screen on physical device in fa/ru/en and 200% display size remains a device-lab gate (waived honestly, recorded in PROGRESS).
