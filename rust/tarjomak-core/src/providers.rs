//! Online provider adapters (pure request/response contracts; no network I/O here).

use serde::Deserialize;

use crate::online::{validate_config, OnlineError, ProviderConfig, ProviderKind};

/// Logical translation request sent to a provider.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ProviderRequest {
    pub text: String,
    pub source_lang: String,
    pub target_lang: String,
}

/// Pure HTTP request description to be executed only by an online-flavor Android client.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct HttpRequest {
    pub method: String,
    pub url: String,
    pub headers: Vec<(String, String)>,
    pub body: String,
}

/// Provider error mapping.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum ProviderError {
    Http,
    RateLimited,
    Auth,
    QuotaExceeded,
    InvalidResponse,
    UnsupportedLanguage,
    Config(OnlineError),
}

impl From<OnlineError> for ProviderError {
    fn from(value: OnlineError) -> Self {
        Self::Config(value)
    }
}

/// Builds the `DeepL` translation request (auth header uses runtime key, never stored in config).
///
/// # Errors
/// Returns [`ProviderError`] for invalid config/language or missing text.
pub fn deepl_request(
    config: &ProviderConfig,
    api_key: &str,
    request: &ProviderRequest,
) -> Result<HttpRequest, ProviderError> {
    validate_config(config)?;
    if config.provider != ProviderKind::DeepL {
        return Err(ProviderError::Config(OnlineError::InvalidEndpoint));
    }
    if request.text.trim().is_empty() {
        return Err(ProviderError::InvalidResponse);
    }
    let source = map_language(&request.source_lang)?;
    let target = map_language(&request.target_lang)?;
    if source == target {
        return Err(ProviderError::UnsupportedLanguage);
    }
    let body = format!(
        "text={}&source_lang={}&target_lang={}",
        url_encode(&request.text),
        source,
        target
    );
    Ok(HttpRequest {
        method: "POST".to_owned(),
        url: config.endpoint.clone(),
        headers: vec![
            (
                "Authorization".to_owned(),
                format!("DeepL-Auth-Key {api_key}"),
            ),
            (
                "Content-Type".to_owned(),
                "application/x-www-form-urlencoded".to_owned(),
            ),
        ],
        body,
    })
}

#[derive(Debug, Deserialize)]
struct DeepLResponse {
    translations: Vec<DeepLTranslation>,
}

#[derive(Debug, Deserialize)]
struct DeepLTranslation {
    text: String,
}

/// Parses `DeepL` JSON response.
///
/// # Errors
/// Returns [`ProviderError::InvalidResponse`] if the payload is malformed/empty.
pub fn parse_deepl_response(body: &str) -> Result<String, ProviderError> {
    let parsed: DeepLResponse =
        serde_json::from_str(body).map_err(|_| ProviderError::InvalidResponse)?;
    let text = parsed
        .translations
        .into_iter()
        .next()
        .map(|item| item.text)
        .ok_or(ProviderError::InvalidResponse)?;
    if text.trim().is_empty() {
        return Err(ProviderError::InvalidResponse);
    }
    Ok(text)
}

/// Maps HTTP status to a human-mappable provider error.
#[must_use]
pub fn map_http_status(status: u16) -> ProviderError {
    match status {
        401 | 403 => ProviderError::Auth,
        429 => ProviderError::RateLimited,
        456 => ProviderError::QuotaExceeded,
        200..=299 => ProviderError::InvalidResponse, // handled before mapping as success
        _ => ProviderError::Http,
    }
}

fn map_language(code: &str) -> Result<&'static str, ProviderError> {
    match code.trim().to_ascii_lowercase().as_str() {
        "en" => Ok("EN"),
        "fa" => Ok("FA"),
        "ru" => Ok("RU"),
        "de" => Ok("DE"),
        "fr" => Ok("FR"),
        "es" => Ok("ES"),
        "ar" => Ok("AR"),
        "tr" => Ok("TR"),
        _ => Err(ProviderError::UnsupportedLanguage),
    }
}

fn url_encode(text: &str) -> String {
    let mut out = String::with_capacity(text.len());
    for byte in text.bytes() {
        if byte.is_ascii_alphanumeric() || matches!(byte, b'-' | b'_' | b'.' | b'~') {
            out.push(char::from(byte));
        } else if byte == b' ' {
            out.push('+');
        } else {
            use std::fmt::Write as _;
            let _ = write!(&mut out, "%{byte:02X}");
        }
    }
    out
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

    fn request() -> ProviderRequest {
        ProviderRequest {
            text: "Hello world".to_owned(),
            source_lang: "en".to_owned(),
            target_lang: "fa".to_owned(),
        }
    }

    #[test]
    fn builds_contract_request() {
        let built = deepl_request(&config(), "test-runtime-key", &request()).expect("request");
        assert_eq!(built.method, "POST");
        assert_eq!(built.url, "https://api-free.deepl.com/v2/translate");
        assert!(built.body.contains("text=Hello+world"));
        assert!(built.body.contains("source_lang=EN"));
        assert!(built.body.contains("target_lang=FA"));
        assert!(built
            .headers
            .iter()
            .any(|(k, v)| k == "Authorization" && v.starts_with("DeepL-Auth-Key ")));
    }

    #[test]
    fn parses_responses_and_maps_errors() {
        let body = r#"{"translations":[{"detected_source_language":"EN","text":"سلام دنیا"}]}"#;
        assert_eq!(parse_deepl_response(body), Ok("سلام دنیا".to_owned()));
        assert_eq!(
            parse_deepl_response("{}"),
            Err(ProviderError::InvalidResponse)
        );
        assert_eq!(
            parse_deepl_response("{"),
            Err(ProviderError::InvalidResponse)
        );
        assert_eq!(map_http_status(401), ProviderError::Auth);
        assert_eq!(map_http_status(429), ProviderError::RateLimited);
        assert_eq!(map_http_status(456), ProviderError::QuotaExceeded);
        assert_eq!(map_http_status(500), ProviderError::Http);
    }

    #[test]
    fn rejects_invalid_provider_or_language() {
        let mut wrong_provider = config();
        wrong_provider.provider = ProviderKind::Google;
        assert!(matches!(
            deepl_request(&wrong_provider, "k", &request()),
            Err(ProviderError::Config(OnlineError::InvalidEndpoint))
        ));
        let mut bad_lang = request();
        bad_lang.target_lang = "xx".to_owned();
        assert_eq!(
            deepl_request(&config(), "k", &bad_lang),
            Err(ProviderError::UnsupportedLanguage)
        );
        let mut empty = request();
        empty.text = "   ".to_owned();
        assert_eq!(
            deepl_request(&config(), "k", &empty),
            Err(ProviderError::InvalidResponse)
        );
    }
}
