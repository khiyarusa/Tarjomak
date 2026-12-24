package com.tarjomak.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.data.GlossaryStore
import com.tarjomak.app.data.HistoryStore
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.translate.DetectedLanguage
import com.tarjomak.app.translate.EnFaTranslator
import com.tarjomak.app.translate.FaEnTranslator
import com.tarjomak.app.translate.GlossaryHookTerm
import com.tarjomak.app.translate.LanguageDetector
import com.tarjomak.app.translate.PipelineEvent
import com.tarjomak.app.translate.PipelineInput
import com.tarjomak.app.translate.PipelineSegment
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.TranslationPipeline
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TextTranslateScreen(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { SettingsStore(context) }
    var input by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf(TranslationDirection.EN_FA) }
    var output by remember { mutableStateOf<String?>(null) }
    var needsReview by remember { mutableStateOf(false) }
    var messageRes by remember { mutableStateOf<Int?>(null) }
    var isError by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    var detected by remember { mutableStateOf(DetectedLanguage.EN) }

    val paste: () -> Unit = {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        val clip = clipboard?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).coerceToText(context)?.toString()
            if (!text.isNullOrBlank()) {
                input = text
                output = null
                messageRes = null
                isError = false
            }
        }
    }

    val translate: () -> Unit = {
        val text = input.trim()
        if (text.isEmpty()) {
            isError = true
            messageRes = R.string.text_empty_error
            output = null
        } else {
            val aligned = LanguageDetector.alignDirection(direction, LanguageDetector.detect(text))
            direction = aligned
            detected = LanguageDetector.detect(text)
            if (!LanguageDetector.isSupportedInDemo(aligned)) {
                isError = true
                messageRes = R.string.text_direction_unsupported
                output = null
            } else {
                scope.launch {
                    val translator = if (aligned == TranslationDirection.FA_EN) FaEnTranslator() else EnFaTranslator()
                    val directionKey = "${aligned.sourceLang}->${aligned.targetLang}"
                    val glossary = GlossaryStore(context).all()
                        .filter { it.direction.isBlank() || it.direction == "any" || it.direction == directionKey }
                        .map { GlossaryHookTerm(it.source, it.target, it.caseSensitive) }
                    val events = TranslationPipeline().run(
                        PipelineInput(
                            segments = listOf(PipelineSegment("t0", text)),
                            direction = aligned,
                            imageHash = "text-${text.hashCode()}",
                            ocrVersion = "text",
                            modelVersion = aligned.packId ?: "demo",
                            glossary = glossary,
                        ),
                        translator,
                    ).toList()
                    val finished = events.lastOrNull() as? PipelineEvent.Finished
                    val segment = finished?.segments?.firstOrNull()
                    if (segment == null) {
                        isError = true
                        messageRes = R.string.text_direction_unsupported
                        output = null
                    } else {
                        output = segment.translatedText
                        needsReview = segment.needsReview
                        isError = false
                        messageRes = null
                        copied = false
                        if (prefs.historyEnabled) {
                            withContext(Dispatchers.IO) {
                                HistoryStore(context).add(
                                    originalText = text,
                                    translatedText = segment.translatedText,
                                    direction = aligned.name,
                                    ocrVersion = "text",
                                    modelVersion = aligned.packId ?: "demo",
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val copy: () -> Unit = {
        output?.let { text ->
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("Tarjomak", text))
            copied = true
        }
    }

    val share: () -> Unit = {
        output?.let { text ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.text_share)))
        }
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
                text = stringResource(R.string.text_translate_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.clickable {
                direction = if (direction == TranslationDirection.FA_EN) {
                    TranslationDirection.EN_FA
                } else {
                    TranslationDirection.FA_EN
                }
            },
        ) {
            Text(
                text = stringResource(
                    if (direction == TranslationDirection.FA_EN) R.string.direction_fa_en else R.string.direction_en_fa,
                ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Text(
            text = stringResource(
                when (detected) {
                    DetectedLanguage.FA -> R.string.text_detected_fa
                    DetectedLanguage.EN -> R.string.text_detected_en
                    DetectedLanguage.RU -> R.string.text_detected_ru
                },
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                if (it.isNotBlank()) detected = LanguageDetector.detect(it)
            },
            label = { Text(stringResource(R.string.text_input_hint)) },
            minLines = 5,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = paste,
                modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.action_paste_clipboard))
            }
            Button(
                onClick = translate,
                modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.text_translate_action))
            }
        }
        messageRes?.let { res ->
            Text(
                text = stringResource(res),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
        output?.let { translated ->
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.text_result_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = translated,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (needsReview) {
                        Text(
                            text = stringResource(R.string.result_needs_review),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = copy, shape = RoundedCornerShape(16.dp)) {
                            Text(stringResource(R.string.text_copy))
                        }
                        OutlinedButton(onClick = share, shape = RoundedCornerShape(16.dp)) {
                            Text(stringResource(R.string.text_share))
                        }
                    }
                    if (copied) {
                        Text(
                            text = stringResource(R.string.text_copy_done),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
