package com.tarjomak.app.capture

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

class SuggestionActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_DISMISS) {
            NotificationManagerCompat.from(context).cancel(ScreenshotWatchService.NOTIF_SUGGESTION_ID)
        }
    }

    companion object {
        const val ACTION_DISMISS = "com.tarjomak.app.action.DISMISS_SUGGESTION"
    }
}
