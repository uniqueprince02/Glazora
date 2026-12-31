package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlazoraBrandLogo
import com.example.ui.components.TapActionAppPickerDialog
import com.example.ui.theme.AuroraAccent
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassGold
import com.example.ui.theme.GlassThemePreset
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme
import com.example.ui.theme.MidnightAccent
import com.example.ui.viewmodel.GlazoraUiState
import com.example.util.DeviceCapabilities
import com.example.util.DeviceTelemetryHelper
import com.example.util.TapActionHelper
import com.example.util.TapActionTarget

@Composable
fun SettingsScreen(
    uiState: GlazoraUiState,
    privacyOptionsRequired: Boolean,
    onShowPrivacyOptions: () -> Unit,
    onSelectTheme: (GlassThemePreset) -> Unit,
    onSetTapAction: (TapActionTarget, String?) -> Unit,
    onToggleLiveSync: (Boolean) -> Unit,
    onReplaySplash: () -> Unit,
    onRefreshCapabilities: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val glass = GlazoraTheme.glass
    val caps = uiState.deviceCapabilities
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var editingTapTarget by remember { mutableStateOf<TapActionTarget?>(null) }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleLiveSync(true)
    }
    val activityPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) DeviceTelemetryHelper.requestSingleStepSample(context)
        onRefreshCapabilities()
    }
    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        onRefreshCapabilities()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("settings_screen"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
            }

            // Glass Theme Picker (Persisted with DataStore)
            item {
                GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Palette, null, tint = glass.accent)
                            Text(
                                text = stringResource(R.string.settings_theme_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassThemePreset.entries.forEach { preset ->
                                val selected = uiState.themePreset == preset
                                val swatchColor = when (preset) {
                                    GlassThemePreset.MIDNIGHT -> MidnightAccent
                                    GlassThemePreset.AURORA -> AuroraAccent
                                    GlassThemePreset.COBALT -> CobaltAccent
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (selected) swatchColor.copy(alpha = 0.22f)
                                            else GlassWhite.copy(alpha = 0.06f)
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) swatchColor else GlassWhite.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { onSelectTheme(preset) }
                                        .padding(12.dp)
                                        .testTag("theme_option_${preset.storageKey}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                    )
                                    Text(
                                        text = preset.displayName.substringBefore(" "),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) GlassWhite else glass.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Widget Tap Actions (Phase 2)
            item {
                GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.TouchApp, null, tint = glass.accent)
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_tap_actions_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = stringResource(R.string.settings_tap_actions_subtitle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textMuted
                                )
                            }
                        }

                        TapActionTarget.entries.forEach { target ->
                            val chosenPkg = uiState.tapActions.packageFor(target)
                            val installedLabel = remember(chosenPkg) {
                                TapActionHelper.resolveInstalledAppLabel(context, chosenPkg)
                            }
                            val isMissing = !chosenPkg.isNullOrBlank() && installedLabel == null
                            val statusText = when {
                                chosenPkg.isNullOrBlank() -> "${target.defaultLabel} (default)"
                                isMissing -> stringResource(R.string.tap_action_missing_fallback, target.defaultLabel)
                                else -> installedLabel!!
                            }
                            val rowIcon = when (target) {
                                TapActionTarget.CLOCK -> Icons.Rounded.Schedule
                                TapActionTarget.CALENDAR -> Icons.Rounded.CalendarMonth
                                TapActionTarget.MUSIC -> Icons.Rounded.MusicNote
                                TapActionTarget.PHOTO -> Icons.Rounded.PhotoLibrary
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassWhite.copy(alpha = 0.06f))
                                    .clickable { editingTapTarget = target }
                                    .padding(horizontal = 12.dp, vertical = 11.dp)
                                    .testTag("tap_action_row_${target.key}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = rowIcon,
                                    contentDescription = null,
                                    tint = if (isMissing) GlassGold else glass.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = target.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = glass.textPrimary
                                    )
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isMissing -> GlassGold
                                            !chosenPkg.isNullOrBlank() -> GlassEmerald
                                            else -> glass.textMuted
                                        }
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = "Choose app",
                                    tint = glass.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Reactive Widget Sync (WorkManager backup + optional Foreground Service)
            item {
                GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, tint = glass.accent)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Instant Live Sync",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = if (uiState.liveSyncEnabled) {
                                        "Foreground service active · Instant updates on time, alarm & battery changes"
                                    } else {
                                        "Optional foreground service (OFF). System callbacks + 15-min WorkManager backup run automatically."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textMuted
                                )
                            }
                            Switch(
                                checked = uiState.liveSyncEnabled,
                                onCheckedChange = { enable ->
                                    if (!enable) {
                                        onToggleLiveSync(false)
                                    } else if (
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleLiveSync(true)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = glass.accent),
                                modifier = Modifier.testTag("live_sync_switch")
                            )
                        }
                    }
                }
            }

            // Launch Experience (Replay Splash)
            item {
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onReplaySplash)
                        .testTag("replay_splash_button"),
                    cornerRadius = 24.dp
                ) {
                    SettingsRowContent(
                        icon = Icons.Rounded.PlayCircle,
                        title = stringResource(R.string.settings_replay_splash),
                        subtitle = stringResource(R.string.settings_replay_splash_desc),
                        tint = glass.accent
                    )
                }
            }

            // Device Status & Permissions (Real Hardware & Permission Checks)
            item {
                GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.settings_permissions_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary
                            )
                            IconButton(
                                onClick = onRefreshCapabilities,
                                modifier = Modifier.testTag("refresh_capabilities_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Refresh device status",
                                    tint = glass.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        CapabilityRow(
                            icon = Icons.Rounded.FlashlightOn,
                            label = stringResource(R.string.settings_flash_label),
                            status = if (caps.hasFlash) "Available" else "Not present",
                            granted = caps.hasFlash
                        )
                        CapabilityRow(
                            icon = Icons.Rounded.BlurOn,
                            label = "Real Blur Rendering",
                            status = if (caps.supportsRealBlur) "Android 12+ Blur" else "Translucent Fallback",
                            granted = caps.supportsRealBlur
                        )
                        CapabilityRow(
                            icon = Icons.Rounded.NotificationsActive,
                            label = stringResource(R.string.settings_notification_access),
                            status = if (caps.notificationAccessGranted) {
                                "Granted · Reads active media title & playback only"
                            } else {
                                "Tap to allow · Only needed for Music Player widget"
                            },
                            granted = caps.notificationAccessGranted,
                            onClick = { DeviceCapabilities.openNotificationListenerSettings(context) }
                        )
                        CapabilityRow(
                            icon = Icons.Rounded.BarChart,
                            label = stringResource(R.string.settings_usage_access),
                            status = if (caps.usageAccessGranted) {
                                "Granted · Powers Data Usage & Screen Time widgets"
                            } else {
                                "Tap to allow · Needed for Data Usage & Screen Time"
                            },
                            granted = caps.usageAccessGranted,
                            onClick = { DeviceCapabilities.openUsageAccessSettings(context) }
                        )
                        CapabilityRow(
                            icon = Icons.Rounded.DirectionsWalk,
                            label = "Physical Activity",
                            status = when {
                                !caps.hasStepCounterSensor -> "No hardware step sensor detected"
                                caps.activityRecognitionGranted -> "Granted · Powers real hardware Step Counter widget"
                                else -> "Tap to allow · Needed for Step Counter widget"
                            },
                            granted = caps.activityRecognitionGranted && caps.hasStepCounterSensor,
                            onClick = if (caps.hasStepCounterSensor && !caps.activityRecognitionGranted) {
                                { activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }
                            } else null
                        )
                        CapabilityRow(
                            icon = Icons.Rounded.DoNotDisturbOn,
                            label = "Do Not Disturb Access",
                            status = if (caps.dndAccessGranted) {
                                "Granted · Allows Silent mode switching in Sound Mode widget"
                            } else {
                                "Tap to allow · Needed for Silent mode toggle"
                            },
                            granted = caps.dndAccessGranted,
                            onClick = { DeviceCapabilities.openDndAccessSettings(context) }
                        )
                        CapabilityRow(
                            icon = Icons.Rounded.Bluetooth,
                            label = "Bluetooth Status",
                            status = when {
                                !caps.hasBluetoothAdapter -> "No Bluetooth hardware detected"
                                caps.bluetoothConnectGranted -> "Granted · Shows real Bluetooth ON/OFF state"
                                else -> "Tap to allow · Optional for Bluetooth widget status"
                            },
                            granted = caps.hasBluetoothAdapter && caps.bluetoothConnectGranted,
                            onClick = when {
                                !caps.hasBluetoothAdapter -> null
                                !caps.bluetoothConnectGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                                    { bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) }
                                }
                                else -> {
                                    { DeviceCapabilities.openBluetoothSettings(context) }
                                }
                            }
                        )
                        Text(
                            text = "Photo Frames and Favourite Contacts use Android system pickers — zero storage, contacts, or calling permissions are ever requested.",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Premium Overview
            item {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    accentTint = GlassGold
                ) {
                    SettingsRowContent(
                        icon = Icons.Rounded.WorkspacePremium,
                        title = stringResource(R.string.settings_premium_title),
                        subtitle = stringResource(R.string.settings_premium_desc),
                        tint = GlassGold
                    )
                }
            }

            // About & Legal
            item {
                GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GlazoraBrandLogo(size = 44.dp)
                            Column {
                                Text(
                                    text = "${stringResource(R.string.app_name)} · v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = "Crafted by ${stringResource(R.string.developer_name)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassWhite.copy(alpha = 0.06f))
                                .clickable {
                                    runCatching {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://uniqueprince02.github.io")
                                        )
                                        context.startActivity(intent)
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("developer_page_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = glass.accent, modifier = Modifier.size(20.dp))
                                Column {
                                    Text(stringResource(R.string.settings_developer_page), style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                                    Text("uniqueprince02.github.io", style = MaterialTheme.typography.labelSmall, color = glass.textMuted)
                                }
                            }
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, stringResource(R.string.cd_open_external), tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                        }

                        if (privacyOptionsRequired) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassWhite.copy(alpha = 0.06f))
                                    .clickable(onClick = onShowPrivacyOptions)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("ad_privacy_options_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.PrivacyTip, null, tint = glass.accent, modifier = Modifier.size(20.dp))
                                    Text("Ad Privacy Options", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlassWhite.copy(alpha = 0.06f))
                                .clickable { showPrivacyDialog = true }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("privacy_policy_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.PrivacyTip, null, tint = glass.accent, modifier = Modifier.size(20.dp))
                                Text(stringResource(R.string.settings_privacy_policy), style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = glass.bgTop,
            titleContentColor = glass.textPrimary,
            textContentColor = glass.textSecondary,
            title = { Text(stringResource(R.string.settings_privacy_policy)) },
            text = { Text(stringResource(R.string.privacy_policy_body)) },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.testTag("privacy_dialog_close")
                ) {
                    Text(stringResource(R.string.cd_close), color = glass.accent)
                }
            }
        )
    }

    editingTapTarget?.let { target ->
        TapActionAppPickerDialog(
            target = target,
            selectedPackage = uiState.tapActions.packageFor(target),
            onSelect = { pkg -> onSetTapAction(target, pkg) },
            onDismiss = { editingTapTarget = null }
        )
    }
}

@Composable
private fun SettingsRowContent(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color
) {
    val glass = GlazoraTheme.glass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
        }
    }
}

@Composable
private fun CapabilityRow(
    icon: ImageVector,
    label: String,
    status: String,
    granted: Boolean,
    onClick: (() -> Unit)? = null
) {
    val glass = GlazoraTheme.glass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (granted) GlassEmerald else glass.textSecondary, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
            Text(status, style = MaterialTheme.typography.labelMedium, color = if (granted) GlassEmerald else glass.textMuted)
        }
        if (granted) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GlassEmerald, modifier = Modifier.size(18.dp))
        }
    }
}
