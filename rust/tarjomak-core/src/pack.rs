//! Model pack manifest parsing and SHA-256 verification.

use std::collections::{HashMap, HashSet};

use serde::{Deserialize, Serialize};
use sha2::{Digest, Sha256};

/// Required files in every Tarjomak pack archive.
pub const REQUIRED_PACK_FILES: [&str; 5] =
    ["model.bin", "lex.bin", "vocab.spm", "LICENSE", "NOTICE"];

/// A single file descriptor in a pack manifest.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct PackFile {
    pub path: String,
    pub sha256: String,
    pub size: u64,
}

/// Versioned manifest shipped as `manifest.json` inside a pack zip.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct PackManifest {
    pub schema: u32,
    pub id: String,
    pub direction: String,
    pub engine: String,
    pub version: String,
    pub min_app_version: String,
    pub license: String,
    pub attribution: String,
    pub files: Vec<PackFile>,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum PackError {
    InvalidJson,
    UnsupportedSchema,
    InvalidId,
    InvalidDirection,
    InvalidEngine,
    EmptyVersion,
    InvalidPath,
    DuplicatePath,
    InvalidHash,
    MissingRequiredFile,
    EmptyFiles,
    MissingFile,
    SizeMismatch,
    HashMismatch,
}

impl PackManifest {
    /// Validates identifiers, direction, engine, file safety and required entries.
    ///
    /// # Errors
    /// Returns a typed [`PackError`] describing the first invalid field.
    pub fn validate(&self) -> Result<(), PackError> {
        if self.schema != 1 {
            return Err(PackError::UnsupportedSchema);
        }
        if !is_valid_id(&self.id) {
            return Err(PackError::InvalidId);
        }
        let (source, target) = self
            .direction
            .split_once("->")
            .ok_or(PackError::InvalidDirection)?;
        if !is_valid_lang(source) || !is_valid_lang(target) {
            return Err(PackError::InvalidDirection);
        }
        if !matches!(
            self.engine.as_str(),
            "bergamot" | "argos-opus" | "mlkit-translate" | "large-model-quality"
        ) {
            return Err(PackError::InvalidEngine);
        }
        if self.version.trim().is_empty() {
            return Err(PackError::EmptyVersion);
        }
        if self.files.is_empty() {
            return Err(PackError::EmptyFiles);
        }
        let mut seen = HashSet::new();
        for file in &self.files {
            if !is_safe_relative_path(&file.path) {
                return Err(PackError::InvalidPath);
            }
            if !seen.insert(file.path.as_str()) {
                return Err(PackError::DuplicatePath);
            }
            if !is_valid_sha256(&file.sha256) {
                return Err(PackError::InvalidHash);
            }
            if file.size == 0 {
                return Err(PackError::SizeMismatch);
            }
        }
        for required in REQUIRED_PACK_FILES {
            if !seen.contains(required) {
                return Err(PackError::MissingRequiredFile);
            }
        }
        Ok(())
    }
}

/// Parses and validates a `manifest.json` payload.
///
/// # Errors
/// Returns [`PackError::InvalidJson`] or a validation error.
pub fn parse_pack_manifest(json: &str) -> Result<PackManifest, PackError> {
    let manifest: PackManifest = serde_json::from_str(json).map_err(|_| PackError::InvalidJson)?;
    manifest.validate()?;
    Ok(manifest)
}

/// Lowercase hex-encoded SHA-256 digest of bytes.
#[must_use]
pub fn sha256_hex(bytes: &[u8]) -> String {
    let digest = Sha256::digest(bytes);
    let mut output = String::with_capacity(64);
    for byte in digest {
        use std::fmt::Write as _;
        let _ = write!(&mut output, "{byte:02x}");
    }
    output
}

/// Verifies one pack file's size and SHA-256 against its manifest entry.
///
/// # Errors
/// Returns [`PackError::SizeMismatch`] or [`PackError::HashMismatch`].
pub fn verify_pack_file(file: &PackFile, bytes: &[u8]) -> Result<(), PackError> {
    if bytes.len() as u64 != file.size {
        return Err(PackError::SizeMismatch);
    }
    if sha256_hex(bytes) != file.sha256 {
        return Err(PackError::HashMismatch);
    }
    Ok(())
}

