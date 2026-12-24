package com.tarjomak.app.performance

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager

object DevicePerformance {
    fun currentProfile(context: Context): PerformanceProfile {
        val activityManager = context.getSystemService(ActivityManager::class.java)
        val memory = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memory)
        val ramMb = memory.totalMem / (1024L * 1024L)
        val cores = Runtime.getRuntime().availableProcessors()
        val powerManager = context.getSystemService(PowerManager::class.java)
        val batterySaver = powerManager?.isPowerSaveMode == true
        val thermalHot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && powerManager != null) {
            powerManager.currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE
        } else {
            false
        }
        return PerformancePolicy.profile(
            tier = PerformancePolicy.tierFor(ramMb, cores),
            thermalHot = thermalHot,
            batterySaver = batterySaver,
            lowRamDevice = activityManager?.isLowRamDevice == true,
        )
    }
}
