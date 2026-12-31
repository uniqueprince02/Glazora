package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.WidgetCatalog
import com.example.model.WidgetCategory
import com.example.model.WidgetDesign
import com.example.model.WidgetSizePreset
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlazoraBrandLogo
import com.example.ui.components.WidgetPreviewSurface
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassGold
import com.example.ui.theme.GlassRose
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme
import com.example.ui.viewmodel.GlazoraUiState

private sealed interface HomeViewMode {
    data object Categories : HomeViewMode
    data object SearchResults : HomeViewMode
    data class CategoryDetail(val category: WidgetCategory) : HomeViewMode
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeGalleryScreen(
    uiState: GlazoraUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (WidgetCategory) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenEditor: (WidgetDesign, WidgetSizePreset) -> Unit,
    onUnlockDesignWithDay: (String, (Boolean) -> Unit) -> Unit,
    onNavigateRewards: () -> Unit,
    contentPadding: PaddingValues,
    isWideLayout: Boolean
) {
    val glass = GlazoraTheme.glass
    var previewDesign by remember { mutableStateOf<WidgetDesign?>(null) }
    var openedCategory by remember { mutableStateOf<WidgetCategory?>(null) }

    BackHandler(enabled = openedCategory != null && uiState.searchQuery.isBlank()) {
        openedCategory = null
        onCategorySelect(WidgetCategory.ALL)
    }

    val viewMode: HomeViewMode = when {
        uiState.searchQuery.isNotBlank() -> HomeViewMode.SearchResults
        openedCategory != null -> HomeViewMode.CategoryDetail(openedCategory!!)
        else -> HomeViewMode.Categories
    }

    val gridColumns = if (isWideLayout) GridCells.Adaptive(minSize = 220.dp) else GridCells.Fixed(2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_gallery_grid")
    ) {
        AnimatedContent(
            targetState = viewMode,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            },
            label = "home_view_mode_transition"
        ) { mode ->
            when (mode) {
                is HomeViewMode.Categories -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = contentPadding.calculateTopPadding() + 10.dp,
                            bottom = contentPadding.calculateBottomPadding() + 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "header") {
                            HomeBrandHeader()
                        }

                        item(key = "search") {
                            GlassSearchBar(
                                query = uiState.searchQuery,
                                onQueryChange = onSearchChange
                            )
                        }

                        item(key = "newly_added_hero") {
                            NewlyAddedHeroCard(
                                designs = WidgetCatalog.newlyAddedDesigns,
                                batteryPercent = uiState.deviceCapabilities.batteryPercent,
                                isCharging = uiState.deviceCapabilities.isCharging,
                                hasFlash = uiState.deviceCapabilities.hasFlash,
                                onDesignClick = { previewDesign = it }
                            )
                        }

                        item(key = "categories_label") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.section_categories),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = "${WidgetCatalog.browsableCategories.size} collections",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textMuted
                                )
                            }
                        }

                        items(
                            items = WidgetCatalog.browsableCategories,
                            key = { "cat_${it.name}" }
                        ) { category ->
                            val categoryDesigns = remember(category, uiState.favoriteIds) {
                                WidgetCatalog.designsForCategory(category, uiState.favoriteIds)
                            }
                            val sampleDesign = remember(category, uiState.favoriteIds) {
                                WidgetCatalog.previewDesignForCategory(category, uiState.favoriteIds)
                            }
                            CategoryPreviewCard(
                                category = category,
                                count = categoryDesigns.size,
                                previewDesign = sampleDesign,
                                batteryPercent = uiState.deviceCapabilities.batteryPercent,
                                isCharging = uiState.deviceCapabilities.isCharging,
                                hasFlash = uiState.deviceCapabilities.hasFlash,
                                onClick = {
                                    openedCategory = category
                                    onCategorySelect(category)
                                }
                            )
                        }
                    }
                }

                is HomeViewMode.SearchResults -> {
                    val searchResults = remember(uiState.searchQuery) {
                        WidgetCatalog.allDesigns.filter { design ->
                            design.title.contains(uiState.searchQuery, ignoreCase = true) ||
                                design.subtitle.contains(uiState.searchQuery, ignoreCase = true) ||
                                design.type.displayName.contains(uiState.searchQuery, ignoreCase = true) ||
                                design.type.category.label.contains(uiState.searchQuery, ignoreCase = true)
                        }
                    }

                    LazyVerticalGrid(
                        columns = gridColumns,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = contentPadding.calculateTopPadding() + 10.dp,
                            bottom = contentPadding.calculateBottomPadding() + 24.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            HomeBrandHeader()
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            GlassSearchBar(
                                query = uiState.searchQuery,
                                onQueryChange = onSearchChange
                            )
                        }

                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.section_search_results),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = "${searchResults.size} found",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textMuted
                                )
                            }
                        }

                        if (searchResults.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                EmptyGalleryCard(
                                    icon = Icons.Rounded.Search,
                                    title = stringResource(R.string.empty_search_title),
                                    description = stringResource(R.string.empty_search_desc),
                                    actionLabel = stringResource(R.string.clear_search),
                                    onAction = { onSearchChange("") }
                                )
                            }
                        } else {
                            items(searchResults, key = { it.id }) { design ->
                                WidgetGalleryCard(
                                    design = design,
                                    isFavorite = uiState.favoriteIds.contains(design.id),
                                    isUnlocked = uiState.rewardState.isDesignUnlocked(design),
                                    batteryPercent = uiState.deviceCapabilities.batteryPercent,
                                    isCharging = uiState.deviceCapabilities.isCharging,
                                    hasFlash = uiState.deviceCapabilities.hasFlash,
                                    onToggleFavorite = { onToggleFavorite(design.id) },
                                    onClick = { previewDesign = design }
                                )
                            }
                        }
                    }
                }

                is HomeViewMode.CategoryDetail -> {
                    val category = mode.category
                    val itemsInCategory = remember(category, uiState.favoriteIds) {
                        WidgetCatalog.designsForCategory(category, uiState.favoriteIds)
                    }

                    LazyVerticalGrid(
                        columns = gridColumns,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("category_detail_grid_${category.name.lowercase()}"),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = contentPadding.calculateTopPadding() + 8.dp,
                            bottom = contentPadding.calculateBottomPadding() + 24.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            CategoryDetailHeader(
                                category = category,
                                count = itemsInCategory.size,
                                onBack = {
                                    openedCategory = null
                                    onCategorySelect(WidgetCategory.ALL)
                                }
                            )
                        }

                        if (itemsInCategory.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                EmptyGalleryCard(
                                    icon = Icons.Rounded.FavoriteBorder,
                                    title = stringResource(R.string.empty_favorites_title),
                                    description = stringResource(R.string.empty_favorites_desc),
                                    actionLabel = stringResource(R.string.browse_gallery),
                                    onAction = {
                                        openedCategory = null
                                        onCategorySelect(WidgetCategory.ALL)
                                    }
                                )
                            }
                        } else {
                            items(itemsInCategory, key = { it.id }) { design ->
                                WidgetGalleryCard(
                                    design = design,
                                    isFavorite = uiState.favoriteIds.contains(design.id),
                                    isUnlocked = uiState.rewardState.isDesignUnlocked(design),
                                    batteryPercent = uiState.deviceCapabilities.batteryPercent,
                                    isCharging = uiState.deviceCapabilities.isCharging,
                                    hasFlash = uiState.deviceCapabilities.hasFlash,
                                    onToggleFavorite = { onToggleFavorite(design.id) },
                                    onClick = { previewDesign = design }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Live Preview Detail Bottom Sheet
    previewDesign?.let { design ->
        WidgetPreviewSheet(
            design = design,
            isFavorite = uiState.favoriteIds.contains(design.id),
            batteryPercent = uiState.deviceCapabilities.batteryPercent,
            isCharging = uiState.deviceCapabilities.isCharging,
            hasFlash = uiState.deviceCapabilities.hasFlash,
            onToggleFavorite = { onToggleFavorite(design.id) },
            isUnlocked = uiState.rewardState.isDesignUnlocked(design),
            storedProDays = uiState.rewardState.storedProDays,
            unlockExpiryMillis = if (uiState.rewardState.hasActiveAllPro()) {
                uiState.rewardState.allProUnlockExpiryMillis
            } else {
                uiState.rewardState.designExpiryMillis(design.id)
            },
            onUnlockWithDay = {
                onUnlockDesignWithDay(design.id) { ok ->
                    if (ok) {
                        previewDesign = null
                        onOpenEditor(design, design.defaultSize)
                    }
                }
            },
            onGetMoreDays = {
                previewDesign = null
                onNavigateRewards()
            },
            onCustomise = { size ->
                previewDesign = null
                onOpenEditor(design, size)
            },
            onDismiss = { previewDesign = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        )
    }
}

@Composable
private fun HomeBrandHeader() {
    val glass = GlazoraTheme.glass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlazoraBrandLogo(size = 44.dp)
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = CinzelFontFamily,
                        letterSpacing = 1.6.sp
                    ),
                    color = glass.textPrimary
                )
                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.accent.copy(alpha = 0.88f)
                )
            }
        }

        GlassPanel(
            cornerRadius = 50.dp,
            elevation = 4.dp,
            fillAlphaTop = 0.14f,
            fillAlphaBottom = 0.05f
        ) {
            Text(
                text = "${WidgetCatalog.allDesigns.size} Glass",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val glass = GlazoraTheme.glass
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        elevation = 6.dp,
        fillAlphaTop = 0.14f,
        fillAlphaBottom = 0.05f
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.search_widgets_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.textMuted
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.accent)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("clear_search_icon")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.clear_search),
                            tint = glass.textSecondary
                        )
                    }
                }
            },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = glass.textPrimary,
                unfocusedTextColor = glass.textPrimary,
                cursorColor = glass.accent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gallery_search_input")
        )
    }
}

