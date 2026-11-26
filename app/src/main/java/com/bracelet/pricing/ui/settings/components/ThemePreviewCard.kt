package com.bracelet.pricing.ui.settings.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bracelet.pricing.ui.components.ThemedBackground
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.motion.BlurredIconSwap
import com.bracelet.pricing.ui.motion.LocalMotionEnvironment
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.MotionTokens
import com.bracelet.pricing.ui.motion.squishyPress
import com.bracelet.pricing.ui.theme.AppThemeId
import com.bracelet.pricing.ui.theme.LocalExtendedColors
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.ui.theme.ThemeCatalog
import kotlinx.coroutines.delay

/**
 * Interactive live-preview tile for an [AppThemeId] in the Settings Theme Gallery.
 * Incorporates concentric radii, squishy press feedback, blurred checkmark swap,
 * and secondary staggered swatch dot bounce upon selection.
 */
@Composable
fun ThemePreviewCard(
    themeId: AppThemeId,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSpec = LocalThemeVisualSpec.current
    val previewSpec = ThemeCatalog.specFor(themeId)
    val motion = LocalMotionEnvironment.current
    val interactionSource = remember { MutableInteractionSource() }

    val outerBorderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        activeSpec.cardBorderColor
    }
    val outerBorderWidth = if (isSelected) 2.2.dp else 1.dp

    // Secondary flourish: tiny staggered bounce on the 3 palette dots when selected
    val dotScales = remember { List(3) { Animatable(1f) } }
    LaunchedEffect(isSelected) {
        if (isSelected && !motion.isReduced) {
            dotScales.forEachIndexed { idx, anim ->
                delay(idx * 28L)
                anim.snapTo(1.45f)
                anim.animateTo(1f, MotionTokens.squishSpring(0.85f))
            }
        }
    }

    Surface(
        shape = activeSpec.cardShape,
        color = activeSpec.cardFillColor,
        border = BorderStroke(outerBorderWidth, outerBorderColor),
        modifier = modifier
            .fillMaxWidth()
            .squishyPress(interactionSource = interactionSource, action = MotionAction.THEME_SWITCH)
            .clip(activeSpec.cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSelect
            )
    ) {
        Column {
            // Live miniature theme canvas + concentric card preview
            CompositionLocalProvider(
                LocalThemeVisualSpec provides previewSpec,
                LocalExtendedColors provides previewSpec.extendedColors
            ) {
                MaterialTheme(
                    colorScheme = previewSpec.colorScheme,
                    typography = previewSpec.typography,
                    shapes = previewSpec.shapes
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(94.dp)
                    ) {
                        ThemedBackground(spec = previewSpec, parallaxOffsetPx = 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedCard(spec = previewSpec) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "R 85.00",
                                                style = previewSpec.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = previewSpec.colorScheme.primary,
                                                maxLines = 1
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                val swatchColors = listOf(
                                                    previewSpec.colorScheme.primary,
                                                    previewSpec.colorScheme.secondary,
                                                    previewSpec.colorScheme.tertiary
                                                )
                                                swatchColors.forEachIndexed { idx, col ->
                                                    val s = dotScales[idx].value
                                                    Box(
                                                        modifier = Modifier
                                                            .size(7.dp)
                                                            .graphicsLayer {
                                                                scaleX = s
                                                                scaleY = s
                                                            }
                                                            .clip(CircleShape)
                                                            .background(col)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "17.6 cm • Fit M",
                                            style = previewSpec.typography.labelSmall,
                                            color = previewSpec.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        BlurredIconSwap(
                            targetState = isSelected,
                            action = MotionAction.THEME_SWITCH,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                        ) { selected ->
                            if (selected) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected theme",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }

            // Theme title & tagline footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = themeId.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = themeId.tagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
