package com.tarjomak.app.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchTest {
    @Test
    fun matchesLocalizedTitlesAndDescriptionsCaseInsensitively() {
        assertTrue(SettingsSearch.matches("", "Privacy"))
        assertTrue(SettingsSearch.matches("priv", "Privacy", "History off by default"))
        assertTrue(SettingsSearch.matches("OFF", "Privacy", "History off by default"))
        assertFalse(SettingsSearch.matches("zoom", "Privacy", "History off by default"))
    }
}
