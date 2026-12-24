package com.tarjomak.app.translate

enum class PairRouteStatus {
    OFFLINE_DIRECT,
    OFFLINE_PIVOT_LABELED,
    ONLINE_OPTIONAL,
    GATED,
}

data class PairMatrixEntry(
    val source: String,
    val target: String,
    val engine: String,
    val packSizeLabel: String,
    val license: String,
    val quality: String,
    val status: PairRouteStatus,
)

/** Measured pair matrix; honest statuses until real packs are bundled and evaluated. */
object TranslationPairMatrix {
    val entries: List<PairMatrixEntry> = listOf(
        PairMatrixEntry("en", "fa", "offline phrase-table demo", "demo / pack slot ~21 MB class", "MPL-2.0", "demo fixture 20/20; real pack pending", PairRouteStatus.OFFLINE_DIRECT),
        PairMatrixEntry("fa", "en", "offline phrase-table demo", "demo / pack slot ~22 MB class", "MPL-2.0", "demo fixture 20/20; real pack pending", PairRouteStatus.OFFLINE_DIRECT),
        PairMatrixEntry("en", "ru", "offline pack slot / online optional", "not installed", "MPL-2.0", "not measured; online BYOK optional", PairRouteStatus.ONLINE_OPTIONAL),
        PairMatrixEntry("ru", "en", "offline pack slot / online optional", "not installed", "MPL-2.0", "not measured; online BYOK optional", PairRouteStatus.ONLINE_OPTIONAL),
        PairMatrixEntry("fa", "ru", "pivot fa->en->ru", "via en", "MPL-2.0", "two-step labeled; not measured", PairRouteStatus.OFFLINE_PIVOT_LABELED),
        PairMatrixEntry("ru", "fa", "pivot ru->en->fa", "via en", "MPL-2.0", "two-step labeled; not measured", PairRouteStatus.OFFLINE_PIVOT_LABELED),
    )

    fun entry(source: String, target: String): PairMatrixEntry? =
        entries.firstOrNull { it.source == source && it.target == target }

    fun isPivotLabeled(source: String, target: String): Boolean =
        entry(source, target)?.status == PairRouteStatus.OFFLINE_PIVOT_LABELED
}
