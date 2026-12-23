//! Small, typed FFI surface exposed to Kotlin via `UniFFI`.

uniffi::setup_scaffolding!();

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
    fn versions_are_exposed() {
        assert_eq!(native_contract_version(), CONTRACT_VERSION);
        assert!(native_contract_compatible(native_contract_version()));
        assert_ne!(native_core_version(), "");
    }
}
