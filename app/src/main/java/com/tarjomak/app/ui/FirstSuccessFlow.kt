package com.tarjomak.app.ui

/** Pure state transitions for the zero-knowledge first-success path. */
enum class FirstSuccessStep {
    ONBOARDING,
    HOME,
    PICK_IMAGE,
    OCR,
    TRANSLATION,
    RESULT,
    COPIED,
    DONE,
}

class FirstSuccessFlow {
    var step: FirstSuccessStep = FirstSuccessStep.ONBOARDING
        private set

    fun skipOnboarding() {
        if (step == FirstSuccessStep.ONBOARDING) step = FirstSuccessStep.HOME
    }

    fun chooseImage() {
        if (step == FirstSuccessStep.HOME) step = FirstSuccessStep.PICK_IMAGE
    }

    fun onOcrReady() {
        if (step == FirstSuccessStep.PICK_IMAGE) step = FirstSuccessStep.OCR
    }

    fun onTranslated() {
        if (step == FirstSuccessStep.OCR) step = FirstSuccessStep.TRANSLATION
    }

    fun showResult() {
        if (step == FirstSuccessStep.TRANSLATION) step = FirstSuccessStep.RESULT
    }

    fun copyResult() {
        if (step == FirstSuccessStep.RESULT) {
            step = FirstSuccessStep.COPIED
        }
    }

    fun finish() {
        step = FirstSuccessStep.DONE
    }

    fun canCopy(): Boolean = step == FirstSuccessStep.RESULT
}
