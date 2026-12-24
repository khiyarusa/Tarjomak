package com.tarjomak.app.ui.accessibility

/** Pure scripted semantics/TalkBack flow: suggestion -> translate -> result -> copy. */
enum class TalkBackStage { SUGGESTION, TRANSLATING, RESULT, COPIED }

enum class TalkBackAction { TRANSLATE, COPY, SHARE, RETRANSLATE }

class TalkBackFlow {
    var stage: TalkBackStage = TalkBackStage.SUGGESTION
        private set

    var copiedText: String? = null
        private set
    var sharedText: String? = null
        private set
    var retranslatedCount: Int = 0
        private set

    fun actions(): List<TalkBackAction> = when (stage) {
        TalkBackStage.SUGGESTION -> listOf(TalkBackAction.TRANSLATE)
        TalkBackStage.TRANSLATING -> emptyList()
        TalkBackStage.RESULT -> listOf(TalkBackAction.COPY, TalkBackAction.SHARE, TalkBackAction.RETRANSLATE)
        TalkBackStage.COPIED -> listOf(TalkBackAction.COPY, TalkBackAction.SHARE, TalkBackAction.RETRANSLATE)
    }

    fun translate() {
        if (stage == TalkBackStage.SUGGESTION) stage = TalkBackStage.TRANSLATING
    }

    fun showResult() {
        if (stage == TalkBackStage.TRANSLATING) stage = TalkBackStage.RESULT
    }

    fun copy(text: String) {
        if (stage == TalkBackStage.RESULT || stage == TalkBackStage.COPIED) {
            copiedText = text
            stage = TalkBackStage.COPIED
        }
    }

    fun share(text: String) {
        if (stage == TalkBackStage.RESULT || stage == TalkBackStage.COPIED) {
            sharedText = text
        }
    }

    fun retranslate() {
        if (stage == TalkBackStage.RESULT || stage == TalkBackStage.COPIED) {
            retranslatedCount += 1
        }
    }
}
