package com.tarjomak.app.ocr

/** Deterministic OCR engine for unit tests and corpus fixtures. */
class FakeOcrEngine(
    private val outcome: OcrOutcome = OcrOutcome.Success(
        OcrResult(
            engineId = "fake-ocr",
            engineVersion = "1",
            imageWidth = 1080,
            imageHeight = 2400,
            blocks = emptyList(),
        ),
    ),
) : OcrEngine {
    override val engineId: String = "fake-ocr"
    override val engineVersion: String = "1"
    var calls: Int = 0
        private set

    override suspend fun recognize(image: OcrImageInput): OcrOutcome {
        calls += 1
        return outcome
    }

    companion object {
        fun withBlocks(blocks: List<OcrBlock>, width: Int = 1080, height: Int = 2400): FakeOcrEngine =
            FakeOcrEngine(
                OcrOutcome.Success(
                    OcrResult(
                        engineId = "fake-ocr",
                        engineVersion = "1",
                        imageWidth = width,
                        imageHeight = height,
                        blocks = blocks,
                    ),
                ),
            )
    }
}
