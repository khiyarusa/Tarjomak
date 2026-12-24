package com.tarjomak.app.ui.language

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.pack.PackManager
import com.tarjomak.app.translate.LanguagePicker
import com.tarjomak.app.translate.LanguagePickerStatus
import com.tarjomak.app.translate.PickerLanguage
import com.tarjomak.app.translate.RouteLabel
import com.tarjomak.app.translate.TranslationDirection

@Composable
fun LanguagePickerScreen(direction: TranslationDirection, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val installed = remember { PackManager(context).listInstalled() }
    val source = direction.sourceLang
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Text(
                text = stringResource(R.string.language_picker_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = stringResource(R.string.language_picker_quality_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LanguagePicker.languages.forEach { language ->
            LanguageCard(language, source, installed)
        }
    }
}

@Composable
private fun LanguageCard(
    language: PickerLanguage,
    sourceIso: String,
    installed: List<com.tarjomak.app.pack.InstalledPack>,
) {
    val status = when (language.status) {
        LanguagePickerStatus.READY -> stringResource(R.string.language_picker_status_ready)
        LanguagePickerStatus.DOWNLOADABLE -> stringResource(R.string.language_picker_status_downloadable)
        LanguagePickerStatus.PLANNED -> stringResource(R.string.language_picker_status_planned)
        LanguagePickerStatus.ONLINE_ONLY -> stringResource(R.string.language_picker_status_online)
    }
    val route = when (val label = LanguagePicker.route(sourceIso, language.iso639)) {
        RouteLabel.Direct -> stringResource(R.string.language_picker_route_direct)
        is RouteLabel.Pivot -> stringResource(R.string.language_picker_route_pivot, label.via)
        RouteLabel.None -> stringResource(R.string.language_picker_route_none)
    }
    val pack = installed.firstOrNull { it.id.contains(language.iso639) || it.direction.contains(language.iso639) }
    val size = if (pack != null) {
        "${pack.version} · ${(pack.sizeBytes / (1024 * 1024)).toInt().coerceAtLeast(1)} MB"
    } else {
        stringResource(R.string.language_picker_not_installed)
    }
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = "${language.nativeName} · ${language.englishName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "$status · ${language.script}${if (language.rtl) " · RTL" else " · LTR"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.language_picker_ocr, language.ocrEngines.joinToString(", ")),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.language_picker_route, route),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.language_picker_size, size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.language_picker_quality, language.qualityNote),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
