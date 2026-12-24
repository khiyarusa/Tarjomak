# Translation quality v2 — offline packs and online BYOK (stage 74)

## Pair matrix (`translate/PairMatrix.kt`)
| Pair | Engine route | Status | Quality/notes |
|---|---|---|---|
| en→fa | offline phrase-table demo (real Bergamot pack slot ~21 MB class) | direct | 20/20 demo fixture, real pack pending |
| fa→en | offline phrase-table demo (real pack slot ~22 MB class) | direct | 20/20 demo fixture, real pack pending |
| en→ru / ru→en | offline pack slot / online optional | online_optional | not measured; honest label |
| fa→ru / ru→fa | pivot via English | offline_pivot_labeled | two-step labeled, not direct |

## Offline packs & routing
- Pack v2 supports signed Ed25519 envelope verify, SHA-256 per-file verify, atomic install/rollback, resumable download offsets, repair decisions (Rust `pack`, `pack_v2`; Kotlin `PackManager`).
- Pipeline: normalization, placeholder protection/restore, sentence segmentation, glossary pre/post, pivot routing with explicit pivot costs/labels (`routing`), bounded LRU cache keyed by image+versions+direction (glossary version invalidation test), progressive per-block results/cancel.
- Evaluation fixtures `tools/translation_eval.py` gate char-F1≥0.7, token≥0.95, numeric≥0.98 over en↔fa, en↔ru, pivot fa→ru fixture; runs in docs check CI. Real human adequacy remains rubric gate.

## Online BYOK framework
- Rust `online`/`providers`: provider kinds DeepL/Google/Azure/Amazon/LibreTranslate/Custom, consent required, raw secrets rejected (Keystore ref only), daily cost cap, offline-flavor forbidden, no automatic online fallback, redacted key labels; request/response contracts + HTTP 401/429/456 mapping/Retry-After clamp 1–3600s.
- Kotlin `SecretStore`: AES-GCM Android Keystore cipher, stores ciphertext only; `SecretVault` pure round-trip test asserts plaintext never stored.
- `OnlineProvidersScreen` (Settings → Advanced): explicit privacy/cost notes in fa/ru/en per provider, masked key entry, key saved/removed status; offline build never sends text automatically.
- `RetryPolicy` backoff capped 4s with Retry-After; `OnlineProviderManager` provider metadata; `WordAlternatives` curated dictionary view for short words with POS hints (5 en→fa + 3 fa→en entries, clearly not full dictionary).
- Honest limits UI: demo offline engine labeled; unmeasured pairs online-only/optional; original always available.
