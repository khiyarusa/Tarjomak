# Changelog / تغییرات / Изменения

## 1.0.0
- First public 1.0.0 release build (offline, arm64, signed release artifact).
- Includes everything from rc1 below; see release notes for honest limits.

## 1.0.0-rc1 (release candidate)
### English
- Offline screenshot translator shell: photo picker, share target, clipboard and text mode, manual crop, batch queue.
- ML Kit bundled Latin OCR with bounds-first decode and normalized block/line/element mapping.
- Deterministic en→fa and fa→en demo translation pipeline with placeholder protection, glossary, cache, cancellation and progressive events; packs can be imported/rolled back with SHA-256 verification.
- Result overlay cards, zoom/pan, slider, hold-to-peek, text list, OCR edit/retranslate/undo, translated PNG export/share.
- Optional screenshot watcher foreground service, notification fallback, overlay bubble, QS tile, shortcuts and widget.
- Privacy: no INTERNET permission in offline merged manifest, history off by default, redacted diagnostics, delete personal data, no model weights committed.
- Accessibility: TalkBack card descriptions, high-contrast theme, reduced motion, RTL/LTR fa/ru/en UI.
### فارسی
- پوسته مترجم آفلاین اسکرین‌شات: انتخاب عکس، اشتراک‌گذاری، کلیپ‌بورد و ترجمه متن، برش دستی، صف دسته‌ای.
- تشخیص متن لاتین همراه ML Kit با decode کرانه‌دار و نگاشت بلوک/خط/عنصر نرمال‌شده.
- خط لوله ترجمه آزمایشی قطعی en→fa و fa→en با محافظت placeholder، واژه‌نامه، کش، لغو و رویدادهای تدریجی؛ بسته‌ها با تأیید SHA-256 قابل ورود/بازگردانی هستند.
- کارت‌های نتیجه روی تصویر، زوم/پن، اسلایدر، نگه‌داشتن برای اصل، فهرست متن، ویرایش OCR/ترجمه دوباره/واگرد، خروجی PNG و اشتراک‌گذاری.
- سرویس اختیاری ناظر اسکرین‌شات، fallback اعلان، حباب، کاشی تنظیمات سریع، میان‌بر و ویجت.
- حریم خصوصی: بدون مجوز اینترنت در manifest ادغام‌شده، تاریخچه خاموش پیش‌فرض، تشخیص پاک‌سازی‌شده، حذف داده شخصی، بدون وزن مدل در گیت.
- دسترس‌پذیری: توضیح کارت‌ها برای TalkBack، تم کنتراست بالا، کاهش حرکت، RTL/LTR در fa/ru/en.
### Русский
- Офлайн-оболочка перевода скриншотов: выбор изображений, отправка, буфер обмена и текст, ручная обрезка, пакетная очередь.
- Встроенный латинский OCR ML Kit с ограниченным декодированием и нормализованными блоками/строками/элементами.
- Детерминированный демо-конвейер en→fa и fa→en с защитой placeholder, глоссарием, кэшем, отменой и прогрессом; пакеты импортируются/откатываются с проверкой SHA-256.
- Карточки поверх изображения, масштаб, слайдер, удержание для оригинала, список текста, редактирование OCR/повторный перевод/отмена, экспорт PNG.
- Опциональный foreground-наблюдатель скриншотов, уведомления-fallback, пузырь, плитка QS, ярлыки и виджет.
- Приватность: без INTERNET в объединённом manifest, история выключена по умолчанию, обезличенная диагностика, удаление личных данных, без весов моделей в git.
- Доступность: описания карточек для TalkBack, высококонтрастная тема, уменьшение движения, RTL/LTR fa/ru/en.

> Note: offline translation currently uses the deterministic phrase-table demo engine; real MPL-2.0 Bergamot model packs are imported/bundled separately and human adequacy review remains required before claiming full MT quality.
