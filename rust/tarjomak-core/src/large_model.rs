//! Strong-device optional large offline model policy (spike stage 54).

/// Candidate large model metadata (licenses/weights verified at integration).
#[derive(Debug, Clone, PartialEq)]
pub struct LargeModelCandidate {
    pub id: String,
    pub approx_ram_mb: u32,
    pub approx_size_mb: u32,
    pub min_device_ram_mb: u32,
    pub license_ok: bool,
    pub commercial_use_ok: bool,
}

/// Why a candidate cannot run right now.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum LargeModelBlock {
    LicenseNotVerified,
    NonCommercialWeight,
    DeviceRamTooLow,
    ThermalHot,
    BatterySaver,
    StorageInsufficient,
}

/// Eligibility result.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum LargeModelDecision {
    Eligible,
    Blocked(LargeModelBlock),
}

/// Evaluates whether the optional large model may be offered/loaded.
#[must_use]
pub fn evaluate_large_model(
    candidate: &LargeModelCandidate,
    device_ram_mb: u32,
    free_storage_mb: u32,
    thermal_hot: bool,
    battery_saver: bool,
) -> LargeModelDecision {
    if !candidate.license_ok {
        return LargeModelDecision::Blocked(LargeModelBlock::LicenseNotVerified);
    }
    if !candidate.commercial_use_ok {
        return LargeModelDecision::Blocked(LargeModelBlock::NonCommercialWeight);
    }
    if device_ram_mb
        < candidate
            .min_device_ram_mb
            .max(candidate.approx_ram_mb.saturating_mul(2))
    {
        return LargeModelDecision::Blocked(LargeModelBlock::DeviceRamTooLow);
    }
    if thermal_hot {
        return LargeModelDecision::Blocked(LargeModelBlock::ThermalHot);
    }
    if battery_saver {
        return LargeModelDecision::Blocked(LargeModelBlock::BatterySaver);
    }
    if free_storage_mb < candidate.approx_size_mb.saturating_add(512) {
        return LargeModelDecision::Blocked(LargeModelBlock::StorageInsufficient);
    }
    LargeModelDecision::Eligible
}

/// Large offline models are opt-in and not offered in v1 default UI until measured.
#[must_use]
pub const fn large_model_enabled_by_default() -> bool {
    false
}

#[cfg(test)]
mod tests {
    use super::*;

    fn candidate() -> LargeModelCandidate {
        LargeModelCandidate {
            id: "strong-device-translator".to_owned(),
            approx_ram_mb: 2500,
            approx_size_mb: 1800,
            min_device_ram_mb: 8192,
            license_ok: true,
            commercial_use_ok: true,
        }
    }

    #[test]
    fn eligible_only_on_strong_cool_device_with_space() {
        assert_eq!(
            evaluate_large_model(&candidate(), 8192, 4096, false, false),
            LargeModelDecision::Eligible
        );
        assert_eq!(
            evaluate_large_model(&candidate(), 4096, 4096, false, false),
            LargeModelDecision::Blocked(LargeModelBlock::DeviceRamTooLow)
        );
        assert_eq!(
            evaluate_large_model(&candidate(), 16384, 4096, true, false),
            LargeModelDecision::Blocked(LargeModelBlock::ThermalHot)
        );
    }

    #[test]
    fn battery_storage_and_license_block() {
        assert_eq!(
            evaluate_large_model(&candidate(), 16384, 4096, false, true),
            LargeModelDecision::Blocked(LargeModelBlock::BatterySaver)
        );
        assert_eq!(
            evaluate_large_model(&candidate(), 16384, 1000, false, false),
            LargeModelDecision::Blocked(LargeModelBlock::StorageInsufficient)
        );
        let mut bad = candidate();
        bad.license_ok = false;
        assert_eq!(
            evaluate_large_model(&bad, 16384, 8192, false, false),
            LargeModelDecision::Blocked(LargeModelBlock::LicenseNotVerified)
        );
        let mut nc = candidate();
        nc.commercial_use_ok = false;
        assert_eq!(
            evaluate_large_model(&nc, 16384, 8192, false, false),
            LargeModelDecision::Blocked(LargeModelBlock::NonCommercialWeight)
        );
        assert!(!large_model_enabled_by_default());
    }
}
