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

/// Builds a Google Cloud Translation v2 request (key sent only at runtime).
///
/// # Errors
/// Returns [`ProviderError`] for invalid config/language/text.
pub fn google_request(
    config: &ProviderConfig,
    api_key: &str,
    request: &ProviderRequest,
) -> Result<HttpRequest, ProviderError> {
    validate_config(config)?;
    if config.provider != ProviderKind::Google {
        return Err(ProviderError::Config(OnlineError::InvalidEndpoint));
    }
    let (source, target) = provider_languages(request)?;
    let url = if config.endpoint.contains('?') {
        config.endpoint.clone()
    } else {
        format!("{}?key={}", config.endpoint, url_encode(api_key))
    };
    let body = serde_json::json!({
        "q": request.text,
        "source": source,
        "target": target,
        "format": "text"
    })
    .to_string();
    Ok(HttpRequest {
        method: "POST".to_owned(),
        url,
        headers: vec![("Content-Type".to_owned(), "application/json".to_owned())],
        body,
    })
}

#[derive(Debug, Deserialize)]
struct GoogleResponse {
    data: GoogleData,
}

#[derive(Debug, Deserialize)]
struct GoogleData {
    translations: Vec<GoogleTranslation>,
}

#[derive(Debug, Deserialize)]
struct GoogleTranslation {
    #[serde(rename = "translatedText")]
    translated_text: String,
}

/// Parses Google Response JSON.
///
/// # Errors
/// Returns [`ProviderError::InvalidResponse`] on malformed/empty payload.
pub fn parse_google_response(body: &str) -> Result<String, ProviderError> {
    let parsed: GoogleResponse =
        serde_json::from_str(body).map_err(|_| ProviderError::InvalidResponse)?;
    let text = parsed
        .data
        .translations
        .into_iter()
        .next()
        .map(|item| item.translated_text)
        .ok_or(ProviderError::InvalidResponse)?;
    if text.trim().is_empty() {
        return Err(ProviderError::InvalidResponse);
    }
    Ok(text)
}

/// Builds an Azure Translator v3 request for one text item.
///
/// # Errors
/// Returns [`ProviderError`] for invalid config/language/text.
pub fn azure_request(
    config: &ProviderConfig,
    api_key: &str,
    region: &str,
    request: &ProviderRequest,
) -> Result<HttpRequest, ProviderError> {
    validate_config(config)?;
    if config.provider != ProviderKind::Azure {
        return Err(ProviderError::Config(OnlineError::InvalidEndpoint));
    }
    let (source, target) = provider_languages(request)?;
    let separator = if config.endpoint.contains('?') {
        '&'
    } else {
        '?'
    };
    let url = format!(
        "{}{}api-version=3.0&from={}&to={}",
        config.endpoint, separator, source, target
    );
    let body = serde_json::json!([{ "Text": request.text }]).to_string();
    let mut headers = vec![
        ("Content-Type".to_owned(), "application/json".to_owned()),
        ("Ocp-Apim-Subscription-Key".to_owned(), api_key.to_owned()),
    ];
    if !region.trim().is_empty() {
        headers.push((
            "Ocp-Apim-Subscription-Region".to_owned(),
            region.trim().to_owned(),
        ));
    }
    Ok(HttpRequest {
        method: "POST".to_owned(),
        url,
        headers,
        body,
    })
}

#[derive(Debug, Deserialize)]
struct AzureResponse {
    translations: Vec<AzureTranslation>,
}

#[derive(Debug, Deserialize)]
struct AzureTranslation {
    text: String,
}

/// Parses Azure Translator v3 response JSON (single item array).
///
/// # Errors
/// Returns [`ProviderError::InvalidResponse`] on malformed/empty payload.
pub fn parse_azure_response(body: &str) -> Result<String, ProviderError> {
    let parsed: Vec<AzureResponse> =
        serde_json::from_str(body).map_err(|_| ProviderError::InvalidResponse)?;
    let text = parsed
        .into_iter()
        .next()
        .and_then(|item| item.translations.into_iter().next())
        .map(|translation| translation.text)
        .ok_or(ProviderError::InvalidResponse)?;
    if text.trim().is_empty() {
        return Err(ProviderError::InvalidResponse);
    }
    Ok(text)
}

