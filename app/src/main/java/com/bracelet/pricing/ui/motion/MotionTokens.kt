package com.bracelet.pricing.ui.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset

/**
 * Centralized UI motion timing and physics curves:
 * - Every UI transition stays strictly under 300ms (`MAX_UI_DURATION_MS = 295`).
 * - Zero `LinearEasing` — all motion accelerates and decelerates naturally (Slow In / Slow Out).
 */
object MotionTokens {

    const val ANTICIPATION_MS = 55
    const val MICRO_MS = 110
    const val SHORT_MS = 175
    const val MEDIUM_MS = 235
    const val FLOURISH_MS = 275
    const val MAX_UI_DURATION_MS = 295

    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val StandardEase = FastOutSlowInEasing

    fun <T> microTween(scale: Float = 1f): TweenSpec<T> = tween(
        durationMillis = scaledDuration(MICRO_MS, scale),
        easing = EmphasizedDecelerate
    )

    fun <T> shortTween(scale: Float = 1f): TweenSpec<T> = tween(
        durationMillis = scaledDuration(SHORT_MS, scale),
        easing = EmphasizedDecelerate
    )

    fun <T> mediumTween(scale: Float = 1f): TweenSpec<T> = tween(
        durationMillis = scaledDuration(MEDIUM_MS, scale),
        easing = EmphasizedDecelerate
    )

    fun <T> squishSpring(intensity: Float = 1f): SpringSpec<T> = spring(
        dampingRatio = (0.54f + (1f - intensity.coerceIn(0f, 1f)) * 0.34f),
        stiffness = 620f
    )

    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = 540f
    )

    fun scaledDuration(baseMs: Int, intensity: Float): Int {
        val clamped = intensity.coerceIn(0.25f, 1f)
        return (baseMs * (0.45f + 0.55f * clamped)).toInt().coerceIn(45, MAX_UI_DURATION_MS)
    }
}

/**
 * Curved arc trajectory helpers using quadratic Bezier interpolation so elements travel
 * along natural organic arcs rather than robotic straight lines.
 */
object ArcMotion {

    /**
     * Evaluates a quadratic Bezier point at normalized progress [t] in `0..1`.
     * Control point is offset perpendicularly to produce a natural curved arc.
     */
    fun quadraticBezier(start: Offset, control: Offset, end: Offset, t: Float): Offset {
        val u = (1f - t).coerceIn(0f, 1f)
        val clampedT = t.coerceIn(0f, 1f)
        val x = u * u * start.x + 2f * u * clampedT * control.x + clampedT * clampedT * end.x
        val y = u * u * start.y + 2f * u * clampedT * control.y + clampedT * clampedT * end.y
        return Offset(x, y)
    }
}
