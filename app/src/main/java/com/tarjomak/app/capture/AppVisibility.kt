package com.tarjomak.app.capture

/** Tracks whether Tarjomak itself is foreground to suppress self-suggestions. */
object AppVisibility {
    @Volatile
    private var startedActivities: Int = 0

    val isForeground: Boolean get() = startedActivities > 0

    fun onActivityStarted() {
        startedActivities += 1
    }

    fun onActivityStopped() {
        startedActivities = (startedActivities - 1).coerceAtLeast(0)
    }
}
