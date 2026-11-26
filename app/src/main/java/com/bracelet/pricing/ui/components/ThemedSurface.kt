package com.bracelet.pricing.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.ui.theme.BackgroundRenderStyle
import com.bracelet.pricing.ui.theme.CardRenderStyle
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.ui.theme.OklchBrush
import com.bracelet.pricing.ui.theme.ThemeVisualSpec

/**
 * Dynamic viewport scroll parallax offset in pixels shared from active scrolling lists
 * to gently shift background aurora orbs and textures for depth.
 */
val LocalScrollParallaxPx = compositionLocalOf { 0f }

/**
 * Full-screen themed canvas rendering the active theme's bespoke backdrop using:
 * - **OKLCH Gradients** ([OklchBrush]) for vibrant, mud-free perceptual color blending
 * - **Multiply Blending** ([BlendMode.Multiply]) for authentic paper, sketch, and linen textures
 * - **Dynamic Viewport Parallax** ([parallaxOffsetPx]) reacting smoothly to list scrolling
 */
@Composable
fun ThemedBackground(
    modifier: Modifier = Modifier,
    spec: ThemeVisualSpec = LocalThemeVisualSpec.current,
    parallaxOffsetPx: Float = LocalScrollParallaxPx.current,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val shiftY = (parallaxOffsetPx * 0.14f).coerceIn(-120f, 120f)

                when (spec.backgroundStyle) {
                    BackgroundRenderStyle.SOLID -> {
                        drawRect(color = spec.backgroundColors.first())
                    }

                    BackgroundRenderStyle.SOFT_GRADIENT -> {
                        drawRect(brush = OklchBrush.verticalGradient(spec.backgroundColors))
                    }

                    BackgroundRenderStyle.AURORA_GLASS -> {
                        drawRect(
                            brush = OklchBrush.linearGradient(
                                colors = spec.backgroundColors,
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        )
                        // Vibrant OKLCH aurora orbs shifting subtly with viewport scroll parallax
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x9E7C3AED), Color.Transparent),
                                center = Offset(size.width * 0.18f, size.height * 0.16f - shiftY),
                                radius = size.width * 0.65f
                            ),
                            center = Offset(size.width * 0.18f, size.height * 0.16f - shiftY),
                            radius = size.width * 0.65f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x8C14B8A6), Color.Transparent),
                                center = Offset(size.width * 0.86f, size.height * 0.42f + shiftY * 0.7f),
                                radius = size.width * 0.6f
                            ),
                            center = Offset(size.width * 0.86f, size.height * 0.42f + shiftY * 0.7f),
                            radius = size.width * 0.6f
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x7EEC4899), Color.Transparent),
                                center = Offset(size.width * 0.25f, size.height * 0.82f - shiftY * 0.5f),
                                radius = size.width * 0.58f
                            ),
                            center = Offset(size.width * 0.25f, size.height * 0.82f - shiftY * 0.5f),
                            radius = size.width * 0.58f
                        )
                    }

                    BackgroundRenderStyle.Y2K_CYBER -> {
                        drawRect(
                            brush = OklchBrush.linearGradient(
                                colors = spec.backgroundColors,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height)
                            )
                        )
                        val step = 28.dp.toPx()
                        val gridColor = Color(0x286375B8)
                        var x = 0f
                        while (x < size.width) {
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                            x += step
                        }
                        var y = -(shiftY % step)
                        while (y < size.height) {
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                            y += step
                        }
                    }

                    BackgroundRenderStyle.SCRAPBOOK_PAPER -> {
                        drawRect(brush = OklchBrush.verticalGradient(spec.backgroundColors))
                        // Multiply-blended warm craft speckles
                        val dotColor = Color(0x267A5D3B)
                        val step = 22.dp.toPx()
                        var y = step * 0.5f - (shiftY * 0.5f % step)
                        var row = 0
                        while (y < size.height) {
                            var x = if (row % 2 == 0) step * 0.5f else step
                            while (x < size.width) {
                                drawCircle(
                                    color = dotColor,
                                    radius = 1.2.dp.toPx(),
                                    center = Offset(x, y),
                                    blendMode = BlendMode.Multiply
                                )
                                x += step
                            }
                            y += step
                            row++
                        }
                    }

                    BackgroundRenderStyle.PIXEL_GRID -> {
                        drawRect(color = spec.backgroundColors.first())
                        val tile = 16.dp.toPx()
                        val altColor = spec.backgroundColors.last()
                        var row = 0
                        var y = 0f
                        while (y < size.height) {
                            var col = 0
                            var x = 0f
                            while (x < size.width) {
                                if ((row + col) % 2 == 0) {
                                    drawRect(altColor, topLeft = Offset(x, y), size = Size(tile, tile))
                                }
                                x += tile
                                col++
                            }
                            y += tile
                            row++
                        }
                    }

                    BackgroundRenderStyle.SKETCH_DOT_GRID -> {
                        drawRect(color = spec.backgroundColors.first())
                        val step = 18.dp.toPx()
                        val dotColor = Color(0x38475569)
                        var y = step - (shiftY * 0.4f % step)
                        while (y < size.height) {
                            var x = step
                            while (x < size.width) {
                                drawCircle(
                                    color = dotColor,
                                    radius = 1.dp.toPx(),
                                    center = Offset(x, y),
                                    blendMode = BlendMode.Multiply
                                )
                                x += step
                            }
                            y += step
                        }
                        // Multiply-blended drafting margin line
                        val marginX = 20.dp.toPx()
                        drawLine(
                            color = spec.accentDecorationColor,
                            start = Offset(marginX, 0f),
                            end = Offset(marginX, size.height),
                            strokeWidth = 1.dp.toPx(),
                            blendMode = BlendMode.Multiply
                        )
                    }

                    BackgroundRenderStyle.WABI_SABI_LINEN -> {
                        drawRect(brush = OklchBrush.verticalGradient(spec.backgroundColors))
                        val lineColor = Color(0x1A635644)
                        val step = 8.dp.toPx()
                        var y = 0f
                        while (y < size.height) {
                            drawLine(
                                color = lineColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.8.dp.toPx(),
                                blendMode = BlendMode.Multiply
                            )
                            y += step
                        }
                    }
                }
            },
        content = content
    )
}

