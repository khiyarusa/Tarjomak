//! Route graph between languages: direct or pivot paths with cost ordering.

use std::collections::HashSet;

/// One directed translation edge in the catalog.
#[derive(Debug, Clone, PartialEq)]
pub struct RouteEdge {
    pub from: String,
    pub to: String,
    pub quality: f32,
    pub size_mb: u32,
    pub license_ok: bool,
}

/// Fallbacks when no offline route exists.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum FallbackOption {
    DownloadPack,
    OnlineWithConsent,
    CopyOcrText,
}

/// Cost/quality summary of a route.
#[derive(Debug, Clone, PartialEq)]
pub struct RouteCost {
    pub quality: f32,
    pub size_mb: u32,
    pub hops: u8,
    pub pivots: u8,
    pub license_ok: bool,
}

/// A complete path from source to target language.
#[derive(Debug, Clone, PartialEq)]
pub struct Route {
    pub path: Vec<String>,
    pub pivots: Vec<String>,
    pub cost: RouteCost,
}

impl Route {
    #[must_use]
    pub fn is_direct(&self) -> bool {
        self.pivots.is_empty()
    }
}

/// Graph of available translation edges.
#[derive(Debug, Default, Clone)]
pub struct RouteGraph {
    edges: Vec<RouteEdge>,
}

impl RouteGraph {
    #[must_use]
    pub fn new(edges: Vec<RouteEdge>) -> Self {
        Self { edges }
    }

    /// Returns all simple routes with at most `max_pivots` intermediate languages,
    /// excluding edges without valid license.
    #[must_use]
    pub fn routes(&self, source: &str, target: &str, max_pivots: u8) -> Vec<Route> {
        if source == target {
            return Vec::new();
        }
        let max_pivots = max_pivots.min(2);
        let mut found = Vec::new();
        let mut path = vec![source.to_owned()];
        let mut visited = HashSet::new();
        visited.insert(source.to_owned());
        self.dfs(
            source,
            target,
            max_pivots,
            &mut path,
            &mut visited,
            &mut found,
        );
        found.sort_by(compare_routes);
        found
    }

    /// Best route by quality desc, then size/hops asc.
    #[must_use]
    pub fn best_route(&self, source: &str, target: &str, max_pivots: u8) -> Option<Route> {
        self.routes(source, target, max_pivots).into_iter().next()
    }

    #[allow(clippy::too_many_arguments)]
    fn dfs(
        &self,
        current: &str,
        target: &str,
        max_pivots: u8,
        path: &mut Vec<String>,
        visited: &mut HashSet<String>,
        found: &mut Vec<Route>,
    ) {
        for edge in &self.edges {
            if edge.from != current || !edge.license_ok {
                continue;
            }
            if path.len() > usize::from(max_pivots) + 1 && edge.to != target {
                continue;
            }
            if visited.contains(&edge.to) {
                continue;
            }
            path.push(edge.to.clone());
            if edge.to == target {
                if let Some(route) = self.build_route(path) {
                    found.push(route);
                }
            } else if u8::try_from(path.len() - 2).is_ok_and(|pivots| pivots < max_pivots) {
                visited.insert(edge.to.clone());
                self.dfs(&edge.to, target, max_pivots, path, visited, found);
                visited.remove(&edge.to);
            }
            path.pop();
        }
    }

    fn build_route(&self, path: &[String]) -> Option<Route> {
        let mut quality = 1.0_f32;
        let mut size_mb = 0_u32;
        for pair in path.windows(2) {
            let edge = self
                .edges
                .iter()
                .find(|edge| edge.from == pair[0] && edge.to == pair[1] && edge.license_ok)?;
            quality *= edge.quality.clamp(0.0, 1.0);
            size_mb = size_mb.saturating_add(edge.size_mb);
        }
        let hops = u8::try_from(path.len().saturating_sub(1)).unwrap_or(u8::MAX);
        let pivots = hop_pivots(path.len());
        if pivots > 0 {
            // Pivot routes are explicitly labeled and slightly discounted in quality.
            quality *= 0.9;
        }
        let pivots_vec = if path.len() > 2 {
            path[1..path.len() - 1].to_vec()
        } else {
            Vec::new()
        };
        Some(Route {
            path: path.to_vec(),
            pivots: pivots_vec,
            cost: RouteCost {
                quality,
                size_mb,
                hops,
                pivots,
                license_ok: true,
            },
        })
    }
}

