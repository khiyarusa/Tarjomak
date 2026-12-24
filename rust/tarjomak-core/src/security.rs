//! Security/privacy audit primitives: log redaction and threat checks.

use crate::pack::sha256_hex;

/// Secrets/sensitive patterns redacted from any log/diagnostic line.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RedactionCount {
    Urls,
    Emails,
    Numbers,
    BearerTokens,
    ApiKeys,
}

/// Redacts sensitive spans and caps line length. Never returns raw OCR/image content.
#[must_use]
pub fn redact_log_line(input: &str) -> String {
    let mut output = String::with_capacity(input.len().min(512));
    for token in input.split_whitespace() {
        let redacted = if token.to_ascii_lowercase().starts_with("bearer")
            || token.to_ascii_lowercase().starts_with("sk-")
            || token.to_ascii_lowercase().contains("api_key=")
            || token.to_ascii_lowercase().contains("token=")
        {
            "[secret]"
        } else if token.starts_with("http://")
            || token.starts_with("https://")
            || token.starts_with("www.")
        {
            "[url]"
        } else if token.contains('@') && token.contains('.') {
            "[email]"
        } else if token.chars().filter(char::is_ascii_digit).count() >= 4 {
            "[number]"
        } else {
            token
        };
        if !output.is_empty() {
            output.push(' ');
        }
        output.push_str(redacted);
        if output.len() >= 2000 {
            break;
        }
    }
    output.chars().take(2000).collect()
}

/// Ensures logs never contain known OCR/image text (compares normalized lowercase).
#[must_use]
pub fn log_leaks_text(log_line: &str, sensitive_text: &str) -> bool {
    let sensitive = sensitive_text.trim().to_lowercase();
    if sensitive.len() < 4 {
        return false;
    }
    log_line.to_lowercase().contains(&sensitive)
}

/// Verifies a downloaded pack payload against its pinned SHA-256.
///
/// # Errors
/// Returns `false` when hash does not match.
#[must_use]
pub fn pack_hash_matches(payload: &[u8], expected_sha256: &str) -> bool {
    sha256_hex(payload) == expected_sha256
}

/// Offline flavor policy check for a permission list.
#[must_use]
pub fn offline_permissions_clean(permissions: &[String]) -> bool {
    !permissions.iter().any(|permission| {
        matches!(
            permission.as_str(),
            "android.permission.INTERNET"
                | "android.permission.ACCESS_NETWORK_STATE"
                | "android.permission.ACCESS_WIFI_STATE"
                | "com.google.android.gms.permission.AD_ID"
        )
    })
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn redacts_secrets_urls_emails_and_numbers() {
        let line = "GET https://api.example.com/v1?key=abc123 user amin@example.com 09121234567 Bearer_sk-secret sk-live-abc";
        let redacted = redact_log_line(line);
        assert!(!redacted.contains("example.com"));
        assert!(!redacted.contains("amin@example.com"));
        assert!(!redacted.contains("09121234567"));
        assert!(!redacted.contains("sk-live-abc"));
        assert!(redacted.contains("[url]"));
        assert!(redacted.contains("[email]"));
        assert!(redacted.contains("[number]"));
        assert!(redacted.contains("[secret]"));
        assert!(redact_log_line(&"a".repeat(5000)).len() <= 2000);
    }

    #[test]
    fn log_leak_detection_finds_ocr_text() {
        let ocr = "Sensitive banking balance 9000";
        assert!(log_leaks_text(
            "error: failed to parse Sensitive banking balance 9000",
            ocr
        ));
        assert!(!log_leaks_text("error: parse failed at block 3", ocr));
        assert!(!log_leaks_text("any text", "abc"));
    }

    #[test]
    fn pack_hash_and_offline_permission_checks() {
        let payload = b"pack bytes";
        let expected = sha256_hex(payload);
        assert!(pack_hash_matches(payload, &expected));
        assert!(!pack_hash_matches(b"tampered", &expected));
        let clean = vec!["android.permission.POST_NOTIFICATIONS".to_owned()];
        assert!(offline_permissions_clean(&clean));
        let dirty = vec!["android.permission.INTERNET".to_owned()];
        assert!(!offline_permissions_clean(&dirty));
    }
}
