package com.tarjomak.app.ui.result

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.tarjomak.app.R
import com.tarjomak.app.data.HistoryStore
import com.tarjomak.app.ocr.NormalizedBox
import com.tarjomak.app.translate.EnFaTranslator
import com.tarjomak.app.translate.FaEnTranslator
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.Translator
import com.tarjomak.app.ui.accessibility.AccessibilityPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

data class ResultBlockUi(
    val id: String,
    val original: String,
    val translated: String,
    val box: NormalizedBox,
    val confidence: Float,
    val needsReview: Boolean,
)

data class ResultData(
    val bitmap: ImageBitmap,
    val blocks: List<ResultBlockUi>,
    val imageWidth: Int,
    val imageHeight: Int,
    val direction: TranslationDirection,
)

private enum class ResultMode(@StringRes val labelRes: Int) {
    OVERLAY(R.string.result_mode_overlay),
    SLIDER(R.string.result_mode_slider),
    TEXT_LIST(R.string.result_mode_text_list),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(result: ResultData, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var selected by remember { mutableStateOf<ResultBlockUi?>(null) }
    var mode by remember { mutableStateOf(ResultMode.OVERLAY) }
    var peek by remember { mutableStateOf(false) }
    var slider by remember { mutableFloatStateOf(0.5f) }
    var scale by remember { mutableStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var exportFailed by remember { mutableStateOf(false) }
    var lastDetent by remember { mutableIntStateOf(-1) }
    var blocks by remember(result) { mutableStateOf(result.blocks) }
    val editHistory = remember(result) { EditHistory() }
    var editing by remember { mutableStateOf(false) }
    var editText by remember { mutableStateOf("") }
    var editFailed by remember { mutableStateOf(false) }
    var sheetCopied by remember { mutableStateOf(false) }
    var sheetSaved by remember { mutableStateOf(false) }
    val translator: Translator = remember(result.direction) {
        if (result.direction == TranslationDirection.FA_EN) FaEnTranslator() else EnFaTranslator()
    }
    val aspect = if (result.imageHeight > 0) result.imageWidth.toFloat() / result.imageHeight else 1f

    LaunchedEffect(slider, mode) {
        if (mode != ResultMode.SLIDER) {
            lastDetent = -1
            return@LaunchedEffect
        }
        val detent = when {
            slider <= 0.05f -> 0
            abs(slider - 0.5f) <= 0.05f -> 1
            slider >= 0.95f -> 2
            else -> -1
        }
        if (detent >= 0 && detent != lastDetent) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            lastDetent = detent
        }
    }

    LaunchedEffect(selected) {
        editing = false
        editFailed = false
        sheetCopied = false
        sheetSaved = false
    }

    val exportAndShare: () -> Unit = {
        scope.launch {
            exportFailed = false
            val file = ResultExporter.exportPng(context, result.copy(blocks = blocks))
            if (file == null) {
                exportFailed = true
                return@launch
            }
            try {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(intent, context.getString(R.string.result_share_translated)),
                )
            } catch (_: Exception) {
                exportFailed = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.result_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(
                        if (result.direction == TranslationDirection.FA_EN) {
                            R.string.direction_fa_en
                        } else {
                            R.string.direction_en_fa
                        },
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (editHistory.canUndo()) {
                IconButton(
                    onClick = {
                        editHistory.undo(blocks)?.let { restored ->
                            blocks = restored
                            selected = null
                            editing = false
                        }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Undo,
                        contentDescription = stringResource(R.string.result_undo),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (blocks.isNotEmpty()) {
                IconButton(onClick = exportAndShare) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.result_share_translated),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        Text(
            text = stringResource(R.string.result_tap_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )
        if (exportFailed) {
            Text(
                text = stringResource(R.string.result_export_failed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ResultMode.entries.forEach { option ->
                FilterChip(
                    selected = mode == option,
                    onClick = {
                        mode = option
                        peek = false
                    },
                    label = { Text(stringResource(option.labelRes)) },
                )
            }
        }
        if (mode != ResultMode.TEXT_LIST) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                peek = true
                                tryAwaitRelease()
                                peek = false
                            },
                        )
                    },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    text = stringResource(R.string.result_hold_to_peek),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }

        if (mode == ResultMode.TEXT_LIST) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                blocks.forEach { block ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                contentDescription = AccessibilityPolicy.blockingDescription(
                                    block.original,
                                    block.translated,
                                    AccessibilityPolicy.confidencePercent(block.confidence),
                                )
                            }
                            .clickable { selected = block },
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.result_original_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = block.original,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.result_translation_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = block.translated,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (block.needsReview) {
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
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (blocks.isEmpty()) {
                    Text(
                        text = stringResource(R.string.result_no_text),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val containerAspect = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else 1f
                    val visibleFraction = when {
                        peek -> 0f
                        mode == ResultMode.SLIDER -> slider
                        else -> 1f
                    }
                    BoxWithConstraints(
                        modifier = Modifier
                            .then(
                                if (aspect >= containerAspect) {
                                    Modifier.fillMaxWidth().aspectRatio(aspect)
                                } else {
                                    Modifier.fillMaxHeight().aspectRatio(aspect)
                                },
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = pan.x
                                translationY = pan.y
                            }
                            .pointerInput(result) {
                                detectTransformGestures { _, gesturePan, zoom, _ ->
                                    val nextScale = (scale * zoom).coerceIn(1f, 4f)
                                    scale = nextScale
                                    pan = if (nextScale > 1f) pan + gesturePan else Offset.Zero
                                }
                            },
                    ) {
                        val imageBoxWidth = maxWidth
                        val imageBoxHeight = maxHeight
                        Image(
                            bitmap = result.bitmap,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    if (visibleFraction > 0f) {
                                        clipRect(right = size.width * visibleFraction) {
                                            this@drawWithContent.drawContent()
                                        }
                                    }
                                },
                        ) {
                            blocks.forEach { block ->
                                val cardOffsetX = imageBoxWidth * block.box.x
                                val cardOffsetY = imageBoxHeight * block.box.y
                                val cardWidth = (imageBoxWidth * block.box.width).coerceAtLeast(52.dp)
                                val cardHeight = (imageBoxHeight * block.box.height).coerceAtLeast(30.dp)
                                Surface(
                                    modifier = Modifier
                                        .offset(x = cardOffsetX, y = cardOffsetY)
                                        .width(cardWidth)
                                        .heightIn(min = cardHeight)
                                        .semantics {
                                            contentDescription = AccessibilityPolicy.blockingDescription(
                                                block.original,
                                                block.translated,
                                                AccessibilityPolicy.confidencePercent(block.confidence),
                                            )
                                        }
                                        .then(if (peek) Modifier else Modifier.clickable { selected = block }),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                    shadowElevation = 4.dp,
                                    border = if (block.needsReview) {
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                                    } else {
                                        null
                                    },
                                ) {
                                    Text(
                                        text = block.translated,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (mode == ResultMode.SLIDER) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Slider(
                        value = slider,
                        onValueChange = { slider = it },
                        valueRange = 0f..1f,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.result_original_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.result_translation_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    selected?.let { block ->
        ModalBottomSheet(
            onDismissRequest = { selected = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.result_original_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (editing) {
                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.result_original_label)) },
                        minLines = 2,
                    )
                    if (editFailed) {
                        Text(
                            text = stringResource(R.string.result_edit_failed),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                val outcome = BlockEditing.retranslateBlock(
                                    blocks = blocks,
                                    blockId = block.id,
                                    newOriginal = editText,
                                    translator = translator,
                                    direction = result.direction,
                                )
                                when (outcome) {
                                    is BlockEditResult.Updated -> {
                                        editHistory.push(blocks)
                                        blocks = outcome.blocks
                                        selected = outcome.blocks.firstOrNull { it.id == block.id }
                                        editing = false
                                        editFailed = false
                                    }
                                    is BlockEditResult.Failure -> editFailed = true
                                }
                            },
                        ) {
                            Text(stringResource(R.string.result_retranslate))
                        }
                        TextButton(onClick = {
                            editing = false
                            editFailed = false
                        }) {
                            Text(stringResource(R.string.result_cancel))
                        }
                    }
                } else {
                    Text(
                        text = block.original,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(onClick = {
                        editText = block.original
                        editing = true
                        editFailed = false
                    }) {
                        Text(stringResource(R.string.result_edit_ocr))
                    }
                }
                Text(
                    text = stringResource(R.string.result_translation_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = block.translated,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Tarjomak original", block.original))
                        sheetCopied = true
                    }) { Text(stringResource(R.string.result_copy_original)) }
                    TextButton(onClick = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Tarjomak translation", block.translated))
                        sheetCopied = true
                    }) { Text(stringResource(R.string.result_copy_translation)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                HistoryStore(context).add(
                                    originalText = block.original,
                                    translatedText = block.translated,
                                    direction = result.direction.name,
                                    ocrVersion = "result",
                                    modelVersion = result.direction.packId ?: "demo",
                                )
                            }
                            sheetSaved = true
                        }
                    }) { Text(stringResource(R.string.result_save_history)) }
                }
                if (sheetCopied) {
                    Text(
                        text = stringResource(R.string.text_copy_done),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (sheetSaved) {
                    Text(
                        text = stringResource(R.string.result_saved_feedback),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.height(2.dp))
                val percent = (block.confidence.coerceIn(0f, 1f) * 100).toInt()
                Text(
                    text = stringResource(R.string.result_confidence, percent),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (block.confidence < 0.7f) {
                    Text(
                        text = stringResource(R.string.result_low_confidence),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                if (block.needsReview) {
                    Text(
                        text = stringResource(R.string.result_needs_review),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
