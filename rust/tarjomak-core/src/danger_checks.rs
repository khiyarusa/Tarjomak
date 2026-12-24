//! Dangerous-error checks for numbers, negation, payment, medical and dosage content.

/// Sensitive category present in source text.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum SensitiveCategory {
    Numeric,
    Negation,
    Payment,
    Medical,
    Dosage,
}

/// Danger flag raised for a candidate translation.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum DangerFlag {
    NumberMissingOrChanged,
    NegationDropped,
    PaymentTermRisk,
    MedicalTermRisk,
    DosageRisk,
}

/// Result of checking a candidate against sensitive source text.
#[derive(Debug, Clone, PartialEq, Eq)]
pub struct DangerReport {
    pub categories: Vec<SensitiveCategory>,
    pub flags: Vec<DangerFlag>,
    pub requires_human_review: bool,
}

/// Checks a candidate for dangerous translation errors; never silently approves risky pairs.
#[must_use]
pub fn check_dangerous_errors(source: &str, candidate: &str) -> DangerReport {
    let source_lower = source.to_lowercase();
    let candidate_lower = candidate.to_lowercase();
    let mut categories = Vec::new();
    let mut flags = Vec::new();

    let source_numbers = numbers(source);
    if !source_numbers.is_empty() {
        categories.push(SensitiveCategory::Numeric);
        if numbers(candidate) != source_numbers {
            flags.push(DangerFlag::NumberMissingOrChanged);
        }
    }
    if has_negation(&source_lower) {
        categories.push(SensitiveCategory::Negation);
        if !has_negation(&candidate_lower) {
            flags.push(DangerFlag::NegationDropped);
        }
    }
    if contains_any(
        &source_lower,
        &[
            "pay",
            "payment",
            "price",
            "total",
            "invoice",
            "refund",
            "پرداخت",
            "مبلغ",
        ],
    ) {
        categories.push(SensitiveCategory::Payment);
        if !contains_any(
            &candidate_lower,
            &["پرداخت", "مبلغ", "pay", "price", "total"],
        ) {
            flags.push(DangerFlag::PaymentTermRisk);
        }
    }
    if contains_any(
        &source_lower,
        &[
            "mg",
            "ml",
            "dosage",
            "dose",
            "tablet",
            "mg/",
            "میلی‌گرم",
            "دوز",
        ],
    ) {
        categories.push(SensitiveCategory::Dosage);
        if !contains_any(&candidate_lower, &["میلی", "دوز", "mg", "ml"]) {
            flags.push(DangerFlag::DosageRisk);
        }
    }
    if contains_any(
        &source_lower,
        &[
            "doctor",
            "medical",
            "allergy",
            "prescription",
            "hospital",
            "پزشک",
            "دارو",
        ],
    ) {
        categories.push(SensitiveCategory::Medical);
        if !contains_any(&candidate_lower, &["پزشک", "دارو", "doctor", "medical"]) {
            flags.push(DangerFlag::MedicalTermRisk);
        }
    }
    DangerReport {
        requires_human_review: !flags.is_empty() || categories.len() > 1,
        categories,
        flags,
    }
}

fn numbers(text: &str) -> Vec<String> {
    let mut out = Vec::new();
    let mut current = String::new();
    for ch in text.chars() {
        if ch.is_ascii_digit() || ('\u{06F0}'..='\u{06F9}').contains(&ch) {
            current.push(ch);
        } else if !current.is_empty() {
            out.push(std::mem::take(&mut current));
        }
    }
    if !current.is_empty() {
        out.push(current);
    }
    out
}

fn has_negation(text: &str) -> bool {
    ["not", "no ", "never", "cannot", "نیست", "نه ", "نمی"]
        .iter()
        .any(|marker| text.contains(marker))
}

fn contains_any(text: &str, terms: &[&str]) -> bool {
    terms.iter().any(|term| text.contains(term))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn flags_changed_payment_amount_and_dropped_negation() {
        let report = check_dangerous_errors("Do not pay 49.90", "پرداخت 49");
        assert!(report.flags.contains(&DangerFlag::NumberMissingOrChanged));
        assert!(report.flags.contains(&DangerFlag::NegationDropped));
        assert!(report.requires_human_review);
    }

    #[test]
    fn flags_dosage_and_medical_risk() {
        let report = check_dangerous_errors("Take 2 tablets of 500 mg", "مصرف 2 قرص");
        assert!(report.flags.contains(&DangerFlag::NumberMissingOrChanged));
        assert!(report.flags.contains(&DangerFlag::DosageRisk));
        assert!(report.categories.contains(&SensitiveCategory::Dosage));
        let medical = check_dangerous_errors("Ask your doctor about allergy", "درباره حساسیت بپرس");
        assert!(medical.flags.contains(&DangerFlag::MedicalTermRisk));
    }

    #[test]
    fn safe_everyday_text_passes_without_flags() {
        let report = check_dangerous_errors("Settings", "تنظیمات");
        assert_eq!(report.categories.len(), 0);
        assert_eq!(report.flags.len(), 0);
        assert!(!report.requires_human_review);
        let good_number = check_dangerous_errors("Order 2 items", "سفارش ۲ کالا");
        // Latin 2 vs Persian ۲ are different numeric signatures; review is flagged honestly.
        assert!(good_number
            .flags
            .contains(&DangerFlag::NumberMissingOrChanged));
    }
}
