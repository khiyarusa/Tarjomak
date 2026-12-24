//! Deterministic, platform-independent core for Tarjomak.
//!
//! Android owns UI/service/overlay concerns; this crate owns pure text,
//! layout and policy logic that can be tested on CI without an emulator.

pub mod arabic_ocr;
pub mod catalog;
pub mod cyrillic_ocr;
pub mod danger_checks;
pub mod device_tier;
pub mod distribution;
pub mod ensemble;
pub mod flavor;
pub mod glossary;
pub mod grouping;
pub mod large_model;
pub mod layout;

pub mod metrics;
pub mod mixed_language;
pub mod normalize;
pub mod ocr;
pub mod ocr_quality;
pub mod online;
pub mod pack;
pub mod pack_v2;
pub mod pipeline;
pub mod placeholder;
pub mod ppocr;
pub mod providers;
pub mod quality_mode;
pub mod registry;
pub mod rerank;
pub mod routing;
pub mod security;
pub mod sentence;
pub mod spikes;
pub mod translate;
pub mod translation_memory;

/// Version of the Kotlin/Rust data contract.
pub const CONTRACT_VERSION: u32 = 1;

/// Returns the crate version as a plain string for diagnostics.
#[must_use]
pub fn core_version() -> String {
    env!("CARGO_PKG_VERSION").to_owned()
}

/// Validates that the Kotlin side and the Rust core speak the same contract.
#[must_use]
pub fn contract_is_compatible(peer_version: u32) -> bool {
    peer_version == CONTRACT_VERSION
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn version_is_not_empty() {
        assert_ne!(core_version(), "");
    }

    #[test]
    fn contract_version_matches() {
        assert!(contract_is_compatible(CONTRACT_VERSION));
        assert!(!contract_is_compatible(CONTRACT_VERSION + 1));
    }
}
