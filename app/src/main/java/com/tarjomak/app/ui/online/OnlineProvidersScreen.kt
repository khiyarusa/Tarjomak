package com.tarjomak.app.ui.online

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.data.SecretStore
import com.tarjomak.app.translate.OnlineProviderManager
import com.tarjomak.app.translate.OnlineProviderSpec

@Composable
fun OnlineProvidersScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val store = remember { SecretStore(context) }
    var refresh by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<OnlineProviderSpec?>(null) }
    var keyText by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Text(
                text = stringResource(R.string.online_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Card(shape = RoundedCornerShape(24.dp)) {
            Text(
                text = stringResource(R.string.online_privacy_banner),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(18.dp),
            )
        }
        @Suppress("UNUSED_VARIABLE")
        val tick = refresh
        OnlineProviderManager.providers.forEach { spec ->
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(text = spec.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(spec.privacyNoteRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(spec.costNoteRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val status = if (!spec.requiresKey) {
                        stringResource(R.string.online_no_key_needed)
                    } else if (store.has(spec.id.storageKey)) {
                        stringResource(R.string.online_key_saved)
                    } else {
                        stringResource(R.string.online_key_missing)
                    }
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (spec.requiresKey) {
                            OutlinedButton(
                                onClick = {
                                    editing = spec
                                    keyText = ""
                                },
                                shape = RoundedCornerShape(14.dp),
                            ) { Text(stringResource(R.string.online_set_key)) }
                            if (store.has(spec.id.storageKey)) {
                                TextButton(onClick = {
                                    store.remove(spec.id.storageKey)
                                    refresh += 1
                                }) { Text(stringResource(R.string.online_remove_key)) }
                            }
                        }
                    }
                }
            }
        }
    }
    editing?.let { spec ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(spec.displayName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.online_hosted_notice_fallback, spec.displayName))
                    OutlinedTextField(
                        value = keyText,
                        onValueChange = { keyText = it },
                        label = { Text(stringResource(R.string.online_key_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (keyText.isNotBlank()) {
                            store.save(spec.id.storageKey, keyText.trim())
                            keyText = ""
                            editing = null
                            refresh += 1
                        }
                    },
                    enabled = keyText.isNotBlank(),
                ) { Text(stringResource(R.string.online_save_key)) }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text(stringResource(R.string.online_cancel)) }
            },
        )
    }
}
