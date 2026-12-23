package com.tarjomak.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.data.GlossaryEntry
import com.tarjomak.app.data.GlossaryImportResult
import com.tarjomak.app.data.GlossaryMutationResult
import com.tarjomak.app.data.GlossaryStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GlossaryScreen() {
    val context = LocalContext.current
    val store = remember { GlossaryStore(context) }
    var entries by remember { mutableStateOf(store.all()) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<GlossaryEntry?>(null) }
    var source by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var caseSensitive by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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
                entries = store.all()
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
                    text = stringResource(R.string.glossary_empty_title),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.glossary_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            entries.forEach { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        editing = entry
                        source = entry.source
                        target = entry.target
                        caseSensitive = entry.caseSensitive
                        showEditor = true
                    },
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
                            caseSensitive = entry.caseSensitive
                            showEditor = true
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.glossary_edit))
                        }
                        IconButton(onClick = {
                            store.delete(entry.id)
                            entries = store.all()
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.glossary_delete))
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
                        store.add(source, target, GlossaryEntry.ANY_DIRECTION, caseSensitive)
                    } else {
                        store.update(currentEdit.id, source, target, currentEdit.direction, caseSensitive)
                    }
                    when (result) {
                        is GlossaryMutationResult.Added, is GlossaryMutationResult.Duplicate -> {
                            entries = store.all()
                            showEditor = false
                            message = null
                            isError = false
                        }
                        is GlossaryMutationResult.Conflict -> {
                            isError = true
                            message = context.getString(R.string.glossary_conflict)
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
}
