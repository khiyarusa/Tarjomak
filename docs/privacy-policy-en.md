# Tarjomak Privacy Policy (2.0.0)

Tarjomak works on your phone. The **offline build has no INTERNET permission**; screenshots, recognized text and translations never leave the device. There are no ads, analytics, trackers or crash reporters that send image/text content.

- **History and glossary:** History is off by default. When you enable it, items are stored only in app-private storage on this device; favorites, biometric lock, export and delete are under your control. Glossary entries stay on-device. Diagnostics are redacted and contain no OCR text or images.
- **Permissions:** Photo access is requested only for the opt-in screenshot suggestion feature; share/import/picker paths work without it. Overlay permission is optional for the suggestion bubble. Notifications are optional; the foreground watcher notification is shown only while suggestions are enabled and explains why.
- **Online providers (optional BYOK):** Offline build never sends text. If you explicitly enable an online provider and confirm a translation, only the selected text is sent to that provider; no images are uploaded. API keys are encrypted with Android Keystore and never logged. Provider privacy/cost notes and retry/fallback behavior are shown before use.
- **Model packs:** No model weights are committed to the repository. Pack imports are local files you choose; offline build performs no network requests.
- **Deletion:** Delete history, glossary, drafts, cache and personal data from the Privacy center; Android backup of app data is disabled.
- **Honest limits:** Offline translation currently uses a deterministic phrase-table demo engine; real MPL-2.0 Bergamot weights are not bundled. Physical-device QA and human corpus review remain release-lab gates.
