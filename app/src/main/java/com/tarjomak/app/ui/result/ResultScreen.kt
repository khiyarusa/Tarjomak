package com.tarjomak.app.ui.result

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Print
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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.tarjomak.app.R
import com.tarjomak.app.data.HistoryStore
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.ocr.NormalizedBox
import com.tarjomak.app.translate.EnFaTranslator
import com.tarjomak.app.translate.FaEnTranslator
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.Translator
import com.tarjomak.app.ui.accessibility.AccessibilityPolicy
import com.tarjomak.app.ui.accessibility.BidiDirection
import com.tarjomak.app.ui.accessibility.LocalizedFormatting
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

@Composable
private fun ReaderSideCard(
    label: String,
    text: String,
    highlighted: Boolean,
    fontScale: Float,
    direction: LayoutDirection,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        border = if (highlighted) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                SelectionContainer {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp * fontScale),
                        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun localizedBlockDescription(block: ResultBlockUi, localeTag: String): String {
    val percent = LocalizedFormatting.formatNumber(
        AccessibilityPolicy.confidencePercent(block.confidence).toLong(),
        localeTag,
    )
    return stringResource(
        R.string.a11y_block_description,
        stringResource(R.string.a11y_block_original, block.original),
        stringResource(R.string.a11y_block_translation, block.translated),
        stringResource(R.string.a11y_block_confidence, percent),
    )
}

private fun blockAccessibilityActions(
    block: ResultBlockUi,
    context: Context,
    blocks: List<ResultBlockUi>,
    translator: Translator,
    direction: TranslationDirection,
    editHistory: EditHistory,
    onBlocksChanged: (List<ResultBlockUi>) -> Unit,
    copyLabel: String,
    shareLabel: String,
    retranslateLabel: String,
): List<CustomAccessibilityAction> = listOf(
    CustomAccessibilityAction(copyLabel) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("Tarjomak translation", block.translated))
        true
    },
    CustomAccessibilityAction(shareLabel) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${block.original}\n\n${block.translated}")
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.text_share)))
        true
    },
    CustomAccessibilityAction(retranslateLabel) {
        when (val outcome = translator.translate(block.original, direction)) {
            is com.tarjomak.app.translate.TranslationOutcome.Success -> {
                editHistory.push(blocks)
                onBlocksChanged(
                    blocks.map {
                        if (it.id == block.id) {
                            it.copy(translated = outcome.translatedText, needsReview = outcome.needsReview)
                        } else {
                            it
                        }
                    },
                )
                true
            }
            is com.tarjomak.app.translate.TranslationOutcome.Failure -> false
        }
    },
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
    val prefs = remember { SettingsStore(context) }
    val localeTag = LocalConfiguration.current.locales[0].language
    val sourceDirection = if (LocalizedFormatting.directionForLanguage(result.direction.sourceLang) == BidiDirection.RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
    val targetDirection = if (LocalizedFormatting.directionForLanguage(result.direction.targetLang) == BidiDirection.RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
    val copyActionLabel = stringResource(R.string.result_copy_translation)
    val shareActionLabel = stringResource(R.string.text_share)
    val retranslateActionLabel = stringResource(R.string.result_retranslate)
    var fontScale by remember { mutableFloatStateOf(prefs.resultFontScale) }
    var readerSideBySide by remember { mutableStateOf(prefs.resultSideBySide) }
    var readerQuery by remember { mutableStateOf("") }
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
            if (prefs.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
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
            IconButton(onClick = {
                fontScale = when (fontScale) {
                    1f -> 1.25f
                    1.25f -> 0.85f
                    else -> 1f
                }
                prefs.resultFontScale = fontScale
            }) {
                Icon(
                    imageVector = Icons.Rounded.FormatSize,
                    contentDescription = stringResource(R.string.result_font_size),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            if (blocks.isNotEmpty()) {
                IconButton(onClick = {
                    val manager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    manager?.print(
                        context.getString(R.string.result_print_job),
                        ResultPrintAdapter(context, result, blocks),
                        PrintAttributes.Builder().build(),
                    )
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = stringResource(R.string.result_print),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = !readerSideBySide,
                    onClick = {
                        readerSideBySide = false
                        prefs.resultSideBySide = false
                    },
                    label = { Text(stringResource(R.string.result_layout_stacked)) },
                )
                FilterChip(
                    selected = readerSideBySide,
                    onClick = {
                        readerSideBySide = true
                        prefs.resultSideBySide = true
                    },
                    label = { Text(stringResource(R.string.result_layout_side_by_side)) },
                )
            }
            OutlinedTextField(
                value = readerQuery,
                onValueChange = { readerQuery = it },
                label = { Text(stringResource(R.string.result_search_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
            val visibleBlocks = if (readerQuery.isBlank()) {
                blocks
            } else {
                blocks.filter {
                    it.original.contains(readerQuery.trim(), ignoreCase = true) ||
                        it.translated.contains(readerQuery.trim(), ignoreCase = true)
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (visibleBlocks.isEmpty()) {
                    Text(
                        text = stringResource(R.string.result_no_search_matches),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                visibleBlocks.forEach { block ->
                    if (readerSideBySide) {
                        val highlighted = selected?.id == block.id
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ReaderSideCard(
                                label = stringResource(R.string.result_original_label),
                                text = block.original,
                                highlighted = highlighted,
                                fontScale = fontScale,
                                direction = sourceDirection,
                                modifier = Modifier.weight(1f),
                                onClick = { selected = block },
                            )
                            ReaderSideCard(
                                label = stringResource(R.string.result_translation_label),
                                text = block.translated,
                                highlighted = highlighted,
                                fontScale = fontScale,
                                direction = targetDirection,
                                bold = true,
                                modifier = Modifier.weight(1f),
                                onClick = { selected = block },
                            )
                        }
                    } else {
                        val description = localizedBlockDescription(block, localeTag)
                        val blockActions = blockAccessibilityActions(
                            block = block,
                            context = context,
                            blocks = blocks,
                            translator = translator,
                            direction = result.direction,
                            editHistory = editHistory,
                            onBlocksChanged = { updated -> blocks = updated },
                            copyLabel = copyActionLabel,
                            shareLabel = shareActionLabel,
                            retranslateLabel = retranslateActionLabel,
                        )
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics {
                                    contentDescription = description
                                    customActions = blockActions
                                }
                                .clickable { selected = block },
                            shape = RoundedCornerShape(18.dp),
                            border = if (selected?.id == block.id) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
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
                                CompositionLocalProvider(LocalLayoutDirection provides sourceDirection) {
                                    SelectionContainer {
                                        Text(
                                            text = block.original,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp * fontScale),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.result_translation_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides targetDirection) {
                                    SelectionContainer {
                                        Text(
                                            text = block.translated,
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp * fontScale),
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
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
                                val description = localizedBlockDescription(block, localeTag)
                                val blockActions = blockAccessibilityActions(
                                    block = block,
                                    context = context,
                                    blocks = blocks,
                                    translator = translator,
                                    direction = result.direction,
                                    editHistory = editHistory,
                                    onBlocksChanged = { updated -> blocks = updated },
                                    copyLabel = copyActionLabel,
                                    shareLabel = shareActionLabel,
                                    retranslateLabel = retranslateActionLabel,
                                )
                                Surface(
                                    modifier = Modifier
                                        .offset(x = cardOffsetX, y = cardOffsetY)
                                        .width(cardWidth)
                                        .heightIn(min = cardHeight)
                                        .semantics {
                                            contentDescription = description
                                            customActions = blockActions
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
                                    CompositionLocalProvider(LocalLayoutDirection provides targetDirection) {
                                        Text(
                                            text = block.translated,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp * fontScale),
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
                    CompositionLocalProvider(LocalLayoutDirection provides sourceDirection) {
                        Text(
                            text = block.original,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            editText = block.original
                            editing = true
                            editFailed = false
                        }) {
                            Text(stringResource(R.string.result_edit_ocr))
                        }
                        TextButton(onClick = {
                            val outcome = translator.translate(block.original, result.direction)
                            when (outcome) {
                                is com.tarjomak.app.translate.TranslationOutcome.Success -> {
                                    editHistory.push(blocks)
                                    val updated = blocks.map {
                                        if (it.id == block.id) {
                                            it.copy(translated = outcome.translatedText, needsReview = outcome.needsReview)
                                        } else {
                                            it
                                        }
                                    }
                                    blocks = updated
                                    selected = updated.firstOrNull { it.id == block.id }
                                    editFailed = false
                                }
                                is com.tarjomak.app.translate.TranslationOutcome.Failure -> editFailed = true
                            }
                        }) {
                            Text(stringResource(R.string.result_retranslate))
                        }
                        TextButton(onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${block.original}\n\n${block.translated}")
                            }
                            context.startActivity(Intent.createChooser(intent, context.getString(R.string.text_share)))
                        }) {
                            Text(stringResource(R.string.text_share))
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.result_translation_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                CompositionLocalProvider(LocalLayoutDirection provides targetDirection) {
                    Text(
                        text = block.translated,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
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
                if (editFailed && !editing) {
                    Text(
                        text = stringResource(R.string.result_edit_failed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Spacer(Modifier.height(2.dp))
                val percent = AccessibilityPolicy.confidencePercent(block.confidence)
                val localizedPercent = LocalizedFormatting.formatNumber(percent.toLong(), localeTag)
                Text(
                    text = stringResource(R.string.result_confidence, localizedPercent),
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