fn hop_pivots(path_len: usize) -> u8 {
    u8::try_from(path_len.saturating_sub(2)).unwrap_or(u8::MAX)
}

fn compare_routes(a: &Route, b: &Route) -> std::cmp::Ordering {
    b.cost
        .quality
        .total_cmp(&a.cost.quality)
        .then_with(|| a.cost.size_mb.cmp(&b.cost.size_mb))
        .then_with(|| a.cost.hops.cmp(&b.cost.hops))
        .then_with(|| a.path.cmp(&b.path))
}

/// When no offline route exists, the UI must offer these three honest paths.
#[must_use]
pub fn fallback_options() -> Vec<FallbackOption> {
    vec![
        FallbackOption::DownloadPack,
        FallbackOption::OnlineWithConsent,
        FallbackOption::CopyOcrText,
    ]
}

#[cfg(test)]
mod tests {
    use super::*;

    fn edge(from: &str, to: &str, quality: f32, size: u32, license: bool) -> RouteEdge {
        RouteEdge {
            from: from.to_owned(),
            to: to.to_owned(),
            quality,
            size_mb: size,
            license_ok: license,
        }
    }

    fn sample_graph() -> RouteGraph {
        RouteGraph::new(vec![
            edge("en", "fa", 0.82, 21, true),
            edge("fa", "en", 0.80, 22, true),
            edge("en", "ru", 0.78, 35, true),
            edge("ru", "en", 0.77, 35, true),
            edge("ru", "fa", 0.70, 30, true),
            edge("fa", "ru", 0.0, 10, false),
        ])
    }

    #[test]
    fn direct_route_is_available_and_best_for_en_fa() {
        let graph = sample_graph();
        let best = graph.best_route("en", "fa", 2).expect("route");
        assert_eq!(best.path, vec!["en", "fa"]);
        assert!(best.is_direct());
        assert_eq!(best.cost.hops, 1);
        assert_eq!(best.cost.pivots, 0);
        assert!((best.cost.quality - 0.82).abs() < 1e-4);
    }

    #[test]
    fn pivot_route_is_labeled_and_discounted() {
        let graph = sample_graph();
        let route = graph.best_route("fa", "ru", 2).expect("pivot route");
        assert_eq!(route.path, vec!["fa", "en", "ru"]);
        assert_eq!(route.pivots, vec!["en"]);
        assert_eq!(route.cost.hops, 2);
        assert_eq!(route.cost.pivots, 1);
        assert!((route.cost.quality - 0.80 * 0.78 * 0.9).abs() < 1e-4);
    }

    #[test]
    fn license_failure_and_pivot_limit_are_enforced() {
        let graph = RouteGraph::new(vec![
            edge("a", "b", 0.9, 10, true),
            edge("b", "c", 0.9, 10, true),
            edge("c", "d", 0.9, 10, true),
        ]);
        let two_pivots = graph.best_route("a", "d", 2).expect("two pivots");
        assert_eq!(two_pivots.path, vec!["a", "b", "c", "d"]);
        assert_eq!(two_pivots.cost.pivots, 2);
        assert!(graph.best_route("a", "d", 1).is_none());
        let blocked = RouteGraph::new(vec![edge("x", "y", 0.9, 10, false)]);
        assert!(blocked.best_route("x", "y", 2).is_none());
        assert_eq!(blocked.routes("x", "x", 2).len(), 0);
    }

    #[test]
    fn no_route_offers_three_honest_fallbacks() {
        let options = fallback_options();
        assert_eq!(options.len(), 3);
        assert!(options.contains(&FallbackOption::DownloadPack));
        assert!(options.contains(&FallbackOption::OnlineWithConsent));
        assert!(options.contains(&FallbackOption::CopyOcrText));
    }
}
