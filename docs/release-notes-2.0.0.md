# Tarjomak 2.0.0 — Release Notes / یادداشت انتشار / Примечания к выпуску

## English
### What is new in 2.0
- **Design system 2.0**: spacious layout, 48dp targets, lively press/state animations, reduced-motion and light-mode support, Persian Vazirmatn typography.
- **Calmer Home and onboarding**: one primary screenshot action, secondary tools behind progressive disclosure; 3 replayable onboarding cards.
- **Screenshot suggestions**: Do-Not-Disturb/focus-aware policy, bubble timer progress, swipe-to-dismiss, Pause today, explicit Never, Cancel during processing.
- **Reader and result**: persisted text size and stacked/side-by-side layout with synced highlight, find-in-result, copy/share/print, edit OCR and retranslate, save to history.
- **History and glossary**: day grouping, filters, favorites, JSON export, storage meter, prune-older-than-30-days, undo delete; glossary search/filter, per-pair entries, explicit conflict resolution and import/export.
- **Settings and help**: grouped searchable settings catalog, reset, offline help guides, privacy center, optional haptics (off by default), about page with version 2.0.0.
- **OCR quality**: bounded preprocessing policy, confidence calibration, low-confidence tap-to-edit, Cyrillic hyphen rejoin, honest engine matrix (Latin ready; Persian/Cyrillic image OCR gated; CJK/Devanagari unsupported).
- **Translation quality**: pair matrix with labeled pivot, offline pack verify/install/rollback plumbing, online providers optional BYOK with Android Keystore key storage, privacy/cost notes, retry backoff, curated short-word alternatives.
- **Lightness**: low-RAM/Android Go light mode, memory-trim cache clearing, watcher without polling/wakelocks, per-ABI splits, R8/resource shrink for release, CI size + perf gates.
- **Accessibility & localization**: 409 strings × fa/ru/en, localized numbers/dates, per-block bidi, TalkBack descriptions and custom actions, 504 golden visual snapshots up to 2.0× text.
- **Automation**: golden screenshot diff gate, benchmark fixtures job, static quality audit, Android emulator/API matrix, signed APK+AAB release with R8 mapping, checksums and store assets.
- **Hardening**: edge-to-edge safe insets, print/share, offline help, honest errors and next steps.

### Honest limits
- Offline translation uses the deterministic phrase-table **demo engine**. Real MPL-2.0 Bergamot weights are **not bundled**; pack import/verify/rollback is implemented, and signed packs can be installed when available.
- Image OCR is ready for Latin (bundled ML Kit). Persian/Arabic and Cyrillic image OCR remain **gated** pending device-lab metrics; text/clipboard translation works.
- Online providers are opt-in BYOK; the offline build has **no INTERNET permission** and never sends screenshots or text.
- Physical-device checks (weak-phone battery/frame curves, TalkBack device pass, human adequacy corpus review, physical store screenshots) remain **explicit release-lab gates** and are not claimed as executed here.

## فارسی
### تازه‌های نسخه ۲٫۰
- **طراحی ۲٫۰**: چیدمان باز، هدف لمسی ۴۸dp، انیمیشن‌های زنده و قابل‌توقف، احترام به کاهش حرکت و حالت سبک، فونت وزیرمتن برای فارسی.
- **خانه و آنبوردینگ ساده‌تر**: یک اقدام اصلی اسکرین‌شات و ابزارهای بیشتر پشت بازکننده؛ سه کارت آنبوردینگ قابل تکرار.
- **پیشنهاد اسکرین‌شات**: احترام به مزاحم نشوید/تمرکز، نوار زمان حباب، رد کردن با کشیدن، توقف تا امروز، هرگز، و لغو در حین پردازش.
- **خواننده و نتیجه**: اندازه متن و چیدمان زیر هم/کنار هم با هایلایت هم‌زمان، جستجو در نتیجه، کپی/اشتراک/چاپ، ویرایش OCR و ترجمه دوباره، ذخیره در تاریخچه.
- **تاریخچه و واژه‌نامه**: گروه‌بندی روزانه، فیلترها، علاقه‌مندی، خروجی JSON، نمایش فضای مصرفی، حذف قدیمی‌تر از ۳۰ روز، واگرد حذف؛ جستجو/فیلتر واژه‌نامه، ورود جفتی، حل شفاف تعارض و ورود/خروجی.
- **تنظیمات و راهنما**: کاتالوگ گروه‌بندی‌شده قابل جستجو، بازنشانی، راهنمای آفلاین، مرکز حریم خصوصی، بازخورد لمسی اختیاری (پیش‌فرض خاموش)، صفحه درباره با نسخه ۲٫۰٫۰.
- **کیفیت OCR**: پیش‌پردازش کرانه‌دار، کالیبراسیون اطمینان، ویرایش بلوک کم‌اطمینان، پیوند خطوط خط‌تیره روسی، ماتریس صادق موتورها (لاتین آماده؛ OCR تصویری فارسی/روسی دارای دروازه؛ CJK/دوناگری پشتیبانی نمی‌شود).
- **کیفیت ترجمه**: ماتریس جفت‌ها با محور برچسب‌دار، تأیید/نصب/بازگردانی بسته آفلاین، ارائه‌دهنده آنلاین اختیاری با کلید در Android Keystore، یادداشت حریم/هزینه، تلاش دوباره با عقب‌نشینی، واژه‌های جایگزین کوتاه.
- **سبکی**: حالت سبک برای گوشی کم‌رم/Android Go، پاک‌سازی کش در فشار حافظه، ناظر بدون نظرسنجی دوره‌ای یا wakelock، تفکیک ABI، کوچک‌سازی R8/منابع در انتشار، دروازه‌های اندازه و کارایی در CI.
- **دسترس‌پذیری و بومی‌سازی**: ۴۰۹ رشته × fa/ru/en، اعداد/تاریخ بومی، جهت هر بلوک، توضیح TalkBack و اکشن‌های سفارشی، ۵۰۴ نمای بصری طلایی تا متن ۲ برابر.
- **اتوماسیون**: دروازه تفاوت نماهای طلایی، کارگاه بنچمارک، ممیزی کیفیت ایستا، ماتریس شبیه‌ساز اندروید/API، انتشار امضاشده APK+AAB با mapping، چک‌سام و دارایی‌های فروشگاه.
- **سخت‌سازی**: حاشیه امن edge-to-edge، چاپ/اشتراک، راهنمای آفلاین، خطاهای صادقانه با گام بعدی.

