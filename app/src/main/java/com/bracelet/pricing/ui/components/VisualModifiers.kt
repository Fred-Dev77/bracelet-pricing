package com.bracelet.pricing.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies soft vertical alpha-masked fading edges to scrollable containers using offscreen
 * compositing and [BlendMode.DstIn], signaling scrollable overflow cleanly without hard clipping.
 */
fun Modifier.verticalFadingEdge(
    topFade: Dp = 8.dp,
    bottomFade: Dp = 14.dp
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val height = size.height
        if (height <= 0f) return@drawWithContent

        val topFraction = (topFade.toPx() / height).coerceIn(0f, 0.2f)
        val bottomFraction = (bottomFade.toPx() / height).coerceIn(0f, 0.25f)

        val stops = buildList {
            if (topFraction > 0f) {
                add(0f to Color.Transparent)
                add(topFraction to Color.Black)
            } else {
                add(0f to Color.Black)
            }
            if (bottomFraction > 0f) {
                add((1f - bottomFraction).coerceAtLeast(topFraction) to Color.Black)
                add(1f to Color.Transparent)
            } else {
                add(1f to Color.Black)
            }
        }.toTypedArray()

        drawRect(
            brush = Brush.verticalGradient(colorStops = stops),
            blendMode = BlendMode.DstIn
        )
    }

/**
 * Applies soft horizontal alpha-masked fading edges to horizontally scrollable chip strips.
 */
fun Modifier.horizontalFadingEdge(
    startFade: Dp = 10.dp,
    endFade: Dp = 20.dp
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val width = size.width
        if (width <= 0f) return@drawWithContent

        val startFraction = (startFade.toPx() / width).coerceIn(0f, 0.15f)
        val endFraction = (endFade.toPx() / width).coerceIn(0f, 0.22f)

        val stops = buildList {
            if (startFraction > 0f) {
                add(0f to Color.Transparent)
                add(startFraction to Color.Black)
            } else {
                add(0f to Color.Black)
            }
            if (endFraction > 0f) {
                add((1f - endFraction).coerceAtLeast(startFraction) to Color.Black)
                add(1f to Color.Transparent)
            } else {
                add(1f to Color.Black)
            }
        }.toTypedArray()

        drawRect(
            brush = Brush.horizontalGradient(colorStops = stops),
            blendMode = BlendMode.DstIn
        )
    }
