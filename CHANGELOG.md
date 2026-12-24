# Changelog / تغییرات / Изменения

## 2.0.0
### English
- Design system 2.0 (spacious layout, spring interactions, reduced-motion/light mode, Vazirmatn fa + system ru/en), calm Home/onboarding, DND-aware screenshot suggestion bubble with timer/Never.
- Reader/result: persisted text size + stacked/side-by-side synced highlight, find, copy/share/print, OCR edit/retranslate/undo; History day grouping/filters/export/storage meter/prune/undo; Glossary search/filter/per-pair/conflict resolution/import/export.
- Searchable grouped Settings, offline Help, privacy center, optional haptics off by default; localized numbers/dates, per-block bidi, TalkBack custom actions; 409 strings × fa/ru/en.
- OCR quality policy (preprocessing, calibrated confidence, honest engine matrix); translation pair matrix with pivot, pack verify/install/rollback plumbing, online BYOK providers with Keystore; short-word alternatives.
- Lightness: low-RAM/Android Go light mode, memory trim cache clearing, no-polling watcher, ABI splits, release R8/shrink, CI size/perf gates.
- CI: 504 golden visual snapshots, benchmark report, static quality audit, Android emulator/API matrix, signed APK+AAB release with mapping/checksums/store assets; edge-to-edge safe insets hardening.
- Honest limits: offline translation is the phrase-table demo engine; real Bergamot weights are not bundled; fa/ru image OCR gated; physical-device lab gates remain explicit waivers.
### فارسی
- طراحی ۲٫۰، خانه/آنبوردینگ آرام، حباب پیشنهاد با احترام به مزاحم نشوید، نوار زمان و هرگز.
- خواننده/نتیجه با اندازه متن ماندگار، چیدمان زیر هم/کنار هم با هایلایت هم‌زمان، جستجو، کپی/اشتراک/چاپ، ویرایش OCR/ترجمه دوباره/واگرد؛ تاریخچه با گروه‌بندی/فیلتر/خروجی/فضا/حذف قدیمی/واگرد؛ واژه‌نامه با جستجو/فیلتر/جفتی/حل تعارض/ورود و خروجی.
- تنظیمات گروه‌بندی‌شده قابل جستجو، راهنمای آفلاین، مرکز حریم خصوصی، بازخورد لمسی اختیاری خاموش؛ اعداد/تاریخ بومی، جهت هر بلوک، اکشن‌های TalkBack؛ ۴۰۹ رشته × سه زبان.
- کیفیت OCR (پیش‌پردازش، اطمینان کالیبره، ماتریس صادق موتورها)؛ ماتریس جفت‌های ترجمه با محور، زیرساخت بسته، ارائه‌دهنده آنلاین با Keystore، واژه‌های جایگزین.
- سبکی: حالت گوشی کم‌رم/Android Go، پاک‌سازی کش با فشار حافظه، ناظر بدون polling، تفکیک ABI، R8/shrink، دروازه‌های اندازه/کارایی CI.
- CI: ۵۰۴ نمای طلایی، گزارش بنچمارک، ممیزی کیفیت ایستا، ماتریس شبیه‌ساز، انتشار امضاشده APK+AAB با mapping/چک‌سام/دارایی فروشگاه؛ حاشیه امن edge-to-edge.
- محدودیت صادقانه: ترجمه آفلاین موتور نمایشی جدول عبارات است؛ وزن واقعی Bergamot همراه نیست؛ OCR تصویری فارسی/روسی دارای دروازه؛ بررسی دستگاه فیزیکی صریحاً به تعویق افتاده.
### Русский
- Дизайн-система 2.0, спокойные главная/онбординг, пузырь предложения с учётом «Не беспокоить», таймером и «Никогда».
- Читалка/результат: сохраняемый размер текста + столбец/рядом с синхронной подсветкой, поиск, копирование/отправка/печать, правка OCR/повтор/отмена; история с группировкой/фильтрами/экспортом/местом/очисткой/отменой; глоссарий с поиском/фильтром/парами/конфликтами/импортом.
- Настройки с поиском, офлайн-справка, центр приватности, тактильная отдача по желанию (выкл.); локализованные числа/даты, bidi по блокам, действия TalkBack; 409 строк × три языка.
- Качество OCR (предобработка, калибровка уверенности, честная матрица движков); матрица пар с pivot, инфраструктура пакетов, онлайн BYOK с Keystore, короткие альтернативы.
- Лёгкость: режим слабых устройств/Android Go, очистка кэша при trim, наблюдатель без polling, ABI splits, R8/shrink, CI-гейты размера/производительности.
- CI: 504 golden-снимка, отчёт бенчмарков, статический аудит, матрица эмуляторов, подписанный APK+AAB с mapping/суммами/ассетами; безопасные edge-to-edge отступы.
- Честные ограничения: офлайн-перевод — демо-таблица фраз; веса Bergamot не включены; OCR изображений fa/ru под гейтом; проверки физических устройств остаются явными waiver.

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
