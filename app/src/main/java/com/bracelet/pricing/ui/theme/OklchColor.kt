package com.bracelet.pricing.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * Perceptually uniform OKLCH color representation (`L` in 0..1, `C` >= 0, `H` in 0..360 degrees).
 */
data class Oklch(
    val l: Float,
    val c: Float,
    val h: Float,
    val alpha: Float = 1f
)

/**
 * Mathematically accurate OKLCH ↔ sRGB color space engine and perceptual gradient generator.
 * Prevents muddy grey midpoints in gradients and enables perceptually even dark-mode elevation tiers.
 */
object OklchColor {

    fun toColor(l: Float, c: Float, hDeg: Float, alpha: Float = 1f): Color {
        val clampedL = l.coerceIn(0f, 1f)
        val clampedC = c.coerceAtLeast(0f)
        val hRad = hDeg.toDouble() * PI / 180.0
        val a = clampedC * cos(hRad)
        val b = clampedC * sin(hRad)

        val lPrime = clampedL + 0.3963377774 * a + 0.2158037573 * b
        val mPrime = clampedL - 0.1055613458 * a - 0.0638541728 * b
        val sPrime = clampedL - 0.0894841775 * a - 1.2914855480 * b

        val l3 = lPrime * lPrime * lPrime
        val m3 = mPrime * mPrime * mPrime
        val s3 = sPrime * sPrime * sPrime

        val rLin = +4.0767416621 * l3 - 3.3077115913 * m3 + 0.2309699292 * s3
        val gLin = -1.2684380046 * l3 + 2.6097574011 * m3 - 0.3413193965 * s3
        val bLin = -0.0041960863 * l3 - 0.7034186147 * m3 + 1.7076147010 * s3

        return Color(
            red = linearToSrgb(rLin).toFloat().coerceIn(0f, 1f),
            green = linearToSrgb(gLin).toFloat().coerceIn(0f, 1f),
            blue = linearToSrgb(bLin).toFloat().coerceIn(0f, 1f),
            alpha = alpha.coerceIn(0f, 1f)
        )
    }

    fun fromColor(color: Color): Oklch {
        val r = srgbToLinear(color.red.toDouble())
        val g = srgbToLinear(color.green.toDouble())
        val b = srgbToLinear(color.blue.toDouble())

        val l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b
        val m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b
        val s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b

        val lPrime = cbrt(l)
        val mPrime = cbrt(m)
        val sPrime = cbrt(s)

        val lOut = 0.2104542553 * lPrime + 0.7936177850 * mPrime - 0.0040720468 * sPrime
        val aOut = 1.9779984951 * lPrime - 2.4285922050 * mPrime + 0.4505937099 * sPrime
        val bOut = 0.0259040371 * lPrime + 0.7827717662 * mPrime - 0.8086757660 * sPrime

        val chroma = hypot(aOut, bOut)
        val hue = ((atan2(bOut, aOut) * 180.0 / PI) + 360.0) % 360.0
        return Oklch(
            l = lOut.toFloat().coerceIn(0f, 1f),
            c = chroma.toFloat().coerceAtLeast(0f),
            h = hue.toFloat(),
            alpha = color.alpha
        )
    }

    /**
     * Shifts perceptual lightness in OKLCH space while preserving hue and chroma balance.
     * Ideal for generating consistent Dark Mode elevation tiers (level 0 -> 1 -> 2 -> 3).
     */
    fun shiftLightness(color: Color, deltaL: Float, chromaScale: Float = 1f): Color {
        val ok = fromColor(color)
        return toColor(
            l = (ok.l + deltaL).coerceIn(0f, 1f),
            c = (ok.c * chromaScale).coerceAtLeast(0f),
            hDeg = ok.h,
            alpha = ok.alpha
        )
    }

    /**
     * Interpolates two colors along the shortest hue arc in OKLCH space.
     */
    fun mix(start: Color, end: Color, fraction: Float): Color {
        val t = fraction.coerceIn(0f, 1f)
        val a = fromColor(start)
        val b = fromColor(end)

        val l = a.l + (b.l - a.l) * t
        val c = a.c + (b.c - a.c) * t
        val alpha = a.alpha + (b.alpha - a.alpha) * t

        // Shortest-arc hue interpolation (fallback to chromatic hue when one endpoint is achromatic)
        val h = when {
            a.c < 0.004f -> b.h
            b.c < 0.004f -> a.h
            else -> {
                var diff = b.h - a.h
                if (diff > 180f) diff -= 360f
                if (diff < -180f) diff += 360f
                ((a.h + diff * t) + 360f) % 360f
            }
        }
        return toColor(l, c, h, alpha)
    }

    /**
     * Generates smooth intermediate sRGB color stops sampled evenly in OKLCH space.
     */
    fun sampleGradientStops(colors: List<Color>, stepsPerSegment: Int = 6): List<Color> {
        if (colors.size <= 1) return colors
        val clampedSteps = maxOf(2, stepsPerSegment)
        return buildList {
            for (i in 0 until colors.lastIndex) {
                val from = colors[i]
                val to = colors[i + 1]
                for (step in 0 until clampedSteps) {
                    val t = step.toFloat() / clampedSteps.toFloat()
                    add(mix(from, to, t))
                }
            }
            add(colors.last())
        }
    }

    private fun srgbToLinear(c: Double): Double {
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun linearToSrgb(c: Double): Double {
        val clamped = c.coerceIn(0.0, 1.0)
        return if (clamped <= 0.0031308) 12.92 * clamped else 1.055 * clamped.pow(1.0 / 2.4) - 0.055
    }
}

/**
 * Convenience builders creating Compose [Brush] gradients interpolated perceptually in OKLCH space.
 */
object OklchBrush {

    fun verticalGradient(colors: List<Color>, stepsPerSegment: Int = 6): Brush {
        val safeColors = if (colors.size < 2) listOf(colors.firstOrNull() ?: Color.Transparent, colors.firstOrNull() ?: Color.Transparent) else colors
        return Brush.verticalGradient(OklchColor.sampleGradientStops(safeColors, stepsPerSegment))
    }

    fun horizontalGradient(colors: List<Color>, stepsPerSegment: Int = 6): Brush {
        val safeColors = if (colors.size < 2) listOf(colors.firstOrNull() ?: Color.Transparent, colors.firstOrNull() ?: Color.Transparent) else colors
        return Brush.horizontalGradient(OklchColor.sampleGradientStops(safeColors, stepsPerSegment))
    }

    fun linearGradient(
        colors: List<Color>,
        start: Offset = Offset.Zero,
        end: Offset = Offset.Infinite,
        stepsPerSegment: Int = 6
    ): Brush {
        val safeColors = if (colors.size < 2) listOf(colors.firstOrNull() ?: Color.Transparent, colors.firstOrNull() ?: Color.Transparent) else colors
        return Brush.linearGradient(
            colors = OklchColor.sampleGradientStops(safeColors, stepsPerSegment),
            start = start,
            end = end
        )
    }
}
