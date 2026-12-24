# Store declarations draft — Tarjomak / ترجمک

> Draft for Iranian stores and (only if owner approves) Google Play. Offline primary flavor declares **no INTERNET permission** and has no analytics, ads, accounts or cloud translation.

## English
- **App purpose:** offline screenshot translator (OCR + on-device translation), with user-initiated image import, share target, clipboard text and optional screenshot suggestions.
- **Network:** none in the offline flavor; manifests are audited in CI for INTERNET/ACCESS_NETWORK_STATE/AD_ID removal. Pack import is from user-picked local files.
- **Sensitive permissions and disclosure:**
  - `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` (≤ API 32): only after an explanation screen, used solely to observe new screenshot entries for optional suggestions. Denial leaves picker/share/clipboard fully usable.
  - `SYSTEM_ALERT_WINDOW`: optional suggestion bubble; denial falls back to notifications.
  - `POST_NOTIFICATIONS`: optional suggestion/fallback and foreground watcher notification with Pause/Stop.
  - `FOREGROUND_SERVICE` (`dataSync` type): keeps the opt-in screenshot observer alive with an honest persistent notification; user can pause/stop anytime.
- **Data safety:** history off by default; images/text processed on-device; temporary files in app cache auto-deleted; no OCR/image content in logs; diagnostics are redacted and user-initiated; backup excluded (`allowBackup=false`, data extraction rules).
- **Third-party components:** bundled ML Kit Text Recognition (ML Kit terms; transitive network permissions explicitly removed for offline flavor), Vazirmatn font (OFL-1.1), Bergamot/models metadata (MPL-2.0; model weights not in APK unless full build assets). See `NOTICE.md`.
- **Quality honesty:** offline translation is labeled as good for everyday text; original text stays available; low-confidence/needs-review blocks are marked. Human adequacy gate in `docs/corpus-review-rubric.md` must be recorded before release claims.

## فارسی
- **هدف برنامه:** مترجم آفلاین اسکرین‌شات (تشخیص متن و ترجمه روی دستگاه) با ورود دستی تصویر، اشتراک‌گذاری، کلیپ‌بورد و پیشنهاد اختیاری اسکرین‌شات.
- **شبکه:** در نسخه آفلاین هیچ مجوز اینترنتی وجود ندارد و ممیزی CI حذف INTERNET/ACCESS_NETWORK_STATE/AD_ID را بررسی می‌کند. بسته‌ها فقط از فایل محلی انتخاب‌شده کاربر وارد می‌شوند.
- **مجوزهای حساس و افشای شفاف:** دسترسی تصاویر فقط پس از صفحه توضیح برای پیشنهاد اسکرین‌شات تازه؛ نمایش روی برنامه‌ها فقط برای حباب پیشنهاد با fallback اعلان؛ اعلان‌ها برای پیشنهاد/سرویس با دکمه توقف؛ سرویس پیش‌زمینه با اعلان صادقانه و قابلیت توقف.
- **حریم خصوصی:** تاریخچه پیش‌فرض خاموش؛ پردازش روی دستگاه؛ حذف خودکار فایل‌های موقت؛ بدون ثبت متن/تصویر در لاگ؛ تشخیص‌ها پاک‌سازی‌شده و با اقدام کاربر؛ خروج از پشتیبان‌گیری.
- **اجزا:** ML Kit همراه (با حذف مجوزهای شبکه)، فونت وزیرمتن (OFL)، برگاموت/مدل‌ها (MPL-2.0؛ وزن‌ها در گیت نیستند). جزئیات در `NOTICE.md`.

## Pre-submission checklist
- [ ] Privacy policy published (fa/en) at stable URL / in-app link.
- [ ] Permission declaration video/text recorded for media + overlay + FGS.
- [ ] Release build manifest merged audit output archived.
- [ ] Human corpus review evidence recorded in PROGRESS.
- [ ] Store listing fa/ru/en + screenshots prepared (stage 37).
