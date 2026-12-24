//! Opt-in online BYOK provider framework (never used by the offline flavor).

/// Supported provider families (adapters added in stages 57–59).
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum ProviderKind {
    DeepL,
    Google,
    Azure,
    Amazon,
    LibreTranslate,
    Custom,
}

/// Configuration referencing a key stored encrypted in Keystore (never a raw key in config).
#[derive(Debug, Clone, PartialEq)]
pub struct ProviderConfig {
    pub provider: ProviderKind,
    pub endpoint: String,
    /// Reference name in Keystore; raw secrets must never be stored here.
    pub key_ref: String,
    pub daily_cost_cap_usd: f32,
    pub consent_granted: bool,
    pub max_text_chars: usize,
}

/// Reasons an online request is blocked.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum OnlineError {
    NoConsent,
    MissingKey,
    InvalidEndpoint,
    MissingKeyRef,
    EmbeddedSecretRejected,
    InvalidCostCap,
    DailyCapExceeded,
    TextTooLarge,
    OfflineFlavorForbidden,
}

/// Validates config safety invariants.
///
/// # Errors
/// Returns a typed [`OnlineError`] describing why the config is rejected.
pub fn validate_config(config: &ProviderConfig) -> Result<(), OnlineError> {
    if !config.consent_granted {
        return Err(OnlineError::NoConsent);
    }
    if config.key_ref.trim().is_empty() {
        return Err(OnlineError::MissingKeyRef);
    }
    if looks_like_embedded_secret(&config.key_ref) {
        return Err(OnlineError::EmbeddedSecretRejected);
    }
    let endpoint = config.endpoint.trim();
    let secure = endpoint.starts_with("https://");
    let local = endpoint.starts_with("http://127.0.0.1")
        || endpoint.starts_with("http://localhost")
        || endpoint.starts_with("http://10.0.2.2");
    if endpoint.is_empty() || (!secure && !local) {
        return Err(OnlineError::InvalidEndpoint);
    }
    if !config.daily_cost_cap_usd.is_finite()
        || config.daily_cost_cap_usd <= 0.0
        || config.daily_cost_cap_usd > 100.0
    {
        return Err(OnlineError::InvalidCostCap);
    }
    if config.max_text_chars == 0 || config.max_text_chars > 20_000 {
        return Err(OnlineError::TextTooLarge);
    }
    Ok(())
}

/// Checks whether a request may be sent (consent, key, cap, size, offline flavor isolation).
///
/// # Errors
/// Returns a typed [`OnlineError`].
pub fn can_send(
    config: &ProviderConfig,
    estimated_cost_usd: f32,
    spent_today_usd: f32,
    has_key: bool,
    offline_flavor: bool,
) -> Result<(), OnlineError> {
    if offline_flavor {
        return Err(OnlineError::OfflineFlavorForbidden);
    }
    validate_config(config)?;
    if !has_key {
        return Err(OnlineError::MissingKey);
    }
    let cost = if estimated_cost_usd.is_finite() {
        estimated_cost_usd.max(0.0)
    } else {
        return Err(OnlineError::InvalidCostCap);
    };
    let spent = if spent_today_usd.is_finite() {
        spent_today_usd.max(0.0)
    } else {
        return Err(OnlineError::InvalidCostCap);
    };
    if spent + cost > config.daily_cost_cap_usd {
        return Err(OnlineError::DailyCapExceeded);
    }
    Ok(())
}

/// Returns a non-secret display label for logs/UI (`keystore:deepl`).
#[must_use]
pub fn redacted_key_ref(config: &ProviderConfig) -> String {
    let name = config
        .key_ref
        .chars()
        .filter(|ch| ch.is_ascii_alphanumeric() || *ch == '-' || *ch == '_')
        .take(24)
        .collect::<String>();
    format!(
        "keystore:{}",
        if name.is_empty() {
            "unset"
        } else {
            name.as_str()
        }
    )
}

/// Automatic fallback from offline to online is forbidden; UI must require explicit action.
#[must_use]
pub const fn auto_fallback_allowed() -> bool {
    false
}

fn looks_like_embedded_secret(value: &str) -> bool {
    let trimmed = value.trim();
    trimmed.starts_with("sk-")
        || trimmed.starts_with("Bearer ")
        || trimmed.chars().count() > 64
            && trimmed
                .chars()
                .all(|c| c.is_ascii_alphanumeric() || c == '-' || c == '_')
        || (trimmed.contains(':') && trimmed.len() > 20 && !trimmed.starts_with("keystore:"))
}

#[cfg(test)]
mod tests {
    use super::*;

    fn config() -> ProviderConfig {
        ProviderConfig {
            provider: ProviderKind::DeepL,
            endpoint: "https://api-free.deepl.com/v2/translate".to_owned(),
            key_ref: "deepl_key".to_owned(),
            daily_cost_cap_usd: 2.0,
            consent_granted: true,
            max_text_chars: 5000,
        }
    }

    #[test]
    fn rejects_raw_secrets_and_unsafe_endpoints() {
        let mut raw = config();
        raw.key_ref = "sk-live-supersecretvalue123456".to_owned();
        assert_eq!(
            validate_config(&raw),
            Err(OnlineError::EmbeddedSecretRejected)
        );
        let mut http = config();
        http.endpoint = "http://api.example.com/translate".to_owned();
        assert_eq!(validate_config(&http), Err(OnlineError::InvalidEndpoint));
        let mut local = config();
        local.endpoint = "http://127.0.0.1:5000/translate".to_owned();
        assert_eq!(validate_config(&local), Ok(()));
        let mut no_consent = config();
        no_consent.consent_granted = false;
        assert_eq!(validate_config(&no_consent), Err(OnlineError::NoConsent));
    }

    #[test]
    fn enforces_cost_cap_key_and_offline_flavor() {
        let cfg = config();
        assert_eq!(
            can_send(&cfg, 0.5, 1.0, true, true),
            Err(OnlineError::OfflineFlavorForbidden)
        );
        assert_eq!(
            can_send(&cfg, 0.5, 1.0, false, false),
            Err(OnlineError::MissingKey)
        );
        assert_eq!(can_send(&cfg, 0.5, 1.0, true, false), Ok(()));
        assert_eq!(
            can_send(&cfg, 1.5, 1.0, true, false),
            Err(OnlineError::DailyCapExceeded)
        );
        assert_eq!(redacted_key_ref(&cfg), "keystore:deepl_key");
        assert!(!auto_fallback_allowed());
    }
}
