package com.bracelet.pricing.ui.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.bracelet.pricing.security.AutoLockTimeout
import com.bracelet.pricing.security.BiometricAuthHelper
import com.bracelet.pricing.security.BiometricStatus
import com.bracelet.pricing.ui.components.ThemedCard
import com.bracelet.pricing.ui.components.horizontalFadingEdge
import com.bracelet.pricing.ui.components.verticalFadingEdge
import com.bracelet.pricing.ui.motion.MotionPreference
import com.bracelet.pricing.ui.settings.components.PinDialogMode
import com.bracelet.pricing.ui.settings.components.PinSetupDialog
import com.bracelet.pricing.ui.settings.components.ThemePreviewCard
import com.bracelet.pricing.ui.theme.AppThemeId
import com.bracelet.pricing.ui.theme.LocalThemeVisualSpec
import com.bracelet.pricing.ui.theme.ThemeCategory

/**
 * Settings screen hosting:
 * - **Security & App Lock** (4-digit PIN, Biometric unlock, Auto-Lock delay)
 * - **Motion & Haptics** (Frequency-aware Adaptive / Expressive / Reduced + Haptics toggle)
 * - **15-Theme Gallery** organized with Hick's Law category pills and masked fading edges
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onScrollOffsetChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedTheme by viewModel.selectedTheme.collectAsState()
    val selectedCategory by viewModel.selectedThemeCategory.collectAsState()
    val motionPreference by viewModel.motionPreference.collectAsState()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsState()
    val security by viewModel.securitySettings.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val spec = LocalThemeVisualSpec.current
    val listState = rememberLazyListState()

    val scrollPx by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex * 220 + listState.firstVisibleItemScrollOffset).toFloat()
        }
    }
    LaunchedEffect(scrollPx) {
        onScrollOffsetChange(scrollPx)
    }

    val biometricStatus = remember(context) { BiometricAuthHelper.getBiometricStatus(context) }
    var activePinDialog by remember { mutableStateOf<PinDialogMode?>(null) }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessage()
        }
    }

    activePinDialog?.let { dialogMode ->
        PinSetupDialog(
            mode = dialogMode,
            onVerifyCurrentPin = { pin -> viewModel.verifyPin(pin) },
            onPinCreated = { pin ->
                viewModel.savePin(pin, isChange = dialogMode == PinDialogMode.CHANGE)
                activePinDialog = null
            },
            onVerifiedToDisable = {
                viewModel.disablePin()
                activePinDialog = null
            },
            onDismiss = { activePinDialog = null }
        )
    }

    val visibleThemes = remember(selectedCategory) {
        if (selectedCategory == ThemeCategory.ALL) AppThemeId.entries
        else AppThemeId.entries.filter { it.category == selectedCategory }
    }
    val themeRows = remember(visibleThemes) { visibleThemes.chunked(2) }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Settings & Themes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Aesthetics, adaptive motion & app lock",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = spec.chromeBarColor
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalFadingEdge(topFade = 8.dp, bottomFade = 16.dp),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // --- SECURITY & APP LOCK SECTION ---
            item(key = "security_card") {
                ThemedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Security & App Lock",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "4-Digit PIN Lock",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (security.isPinEnabled) {
                                        "Protects your pricing, profit & inventory"
                                    } else {
                                        "Require a 4-digit PIN when opening the app"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = security.isPinEnabled,
                                onCheckedChange = { enable ->
                                    activePinDialog = if (enable) PinDialogMode.CREATE else PinDialogMode.VERIFY_TO_DISABLE
                                }
                            )
                        }

                        if (security.isPinEnabled) {
                            HorizontalDivider(color = spec.alphaDividerColor)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Biometric Unlock",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = biometricStatus.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = security.isBiometricEnabled,
                                    enabled = biometricStatus == BiometricStatus.AVAILABLE,
                                    onCheckedChange = { enable ->
                                        if (enable && activity != null) {
                                            BiometricAuthHelper.authenticateBiometric(
                                                activity = activity,
                                                title = "Confirm Biometrics",
                                                subtitle = "Verify your fingerprint or face to enable biometric unlock",
                                                onSuccess = { viewModel.setBiometricEnabled(true) },
                                                onError = { err -> viewModel.showMessage(err) }
                                            )
                                        } else {
                                            viewModel.setBiometricEnabled(false)
                                        }
                                    }
                                )
                            }

                            HorizontalDivider(color = spec.alphaDividerColor)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Auto-Lock When Leaving App",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    AutoLockTimeout.entries.forEach { option ->
                                        FilterChip(
                                            selected = security.autoLockTimeout == option,
                                            onClick = { viewModel.setAutoLockTimeout(option) },
                                            label = { Text(option.label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { activePinDialog = PinDialogMode.CHANGE },
                                    shape = spec.controlShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Password,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(" Change PIN", style = MaterialTheme.typography.labelMedium)
                                }

                                FilledTonalButton(
                                    onClick = { viewModel.lockNow() },
                                    shape = spec.controlShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(" Lock Now", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // --- MOTION & HAPTICS SECTION (Frequency-Aware Motion Budget) ---
            item(key = "motion_card") {
                ThemedCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Animation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Motion & Tactile Feel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MotionPreference.entries.forEach { pref ->
                                    FilterChip(
                                        selected = motionPreference == pref,
                                        onClick = { viewModel.setMotionPreference(pref) },
                                        label = { Text(pref.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Text(
                                text = motionPreference.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = spec.alphaDividerColor)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Vibration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Tactile Haptics",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Subtle vibration synced with press & save flourishes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = hapticsEnabled,
                                onCheckedChange = viewModel::setHapticsEnabled
                            )
                        }
                    }
                }
            }

            // --- THEME GALLERY HEADER & HICK'S LAW CATEGORY PILLS ---
            item(key = "theme_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "UI Themes (${AppThemeId.entries.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Active: ${selectedTheme.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalFadingEdge(startFade = 6.dp, endFade = 20.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemeCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { viewModel.selectThemeCategory(cat) },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            // --- 2-COLUMN THEME GALLERY ROWS ---
            themeRows.forEachIndexed { rowIndex, rowThemes ->
                item(key = "theme_row_${selectedCategory.name}_$rowIndex") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowThemes.forEach { themeId ->
                            ThemePreviewCard(
                                themeId = themeId,
                                isSelected = selectedTheme == themeId,
                                onSelect = { viewModel.selectTheme(themeId) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowThemes.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