/// Accepts an optional Retry-After header value (seconds) and maps status to error + quota hint.
#[must_use]
pub fn map_quota_error(
    status: u16,
    retry_after_seconds: Option<u32>,
) -> (ProviderError, Option<u32>) {
    let error = match status {
        401 | 403 => ProviderError::Auth,
        429 => ProviderError::RateLimited,
        456 => ProviderError::QuotaExceeded,
        _ => ProviderError::Http,
    };
    let retry = if matches!(
        error,
        ProviderError::RateLimited | ProviderError::QuotaExceeded
    ) {
        retry_after_seconds.map(|value| value.clamp(1, 3600))
    } else {
        None
    };
    (error, retry)
}

fn provider_languages(
    request: &ProviderRequest,
) -> Result<(&'static str, &'static str), ProviderError> {
    let source = map_language(&request.source_lang)?;
    let target = map_language(&request.target_lang)?;
    if source == target || request.text.trim().is_empty() {
        return Err(ProviderError::UnsupportedLanguage);
    }
    Ok((source, target))
}

/// Builds a LibreTranslate/custom self-hosted endpoint request.
///
/// # Errors
/// Returns [`ProviderError`] for invalid provider/config/language/text.
pub fn self_hosted_request(
    config: &ProviderConfig,
    api_key: Option<&str>,
    request: &ProviderRequest,
) -> Result<HttpRequest, ProviderError> {
    validate_config(config)?;
    if !matches!(
        config.provider,
        ProviderKind::LibreTranslate | ProviderKind::Custom
    ) {
        return Err(ProviderError::Config(OnlineError::InvalidEndpoint));
    }
    let (source, target) = provider_languages(request)?;
    let mut payload = serde_json::json!({
        "q": request.text,
        "source": source.to_ascii_lowercase(),
        "target": target.to_ascii_lowercase(),
        "format": "text"
    });
    if let Some(key) = api_key.filter(|value| !value.trim().is_empty()) {
        payload["api_key"] = serde_json::Value::String(key.to_owned());
    }
    Ok(HttpRequest {
        method: "POST".to_owned(),
        url: config.endpoint.clone(),
        headers: vec![("Content-Type".to_owned(), "application/json".to_owned())],
        body: payload.to_string(),
    })
}

/// Parses LibreTranslate-style (`translatedText`) or custom (`translation`) response JSON.
///
/// # Errors
/// Returns [`ProviderError::InvalidResponse`] on malformed/empty payload.
pub fn parse_self_hosted_response(body: &str) -> Result<String, ProviderError> {
    let value: serde_json::Value =
        serde_json::from_str(body).map_err(|_| ProviderError::InvalidResponse)?;
    let text = value
        .get("translatedText")
        .or_else(|| {
            value
                .get("translation")
                .and_then(|v| v.get("text"))
                .or_else(|| value.get("translation"))
        })
        .and_then(serde_json::Value::as_str)
        .ok_or(ProviderError::InvalidResponse)?;
    if text.trim().is_empty() {
        return Err(ProviderError::InvalidResponse);
    }
    Ok(text.to_owned())
}

/// Custom endpoint guard: must be HTTPS or loopback emulator host (already validated in config).
#[must_use]
pub fn is_self_hosted_endpoint(endpoint: &str) -> bool {
    let value = endpoint.trim();
    value.starts_with("https://")
        || value.starts_with("http://127.0.0.1")
        || value.starts_with("http://localhost")
        || value.starts_with("http://10.0.2.2")
}

