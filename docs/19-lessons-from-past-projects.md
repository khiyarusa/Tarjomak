# Lessons From Past Projects — Mistakes We Will Not Repeat

> از اشتباه‌های پروژه‌های قبلی یاد گرفتیم؛ این‌ها قانون‌اند، نه توصیه.

| Past mistake | Evidence | Rule in Tarjomak |
|---|---|---|
| Shallow fast build, inflated numbers | Atomia v1: 20 stages in ~70 min, modes 77–112 lines, auto-generated counts | Small stages, depth gates, no inflated claims; counts only from measured evidence |
| Crowded confusing UI | Syntaxia/Pythonia first tests: «مغزم هنگ کرد» | ≤3 primary actions home, progressive disclosure, 5-second test, beginner scenario gate |
| Dry/dead UI, fake 3D | Atomia looked 2D paper despite 3D promise | Animation catalog, visual QA screenshots in CI, owner-visible previews per milestone |
| Agent falsely claimed completion | BotForge stages 42–49 claimed, not pushed | Done = pushed commit + green CI + PROGRESS evidence; never trust agent claim |
| CI red ignored while moving on | Multiple projects | Fix CI before next stage; watch intervenes same run with failed-log prompt |
| Agent died/stuck unnoticed | Syntaxia dead ~2 h; thinking-stuck >1 h | 15-min watch checks server+GitHub, restart/continue at High, anti-overthinking prompt |
| Missing platform build | Pythonia had no Android build | Android APK/AAB artifacts in CI from stage 00 skeleton onward |
| Docs thinner than product | Several v1s | Docs first, exhaustive, staged; code follows docs |
| Permission/trust surprises | Screenshot/overlay features are sensitive | Prominent disclosure, zero-permission mode, privacy dashboard |
| Model/quality overclaim | Offline MT limits | Honest quality copy, original always visible, human adequacy gate |

## Enforcement
Stage acceptance includes a checkbox referencing this file. Supervision watch reports violations as problems to fix, not notes.