/**
 * Unified theme-aware card container combining bespoke aesthetic rendering with:
 * - **Dark Mode Depth** top-edge overhead light rim (`spec.topEdgeHighlight`)
 * - **Multiply Blending** ([BlendMode.Multiply]) for paper tape, clay shadows & pencil strokes
 * - **Perceptual Alpha Borders** & **Concentric Radii**
 */
@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    spec: ThemeVisualSpec = LocalThemeVisualSpec.current,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    when (spec.cardStyle) {
        CardRenderStyle.NEO_BRUTALISM -> {
            val offsetPx = 4.dp
            val radius = spec.cardCornerRadius
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(end = offsetPx, bottom = offsetPx)
                    .drawBehind {
                        val off = offsetPx.toPx()
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        drawRoundRect(
                            color = spec.shadowColor,
                            topLeft = Offset(off, off),
                            size = size,
                            cornerRadius = cr
                        )
                    }
            ) {
                Surface(
                    shape = spec.cardShape,
                    color = spec.cardFillColor,
                    border = BorderStroke(spec.cardBorderWidth, spec.cardBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(clickMod)
                ) {
                    Column(content = content)
                }
            }
        }

        CardRenderStyle.PIXEL_ART -> {
            val offsetPx = 4.dp
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(end = offsetPx, bottom = offsetPx)
                    .drawBehind {
                        val off = offsetPx.toPx()
                        drawRect(
                            color = spec.shadowColor,
                            topLeft = Offset(off, off),
                            size = size
                        )
                    }
            ) {
                Surface(
                    shape = spec.cardShape,
                    color = spec.cardFillColor,
                    border = BorderStroke(spec.cardBorderWidth, spec.cardBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            drawContent()
                            val inset = 3.dp.toPx()
                            drawRect(
                                color = spec.highlightColor,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2, size.height - inset * 2),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                        .then(clickMod)
                ) {
                    Column(content = content)
                }
            }
        }

        CardRenderStyle.CLAYMORPHISM -> {
            val radius = spec.cardCornerRadius
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .drawBehind {
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        // Multiply-blended tinted clay outer shadow
                        drawRoundRect(
                            color = spec.shadowColor.copy(alpha = 0.14f),
                            topLeft = Offset(3.dp.toPx(), 6.dp.toPx()),
                            size = size,
                            cornerRadius = cr,
                            blendMode = BlendMode.Multiply
                        )
                        drawRoundRect(
                            color = spec.shadowColor.copy(alpha = 0.22f),
                            topLeft = Offset(1.5.dp.toPx(), 3.dp.toPx()),
                            size = size,
                            cornerRadius = cr,
                            blendMode = BlendMode.Multiply
                        )
                    }
                    .clip(spec.cardShape)
                    .background(spec.cardFillColor)
                    .drawWithContent {
                        drawContent()
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, spec.shadowColor.copy(alpha = 0.12f)),
                                startY = size.height * 0.65f,
                                endY = size.height
                            ),
                            cornerRadius = cr,
                            blendMode = BlendMode.Multiply
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(spec.highlightColor, Color.Transparent),
                                start = Offset.Zero,
                                end = Offset(size.width * 0.45f, size.height * 0.45f)
                            ),
                            cornerRadius = cr,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                    .then(clickMod)
            ) {
                Column(content = content)
            }
        }

        CardRenderStyle.NEUMORPHISM -> {
            val radius = spec.cardCornerRadius
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 3.dp)
                    .drawBehind {
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        drawRoundRect(
                            color = spec.highlightColor.copy(alpha = 0.85f),
                            topLeft = Offset((-3).dp.toPx(), (-3).dp.toPx()),
                            size = size,
                            cornerRadius = cr
                        )
                        drawRoundRect(
                            color = spec.highlightColor.copy(alpha = 0.45f),
                            topLeft = Offset((-5).dp.toPx(), (-5).dp.toPx()),
                            size = size,
                            cornerRadius = cr
                        )
                        drawRoundRect(
                            color = spec.shadowColor.copy(alpha = 0.55f),
                            topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                            size = size,
                            cornerRadius = cr
                        )
                        drawRoundRect(
                            color = spec.shadowColor.copy(alpha = 0.25f),
                            topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                            size = size,
                            cornerRadius = cr
                        )
                    }
                    .clip(spec.cardShape)
                    .background(spec.cardFillColor)
                    .then(clickMod)
            ) {
                Column(content = content)
            }
        }

        CardRenderStyle.GLASSMORPHISM -> {
            val radius = spec.cardCornerRadius
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(spec.cardShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                spec.highlightColor,
                                spec.cardFillColor,
                                spec.cardFillColor.copy(alpha = 0.14f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(0f, 500f)
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    spec.cardBorderColor,
                                    spec.cardBorderColor.copy(alpha = 0.22f)
                                )
                            ),
                            cornerRadius = cr,
                            style = Stroke(width = spec.cardBorderWidth.toPx())
                        )
                    }
                    .then(clickMod)
            ) {
                Column(content = content)
            }
        }

        CardRenderStyle.Y2K -> {
            val radius = spec.cardCornerRadius
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(spec.cardShape)
                    .background(
                        brush = OklchBrush.verticalGradient(
                            colors = listOf(
                                Color(0xF5FFFFFF),
                                spec.cardFillColor,
                                Color(0xFFE3ECFF)
                            )
                        )
                    )
                    .drawWithContent {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x99FFFFFF), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.28f
                            )
                        )
                        drawContent()
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    spec.cardBorderColor,
                                    spec.accentDecorationColor.copy(alpha = 0.55f)
                                )
                            ),
                            cornerRadius = cr,
                            style = Stroke(width = spec.cardBorderWidth.toPx())
                        )
                    }
                    .then(clickMod)
            ) {
                Column(content = content)
            }
        }

        CardRenderStyle.SCRAPBOOK -> {
            val radius = spec.cardCornerRadius
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .drawBehind {
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        drawRoundRect(
                            color = spec.shadowColor,
                            topLeft = Offset(2.dp.toPx(), 3.dp.toPx()),
                            size = size,
                            cornerRadius = cr,
                            blendMode = BlendMode.Multiply
                        )
                    }
            ) {
                Surface(
                    shape = spec.cardShape,
                    color = spec.cardFillColor,
                    border = BorderStroke(1.dp, spec.cardBorderColor.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            drawContent()
                            val inset = 4.dp.toPx()
                            val cr = CornerRadius((radius - 2.dp).coerceAtLeast(2.dp).toPx())
                            drawRoundRect(
                                color = spec.cardBorderColor.copy(alpha = 0.6f),
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2, size.height - inset * 2),
                                cornerRadius = cr,
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                )
                            )
                            // Multiply-blended translucent washi-tape accent
                            val tapeW = 48.dp.toPx()
                            val tapeH = 9.dp.toPx()
                            val centerX = size.width / 2f
                            rotate(degrees = -2.5f, pivot = Offset(centerX, tapeH / 2f)) {
                                drawRect(
                                    color = spec.accentDecorationColor,
                                    topLeft = Offset(centerX - tapeW / 2f, 0f),
                                    size = Size(tapeW, tapeH),
                                    blendMode = BlendMode.Multiply
                                )
                            }
                        }
                        .then(clickMod)
                ) {
                    Column(content = content)
                }
            }
        }

        CardRenderStyle.CONCEPTUAL_SKETCH -> {
            val radius = spec.cardCornerRadius
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(end = 2.dp, bottom = 2.dp)
                    .drawBehind {
                        val cr = CornerRadius(radius.toPx(), radius.toPx())
                        drawRoundRect(
                            color = spec.shadowColor,
                            topLeft = Offset(2.5.dp.toPx(), 2.5.dp.toPx()),
                            size = size,
                            cornerRadius = cr,
                            style = Stroke(width = 1.2.dp.toPx()),
                            blendMode = BlendMode.Multiply
                        )
                    }
            ) {
                Surface(
                    shape = spec.cardShape,
                    color = spec.cardFillColor,
                    border = BorderStroke(spec.cardBorderWidth, spec.cardBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawWithContent {
                            drawContent()
                            val cr = CornerRadius(radius.toPx(), radius.toPx())
                            drawRoundRect(
                                color = spec.cardBorderColor.copy(alpha = 0.35f),
                                topLeft = Offset(1.5.dp.toPx(), 1.dp.toPx()),
                                size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                                cornerRadius = cr,
                                style = Stroke(
                                    width = 0.8.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(24f, 6f, 14f, 4f), 0f)
                                ),
                                blendMode = BlendMode.Multiply
                            )
                        }
                        .then(clickMod)
                ) {
                    Column(content = content)
                }
            }
        }

        CardRenderStyle.STANDARD,
        CardRenderStyle.BENTO_GRID,
        CardRenderStyle.MINIMALISM,
        CardRenderStyle.LUXURY_TYPOGRAPHY,
        CardRenderStyle.WABI_SABI -> {
            Card(
                modifier = modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
                        // Dark Mode Depth: subtle overhead light rim catching the top edge of elevated dark cards
                        if (spec.isDark) {
                            val inset = spec.cardCornerRadius.toPx().coerceAtMost(size.width * 0.25f)
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        spec.topEdgeHighlight,
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(inset, 0.75.dp.toPx()),
                                end = Offset(size.width - inset, 0.75.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                    .then(clickMod),
                shape = spec.cardShape,
                colors = CardDefaults.cardColors(containerColor = spec.cardFillColor),
                border = BorderStroke(spec.cardBorderWidth, spec.cardBorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = spec.cardElevation),
                content = content
            )
        }
    }
}
