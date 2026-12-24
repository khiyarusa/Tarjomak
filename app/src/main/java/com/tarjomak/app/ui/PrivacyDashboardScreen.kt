package com.tarjomak.app.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.tarjomak.app.BuildConfig
import com.tarjomak.app.R
import com.tarjomak.app.capture.AppVisibility
import com.tarjomak.app.capture.MediaAccessLevel
import com.tarjomak.app.capture.MediaPermissionPolicy
import com.tarjomak.app.capture.ScreenshotWatchService
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.pack.PackManager
import com.tarjomak.app.privacy.DataDeleter
import com.tarjomak.app.privacy.DiagnosticsInput
import com.tarjomak.app.privacy.DiagnosticsSanitizer
import com.tarjomak.app.privacy.PackDiagnostic

@Composable
fun PrivacyDashboardScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val prefs = remember { SettingsStore(context) }
    var refresh by remember { mutableIntStateOf(0) }
    var confirmDelete by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val access = MediaPermissionPolicy.currentLevel(context)
    val overlay = Settings.canDrawOverlays(context)
    val notifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
    val installedPacks = remember(refresh) { PackManager(context).listInstalled() }
    val diagnostics = remember(refresh, access, overlay, notifications) {
        val packIds = listOf("en-fa", "fa-en", "en-ru", "ru-en")
        DiagnosticsSanitizer.buildRedacted(
            DiagnosticsInput(
                appVersion = BuildConfig.VERSION_NAME,
                contractVersion = com.tarjomak.app.core.CoreContract.VERSION,
                androidApi = Build.VERSION.SDK_INT,
                abi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
                locale = context.resources.configuration.locales[0].language,
                direction = prefs.direction.name,
                mediaAccess = access.name,
                overlayGranted = overlay,
                notificationsGranted = notifications,
                historyEnabled = prefs.historyEnabled,
                watcherEnabled = prefs.suggestionEnabled,
                watcherRunning = ScreenshotWatchService.running,
                packs = packIds.map { id ->
                    val pack = installedPacks.firstOrNull { it.id == id }
                    PackDiagnostic(id, pack != null, pack?.version, pack?.sizeBytes ?: 0L)
                },
            ),
        )
    }
    val accessText = when (access) {
        MediaAccessLevel.FULL -> stringResource(R.string.privacy_media_full)
        MediaAccessLevel.PARTIAL -> stringResource(R.string.privacy_media_partial)
        MediaAccessLevel.DENIED -> stringResource(R.string.privacy_media_denied)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Text(
                text = stringResource(R.string.privacy_dashboard_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        DashboardSectionTitle(stringResource(R.string.privacy_permissions_title))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StateRow(stringResource(R.string.privacy_media_access), accessText)
                StateRow(
                    stringResource(R.string.privacy_overlay),
                    stringResource(if (overlay) R.string.privacy_granted else R.string.privacy_not_granted),
                )
                StateRow(
                    stringResource(R.string.privacy_notifications),
                    stringResource(if (notifications) R.string.privacy_granted else R.string.privacy_not_granted),
                )
                StateRow(
                    stringResource(R.string.privacy_history_state),
                    stringResource(if (prefs.historyEnabled) R.string.privacy_state_on else R.string.privacy_state_off),
                )
                StateRow(
                    stringResource(R.string.privacy_watcher_state),
                    stringResource(
                        if (prefs.suggestionEnabled && ScreenshotWatchService.running) {
                            R.string.privacy_running
                        } else {
                            R.string.privacy_not_running
                        },
                    ),
                )
            }
        }
        DashboardSectionTitle(stringResource(R.string.privacy_packs_title))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("en-fa", "fa-en", "en-ru", "ru-en").forEach { id ->
                    val pack = installedPacks.firstOrNull { it.id == id }
                    StateRow(
                        id,
                        if (pack != null) {
                            stringResource(R.string.pack_installed_version, pack.version, (pack.sizeBytes / (1024 * 1024)).toInt().coerceAtLeast(1))
                        } else {
                            stringResource(R.string.pack_status_missing)
                        },
                    )
                }
            }
        }
        DashboardSectionTitle(stringResource(R.string.privacy_diagnostics_title))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = diagnostics,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Tarjomak diagnostics", diagnostics))
                            message = context.getString(R.string.privacy_diagnostics_copied)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(stringResource(R.string.privacy_diagnostics_copy))
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, diagnostics)
                            }
                            context.startActivity(Intent.createChooser(intent, context.getString(R.string.privacy_diagnostics_share)))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(stringResource(R.string.privacy_diagnostics_share))
                    }
                }
            }
        }
        DashboardSectionTitle(stringResource(R.string.privacy_delete_title))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.privacy_delete_confirm_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(stringResource(R.string.privacy_delete_button))
                }
            }
        }
        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(8.dp))
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.privacy_delete_confirm_title)) },
            text = { Text(stringResource(R.string.privacy_delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    DataDeleter.deletePersonalData(context)
                    confirmDelete = false
                    refresh += 1
                    message = context.getString(R.string.privacy_delete_done)
                }) {
                    Text(stringResource(R.string.privacy_delete_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.history_cancel))
                }
            },
        )
    }
}

@Composable
private fun DashboardSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun StateRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
