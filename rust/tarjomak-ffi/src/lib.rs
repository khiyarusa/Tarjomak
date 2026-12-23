//! Small, typed FFI surface exposed to Kotlin via `UniFFI`.

uniffi::setup_scaffolding!();

use tarjomak_core::translate::{smoke_translate, BERGAMOT_PINNED_COMMIT};
use tarjomak_core::{contract_is_compatible, core_version, CONTRACT_VERSION};

/// Greets a user name from the native core (bootstrap smoke API).
#[uniffi::export]
#[must_use]
#[allow(clippy::needless_pass_by_value)] // UniFFI exported functions take owned values.
pub fn hello(name: String) -> String {
    let trimmed = name.trim();
    if trimmed.is_empty() {
        "Hello from Tarjomak core".to_owned()
    } else {
        format!("Hello, {trimmed}, from Tarjomak core")
    }
}

/// Returns the Rust core crate version.
#[uniffi::export]
#[must_use]
pub fn native_core_version() -> String {
    core_version()
}

/// Returns the data-contract version implemented by this native library.
#[uniffi::export]
#[must_use]
pub fn native_contract_version() -> u32 {
    CONTRACT_VERSION
}

/// Checks whether the caller speaks the same contract version.
#[uniffi::export]
#[must_use]
pub fn native_contract_compatible(peer_version: u32) -> bool {
    contract_is_compatible(peer_version)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn hello_handles_name_and_empty_input() {
        assert_eq!(hello("Amin".to_owned()), "Hello, Amin, from Tarjomak core");
        assert_eq!(hello("   ".to_owned()), "Hello from Tarjomak core");
    }

    #[test]
    fn bergamot_shim_smoke_translates() {
        assert_eq!(bergamot_pinned_commit().len(), 40);
        assert_eq!(
            bergamot_smoke_translate("Hello".to_owned(), "en".to_owned(), "fa".to_owned()),
            Some("سلام".to_owned())
        );
        assert_eq!(
            bergamot_smoke_translate("unknown".to_owned(), "en".to_owned(), "fa".to_owned()),
            None
        );
    }

    #[test]
    fn versions_are_exposed() {
        assert_eq!(native_contract_version(), CONTRACT_VERSION);
        assert!(native_contract_compatible(native_contract_version()));
        assert_ne!(native_core_version(), "");
    }
}

/// Returns the pinned upstream Bergamot commit used by native builds.
#[uniffi::export]
#[must_use]
pub fn bergamot_pinned_commit() -> String {
    BERGAMOT_PINNED_COMMIT.to_owned()
}

/// Smoke-translates a fixed phrase through the FFI shim (stage 11 contract check).
#[uniffi::export]
#[must_use]
#[allow(clippy::needless_pass_by_value)] // UniFFI exported functions take owned values.
pub fn bergamot_smoke_translate(
    text: String,
    source_lang: String,
    target_lang: String,
) -> Option<String> {
    smoke_translate(&text, &source_lang, &target_lang)
}
