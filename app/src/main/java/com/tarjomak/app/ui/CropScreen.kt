package com.tarjomak.app.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.image.CropRect
import com.tarjomak.app.image.CropRegionList
import com.tarjomak.app.ocr.MlKitLatinEngine
import com.tarjomak.app.ocr.OcrImageInput
import com.tarjomak.app.ocr.OcrOutcome
import com.tarjomak.app.translate.EnFaTranslator
import com.tarjomak.app.translate.FaEnTranslator
import com.tarjomak.app.translate.PipelineEvent
import com.tarjomak.app.translate.PipelineInput
import com.tarjomak.app.translate.PipelineSegment
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.TranslationPipeline
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class RegionResult(
    val rect: CropRect,
    val original: String,
    val translated: String,
    val needsReview: Boolean,
)

@Composable
fun CropScreen(bitmap: Bitmap, direction: TranslationDirection, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val scope = rememberCoroutineScope()
    val engine = remember { MlKitLatinEngine() }
    DisposableEffect(engine) {
        onDispose { engine.close() }
    }
    var regions by remember { mutableStateOf(emptyList<CropRect>()) }
    var draft by remember { mutableStateOf<CropRect?>(null) }
    var dragStart by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var results by remember { mutableStateOf(emptyList<RegionResult>()) }
    var processing by remember { mutableStateOf(false) }
    var errorRes by remember { mutableStateOf<Int?>(null) }
    val aspect = if (bitmap.height > 0) bitmap.width.toFloat() / bitmap.height else 1f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Text(
                text = stringResource(R.string.crop_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = stringResource(R.string.crop_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().height(320.dp).padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val containerAspect = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else 1f
            BoxWithConstraints(
                modifier = Modifier
                    .then(
                        if (aspect >= containerAspect) {
                            Modifier.fillMaxWidth().aspectRatio(aspect)
                        } else {
                            Modifier.fillMaxHeight().aspectRatio(aspect)
                        },
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(bitmap) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val nx = (offset.x / w).coerceIn(0f, 1f)
                                val ny = (offset.y / h).coerceIn(0f, 1f)
                                dragStart = nx to ny
                                draft = CropRect.fromPoints(nx, ny, nx, ny)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val start = dragStart ?: return@detectDragGestures
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val nx = (change.position.x / w).coerceIn(0f, 1f)
                                val ny = (change.position.y / h).coerceIn(0f, 1f)
                                draft = CropRect.fromPoints(start.first, start.second, nx, ny)
                            },
                            onDragEnd = {
                                val rect = draft
                                if (rect != null && rect.isValid()) {
                                    val list = CropRegionList()
                                    regions.forEach { list.add(it) }
                                    if (list.add(rect)) {
                                        regions = list.all()
                                        errorRes = null
                                    } else {
                                        errorRes = R.string.crop_max_regions
                                    }
                                }
                                draft = null
                                dragStart = null
                            },
                            onDragCancel = {
                                draft = null
                                dragStart = null
                            },
                        )
                    },
            ) {
                val imageW = maxWidth
                val imageH = maxHeight
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                )
                val overlays = regions + listOfNotNull(draft)
                overlays.forEachIndexed { index, rect ->
                    val isDraft = index >= regions.size
                    Box(
                        modifier = Modifier
                            .offset(x = imageW * rect.left, y = imageH * rect.top)
                            .width((imageW * rect.width).coerceAtLeast(2.dp))
                            .height((imageH * rect.height).coerceAtLeast(2.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                            .border(
                                2.dp,
                                if (isDraft) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(4.dp),
                            ),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    regions = emptyList()
                    results = emptyList()
                    errorRes = null
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.crop_clear))
            }
            Button(
                onClick = {
                    if (regions.isEmpty()) {
                        errorRes = R.string.crop_empty_error
                    } else {
                        scope.launch {
                            processing = true
                            errorRes = null
                            val computed = withContext(Dispatchers.IO) {
                                val output = mutableListOf<RegionResult>()
                                for (rect in regions) {
                                    val bounds = rect.toPixelBounds(bitmap.width, bitmap.height)
                                    val crop = Bitmap.createBitmap(
                                        bitmap,
                                        bounds.left,
                                        bounds.top,
                                        bounds.width,
                                        bounds.height,
                                    )
                                    try {
                                        val ocr = engine.recognize(
                                            OcrImageInput(crop, crop.width, crop.height),
                                        )
                                        val text = (ocr as? OcrOutcome.Success)?.result?.blocks
                                            ?.joinToString(" ") { it.text.trim() }
                                            ?.trim()
                                            .orEmpty()
                                        if (text.isNotEmpty()) {
                                            val translator = if (direction == TranslationDirection.FA_EN) {
                                                FaEnTranslator()
                                            } else {
                                                EnFaTranslator()
                                            }
                                            val events = TranslationPipeline().run(
                                                PipelineInput(
                                                    segments = listOf(PipelineSegment("r${output.size}", text)),
                                                    direction = direction,
                                                    imageHash = "crop-${rect.hashCode()}-${text.hashCode()}",
                                                    ocrVersion = "crop-ocr",
                                                    modelVersion = direction.packId ?: "demo",
                                                ),
                                                translator,
                                            ).toList()
                                            val segment = (events.lastOrNull() as? PipelineEvent.Finished)
                                                ?.segments?.firstOrNull()
                                            output.add(
                                                RegionResult(
                                                    rect = rect,
                                                    original = text,
                                                    translated = segment?.translatedText ?: text,
                                                    needsReview = segment?.needsReview ?: true,
                                                ),
                                            )
                                        }
                                    } finally {
                                        crop.recycle()
                                    }
                                }
                                output
                            }
                            results = computed
                            if (computed.isEmpty()) errorRes = R.string.crop_no_text
                            processing = false
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.crop_translate_regions))
            }
        }
        errorRes?.let { res ->
            Text(
                text = stringResource(res),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
        if (processing) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(modifier = Modifier.width(20.dp).height(20.dp), strokeWidth = 2.dp)
                Text(stringResource(R.string.crop_processing))
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            results.forEach { result ->
                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.crop_result_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(text = result.original, style = MaterialTheme.typography.bodySmall)
                        Text(text = result.translated, style = MaterialTheme.typography.titleMedium)
                        if (result.needsReview) {
                            Text(
                                text = stringResource(R.string.result_needs_review),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}