/// Verifies all manifest files are present and match their hashes.
///
/// # Errors
/// Returns a typed [`PackError`] for missing or mismatching files.
pub fn verify_pack<S: std::hash::BuildHasher>(
    manifest: &PackManifest,
    files: &HashMap<String, Vec<u8>, S>,
) -> Result<(), PackError> {
    manifest.validate()?;
    for descriptor in &manifest.files {
        let bytes = files.get(&descriptor.path).ok_or(PackError::MissingFile)?;
        verify_pack_file(descriptor, bytes)?;
    }
    Ok(())
}

fn is_valid_id(value: &str) -> bool {
    !value.is_empty()
        && value.len() <= 64
        && value
            .chars()
            .all(|ch| ch.is_ascii_alphanumeric() || ch == '-' || ch == '_')
}

fn is_valid_lang(value: &str) -> bool {
    !value.is_empty()
        && value.len() <= 16
        && value
            .chars()
            .all(|ch| ch.is_ascii_alphabetic() || ch == '-' || ch == '_')
}

fn is_valid_sha256(value: &str) -> bool {
    value.len() == 64 && value.chars().all(|ch| ch.is_ascii_hexdigit())
}

fn is_safe_relative_path(path: &str) -> bool {
    if path.is_empty() || path.starts_with('/') || path.contains('\\') {
        return false;
    }
    path.split('/')
        .all(|part| !part.is_empty() && part != "." && part != "..")
}

#[cfg(test)]
mod tests {
    use super::*;

    fn sample_manifest() -> PackManifest {
        PackManifest {
            schema: 1,
            id: "en-fa".to_owned(),
            direction: "en->fa".to_owned(),
            engine: "bergamot".to_owned(),
            version: "1.0.0".to_owned(),
            min_app_version: "0.1.0".to_owned(),
            license: "MPL-2.0".to_owned(),
            attribution: "Mozilla Firefox Translations".to_owned(),
            files: REQUIRED_PACK_FILES
                .iter()
                .map(|path| PackFile {
                    path: (*path).to_owned(),
                    sha256: sha256_hex(path.as_bytes()),
                    size: path.len() as u64,
                })
                .collect(),
        }
    }

    #[test]
    fn sha256_matches_known_vector() {
        assert_eq!(
            sha256_hex(b"abc"),
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        );
    }

    #[test]
    fn valid_manifest_round_trips_and_verifies() {
        let manifest = sample_manifest();
        assert_eq!(manifest.validate(), Ok(()));
        let json = serde_json::to_string(&manifest).expect("serialize");
        let parsed = parse_pack_manifest(&json).expect("parse");
        assert_eq!(parsed, manifest);
        let mut files = HashMap::new();
        for path in REQUIRED_PACK_FILES {
            files.insert(path.to_owned(), path.as_bytes().to_vec());
        }
        assert_eq!(verify_pack(&manifest, &files), Ok(()));
    }

    #[test]
    fn rejects_tampered_file_and_size_mismatch() {
        let manifest = sample_manifest();
        let descriptor = manifest.files[0].clone();
        assert_eq!(
            verify_pack_file(&descriptor, b"tampered"),
            Err(PackError::SizeMismatch)
        );
        let mut files = HashMap::new();
        for path in REQUIRED_PACK_FILES {
            let bytes = if path == "model.bin" {
                b"mode1.bin".to_vec()
            } else {
                path.as_bytes().to_vec()
            };
            files.insert(path.to_owned(), bytes);
        }
        assert_eq!(verify_pack(&manifest, &files), Err(PackError::HashMismatch));
    }

    #[test]
    fn rejects_path_traversal_missing_files_and_bad_fields() {
        let mut manifest = sample_manifest();
        manifest.files[0].path = "../escape".to_owned();
        assert_eq!(manifest.validate(), Err(PackError::InvalidPath));

        let mut manifest = sample_manifest();
        manifest.files.retain(|file| file.path != "LICENSE");
        assert_eq!(manifest.validate(), Err(PackError::MissingRequiredFile));

        let mut manifest = sample_manifest();
        manifest.schema = 2;
        assert_eq!(manifest.validate(), Err(PackError::UnsupportedSchema));
        manifest.schema = 1;
        manifest.direction = "english-persian".to_owned();
        assert_eq!(manifest.validate(), Err(PackError::InvalidDirection));
        manifest.direction = "en->fa".to_owned();
        manifest.engine = "unknown".to_owned();
        assert_eq!(manifest.validate(), Err(PackError::InvalidEngine));
        manifest.engine = "bergamot".to_owned();
        manifest.files[0].sha256 = "short".to_owned();
        assert_eq!(manifest.validate(), Err(PackError::InvalidHash));
        assert_eq!(parse_pack_manifest("{"), Err(PackError::InvalidJson));
    }
}
