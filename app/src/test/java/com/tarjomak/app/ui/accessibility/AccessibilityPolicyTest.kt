package com.tarjomak.app.ui.accessibility

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityPolicyTest {
    @Test
    fun fontScaleAndTouchTargetsAreBounded() {
        assertEquals(48, AccessibilityPolicy.MIN_TOUCH_DP)
        assertEquals(1f, AccessibilityPolicy.clampFontScale(0.5f), 0.0001f)
        assertEquals(1.5f, AccessibilityPolicy.clampFontScale(1.5f), 0.0001f)
        assertEquals(2f, AccessibilityPolicy.clampFontScale(3f), 0.0001f)
        assertEquals(1f, AccessibilityPolicy.clampFontScale(Float.NaN), 0.0001f)
    }

    @Test
    fun confidenceAndMotionAreClamped() {
        assertEquals(0, AccessibilityPolicy.confidencePercent(Float.NaN))
        assertEquals(93, AccessibilityPolicy.confidencePercent(0.934f))
        assertEquals(100, AccessibilityPolicy.confidencePercent(2f))
        assertEquals(120, AccessibilityPolicy.motionDuration(350, reducedMotion = true))
        assertEquals(60, AccessibilityPolicy.motionDuration(60, reducedMotion = true))
        assertEquals(350, AccessibilityPolicy.motionDuration(350, reducedMotion = false))
    }

    @Test
    fun talkBackDescriptionIncludesOriginalTranslationAndConfidence() {
        val description = AccessibilityPolicy.blockingDescription("Hello", "سلام", 95)
        assertTrue(description.contains("Hello"))
        assertTrue(description.contains("سلام"))
        assertTrue(description.contains("95"))
        val ordered = AccessibilityPolicy.readingOrder(listOf("Title", "Body", "Button"))
        assertEquals(listOf("Title", "Body", "Button"), ordered)
    }
}

class LocalizedFormattingTest {
    @org.junit.Test
    fun numbersAndDatesFollowLocaleDigits() {
        val faNumber = LocalizedFormatting.formatNumber(1234, "fa")
        org.junit.Assert.assertTrue(faNumber.contains("۱"))
        org.junit.Assert.assertFalse(faNumber.any { it in '0'..'9' })
        org.junit.Assert.assertEquals("1,234", LocalizedFormatting.formatNumber(1234, "en"))
        val ru = LocalizedFormatting.formatNumber(1234, "ru")
        org.junit.Assert.assertTrue(ru.startsWith("1") && ru.endsWith("234"))
        val faDate = LocalizedFormatting.formatDate(0L, "fa")
        org.junit.Assert.assertTrue(faDate.matches(Regex("[۰-۹/]+")))
        org.junit.Assert.assertFalse(faDate.any { it in '0'..'9' })
        val ruDate = LocalizedFormatting.formatDate(0L, "ru")
        org.junit.Assert.assertTrue(ruDate.matches(Regex("\\d{2}\\.\\d{2}\\.\\d{4}")))
        org.junit.Assert.assertTrue(LocalizedFormatting.formatDate(0L, "en").any { it.isDigit() })
    }

    @org.junit.Test
    fun bidiDirectionPerLanguage() {
        org.junit.Assert.assertEquals(BidiDirection.RTL, LocalizedFormatting.directionForLanguage("fa"))
        org.junit.Assert.assertEquals(BidiDirection.RTL, LocalizedFormatting.directionForLanguage("fa-IR"))
        org.junit.Assert.assertEquals(BidiDirection.LTR, LocalizedFormatting.directionForLanguage("ru"))
        org.junit.Assert.assertEquals(BidiDirection.LTR, LocalizedFormatting.directionForLanguage("en"))
    }

    @org.junit.Test
    fun talkBackScriptedFlowSuggestionTranslateCopy() {
        val flow = TalkBackFlow()
        org.junit.Assert.assertEquals(TalkBackStage.SUGGESTION, flow.stage)
        org.junit.Assert.assertEquals(listOf(TalkBackAction.TRANSLATE), flow.actions())
        flow.translate()
        org.junit.Assert.assertEquals(TalkBackStage.TRANSLATING, flow.stage)
        flow.copy("too early")
        org.junit.Assert.assertNull(flow.copiedText)
        flow.showResult()
        org.junit.Assert.assertEquals(
            listOf(TalkBackAction.COPY, TalkBackAction.SHARE, TalkBackAction.RETRANSLATE),
            flow.actions(),
        )
        flow.retranslate()
        flow.share("سلام")
        flow.copy("سلام")
        org.junit.Assert.assertEquals(TalkBackStage.COPIED, flow.stage)
        org.junit.Assert.assertEquals("سلام", flow.copiedText)
        org.junit.Assert.assertEquals("سلام", flow.sharedText)
        org.junit.Assert.assertEquals(1, flow.retranslatedCount)
    }
}
