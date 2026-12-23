# Research Snapshot — OCR & Translation (2026-12-24)
> پژوهش روز دنیا و گیت‌هاب؛ هر ادعا هنگام یکپارچه‌سازی از منبع رسمی دوباره بررسی می‌شود.

## اصل
هیچ موتور واحدی برای همه زبان‌ها و گوشی‌ها بهترین نیست. معماری چندلایه است: سبک داخلی، بسته دانلودی، مدل بزرگ اختیاری گوشی قوی، آنلاین فقط BYOK. «همه زبان‌ها» یعنی مسیر و وضعیت شفاف برای هر زبان، نه کیفیت برابر.

## OCR
| گزینه | نقش | محدودیت |
|---|---|---|
| ML Kit bundled | لاتین/چینی/دواناگری/ژاپنی/کره‌ای، سریع و آفلاین | فارسی/روسی ندارد |
| PP-OCRv5/v6 + RapidOCR ONNX | موتور باز فارسی/عربی/روسی و زبان‌های بیشتر، Apache-2.0 | پیش/پس‌پردازش دقیق و مدل هر خط لازم است |
| Tesseract 5 | پشتیبان fas/rus و ۱۰۰+ زبان | اسکرین‌شات شلوغ ضعیف‌تر |
| EasyOCR/docTR/Surya | بنچمارک CI و چیدمان | سنگین یا مجوز وزن‌ها؛ پیش‌فرض موبایل نیست |
| OCR ابری | فقط رضایت جدا | هزینه و حریم خصوصی |
منابع: https://huggingface.co/monkt/paddleocr-onnx و https://github.com/jingsongliujing/OnnxOCR و https://www.llamaindex.ai/blog/best-ocr-libraries-for-developers

## ترجمه آفلاین
1. Bergamot/Marian: پیش‌فرض سبک int8، مدل جهت‌دار حدود ۲۰–۴۵MB در کاتالوگ فایرفاکس، MPL-2.0، pivot انگلیسی با برچسب دومرحله‌ای. https://github.com/browsermt/bergamot-translator/blob/HEAD/wasm/module/README.md
2. Argos/OPUS-MT + CTranslate2: بسته باز جایگزین، فارسی و روسی و pivot خودکار؛ بومی‌سازی اندروید باید در spike ثابت شود. https://github.com/argosopentech/argos-translate
3. ML Kit Translate: ده‌ها زبان، مدل دانلودی و بعد آفلاین؛ flavor جدا به علت دانلود/وابستگی گوگل. https://developers.google.com/ml-kit/language/translation/translation-language-support
4. مدل بزرگ کیفیت: Hy-MT2/Hy-MT3 1.8B، TranslateGemma 4B با شرایط Gemma، MADLAD-400 با پوشش گسترده، Index-Translate؛ فقط گوشی قوی و رضایت حجم/RAM. NLLB/Seamless به علت مجوز غیرتجاری پیش‌فرض محصول نیست. https://insiderllm.com/guides/best-local-llms-translation/ و https://vdf.ai/blog/best-local-llm-for-translation/
5. LibreTranslate خودمیزبان: سرور انتخابی کاربر، نه سرور ما.

## آنلاین اختیاری
DeepL (فارسی در فهرست: https://support.deepl.com/hc/en-us/articles/360019925219-DeepL-Translator-languages )، Google Cloud، Azure، Amazon و endpoint سفارشی؛ فقط کلید کاربر، بدون کلید داخل APK.

## نتیجه
پیش‌فرض آفلاین و خصوصی می‌ماند. هر زبان وضعیت آماده/دانلودی/آنلاین/ناموجود و کیفیت اندازه‌گیری‌شده دارد.
