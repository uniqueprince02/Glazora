package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GlassColorPresets
import com.example.model.WidgetCatalog
import com.example.model.WidgetConfig
import com.example.model.WidgetFontChoice
import com.example.model.WidgetSizePreset
import com.example.model.WidgetType
import com.example.ui.components.GlassPanel
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.Phase3EditorControls
import com.example.ui.components.PhaseAEditorControls
import com.example.ui.components.WidgetPreviewSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.util.DeviceCapabilities
import com.example.util.DeviceCapabilitiesState
import com.example.widget.GlazoraWidgetProvider
import com.example.widget.WidgetPinHelper

private enum class EditorTab(val label: String) {
    DESIGN("Design"),
    COLOUR("Colour"),
    GLASS("Glass"),
    TYPE("Type")
}

@Composable
fun WidgetEditorScreen(
    initialConfig: WidgetConfig,
    capabilities: DeviceCapabilitiesState,
    lastInterstitialShownMillis: Long,
    onInterstitialShown: (Long) -> Unit,
    onSaveConfig: (WidgetConfig) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val glass = GlazoraTheme.glass
    var config by remember(initialConfig.id) { mutableStateOf(initialConfig) }
    var activeTab by remember { mutableStateOf(EditorTab.DESIGN) }
    var showManualDialog by remember { mutableStateOf(false) }
    var permissionDialogType by remember { mutableStateOf<WidgetType?>(null) }

    val activeDesign = remember(config.designId) {
        WidgetCatalog.allDesigns.firstOrNull { it.id == config.designId }
            ?: WidgetCatalog.allDesigns.first()
    }
    val siblingDesigns = remember(activeDesign.type) {
        WidgetCatalog.allDesigns.filter { it.type == activeDesign.type }
    }

    // Android Photo Picker (zero storage permission!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            config = config.copy(photoUri = uri.toString())
        }
    }

    fun executePin() {
        onSaveConfig(config)
        val pinned = WidgetPinHelper.requestPin(context, config)
        if (pinned) {
            Toast.makeText(context, context.getString(R.string.editor_pin_sent_toast), Toast.LENGTH_SHORT).show()
            GlazoraWidgetProvider.updateAllWidgets(context)
        } else {
            showManualDialog = true
        }
    }

    fun onAddToHomeClicked() {
        val freshCaps = DeviceCapabilities.read(context)
        when (activeDesign.type) {
            WidgetType.MUSIC_PLAYER -> if (!freshCaps.notificationAccessGranted) {
                permissionDialogType = WidgetType.MUSIC_PLAYER
                return
            }
            WidgetType.DATA_USAGE -> if (!freshCaps.usageAccessGranted) {
                permissionDialogType = WidgetType.DATA_USAGE
                return
            }
            else -> Unit
        }
        executePin()
    }

    LiquidGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("widget_editor_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back), tint = glass.textPrimary)
                    }
                    Column {
                        Text(stringResource(R.string.editor_title), style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                        Text(activeDesign.type.displayName, style = MaterialTheme.typography.labelMedium, color = glass.accent)
                    }
                }
                Text(
                    text = config.sizePreset.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GlassWhite.copy(alpha = 0.09f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Live Liquid-Glass Preview Stage
            val previewHeight = when (config.sizePreset) {
                WidgetSizePreset.SIZE_1X1 -> 112.dp
                WidgetSizePreset.SIZE_2X1, WidgetSizePreset.SIZE_4X1 -> 98.dp
                WidgetSizePreset.SIZE_2X2 -> 148.dp
                WidgetSizePreset.SIZE_4X2 -> 152.dp
                WidgetSizePreset.SIZE_4X4 -> 186.dp
            }
            val previewWidthFraction = when (config.sizePreset) {
                WidgetSizePreset.SIZE_1X1 -> 0.42f
                WidgetSizePreset.SIZE_2X1, WidgetSizePreset.SIZE_2X2 -> 0.68f
                else -> 0.96f
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .height(216.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(config.primaryColorHex).copy(alpha = 0.24f),
                                glass.bgBottom.copy(alpha = 0.85f),
                                Color(config.secondaryColorHex).copy(alpha = 0.20f)
                            )
                        )
                    )
                    .border(1.dp, GlassWhite.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                val previewTint = Color(config.primaryColorHex)
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth(previewWidthFraction)
                        .height(previewHeight),
                    cornerRadius = config.cornerRadiusDp.dp,
                    elevation = (4f + config.borderGlow * 14f).dp,
                    accentTint = if (config.useGradient) previewTint else previewTint.copy(alpha = 0.7f),
                    fillAlphaTop = (config.transparency + 0.08f).coerceIn(0.08f, 0.92f),
                    fillAlphaBottom = (config.transparency * 0.45f).coerceIn(0.03f, 0.70f),
                    borderAlphaTop = (0.18f + config.borderGlow * 0.72f).coerceIn(0.15f, 0.95f),
                    borderAlphaBottom = (0.05f + config.borderGlow * 0.28f).coerceIn(0.04f, 0.45f)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        WidgetPreviewSurface(
                            design = activeDesign.copy(accentHex = config.primaryColorHex),
                            batteryPercent = capabilities.batteryPercent,
                            isCharging = capabilities.isCharging,
                            hasFlash = capabilities.hasFlash,
                            modifier = Modifier.fillMaxSize(),
                            config = config
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Editor Tab Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) glass.accent.copy(alpha = 0.24f) else GlassWhite.copy(alpha = 0.07f))
                            .border(
                                1.dp,
                                if (selected) glass.accent else GlassWhite.copy(alpha = 0.14f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp)
                            .testTag("editor_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) GlassWhite else glass.textSecondary
                        )
                    }
                }
            }

            // Scrollable Controls Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    EditorTab.DESIGN -> {
                        Text("Variant", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(siblingDesigns, key = { it.id }) { design ->
                                val selected = config.designId == design.id
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) glass.accent.copy(alpha = 0.24f) else GlassWhite.copy(alpha = 0.07f))
                                        .border(1.dp, if (selected) glass.accent else GlassWhite.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                                        .clickable {
                                            config = config.copy(
                                                designId = design.id,
                                                label = design.title,
                                                primaryColorHex = design.accentHex
                                            )
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(design.title, style = MaterialTheme.typography.labelLarge, color = if (selected) GlassWhite else glass.textSecondary)
                                }
                            }
                        }

                        Text("Size Preset", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WidgetSizePreset.entries) { preset ->
                                val selected = config.sizePreset == preset
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) glass.accent.copy(alpha = 0.24f) else GlassWhite.copy(alpha = 0.07f))
                                        .border(1.dp, if (selected) glass.accent else GlassWhite.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                        .clickable { config = config.copy(sizePreset = preset) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(preset.label, style = MaterialTheme.typography.labelSmall, color = if (selected) GlassWhite else glass.textSecondary)
                                }
                            }
                        }

                        if (activeDesign.type == WidgetType.DIGITAL_CLOCK) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("24-Hour Clock Format", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                                Switch(
                                    checked = config.use24HourClock,
                                    onCheckedChange = { config = config.copy(use24HourClock = it) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = glass.accent)
                                )
                            }
                        }

                        if (activeDesign.type == WidgetType.PHOTO) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("editor_pick_photo_button")
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    stringResource(
                                        if (config.photoUri != null) R.string.editor_photo_selected
                                        else R.string.editor_pick_photo
                                    )
                                )
                            }
                        }

                        Phase3EditorControls(
                            widgetType = activeDesign.type,
                            config = config,
                            onConfigChange = { config = it }
                        )

                        PhaseAEditorControls(
                            widgetType = activeDesign.type,
                            config = config,
                            onConfigChange = { config = it }
                        )
                    }

                    EditorTab.COLOUR -> {
                        Text("Glass Colour Presets", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(GlassColorPresets.swatches) { swatch ->
                                val selected = config.primaryColorHex == swatch.primary
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(Color(swatch.primary), Color(swatch.secondary))))
                                        .border(if (selected) 2.5.dp else 1.dp, if (selected) GlassWhite else GlassWhite.copy(alpha = 0.25f), CircleShape)
                                        .clickable {
                                            config = config.copy(
                                                primaryColorHex = swatch.primary,
                                                secondaryColorHex = swatch.secondary
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, null, tint = Color(0xFF060913), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable Dual Gradient", style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                            Switch(
                                checked = config.useGradient,
                                onCheckedChange = { config = config.copy(useGradient = it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = glass.accent)
                            )
                        }

                        // Custom RGB colour picker sliders
                        var red by remember(config.primaryColorHex) { mutableFloatStateOf(Color(config.primaryColorHex).red) }
                        var green by remember(config.primaryColorHex) { mutableFloatStateOf(Color(config.primaryColorHex).green) }
                        var blue by remember(config.primaryColorHex) { mutableFloatStateOf(Color(config.primaryColorHex).blue) }
                        fun commitRgb() {
                            val argb = android.graphics.Color.rgb(
                                (red * 255).toInt(),
                                (green * 255).toInt(),
                                (blue * 255).toInt()
                            )
                            config = config.copy(primaryColorHex = argb.toLong() and 0xFFFFFFFFL)
                        }
                        Text("Custom Colour Picker", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                        LabeledSlider("Red", red, { red = it; commitRgb() }, Color(0xFFFB7185))
                        LabeledSlider("Green", green, { green = it; commitRgb() }, GlassEmerald)
                        LabeledSlider("Blue", blue, { blue = it; commitRgb() }, Color(0xFF60A5FA))
                    }

                    EditorTab.GLASS -> {
                        LabeledSlider(
                            label = "Transparency (${(config.transparency * 100).toInt()}%)",
                            value = config.transparency,
                            onValueChange = { config = config.copy(transparency = it) },
                            range = 0.08f..0.90f,
                            accent = glass.accent
                        )
                        LabeledSlider(
                            label = "Corner Radius (${config.cornerRadiusDp.toInt()} dp)",
                            value = config.cornerRadiusDp,
                            onValueChange = { config = config.copy(cornerRadiusDp = it) },
                            range = 8f..36f,
                            accent = glass.accent
                        )
                        LabeledSlider(
                            label = "Border Glow (${(config.borderGlow * 100).toInt()}%)",
                            value = config.borderGlow,
                            onValueChange = { config = config.copy(borderGlow = it) },
                            range = 0f..1f,
                            accent = glass.accent
                        )
                    }

                    EditorTab.TYPE -> {
                        Text("Font Family", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            WidgetFontChoice.entries.forEach { font ->
                                val selected = config.fontChoice == font
                                val family = when (font) {
                                    WidgetFontChoice.PLUS_JAKARTA -> PlusJakartaFontFamily
                                    WidgetFontChoice.CINZEL -> CinzelFontFamily
                                    WidgetFontChoice.JETBRAINS_MONO -> JetBrainsMonoFontFamily
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) glass.accent.copy(alpha = 0.24f) else GlassWhite.copy(alpha = 0.07f))
                                        .border(1.dp, if (selected) glass.accent else GlassWhite.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                                        .clickable { config = config.copy(fontChoice = font) }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(font.label, fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GlassWhite)
                                }
                            }
                        }

                        LabeledSlider(
                            label = "Text Size (${(config.textScale * 100).toInt()}%)",
                            value = config.textScale,
                            onValueChange = { config = config.copy(textScale = it) },
                            range = 0.75f..1.40f,
                            accent = glass.accent
                        )
                        LabeledSlider(
                            label = "Icon Size (${(config.iconScale * 100).toInt()}%)",
                            value = config.iconScale,
                            onValueChange = { config = config.copy(iconScale = it) },
                            range = 0.75f..1.40f,
                            accent = glass.accent
                        )
                    }
                }
            }

            // Bottom Action Bar (Save & Add to Home Screen)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onSaveConfig(config)
                        GlazoraWidgetProvider.updateAllWidgets(context)
                        Toast.makeText(context, context.getString(R.string.editor_saved_toast), Toast.LENGTH_SHORT).show()
                        val activity = context as? android.app.Activity
                        if (activity != null) {
                            com.example.ads.AdManager.showInterstitialIfAllowed(
                                activity = activity,
                                lastShownMillis = lastInterstitialShownMillis,
                                onShown = onInterstitialShown
                            )
                        }
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("editor_save_button")
                ) {
                    Icon(Icons.Rounded.Bookmark, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_save_widget))
                }
                Button(
                    onClick = ::onAddToHomeClicked,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = glass.accent,
                        contentColor = Color(0xFF060913)
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(50.dp)
                        .testTag("editor_add_home_button")
                ) {
                    Icon(Icons.Rounded.AddToHomeScreen, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_add_home), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Permission Explanation Dialog (asked only when adding widget that needs it)
    permissionDialogType?.let { type ->
        val isMusic = type == WidgetType.MUSIC_PLAYER
        AlertDialog(
            onDismissRequest = { permissionDialogType = null },
            containerColor = glass.bgTop,
            title = { Text(if (isMusic) "Notification Access Needed" else "Usage Access Needed") },
            text = {
                Text(
                    if (isMusic) {
                        "The Music Player widget reads active track info and playback controls through Android Notification Access. You can grant it now or add the widget anyway."
                    } else {
                        "The Data Usage widget reads today's and this month's network totals via Android Usage Access. You can grant it now or add the widget anyway."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        permissionDialogType = null
                        if (isMusic) DeviceCapabilities.openNotificationListenerSettings(context)
                        else DeviceCapabilities.openUsageAccessSettings(context)
                    }
                ) { Text(stringResource(R.string.perm_dialog_grant), color = glass.accent) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        permissionDialogType = null
                        executePin()
                    }
                ) { Text(stringResource(R.string.perm_dialog_skip), color = glass.textSecondary) }
            }
        )
    }

    // Manual Launcher Instructions Fallback
    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = glass.bgTop,
            title = { Text(stringResource(R.string.editor_manual_title)) },
            text = { Text(stringResource(R.string.editor_manual_body)) },
            confirmButton = {
                TextButton(onClick = { showManualDialog = false }) {
                    Text(stringResource(R.string.cd_close), color = glass.accent)
                }
            }
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    accent: Color,
    range: ClosedFloatingPointRange<Float> = 0f..1f
) {
    val glass = GlazoraTheme.glass
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = GlassWhite,
                activeTrackColor = accent,
                inactiveTrackColor = GlassWhite.copy(alpha = 0.16f)
            )
        )
    }
}
