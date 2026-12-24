package com.tarjomak.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstSuccessFlowTest {
    @Test
    fun firstScreenshotFlowReachesCopyInOrder() {
        val flow = FirstSuccessFlow()
        assertEquals(FirstSuccessStep.ONBOARDING, flow.step)
        flow.skipOnboarding()
        flow.chooseImage()
        flow.onOcrReady()
        flow.onTranslated()
        flow.showResult()
        assertTrue(flow.canCopy())
        flow.copyResult()
        assertEquals(FirstSuccessStep.COPIED, flow.step)
        flow.finish()
        assertEquals(FirstSuccessStep.DONE, flow.step)
    }

    @Test
    fun outOfOrderActionsCannotSkipToCopy() {
        val flow = FirstSuccessFlow()
        flow.copyResult()
        assertFalse(flow.canCopy())
        assertEquals(FirstSuccessStep.ONBOARDING, flow.step)
        flow.skipOnboarding()
        flow.onOcrReady()
        assertEquals(FirstSuccessStep.HOME, flow.step)
    }
}
