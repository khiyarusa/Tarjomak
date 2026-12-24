//! Translation quality modes with honest labels and per-device budgets.

/// Device performance tier used by budgets.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum DeviceTier {
    Weak,
    Medium,
    Strong,
}

/// User-selectable quality mode.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum QualityMode {
    Fast,
    Balanced,
    High,
    Online,
}

/// Profiled execution budgets for a quality mode.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct QualityProfile {
    pub mode: QualityMode,
    pub beam_width: u8,
    pub max_latency_ms: u32,
    pub max_blocks_per_batch: u8,
    pub requires_online_consent: bool,
    pub label_fa: &'static str,
    pub label_ru: &'static str,
    pub label_en: &'static str,
}

impl QualityMode {
    /// Honest trilingual labels (online is always labeled separately).
    #[must_use]
    pub fn label(self) -> (&'static str, &'static str, &'static str) {
        match self {
            Self::Fast => ("سریع (آفلاین)", "Быстро (офлайн)", "Fast (offline)"),
            Self::Balanced => (
                "متعادل (آفلاین)",
                "Сбалансированно (офлайн)",
                "Balanced (offline)",
            ),
            Self::High => (
                "کیفیت بالا (آفلاین)",
                "Высокое качество (офлайн)",
                "High quality (offline)",
            ),
            Self::Online => (
                "آنلاین با کلید کاربر",
                "Онлайн с ключом пользователя",
                "Online with user key",
            ),
        }
    }
}

/// Resolves a requested mode against device tier and thermal constraints.
/// Weak/hot devices downgrade High to Balanced; Online always requires explicit consent.
#[must_use]
pub fn resolve_profile(mode: QualityMode, tier: DeviceTier, thermal_hot: bool) -> QualityProfile {
    let effective = match mode {
        QualityMode::High if tier == DeviceTier::Weak || thermal_hot => QualityMode::Balanced,
        other => other,
    };
    let (beam, latency, batch, consent) = match effective {
        QualityMode::Fast => (1, 2500, 12, false),
        QualityMode::Balanced => (2, 4000, 8, false),
        QualityMode::High => (4, 8000, 4, false),
        QualityMode::Online => (1, 6000, 8, true),
    };
    let (fa, ru, en) = effective.label();
    QualityProfile {
        mode: effective,
        beam_width: beam,
        max_latency_ms: latency,
        max_blocks_per_batch: batch,
        requires_online_consent: consent,
        label_fa: fa,
        label_ru: ru,
        label_en: en,
    }
}

/// Online mode is never allowed without consent and without a user key.
#[must_use]
pub fn can_use_online_mode(has_user_key: bool, consent_granted: bool) -> bool {
    has_user_key && consent_granted
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn modes_have_honest_distinct_labels_and_budgets() {
        let fast = resolve_profile(QualityMode::Fast, DeviceTier::Weak, false);
        let balanced = resolve_profile(QualityMode::Balanced, DeviceTier::Medium, false);
        let high = resolve_profile(QualityMode::High, DeviceTier::Strong, false);
        assert_eq!(fast.beam_width, 1);
        assert!(balanced.max_blocks_per_batch > high.max_blocks_per_batch);
        assert!(high.beam_width > balanced.beam_width);
        assert!(high.label_en.contains("offline"));
        assert!(high.label_fa.contains("آفلاین"));
        assert!(high.label_ru.contains("офлайн"));
    }

    #[test]
    fn weak_or_hot_downgrades_high_and_online_requires_consent() {
        assert_eq!(
            resolve_profile(QualityMode::High, DeviceTier::Weak, false).mode,
            QualityMode::Balanced
        );
        assert_eq!(
            resolve_profile(QualityMode::High, DeviceTier::Strong, true).mode,
            QualityMode::Balanced
        );
        let online = resolve_profile(QualityMode::Online, DeviceTier::Strong, false);
        assert!(online.requires_online_consent);
        assert!(online.label_en.contains("Online"));
        assert!(!can_use_online_mode(true, false));
        assert!(!can_use_online_mode(false, true));
        assert!(can_use_online_mode(true, true));
    }
}
