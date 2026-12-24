//! Signed pack envelope, resumable download state and repair/rollback decisions.

use ed25519_dalek::{Signature, Signer, SigningKey, VerifyingKey};

use crate::pack::{parse_pack_manifest, PackError, PackManifest};

/// Signed pack envelope: canonical manifest bytes + ed25519 signature/public key (hex).
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct SignedEnvelope {
    pub manifest_json: String,
    pub signature_hex: String,
    pub public_key_hex: String,
}

/// Pack v2 errors.
#[derive(Debug, Clone, PartialEq, Eq)]
pub enum PackV2Error {
    InvalidHex,
    InvalidPublicKey,
    InvalidSignature,
    SignatureMismatch,
    Manifest(PackError),
    InvalidChunk,
    ChunkOutOfOrder,
    SizeExceeded,
}

/// Parses signed envelope and verifies signature over exact manifest bytes.
///
/// # Errors
/// Returns [`PackV2Error`] when signature/key/manifest is invalid.
pub fn parse_signed_pack(envelope: &SignedEnvelope) -> Result<PackManifest, PackV2Error> {
    let key_bytes = hex_to_bytes_fixed::<32>(&envelope.public_key_hex)?;
    let sig_bytes = hex_to_bytes_fixed::<64>(&envelope.signature_hex)?;
    let verifying_key =
        VerifyingKey::from_bytes(&key_bytes).map_err(|_| PackV2Error::InvalidPublicKey)?;
    let signature = Signature::from_bytes(&sig_bytes);
    verifying_key
        .verify_strict(envelope.manifest_json.as_bytes(), &signature)
        .map_err(|_| PackV2Error::SignatureMismatch)?;
    parse_pack_manifest(&envelope.manifest_json).map_err(PackV2Error::Manifest)
}

/// Signs manifest JSON with a deterministic 32-byte seed key (test/pack builder helper).
#[must_use]
pub fn sign_manifest(manifest_json: &str, secret_seed: &[u8; 32]) -> (String, String) {
    let signing_key = SigningKey::from_bytes(secret_seed);
    let signature = signing_key.sign(manifest_json.as_bytes());
    (
        bytes_to_hex(&signature.to_bytes()),
        bytes_to_hex(&signing_key.verifying_key().to_bytes()),
    )
}

/// Resumable download progress; rejects out-of-order chunks and oversized packs.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct ResumableDownload {
    pub pack_id: String,
    pub total_bytes: u64,
    pub downloaded_bytes: u64,
    pub max_bytes: u64,
    pub completed: bool,
}

impl ResumableDownload {
    #[must_use]
    pub fn new(pack_id: &str, total_bytes: u64, max_bytes: u64) -> Self {
        Self {
            pack_id: pack_id.to_owned(),
            total_bytes,
            downloaded_bytes: 0,
            max_bytes,
            completed: false,
        }
    }

    /// Resumes from a persisted offset if still valid for the same pack/size.
    ///
    /// # Errors
    /// Returns [`PackV2Error::SizeExceeded`] when offset/size is invalid.
    pub fn resume(&mut self, offset: u64) -> Result<u64, PackV2Error> {
        if offset > self.total_bytes || self.total_bytes > self.max_bytes {
            return Err(PackV2Error::SizeExceeded);
        }
        self.downloaded_bytes = offset;
        self.completed = offset == self.total_bytes;
        Ok(offset)
    }

    /// Appends the next chunk; chunks must be contiguous from `downloaded_bytes`.
    ///
    /// # Errors
    /// Returns chunk-order/size errors.
    pub fn append(&mut self, offset: u64, len: u64) -> Result<u64, PackV2Error> {
        if len == 0 || self.total_bytes > self.max_bytes {
            return Err(PackV2Error::InvalidChunk);
        }
        if offset != self.downloaded_bytes {
            return Err(PackV2Error::ChunkOutOfOrder);
        }
        let next = offset.saturating_add(len);
        if next > self.total_bytes {
            return Err(PackV2Error::SizeExceeded);
        }
        self.downloaded_bytes = next;
        self.completed = next == self.total_bytes;
        Ok(next)
    }
}

/// Next repair action for a pack.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RepairAction {
    None,
    Recheck,
    Reimport,
    Rollback,
}

