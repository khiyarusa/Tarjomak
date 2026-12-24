package com.tarjomak.app.capture

enum class OemFamily {
    XIAOMI,
    SAMSUNG,
    HUAWEI,
    OTHER,
}

enum class WatchHealth {
    OFF,
    ACTIVE,
    PAUSED,
    PERMISSION_DENIED,
    SERVICE_NOT_RUNNING,
}

data class HealthSnapshot(
    val enabled: Boolean,
    val permissionGranted: Boolean,
    val serviceRunning: Boolean,
    val paused: Boolean,
    val oem: OemFamily,
)

object ScreenshotHealth {
    fun detectOem(manufacturer: String?): OemFamily {
        val value = manufacturer.orEmpty().lowercase()
        return when {
            value.contains("xiaomi") || value.contains("redmi") || value.contains("poco") -> OemFamily.XIAOMI
            value.contains("samsung") -> OemFamily.SAMSUNG
            value.contains("huawei") || value.contains("honor") -> OemFamily.HUAWEI
            else -> OemFamily.OTHER
        }
    }

    fun evaluate(snapshot: HealthSnapshot): WatchHealth = when {
        !snapshot.enabled -> WatchHealth.OFF
        !snapshot.permissionGranted -> WatchHealth.PERMISSION_DENIED
        !snapshot.serviceRunning -> WatchHealth.SERVICE_NOT_RUNNING
        snapshot.paused -> WatchHealth.PAUSED
        else -> WatchHealth.ACTIVE
    }

    fun needsOemGuidance(oem: OemFamily): Boolean = oem != OemFamily.OTHER

    fun shouldRestartOnAppOpen(enabled: Boolean, permissionGranted: Boolean, serviceRunning: Boolean): Boolean =
        enabled && permissionGranted && !serviceRunning
}
