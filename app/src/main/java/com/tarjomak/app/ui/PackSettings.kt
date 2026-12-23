package com.tarjomak.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.pack.BundledPackInstaller
import com.tarjomak.app.pack.InstalledPack
import com.tarjomak.app.pack.PackFailure
import com.tarjomak.app.pack.PackInstallResult
import com.tarjomak.app.pack.PackManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val packIds = listOf("en-fa", "fa-en", "en-ru", "ru-en")

@Composable
fun PackSettingsSection() {
    val context = LocalContext.current
    val manager = remember { PackManager(context) }
    var installed by remember { mutableStateOf(manager.listInstalled()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(manager) {
        val changed = withContext(Dispatchers.IO) {
            val enFa = BundledPackInstaller.installBundledIfPresent(context, manager, "packs/en-fa.zip")
            val faEn = BundledPackInstaller.installBundledIfPresent(context, manager, "packs/fa-en.zip")
            enFa is PackInstallResult.Success || faEn is PackInstallResult.Success
        }
        if (changed) installed = manager.listInstalled()
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                message = null
                val result = withContext(Dispatchers.IO) {
                    val temp = File(context.cacheDir, "pack-import-${System.nanoTime()}.zip")
                    try {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            temp.outputStream().use { output -> input.copyTo(output) }
                        } ?: return@withContext PackInstallResult.Failure(PackFailure.IO)
                        manager.installFromZip(temp)
                    } catch (_: Exception) {
                        PackInstallResult.Failure(PackFailure.IO)
                    } finally {
                        temp.delete()
                    }
                }
                when (result) {
                    is PackInstallResult.Success -> {
                        installed = manager.listInstalled()
                        isError = false
                        message = "${result.pack.id} ${result.pack.version}"
                    }
                    is PackInstallResult.Failure -> {
                        isError = true
                        message = packFailureMessage(result.reason).let { context.getString(it) }
                    }
                }
                busy = false
            }
        }
    }

    val successTemplate = stringResource(R.string.pack_import_success)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.settings_models),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
        )
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                packIds.forEach { id ->
                    val pack = installed.firstOrNull { it.id == id }
                    PackRow(
                        id = id,
                        pack = pack,
                        canRollback = pack != null && manager.canRollback(id),
                        onRollback = {
                            scope.launch {
                                withContext(Dispatchers.IO) { manager.rollback(id) }
                                installed = manager.listInstalled()
                            }
                        },
                    )
                }
                OutlinedButton(
                    onClick = { picker.launch(arrayOf("*/*")) },
                    enabled = !busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.pack_importing))
                    } else {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_import_pack))
                    }
                }
                if (message != null) {
                    val text = if (!isError && successTemplate.contains("%1\$s")) {
                        successTemplate.replace("%1\$s", message.orEmpty())
                    } else {
                        message.orEmpty()
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PackRow(
    id: String,
    pack: InstalledPack?,
    canRollback: Boolean,
    onRollback: () -> Unit,
) {
    val directionLabel = when (id) {
        "en-fa" -> stringResource(R.string.direction_en_fa)
        "fa-en" -> stringResource(R.string.direction_fa_en)
        "en-ru" -> stringResource(R.string.direction_en_ru)
        else -> stringResource(R.string.direction_ru_en)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = id, style = MaterialTheme.typography.labelLarge)
            Text(
                text = if (pack != null) {
                    "$directionLabel · ${stringResource(R.string.pack_installed_version, pack.version, (pack.sizeBytes / (1024 * 1024)).toInt().coerceAtLeast(1))}"
                } else {
                    "$directionLabel · ${stringResource(R.string.pack_status_missing)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (pack != null && canRollback) {
            TextButton(onClick = onRollback) {
                Text(stringResource(R.string.pack_rollback))
            }
        }
    }
}

private fun packFailureMessage(reason: PackFailure): Int = when (reason) {
    PackFailure.INVALID_ZIP, PackFailure.INVALID_MANIFEST -> R.string.pack_import_invalid
    PackFailure.MISSING_FILE -> R.string.pack_import_missing
    PackFailure.HASH_MISMATCH -> R.string.pack_import_hash
    PackFailure.SIZE_MISMATCH -> R.string.pack_import_size
    PackFailure.PATH_TRAVERSAL -> R.string.pack_import_path
    PackFailure.TOO_LARGE -> R.string.pack_import_too_large
    PackFailure.IO -> R.string.pack_import_io
}
