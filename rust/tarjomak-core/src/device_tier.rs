//! Device-tier tuning across weak/medium/strong devices, thermal and battery state.

use crate::quality_mode::DeviceTier;

/// Thermal bucket mapped from Android `PowerManager` thermal status.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum ThermalBand {
    Nominal,
    Fair,
    Serious,
    Critical,
}

/// Battery bucket.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum BatteryBand {
    Charging,
    High,
    Medium,
    Low,
}

/// Derived runtime tuning for OCR/translation/UI.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct TierTuning {
    pub tier: DeviceTier,
    pub max_ocr_edge: u32,
    pub beam_width: u8,
    pub max_workers: u8,
    pub ambient_animation: bool,
    pub second_pass_enabled: bool,
    pub max_loaded_packs: u8,
}

/// Applies tier budgets and further lightens under heat or low battery.
#[must_use]
pub fn tune(tier: DeviceTier, thermal: ThermalBand, battery: BatteryBand) -> TierTuning {
    let (base_edge, base_beam, base_workers, ambient, second, packs) = match tier {
        DeviceTier::Weak => (2048, 1, 2, false, false, 1),
        DeviceTier::Medium => (2560, 2, 3, true, true, 2),
        DeviceTier::Strong => (2560, 4, 4, true, true, 4),
    };
    let hot = matches!(thermal, ThermalBand::Serious | ThermalBand::Critical);
    let low_battery = battery == BatteryBand::Low;
    let constrained = hot || low_battery;

    TierTuning {
        tier,
        max_ocr_edge: if constrained {
            base_edge.min(2048)
        } else {
            base_edge
        },
        beam_width: if hot { 1 } else { base_beam },
        max_workers: if constrained {
            base_workers.min(2)
        } else {
            base_workers
        },
        ambient_animation: ambient && !constrained,
        second_pass_enabled: second
            && thermal == ThermalBand::Nominal
            && battery != BatteryBand::Low,
        max_loaded_packs: if constrained { 1 } else { packs },
    }
}

/// Parses Android thermal status integer (`PowerManager` constants) conservatively.
#[must_use]
pub fn thermal_from_android_status(status: i32) -> ThermalBand {
    match status {
        i32::MIN..=0 => ThermalBand::Nominal,
        1 => ThermalBand::Fair,
        2 | 3 => ThermalBand::Serious,
        _ => ThermalBand::Critical,
    }
}

/// Maps battery percentage + charging state to a band.
#[must_use]
pub fn battery_band(percent: u8, charging: bool) -> BatteryBand {
    if charging {
        BatteryBand::Charging
    } else if percent >= 50 {
        BatteryBand::High
    } else if percent >= 20 {
        BatteryBand::Medium
    } else {
        BatteryBand::Low
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn tiers_have_distinct_budgets() {
        let weak = tune(DeviceTier::Weak, ThermalBand::Nominal, BatteryBand::High);
        let medium = tune(DeviceTier::Medium, ThermalBand::Nominal, BatteryBand::High);
        let strong = tune(
            DeviceTier::Strong,
            ThermalBand::Nominal,
            BatteryBand::Charging,
        );
        assert!(!weak.ambient_animation);
        assert!(!weak.second_pass_enabled);
        assert_eq!(weak.max_loaded_packs, 1);
        assert!(medium.ambient_animation);
        assert!(strong.beam_width > medium.beam_width);
        assert!(strong.max_loaded_packs > medium.max_loaded_packs);
        assert!(weak.max_ocr_edge <= medium.max_ocr_edge);
    }

    #[test]
    fn heat_and_low_battery_enter_constrained_mode() {
        let hot = tune(
            DeviceTier::Strong,
            ThermalBand::Serious,
            BatteryBand::Charging,
        );
        assert!(!hot.ambient_animation);
        assert!(!hot.second_pass_enabled);
        assert_eq!(hot.beam_width, 1);
        assert_eq!(hot.max_ocr_edge, 2048);
        assert_eq!(hot.max_workers, 2);
        assert_eq!(hot.max_loaded_packs, 1);

        let low = tune(DeviceTier::Strong, ThermalBand::Nominal, BatteryBand::Low);
        assert!(!low.ambient_animation);
        assert!(!low.second_pass_enabled);
        assert_eq!(low.max_workers, 2);

        let fair = tune(DeviceTier::Strong, ThermalBand::Fair, BatteryBand::High);
        assert!(fair.ambient_animation);
        assert!(!fair.second_pass_enabled);
    }

    #[test]
    fn maps_android_status_and_battery_bands() {
        assert_eq!(thermal_from_android_status(0), ThermalBand::Nominal);
        assert_eq!(thermal_from_android_status(2), ThermalBand::Serious);
        assert_eq!(thermal_from_android_status(9), ThermalBand::Critical);
        assert_eq!(battery_band(10, true), BatteryBand::Charging);
        assert_eq!(battery_band(60, false), BatteryBand::High);
        assert_eq!(battery_band(30, false), BatteryBand::Medium);
        assert_eq!(battery_band(10, false), BatteryBand::Low);
    }
}
