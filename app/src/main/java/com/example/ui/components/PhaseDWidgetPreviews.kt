package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WidgetConfig
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.util.PhaseDShortcutsHelper
import com.example.widget.GlazoraMediaListenerService

@Composable
fun MusicStudioPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val media = remember { GlazoraMediaListenerService.getActiveMediaInfo(context) }

    if (media != null && !media.hasPermission) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text("NOW PLAYING", fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent)
            Text("Tap to allow", fontFamily = PlusJakartaFontFamily, fontSize = 9.sp, color = GlassWhite)
        }
        return
    }

    val title = media?.title ?: "Nothing playing"
    val artist = media?.artist?.ifBlank { "Play music to sync" } ?: "Play music to sync"
    val isPlaying = media?.isPlaying == true
    val art = media?.albumArt

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (variant == 1) 42.dp else 46.dp)
                .clip(if (variant == 1) CircleShape else RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.24f))
                .border(1.dp, accent.copy(alpha = 0.55f), if (variant == 1) CircleShape else RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (art != null) {
                Image(
                    bitmap = art.asImageBitmap(),
                    contentDescription = "Album art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = GlassWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, fontFamily = PlusJakartaFontFamily, fontSize = 8.sp, color = GlassWhite.copy(alpha = 0.68f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SkipPrevious, null, tint = GlassWhite.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = accent, modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.SkipNext, null, tint = GlassWhite.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun AppFolderPreview(variant: Int, accent: Color, config: WidgetConfig?) {
    val context = LocalContext.current
    val apps = remember(config?.dockApps) {
        PhaseDShortcutsHelper.installedFolderApps(context, config?.dockApps.orEmpty(), maxCount = if (variant == 1) 4 else 6)
    }

    if (apps.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Text("Pick apps", fontFamily = PlusJakartaFontFamily, fontSize = 9.sp, color = GlassWhite)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
        Text(
            text = if (variant == 1) "POCKET DRAWER" else "APP FOLDER",
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = accent
        )
        val shown = apps.take(4)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            shown.forEach { app ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(app.label.take(1).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlassWhite)
                    }
                    Text(app.label.take(6), fontSize = 7.sp, color = GlassWhite.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun AiShortcutsPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val aiApps = remember { PhaseDShortcutsHelper.installedAiApps(context) }

    if (aiApps.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text("No AI apps installed", fontFamily = PlusJakartaFontFamily, fontSize = 8.5.sp, color = GlassWhite.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
        Text(
            text = if (variant == 1) "AI LAUNCHER" else "AI SHORTCUTS",
            fontFamily = PlusJakartaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = accent
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            aiApps.take(4).forEach { app ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.22f))
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GlassWhite, modifier = Modifier.size(13.dp))
                    Text(app.label.take(7), fontSize = 7.sp, color = GlassWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun SearchLensPreview(variant: Int, accent: Color) {
    val context = LocalContext.current
    val hasVoice = remember { PhaseDShortcutsHelper.isVoiceSearchAvailable(context) }
    val hasLens = remember { PhaseDShortcutsHelper.resolveLensIntent(context) != null }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (variant == 1) 14.dp else 50.dp))
            .background(GlassWhite.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(if (variant == 1) 14.dp else 50.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (variant == 1) "Search anything…" else "Search web…",
            fontFamily = PlusJakartaFontFamily,
            fontSize = 10.sp,
            color = GlassWhite.copy(alpha = 0.78f),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (hasVoice) {
            Icon(Icons.Rounded.Mic, contentDescription = "Voice search", tint = GlassWhite, modifier = Modifier.size(15.dp))
            if (hasLens) Spacer(modifier = Modifier.width(6.dp))
        }
        if (hasLens) {
            Icon(Icons.Rounded.CenterFocusWeak, contentDescription = "Lens search", tint = accent, modifier = Modifier.size(15.dp))
        }
        if (!hasVoice && !hasLens) {
            Icon(Icons.Rounded.Apps, contentDescription = null, tint = GlassWhite.copy(alpha = 0.5f), modifier = Modifier.size(13.dp))
        }
    }
}
