package com.bracelet.pricing.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bracelet.pricing.data.repository.AppPreferencesRepository
import com.bracelet.pricing.data.repository.PinVerifyResult
import com.bracelet.pricing.data.repository.SecuritySettings
import com.bracelet.pricing.security.AppLockController
import com.bracelet.pricing.security.AutoLockTimeout
import com.bracelet.pricing.ui.motion.MotionPreference
import com.bracelet.pricing.ui.theme.AppThemeId
import com.bracelet.pricing.ui.theme.ThemeCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel managing Theme Gallery (with Hick's Law category filtering),
 * Motion Feel & Haptics preferences, and PIN / Biometric security controls.
 */
class SettingsViewModel(
    private val preferences: AppPreferencesRepository,
    private val lockController: AppLockController
) : ViewModel() {

    val selectedTheme: StateFlow<AppThemeId> = preferences.selectedTheme
    val motionPreference: StateFlow<MotionPreference> = preferences.motionPreference
    val hapticsEnabled: StateFlow<Boolean> = preferences.hapticsEnabled
    val securitySettings: StateFlow<SecuritySettings> = preferences.securitySettings

    private val _selectedThemeCategory = MutableStateFlow(ThemeCategory.ALL)
    val selectedThemeCategory: StateFlow<ThemeCategory> = _selectedThemeCategory.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun selectTheme(themeId: AppThemeId) {
        preferences.setTheme(themeId)
    }

    fun selectThemeCategory(category: ThemeCategory) {
        _selectedThemeCategory.value = category
    }

    fun setMotionPreference(preference: MotionPreference) {
        preferences.setMotionPreference(preference)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        preferences.setHapticsEnabled(enabled)
    }

    fun verifyPin(pin: String): PinVerifyResult = preferences.verifyPin(pin)

    fun savePin(pin: String, isChange: Boolean) {
        if (preferences.setupPin(pin)) {
            _userMessage.value = if (isChange) "PIN updated successfully" else "App PIN lock enabled"
        } else {
            _userMessage.value = "PIN must be 4 digits"
        }
    }

    fun disablePin() {
        preferences.disablePin()
        lockController.unlock()
        _userMessage.value = "App lock disabled"
    }

    fun setBiometricEnabled(enabled: Boolean) {
        preferences.setBiometricEnabled(enabled)
        _userMessage.value = if (enabled) "Biometric unlock enabled" else "Biometric unlock disabled"
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        preferences.setAutoLockTimeout(timeout)
    }

    fun lockNow() {
        lockController.lockNow()
    }

    fun showMessage(message: String) {
        _userMessage.value = message
    }

    fun dismissMessage() {
        _userMessage.value = null
    }
}

class SettingsViewModelFactory(
    private val preferences: AppPreferencesRepository,
    private val lockController: AppLockController
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(preferences, lockController) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
