package com.tarjomak.app.capture

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.tarjomak.app.MainActivity
import com.tarjomak.app.R
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.performance.DevicePerformance

/** Opt-in foreground watcher for new screenshot rows in MediaStore. */
class ScreenshotWatchService : Service() {
    private lateinit var source: MediaStoreScreenshotSource
    private lateinit var registry: OwnExportRegistry
    private val handler = Handler(Looper.getMainLooper())
    private var observer: ContentObserver? = null
    private var paused = false
    private var lastQuerySeconds = 0L
    private var lastSuggestionAt = 0L
    private var bubble: SuggestionBubbleOverlay? = null
    private lateinit var prefs: SettingsStore

    private val checkRunnable = Runnable { checkNewScreenshot() }

    override fun onCreate() {
        super.onCreate()
        source = MediaStoreScreenshotSource(this)
        registry = OwnExportRegistry(this)
        prefs = SettingsStore(this)
        createChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                bubble?.dismiss()
                bubble = null
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_PAUSE -> {
                paused = true
                pausedState = true
                bubble?.dismiss()
                bubble = null
                updateNotification()
                return START_STICKY
            }
            ACTION_RESUME -> {
                paused = false
                pausedState = false
                updateNotification()
                return START_STICKY
            }
            else -> {
                if (!running) {
                    running = true
                    paused = false
                    pausedState = false
                    startForegroundCompat()
                    ensureObserver()
                }
                updateNotification()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        observer?.let { contentResolver.unregisterContentObserver(it) }
        observer = null
        bubble?.dismiss()
        bubble = null
        running = false
        pausedState = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundCompat() {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIF_STATUS_ID, buildStatusNotification(), type)
    }

    private fun ensureObserver() {
        if (observer != null) return
        val contentObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                if (paused) return
                handler.removeCallbacks(checkRunnable)
                handler.postDelayed(checkRunnable, 350L)
            }
        }
        contentResolver.registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, contentObserver)
        observer = contentObserver
    }

    private fun checkNewScreenshot() {
        if (paused) return
        val now = System.currentTimeMillis()
        val nowSeconds = now / 1000L
        val since = if (lastQuerySeconds > 0L) lastQuerySeconds else nowSeconds - 15L
        val candidates = source.queryRecent(since, 10)
        lastQuerySeconds = nowSeconds
        if (candidates.isEmpty()) return
        val metrics = resources.displayMetrics
        val classifierContext = ClassifierContext(
            nowMs = now,
            displayWidth = metrics.widthPixels,
            displayHeight = metrics.heightPixels,
            ownExportIds = registry.ids(),
            ownExportPaths = registry.paths(),
        )
        val screenshots = candidates.filter { ScreenshotClassifier.isScreenshot(it, classifierContext) }
        val latest = ScreenshotDedupe.burstLatest(screenshots).lastOrNull() ?: return
        val policyConfig = SuggestionPolicyConfig(
            enabled = prefs.suggestionEnabled,
            ownAppForeground = AppVisibility.isForeground,
            pausedToday = prefs.isPausedToday(now),
            quietHoursStart = prefs.quietHoursStart,
            quietHoursEnd = prefs.quietHoursEnd,
            currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY),
            lastSuggestionAtMs = lastSuggestionAt.takeIf { it > 0L },
            nowMs = now,
            overlayPermission = android.provider.Settings.canDrawOverlays(this),
            bubbleEnabled = prefs.bubbleOverlayEnabled,
            dndActive = prefs.respectDnd && isDndActive(),
        )
        when (SuggestionPolicy.channel(policyConfig)) {
            SuggestionChannel.NONE -> Unit
            SuggestionChannel.NOTIFICATION -> {
                lastSuggestionAt = now
                notifySuggestion(latest)
            }
            SuggestionChannel.BUBBLE -> {
                lastSuggestionAt = now
                showBubble(latest)
            }
        }
    }

    private fun showBubble(candidate: ImageCandidate) {
        bubble?.dismiss()
        val contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, candidate.id)
        val profile = DevicePerformance.currentProfile(this)
        val overlay = SuggestionBubbleOverlay(
            context = this,
            reducedMotion = prefs.reducedMotion || profile.lightMode,
            onTranslate = {
                val openIntent = Intent(this, MainActivity::class.java).apply {
                    action = Intent.ACTION_SEND
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    startActivity(openIntent)
                } catch (_: RuntimeException) {
                    // Ignore launch failures; suggestion remains dismissible.
                }
            },
            onPauseToday = {
                prefs.pauseToday()
                bubble = null
            },
            onNever = {
                prefs.suggestionEnabled = false
                bubble = null
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            },
            onDismiss = { bubble = null },
        )
        bubble = overlay
        overlay.show()
    }

    private fun isDndActive(): Boolean {
        val manager = getSystemService(NotificationManager::class.java) ?: return false
        return manager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
    }

    @SuppressLint("MissingPermission")
    private fun notifySuggestion(candidate: ImageCandidate) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, candidate.id)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_SEND
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val openPending = PendingIntent.getActivity(
            this,
            REQUEST_OPEN,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val dismissIntent = Intent(this, SuggestionActionReceiver::class.java).setAction(SuggestionActionReceiver.ACTION_DISMISS)
        val dismissPending = PendingIntent.getBroadcast(
            this,
            REQUEST_DISMISS,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_SUGGESTION)
            .setSmallIcon(R.drawable.ic_stat_tarjomak)
            .setContentTitle(getString(R.string.suggestion_notification_title))
            .setContentText(getString(R.string.suggestion_notification_body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(R.drawable.ic_stat_tarjomak, getString(R.string.action_translate), openPending)
            .addAction(R.drawable.ic_stat_tarjomak, getString(R.string.action_dismiss), dismissPending)
            .build()
        NotificationManagerCompat.from(this).notify(NOTIF_SUGGESTION_ID, notification)
    }

    @SuppressLint("MissingPermission")
    private fun updateNotification() {
        if (!running) return
        NotificationManagerCompat.from(this).notify(NOTIF_STATUS_ID, buildStatusNotification())
    }

    private fun buildStatusNotification(): Notification {
        val pausedNow = pausedState
        val contentIntent = PendingIntent.getActivity(
            this,
            REQUEST_STATUS,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val toggleAction = if (pausedNow) ACTION_RESUME else ACTION_PAUSE
        val toggleLabel = getString(if (pausedNow) R.string.action_resume else R.string.action_pause)
        return NotificationCompat.Builder(this, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_stat_tarjomak)
            .setContentTitle(getString(R.string.watch_notification_title))
            .setContentText(
                getString(if (pausedNow) R.string.watch_notification_paused else R.string.watch_notification_body),
            )
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_stat_tarjomak, toggleLabel, servicePendingIntent(toggleAction, REQUEST_TOGGLE))
            .addAction(R.drawable.ic_stat_tarjomak, getString(R.string.action_stop), servicePendingIntent(ACTION_STOP, REQUEST_STOP))
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, ScreenshotWatchService::class.java).setAction(action)
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createChannels() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_STATUS, getString(R.string.settings_screenshot_suggestion), NotificationManager.IMPORTANCE_LOW),
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_SUGGESTION, getString(R.string.watch_notification_title), NotificationManager.IMPORTANCE_HIGH),
        )
    }

    companion object {
        const val ACTION_START = "com.tarjomak.app.action.START_WATCH"
        const val ACTION_PAUSE = "com.tarjomak.app.action.PAUSE_WATCH"
        const val ACTION_RESUME = "com.tarjomak.app.action.RESUME_WATCH"
        const val ACTION_STOP = "com.tarjomak.app.action.STOP_WATCH"
        const val CHANNEL_STATUS = "watch_status"
        const val CHANNEL_SUGGESTION = "screenshot_suggestions"
        const val NOTIF_STATUS_ID = 1001
        const val NOTIF_SUGGESTION_ID = 1002
        private const val REQUEST_OPEN = 1
        private const val REQUEST_DISMISS = 2
        private const val REQUEST_STATUS = 3
        private const val REQUEST_TOGGLE = 4
        private const val REQUEST_STOP = 5

        @Volatile
        var running: Boolean = false
            private set

        @Volatile
        var pausedState: Boolean = false
            private set

        fun start(context: Context) {
            val intent = Intent(context, ScreenshotWatchService::class.java).setAction(ACTION_START)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ScreenshotWatchService::class.java))
            running = false
            pausedState = false
        }
    }
}
