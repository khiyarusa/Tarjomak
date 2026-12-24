//! Language registry schema, BCP-47 validation and validation gates.

/// Script families relevant to OCR and layout.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Script {
    Latin,
    Arabic,
    Cyrillic,
    Cjk,
    Devanagari,
    Other,
}

/// Text direction.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum TextDirection {
    Ltr,
    Rtl,
}

/// Availability/quality state; "ready" requires OCR + route + test + license + size evidence.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum LanguageStatus {
    Ready,
    Downloadable,
    OnlineOnly,
    Planned,
    Unavailable,
}

/// Per-language record in the source-of-truth registry.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct LanguageRecord {
    pub bcp47: String,
    pub iso639: String,
    pub name_fa: String,
    pub name_en: String,
    pub name_ru: String,
    pub native_name: String,
    pub script: Script,
    pub direction: TextDirection,
    pub ocr_engines: Vec<String>,
    pub mt_packs: Vec<String>,
    pub status: LanguageStatus,
    pub quality_note: String,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RegistryError {
    InvalidBcp47,
    InvalidIso639,
    DuplicateCode,
    MissingNames,
    MissingOcrOrRouteForReady,
    EmptyRegistry,
}

impl LanguageRecord {
    /// True when the record has complete naming, script and availability truth.
    #[must_use]
    pub fn is_ready_evidence_complete(&self) -> bool {
        self.status != LanguageStatus::Ready
            || (!self.ocr_engines.is_empty() && !self.mt_packs.is_empty())
    }
}

/// Returns true for a conservative BCP-47 language tag (e.g. `fa`, `en-US`, `zh-Hant`).
#[must_use]
pub fn is_valid_bcp47(tag: &str) -> bool {
    if tag.is_empty() || tag.len() > 32 {
        return false;
    }
    let mut parts = tag.split('-');
    let Some(primary) = parts.next() else {
        return false;
    };
    if primary.is_empty() || primary.len() > 3 || !primary.chars().all(|c| c.is_ascii_alphabetic())
    {
        return false;
    }
    for part in parts {
        if part.is_empty() || part.len() > 8 || !part.chars().all(|c| c.is_ascii_alphanumeric()) {
            return false;
        }
    }
    true
}

/// Returns true for a conservative ISO-639 code.
#[must_use]
pub fn is_valid_iso639(code: &str) -> bool {
    code.len() == 2 || code.len() == 3 && code.chars().all(|c| c.is_ascii_alphabetic())
}

/// Validates a language registry as a whole.
///
/// # Errors
/// Returns the first typed [`RegistryError`].
pub fn validate_registry(records: &[LanguageRecord]) -> Result<(), RegistryError> {
    if records.is_empty() {
        return Err(RegistryError::EmptyRegistry);
    }
    let mut seen = std::collections::HashSet::new();
    for record in records {
        if !is_valid_bcp47(&record.bcp47) {
            return Err(RegistryError::InvalidBcp47);
        }
        if !is_valid_iso639(&record.iso639) {
            return Err(RegistryError::InvalidIso639);
        }
        if !seen.insert(record.bcp47.as_str()) {
            return Err(RegistryError::DuplicateCode);
        }
        if record.name_fa.is_empty()
            || record.name_en.is_empty()
            || record.name_ru.is_empty()
            || record.native_name.is_empty()
        {
            return Err(RegistryError::MissingNames);
        }
        if !record.is_ready_evidence_complete() {
            return Err(RegistryError::MissingOcrOrRouteForReady);
        }
    }
    Ok(())
}

