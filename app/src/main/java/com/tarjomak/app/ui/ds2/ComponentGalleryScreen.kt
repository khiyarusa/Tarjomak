package com.tarjomak.app.ui.ds2

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R

/** Internal component gallery for screenshot CI / QA of every DS2 state and locale. */
@Composable
fun ComponentGalleryScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    var toggle by remember { mutableStateOf(true) }
    var chipA by remember { mutableStateOf(true) }
    var chipB by remember { mutableStateOf(false) }
    var slider by remember { mutableFloatStateOf(0.5f) }
    var clicks by remember { mutableStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Text(
                text = stringResource(R.string.gallery_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = stringResource(R.string.gallery_spacing_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DsButton(text = stringResource(R.string.gallery_primary), onClick = { clicks++ }, icon = Icons.Rounded.Translate)
        DsButton(text = stringResource(R.string.gallery_secondary), onClick = { clicks++ }, kind = DsButtonKind.SECONDARY)
        DsButton(text = stringResource(R.string.gallery_tonal), onClick = { clicks++ }, kind = DsButtonKind.TONAL)
        DsButton(text = stringResource(R.string.gallery_text_button), onClick = { clicks++ }, kind = DsButtonKind.TEXT)
        DsButton(text = stringResource(R.string.gallery_loading), onClick = {}, loading = true)
        DsButton(text = stringResource(R.string.gallery_success), onClick = {}, success = true)
        DsButton(text = stringResource(R.string.gallery_error), onClick = {}, error = true)
        DsButton(text = stringResource(R.string.gallery_disabled), onClick = {}, enabled = false)
        if (clicks > 0) {
            Text(
                text = "✓".repeat(clicks.coerceAtMost(3)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(stringResource(R.string.gallery_chip), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DsChip(label = stringResource(R.string.gallery_chip), selected = chipA, onClick = { chipA = !chipA })
            DsChip(label = stringResource(R.string.gallery_chip), selected = chipB, onClick = { chipB = !chipB })
        }
        DsCard(onClick = { clicks++ }, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(stringResource(R.string.gallery_card), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.quality_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(stringResource(R.string.gallery_shimmer), style = MaterialTheme.typography.titleMedium)
        ShimmerBox()
        Text(stringResource(R.string.gallery_progress), style = MaterialTheme.typography.titleMedium)
        DsButton(text = stringResource(R.string.gallery_loading), onClick = {}, loading = true)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.gallery_switch), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = toggle, onCheckedChange = { toggle = it })
        }
        Text(stringResource(R.string.gallery_slider), style = MaterialTheme.typography.titleMedium)
        Slider(value = slider, onValueChange = { slider = it })
        Spacer(Modifier.height(12.dp))
    }
}
