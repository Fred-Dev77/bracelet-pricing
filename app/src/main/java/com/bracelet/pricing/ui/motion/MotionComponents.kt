package com.bracelet.pricing.ui.motion

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.ui.theme.LocalExtendedColors

/**
 * Squash-and-stretch press feedback ("squish on impact to show weight"):
 * slightly widens horizontally and compresses vertically while pressed, then springs back
 * with frequency-adapted amplitude and optional micro-haptic confirmation.
 */
fun Modifier.squishyPress(
    interactionSource: MutableInteractionSource,
    action: MotionAction = MotionAction.CHIP_TOGGLE,
    enabled: Boolean = true
): Modifier = composed {
    val motion = LocalMotionEnvironment.current
    val haptic = LocalHapticFeedback.current
    val isPressed by interactionSource.collectIsPressedAsState()

    val intensity = remember(isPressed, motion.preference, motion.systemAnimatorScale) {
        if (isPressed && enabled) motion.record(action) else motion.intensityFor(action)
    }

    LaunchedEffect(isPressed) {
        if (isPressed && enabled && motion.hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val targetScaleX = if (isPressed && enabled) 1f + (0.042f * intensity) else 1f
    val targetScaleY = if (isPressed && enabled) 1f - (0.068f * intensity) else 1f

    val scaleX by animateFloatAsState(
        targetValue = targetScaleX,
        animationSpec = MotionTokens.squishSpring(intensity),
        label = "squishScaleX"
    )
    val scaleY by animateFloatAsState(
        targetValue = targetScaleY,
        animationSpec = MotionTokens.squishSpring(intensity),
        label = "squishScaleY"
    )

    this.graphicsLayer {
        this.scaleX = scaleX
        this.scaleY = scaleY
    }
}

/**
 * Blurred Icon Swap: transitions smoothly between icons in `< 180ms` through a brief optical
 * micro-blur (API 31+) combined with subtle emphasized scale + opacity crossfade.
 */
@Composable
fun <T> BlurredIconSwap(
    targetState: T,
    modifier: Modifier = Modifier,
    action: MotionAction = MotionAction.TAB_SWITCH,
    content: @Composable (T) -> Unit
) {
    val motion = LocalMotionEnvironment.current
    val intensity = motion.intensityFor(action)
    val duration = MotionTokens.scaledDuration(MotionTokens.MICRO_MS, intensity)
    val blurAnim = remember { Animatable(0f) }

    LaunchedEffect(targetState) {
        if (!motion.isReduced && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            blurAnim.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = duration
                    0f at 0
                    (3.5f * intensity) at (duration / 3)
                    0f at duration
                }
            )
        }
    }

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurAnim.value > 0.05f) {
        Modifier.blur(blurAnim.value.dp)
    } else {
        Modifier
    }

    AnimatedContent(
        targetState = targetState,
        modifier = modifier.then(blurModifier),
        transitionSpec = {
            (fadeIn(MotionTokens.microTween(intensity)) +
                scaleIn(initialScale = 0.84f, animationSpec = MotionTokens.microTween(intensity)))
                .togetherWith(
                    fadeOut(MotionTokens.microTween(intensity)) +
                        scaleOut(targetScale = 0.84f, animationSpec = MotionTokens.microTween(intensity))
                )
        },
        label = "blurredIconSwap"
    ) { state ->
        content(state)
    }
}

/**
 * Pose-to-pose eased metric counter for Retail Price, Profit, and Bracelet cm length.
 * Glides smoothly under 180ms without linear jitter as users drag markup sliders or add beads.
 */
@Composable
fun AnimatedMetricText(
    text: String,
    style: TextStyle,
    color: Color,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier
) {
    val motion = LocalMotionEnvironment.current
    if (motion.isReduced) {
        Text(text = text, style = style, color = color, fontWeight = fontWeight, modifier = modifier)
        return
    }

    AnimatedContent(
        targetState = text,
        modifier = modifier,
        transitionSpec = {
            (slideInVertically(MotionTokens.microTween()) { it / 4 } + fadeIn(MotionTokens.microTween()))
                .togetherWith(
                    slideOutVertically(MotionTokens.microTween()) { -it / 4 } + fadeOut(MotionTokens.microTween())
                )
                .using(SizeTransform(clip = false))
        },
        label = "animatedMetricText"
    ) { value ->
        Text(
            text = value,
            style = style,
            color = color,
            fontWeight = fontWeight,
            maxLines = 1
        )
    }
}