/// Validates custom endpoint path does not contain credentials or query secrets.
#[must_use]
pub fn endpoint_has_embedded_credentials(endpoint: &str) -> bool {
    endpoint.contains('@')
        || endpoint.to_ascii_lowercase().contains("key=")
        || endpoint.contains("token=")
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
    #[test]
    fn google_request_and_response_contract() {
        let mut cfg = config();
        cfg.provider = ProviderKind::Google;
        cfg.endpoint = "https://translation.googleapis.com/language/translate/v2".to_owned();
        let built = google_request(&cfg, "runtime-key", &request()).expect("google");
        assert!(built.url.contains("key=runtime-key"));
        assert!(built.body.contains("\"q\":\"Hello world\""));
        assert!(built.body.contains("\"target\":\"FA\""));
        let parsed =
            parse_google_response(r#"{"data":{"translations":[{"translatedText":"سلام دنیا"}]}}"#);
        assert_eq!(parsed, Ok("سلام دنیا".to_owned()));
        assert_eq!(
            parse_google_response("{}"),
            Err(ProviderError::InvalidResponse)
        );
    }

    #[test]
    fn azure_request_headers_region_and_parse() {
        let mut cfg = config();
        cfg.provider = ProviderKind::Azure;
        cfg.endpoint = "https://api.cognitive.microsofttranslator.com/translate".to_owned();
        let built = azure_request(&cfg, "runtime-key", "westeurope", &request()).expect("azure");
        assert!(built.url.contains("api-version=3.0"));
        assert!(built.url.contains("from=EN"));
        assert!(built.url.contains("to=FA"));
        assert!(built
            .headers
            .iter()
            .any(|(k, v)| k == "Ocp-Apim-Subscription-Key" && v == "runtime-key"));
        assert!(built
            .headers
            .iter()
            .any(|(k, v)| k == "Ocp-Apim-Subscription-Region" && v == "westeurope"));
        let parsed = parse_azure_response(r#"[{"translations":[{"text":"سلام","to":"fa"}]}]"#);
        assert_eq!(parsed, Ok("سلام".to_owned()));
        assert_eq!(
            parse_azure_response("[]"),
            Err(ProviderError::InvalidResponse)
        );
        let wrong = config();
        assert!(matches!(
            azure_request(&wrong, "k", "", &request()),
            Err(ProviderError::Config(_))
        ));
    }

    #[test]
    fn quota_errors_carry_clamped_retry_after() {
        assert_eq!(
            map_quota_error(429, Some(120)),
            (ProviderError::RateLimited, Some(120))
        );
        assert_eq!(
            map_quota_error(429, Some(999_999)),
            (ProviderError::RateLimited, Some(3600))
        );
        assert_eq!(
            map_quota_error(456, None),
            (ProviderError::QuotaExceeded, None)
        );
        assert_eq!(map_quota_error(401, Some(10)), (ProviderError::Auth, None));
        assert_eq!(map_quota_error(503, Some(10)), (ProviderError::Http, None));
    }
    #[test]
    fn self_hosted_request_and_response_contract() {
        let mut cfg = config();
        cfg.provider = ProviderKind::LibreTranslate;
        cfg.endpoint = "http://127.0.0.1:5000/translate".to_owned();
        let built = self_hosted_request(&cfg, Some("local-key"), &request()).expect("libre");
        assert_eq!(built.method, "POST");
        assert!(built.body.contains("\"q\":\"Hello world\""));
        assert!(built.body.contains("\"source\":\"en\""));
        assert!(built.body.contains("\"target\":\"fa\""));
        assert!(built.body.contains("\"api_key\":\"local-key\""));
        assert_eq!(
            parse_self_hosted_response(r#"{"translatedText":"سلام دنیا"}"#),
            Ok("سلام دنیا".to_owned())
        );
        assert_eq!(
            parse_self_hosted_response(r#"{"translation":{"text":"سلام"}}"#),
            Ok("سلام".to_owned())
        );
        assert_eq!(
            parse_self_hosted_response("{}"),
            Err(ProviderError::InvalidResponse)
        );
    }

    #[test]
    fn self_hosted_validation_and_credentials_guard() {
        let mut cfg = config();
        cfg.provider = ProviderKind::Custom;
        cfg.endpoint = "https://my-translate.example.org/v1/translate".to_owned();
        assert!(self_hosted_request(&cfg, None, &request()).is_ok());
        assert!(is_self_hosted_endpoint("https://my-translate.example.org"));
        assert!(is_self_hosted_endpoint("http://localhost:8000"));
        assert!(!is_self_hosted_endpoint("http://public.example.org"));
        assert!(endpoint_has_embedded_credentials(
            "https://user:pass@example.org"
        ));
        assert!(endpoint_has_embedded_credentials(
            "https://example.org/?key=secret"
        ));
        assert!(!endpoint_has_embedded_credentials(
            "https://example.org/translate"
        ));
        let mut wrong = config();
        wrong.provider = ProviderKind::DeepL;
        assert!(self_hosted_request(&wrong, None, &request()).is_err());
    }
}
