package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.WidgetCatalog
import com.example.model.WidgetConfig
import com.example.ui.components.GlassPanel
import com.example.ui.components.WidgetPreviewSurface
import com.example.ui.theme.GlassRose
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme
import com.example.ui.viewmodel.GlazoraUiState
import com.example.widget.GlazoraWidgetProvider
import com.example.widget.WidgetPinHelper

@Composable
fun MyWidgetsScreen(
    uiState: GlazoraUiState,
    onEditConfig: (WidgetConfig) -> Unit,
    onDeleteConfig: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBrowseGallery: () -> Unit,
    contentPadding: PaddingValues,
    isWideLayout: Boolean
) {
    val context = LocalContext.current
    val glass = GlazoraTheme.glass
    var showManualDialog by remember { mutableStateOf(false) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    val gridColumns = if (isWideLayout) GridCells.Adaptive(minSize = 240.dp) else GridCells.Fixed(2)

    LazyVerticalGrid(
        columns = gridColumns,
        modifier = Modifier
            .fillMaxSize()
            .testTag("my_widgets_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.my_widgets_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = glass.textPrimary
                )
                Text(
                    text = stringResource(R.string.my_widgets_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
            }
        }

        // Saved Custom Widgets Section
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Customised Designs",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary
                )
                Text(
                    text = "${uiState.savedConfigs.size} saved",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textMuted
                )
            }
        }

        if (uiState.savedConfigs.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentTint = glass.accent
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Widgets, null, tint = glass.accent, modifier = Modifier.size(40.dp))
                        Text(
                            text = "Create your first glass widget",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Open any widget in the gallery, tap Customise, and save or pin it directly to your home screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onBrowseGallery,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = glass.accent.copy(alpha = 0.25f),
                                contentColor = GlassWhite
                            ),
                            modifier = Modifier.testTag("my_widgets_browse_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.browse_gallery))
                        }
                    }
                }
            }
        } else {
            items(uiState.savedConfigs, key = { "cfg_${it.id}" }) { config ->
                val design = WidgetCatalog.allDesigns.firstOrNull { it.id == config.designId }
                    ?: WidgetCatalog.allDesigns.first()
                GlassPanel(
                    modifier = Modifier.fillMaxWidth().testTag("saved_config_card_${config.id}"),
                    cornerRadius = config.cornerRadiusDp.dp.coerceIn(14.dp, 28.dp),
                    accentTint = Color(config.primaryColorHex)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetPreviewSurface(
                            design = design.copy(accentHex = config.primaryColorHex),
                            batteryPercent = uiState.deviceCapabilities.batteryPercent,
                            isCharging = uiState.deviceCapabilities.isCharging,
                            hasFlash = uiState.deviceCapabilities.hasFlash,
                            modifier = Modifier.fillMaxWidth().height(92.dp),
                            config = config
                        )
                        Column {
                            Text(
                                text = config.label.ifBlank { design.title },
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${design.type.displayName} · ${config.sizePreset.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.textMuted,
                                maxLines = 1
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onEditConfig(config) }) {
                                Icon(Icons.Rounded.Edit, "Edit", tint = glass.accent, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = {
                                val ok = WidgetPinHelper.requestPin(context, config)
                                if (ok) {
                                    Toast.makeText(context, context.getString(R.string.editor_pin_sent_toast), Toast.LENGTH_SHORT).show()
                                    GlazoraWidgetProvider.updateAllWidgets(context)
                                } else {
                                    showManualDialog = true
                                }
                            }) {
                                Icon(Icons.Rounded.AddToHomeScreen, "Pin to home", tint = GlassWhite, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { pendingDeleteId = config.id }) {
                                Icon(Icons.Rounded.DeleteOutline, "Delete", tint = GlassRose, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Saved Favorites Section
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.saved_favorites_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary
                )
                Text(
                    text = "${uiState.favoriteDesigns.size} saved",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textMuted
                )
            }
        }

        if (uiState.favoriteDesigns.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Text(
                        text = stringResource(R.string.empty_favorites_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    )
                }
            }
        } else {
            items(uiState.favoriteDesigns, key = { "saved_${it.id}" }) { design ->
                WidgetGalleryCard(
                    design = design,
                    isFavorite = true,
                    isUnlocked = uiState.rewardState.isDesignUnlocked(design),
                    batteryPercent = uiState.deviceCapabilities.batteryPercent,
                    isCharging = uiState.deviceCapabilities.isCharging,
                    hasFlash = uiState.deviceCapabilities.hasFlash,
                    onToggleFavorite = { onToggleFavorite(design.id) },
                    onClick = { onEditConfig(WidgetConfig.fromDesign(design)) }
                )
            }
        }
    }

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

    pendingDeleteId?.let { idToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            containerColor = glass.bgTop,
            title = { Text("Remove Saved Design?") },
            text = { Text("Widgets already placed on your home screen keep working until you remove them there.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteConfig(idToDelete)
                    pendingDeleteId = null
                }) {
                    Text("Delete", color = GlassRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("Cancel", color = glass.textSecondary)
                }
            }
        )
    }
}
