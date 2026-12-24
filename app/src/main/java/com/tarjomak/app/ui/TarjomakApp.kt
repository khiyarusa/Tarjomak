package com.tarjomak.app.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.data.GlossaryStore
import com.tarjomak.app.data.HistoryStore
import com.tarjomak.app.data.JobJournal
import com.tarjomak.app.data.JobRecord
import com.tarjomak.app.performance.DevicePerformance
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.importer.ClipboardImporter
import com.tarjomak.app.importer.DecodedImage
import com.tarjomak.app.importer.ImportFailure
import com.tarjomak.app.importer.ImportLoadResult
import com.tarjomak.app.importer.ImageImporter
import com.tarjomak.app.importer.ShareImport
import com.tarjomak.app.ocr.MlKitLatinEngine
import com.tarjomak.app.ocr.OcrImageInput
import com.tarjomak.app.ocr.OcrOutcome
import com.tarjomak.app.ocr.OcrQualityPolicy
import com.tarjomak.app.ocr.OcrResult
import com.tarjomak.app.quick.AppCommand
import com.tarjomak.app.translate.EnFaTranslator
import com.tarjomak.app.translate.FaEnTranslator
import com.tarjomak.app.translate.GlossaryHookTerm
import com.tarjomak.app.translate.PipelineEvent
import com.tarjomak.app.translate.PipelineInput
import com.tarjomak.app.translate.PipelineSegment
import com.tarjomak.app.translate.TranslatedSegment
import com.tarjomak.app.translate.TranslationDirection
import com.tarjomak.app.translate.TranslationPipeline
import com.tarjomak.app.ui.result.ResultBlockUi
import com.tarjomak.app.ui.result.ResultData
import com.tarjomak.app.ui.ds2.ComponentGalleryScreen
import com.tarjomak.app.ui.ds2.DsButton
import com.tarjomak.app.ui.ds2.DsCard
import com.tarjomak.app.ui.ds2.ShimmerBox
import com.tarjomak.app.ui.online.OnlineProvidersScreen
import com.tarjomak.app.ui.result.ResultScreen
import com.tarjomak.app.ui.navigation.AppDestination
import com.tarjomak.app.ui.theme.LocalLightMode
import com.tarjomak.app.ui.theme.LocalReducedMotion
import com.tarjomak.app.ui.theme.TarjomakTheme
import com.tarjomak.app.ui.theme.motionDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TarjomakApp(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    reducedMotion: Boolean,
    onReducedMotionChange: (Boolean) -> Unit,
    onboardingDone: Boolean,
    onOnboardingDone: () -> Unit,
    onReplayOnboarding: () -> Unit,
    direction: TranslationDirection = TranslationDirection.EN_FA,
    onDirectionChange: (TranslationDirection) -> Unit = {},
    highContrast: Boolean = false,
    onHighContrastChange: (Boolean) -> Unit = {},
    lightMode: Boolean = false,
    externalImport: ShareImport? = null,
    onExternalImportConsumed: () -> Unit = {},
    command: AppCommand = AppCommand.NONE,
    onCommandConsumed: () -> Unit = {},
) {
    ProvideLocalizedContent(language) {
        TarjomakTheme(
            darkTheme = androidx.compose.foundation.isSystemInDarkTheme(),
            highContrast = highContrast,
            reducedMotion = reducedMotion,
            lightMode = lightMode,
        ) {
            if (!onboardingDone) {
                OnboardingScreen(onDone = onOnboardingDone)
            } else {
                MainShell(
                    language = language,
                    onLanguageChange = onLanguageChange,
                    reducedMotion = reducedMotion,
                    onReducedMotionChange = onReducedMotionChange,
                    onReplayOnboarding = onReplayOnboarding,
                    direction = direction,
                    onDirectionChange = onDirectionChange,
                    highContrast = highContrast,
                    onHighContrastChange = onHighContrastChange,
                    externalImport = externalImport,
                    onExternalImportConsumed = onExternalImportConsumed,
                    command = command,
                    onCommandConsumed = onCommandConsumed,
                )
            }
        }
    }
}

