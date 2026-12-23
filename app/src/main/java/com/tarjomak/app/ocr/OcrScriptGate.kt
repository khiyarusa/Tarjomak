package com.tarjomak.app.ocr

/** Script support state exposed to UI and routing code. */
enum class OcrScript {
    LATIN,
    ARABIC,
    CYRILLIC,
}

enum class OcrGateStatus {
    READY,
    EXPERIMENTAL,
    DISABLED,
}

data class ScriptOcrDecision(
    val script: OcrScript,
    val status: OcrGateStatus,
    val bundledEngineId: String?,
    val allowsImageOcr: Boolean,
    val reason: String,
)

/**
 * Stage 07 decision gate. Persian/Arabic and Cyrillic image OCR remain disabled
 * until the measured corpus, size, latency and license gates pass.
 */
object OcrScriptGates {
    fun decisionFor(script: OcrScript): ScriptOcrDecision = when (script) {
        OcrScript.LATIN -> ScriptOcrDecision(
            script = script,
            status = OcrGateStatus.READY,
            bundledEngineId = MlKitLatinEngine.ENGINE_ID,
            allowsImageOcr = true,
            reason = "Bundled ML Kit Latin model",
        )
        OcrScript.ARABIC -> ScriptOcrDecision(
            script = script,
            status = OcrGateStatus.DISABLED,
            bundledEngineId = null,
            allowsImageOcr = false,
            reason = "Persian-script OCR spike gate not passed; use text/clipboard import for fa",
        )
        OcrScript.CYRILLIC -> ScriptOcrDecision(
            script = script,
            status = OcrGateStatus.DISABLED,
            bundledEngineId = null,
            allowsImageOcr = false,
            reason = "Cyrillic OCR gate tracked for stage 48",
        )
    }

    fun allowsImageOcr(script: OcrScript): Boolean = decisionFor(script).allowsImageOcr

    /** Text/clipboard translation never depends on image OCR availability. */
    fun allowsTextImport(script: OcrScript): Boolean = script in OcrScript.entries
}
