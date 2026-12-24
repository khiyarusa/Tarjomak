package com.tarjomak.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.tarjomak.app.R
import com.tarjomak.app.capture.HealthSnapshot
import com.tarjomak.app.capture.OemFamily
import com.tarjomak.app.capture.ScreenshotHealth
import com.tarjomak.app.capture.ScreenshotWatchService
import com.tarjomak.app.capture.WatchHealth
import com.tarjomak.app.data.SettingsStore

@Composable
fun ScreenshotSettingsSection() {
    val context = LocalContext.current
    val prefs = remember { SettingsStore(context) }
    var enabled by remember { mutableStateOf(prefs.suggestionEnabled) }
    var running by remember { mutableStateOf(ScreenshotWatchService.running) }
    var paused by remember { mutableStateOf(ScreenshotWatchService.pausedState) }
    var permissionGranted by remember { mutableStateOf(hasMediaPermission(context)) }
    var bubbleEnabled by remember { mutableStateOf(prefs.bubbleOverlayEnabled) }
    val overlayGranted = Settings.canDrawOverlays(context)
    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        if (granted) {
            prefs.suggestionEnabled = true
            enabled = true
            ScreenshotWatchService.start(context)
            running = true
            paused = false
        }
    }
    val oem = ScreenshotHealth.detectOem(Build.MANUFACTURER)
    val health = ScreenshotHealth.evaluate(
        HealthSnapshot(
            enabled = enabled,
            permissionGranted = permissionGranted,
            serviceRunning = running,
            paused = paused,
            oem = oem,
        ),
    )
    val healthText = when (health) {
        WatchHealth.OFF -> stringResource(R.string.screenshot_health_off)
        WatchHealth.ACTIVE -> stringResource(R.string.screenshot_health_active)
        WatchHealth.PAUSED -> stringResource(R.string.screenshot_health_paused)
        WatchHealth.PERMISSION_DENIED -> stringResource(R.string.screenshot_health_permission)
        WatchHealth.SERVICE_NOT_RUNNING -> stringResource(R.string.screenshot_health_service)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.settings_screenshot_suggestion),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(text = healthText, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.home_suggestion_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!enabled) {
                    Button(
                        onClick = {
                            if (permissionGranted) {
                                prefs.suggestionEnabled = true
                                enabled = true
                                ScreenshotWatchService.start(context)
                                running = true
                                paused = false
                            } else {
                                permissionLauncher.launch(permission)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(stringResource(R.string.screenshot_enable))
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(context, ScreenshotWatchService::class.java).setAction(
                                    if (paused) ScreenshotWatchService.ACTION_RESUME else ScreenshotWatchService.ACTION_PAUSE,
                                )
                                context.startService(intent)
                                paused = !paused
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text(stringResource(if (paused) R.string.action_resume else R.string.action_pause))
                        }
                        OutlinedButton(
                            onClick = {
                                prefs.suggestionEnabled = false
                                enabled = false
                                ScreenshotWatchService.stop(context)
                                running = false
                                paused = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text(stringResource(R.string.screenshot_disable))
                        }
                    }
                }
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.suggestion_overlay_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(R.string.suggestion_overlay_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = bubbleEnabled,
                        onCheckedChange = {
                            bubbleEnabled = it
                            prefs.bubbleOverlayEnabled = it
                        },
                    )
                }
                if (bubbleEnabled && !overlayGranted) {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.fromParts("package", context.packageName, null),
                            )
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(stringResource(R.string.suggestion_overlay_grant))
                    }
                }
                if (oem != OemFamily.OTHER) {
                    val guidance = when (oem) {
                        OemFamily.XIAOMI -> stringResource(R.string.screenshot_oem_xiaomi)
                        OemFamily.SAMSUNG -> stringResource(R.string.screenshot_oem_samsung)
                        OemFamily.HUAWEI -> stringResource(R.string.screenshot_oem_huawei)
                        else -> stringResource(R.string.screenshot_oem_other)
                    }
                    Text(
                        text = guidance,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(stringResource(R.string.screenshot_open_app_settings))
                }
            }
        }
    }
}

private fun hasMediaPermission(context: android.content.Context): Boolean {
    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