### محدودیت‌های صادقانه
- ترجمه آفلاین از **موتور نمایشی جدول عبارات** استفاده می‌کند. وزن‌های واقعی Bergamot با مجوز MPL-2.0 **همراه نیستند**؛ سازوکار ورود/تأیید/بازگردانی بسته پیاده شده و بسته‌های امضاشده در صورت آماده‌بودن نصب می‌شوند.
- OCR تصویری برای لاتین آماده است (ML Kit همراه). OCR تصویری فارسی/عربی و روسی تا اندازه‌گیری دستگاه **دارای دروازه** است؛ ترجمه متن/کلیپ‌بورد کار می‌کند.
- ارائه‌دهنده‌های آنلاین اختیاری و با کلید خودت هستند؛ نسخه آفلاین **مجوز اینترنت ندارد** و هرگز اسکرین‌شات یا متن نمی‌فرستد.
- بررسی‌های دستگاه فیزیکی (باتری/فریم گوشی ضعیف، TalkBack روی دستگاه، بازبینی انسانی کورپوس، اسکرین‌شات فیزیکی فروشگاه) همچنان **دروازه‌های آزمایشگاه انتشار** هستند و ادعای اجرا نمی‌شوند.

## Русский
### Что нового в 2.0
- **Дизайн-система 2.0**: просторная верстка, цели 48dp, живые анимации нажатия/состояний, поддержка уменьшения движения и лёгкого режима, шрифт Vazirmatn для персидского.
- **Проще главная и онбординг**: одно основное действие скриншота, дополнительные инструменты раскрываются по необходимости; 3 повторяемых карточки онбординга.
- **Предложения скриншотов**: учёт «Не беспокоить»/фокуса, полоса таймера пузыря, смахивание, пауза до завтра, «Никогда», отмена во время обработки.
- **Читалка и результат**: сохраняемый размер текста и раскладка столбцом/рядом с синхронной подсветкой, поиск по результату, копирование/отправка/печать, правка OCR и повторный перевод, сохранение в историю.
- **История и глоссарий**: группировка по дням, фильтры, избранное, экспорт JSON, индикатор места, удаление старше 30 дней, отмена удаления; поиск/фильтр глоссария, пары направлений, явное разрешение конфликтов, импорт/экспорт.
- **Настройки и справка**: сгруппированный каталог с поиском, сброс, офлайн-справка, центр приватности, опциональная тактильная отдача (выключена по умолчанию), «О приложении» с версией 2.0.0.
- **Качество OCR**: ограниченная предобработка, калибровка уверенности, правка блоков с низкой уверенностью, склейка переносов кириллицы, честная матрица движков (латиница готова; персидский/кириллический OCR изображений закрыт гейтом; CJK/деванагари не поддерживаются).
- **Качество перевода**: матрица пар с размеченным pivot, проверка/установка/откат офлайн-пакетов, онлайн-провайдеры BYOK с ключом в Android Keystore, примечания о приватности/стоимости, backoff повторов, словарь коротких альтернатив.
- **Лёгкость**: лёгкий режим для слабых устройств/Android Go, очистка кэша при нехватке памяти, наблюдатель без polling/wakelock, разделение по ABI, R8/shrink ресурсов в релизе, CI-гейты размера и производительности.
- **Доступность и локализация**: 409 строк × fa/ru/en, локализованные числа/даты, bidi по блокам, описания TalkBack и пользовательские действия, 504 эталонных визуальных снимка до 2.0× текста.
- **Автоматизация**: golden-проверка скриншотов, job бенчмарков, статический аудит качества, матрица эмуляторов Android/API, подписанный релиз APK+AAB с R8 mapping, контрольными суммами и ассетами магазина.
- **Упрочнение**: безопасные edge-to-edge отступы, печать/отправка, офлайн-справка, честные ошибки со следующим шагом.

### Честные ограничения
- Офлайн-перевод использует детерминированный **демо-движок таблицы фраз**. Реальные веса Bergamot (MPL-2.0) **не включены**; импорт/проверка/откат пакетов реализованы, подписанные пакеты можно установить при наличии.
- OCR изображений готов для латиницы (встроенный ML Kit). Персидский/арабский и кириллический OCR изображений остаются **за гейтом** до замеров на устройстве; текстовый/буферный перевод работает.
- Онлайн-провайдеры опциональны (BYOK); офлайн-сборка **не имеет разрешения INTERNET** и никогда не отправляет скриншоты или текст.
- Проверки на физических устройствах (батарея/кадры слабого телефона, TalkBack на устройстве, человеческая оценка корпуса, физические скриншоты магазина) остаются **явными гейтами релизной лаборатории** и здесь не заявляются выполненными.
