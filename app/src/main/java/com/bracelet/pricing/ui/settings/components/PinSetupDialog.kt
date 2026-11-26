package com.bracelet.pricing.ui.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.bracelet.pricing.data.repository.PinVerifyResult
import com.bracelet.pricing.security.PinCrypto
import com.bracelet.pricing.ui.lock.PinDotsRow
import com.bracelet.pricing.ui.lock.PinNumericKeypad
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec

enum class PinDialogMode {
    CREATE,
    CHANGE,
    VERIFY_TO_DISABLE
}

private enum class PinSetupStep {
    VERIFY_CURRENT,
    ENTER_NEW,
    CONFIRM_NEW
}

/**
 * Reusable modal PIN dialog for creating a new 4-digit PIN, changing an existing PIN,
 * or verifying the current PIN before disabling app lock.
 */
@Composable
fun PinSetupDialog(
    mode: PinDialogMode,
    onVerifyCurrentPin: (String) -> PinVerifyResult,
    onPinCreated: (String) -> Unit,
    onVerifiedToDisable: () -> Unit,
    onDismiss: () -> Unit
) {
    val spec = LocalThemeVisualSpec.current
    var step by remember(mode) {
        mutableStateOf(
            when (mode) {
                PinDialogMode.CREATE -> PinSetupStep.ENTER_NEW
                PinDialogMode.CHANGE, PinDialogMode.VERIFY_TO_DISABLE -> PinSetupStep.VERIFY_CURRENT
            }
        )
    }
    var enteredPin by remember { mutableStateOf("") }
    var firstNewPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }

    fun handleComplete(pin: String) {
        when (step) {
            PinSetupStep.VERIFY_CURRENT -> {
                when (val result = onVerifyCurrentPin(pin)) {
                    is PinVerifyResult.Success -> {
                        if (mode == PinDialogMode.VERIFY_TO_DISABLE) {
                            onVerifiedToDisable()
                        } else {
                            enteredPin = ""
                            errorMessage = null
                            step = PinSetupStep.ENTER_NEW
                        }
                    }
                    is PinVerifyResult.Incorrect -> {
                        enteredPin = ""
                        shakeTrigger++
                        errorMessage = "Wrong PIN (${result.attemptsRemaining} left)"
                    }
                    is PinVerifyResult.LockedOut -> {
                        enteredPin = ""
                        shakeTrigger++
                        val secs = ((result.remainingMs + 999L) / 1000L).coerceAtLeast(1L)
                        errorMessage = "Locked out for ${secs}s"
                    }
                }
            }
            PinSetupStep.ENTER_NEW -> {
                firstNewPin = pin
                enteredPin = ""
                errorMessage = null
                step = PinSetupStep.CONFIRM_NEW
            }
            PinSetupStep.CONFIRM_NEW -> {
                if (pin == firstNewPin) {
                    onPinCreated(pin)
                } else {
                    enteredPin = ""
                    firstNewPin = ""
                    shakeTrigger++
                    errorMessage = "PINs did not match — try again"
                    step = PinSetupStep.ENTER_NEW
                }
            }
        }
    }

    val title = when (step) {
        PinSetupStep.VERIFY_CURRENT -> if (mode == PinDialogMode.VERIFY_TO_DISABLE) "Disable App Lock" else "Verify Current PIN"
        PinSetupStep.ENTER_NEW -> if (mode == PinDialogMode.CREATE) "Create 4-Digit PIN" else "Enter New PIN"
        PinSetupStep.CONFIRM_NEW -> "Confirm 4-Digit PIN"
    }

    val subtitle = errorMessage ?: when (step) {
        PinSetupStep.VERIFY_CURRENT -> "Enter your current 4-digit PIN"
        PinSetupStep.ENTER_NEW -> "Choose a 4-digit PIN to protect your app"
        PinSetupStep.CONFIRM_NEW -> "Re-enter your PIN to confirm"
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = spec.cardShape,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                PinDotsRow(
                    enteredLength = enteredPin.length,
                    maxLength = PinCrypto.PIN_LENGTH,
                    isError = errorMessage != null,
                    shakeTrigger = shakeTrigger
                )

                PinNumericKeypad(
                    buttonSize = 58.dp,
                    onDigit = { d ->
                        if (enteredPin.length < PinCrypto.PIN_LENGTH) {
                            errorMessage = null
                            val next = enteredPin + d
                            enteredPin = next
                            if (next.length == PinCrypto.PIN_LENGTH) {
                                handleComplete(next)
                            }
                        }
                    },
                    onBackspace = {
                        if (enteredPin.isNotEmpty()) {
                            enteredPin = enteredPin.dropLast(1)
                        }
                    }
                )

                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    }
}
