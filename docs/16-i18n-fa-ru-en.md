# Internationalization — Persian, Russian, English

> زبان اصلی برنامه فارسی است؛ روسی و انگلیسی هم کامل پشتیبانی می‌شوند.

## Language policy
- **Primary UI language: Persian (fa), RTL.** First launch: fa if system locale is fa, otherwise follow system among fa/ru/en, default en only when none match. In-app switcher always available; choice persists and applies without restart where Compose allows, otherwise with a graceful recreate that preserves state.
- **Russian (ru) and English (en) are complete UI languages**, not partial: every string, error, empty state, onboarding card, notification, bubble text, store listing and help article exists in fa+ru+en before release. CI fails on missing translations (`tools/check_i18n.py` in stage 02).
- Numbers/dates: fa uses Persian digits by default (setting can keep Latin), ru/en use locale formats. Calendar: Jalali display option for fa history dates, Gregorian for ru/en; stored timestamps are always epoch UTC.

## Translation directions
| Direction | Engine path | Notes |
|---|---|---|
| en → fa | Bergamot en-fa pack | Primary |
| fa → en | Bergamot fa-en pack | Persian-script OCR gate (stage 08) |
| en → ru | Bergamot en-ru pack | Larger base-memory pack (~35 MB class) |
| ru → en | Bergamot ru-en pack | Cyrillic OCR required |
| fa → ru | Pivot fa→en→ru | Labeled in UI: «ترجمه دومرحله‌ای» / two-step |
| ru → fa | Pivot ru→en→fa | Quality warning, original prominent |

Pivot results must never be presented as direct translation. Glossary applies on both pivot legs where terms match.

## OCR scripts
- Latin (en): ML Kit bundled Latin.
- Cyrillic (ru): ML Kit does not offer a general Cyrillic recognizer in the same bundled set; evaluate PP-OCR Cyrillic / Tesseract rus in stage 08 spike alongside Persian script. Direction is enabled in UI only when its OCR quality gate passes; otherwise text/clipboard mode for that direction with honest labeling.

## String rules
- No hard-coded UI text. Plurals via quantity strings (fa/ru/en plural rules differ — Russian has one/few/many).
- Bidi-safe placeholders; test mixed fa+en+numbers+URLs in every result screen.
- Tone: friendly, short, human in all three languages; no machine-translated UI strings shipped without human review checklist.
