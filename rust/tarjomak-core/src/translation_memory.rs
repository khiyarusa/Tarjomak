//! Domain/personal translation memory with bounded LRU storage.

use std::collections::HashSet;

/// One memory entry.
#[derive(Debug, Clone, PartialEq)]
pub struct MemoryEntry {
    pub source: String,
    pub target: String,
    pub direction: String,
    pub domain: String,
    pub quality: f32,
    pub last_used_at: u64,
}

/// Best memory match.
#[derive(Debug, Clone, PartialEq)]
pub struct MemoryMatch {
    pub target: String,
    pub score: f32,
    pub exact: bool,
}

/// Bounded local translation memory.
#[derive(Debug, Clone)]
pub struct TranslationMemory {
    entries: Vec<MemoryEntry>,
    max_entries: usize,
}

impl TranslationMemory {
    #[must_use]
    pub fn new(max_entries: usize) -> Self {
        Self {
            entries: Vec::new(),
            max_entries: max_entries.max(1),
        }
    }

    /// Adds or replaces a normalized entry; evicts least-recently-used when over capacity.
    pub fn remember(&mut self, entry: MemoryEntry) {
        let key = normalize_key(&entry.source);
        if let Some(existing) = self.entries.iter_mut().find(|item| {
            item.direction == entry.direction
                && item.domain == entry.domain
                && normalize_key(&item.source) == key
        }) {
            *existing = entry;
        } else {
            self.entries.push(entry);
        }
        self.evict();
    }

    /// Exact normalized lookup (returns latest matching target).
    #[must_use]
    pub fn exact_lookup(
        &self,
        source: &str,
        direction: &str,
        domain: Option<&str>,
    ) -> Option<String> {
        let key = normalize_key(source);
        self.entries
            .iter()
            .filter(|entry| entry.direction == direction)
            .filter(|entry| domain.is_none_or(|d| entry.domain == d || entry.domain == "any"))
            .filter(|entry| normalize_key(&entry.source) == key)
            .max_by(|a, b| {
                a.quality
                    .total_cmp(&b.quality)
                    .then_with(|| a.last_used_at.cmp(&b.last_used_at))
            })
            .map(|entry| entry.target.clone())
    }

    /// Fuzzy match by token Jaccard similarity above threshold; returns best target.
    #[must_use]
    pub fn fuzzy_lookup(
        &self,
        source: &str,
        direction: &str,
        min_score: f32,
        domain: Option<&str>,
    ) -> Option<MemoryMatch> {
        let source_tokens = tokens(source);
        if source_tokens.is_empty() {
            return None;
        }
        self.entries
            .iter()
            .filter(|entry| entry.direction == direction)
            .filter(|entry| domain.is_none_or(|d| entry.domain == d || entry.domain == "any"))
            .filter_map(|entry| {
                let entry_tokens = tokens(&entry.source);
                let score = jaccard(&source_tokens, &entry_tokens) * entry.quality.clamp(0.0, 1.0);
                let exact = normalize_key(&entry.source) == normalize_key(source);
                (score >= min_score || exact).then_some(MemoryMatch {
                    target: entry.target.clone(),
                    score,
                    exact,
                })
            })
            .max_by(|a, b| {
                a.exact
                    .cmp(&b.exact)
                    .then_with(|| a.score.total_cmp(&b.score))
            })
    }

    /// Marks recently used and evicts oldest/least-recently-used entries.
    pub fn touch(&mut self, source: &str, direction: &str, now_ms: u64) {
        let key = normalize_key(source);
        for entry in &mut self.entries {
            if entry.direction == direction && normalize_key(&entry.source) == key {
                entry.last_used_at = now_ms;
            }
        }
    }

    #[must_use]
    pub fn len(&self) -> usize {
        self.entries.len()
    }

    #[must_use]
    pub fn is_empty(&self) -> bool {
        self.entries.is_empty()
    }

