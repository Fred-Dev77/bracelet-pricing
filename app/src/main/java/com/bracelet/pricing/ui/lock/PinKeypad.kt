package com.bracelet.pricing.ui.lock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.ui.motion.LocalMotionEnvironment
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.MotionTokens
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.CardRenderStyle
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import kotlin.math.roundToInt

/**
 * 4-dot PIN entry indicator with:
 * - **Squash & Stretch on Impact** when each digit lands
 * - **Exaggerated Pose-to-Pose Shake** + haptic pulse on wrong PIN
 */
@Composable
fun PinDotsRow(
    enteredLength: Int,
    maxLength: Int = 4,
    isError: Boolean = false,
    shakeTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val motion = LocalMotionEnvironment.current
    val haptic = LocalHapticFeedback.current
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            if (motion.hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            if (!motion.isReduced) {
                offsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = MotionTokens.FLOURISH_MS
                        0f at 0
                        -22f at 45
                        22f at 95
                        -16f at 145
                        14f at 195
                        -6f at 240
                        0f at MotionTokens.FLOURISH_MS
                    }
                )
            }
        }
    }

    Row(
        modifier = modifier.offset { IntOffset(offsetX.value.roundToInt(), 0) },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(maxLength) { index ->
            val filled = index < enteredLength
            PinDotItem(filled = filled, isError = isError)
        }
    }
}

@Composable
private fun PinDotItem(
    filled: Boolean,
    isError: Boolean
) {
    val motion = LocalMotionEnvironment.current
    val scaleXAnim = remember { Animatable(1f) }
    val scaleYAnim = remember { Animatable(1f) }

    // Pose-to-pose squash & stretch when a digit lands in this dot
    LaunchedEffect(filled) {
        if (filled && !motion.isReduced) {
            scaleXAnim.snapTo(1.28f)
            scaleYAnim.snapTo(0.76f)
            scaleXAnim.animateTo(1f, MotionTokens.squishSpring(0.9f))
        }
    }
    LaunchedEffect(filled) {
        if (filled && !motion.isReduced) {
            scaleYAnim.animateTo(1f, MotionTokens.squishSpring(0.9f))
        }
    }

    val fillColor = when {
        isError -> MaterialTheme.colorScheme.error
        filled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        filled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }

    Box(
        modifier = Modifier
            .size(16.dp)
            .graphicsLayer {
                scaleX = scaleXAnim.value
                scaleY = scaleYAnim.value
            }
            .clip(CircleShape)
            .background(fillColor)
            .border(1.5.dp, borderColor, CircleShape)
    )
}

/**
 * Tactile 3x4 numeric keypad with Fitts's Law generous non-overlapping targets (`>= 68.dp`),
 * frequency-aware squishy press impact, and matched Rounded icons.
 */
@Composable
fun PinNumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    enabled: Boolean = true,
    showBiometric: Boolean = false,
    onBiometricClick: () -> Unit = {},
    buttonSize: Dp = 68.dp,
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { digit ->
                    KeypadButton(
                        enabled = enabled,
                        size = buttonSize,
                        onClick = { onDigit(digit) }
                    ) {
                        Text(
                            text = digit,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Bottom row: Biometric (optional) | 0 | Backspace
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            if (showBiometric) {
                KeypadButton(
                    enabled = enabled,
                    size = buttonSize,
                    isAccent = true,
                    onClick = onBiometricClick
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = "Unlock with Biometrics",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(buttonSize))
            }

            KeypadButton(
                enabled = enabled,
                size = buttonSize,
                onClick = { onDigit("0") }
            ) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            KeypadButton(
                enabled = enabled,
                size = buttonSize,
                onClick = onBackspace
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Delete digit",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun KeypadButton(
    enabled: Boolean,
    size: Dp,
    isAccent: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val spec = LocalThemeVisualSpec.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = if (spec.cardStyle == CardRenderStyle.PIXEL_ART) spec.cardShape else CircleShape
    val containerColor = if (isAccent) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        spec.cardFillColor
    }
    val borderWidth = if (spec.cardStyle == CardRenderStyle.NEO_BRUTALISM || spec.cardStyle == CardRenderStyle.PIXEL_ART) {
        2.dp
    } else {
        1.dp
    }

    Surface(
        shape = shape,
        color = containerColor.copy(alpha = if (enabled) containerColor.alpha else 0.4f),
        border = BorderStroke(borderWidth, spec.cardBorderColor.copy(alpha = if (enabled) 0.7f else 0.3f)),
        modifier = Modifier
            .size(size)
            .squishyPress(
                interactionSource = interactionSource,
                action = MotionAction.KEYPAD_TAP,
                enabled = enabled
            )
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