/**
 * Secondary-action curved-arc flourish celebrating Save / Save & Deduct completion:
 * 1. Crisp anticipation pullback (`55ms`)
 * 2. Checkmark pop with overshoot
 * 3. Three tiny jewel sparkles traveling along curved quadratic-Bezier arcs (`275ms` total).
 */
@Composable
fun SaveFlourishBadge(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    if (triggerKey <= 0) return

    val motion = LocalMotionEnvironment.current
    val extendedColors = LocalExtendedColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val progress = remember { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        val intensity = motion.record(MotionAction.SAVE_DESIGN)
        progress.snapTo(0f)
        if (motion.isReduced) {
            progress.animateTo(1f, MotionTokens.microTween(intensity))
        } else {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.tween(
                    durationMillis = MotionTokens.FLOURISH_MS,
                    easing = MotionTokens.EmphasizedDecelerate
                )
            )
        }
    }

    val p = progress.value
    if (p <= 0f || p >= 0.99f) return

    // Pose-to-pose scale: slight wind-up (0.78) -> pop overshoot (1.18) -> rest (1.0) -> fade out
    val iconScale = when {
        p < 0.20f -> 0.78f
        p < 0.55f -> 0.78f + ((p - 0.20f) / 0.35f) * 0.40f
        else -> 1.18f - ((p - 0.55f) / 0.45f) * 0.18f
    }
    val iconAlpha = if (p > 0.75f) (1f - (p - 0.75f) / 0.25f).coerceIn(0f, 1f) else 1f

    Box(
        modifier = modifier.size(34.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!motion.isReduced) {
            Canvas(modifier = Modifier.size(34.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val colors = listOf(primaryColor, extendedColors.profitGreen, extendedColors.roseGold)
                val arcs = listOf(
                    Triple(center, Offset(center.x - 16f, center.y - 24f), Offset(center.x - 24f, center.y - 6f)),
                    Triple(center, Offset(center.x + 4f, center.y - 28f), Offset(center.x + 18f, center.y - 16f)),
                    Triple(center, Offset(center.x + 22f, center.y - 8f), Offset(center.x + 20f, center.y + 12f))
                )
                arcs.forEachIndexed { idx, (start, ctrl, end) ->
                    val pos = ArcMotion.quadraticBezier(start, ctrl, end, p)
                    val r = (3.4f * (1f - p * 0.65f)).coerceAtLeast(1f)
                    drawCircle(
                        color = colors[idx].copy(alpha = (1f - p).coerceIn(0f, 1f)),
                        radius = r,
                        center = pos
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Saved",
            tint = extendedColors.profitGreen,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                    alpha = iconAlpha
                }
        )
    }
}

/**
 * Staged curved-arc entrance for newly added list cards (directing the eye smoothly to the new item).
 */
@Composable
fun StagedArcEntrance(
    key: Any,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val motion = LocalMotionEnvironment.current
    val progress = remember(key) { Animatable(if (motion.isReduced) 1f else 0f) }

    LaunchedEffect(key) {
        if (!motion.isReduced) {
            val intensity = motion.record(MotionAction.ADD_ITEM)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = MotionTokens.mediumTween(intensity)
            )
        }
    }

    val p = progress.value
    val arcPos = ArcMotion.quadraticBezier(
        start = Offset(x = -14f, y = 26f),
        control = Offset(x = 6f, y = 6f),
        end = Offset.Zero,
        t = p
    )

    Box(
        modifier = modifier.graphicsLayer {
            translationX = arcPos.x
            translationY = arcPos.y
            alpha = p
            val s = 0.96f + (0.04f * p)
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}
