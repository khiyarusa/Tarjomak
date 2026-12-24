//! Measured go/no-go evaluation for engine/model spikes.

/// Measured or reported metrics for a spike candidate.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct SpikeMetrics {
    pub apk_add_mb: f32,
    pub peak_rss_mb: f32,
    pub p95_ms: u32,
    pub quality: f32,
    pub license_ok: bool,
    pub measured_on_device: bool,
}

/// Hard budgets a candidate must satisfy.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct SpikeBudgets {
    pub max_apk_add_mb: f32,
    pub max_peak_rss_mb: f32,
    pub max_p95_ms: u32,
    pub min_quality: f32,
}

/// Decision outcome; missing evidence is never treated as Go.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum SpikeOutcome {
    Go,
    NoGo,
    InsufficientEvidence,
}

/// Evaluates a spike candidate against explicit budgets.
#[must_use]
pub fn evaluate_spike(metrics: &SpikeMetrics, budgets: &SpikeBudgets) -> SpikeOutcome {
    if !metrics.measured_on_device {
        return SpikeOutcome::InsufficientEvidence;
    }
    if !metrics.license_ok {
        return SpikeOutcome::NoGo;
    }
    if metrics.apk_add_mb > budgets.max_apk_add_mb
        || metrics.peak_rss_mb > budgets.max_peak_rss_mb
        || metrics.p95_ms > budgets.max_p95_ms
        || metrics.quality < budgets.min_quality
    {
        return SpikeOutcome::NoGo;
    }
    SpikeOutcome::Go
}

#[cfg(test)]
mod tests {
    use super::*;

    fn budgets() -> SpikeBudgets {
        SpikeBudgets {
            max_apk_add_mb: 25.0,
            max_peak_rss_mb: 450.0,
            max_p95_ms: 8000,
            min_quality: 0.7,
        }
    }

    fn good() -> SpikeMetrics {
        SpikeMetrics {
            apk_add_mb: 12.0,
            peak_rss_mb: 300.0,
            p95_ms: 3500,
            quality: 0.8,
            license_ok: true,
            measured_on_device: true,
        }
    }

    #[test]
    fn go_only_when_measured_and_within_budgets() {
        assert_eq!(evaluate_spike(&good(), &budgets()), SpikeOutcome::Go);
        assert_eq!(
            evaluate_spike(&good().with_measured(false), &budgets()),
            SpikeOutcome::InsufficientEvidence
        );
    }

    #[test]
    fn license_or_budget_failure_is_no_go() {
        let mut metrics = good();
        metrics.license_ok = false;
        assert_eq!(evaluate_spike(&metrics, &budgets()), SpikeOutcome::NoGo);
        let mut metrics = good();
        metrics.apk_add_mb = 30.0;
        assert_eq!(evaluate_spike(&metrics, &budgets()), SpikeOutcome::NoGo);
        let mut metrics = good();
        metrics.quality = 0.4;
        assert_eq!(evaluate_spike(&metrics, &budgets()), SpikeOutcome::NoGo);
        let mut metrics = good();
        metrics.peak_rss_mb = 500.0;
        assert_eq!(evaluate_spike(&metrics, &budgets()), SpikeOutcome::NoGo);
    }

    impl SpikeMetrics {
        const fn with_measured(mut self, measured: bool) -> Self {
            self.measured_on_device = measured;
            self
        }
    }
}
