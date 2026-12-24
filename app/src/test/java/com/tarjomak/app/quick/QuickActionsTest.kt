package com.tarjomak.app.quick

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class QuickActionsTest {
    @Test
    fun mapsActionsToCommands() {
        assertEquals(AppCommand.IMPORT_IMAGE, QuickActionRouter.commandForAction(QuickActionRouter.ACTION_IMPORT_IMAGE))
        assertEquals(AppCommand.TRANSLATE_TEXT, QuickActionRouter.commandForAction(QuickActionRouter.ACTION_TRANSLATE_TEXT))
        assertEquals(
            AppCommand.TOGGLE_SUGGESTIONS,
            QuickActionRouter.commandForAction(QuickActionRouter.ACTION_TOGGLE_SUGGESTIONS),
        )
        assertEquals(AppCommand.NONE, QuickActionRouter.commandForAction(null))
        assertEquals(AppCommand.NONE, QuickActionRouter.commandForAction("android.intent.action.MAIN"))
    }

    @Test
    fun actionNamesAreNamespacedAndDistinct() {
        val actions = listOf(
            QuickActionRouter.ACTION_IMPORT_IMAGE,
            QuickActionRouter.ACTION_TRANSLATE_TEXT,
            QuickActionRouter.ACTION_TOGGLE_SUGGESTIONS,
        )
        assertEquals(3, actions.toSet().size)
        actions.forEach { action ->
            assertFalse(action.contains("INTERNET"))
            assertEquals(true, action.startsWith("com.tarjomak.app.action."))
        }
    }
}
