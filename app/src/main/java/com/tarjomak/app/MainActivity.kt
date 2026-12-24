package com.tarjomak.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tarjomak.app.capture.AppVisibility
import com.tarjomak.app.capture.MediaAccessLevel
import com.tarjomak.app.capture.MediaPermissionPolicy
import com.tarjomak.app.capture.ScreenshotHealth
import com.tarjomak.app.capture.ScreenshotWatchService
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.importer.ShareImport
import com.tarjomak.app.quick.AppCommand
import com.tarjomak.app.performance.DevicePerformance
import com.tarjomak.app.performance.RuntimeMemory
import com.tarjomak.app.quick.QuickActionRouter
import com.tarjomak.app.importer.ShareImportParser
import com.tarjomak.app.ui.TarjomakApp

class MainActivity : ComponentActivity() {
    private var pendingShare by mutableStateOf<ShareImport?>(null)
    private var pendingCommand by mutableStateOf(AppCommand.NONE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingShare = ShareImportParser.parse(intent)
        pendingCommand = QuickActionRouter.commandForAction(intent?.action)
        val store = SettingsStore(this)
        setContent {
            var language by remember { mutableStateOf(store.initialLanguage()) }
            var reducedMotion by remember { mutableStateOf(store.reducedMotion) }
            var onboardingDone by remember { mutableStateOf(store.onboardingDone) }
            var direction by remember { mutableStateOf(store.direction) }
            var highContrast by remember { mutableStateOf(store.highContrast) }
            val performanceProfile = remember { DevicePerformance.currentProfile(applicationContext) }
            LaunchedEffect(pendingCommand) {
                if (pendingCommand == AppCommand.TOGGLE_SUGGESTIONS) {
                    val next = !store.suggestionEnabled
                    store.suggestionEnabled = next
                    if (next) {
                        ScreenshotWatchService.start(applicationContext)
                    } else {
                        ScreenshotWatchService.stop(applicationContext)
                    }
                    pendingCommand = AppCommand.NONE
                }
            }
            TarjomakApp(
                language = language,
                onLanguageChange = {
                    language = it
                    store.language = it
                },
                reducedMotion = reducedMotion || performanceProfile.lightMode,
                lightMode = performanceProfile.lightMode,
                onReducedMotionChange = {
                    reducedMotion = it
                    store.reducedMotion = it
                },
                onboardingDone = onboardingDone,
                onOnboardingDone = {
                    onboardingDone = true
                    store.onboardingDone = true
                },
                onReplayOnboarding = {
                    onboardingDone = false
                    store.onboardingDone = false
                },
                direction = direction,
                onDirectionChange = {
                    direction = it
                    store.direction = it
                },
                highContrast = highContrast,
                onHighContrastChange = {
                    highContrast = it
                    store.highContrast = it
                },
                externalImport = pendingShare,
                onExternalImportConsumed = { pendingShare = null },
                command = pendingCommand,
                onCommandConsumed = { pendingCommand = AppCommand.NONE },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        AppVisibility.onActivityStarted()
        val prefs = SettingsStore(this)
        if (ScreenshotHealth.shouldRestartOnAppOpen(
                enabled = prefs.suggestionEnabled,
                permissionGranted = MediaPermissionPolicy.currentLevel(this) == MediaAccessLevel.FULL,
                serviceRunning = ScreenshotWatchService.running,
            )
        ) {
            ScreenshotWatchService.start(applicationContext)
        }
    }

    override fun onStop() {
        super.onStop()
        AppVisibility.onActivityStopped()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingShare = ShareImportParser.parse(intent)
        pendingCommand = QuickActionRouter.commandForAction(intent?.action)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // Bounded translation cache is cleared on background/lower-memory pressure.
        RuntimeMemory.onTrim(level)
    }

    @Suppress("DEPRECATION")
    override fun onLowMemory() {
        super.onLowMemory()
        RuntimeMemory.onTrim(80)
    }
}
