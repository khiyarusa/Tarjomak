package com.tarjomak.app.ui

import com.tarjomak.app.ui.navigation.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageTest {
    @Test
    fun tagsAndDirectionAreCorrect() {
        assertEquals(AppLanguage.FA, AppLanguage.fromTag("fa"))
        assertEquals(AppLanguage.FA, AppLanguage.fromTag("fa-IR"))
        assertEquals(AppLanguage.RU, AppLanguage.fromTag("ru_RU"))
        assertEquals(AppLanguage.EN, AppLanguage.fromTag("en"))
        assertTrue(AppLanguage.FA.isRtl)
        assertFalse(AppLanguage.RU.isRtl)
        assertFalse(AppLanguage.EN.isRtl)
    }

    @Test
    fun systemLanguageFallsBackToEnglish() {
        assertEquals(AppLanguage.FA, AppLanguage.initialForSystem("fa"))
        assertEquals(AppLanguage.RU, AppLanguage.initialForSystem("ru"))
        assertEquals(AppLanguage.EN, AppLanguage.initialForSystem("de"))
        assertEquals(AppLanguage.EN, AppLanguage.initialForSystem(null))
        assertNull(AppLanguage.fromTag("zz"))
    }

    @Test
    fun bottomNavigationHasAtMostFourDestinations() {
        assertEquals(4, AppDestination.entries.size)
        assertEquals(
            listOf(
                AppDestination.HOME,
                AppDestination.HISTORY,
                AppDestination.GLOSSARY,
                AppDestination.SETTINGS,
            ),
            AppDestination.entries,
        )
    }
}
