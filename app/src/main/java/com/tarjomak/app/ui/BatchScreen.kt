package com.tarjomak.app.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.tarjomak.app.batch.BatchItem
import com.tarjomak.app.batch.BatchItemState
import com.tarjomak.app.batch.BatchQueue
import com.tarjomak.app.data.GlossaryStore
import com.tarjomak.app.importer.ImageImporter
import com.tarjomak.app.importer.ImportLoadResult
import com.tarjomak.app.performance.DevicePerformance
import com.tarjomak.app.ocr.MlKitLatinEngine
import com.tarjomak.app.ocr.OcrImageInput
import com.tarjomak.app.ocr.OcrOutcome
import com.tarjomak.app.translate.EnFaTranslator
import com.tarjomak.app.translate.FaEnTranslator
import com.tarjomak.app.translate.GlossaryHookTerm
import com.tarjomak.app.translate.PipelineEvent
import com.tarjomak.app.translate.PipelineInput
import com.tarjomak.app.translate.PipelineSegment
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.TranslationPipeline
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

@Composable
fun BatchScreen(direction: TranslationDirection, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val engine = remember { MlKitLatinEngine() }
    val profile = remember { DevicePerformance.currentProfile(context) }
    val queue = remember { BatchQueue() }
    DisposableEffect(engine) {
        onDispose { engine.close() }
    }
    var items by remember { mutableStateOf(emptyList<BatchItem>()) }
    var revision by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    val refresh = {
        items = queue.all()
        revision += 1
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(8)) { uris ->
        if (uris.isNotEmpty()) {
            queue.clear()
            queue.enqueue(uris.map { Uri.parse(it.toString()).let { u -> UUID.randomUUID().toString() to u.toString() } })
            refresh()
            running = true
            job = scope.launch {
                try {
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val next = queue.nextQueued() ?: break
                        refresh()
                        val uri = Uri.parse(next.uri)
                        val result = withContext(Dispatchers.IO) {
                            processItem(context, engine, uri, direction, profile.maxOcrLongEdge)
                        }
                        when (result) {
                            is BatchProcessResult.Success -> queue.markDone(next.id, result.original, result.translated)
                            is BatchProcessResult.Failure -> queue.markFailed(next.id, result.reason)
                        }
                        refresh()
                    }
                } catch (_: CancellationException) {
                    queue.cancelPending()
                } finally {
                    running = false
                    refresh()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Text(
                text = stringResource(R.string.batch_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                enabled = !running,
                modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.batch_choose))
            }
            if (running) {
                OutlinedButton(
                    onClick = {
                        job?.cancel()
                        queue.cancelPending()
                        refresh()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(stringResource(R.string.batch_cancel))
                }
            } else if (items.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        queue.clear()
                        refresh()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(stringResource(R.string.batch_clear))
                }
            }
        }
        val progress = queue.progress()
        if (progress.total > 0) {
            LinearProgressIndicator(
                progress = { if (progress.total == 0) 0f else progress.completed.toFloat() / progress.total },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = if (progress.active) {
                    stringResource(R.string.batch_progress, progress.completed, progress.total)
                } else if (items.any { it.state == BatchItemState.CANCELLED }) {
                    stringResource(R.string.batch_cancelled)
                } else {
                    stringResource(R.string.batch_done)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.batch_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = stringResource(R.string.batch_results_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items.forEachIndexed { index, item ->
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "#${index + 1} · ${item.state.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            when (item.state) {
                                BatchItemState.DONE -> {
                                    if (item.originalText.isNotBlank()) {
                                        Text(
                                            text = item.originalText.take(120),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                        )
                                    }
                                    Text(
                                        text = item.translatedText.take(240),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                BatchItemState.FAILED -> Text(
                                    text = stringResource(R.string.batch_item_failed),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                else -> Text(
                                    text = item.state.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private sealed interface BatchProcessResult {
    data class Success(val original: String, val translated: String) : BatchProcessResult
    data class Failure(val reason: String) : BatchProcessResult
}

private suspend fun processItem(
    context: android.content.Context,
    engine: MlKitLatinEngine,
    uri: Uri,
    direction: TranslationDirection,
    maxLongEdge: Int,
): BatchProcessResult {
    val loaded = ImageImporter.load(context, uri, maxLongEdge)
    val image = (loaded as? ImportLoadResult.Success)?.image
        ?: return BatchProcessResult.Failure("import")
    try {
        val ocr = engine.recognize(OcrImageInput(image.bitmap, image.bitmap.width, image.bitmap.height))
        val result = (ocr as? OcrOutcome.Success)?.result
            ?: return BatchProcessResult.Failure("ocr")
        val blocks = result.blocks.filter { it.text.isNotBlank() }
        if (blocks.isEmpty()) return BatchProcessResult.Failure("empty")
        val directionKey = "${direction.sourceLang}->${direction.targetLang}"
        val glossary = GlossaryStore(context).all()
            .filter { it.direction.isBlank() || it.direction == "any" || it.direction == directionKey }
            .map { GlossaryHookTerm(it.source, it.target, it.caseSensitive) }
        val translator = if (direction == TranslationDirection.FA_EN) FaEnTranslator() else EnFaTranslator()
        val events = TranslationPipeline().run(
            PipelineInput(
                segments = blocks.mapIndexed { index, block -> PipelineSegment("b$index", block.text) },
                direction = direction,
                imageHash = uri.toString(),
                ocrVersion = result.engineVersion,
                modelVersion = direction.packId ?: "demo",
                glossary = glossary,
            ),
            translator,
        ).toList()
        val finished = events.lastOrNull() as? PipelineEvent.Finished
        val translated = finished?.segments?.joinToString("\n") { it.translatedText }.orEmpty()
        if (translated.isBlank()) return BatchProcessResult.Failure("translate")
        return BatchProcessResult.Success(
            original = blocks.joinToString("\n") { it.text },
            translated = translated,
        )
    } catch (_: Exception) {
        return BatchProcessResult.Failure("error")
    } finally {
        image.bitmap.recycle()
    }
}
