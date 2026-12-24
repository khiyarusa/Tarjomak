package com.tarjomak.app.ui

import android.app.Activity
import android.app.KeyguardManager
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.data.HistoryItem
import com.tarjomak.app.data.HistoryStore
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.ui.accessibility.LocalizedFormatting
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HistoryScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { SettingsStore(context) }
    val store = remember { HistoryStore(context) }
    val localeTag = LocalConfiguration.current.locales[0].language
    var enabled by remember { mutableStateOf(prefs.historyEnabled) }
    var locked by remember { mutableStateOf(prefs.historyEnabled && prefs.biometricLock) }
    val keyguard = context.getSystemService(KeyguardManager::class.java)
    val unlockLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) locked = false
    }

    if (!enabled) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(48.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.history_optin_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.history_optin_body),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    prefs.historyEnabled = true
                    enabled = true
                    locked = prefs.biometricLock
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.history_enable_button))
            }
        }
        return
    }

    if (locked) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(48.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.history_locked_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.history_locked_body),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    val intent = keyguard?.createConfirmDeviceCredentialIntent(
                        context.getString(R.string.history_locked_title),
                        context.getString(R.string.history_locked_body),
                    )
                    if (intent != null) unlockLauncher.launch(intent) else locked = false
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.history_unlock))
            }
        }
        return
    }

    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var directionFilter by remember { mutableStateOf<String?>(null) }
    var revision by remember { mutableIntStateOf(0) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var confirmPrune by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var lastDeleted by remember { mutableStateOf<HistoryItem?>(null) }
    val items = remember(revision, query, favoritesOnly, directionFilter) {
        store.search(query, favoritesOnly, directionFilter)
    }
    val storageText = remember(revision, localeTag) {
        LocalizedFormatting.localizeDigits(
            Formatter.formatShortFileSize(context, store.sizeBytes()),
            localeTag,
        )
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val data = withContext(Dispatchers.IO) { store.exportJson() }
                val ok = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray()) }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                message = context.getString(if (ok) R.string.history_export_ok else R.string.history_export_failed)
            }
        }
    }
    val now = remember(revision) { System.currentTimeMillis() }
    val todayKey = dayKey(now)
    val yesterdayKey = dayKey(now - DAY_MS)
    val grouped = remember(items, todayKey, now) { items.groupBy { item -> dayKey(item.createdAt) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_history),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.history_search_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = directionFilter == null,
                onClick = { directionFilter = null },
                label = { Text(stringResource(R.string.history_filter_all)) },
            )
            FilterChip(
                selected = directionFilter == "EN_FA",
                onClick = { directionFilter = "EN_FA" },
                label = { Text(stringResource(R.string.direction_en_fa)) },
            )
            FilterChip(
                selected = directionFilter == "FA_EN",
                onClick = { directionFilter = "FA_EN" },
                label = { Text(stringResource(R.string.direction_fa_en)) },
            )
            FilterChip(
                selected = favoritesOnly,
                onClick = { favoritesOnly = !favoritesOnly },
                label = { Text(stringResource(R.string.history_favorites_only)) },
                leadingIcon = {
                    Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.width(16.dp))
                },
            )
        }
        Text(
            text = stringResource(R.string.history_storage_usage, storageText),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { exportLauncher.launch("tarjomak-history.json") },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.history_export_json))
            }
            OutlinedButton(
                onClick = { confirmPrune = true },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.history_prune_old))
            }
        }
        OutlinedButton(
            onClick = { confirmDeleteAll = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.Rounded.Delete, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.history_delete_all))
        }
        message?.let { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        lastDeleted?.let { deleted ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.history_deleted),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = {
                    store.restore(deleted)
                    lastDeleted = null
                    revision += 1
                }) {
                    Text(stringResource(R.string.history_undo))
                }
            }
        }
        if (items.isEmpty()) {
            Text(
                text = if (query.isBlank() && !favoritesOnly && directionFilter == null) {
                    stringResource(R.string.history_empty_enabled_body)
                } else {
                    stringResource(R.string.history_empty_body)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 24.dp),
            )
        } else {
            grouped.forEach { (day, dayItems) ->
                val label = when (day) {
                    todayKey -> stringResource(R.string.history_group_today)
                    yesterdayKey -> stringResource(R.string.history_group_yesterday)
                    else -> LocalizedFormatting.formatDate(dayItems.first().createdAt, localeTag)
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
                dayItems.forEach { item ->
                    HistoryCard(
                        item = item,
                        onFavorite = {
                            store.toggleFavorite(item.id)
                            revision += 1
                        },
                        onDelete = {
                            lastDeleted = item
                            store.delete(item.id)
                            revision += 1
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text(stringResource(R.string.history_delete_confirm_title)) },
            text = { Text(stringResource(R.string.history_delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    store.deleteAll()
                    confirmDeleteAll = false
                    lastDeleted = null
                    revision += 1
                }) {
                    Text(stringResource(R.string.history_delete_all))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) {
                    Text(stringResource(R.string.history_cancel))
                }
            },
        )
    }
    if (confirmPrune) {
        AlertDialog(
            onDismissRequest = { confirmPrune = false },
            title = { Text(stringResource(R.string.history_prune_confirm_title)) },
            text = { Text(stringResource(R.string.history_prune_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    val cutoff = System.currentTimeMillis() - 30L * DAY_MS
                    val removed = store.pruneOlderThan(cutoff)
                    confirmPrune = false
                    revision += 1
                    message = if (removed > 0) {
                        context.getString(R.string.history_pruned)
                    } else {
                        null
                    }
                }) {
                    Text(stringResource(R.string.history_prune_old))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmPrune = false }) {
                    Text(stringResource(R.string.history_cancel))
                }
            },
        )
    }
}

private const val DAY_MS = 86_400_000L

private fun dayKey(timestampMs: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestampMs))

@Composable
private fun HistoryCard(
    item: HistoryItem,
    onFavorite: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = item.originalText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
            Text(
                text = item.translatedText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                IconButton(onClick = onFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(
                            if (item.favorite) R.string.history_favorite_remove else R.string.history_favorite_add,
                        ),
                        tint = if (item.favorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.history_delete_item),
                    )
                }
            }
        }
    }
}
