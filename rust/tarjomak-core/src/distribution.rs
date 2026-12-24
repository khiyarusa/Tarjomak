//! Distribution bundle composition and checksum manifest validation.

use crate::pack::sha256_hex;

/// Distribution bundle kind.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum BundleKind {
    Lite,
    Full,
}

/// Planned bundle contents and size gate.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct BundlePlan {
    pub kind: BundleKind,
    pub includes_packs: bool,
    pub pack_ids: Vec<String>,
    pub max_size_mb: u32,
}

/// Returns the release bundle plan.
#[must_use]
pub fn bundle_plan(kind: BundleKind) -> BundlePlan {
    match kind {
        BundleKind::Lite => BundlePlan {
            kind,
            includes_packs: false,
            pack_ids: Vec::new(),
            max_size_mb: 45,
        },
        BundleKind::Full => BundlePlan {
            kind,
            includes_packs: true,
            pack_ids: vec![
                "en-fa".to_owned(),
                "fa-en".to_owned(),
                "en-ru".to_owned(),
                "ru-en".to_owned(),
            ],
            max_size_mb: 95,
        },
    }
}

/// Artifact checksum line.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct BundleArtifact {
    pub name: String,
    pub bytes: Vec<u8>,
    pub sha256: String,
}

/// Validates bundle artifacts: non-empty, unique names, checksum matches payload,
/// and lite bundle must not contain model files.
///
/// # Errors
/// Returns a list of human-readable problems.
pub fn validate_bundle(kind: BundleKind, artifacts: &[BundleArtifact]) -> Result<(), Vec<String>> {
    let mut errors = Vec::new();
    let mut names = std::collections::HashSet::new();
    if artifacts.is_empty() {
        errors.push("bundle has no artifacts".to_owned());
    }
    for artifact in artifacts {
        if artifact.name.trim().is_empty() || !names.insert(artifact.name.as_str()) {
            errors.push(format!(
                "invalid/duplicate artifact name: {}",
                artifact.name
            ));
        }
        if sha256_hex(&artifact.bytes) != artifact.sha256 {
            errors.push(format!("checksum mismatch: {}", artifact.name));
        }
        let is_model_file = std::path::Path::new(&artifact.name)
            .extension()
            .and_then(|ext| ext.to_str())
            .is_some_and(|ext| ext.eq_ignore_ascii_case("bin") || ext.eq_ignore_ascii_case("spm"));
        if kind == BundleKind::Lite && is_model_file {
            errors.push(format!(
                "lite bundle must not include model file: {}",
                artifact.name
            ));
        }
    }
    if errors.is_empty() {
        Ok(())
    } else {
        Err(errors)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn artifact(name: &str, data: &[u8]) -> BundleArtifact {
        BundleArtifact {
            name: name.to_owned(),
            bytes: data.to_vec(),
            sha256: sha256_hex(data),
        }
    }

    #[test]
    fn plans_respect_size_gates_and_pack_inclusion() {
        let lite = bundle_plan(BundleKind::Lite);
        assert!(!lite.includes_packs);
        assert_eq!(lite.pack_ids.len(), 0);
        assert_eq!(lite.max_size_mb, 45);
        let full = bundle_plan(BundleKind::Full);
        assert!(full.includes_packs);
        assert!(full.pack_ids.contains(&"en-fa".to_owned()));
        assert_eq!(full.max_size_mb, 95);
    }

    #[test]
    fn validates_checksums_uniqueness_and_lite_exclusions() {
        let good = vec![
            artifact("app.apk", b"apk"),
            artifact("SHA256SUMS.txt", b"sums"),
        ];
        assert_eq!(validate_bundle(BundleKind::Lite, &good), Ok(()));
        let mut bad = good.clone();
        bad[0].sha256 = "0".repeat(64);
        assert!(validate_bundle(BundleKind::Lite, &bad).is_err());
        let duplicate = vec![artifact("a.apk", b"a"), artifact("a.apk", b"b")];
        assert!(validate_bundle(BundleKind::Full, &duplicate).is_err());
        let lite_model = vec![artifact("model.bin", b"weights")];
        assert!(validate_bundle(BundleKind::Lite, &lite_model).is_err());
        assert_eq!(validate_bundle(BundleKind::Full, &lite_model), Ok(()));
        assert!(validate_bundle(BundleKind::Lite, &[]).is_err());
    }
}