@Composable
private fun NewlyAddedHeroCard(
    designs: List<WidgetDesign>,
    batteryPercent: Int,
    isCharging: Boolean,
    hasFlash: Boolean,
    onDesignClick: (WidgetDesign) -> Unit
) {
    val glass = GlazoraTheme.glass
    val highlights = remember(designs) {
        listOfNotNull(
            designs.firstOrNull { it.id == "year_progress_horizon" },
            designs.firstOrNull { it.id == "device_info_pulse" }
        ).ifEmpty { designs.take(2) }
    }

    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("newly_added_hero_card"),
        cornerRadius = 28.dp,
        elevation = 10.dp,
        accentTint = glass.accent,
        fillAlphaTop = 0.22f,
        fillAlphaBottom = 0.08f,
        borderAlphaTop = 0.50f,
        borderAlphaBottom = 0.16f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(glass.accent.copy(alpha = 0.34f), GlassEmerald.copy(alpha = 0.28f))
                                    )
                                )
                                .border(1.dp, glass.accent.copy(alpha = 0.7f), RoundedCornerShape(50))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = GlassWhite,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = stringResource(R.string.badge_new),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.section_newly_added),
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.newly_added_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
            }

            // Two live side-by-side preview tiles (Year Progress & Device Info)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                highlights.forEach { design ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onDesignClick(design) }
                            .testTag("newly_added_tile_${design.id}"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WidgetPreviewSurface(
                            design = design,
                            batteryPercent = batteryPercent,
                            isCharging = isCharging,
                            hasFlash = hasFlash,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(98.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = design.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = design.defaultSize.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent
                            )
                        }
                    }
                }
            }

            // Remaining newly added designs as quick chips
            val others = designs.filterNot { h -> highlights.any { it.id == h.id } }
            if (others.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(others, key = { "new_chip_${it.id}" }) { design ->
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(GlassWhite.copy(alpha = 0.08f))
                                .border(1.dp, Color(design.accentHex).copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable { onDesignClick(design) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("newly_added_chip_${design.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(design.accentHex))
                            )
                            Text(
                                text = "${design.title} · ${design.defaultSize.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryPreviewCard(
    category: WidgetCategory,
    count: Int,
    previewDesign: WidgetDesign?,
    batteryPercent: Int,
    isCharging: Boolean,
    hasFlash: Boolean,
    onClick: () -> Unit
) {
    val glass = GlazoraTheme.glass
    val accent = remember(category, previewDesign) {
        when (category) {
            WidgetCategory.FAVORITES -> GlassRose
            else -> previewDesign?.let { Color(it.accentHex) } ?: glass.accent
        }
    }

    val icon: ImageVector = remember(category) {
        when (category) {
            WidgetCategory.CLOCKS -> Icons.Rounded.Schedule
            WidgetCategory.TOOLS -> Icons.Rounded.Handyman
            WidgetCategory.MEDIA -> Icons.Rounded.MusicNote
            WidgetCategory.SYSTEM -> Icons.Rounded.Devices
            WidgetCategory.PHOTOS -> Icons.Rounded.PhotoLibrary
            WidgetCategory.FAVORITES -> Icons.Rounded.Favorite
            WidgetCategory.ALL -> Icons.Rounded.AutoAwesome
        }
    }

    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp)
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_${category.name.lowercase()}"),
        cornerRadius = 28.dp,
        elevation = 8.dp,
        accentTint = accent,
        fillAlphaTop = 0.16f,
        fillAlphaBottom = 0.06f,
        borderAlphaTop = 0.42f,
        borderAlphaBottom = 0.14f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // LEFT: Category name, subtitle, icon badge & widget count
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = GlassWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = WidgetCatalog.subtitleForCategory(category),
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassWhite.copy(alpha = 0.10f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (category == WidgetCategory.FAVORITES) {
                                "$count saved"
                            } else {
                                "$count widgets"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = null,
                        tint = glass.textMuted,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // RIGHT: Live widget preview
            if (previewDesign != null) {
                WidgetPreviewSurface(
                    design = previewDesign,
                    batteryPercent = batteryPercent,
                    isCharging = isCharging,
                    hasFlash = hasFlash,
                    modifier = Modifier
                        .width(152.dp)
                        .height(94.dp)
                )
            } else {
                GlassPanel(
                    modifier = Modifier
                        .width(152.dp)
                        .height(94.dp),
                    cornerRadius = 20.dp,
                    accentTint = GlassRose,
                    fillAlphaTop = 0.14f,
                    fillAlphaBottom = 0.04f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = GlassRose.copy(alpha = 0.85f),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap hearts to save",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryDetailHeader(
    category: WidgetCategory,
    count: Int,
    onBack: () -> Unit
) {
    val glass = GlazoraTheme.glass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassPanel(
            cornerRadius = 50.dp,
            elevation = 4.dp,
            fillAlphaTop = 0.16f,
            fillAlphaBottom = 0.06f
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("category_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = GlassWhite
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.label,
                style = MaterialTheme.typography.headlineMedium,
                color = glass.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = WidgetCatalog.subtitleForCategory(category),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        GlassPanel(
            cornerRadius = 50.dp,
            elevation = 4.dp,
            fillAlphaTop = 0.14f,
            fillAlphaBottom = 0.05f
        ) {
            Text(
                text = "$count items",
                style = MaterialTheme.typography.labelSmall,
                color = glass.accent,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun EmptyGalleryCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val glass = GlazoraTheme.glass
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        cornerRadius = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = glass.accent,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = glass.accent.copy(alpha = 0.25f),
                    contentColor = GlassWhite
                ),
                modifier = Modifier.testTag("empty_state_reset_button")
            ) {
                Text(text = actionLabel)
            }
        }
    }
}

@Composable
fun WidgetGalleryCard(
    design: WidgetDesign,
    isFavorite: Boolean,
    batteryPercent: Int,
    isCharging: Boolean,
    hasFlash: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isUnlocked: Boolean = design.isFree
) {
    val glass = GlazoraTheme.glass
    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("widget_card_${design.id}"),
        cornerRadius = 22.dp,
        accentTint = Color(design.accentHex)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                WidgetPreviewSurface(
                    design = design,
                    batteryPercent = batteryPercent,
                    isCharging = isCharging,
                    hasFlash = hasFlash,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    TierBadge(isFree = design.isFree, isUnlocked = isUnlocked)
                }
                if (design.isNewlyAdded) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(glass.accent.copy(alpha = 0.28f))
                            .border(1.dp, glass.accent.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.badge_new),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = GlassWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = design.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${design.type.displayName} · ${design.defaultSize.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_button_${design.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.favorite_remove else R.string.favorite_add
                        ),
                        tint = if (isFavorite) GlassRose else glass.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TierBadge(isFree: Boolean, isUnlocked: Boolean = isFree) {
    val (bg, fg, label, icon) = when {
        isFree -> Quad(
            GlassEmerald.copy(alpha = 0.22f),
            GlassEmerald,
            stringResource(R.string.badge_free),
            null
        )
        isUnlocked -> Quad(
            GlassEmerald.copy(alpha = 0.22f),
            GlassEmerald,
            stringResource(R.string.badge_unlocked),
            Icons.Rounded.CheckCircle
        )
        else -> Quad(
            GlassGold.copy(alpha = 0.22f),
            GlassGold,
            stringResource(R.string.badge_pro),
            Icons.Rounded.Lock
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = stringResource(if (isUnlocked) R.string.cd_free_badge else R.string.cd_premium_badge),
                tint = fg,
                modifier = Modifier.size(10.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WidgetPreviewSheet(
    design: WidgetDesign,
    isFavorite: Boolean,
    batteryPercent: Int,
    isCharging: Boolean,
    hasFlash: Boolean,
    onToggleFavorite: () -> Unit,
    isUnlocked: Boolean,
    storedProDays: Int,
    unlockExpiryMillis: Long,
    onUnlockWithDay: () -> Unit,
    onGetMoreDays: () -> Unit,
    onCustomise: (WidgetSizePreset) -> Unit,
    onDismiss: () -> Unit,
    sheetState: androidx.compose.material3.SheetState
) {
    val glass = GlazoraTheme.glass
    var selectedSize by remember(design.id) { mutableStateOf(design.defaultSize) }

    val targetPreviewHeight = when (selectedSize) {
        WidgetSizePreset.SIZE_1X1 -> 112.dp
        WidgetSizePreset.SIZE_2X1, WidgetSizePreset.SIZE_4X1 -> 104.dp
        WidgetSizePreset.SIZE_2X2 -> 148.dp
        WidgetSizePreset.SIZE_4X2 -> 156.dp
        WidgetSizePreset.SIZE_4X4 -> 208.dp
    }
    val targetPreviewWidthFraction = when (selectedSize) {
        WidgetSizePreset.SIZE_1X1 -> 0.44f
        WidgetSizePreset.SIZE_2X1, WidgetSizePreset.SIZE_2X2 -> 0.68f
        else -> 1f
    }
    val previewHeight by animateDpAsState(
        targetValue = targetPreviewHeight,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "sheet_preview_height"
    )
    val previewWidthFraction by animateFloatAsState(
        targetValue = targetPreviewWidthFraction,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "sheet_preview_width"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = glass.bgTop,
        contentColor = glass.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = design.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = glass.textPrimary
                        )
                        TierBadge(isFree = design.isFree, isUnlocked = isUnlocked)
                    }
                    Text(
                        text = design.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("sheet_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.favorite_remove else R.string.favorite_add
                        ),
                        tint = if (isFavorite) GlassRose else glass.textPrimary
                    )
                }
            }

            // Interactive Size Preview Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(glass.bgBottom.copy(alpha = 0.7f))
                    .border(1.dp, GlassWhite.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                WidgetPreviewSurface(
                    design = design,
                    batteryPercent = batteryPercent,
                    isCharging = isCharging,
                    hasFlash = hasFlash,
                    modifier = Modifier
                        .fillMaxWidth(previewWidthFraction)
                        .height(previewHeight)
                )
            }

            // Size preset selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.preview_size_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WidgetSizePreset.entries) { preset ->
                        val active = selectedSize == preset
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) glass.accent.copy(alpha = 0.25f)
                                    else GlassWhite.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (active) glass.accent else GlassWhite.copy(alpha = 0.18f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedSize = preset }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("size_preset_${preset.label}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) GlassWhite else glass.textSecondary
                            )
                        }
                    }
                }
            }

            // Permission notice (only if widget requires one)
            design.permissionNote?.let { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassWhite.copy(alpha = 0.06f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                    Text(text = note, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                }
            }

            if (isUnlocked) {
                if (!design.isFree && unlockExpiryMillis > System.currentTimeMillis()) {
                    Text(
                        text = "Pro unlocked · ${com.example.data.formatRemainingDuration(unlockExpiryMillis)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = GlassEmerald
                    )
                }
                Button(
                    onClick = { onCustomise(selectedSize) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = glass.accent,
                        contentColor = Color(0xFF060913)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sheet_customise_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_customise),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (storedProDays >= 1) {
                Button(
                    onClick = onUnlockWithDay,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassGold,
                        contentColor = Color(0xFF060913)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sheet_unlock_day_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Unlock 24h (Use 1 of $storedProDays Stored Days)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onGetMoreDays,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassGold,
                        contentColor = Color(0xFF060913)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sheet_get_days_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Watch Ad to Store Pro Days",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
