package com.tarjomak.app.beta

enum class BetaSeverity { BLOCKER, HIGH, MEDIUM, LOW }

enum class BetaStatus { OPEN, FIXED, WONTFIX }

data class BetaIssue(
    val id: String,
    val title: String,
    val severity: BetaSeverity,
    val status: BetaStatus,
    val fix: String,
)

/** Local beta review register (no analytics/crash upload; evidence is in repo/PROGRESS). */
object BetaReview {
    val issues: List<BetaIssue> = listOf(
        BetaIssue(
            id = "crash-import-oob",
            title = "Out-of-bounds decoded image could exhaust memory",
            severity = BetaSeverity.BLOCKER,
            status = BetaStatus.FIXED,
            fix = "Bounds-first decode with 12k edge/64MP caps, power-of-two sampling and OOM guard; ImageBoundsPolicyTest",
        ),
        BetaIssue(
            id = "anr-main-file-io",
            title = "Large image and history writes ran on main thread risk",
            severity = BetaSeverity.HIGH,
            status = BetaStatus.FIXED,
            fix = "Image decode/OCR/export/history writes moved to Dispatchers.IO; batch and export tests",
        ),
        BetaIssue(
            id = "privacy-internet-merge",
            title = "ML Kit transitive manifest added INTERNET permission",
            severity = BetaSeverity.BLOCKER,
            status = BetaStatus.FIXED,
            fix = "tools:node=remove for INTERNET/ACCESS_NETWORK_STATE/ACCESS_WIFI_STATE + merged manifest CI audit",
        ),
        BetaIssue(
            id = "recovery-external-race",
            title = "Job journal restore could overwrite an incoming share intent",
            severity = BetaSeverity.HIGH,
            status = BetaStatus.FIXED,
            fix = "Journal restore keyed on externalImport and skipped when a share payload exists",
        ),
        BetaIssue(
            id = "bubble-frequency",
            title = "Suggestion could repeat too often or during own app",
            severity = BetaSeverity.MEDIUM,
            status = BetaStatus.FIXED,
            fix = "SuggestionPolicy cap 20s, own foreground suppression, quiet hours, pause today; tests",
        ),
        BetaIssue(
            id = "device-macrobenchmark",
            title = "Physical-device macrobenchmark numbers pending device lab",
            severity = BetaSeverity.MEDIUM,
            status = BetaStatus.OPEN,
            fix = "Tracked for device-lab release gate; CI runs lint/unit/APK size/profile policies meanwhile",
        ),
    )

    fun openBlockersOrHigh(): List<BetaIssue> = issues.filter {
        it.status == BetaStatus.OPEN && (it.severity == BetaSeverity.BLOCKER || it.severity == BetaSeverity.HIGH)
    }

    fun allBlockerHighFixed(): Boolean = openBlockersOrHigh().isEmpty()
}
