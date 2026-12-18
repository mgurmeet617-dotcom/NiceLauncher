package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppEntry
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.IconStylePreset

fun iconShapeFor(style: IconShapeStyle): Shape = when (style) {
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(30)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.ROUNDED -> RoundedCornerShape(14.dp)
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 14,
        bottomStartPercent = 50
    )
    IconShapeStyle.CUT_CORNER -> CutCornerShape(14.dp)
}

fun iconDpFor(size: IconSizeOption): Dp = when (size) {
    IconSizeOption.COMPACT -> 46.dp
    IconSizeOption.STANDARD -> 54.dp
    IconSizeOption.LARGE -> 62.dp
}

@Composable
fun StyledIconContainer(
    iconShape: IconShapeStyle,
    iconStyle: IconStylePreset,
    size: Dp,
    content: @Composable (ColorFilter?) -> Unit
) {
    val shape = iconShapeFor(iconShape)
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val outerModifier = when (iconStyle) {
        IconStylePreset.ORIGINAL -> Modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))

        IconStylePreset.NEON_GLOW -> Modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = accent,
                spotColor = accent
            )
            .clip(shape)
            .background(Color(0xFF0A1224))
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(accent, secondary, accent)),
                shape = shape
            )
            .padding(3.dp)
            .clip(shape)

        IconStylePreset.GLASS_FROST -> Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
                )
            )
            .border(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.58f), Color.White.copy(alpha = 0.14f))
                ),
                shape = shape
            )
            .padding(3.5.dp)
            .clip(shape)

        IconStylePreset.MONOCHROME_TINT -> Modifier
            .size(size)
            .clip(shape)
            .background(accent.copy(alpha = 0.22f))
            .border(1.5.dp, accent.copy(alpha = 0.72f), shape)
            .padding(4.dp)
            .clip(shape)

        IconStylePreset.LUXURY_GOLD -> Modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = shape)
            .clip(shape)
            .background(Color(0xFF14110B))
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    listOf(Color(0xFFFFE082), Color(0xFFD97706), Color(0xFFFEF08A))
                ),
                shape = shape
            )
            .padding(3.dp)
            .clip(shape)
    }

    val colorFilter = when (iconStyle) {
        IconStylePreset.MONOCHROME_TINT -> ColorFilter.tint(accent.copy(alpha = 0.85f), BlendMode.SrcAtop)
        else -> null
    }

    Box(modifier = outerModifier, contentAlignment = Alignment.Center) {
        content(colorFilter)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: AppEntry,
    loadIcon: suspend (AppEntry) -> ImageBitmap?,
    iconShape: IconShapeStyle,
    iconStyle: IconStylePreset = IconStylePreset.GLASS_FROST,
    iconSize: IconSizeOption,
    showLabel: Boolean,
    onWallpaperText: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "app_icon_scale"
    )

    var iconBitmap by remember(app.componentKey) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(app.componentKey) {
        iconBitmap = loadIcon(app)
    }

    val iconDp = iconDpFor(iconSize)

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(bounded = true),
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag("app_tile_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StyledIconContainer(
            iconShape = iconShape,
            iconStyle = iconStyle,
            size = iconDp
        ) { colorFilter ->
            val bmp = iconBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = app.label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    shadow = if (onWallpaperText) {
                        Shadow(
                            color = Color.Black.copy(alpha = 0.78f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 5f
                        )
                    } else null
                ),
                color = if (onWallpaperText) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
