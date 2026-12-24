package com.tarjomak.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.tarjomak.app.data.GlossaryEntry
import com.tarjomak.app.data.GlossaryImportResult
import com.tarjomak.app.data.GlossaryMutationResult
import com.tarjomak.app.data.GlossaryStore
import com.tarjomak.app.ui.accessibility.LocalizedFormatting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class PendingConflict(
    val existing: GlossaryEntry,
    val source: String,
    val target: String,
    val direction: String,
    val caseSensitive: Boolean,
    val editingId: String?,
)

@Composable
fun GlossaryScreen() {
    val context = LocalContext.current
    val localeTag = LocalConfiguration.current.locales[0].language
    val store = remember { GlossaryStore(context) }
    var revision by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var filterDirection by remember { mutableStateOf<String?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<GlossaryEntry?>(null) }
    var source by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf(GlossaryEntry.ANY_DIRECTION) }
    var caseSensitive by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var pendingConflict by remember { mutableStateOf<PendingConflict?>(null) }
    val scope = rememberCoroutineScope()
    val allEntries = remember(revision) { store.all() }
    val entries = remember(revision, query, filterDirection) { store.search(query, filterDirection) }

    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    } catch (_: Exception) {
                        null
                    }
                }
                val result = if (text == null) {
                    GlossaryImportResult.Error("io")
                } else {
                    withContext(Dispatchers.IO) { store.importJson(text) }
                }
                revision += 1
                when (result) {
                    is GlossaryImportResult.Ok -> {
                        isError = false
                        message = context.getString(R.string.glossary_import_ok).replace("%1\$d", result.count.toString())
                    }
                    is GlossaryImportResult.Error -> {
                        isError = true
                        message = context.getString(R.string.glossary_import_failed)
                    }
                }
            }
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val data = store.exportJson()
                val ok = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray()) }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                isError = !ok
                message = context.getString(if (ok) R.string.glossary_export_ok else R.string.glossary_export_failed)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_glossary),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.glossary_search_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = filterDirection == null,
                onClick = { filterDirection = null },
                label = { Text(stringResource(R.string.glossary_filter_all)) },
            )
            FilterChip(
                selected = filterDirection == GlossaryEntry.ANY_DIRECTION,
                onClick = { filterDirection = GlossaryEntry.ANY_DIRECTION },
                label = { Text(stringResource(R.string.glossary_direction_any)) },
            )
            FilterChip(
                selected = filterDirection == "en->fa",
                onClick = { filterDirection = "en->fa" },
                label = { Text(stringResource(R.string.glossary_direction_en_fa)) },
            )
            FilterChip(
                selected = filterDirection == "fa->en",
                onClick = { filterDirection = "fa->en" },
                label = { Text(stringResource(R.string.glossary_direction_fa_en)) },
            )
        }
        Text(
            text = stringResource(
                R.string.glossary_active_count,
                LocalizedFormatting.formatNumber(allEntries.size.toLong(), localeTag),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { importPicker.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.glossary_import))
            }
            OutlinedButton(
                onClick = { exportLauncher.launch("tarjomak-glossary.json") },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.glossary_export))
            }
        }
        Button(
            onClick = {
                editing = null
                source = ""
                target = ""
                direction = GlossaryEntry.ANY_DIRECTION
                caseSensitive = false
                showEditor = true
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.glossary_add))
        }
        message?.let { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
        if (entries.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(
                        if (allEntries.isNotEmpty()) R.string.glossary_no_results else R.string.glossary_empty_title,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                if (allEntries.isEmpty()) {
                    Text(
                        text = stringResource(R.string.glossary_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            entries.forEach { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        editing = entry
                        source = entry.source
                        target = entry.target
                        direction = entry.direction
                        caseSensitive = entry.caseSensitive
                        showEditor = true
                    },
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.source,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = entry.target,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(onClick = {
                                editing = entry
                                source = entry.source
                                target = entry.target
                                direction = entry.direction
                                caseSensitive = entry.caseSensitive
                                showEditor = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.glossary_edit))
                            }
                            IconButton(onClick = {
                                store.delete(entry.id)
                                revision += 1
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.glossary_delete))
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = stringResource(R.string.glossary_active_chip),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = directionLabel(entry.direction),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = {
                Text(stringResource(if (editing == null) R.string.glossary_add else R.string.glossary_edit))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = source,
                        onValueChange = { source = it },
                        label = { Text(stringResource(R.string.glossary_source)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text(stringResource(R.string.glossary_target)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = direction == GlossaryEntry.ANY_DIRECTION,
                            onClick = { direction = GlossaryEntry.ANY_DIRECTION },
                            label = { Text(stringResource(R.string.glossary_direction_any)) },
                        )
                        FilterChip(
                            selected = direction == "en->fa",
                            onClick = { direction = "en->fa" },
                            label = { Text(stringResource(R.string.glossary_direction_en_fa)) },
                        )
                        FilterChip(
                            selected = direction == "fa->en",
                            onClick = { direction = "fa->en" },
                            label = { Text(stringResource(R.string.glossary_direction_fa_en)) },
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.glossary_case_sensitive),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(checked = caseSensitive, onCheckedChange = { caseSensitive = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val currentEdit = editing
                    val result = if (currentEdit == null) {
                        store.add(source, target, direction, caseSensitive)
                    } else {
                        store.update(currentEdit.id, source, target, direction, caseSensitive)
                    }
                    when (result) {
                        is GlossaryMutationResult.Added, is GlossaryMutationResult.Duplicate -> {
                            revision += 1
                            showEditor = false
                            message = null
                            isError = false
                        }
                        is GlossaryMutationResult.Conflict -> {
                            isError = true
                            message = context.getString(R.string.glossary_conflict)
                            pendingConflict = PendingConflict(
                                existing = result.existing,
                                source = source,
                                target = target,
                                direction = direction,
                                caseSensitive = caseSensitive,
                                editingId = currentEdit?.id,
                            )
                        }
                        is GlossaryMutationResult.Invalid -> {
                            isError = true
                            message = context.getString(R.string.glossary_invalid)
                        }
                    }
                }) {
                    Text(stringResource(R.string.glossary_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text(stringResource(R.string.glossary_cancel))
                }
            },
        )
    }

    pendingConflict?.let { conflict ->
        AlertDialog(
            onDismissRequest = { pendingConflict = null },
            title = { Text(stringResource(R.string.glossary_conflict_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.glossary_conflict_body,
                        conflict.existing.source,
                        conflict.existing.target,
                        conflict.source,
                        conflict.target,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val result = store.replaceConflict(
                        existingId = conflict.existing.id,
                        source = conflict.source,
                        target = conflict.target,
                        direction = conflict.direction,
                        caseSensitive = conflict.caseSensitive,
                        editingId = conflict.editingId,
                    )
                    pendingConflict = null
                    if (result is GlossaryMutationResult.Added) {
                        revision += 1
                        showEditor = false
                        message = context.getString(R.string.glossary_resolved)
                        isError = false
                    } else {
                        isError = true
                        message = context.getString(R.string.glossary_invalid)
                    }
                }) {
                    Text(stringResource(R.string.glossary_conflict_replace))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingConflict = null
                    showEditor = false
                    message = null
                    isError = false
                }) {
                    Text(stringResource(R.string.glossary_conflict_keep))
                }
            },
        )
    }
}

@Composable
private fun directionLabel(direction: String): String = when (direction) {
    "en->fa" -> stringResource(R.string.glossary_direction_en_fa)
    "fa->en" -> stringResource(R.string.glossary_direction_fa_en)
    else -> stringResource(R.string.glossary_direction_any)
}
