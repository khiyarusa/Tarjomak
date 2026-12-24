//! Bergamot/Mozilla model catalog importer with pinned hash validation.

use serde::{Deserialize, Serialize};

/// One catalog entry from the Mozilla/Firefox Translations registry.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct CatalogEntry {
    pub id: String,
    pub direction: String,
    pub engine: String,
    pub version: String,
    pub sha256: String,
    pub size_bytes: u64,
    pub license: String,
    pub attribution: String,
    pub source_url: String,
    #[serde(default)]
    pub min_app_version: String,
}

/// Versioned catalog file.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct Catalog {
    pub schema: u32,
    pub entries: Vec<CatalogEntry>,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum CatalogError {
    InvalidJson,
    UnsupportedSchema,
    EmptyCatalog,
    InvalidId,
    InvalidDirection,
    UnsupportedEngine,
    EmptyVersion,
    InvalidHash,
    InvalidSize,
    InvalidLicense,
    MissingAttribution,
    MissingSourceUrl,
    DuplicateId,
}

/// Parses and validates a pinned catalog JSON payload.
///
/// # Errors
/// Returns a typed [`CatalogError`] describing the first problem.
pub fn parse_catalog(json: &str) -> Result<Catalog, CatalogError> {
    let catalog: Catalog = serde_json::from_str(json).map_err(|_| CatalogError::InvalidJson)?;
    validate_catalog(&catalog)?;
    Ok(catalog)
}

/// Validates schema, pinned hashes, licenses and direction metadata.
///
/// # Errors
/// Returns a typed [`CatalogError`].
pub fn validate_catalog(catalog: &Catalog) -> Result<(), CatalogError> {
    if catalog.schema != 1 {
        return Err(CatalogError::UnsupportedSchema);
    }
    if catalog.entries.is_empty() {
        return Err(CatalogError::EmptyCatalog);
    }
    let mut ids = std::collections::HashSet::new();
    for entry in &catalog.entries {
        if !ids.insert(entry.id.as_str()) {
            return Err(CatalogError::DuplicateId);
        }
        if entry.id.is_empty()
            || entry.id.len() > 64
            || !entry
                .id
                .chars()
                .all(|ch| ch.is_ascii_alphanumeric() || ch == '-' || ch == '_')
        {
            return Err(CatalogError::InvalidId);
        }
        let Some((src, dst)) = entry.direction.split_once("->") else {
            return Err(CatalogError::InvalidDirection);
        };
        if !is_lang_code(src) || !is_lang_code(dst) {
            return Err(CatalogError::InvalidDirection);
        }
        if entry.engine != "bergamot" {
            return Err(CatalogError::UnsupportedEngine);
        }
        if entry.version.trim().is_empty() {
            return Err(CatalogError::EmptyVersion);
        }
        if entry.sha256.len() != 64 || !entry.sha256.chars().all(|ch| ch.is_ascii_hexdigit()) {
            return Err(CatalogError::InvalidHash);
        }
        if entry.size_bytes == 0 {
            return Err(CatalogError::InvalidSize);
        }
        if entry.license != "MPL-2.0" {
            return Err(CatalogError::InvalidLicense);
        }
        if entry.attribution.trim().is_empty() {
            return Err(CatalogError::MissingAttribution);
        }
        if !entry.source_url.starts_with("https://") {
            return Err(CatalogError::MissingSourceUrl);
        }
    }
    Ok(())
}

impl Catalog {
    /// Finds the entry for an exact direction (`en->fa`).
    #[must_use]
    pub fn entry_for(&self, direction: &str) -> Option<&CatalogEntry> {
        self.entries
            .iter()
            .find(|entry| entry.direction == direction)
    }

    /// All directions present in the catalog.
    #[must_use]
    pub fn directions(&self) -> Vec<String> {
        self.entries
            .iter()
            .map(|entry| entry.direction.clone())
            .collect()
    }
}

fn is_lang_code(value: &str) -> bool {
    !value.is_empty()
        && value.len() <= 16
        && value
            .chars()
            .all(|ch| ch.is_ascii_alphabetic() || ch == '-' || ch == '_')
}

#[cfg(test)]
mod tests {
    use super::*;

    fn entry_json() -> &'static str {
        r#"{
          "schema": 1,
          "entries": [
            {
              "id": "en-fa",
              "direction": "en->fa",
              "engine": "bergamot",
              "version": "1.0.0",
              "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
              "sizeBytes": 21600000,
              "license": "MPL-2.0",
              "attribution": "Mozilla Firefox Translations",
              "sourceUrl": "https://firefox-source-docs.mozilla.org/",
              "minAppVersion": "0.1.0"
            },
            {
              "id": "fa-en",
              "direction": "fa->en",
              "engine": "bergamot",
              "version": "1.0.0",
              "sha256": "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
              "sizeBytes": 22900000,
              "license": "MPL-2.0",
              "attribution": "Mozilla Firefox Translations",
              "sourceUrl": "https://firefox-source-docs.mozilla.org/"
            }
          ]
        }"#
    }

    #[test]
    fn imports_and_validates_catalog() {
        let catalog = parse_catalog(entry_json()).expect("catalog");
        assert_eq!(catalog.entries.len(), 2);
        assert_eq!(catalog.directions(), vec!["en->fa", "fa->en"]);
        assert_eq!(
            catalog.entry_for("en->fa").expect("en-fa").size_bytes,
            21_600_000
        );
        assert!(catalog.entry_for("ru->en").is_none());
    }

    #[test]
    fn rejects_unpinned_hashes_bad_license_and_duplicates() {
        let bad_hash = entry_json().replace("aaaa", "PIN_AT");
        assert_eq!(parse_catalog(&bad_hash), Err(CatalogError::InvalidHash));
        let bad_license = entry_json().replace("MPL-2.0", "CC-BY-NC");
        assert_eq!(
            parse_catalog(&bad_license),
            Err(CatalogError::InvalidLicense)
        );
        let no_scheme = entry_json().replace("https://", "http://");
        assert_eq!(
            parse_catalog(&no_scheme),
            Err(CatalogError::MissingSourceUrl)
        );
        assert_eq!(parse_catalog("{"), Err(CatalogError::InvalidJson));
        let dup = entry_json().replace("\"id\": \"fa-en\"", "\"id\": \"en-fa\"");
        assert_eq!(parse_catalog(&dup), Err(CatalogError::DuplicateId));
        let schema = entry_json().replace("\"schema\": 1", "\"schema\": 2");
        assert_eq!(parse_catalog(&schema), Err(CatalogError::UnsupportedSchema));
    }

    #[test]
    fn rejects_bad_direction_engine_and_size() {
        let bad_dir = entry_json().replace("en->fa", "english-persian");
        assert_eq!(parse_catalog(&bad_dir), Err(CatalogError::InvalidDirection));
        let bad_engine =
            entry_json().replace("\"engine\": \"bergamot\"", "\"engine\": \"unknown\"");
        assert_eq!(
            parse_catalog(&bad_engine),
            Err(CatalogError::UnsupportedEngine)
        );
        let zero_size = entry_json().replace("21600000", "0");
        assert_eq!(parse_catalog(&zero_size), Err(CatalogError::InvalidSize));
        let empty = "{\"schema\":1,\"entries\":[]}";
        assert_eq!(parse_catalog(empty), Err(CatalogError::EmptyCatalog));
    }
}
