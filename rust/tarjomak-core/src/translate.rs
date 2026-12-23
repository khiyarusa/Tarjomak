//! Translation runtime contract and deterministic smoke fixture.

/// Pinned browsermt/bergamot-translator commit used by native builds.
pub const BERGAMOT_PINNED_COMMIT: &str = "9271618ebbdc5d21ac4dc4df9e72beb7ce644774";
/// Engine id for the smoke fixture; never used for production quality claims.
pub const SMOKE_ENGINE_ID: &str = "bergamot-shim-smoke";

/// Typed translation failures shared with the app.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum TranslationError {
    EmptyInput,
    ModelMissing,
    UnsupportedDirection,
    EngineFailure,
    Cancelled,
}

/// Minimal runtime boundary a native model implementation must satisfy.
pub trait Translator {
    fn engine_id(&self) -> &'static str;
    /// Translates text for the requested language pair.
    ///
    /// # Errors
    /// Returns a typed [`TranslationError`] for empty input, unsupported
    /// directions, missing models, cancellation or engine failure.
    fn translate(
        &self,
        text: &str,
        source_lang: &str,
        target_lang: &str,
    ) -> Result<String, TranslationError>;
}

/// Deterministic smoke translator used to verify the FFI/JNI path before
/// real Bergamot model packs are installed in stages 12-14.
#[derive(Debug, Default)]
pub struct SmokeTranslator;

impl SmokeTranslator {
    /// Creates the smoke translator.
    #[must_use]
    pub fn new() -> Self {
        Self
    }

    /// Translates a small fixed phrase set; unknown phrases report unsupported.
    #[must_use]
    pub fn translate_known(
        &self,
        text: &str,
        source_lang: &str,
        target_lang: &str,
    ) -> Option<String> {
        let trimmed = text.trim();
        if trimmed.is_empty() {
            return None;
        }
        let source = source_lang.trim().to_ascii_lowercase();
        let target = target_lang.trim().to_ascii_lowercase();
        let key = trimmed.to_lowercase();
        match (source.as_str(), target.as_str(), key.as_str()) {
            ("en", "fa", "hello") => Some("سلام".to_owned()),
            ("en", "fa", "settings") => Some("تنظیمات".to_owned()),
            ("en", "fa", "offline translation") => Some("ترجمه آفلاین".to_owned()),
            ("fa", "en", "سلام") | ("ru", "en", "привет") => Some("hello".to_owned()),
            ("fa", "en", "تنظیمات") => Some("settings".to_owned()),
            ("en", "ru", "hello") => Some("привет".to_owned()),
            _ => None,
        }
    }
}

impl Translator for SmokeTranslator {
    fn engine_id(&self) -> &'static str {
        SMOKE_ENGINE_ID
    }

    fn translate(
        &self,
        text: &str,
        source_lang: &str,
        target_lang: &str,
    ) -> Result<String, TranslationError> {
        if text.trim().is_empty() {
            return Err(TranslationError::EmptyInput);
        }
        self.translate_known(text, source_lang, target_lang)
            .ok_or(TranslationError::UnsupportedDirection)
    }
}

/// Convenience smoke helper exposed through `UniFFI`.
#[must_use]
pub fn smoke_translate(text: &str, source_lang: &str, target_lang: &str) -> Option<String> {
    SmokeTranslator::new().translate_known(text, source_lang, target_lang)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn pinned_commit_is_full_sha() {
        assert_eq!(BERGAMOT_PINNED_COMMIT.len(), 40);
        assert!(BERGAMOT_PINNED_COMMIT
            .chars()
            .all(|ch| ch.is_ascii_hexdigit()));
    }

    #[test]
    fn smoke_translator_handles_known_phrases() {
        let translator = SmokeTranslator::new();
        assert_eq!(
            translator.translate("Hello", "en", "fa"),
            Ok("سلام".to_owned())
        );
        assert_eq!(
            translator.translate("سلام", "fa", "en"),
            Ok("hello".to_owned())
        );
        assert_eq!(
            translator.translate("Hello", "en", "ru"),
            Ok("привет".to_owned())
        );
    }

    #[test]
    fn smoke_translator_reports_typed_errors() {
        let translator = SmokeTranslator::new();
        assert_eq!(
            translator.translate("  ", "en", "fa"),
            Err(TranslationError::EmptyInput)
        );
        assert_eq!(
            translator.translate("unknown phrase", "en", "fa"),
            Err(TranslationError::UnsupportedDirection)
        );
        assert_eq!(translator.engine_id(), SMOKE_ENGINE_ID);
    }
}
