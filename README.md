# Tarjomak — ترجمک

**Offline screenshot translator for Android.** Take a screenshot with English text, tap the friendly suggestion bubble, read Persian on the same image — fully on-device, no account, no server, no per-use cost.

ترجمک اسکرین‌شات انگلیسی رو روی خود گوشی به فارسی ترجمه می‌کنه؛ آفلاین، خصوصی و سریع. جهت فارسی به انگلیسی هم پشتیبانی می‌شه.

## Highlights
- Screenshot suggestion bubble (opt-in) + share/import/clipboard paths with zero broad permissions
- On-device OCR + Bergamot offline translation (en↔fa packs)
- Persian cards overlaid on the original layout, before/after slider, tap-a-block detail
- Rust core + Kotlin/Jetpack Compose lively UI, Persian RTL primary + Russian + English
- Main offline build declares **no INTERNET permission**

## Status
1.0.0 release line complete through stages 00–69 (see `PROGRESS.md`); offline build targets arm64 with no INTERNET permission. Real MPL-2.0 Bergamot model packs are imported/bundled separately; device-lab macrobenchmarks and human corpus review remain explicit release gates documented in `PROGRESS.md`.

## Docs
Start with `docs/00-product-vision.md`, then `docs/01-requirements.md` and `AGENTS.md`.


Languages: Persian (primary, RTL), Russian, English — UI and translation directions en↔fa, en↔ru, fa↔ru (two-step via English, labeled).

## Deepened plan
All languages via registry: bundled offline, downloadable, large-model quality, optional online BYOK. Docs 40–52; stages 00–69.

---

<sub>Creator: Amin · Telegram @mozrd</sub>
