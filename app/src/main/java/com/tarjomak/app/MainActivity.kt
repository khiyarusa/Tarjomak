package com.tarjomak.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.ui.TarjomakApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SettingsStore(this)
        setContent {
            var language by remember { mutableStateOf(store.initialLanguage()) }
            var reducedMotion by remember { mutableStateOf(store.reducedMotion) }
            var onboardingDone by remember { mutableStateOf(store.onboardingDone) }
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
            )
        }
    }
}
