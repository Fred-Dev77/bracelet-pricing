package com.bracelet.pricing.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.bracelet.pricing.ui.motion.BlurredIconSwap
import com.bracelet.pricing.ui.motion.MotionAction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.bracelet.pricing.data.repository.AppPreferencesRepository
import com.bracelet.pricing.data.repository.PinVerifyResult
import com.bracelet.pricing.security.AppLockController
import com.bracelet.pricing.security.BiometricAuthHelper
import com.bracelet.pricing.security.PinCrypto
import kotlinx.coroutines.delay

private enum class LockScreenMode {
    UNLOCK,
    RECOVERY_NEW_PIN,
    RECOVERY_CONFIRM_PIN
}

/**
 * Full-screen PIN & Biometric Lock overlay rendered over the active theme's backdrop.
 * Supports 4-digit PIN entry, automatic BiometricPrompt launch, 5-attempt cooldown timer,
 * and Forgot PIN recovery via the device's built-in lock screen credential.
 */
@Composable
fun LockScreen(
    preferences: AppPreferencesRepository,
    lockController: AppLockController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val security by preferences.securitySettings.collectAsState()

    var mode by remember { mutableStateOf(LockScreenMode.UNLOCK) }
    var enteredPin by remember { mutableStateOf("") }
    var recoveryFirstPin by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var remainingLockoutMs by remember { mutableLongStateOf(preferences.remainingLockoutMs()) }
    var hasAutoPromptedBiometric by remember { mutableStateOf(false) }

    val biometricReady = remember(context, security.isBiometricEnabled) {
        security.isBiometricEnabled && BiometricAuthHelper.canUseBiometrics(context)
    }
    val deviceCredentialReady = remember(context) {
        BiometricAuthHelper.canUseDeviceCredential(context)
    }

    // Countdown timer during lockout cooldown
    LaunchedEffect(remainingLockoutMs) {
        if (remainingLockoutMs > 0L) {
            delay(1000L)
            remainingLockoutMs = preferences.remainingLockoutMs()
            if (remainingLockoutMs == 0L) {
                statusMessage = null
                isError = false
            }
        }
    }

    // Auto-launch biometric prompt once when Lock Screen opens
    LaunchedEffect(biometricReady, mode) {
        if (mode == LockScreenMode.UNLOCK &&
            biometricReady &&
            !hasAutoPromptedBiometric &&
            remainingLockoutMs <= 0L &&
            activity != null
        ) {
            hasAutoPromptedBiometric = true
            BiometricAuthHelper.authenticateBiometric(
                activity = activity,
                onSuccess = { lockController.unlock() },
                onError = { err ->
                    statusMessage = err
                    isError = false
                }
            )
        }
    }

    fun handleCompletePin(pin: String) {
        when (mode) {
            LockScreenMode.UNLOCK -> {
                when (val result = preferences.verifyPin(pin)) {
                    is PinVerifyResult.Success -> {
                        lockController.unlock()
                    }
                    is PinVerifyResult.Incorrect -> {
                        enteredPin = ""
                        isError = true
                        shakeTrigger++
                        statusMessage = "Incorrect PIN • ${result.attemptsRemaining} attempt${if (result.attemptsRemaining == 1) "" else "s"} left"
                    }
                    is PinVerifyResult.LockedOut -> {
                        enteredPin = ""
                        isError = true
                        shakeTrigger++
                        remainingLockoutMs = result.remainingMs
                        statusMessage = "Too many attempts"
                    }
                }
            }
            LockScreenMode.RECOVERY_NEW_PIN -> {
                recoveryFirstPin = pin
                enteredPin = ""
                isError = false
                statusMessage = null
                mode = LockScreenMode.RECOVERY_CONFIRM_PIN
            }
            LockScreenMode.RECOVERY_CONFIRM_PIN -> {
                if (pin == recoveryFirstPin) {
                    preferences.setupPin(pin)
                    lockController.unlock()
                } else {
                    enteredPin = ""
                    recoveryFirstPin = ""
                    isError = true
                    shakeTrigger++
                    statusMessage = "PINs didn't match — enter new PIN again"
                    mode = LockScreenMode.RECOVERY_NEW_PIN
                }
            }
        }
    }

    val isLockedOut = mode == LockScreenMode.UNLOCK && remainingLockoutMs > 0L

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Lock emblem with blurred icon swap
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BlurredIconSwap(
                        targetState = mode == LockScreenMode.UNLOCK,
                        action = MotionAction.UNLOCK_APP
                    ) { isUnlockMode ->
                        Icon(
                            imageVector = if (isUnlockMode) Icons.Rounded.Lock else Icons.Rounded.LockReset,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = when (mode) {
                        LockScreenMode.UNLOCK -> "Bracelet Pricing"
                        LockScreenMode.RECOVERY_NEW_PIN -> "Set New PIN"
                        LockScreenMode.RECOVERY_CONFIRM_PIN -> "Confirm New PIN"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                val subtitleText = when {
                    isLockedOut -> {
                        val secs = ((remainingLockoutMs + 999L) / 1000L).coerceAtLeast(1L)
                        "Too many failed attempts. Try again in ${secs}s"
                    }
                    statusMessage != null -> statusMessage!!
                    mode == LockScreenMode.UNLOCK -> "Enter your 4-digit PIN to unlock"
                    mode == LockScreenMode.RECOVERY_NEW_PIN -> "Choose a new 4-digit PIN"
                    else -> "Re-enter your new 4-digit PIN"
                }

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError || isLockedOut) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            PinDotsRow(
                enteredLength = enteredPin.length,
                maxLength = PinCrypto.PIN_LENGTH,
                isError = isError || isLockedOut,
                shakeTrigger = shakeTrigger
            )

            Spacer(modifier = Modifier.height(6.dp))

            PinNumericKeypad(
                enabled = !isLockedOut,
                showBiometric = mode == LockScreenMode.UNLOCK && biometricReady && activity != null,
                onDigit = { digit ->
                    if (enteredPin.length < PinCrypto.PIN_LENGTH) {
                        isError = false
                        statusMessage = null
                        val next = enteredPin + digit
                        enteredPin = next
                        if (next.length == PinCrypto.PIN_LENGTH) {
                            handleCompletePin(next)
                        }
                    }
                },
                onBackspace = {
                    if (enteredPin.isNotEmpty()) {
                        enteredPin = enteredPin.dropLast(1)
                    }
                },
                onBiometricClick = {
                    if (activity != null) {
                        BiometricAuthHelper.authenticateBiometric(
                            activity = activity,
                            onSuccess = { lockController.unlock() },
                            onError = { err ->
                                statusMessage = err
                                isError = true
                            }
                        )
                    }
                }
            )

            if (mode == LockScreenMode.UNLOCK && deviceCredentialReady && activity != null) {
                TextButton(
                    onClick = {
                        BiometricAuthHelper.authenticateDeviceCredential(
                            activity = activity,
                            onSuccess = {
                                preferences.clearFailedAttempts()
                                remainingLockoutMs = 0L
                                enteredPin = ""
                                recoveryFirstPin = ""
                                isError = false
                                statusMessage = null
                                mode = LockScreenMode.RECOVERY_NEW_PIN
                            },
                            onError = { err ->
                                statusMessage = err
                                isError = true
                            }
                        )
                    }
                ) {
                    Text(
                        text = "Forgot PIN? Verify with device lock",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (mode != LockScreenMode.UNLOCK) {
                Button(
                    onClick = {
                        preferences.disablePin()
                        lockController.unlock()
                    }
                ) {
                    Text("Turn Off App Lock Instead")
                }
            }
        }
    }
}
