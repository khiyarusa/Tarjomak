//! Distribution flavor policy: offline no-network vs optional downloadable ML Kit Translate flavor.

/// Distribution flavor kind.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum FlavorKind {
    Offline,
    StoreOptional,
}

/// Engine availability label shown in UI.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct EngineLabel {
    pub engine_id: String,
    pub label_fa: String,
    pub label_ru: String,
    pub label_en: String,
    pub requires_network_permission: bool,
    pub downloadable_model: bool,
}

/// Downloadable language entry metadata for the optional flavor.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct DownloadableLanguage {
    pub bcp47: String,
    pub display_name: String,
    pub approx_mb: u32,
    pub privacy_note: String,
}

/// Whether the offline flavor may request network permission.
#[must_use]
pub const fn offline_allows_network_permission() -> bool {
    false
}

/// Whether an engine belongs only to the separate optional flavor.
#[must_use]
pub fn requires_separate_flavor(engine_id: &str) -> bool {
    mirror_eq(engine_id, "mlkit-translate")
}

/// Whether an engine can be bundled in the strict no-INTERNET offline flavor.
#[must_use]
pub fn allowed_in_offline_flavor(engine_id: &str) -> bool {
    matches!(
        engine_id,
        "bergamot-light" | "argos-opus" | "large-model-quality"
    )
}

/// Returns honest labels for the engines exposed in a flavor.
#[must_use]
pub fn engine_labels(flavor: FlavorKind) -> Vec<EngineLabel> {
    let mut labels = vec![EngineLabel {
        engine_id: "bergamot-light".to_owned(),
        label_fa: "برگاموت آفلاین (پیش‌فرض)".to_owned(),
        label_ru: "Bergamot офлайн (по умолчанию)".to_owned(),
        label_en: "Bergamot offline (default)".to_owned(),
        requires_network_permission: false,
        downloadable_model: false,
    }];
    if flavor == FlavorKind::StoreOptional {
        labels.push(EngineLabel {
            engine_id: "mlkit-translate".to_owned(),
            label_fa: "ML Kit Translate (مدل دانلودی، فقط نسخه اختیاری)".to_owned(),
            label_ru: "ML Kit Translate (загружаемая модель, только опциональная сборка)"
                .to_owned(),
            label_en: "ML Kit Translate (downloadable model, optional flavor only)".to_owned(),
            requires_network_permission: true,
            downloadable_model: true,
        });
    }
    labels
}

/// Downloadable language catalog for the optional flavor (sizes are approximate labels, not promises).
#[must_use]
pub fn downloadable_languages() -> Vec<DownloadableLanguage> {
    ["fa", "ru", "en", "ar", "tr", "de", "fr", "es"]
        .into_iter()
        .map(|code| DownloadableLanguage {
            bcp47: code.to_owned(),
            display_name: code.to_owned(),
            approx_mb: 30,
            privacy_note: "Downloaded over network in optional flavor; processed on device afterwards; not available in offline flavor".to_owned(),
        })
        .collect()
}

fn mirror_eq(a: &str, b: &str) -> bool {
    a.eq_ignore_ascii_case(b)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn offline_flavor_never_uses_network_engines() {
        assert!(!offline_allows_network_permission());
        assert!(!allowed_in_offline_flavor("mlkit-translate"));
        assert!(allowed_in_offline_flavor("bergamot-light"));
        assert!(requires_separate_flavor("MLKit-Translate"));
        let offline = engine_labels(FlavorKind::Offline);
        assert_eq!(offline.len(), 1);
        assert!(offline
            .iter()
            .all(|label| !label.requires_network_permission));
    }

    #[test]
    fn optional_flavor_labels_engine_and_privacy_honestly() {
        let labels = engine_labels(FlavorKind::StoreOptional);
        assert_eq!(labels.len(), 2);
        let mlkit = labels
            .iter()
            .find(|l| l.engine_id == "mlkit-translate")
            .expect("mlkit");
        assert!(mlkit.downloadable_model);
        assert!(mlkit.requires_network_permission);
        assert!(mlkit.label_fa.contains("دانلودی"));
        assert!(mlkit.label_en.contains("optional flavor"));
    }

    #[test]
    fn downloadable_language_entries_carry_privacy_note() {
        let languages = downloadable_languages();
        assert!(languages.len() >= 6);
        assert!(languages.iter().any(|l| l.bcp47 == "fa"));
        assert!(languages
            .iter()
            .all(|l| l.privacy_note.contains("not available in offline flavor")));
    }
}
