package com.bracelet.pricing.security

import com.bracelet.pricing.data.repository.AppPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Coordinates runtime app lock state across cold start, background/foreground auto-lock timeouts,
 * and manual lock/unlock events.
 */
class AppLockController(
    private val preferences: AppPreferencesRepository,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val _isLocked = MutableStateFlow(preferences.securitySettings.value.isPinEnabled)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private var backgroundedAtMs: Long? = null

    /**
     * Records the timestamp when the app leaves the foreground (excluding config changes).
     */
    fun onAppBackgrounded() {
        if (preferences.securitySettings.value.isPinEnabled && !_isLocked.value) {
            backgroundedAtMs = clockMs()
        }
    }

    /**
     * Evaluates elapsed background duration against [AutoLockTimeout] when returning to foreground.
     */
    fun onAppForegrounded() {
        val settings = preferences.securitySettings.value
        if (!settings.isPinEnabled) {
            _isLocked.value = false
            backgroundedAtMs = null
            return
        }

        val leftAt = backgroundedAtMs ?: return
        val elapsed = maxOf(0L, clockMs() - leftAt)
        if (elapsed >= settings.autoLockTimeout.durationMs) {
            _isLocked.value = true
        }
        backgroundedAtMs = null
    }

    /**
     * Unlocks the app session after successful PIN or biometric verification.
     */
    fun unlock() {
        preferences.clearFailedAttempts()
        backgroundedAtMs = null
        _isLocked.value = false
    }

    /**
     * Immediately locks the app if PIN protection is enabled.
     */
    fun lockNow() {
        if (preferences.securitySettings.value.isPinEnabled) {
            backgroundedAtMs = null
            _isLocked.value = true
        }
    }
}