@Composable
private fun MainShell(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    reducedMotion: Boolean,
    onReducedMotionChange: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit,
    direction: TranslationDirection,
    onDirectionChange: (TranslationDirection) -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit,
    externalImport: ShareImport?,
    onExternalImportConsumed: () -> Unit,
    command: AppCommand,
    onCommandConsumed: () -> Unit,
) {
    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var resultScreen by remember { mutableStateOf<ResultData?>(null) }
    var textTranslateOpen by remember { mutableStateOf(false) }
    var cropBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var batchOpen by remember { mutableStateOf(false) }
    var privacyOpen by remember { mutableStateOf(false) }
    var languagePickerOpen by remember { mutableStateOf(false) }
    var galleryOpen by remember { mutableStateOf(false) }
    var onlineOpen by remember { mutableStateOf(false) }
    val reduced = LocalReducedMotion.current
    val enterMs = motionDuration(reduced, 260)

    val activeResult = resultScreen
    if (activeResult != null) {
        ResultScreen(result = activeResult, onClose = { resultScreen = null })
        return
    }
    if (textTranslateOpen) {
        TextTranslateScreen(onClose = { textTranslateOpen = false })
        return
    }
    cropBitmap?.let { bitmap ->
        CropScreen(bitmap = bitmap, direction = direction, onClose = { cropBitmap = null })
        return
    }
    if (batchOpen) {
        BatchScreen(direction = direction, onClose = { batchOpen = false })
        return
    }
    if (privacyOpen) {
        PrivacyDashboardScreen(onClose = { privacyOpen = false })
        return
    }
    if (languagePickerOpen) {
        com.tarjomak.app.ui.language.LanguagePickerScreen(
            direction = direction,
            onClose = { languagePickerOpen = false },
        )
        return
    }
    if (galleryOpen) {
        ComponentGalleryScreen(onClose = { galleryOpen = false })
        return
    }
    if (onlineOpen) {
        OnlineProvidersScreen(onClose = { onlineOpen = false })
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            TarjomakBottomBar(current = destination, onSelect = { destination = it })
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AnimatedContent(
                targetState = destination,
                label = "main-destination",
                transitionSpec = {
                    (fadeIn(tween(enterMs)) + scaleIn(
                        initialScale = if (reduced) 1f else 0.97f,
                        animationSpec = tween(enterMs),
                    )) togetherWith fadeOut(tween(motionDuration(reduced, 120)))
                },
            ) { target ->
                when (target) {
                    AppDestination.HOME -> HomeScreen(
                        direction = direction,
                        onDirectionChange = onDirectionChange,
                        externalImport = externalImport,
                        onExternalImportConsumed = onExternalImportConsumed,
                        onOpenResult = { resultScreen = it },
                        onOpenTextTranslate = { textTranslateOpen = true },
                        onOpenCrop = { cropBitmap = it },
                        command = command,
                        onCommandConsumed = onCommandConsumed,
                    )
                    AppDestination.HISTORY -> HistoryScreen()
                    AppDestination.GLOSSARY -> GlossaryScreen()
                    AppDestination.SETTINGS -> SettingsScreen(
                        language = language,
                        onLanguageChange = onLanguageChange,
                        reducedMotion = reducedMotion,
                        onReducedMotionChange = onReducedMotionChange,
                        onReplayOnboarding = onReplayOnboarding,
                        onOpenPrivacy = { privacyOpen = true },
                        onOpenLanguagePicker = { languagePickerOpen = true },
                        onOpenBatch = { batchOpen = true },
                        onOpenGallery = { galleryOpen = true },
                        onOpenOnline = { onlineOpen = true },
                        highContrast = highContrast,
                        onHighContrastChange = onHighContrastChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjomakBottomBar(
    current: AppDestination,
    onSelect: (AppDestination) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        AppDestination.entries.forEach { destination ->
            val selected = destination == current
            val label = when (destination) {
                AppDestination.HOME -> stringResource(R.string.nav_home)
                AppDestination.HISTORY -> stringResource(R.string.nav_history)
                AppDestination.GLOSSARY -> stringResource(R.string.nav_glossary)
                AppDestination.SETTINGS -> stringResource(R.string.nav_settings)
            }
            val icon = when (destination) {
                AppDestination.HOME -> Icons.Rounded.Home
                AppDestination.HISTORY -> Icons.Rounded.History
                AppDestination.GLOSSARY -> Icons.Rounded.Star
                AppDestination.SETTINGS -> Icons.Rounded.Settings
            }
            val iconScale by animateFloatAsState(
                targetValue = if (selected) 1.12f else 1f,
                animationSpec = spring(stiffness = 380f, dampingRatio = 0.72f),
                label = "nav-icon-scale",
            )
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(destination) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                    )
                },
                label = { Text(label, maxLines = 1) },
                alwaysShowLabel = true,
            )
        }
    }
}

private sealed interface ImportUiState {
    data object Idle : ImportUiState
    data object Loading : ImportUiState
    data class ImageReady(val image: DecodedImage) : ImportUiState
    data class TextReady(val text: String) : ImportUiState
    data class Error(@StringRes val titleRes: Int, @StringRes val bodyRes: Int) : ImportUiState
}

private enum class RetryAction { NONE, PICK, CLIPBOARD }

private sealed interface OcrUiState {
    data object Idle : OcrUiState
    data object Loading : OcrUiState
    data class Done(val result: OcrResult) : OcrUiState
    data object NoText : OcrUiState
    data object Failed : OcrUiState
}

@Composable
private fun HomeScreen(
    direction: TranslationDirection,
    onDirectionChange: (TranslationDirection) -> Unit,
    externalImport: ShareImport?,
    onExternalImportConsumed: () -> Unit,
    onOpenResult: (ResultData) -> Unit,
    onOpenTextTranslate: () -> Unit,
    onOpenCrop: (Bitmap) -> Unit,
    command: AppCommand,
    onCommandConsumed: () -> Unit,
) {
    val reduced = LocalReducedMotion.current
    val lightMode = LocalLightMode.current
    val palette = MaterialTheme.colorScheme
    val context = LocalContext.current
    var importState by remember { mutableStateOf<ImportUiState>(ImportUiState.Idle) }
    var ocrState by remember { mutableStateOf<OcrUiState>(OcrUiState.Idle) }
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var retryAction by remember { mutableStateOf(RetryAction.NONE) }
    var resultData by remember { mutableStateOf<ResultData?>(null) }
    var translationProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var resumedFromJournal by remember { mutableStateOf(false) }
    var runId by remember { mutableIntStateOf(0) }
    var showMoreTools by remember { mutableStateOf(false) }
    val ocrEngine = remember { MlKitLatinEngine() }
    val profile = remember { DevicePerformance.currentProfile(context) }
    val directionKey = "${direction.sourceLang}->${direction.targetLang}"
    val glossaryTerms = remember(directionKey, context) {
        GlossaryStore(context).all()
            .filter { it.direction.isBlank() || it.direction == "any" || it.direction == directionKey }
            .map { GlossaryHookTerm(it.source, it.target, it.caseSensitive) }
    }
    DisposableEffect(ocrEngine) {
        onDispose { ocrEngine.close() }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            retryAction = RetryAction.PICK
            pendingUri = uri
        }
    }
    val launchPicker: () -> Unit = {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    val pasteClipboard: () -> Unit = {
        val payload = ClipboardImporter.read(context)
        when {
            payload?.uri != null -> {
                retryAction = RetryAction.PICK
                pendingUri = payload.uri
            }
            payload?.text != null -> {
                retryAction = RetryAction.NONE
                importState = ImportUiState.TextReady(payload.text)
            }
            else -> {
                retryAction = RetryAction.CLIPBOARD
                importState = ImportUiState.Error(
                    R.string.import_clipboard_empty_title,
                    R.string.import_clipboard_empty_body,
                )
            }
        }
    }

    LaunchedEffect(command) {
        when (command) {
            AppCommand.IMPORT_IMAGE -> launchPicker()
            AppCommand.TRANSLATE_TEXT -> pasteClipboard()
            AppCommand.TOGGLE_SUGGESTIONS, AppCommand.NONE -> Unit
        }
        if (command != AppCommand.NONE) onCommandConsumed()
    }

    LaunchedEffect(externalImport) {
        if (externalImport == null && pendingUri == null) {
            val record = JobJournal(context).load()
            if (record != null && record.imageUri.isNotBlank()) {
                resumedFromJournal = true
                pendingUri = Uri.parse(record.imageUri)
            }
        }
    }

    LaunchedEffect(externalImport) {
        val incoming = externalImport ?: return@LaunchedEffect
        when {
            incoming.uri != null -> {
                retryAction = RetryAction.PICK
                pendingUri = incoming.uri
            }
            incoming.text != null -> {
                retryAction = RetryAction.NONE
                importState = ImportUiState.TextReady(incoming.text)
            }
        }
        onExternalImportConsumed()
    }

    LaunchedEffect(pendingUri, runId) {
        val uri = pendingUri ?: return@LaunchedEffect
        importState = ImportUiState.Loading
        ocrState = OcrUiState.Idle
        resultData = null
        translationProgress = null
        JobJournal(context).save(
            JobRecord(
                id = java.util.UUID.randomUUID().toString(),
                imageUri = uri.toString(),
                direction = direction.name,
                stage = "processing",
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
        val result = withContext(Dispatchers.IO) {
            ImageImporter.load(context, uri, profile.maxOcrLongEdge)
        }
        when (result) {
            is ImportLoadResult.Success -> {
                retryAction = RetryAction.NONE
                importState = ImportUiState.ImageReady(result.image)
                ocrState = OcrUiState.Loading
                val outcome = ocrEngine.recognize(
                    OcrImageInput(
                        bitmap = result.image.bitmap,
                        width = result.image.bitmap.width,
                        height = result.image.bitmap.height,
                    ),
                )
                when (outcome) {
                    is OcrOutcome.Success -> {
                        if (outcome.result.isEmpty) {
                            ocrState = OcrUiState.NoText
                        } else {
                            ocrState = OcrUiState.Done(outcome.result)
                            val blocks = outcome.result.blocks.filter { it.text.isNotBlank() }
                            val translator = if (direction == TranslationDirection.FA_EN) FaEnTranslator() else EnFaTranslator()
                            val pipeline = TranslationPipeline()
                            val pipelineInput = PipelineInput(
                                segments = blocks.mapIndexed { idx, block -> PipelineSegment("b$idx", block.text) },
                                direction = direction,
                                imageHash = uri.toString(),
                                ocrVersion = outcome.result.engineVersion,
                                modelVersion = direction.packId ?: "demo",
                                glossary = glossaryTerms,
                            )
                            translationProgress = 0 to blocks.size
                            val translatedById = mutableMapOf<String, TranslatedSegment>()
                            pipeline.run(pipelineInput, translator).collect { event ->
                                if (event is PipelineEvent.SegmentTranslated) {
                                    translatedById[event.segment.id] = event.segment
                                    translationProgress = event.completed to event.total
                                }
                            }
                            val imageBitmap: ImageBitmap = result.image.bitmap.asImageBitmap()
                            val newResult = ResultData(
                                bitmap = imageBitmap,
                                blocks = blocks.mapIndexed { idx, block ->
                                    val translated = translatedById["b$idx"]
                                    ResultBlockUi(
                                        id = "b$idx",
                                        original = block.text,
                                        translated = translated?.translatedText ?: block.text,
                                        box = block.box,
                                        confidence = OcrQualityPolicy.calibrateConfidence(
                                            block.confidence,
                                            outcome.result.engineId,
                                        ),
                                        needsReview = translated?.needsReview ?: true,
                                    )
                                },
                                imageWidth = result.image.bitmap.width,
                                imageHeight = result.image.bitmap.height,
                                direction = direction,
                            )
                            resultData = newResult
                            JobJournal(context).clear()
                            resumedFromJournal = false
                            val settings = SettingsStore(context)
                            if (settings.historyEnabled) {
                                val itemId = java.util.UUID.randomUUID().toString()
                                var imageRef: String? = null
                                if (settings.saveImagesInHistory) {
                                    imageRef = withContext(Dispatchers.IO) {
                                        try {
                                            val dir = java.io.File(context.filesDir, "history_images").apply { mkdirs() }
                                            val imageFile = java.io.File(dir, "$itemId.png")
                                            imageFile.outputStream().use { out ->
                                                result.image.bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, out)
                                            }
                                            imageFile.absolutePath
                                        } catch (_: Exception) {
                                            null
                                        }
                                    }
                                }
                                withContext(Dispatchers.IO) {
                                    HistoryStore(context).add(
                                        originalText = blocks.joinToString("\n") { it.text },
                                        translatedText = newResult.blocks.joinToString("\n") { it.translated },
                                        direction = direction.name,
                                        ocrVersion = outcome.result.engineVersion,
                                        modelVersion = direction.packId ?: "demo",
                                        imageRef = imageRef,
                                        id = itemId,
                                    )
                                }
                            }
                        }
                    }
                    is OcrOutcome.Failure -> ocrState = OcrUiState.Failed
                }
            }
            is ImportLoadResult.Failure -> {
                JobJournal(context).clear()
                resumedFromJournal = false
                retryAction = RetryAction.PICK
                importState = if (result.reason == ImportFailure.TOO_LARGE) {
                    ImportUiState.Error(R.string.import_too_large_title, R.string.import_too_large_body)
                } else {
                    ImportUiState.Error(R.string.import_error_title, R.string.import_error_body)
                }
            }
        }
        pendingUri = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            palette.primary,
                            palette.primary.copy(alpha = 0.82f),
                            palette.secondary.copy(alpha = 0.9f),
                        ),
                    ),
                )
                .padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.onPrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = palette.onPrimary,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.onPrimary,
                    )
                }
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.onPrimary,
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onPrimary.copy(alpha = 0.9f),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.secondaryContainer,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        onDirectionChange(
                            if (direction == TranslationDirection.EN_FA) {
                                TranslationDirection.FA_EN
                            } else {
                                TranslationDirection.EN_FA
                            },
                        )
                    },
            ) {
                Text(
                    text = stringResource(
                        if (direction == TranslationDirection.FA_EN) {
                            R.string.direction_fa_en
                        } else {
                            R.string.direction_en_fa
                        },
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.surfaceVariant,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(R.string.pack_status_missing),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        DsButton(
            text = stringResource(R.string.action_translate_screenshot),
            onClick = launchPicker,
            icon = Icons.Rounded.Translate,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PhotoLibrary,
                label = stringResource(R.string.action_pick_image),
                onClick = launchPicker,
            )
            ActionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.TextFields,
                label = stringResource(R.string.action_translate_text),
                onClick = onOpenTextTranslate,
            )
        }

        TextButton(
            onClick = { showMoreTools = !showMoreTools },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(if (showMoreTools) R.string.home_less_tools else R.string.home_more_tools))
        }
        if (showMoreTools) {
            TextButton(
                onClick = pasteClipboard,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.ContentPaste, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_paste_clipboard))
            }
        }

        ImportStatusCard(
            state = importState,
            retryAction = retryAction,
            onChooseAnother = launchPicker,
            onPasteAgain = pasteClipboard,
            scanning = ocrState is OcrUiState.Loading,
        )

        val busy = importState is ImportUiState.Loading ||
            ocrState is OcrUiState.Loading ||
            (translationProgress?.let { it.first < it.second } == true)
        if (busy) {
            OutlinedButton(
                onClick = {
                    runId += 1
                    pendingUri = null
                    importState = ImportUiState.Idle
                    ocrState = OcrUiState.Idle
                    resultData = null
                    translationProgress = null
                    resumedFromJournal = false
                    JobJournal(context).clear()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.action_cancel_processing))
            }
        }

        if (resumedFromJournal) {
            Text(
                text = stringResource(R.string.recovery_resuming),
                style = MaterialTheme.typography.bodySmall,
                color = palette.primary,
            )
        }
        OcrStatusCard(state = ocrState)

        val readyImage = (importState as? ImportUiState.ImageReady)?.image
        if (readyImage != null) {
            OutlinedButton(
                onClick = { onOpenCrop(readyImage.bitmap) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.action_crop_region))
            }
        }

        val progress = translationProgress
        if (progress != null) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (progress.first < progress.second) {
                            stringResource(R.string.result_translating, progress.first, progress.second)
                        } else {
                            stringResource(R.string.result_ready)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onSurface,
                    )
                    val ready = resultData
                    if (ready != null) {
                        Button(
                            onClick = { onOpenResult(ready) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text(stringResource(R.string.result_view))
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_suggestion_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSurface,
                )
                Text(
                    text = stringResource(R.string.home_suggestion_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = palette.outline,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.home_suggestion_state_off),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.onSurfaceVariant,
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.quality_note),
            style = MaterialTheme.typography.bodySmall,
            color = palette.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        if (lightMode) {
            Text(
                text = stringResource(R.string.perf_light_mode),
                style = MaterialTheme.typography.labelSmall,
                color = palette.primary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        if (reduced) {
            // Static header path already avoids ambient motion; no extra work.
            Spacer(Modifier.height(0.dp))
        }
    }
}

@Composable
private fun ImportStatusCard(
    state: ImportUiState,
    retryAction: RetryAction,
    onChooseAnother: () -> Unit,
    onPasteAgain: () -> Unit,
    scanning: Boolean = false,
) {
    val palette = MaterialTheme.colorScheme
    when (state) {
        ImportUiState.Idle -> Unit
        ImportUiState.Loading -> Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surfaceVariant),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                Text(
                    text = stringResource(R.string.import_processing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurfaceVariant,
                )
            }
        }
        is ImportUiState.ImageReady -> Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.import_ready_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSurface,
                )
                Box {
                    Image(
                        bitmap = state.image.bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.import_preview_description),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit,
                    )
                    if (scanning) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                        )
                    }
                }
                Text(
                    text = stringResource(
                        R.string.import_ready_detail,
                        state.image.bitmap.width,
                        state.image.bitmap.height,
                        state.image.sampleSize,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                )
                if (state.image.rotationDegrees != 0) {
                    Text(
                        text = stringResource(R.string.import_rotated_detail, state.image.rotationDegrees),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.onSurfaceVariant,
                    )
                }
            }
        }
        is ImportUiState.TextReady -> Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.import_text_ready_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSurface,
                )
                Text(
                    text = stringResource(R.string.import_text_ready_detail, state.text.length),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                )
                Text(
                    text = state.text.take(240),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurface,
                    maxLines = 4,
                )
            }
        }
        is ImportUiState.Error -> Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.errorContainer),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(state.titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onErrorContainer,
                )
                Text(
                    text = stringResource(state.bodyRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onErrorContainer,
                )
                if (retryAction != RetryAction.NONE) {
                    OutlinedButton(
                        onClick = {
                            if (retryAction == RetryAction.PICK) onChooseAnother() else onPasteAgain()
                        },
                    ) {
                        Text(
                            stringResource(
                                if (retryAction == RetryAction.PICK) R.string.action_choose_another
                                else R.string.action_paste_again,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OcrStatusCard(state: OcrUiState) {
    val palette = MaterialTheme.colorScheme
    when (state) {
        OcrUiState.Idle -> Unit
        OcrUiState.Loading -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ShimmerBox(heightDp = 56)
            Text(
                text = stringResource(R.string.ocr_processing),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onSurfaceVariant,
            )
        }
        is OcrUiState.Done -> Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.ocr_result_summary, state.result.blocks.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onSurface,
                )
                Text(
                    text = state.result.blocks.take(3).joinToString(" · ") { it.text.trim() }.take(160),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceVariant,
                    maxLines = 3,
                )
            }
        }
        OcrUiState.NoText -> StatusInfoCard(
            title = stringResource(R.string.ocr_no_text_title),
            body = stringResource(R.string.ocr_no_text_body),
            isError = false,
        )
        OcrUiState.Failed -> StatusInfoCard(
            title = stringResource(R.string.ocr_failed_title),
            body = stringResource(R.string.ocr_failed_body),
            isError = true,
        )
    }
}

@Composable
private fun StatusInfoCard(title: String, body: String, isError: Boolean) {
    val palette = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) palette.errorContainer else palette.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isError) palette.onErrorContainer else palette.onSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) palette.onErrorContainer else palette.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ActionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    DsCard(
        modifier = modifier.heightIn(min = 96.dp),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    reducedMotion: Boolean,
    onReducedMotionChange: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenBatch: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenOnline: () -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val settingsStore = remember { SettingsStore(context) }
    var historyEnabled by remember { mutableStateOf(settingsStore.historyEnabled) }
    var saveImages by remember { mutableStateOf(settingsStore.saveImagesInHistory) }
    var biometricLock by remember { mutableStateOf(settingsStore.biometricLock) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        SectionTitle(stringResource(R.string.settings_language_and_translation))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                AppLanguage.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onLanguageChange(option) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = option == language,
                            onClick = { onLanguageChange(option) },
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(option.labelRes),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.settings_russian_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        OutlinedButton(
            onClick = onOpenLanguagePicker,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(stringResource(R.string.settings_all_languages))
        }

        SectionTitle(stringResource(R.string.settings_appearance))
        Card(shape = RoundedCornerShape(24.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_reduced_motion),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.settings_reduced_motion_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = reducedMotion, onCheckedChange = onReducedMotionChange)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_high_contrast),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.settings_high_contrast_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = highContrast, onCheckedChange = onHighContrastChange)
            }
        }

        SectionTitle(stringResource(R.string.settings_privacy))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_privacy_history), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.settings_history_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = historyEnabled, onCheckedChange = {
                        historyEnabled = it
                        settingsStore.historyEnabled = it
                    })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_save_images), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.settings_save_images_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = saveImages,
                        enabled = historyEnabled,
                        onCheckedChange = {
                            saveImages = it
                            settingsStore.saveImagesInHistory = it
                        },
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_biometric), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.settings_biometric_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = biometricLock,
                        enabled = historyEnabled,
                        onCheckedChange = {
                            biometricLock = it
                            settingsStore.biometricLock = it
                        },
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onOpenPrivacy,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(stringResource(R.string.settings_privacy_dashboard))
        }

        PackSettingsSection()

        ScreenshotSettingsSection()

        OutlinedButton(
            onClick = onReplayOnboarding,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(18.dp),
        ) {
            Icon(Icons.Rounded.ArrowForward, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.settings_replay_onboarding))
        }

        SectionTitle(stringResource(R.string.settings_advanced))
        OutlinedButton(
            onClick = onOpenBatch,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(stringResource(R.string.action_batch_import))
        }
        OutlinedButton(
            onClick = onOpenGallery,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(stringResource(R.string.settings_component_gallery))
        }
        OutlinedButton(
            onClick = onOpenOnline,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(stringResource(R.string.settings_online_providers))
        }

        SectionTitle(stringResource(R.string.settings_about))
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_about_version),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.quality_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = stringResource(R.string.about_creator),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun OnboardingScreen(onDone: () -> Unit) {
    var page by rememberSaveable { mutableStateOf(0) }
    val reduced = LocalReducedMotion.current
    val pages = listOf(
        OnboardingPage(
            icon = Icons.Rounded.CheckCircle,
            title = stringResource(R.string.onboarding_title_offline),
            body = stringResource(R.string.onboarding_body_offline),
        ),
        OnboardingPage(
            icon = Icons.Rounded.PhotoLibrary,
            title = stringResource(R.string.onboarding_title_suggestion),
            body = stringResource(R.string.onboarding_body_suggestion),
        ),
        OnboardingPage(
            icon = Icons.Rounded.Translate,
            title = stringResource(R.string.onboarding_title_sample),
            body = stringResource(R.string.onboarding_body_sample),
        ),
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    ),
                ),
            )
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDone) {
                    Text(stringResource(R.string.onboarding_skip))
                }
            }

            AnimatedContent(
                targetState = page,
                label = "onboarding-page",
                transitionSpec = {
                    (fadeIn(tween(motionDuration(reduced, 280))) + scaleIn(
                        initialScale = if (reduced) 1f else 0.94f,
                        animationSpec = tween(motionDuration(reduced, 280)),
                    )) togetherWith fadeOut(tween(motionDuration(reduced, 140)))
                },
            ) { index ->
                val item = pages[index]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(54.dp),
                        )
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = item.body,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pages.indices.forEach { index ->
                        val selected = index == page
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (selected) 26.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                ),
                        )
                    }
                }
                DsButton(
                    text = stringResource(
                        if (page == pages.lastIndex) R.string.onboarding_start else R.string.onboarding_next,
                    ),
                    onClick = {
                        if (page == pages.lastIndex) {
                            onDone()
                        } else {
                            page += 1
                        }
                    },
                    icon = Icons.Rounded.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private data class OnboardingPage(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val body: String,
)
