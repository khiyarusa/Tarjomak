package com.tarjomak.app.quick

import android.content.Context
import android.content.Intent
import com.tarjomak.app.MainActivity

enum class AppCommand {
    NONE,
    IMPORT_IMAGE,
    TRANSLATE_TEXT,
    TOGGLE_SUGGESTIONS,
}

object QuickActionRouter {
    const val ACTION_IMPORT_IMAGE = "com.tarjomak.app.action.IMPORT_IMAGE"
    const val ACTION_TRANSLATE_TEXT = "com.tarjomak.app.action.TRANSLATE_TEXT"
    const val ACTION_TOGGLE_SUGGESTIONS = "com.tarjomak.app.action.TOGGLE_SUGGESTIONS"

    fun commandForAction(action: String?): AppCommand = when (action) {
        ACTION_IMPORT_IMAGE -> AppCommand.IMPORT_IMAGE
        ACTION_TRANSLATE_TEXT -> AppCommand.TRANSLATE_TEXT
        ACTION_TOGGLE_SUGGESTIONS -> AppCommand.TOGGLE_SUGGESTIONS
        else -> AppCommand.NONE
    }

    fun intent(context: Context, command: AppCommand): Intent {
        val action = when (command) {
            AppCommand.IMPORT_IMAGE -> ACTION_IMPORT_IMAGE
            AppCommand.TRANSLATE_TEXT -> ACTION_TRANSLATE_TEXT
            AppCommand.TOGGLE_SUGGESTIONS -> ACTION_TOGGLE_SUGGESTIONS
            AppCommand.NONE -> null
        }
        return Intent(context, MainActivity::class.java).apply {
            this.action = action
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
    }
}
