package com.tarjomak.app.ui.ds2

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tarjomak.app.ui.theme.LocalReducedMotion
import com.tarjomak.app.ui.theme.TarjomakMotionV2
import com.tarjomak.app.ui.theme.TarjomakSprings
import com.tarjomak.app.ui.theme.cardPressScaleFor
import com.tarjomak.app.ui.theme.pressScaleFor

enum class DsButtonKind { PRIMARY, SECONDARY, TONAL, TEXT }

/**
 * Design system 2.0 button: spring press scale, ripple from touch point, loading morph,
 * success check morph, subtle one-shot error shake, disabled semantics. All animation is
 * interruptible and reduced-motion safe.
 */
@Composable
fun DsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: DsButtonKind = DsButtonKind.PRIMARY,
    enabled: Boolean = true,
    loading: Boolean = false,
    success: Boolean = false,
    error: Boolean = false,
    icon: ImageVector? = null,
) {
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed && enabled && !reduced -> TarjomakMotionV2.PRESS_SCALE
            else -> 1f
        },
        animationSpec = spring(
            stiffness = TarjomakSprings.Standard.stiffness,
            dampingRatio = TarjomakSprings.Standard.dampingRatio,
        ),
        label = "ds2-press-scale",
    )
    val shake = remember { Animatable(0f) }
    val trigger by rememberUpdatedState(error)
    LaunchedEffect(trigger) {
        if (trigger && !reduced) {
            shake.snapTo(0f)
            shake.animateTo(7f, tween(TarjomakMotionV2.INSTANT_MS))
            shake.animateTo(-7f, tween(TarjomakMotionV2.INSTANT_MS))
            shake.animateTo(0f, tween(TarjomakMotionV2.INSTANT_MS))
        } else {
            shake.snapTo(0f)
        }
    }
    val palette = MaterialTheme.colorScheme
    val container = when (kind) {
        DsButtonKind.PRIMARY -> palette.primary
        DsButtonKind.SECONDARY -> palette.surface
        DsButtonKind.TONAL -> palette.secondaryContainer
        DsButtonKind.TEXT -> Color.Transparent
    }
    val content = when (kind) {
        DsButtonKind.PRIMARY -> palette.onPrimary
        DsButtonKind.SECONDARY -> palette.onSurface
        DsButtonKind.TONAL -> palette.onSecondaryContainer
        DsButtonKind.TEXT -> palette.primary
    }
    val contentAlpha = if (enabled) 1f else 0.45f
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = shake.value
                alpha = contentAlpha
            }
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(20.dp),
        color = container,
        contentColor = content,
        border = if (kind == DsButtonKind.SECONDARY) {
            androidx.compose.foundation.BorderStroke(1.dp, palette.outline.copy(alpha = 0.55f))
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    enabled = enabled && !loading,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = content,
                    )
                    Spacer(Modifier.width(10.dp))
                }
                success -> {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
                icon != null -> {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun DsCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null && !reduced) cardPressScaleFor(false) else 1f,
        animationSpec = spring(
            stiffness = TarjomakSprings.Gentle.stiffness,
            dampingRatio = TarjomakSprings.Gentle.dampingRatio,
        ),
        label = "ds2-card-scale",
    )
    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(24.dp),
    ) {
        content()
    }
}

@Composable
fun DsChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) TarjomakMotionV2.PRESS_SCALE else 1f,
        animationSpec = spring(
            stiffness = TarjomakSprings.Standard.stiffness,
            dampingRatio = TarjomakSprings.Standard.dampingRatio,
        ),
        label = "ds2-chip-scale",
    )
    val palette = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(50),
        color = if (selected) palette.primary else palette.surfaceVariant,
        contentColor = if (selected) palette.onPrimary else palette.onSurfaceVariant,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    heightDp: Int = 84,
) {
    val reduced = LocalReducedMotion.current
    val palette = MaterialTheme.colorScheme
    val brush = if (reduced) {
        null
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val shift by transition.animateFloat(
            initialValue = -1f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(tween(1100)),
            label = "shimmer-shift",
        )
        androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(
                palette.surfaceVariant,
                palette.surface,
                palette.surfaceVariant,
            ),
            start = androidx.compose.ui.geometry.Offset(shift * 300f, 0f),
            end = androidx.compose.ui.geometry.Offset(shift * 300f + 220f, 120f),
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(if (brush != null) Modifier.background(brush) else Modifier.background(palette.surfaceVariant)),
    )
}
