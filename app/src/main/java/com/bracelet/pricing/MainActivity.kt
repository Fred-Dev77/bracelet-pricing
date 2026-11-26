package com.bracelet.pricing

import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.bracelet.pricing.ui.components.LocalScrollParallaxPx
import com.bracelet.pricing.ui.components.ThemedBackground
import com.bracelet.pricing.ui.lock.LockScreen
import com.bracelet.pricing.ui.motion.LocalMotionEnvironment
import com.bracelet.pricing.ui.motion.MotionAction
import com.bracelet.pricing.ui.motion.MotionEnvironment
import com.bracelet.pricing.ui.motion.MotionTokens
import com.bracelet.pricing.ui.navigation.AppNavigation
import com.bracelet.pricing.ui.theme.BraceletPricingTheme

/**
 * Single-Activity host extending [FragmentActivity] (required by AndroidX BiometricPrompt)
 * that orchestrates the 15-theme visual system, frequency-aware adaptive motion environment,
 * dynamic scroll parallax, auto-lock lifecycle, and Compose navigation.
 */
class MainActivity : FragmentActivity() {

    private val appContainer by lazy { (application as BraceletApplication).container }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = appContainer

        setContent {
            val activeTheme by container.appPreferencesRepository.selectedTheme.collectAsState()
            val motionPref by container.appPreferencesRepository.motionPreference.collectAsState()
            val hapticsEnabled by container.appPreferencesRepository.hapticsEnabled.collectAsState()
            val isLocked by container.appLockController.isLocked.collectAsState()

            val systemAnimScale = remember {
                try {
                    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
                } catch (_: Exception) {
                    1f
                }
            }

            val motionEnv = remember(motionPref, hapticsEnabled, systemAnimScale) {
                MotionEnvironment(
                    tracker = container.motionFrequencyTracker,
                    preference = motionPref,
                    hapticsEnabled = hapticsEnabled,
                    systemAnimatorScale = systemAnimScale
                )
            }

            var scrollParallaxPx by remember { mutableFloatStateOf(0f) }

            BraceletPricingTheme(themeId = activeTheme) {
                CompositionLocalProvider(
                    LocalMotionEnvironment provides motionEnv,
                    LocalScrollParallaxPx provides scrollParallaxPx
                ) {
                    ThemedBackground(parallaxOffsetPx = scrollParallaxPx) {
                        AnimatedContent(
                            targetState = isLocked,
                            transitionSpec = {
                                val intensity = motionEnv.intensityFor(MotionAction.UNLOCK_APP)
                                (fadeIn(MotionTokens.mediumTween(intensity)) +
                                    scaleIn(initialScale = 0.96f, animationSpec = MotionTokens.mediumTween(intensity)))
                                    .togetherWith(
                                        fadeOut(MotionTokens.shortTween(intensity)) +
                                            scaleOut(targetScale = 1.03f, animationSpec = MotionTokens.shortTween(intensity))
                                    )
                            },
                            label = "lockGateTransition"
                        ) { locked ->
                            if (locked) {
                                LockScreen(
                                    preferences = container.appPreferencesRepository,
                                    lockController = container.appLockController
                                )
                            } else {
                                val navController = rememberNavController()
                                AppNavigation(
                                    navController = navController,
                                    container = container,
                                    onScrollParallaxChange = { scrollParallaxPx = it }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        appContainer.appLockController.onAppForegrounded()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            appContainer.appLockController.onAppBackgrounded()
        }
    }
}
