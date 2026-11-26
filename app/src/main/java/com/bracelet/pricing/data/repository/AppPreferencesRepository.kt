package com.bracelet.pricing.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.bracelet.pricing.security.AutoLockTimeout
import com.bracelet.pricing.security.PinCrypto
import com.bracelet.pricing.ui.motion.MotionPreference
import com.bracelet.pricing.ui.theme.AppThemeId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Immutable snapshot of app security & lock configuration.
 */
data class SecuritySettings(
    val isPinEnabled: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.IMMEDIATE,
    val failedAttempts: Int = 0,
    val lockoutUntilMs: Long = 0L
)

/**
 * Outcome of verifying a user-entered PIN against the stored salted hash.
 */
sealed class PinVerifyResult {
    data object Success : PinVerifyResult()
    data class Incorrect(val attemptsRemaining: Int) : PinVerifyResult()
    data class LockedOut(val remainingMs: Long) : PinVerifyResult()
}

/**
 * Lightweight key-value storage abstraction allowing pure JVM unit testing of [AppPreferencesRepository].
 */
interface KeyValueStore {
    fun getString(key: String, default: String? = null): String?
    fun getBoolean(key: String, default: Boolean = false): Boolean
    fun getInt(key: String, default: Int = 0): Int
    fun getLong(key: String, default: Long = 0L): Long
    fun putString(key: String, value: String?)
    fun putBoolean(key: String, value: Boolean)
    fun putInt(key: String, value: Int)
    fun putLong(key: String, value: Long)
    fun remove(key: String)
}

/**
 * Android [SharedPreferences]-backed implementation of [KeyValueStore].
 */
class SharedPreferencesKeyValueStore(context: Context) : KeyValueStore {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getString(key: String, default: String?): String? = prefs.getString(key, default)
    override fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
    override fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)
    override fun getLong(key: String, default: Long): Long = prefs.getLong(key, default)
    override fun putString(key: String, value: String?) {
        prefs.edit().putString(key, value).apply()
    }
    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }
    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }
    override fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }
    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    companion object {
        private const val PREFS_NAME = "bracelet_pricing_prefs"
    }
}

/**
 * Persists selected UI theme and PIN/biometric app-lock settings with salted PBKDF2 PIN hashing
 * and rate-limited failed-attempt cooldowns.
 */