/// Chooses the safest repair/rollback action.
#[must_use]
pub fn decide_repair(
    active_valid: bool,
    previous_available: bool,
    file_missing: bool,
) -> RepairAction {
    if active_valid && !file_missing {
        RepairAction::None
    } else if previous_available {
        RepairAction::Rollback
    } else if file_missing {
        RepairAction::Reimport
    } else {
        RepairAction::Recheck
    }
}

fn hex_to_bytes_fixed<const N: usize>(hex: &str) -> Result<[u8; N], PackV2Error> {
    if hex.len() != N * 2 || !hex.chars().all(|ch| ch.is_ascii_hexdigit()) {
        return Err(PackV2Error::InvalidHex);
    }
    let mut out = [0_u8; N];
    for (index, pair) in hex.as_bytes().as_chunks::<2>().0.iter().enumerate() {
        let text = std::str::from_utf8(pair).map_err(|_| PackV2Error::InvalidHex)?;
        out[index] = u8::from_str_radix(text, 16).map_err(|_| PackV2Error::InvalidHex)?;
    }
    Ok(out)
}

fn bytes_to_hex(bytes: &[u8]) -> String {
    use std::fmt::Write as _;
    let mut out = String::with_capacity(bytes.len() * 2);
    for byte in bytes {
        let _ = write!(&mut out, "{byte:02x}");
    }
    out
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::pack::{sha256_hex, PackFile, REQUIRED_PACK_FILES};

    fn manifest_json() -> String {
        let manifest = PackManifest {
            schema: 1,
            id: "en-fa".to_owned(),
            direction: "en->fa".to_owned(),
            engine: "bergamot".to_owned(),
            version: "1.0.0".to_owned(),
            min_app_version: "1.0.0".to_owned(),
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
        };
        serde_json::to_string(&manifest).expect("json")
    }

    #[test]
    fn verifies_signed_envelope_and_rejects_tampering() {
        let json = manifest_json();
        let (signature_hex, public_key_hex) = sign_manifest(&json, &[7_u8; 32]);
        let envelope = SignedEnvelope {
            manifest_json: json.clone(),
            signature_hex: signature_hex.clone(),
            public_key_hex: public_key_hex.clone(),
        };
        let parsed = parse_signed_pack(&envelope).expect("valid signed pack");
        assert_eq!(parsed.id, "en-fa");

        let tampered = SignedEnvelope {
            manifest_json: json.replace("1.0.0", "1.0.1"),
            ..envelope.clone()
        };
        assert_eq!(
            parse_signed_pack(&tampered),
            Err(PackV2Error::SignatureMismatch)
        );
        let bad_key = SignedEnvelope {
            public_key_hex: "zz".to_owned(),
            ..envelope.clone()
        };
        assert_eq!(parse_signed_pack(&bad_key), Err(PackV2Error::InvalidHex));
        assert_eq!(
            parse_signed_pack(&SignedEnvelope {
                signature_hex: "00".repeat(64),
                ..envelope
            }),
            Err(PackV2Error::SignatureMismatch)
        );
    }

    #[test]
    fn resumable_download_enforces_order_offsets_and_size() {
        let mut download = ResumableDownload::new("en-fa", 1000, 2000);
        assert_eq!(download.resume(400), Ok(400));
        assert_eq!(download.append(400, 300), Ok(700));
        assert_eq!(download.append(701, 1), Err(PackV2Error::ChunkOutOfOrder));
        assert_eq!(download.append(700, 2000), Err(PackV2Error::SizeExceeded));
        assert_eq!(download.append(700, 300), Ok(1000));
        assert!(download.completed);
        assert_eq!(download.resume(5000), Err(PackV2Error::SizeExceeded));
        assert_eq!(
            ResumableDownload::new("x", 5000, 2000).resume(0),
            Err(PackV2Error::SizeExceeded)
        );
    }

    #[test]
    fn repair_decisions_prefer_rollback_then_reimport_then_recheck() {
        assert_eq!(decide_repair(true, true, false), RepairAction::None);
        assert_eq!(decide_repair(false, true, true), RepairAction::Rollback);
        assert_eq!(decide_repair(false, false, true), RepairAction::Reimport);
        assert_eq!(decide_repair(false, false, false), RepairAction::Recheck);
    }
}
