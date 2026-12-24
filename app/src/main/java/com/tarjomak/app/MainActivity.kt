package com.tarjomak.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tarjomak.app.capture.AppVisibility
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.importer.ShareImport
import com.tarjomak.app.importer.ShareImportParser
import com.tarjomak.app.ui.TarjomakApp

class MainActivity : ComponentActivity() {
    private var pendingShare by mutableStateOf<ShareImport?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingShare = ShareImportParser.parse(intent)
        val store = SettingsStore(this)
        setContent {
            var language by remember { mutableStateOf(store.initialLanguage()) }
            var reducedMotion by remember { mutableStateOf(store.reducedMotion) }
            var onboardingDone by remember { mutableStateOf(store.onboardingDone) }
            var direction by remember { mutableStateOf(store.direction) }
            TarjomakApp(
                language = language,
                onLanguageChange = {
                    language = it
                    store.language = it
                },
                reducedMotion = reducedMotion,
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
                externalImport = pendingShare,
                onExternalImportConsumed = { pendingShare = null },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        AppVisibility.onActivityStarted()
    }

    override fun onStop() {
        super.onStop()
        AppVisibility.onActivityStopped()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingShare = ShareImportParser.parse(intent)
    }
}