class AppPreferencesRepository(
    private val store: KeyValueStore,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val _selectedTheme = MutableStateFlow(loadTheme())
    val selectedTheme: StateFlow<AppThemeId> = _selectedTheme.asStateFlow()

    private val _motionPreference = MutableStateFlow(loadMotionPreference())
    val motionPreference: StateFlow<MotionPreference> = _motionPreference.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(store.getBoolean(KEY_HAPTICS_ENABLED, true))
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    private val _securitySettings = MutableStateFlow(loadSecuritySettings())
    val securitySettings: StateFlow<SecuritySettings> = _securitySettings.asStateFlow()

    private fun loadTheme(): AppThemeId {
        val raw = store.getString(KEY_THEME)
        return AppThemeId.fromKey(raw)
    }

    private fun loadMotionPreference(): MotionPreference {
        return MotionPreference.fromKey(store.getString(KEY_MOTION_PREFERENCE))
    }

    fun setMotionPreference(preference: MotionPreference) {
        store.putString(KEY_MOTION_PREFERENCE, preference.name)
        _motionPreference.value = preference
    }

    fun setHapticsEnabled(enabled: Boolean) {
        store.putBoolean(KEY_HAPTICS_ENABLED, enabled)
        _hapticsEnabled.value = enabled
    }

    private fun loadSecuritySettings(): SecuritySettings {
        val hasHash = !store.getString(KEY_PIN_HASH).isNullOrBlank() && !store.getString(KEY_PIN_SALT).isNullOrBlank()
        val pinEnabled = store.getBoolean(KEY_PIN_ENABLED, false) && hasHash
        return SecuritySettings(
            isPinEnabled = pinEnabled,
            isBiometricEnabled = pinEnabled && store.getBoolean(KEY_BIOMETRIC_ENABLED, false),
            autoLockTimeout = AutoLockTimeout.fromDurationMs(store.getLong(KEY_AUTO_LOCK_MS, AutoLockTimeout.IMMEDIATE.durationMs)),
            failedAttempts = store.getInt(KEY_FAILED_ATTEMPTS, 0),
            lockoutUntilMs = store.getLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        )
    }

    fun setTheme(themeId: AppThemeId) {
        store.putString(KEY_THEME, themeId.name)
        _selectedTheme.value = themeId
    }

    fun setupPin(pin: String): Boolean {
        if (!PinCrypto.isValidPinFormat(pin)) return false
        val salt = PinCrypto.generateSalt()
        val hash = PinCrypto.hashPin(pin, salt)
        store.putString(KEY_PIN_SALT, PinCrypto.encodeBase64(salt))
        store.putString(KEY_PIN_HASH, PinCrypto.encodeBase64(hash))
        store.putBoolean(KEY_PIN_ENABLED, true)
        store.putInt(KEY_FAILED_ATTEMPTS, 0)
        store.putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        _securitySettings.value = loadSecuritySettings()
        return true
    }

    fun verifyPin(pin: String): PinVerifyResult {
        val now = clockMs()
        val currentLockout = store.getLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        if (currentLockout > now) {
            return PinVerifyResult.LockedOut(currentLockout - now)
        }

        val saltEncoded = store.getString(KEY_PIN_SALT)
        val hashEncoded = store.getString(KEY_PIN_HASH)
        if (saltEncoded.isNullOrBlank() || hashEncoded.isNullOrBlank()) {
            return PinVerifyResult.Success
        }

        val salt = PinCrypto.decodeBase64(saltEncoded)
        val expectedHash = PinCrypto.decodeBase64(hashEncoded)
        return if (PinCrypto.verifyPin(pin, salt, expectedHash)) {
            clearFailedAttempts()
            PinVerifyResult.Success
        } else {
            val attempts = store.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                val lockoutUntil = now + LOCKOUT_DURATION_MS
                store.putInt(KEY_FAILED_ATTEMPTS, 0)
                store.putLong(KEY_LOCKOUT_UNTIL_MS, lockoutUntil)
                _securitySettings.value = loadSecuritySettings()
                PinVerifyResult.LockedOut(LOCKOUT_DURATION_MS)
            } else {
                store.putInt(KEY_FAILED_ATTEMPTS, attempts)
                _securitySettings.value = loadSecuritySettings()
                PinVerifyResult.Incorrect(MAX_FAILED_ATTEMPTS - attempts)
            }
        }
    }

    fun clearFailedAttempts() {
        store.putInt(KEY_FAILED_ATTEMPTS, 0)
        store.putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        _securitySettings.value = loadSecuritySettings()
    }

    fun disablePin() {
        store.putBoolean(KEY_PIN_ENABLED, false)
        store.putBoolean(KEY_BIOMETRIC_ENABLED, false)
        store.remove(KEY_PIN_SALT)
        store.remove(KEY_PIN_HASH)
        store.putInt(KEY_FAILED_ATTEMPTS, 0)
        store.putLong(KEY_LOCKOUT_UNTIL_MS, 0L)
        _securitySettings.value = loadSecuritySettings()
    }

    fun setBiometricEnabled(enabled: Boolean) {
        val canEnable = enabled && _securitySettings.value.isPinEnabled
        store.putBoolean(KEY_BIOMETRIC_ENABLED, canEnable)
        _securitySettings.value = loadSecuritySettings()
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        store.putLong(KEY_AUTO_LOCK_MS, timeout.durationMs)
        _securitySettings.value = loadSecuritySettings()
    }

    fun remainingLockoutMs(): Long {
        val until = _securitySettings.value.lockoutUntilMs
        return maxOf(0L, until - clockMs())
    }

    companion object {
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L

        private const val KEY_THEME = "selected_theme"
        private const val KEY_MOTION_PREFERENCE = "motion_preference"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_PIN_ENABLED = "pin_enabled"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_AUTO_LOCK_MS = "auto_lock_ms"
        private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        private const val KEY_LOCKOUT_UNTIL_MS = "lockout_until_ms"
    }
}