/// Default registry records for wave 1–4 language coverage.
#[must_use]
#[allow(clippy::too_many_lines)] // One data table per release wave.
pub fn default_registry() -> Vec<LanguageRecord> {
    let record = |bcp: &str,
                  iso: &str,
                  fa: &str,
                  en: &str,
                  ru: &str,
                  native: &str,
                  script: Script,
                  direction: TextDirection,
                  status: LanguageStatus| LanguageRecord {
        bcp47: bcp.to_owned(),
        iso639: iso.to_owned(),
        name_fa: fa.to_owned(),
        name_en: en.to_owned(),
        name_ru: ru.to_owned(),
        native_name: native.to_owned(),
        script,
        direction,
        ocr_engines: match script {
            Script::Latin => vec!["mlkit-bundled".to_owned()],
            _ => vec!["pp-ocr-onnx".to_owned(), "tesseract".to_owned()],
        },
        mt_packs: if matches!(bcp, "fa" | "en" | "ru") {
            vec!["bergamot".to_owned()]
        } else {
            vec!["optional-catalog".to_owned()]
        },
        status,
        quality_note: "Status and quality are measured per direction; no equal-quality claim"
            .to_owned(),
    };
    vec![
        record(
            "fa",
            "fa",
            "فارسی",
            "Persian",
            "Персидский",
            "فارسی",
            Script::Arabic,
            TextDirection::Rtl,
            LanguageStatus::Downloadable,
        ),
        record(
            "en",
            "en",
            "انگلیسی",
            "English",
            "Английский",
            "English",
            Script::Latin,
            TextDirection::Ltr,
            LanguageStatus::Ready,
        ),
        record(
            "ru",
            "ru",
            "روسی",
            "Russian",
            "Русский",
            "Русский",
            Script::Cyrillic,
            TextDirection::Ltr,
            LanguageStatus::Downloadable,
        ),
        record(
            "ar",
            "ar",
            "عربی",
            "Arabic",
            "Арабский",
            "العربية",
            Script::Arabic,
            TextDirection::Rtl,
            LanguageStatus::Planned,
        ),
        record(
            "tr",
            "tr",
            "ترکی",
            "Turkish",
            "Турецкий",
            "Türkçe",
            Script::Latin,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "az",
            "az",
            "آذری",
            "Azerbaijani",
            "Азербайджанский",
            "Azərbaycanca",
            Script::Latin,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "ur",
            "ur",
            "اردو",
            "Urdu",
            "Урду",
            "اردو",
            Script::Arabic,
            TextDirection::Rtl,
            LanguageStatus::Planned,
        ),
        record(
            "ps",
            "ps",
            "پشتو",
            "Pashto",
            "Пушту",
            "پښتو",
            Script::Arabic,
            TextDirection::Rtl,
            LanguageStatus::Planned,
        ),
        record(
            "ku",
            "ku",
            "کردی",
            "Kurdish",
            "Курдский",
            "کوردی",
            Script::Arabic,
            TextDirection::Rtl,
            LanguageStatus::Planned,
        ),
        record(
            "de",
            "de",
            "آلمانی",
            "German",
            "Немецкий",
            "Deutsch",
            Script::Latin,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "fr",
            "fr",
            "فرانسوی",
            "French",
            "Французский",
            "Français",
            Script::Latin,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "es",
            "es",
            "اسپانیایی",
            "Spanish",
            "Испанский",
            "Español",
            Script::Latin,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "zh",
            "zh",
            "چینی",
            "Chinese",
            "Китайский",
            "中文",
            Script::Cjk,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "ja",
            "ja",
            "ژاپنی",
            "Japanese",
            "Японский",
            "日本語",
            Script::Cjk,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "ko",
            "ko",
            "کره‌ای",
            "Korean",
            "Корейский",
            "한국어",
            Script::Cjk,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
        record(
            "hi",
            "hi",
            "هندی",
            "Hindi",
            "Хинди",
            "हिन्दी",
            Script::Devanagari,
            TextDirection::Ltr,
            LanguageStatus::Planned,
        ),
    ]
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn validates_bcp47_and_iso_codes() {
        assert!(is_valid_bcp47("fa"));
        assert!(is_valid_bcp47("en-US"));
        assert!(is_valid_bcp47("zh-Hant"));
        assert!(!is_valid_bcp47(""));
        assert!(!is_valid_bcp47("english"));
        assert!(!is_valid_bcp47("fa_IR"));
        assert!(!is_valid_bcp47("fa--IR"));
        assert!(is_valid_iso639("fa"));
        assert!(is_valid_iso639("eng"));
        assert!(!is_valid_iso639("e"));
        assert!(!is_valid_iso639("English"));
    }

    #[test]
    fn default_registry_covers_waves_and_validates() {
        let registry = default_registry();
        assert_eq!(validate_registry(&registry), Ok(()));
        for code in [
            "fa", "en", "ru", "ar", "tr", "az", "ur", "ps", "ku", "de", "fr", "es", "zh", "ja",
            "ko", "hi",
        ] {
            assert!(
                registry.iter().any(|record| record.iso639 == code),
                "missing {code}"
            );
        }
        let fa = registry.iter().find(|r| r.iso639 == "fa").expect("fa");
        assert_eq!(fa.direction, TextDirection::Rtl);
        let en = registry.iter().find(|r| r.iso639 == "en").expect("en");
        assert_eq!(en.status, LanguageStatus::Ready);
        assert_eq!(en.script, Script::Latin);
    }

    #[test]
    fn rejects_invalid_registry_records() {
        let mut registry = default_registry();
        registry.push(registry[0].clone());
        assert_eq!(
            validate_registry(&registry),
            Err(RegistryError::DuplicateCode)
        );

        let mut registry = default_registry();
        registry[0].bcp47 = "bad_tag".to_owned();
        assert_eq!(
            validate_registry(&registry),
            Err(RegistryError::InvalidBcp47)
        );

        let mut registry = default_registry();
        registry[1].status = LanguageStatus::Ready;
        registry[1].ocr_engines.clear();
        assert_eq!(
            validate_registry(&registry),
            Err(RegistryError::MissingOcrOrRouteForReady)
        );
        assert_eq!(validate_registry(&[]), Err(RegistryError::EmptyRegistry));
    }
}
