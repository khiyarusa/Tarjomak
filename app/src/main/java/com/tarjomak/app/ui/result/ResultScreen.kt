package com.tarjomak.app.ui.result

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.ocr.NormalizedBox
import com.tarjomak.app.translate.TranslationDirection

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(result: ResultData, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    var selected by remember { mutableStateOf<ResultBlockUi?>(null) }
    var scale by remember { mutableStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val aspect = if (result.imageHeight > 0) result.imageWidth.toFloat() / result.imageHeight else 1f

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
        }
        Text(
            text = stringResource(R.string.result_tap_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (result.blocks.isEmpty()) {
                Text(
                    text = stringResource(R.string.result_no_text),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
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
                    Image(
                        bitmap = result.bitmap,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds,
                    )
                    result.blocks.forEach { block ->
                        val cardOffsetX = maxWidth * block.box.x
                        val cardOffsetY = maxHeight * block.box.y
                        val cardWidth = (maxWidth * block.box.width).coerceAtLeast(52.dp)
                        val cardHeight = (maxHeight * block.box.height).coerceAtLeast(30.dp)
                        Surface(
                            modifier = Modifier
                                .offset(x = cardOffsetX, y = cardOffsetY)
                                .width(cardWidth)
                                .heightIn(min = cardHeight)
                                .clickable { selected = block },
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
                Text(
                    text = block.original,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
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
