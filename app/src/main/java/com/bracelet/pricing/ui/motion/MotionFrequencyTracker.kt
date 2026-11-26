package com.bracelet.pricing.ui.motion

import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * User-configurable motion feel preference.
 */
enum class MotionPreference(val label: String, val subtitle: String) {
    ADAPTIVE("Adaptive", "Tones down motion on actions you repeat often"),
    EXPRESSIVE("Expressive", "Full springs, arcs & flourishes every time"),
    REDUCED("Reduced", "Minimal calm crossfades only");

    companion object {
        fun fromKey(key: String?): MotionPreference {
            if (key.isNullOrBlank()) return ADAPTIVE
            return entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: ADAPTIVE
        }
    }
}

/**
 * Semantic interaction categories weighted by expected usage frequency.
 * High-frequency actions (keypad taps, stock steppers) naturally start snappier;
 * milestone moments (saving a design, switching theme, unlocking) get richer flourishes.
 */
enum class MotionAction(val baseWeight: Float) {
    KEYPAD_TAP(0.55f),
    STEPPER_TAP(0.60f),
    CHIP_TOGGLE(0.75f),
    TAB_SWITCH(0.70f),
    ADD_ITEM(0.88f),
    SAVE_DESIGN(1.0f),
    THEME_SWITCH(1.0f),
    UNLOCK_APP(1.0f)
}

/**
 * Frequency-of-Use Adaptive Motion Engine:
 * "The more an action is used, the less it should animate."
 *
 * Tracks both session usage counts and rapid-burst repetitions within a sliding 8-second window
 * so repetitive power-user work stays razor-fast while infrequent milestones remain expressive.
 */
class MotionFrequencyTracker(
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val totalCounts = mutableMapOf<MotionAction, Int>()
    private val recentTimestamps = mutableMapOf<MotionAction, ArrayDeque<Long>>()

    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    /**
     * Records a user interaction for [action] and returns the adaptive motion intensity (`0.12f..1.0f`)
     * to apply to that event.
     */
    fun recordAndGetIntensity(
        action: MotionAction,
        preference: MotionPreference,
        systemAnimatorScale: Float = 1f
    ): Float {
        val now = clockMs()
        val count = (totalCounts[action] ?: 0) + 1
        totalCounts[action] = count

        val deque = recentTimestamps.getOrPut(action) { ArrayDeque() }
        pruneOld(deque, now)
        deque.addLast(now)
        val burstCount = deque.size
        _revision.value += 1

        return computeIntensity(action, preference, systemAnimatorScale, count, burstCount)
    }

    /**
     * Reads current motion intensity for [action] without incrementing usage counters.
     */
    fun peekIntensity(
        action: MotionAction,
        preference: MotionPreference,
        systemAnimatorScale: Float = 1f
    ): Float {
        val now = clockMs()
        val count = totalCounts[action] ?: 0
        val deque = recentTimestamps[action]
        val burstCount = if (deque != null) {
            pruneOld(deque, now)
            deque.size
        } else 0
        return computeIntensity(action, preference, systemAnimatorScale, count, burstCount)
    }

    private fun computeIntensity(
        action: MotionAction,
        preference: MotionPreference,
        systemAnimatorScale: Float,
        totalCount: Int,
        burstCount: Int
    ): Float {
        if (systemAnimatorScale <= 0f || preference == MotionPreference.REDUCED) {
            return REDUCED_INTENSITY
        }
        if (preference == MotionPreference.EXPRESSIVE) {
            return action.baseWeight.coerceIn(0.55f, 1f)
        }
        // ADAPTIVE: Smoothly attenuates as total uses and rapid bursts increase
        val lifetimeFactor = 1f / (1f + 0.08f * maxOf(0, totalCount - 1))
        val burstFactor = 1f / (1f + 0.42f * maxOf(0, burstCount - 1))
        val combined = action.baseWeight * (0.45f * lifetimeFactor + 0.55f * burstFactor)
        return combined.coerceIn(MIN_ADAPTIVE_INTENSITY, 1f)
    }

    private fun pruneOld(deque: ArrayDeque<Long>, now: Long) {
        while (deque.isNotEmpty() && (now - deque.first()) > BURST_WINDOW_MS) {
            deque.removeFirst()
        }
    }

    companion object {
        private const val BURST_WINDOW_MS = 8_000L
        const val MIN_ADAPTIVE_INTENSITY = 0.25f
        const val REDUCED_INTENSITY = 0.12f
    }
}

/**
 * Snapshot passed via CompositionLocal so every composable can query motion intensity and haptics cleanly.
 */
data class MotionEnvironment(
    val tracker: MotionFrequencyTracker = MotionFrequencyTracker(),
    val preference: MotionPreference = MotionPreference.ADAPTIVE,
    val hapticsEnabled: Boolean = true,
    val systemAnimatorScale: Float = 1f
) {
    fun intensityFor(action: MotionAction): Float =
        tracker.peekIntensity(action, preference, systemAnimatorScale)

    fun record(action: MotionAction): Float =
        tracker.recordAndGetIntensity(action, preference, systemAnimatorScale)

    val isReduced: Boolean
        get() = preference == MotionPreference.REDUCED || systemAnimatorScale <= 0f
}

val LocalMotionEnvironment = compositionLocalOf { MotionEnvironment() }