    #[must_use]
    pub fn max_entries(&self) -> usize {
        self.max_entries
    }

    fn evict(&mut self) {
        while self.entries.len() > self.max_entries {
            let oldest = self
                .entries
                .iter()
                .enumerate()
                .min_by(|(_, a), (_, b)| {
                    a.last_used_at
                        .cmp(&b.last_used_at)
                        .then_with(|| a.quality.total_cmp(&b.quality))
                })
                .map(|(index, _)| index);
            if let Some(index) = oldest {
                self.entries.remove(index);
            } else {
                break;
            }
        }
    }
}

fn normalize_key(text: &str) -> String {
    text.split_whitespace()
        .collect::<Vec<_>>()
        .join(" ")
        .to_lowercase()
}

fn tokens(text: &str) -> HashSet<String> {
    normalize_key(text)
        .split_whitespace()
        .map(ToOwned::to_owned)
        .collect()
}

fn jaccard<T>(a: &HashSet<T>, b: &HashSet<T>) -> f32
where
    T: Eq + std::hash::Hash,
{
    if a.is_empty() && b.is_empty() {
        return 0.0;
    }
    let intersection = a.iter().filter(|key| b.contains(*key)).count();
    let union = a.len() + b.len() - intersection;
    if union == 0 {
        0.0
    } else {
        // Small token sets, precision is sufficient for fuzzy matching scores.
        #[allow(clippy::cast_precision_loss)]
        {
            intersection as f32 / union as f32
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn entry(source: &str, target: &str, domain: &str, time: u64) -> MemoryEntry {
        MemoryEntry {
            source: source.to_owned(),
            target: target.to_owned(),
            direction: "en->fa".to_owned(),
            domain: domain.to_owned(),
            quality: 0.8,
            last_used_at: time,
        }
    }

    #[test]
    fn remembers_exact_normalized_and_domain_scoped() {
        let mut memory = TranslationMemory::new(8);
        memory.remember(entry("Open  Settings", "باز کردن تنظیمات", "any", 1));
        assert_eq!(
            memory.exact_lookup("open settings", "en->fa", None),
            Some("باز کردن تنظیمات".to_owned())
        );
        assert_eq!(memory.exact_lookup("open settings", "fa->en", None), None);
        assert_eq!(
            memory.exact_lookup("open settings", "en->fa", Some("game")),
            Some("باز کردن تنظیمات".to_owned())
        );
    }

    #[test]
    fn fuzzy_lookup_finds_close_sentence_and_prefers_exact() {
        let mut memory = TranslationMemory::new(8);
        memory.remember(entry("save changes now", "ذخیره تغییرات", "any", 1));
        let fuzzy = memory
            .fuzzy_lookup("save changes", "en->fa", 0.3, None)
            .expect("fuzzy");
        assert_eq!(fuzzy.target, "ذخیره تغییرات");
        assert!(!fuzzy.exact);
        let exact = memory
            .fuzzy_lookup("Save changes now", "en->fa", 0.3, None)
            .expect("exact");
        assert!(exact.exact);
        assert!(memory
            .fuzzy_lookup("unrelated words", "en->fa", 0.5, None)
            .is_none());
    }

    #[test]
    fn evicts_least_recently_used_when_over_capacity() {
        let mut memory = TranslationMemory::new(2);
        memory.remember(entry("one", "یک", "any", 100));
        memory.remember(entry("two", "دو", "any", 200));
        memory.touch("one", "en->fa", 300);
        memory.remember(entry("three", "سه", "any", 250));
        assert_eq!(memory.len(), 2);
        assert_eq!(
            memory.exact_lookup("one", "en->fa", None),
            Some("یک".to_owned())
        );
        assert_eq!(memory.exact_lookup("two", "en->fa", None), None);
        assert_eq!(
            memory.exact_lookup("three", "en->fa", None),
            Some("سه".to_owned())
        );
        assert!(!memory.is_empty());
    }
}
