package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.data.RewardBalanceState
import com.example.data.formatRemainingDuration
import com.example.model.WidgetCatalog
import com.example.ui.components.GlassPanel
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassGold
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme

/**
 * Stored Pro Days Reward Bank (NO daily streak reset!).
 * Users watch rewarded ads whenever they like to bank +1 Pro Day each time.
 * Stored days never expire or reset when missing a day and can be redeemed anytime
 * to unlock individual Pro widgets (1 day = 24h) or All-Pro passes (3 or 7 days).
 */
@Composable
fun RewardsScreen(
    rewardState: RewardBalanceState,
    onEarnProDay: () -> Unit,
    onRedeemAllPro: (Int, (Boolean) -> Unit) -> Unit,
    onBrowseGallery: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val glass = GlazoraTheme.glass
    val isRewardedLoading by AdManager.isRewardedLoading.collectAsState()
    val isRewardedReady by AdManager.isRewardedReady.collectAsState()

    val now = System.currentTimeMillis()
    val activeAllPro = rewardState.hasActiveAllPro(now)
    val activeUnlockedDesigns = WidgetCatalog.allDesigns.filter {
        !it.isFree && (rewardState.unlockedDesignExpiries[it.id] ?: 0L) > now
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("rewards_screen"),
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
                        text = "Pro Days Bank",
                        style = MaterialTheme.typography.headlineLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "Watch rewarded ads to store Pro days and unlock any Pro widget whenever you need it. Stored days never reset.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
            }

            // Stored Pro Days Balance Vault
            item {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    accentTint = GlassGold,
                    fillAlphaTop = 0.22f,
                    fillAlphaBottom = 0.08f
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "STORED BALANCE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GlassGold,
                                    letterSpacing = 1.6.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${rewardState.storedProDays}",
                                        fontFamily = CinzelFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 48.sp,
                                        color = GlassWhite
                                    )
                                    Text(
                                        text = if (rewardState.storedProDays == 1) "Pro Day" else "Pro Days",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = glass.textSecondary,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                Text(
                                    text = "${rewardState.totalAdsWatched} rewarded ads watched total",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textMuted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(GlassGold.copy(alpha = 0.22f))
                                    .border(1.dp, GlassGold.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, null, tint = GlassGold, modifier = Modifier.size(28.dp))
                            }
                        }

                        if (activeAllPro) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassEmerald.copy(alpha = 0.18f))
                                    .border(1.dp, GlassEmerald.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = GlassEmerald, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "All Pro Widgets Unlocked · ${formatRemainingDuration(rewardState.allProUnlockExpiryMillis, now)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GlassEmerald
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (activity == null) return@Button
                                AdManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = {
                                        onEarnProDay()
                                        Toast.makeText(
                                            context,
                                            "+1 Pro Day stored in your bank!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onUnavailable = {
                                        Toast.makeText(
                                            context,
                                            "Ad is still loading — please try again in a moment.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassGold,
                                contentColor = Color(0xFF060913)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("watch_rewarded_ad_button")
                        ) {
                            Icon(Icons.Rounded.PlayCircle, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isRewardedReady -> "Watch Ad · Store +1 Pro Day"
                                    isRewardedLoading -> "Loading Rewarded Ad…"
                                    else -> "Watch Ad · Store +1 Pro Day"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Redeem Stored Days for All-Pro Passes
            item {
                Text(
                    text = "Redeem Stored Days",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary
                )
            }

            item {
                RedeemPassCard(
                    title = "3-Day All-Pro Pass",
                    subtitle = "Unlocks every Pro widget, design & editor option for 72 hours",
                    costDays = 3,
                    storedDays = rewardState.storedProDays,
                    icon = Icons.Rounded.AutoAwesome,
                    onRedeem = {
                        onRedeemAllPro(3) { ok ->
                            Toast.makeText(
                                context,
                                if (ok) "All Pro widgets unlocked for 3 days!" else "Store 3 Pro days first",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }

            item {
                RedeemPassCard(
                    title = "7-Day All-Pro Pass",
                    subtitle = "Unlocks every Pro widget, design & editor option for a full week",
                    costDays = 7,
                    storedDays = rewardState.storedProDays,
                    icon = Icons.Rounded.WorkspacePremium,
                    onRedeem = {
                        onRedeemAllPro(7) { ok ->
                            Toast.makeText(
                                context,
                                if (ok) "All Pro widgets unlocked for 7 days!" else "Store 7 Pro days first",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }

            // Active Individual Widget Unlocks
            item {
                Text(
                    text = "Active Single-Widget Unlocks",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary
                )
            }

            if (activeUnlockedDesigns.isEmpty()) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "You can spend 1 stored Pro Day on any individual Pro widget directly from the Home gallery.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary
                            )
                            OutlinedButton(
                                onClick = onBrowseGallery,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("rewards_browse_gallery_button")
                            ) {
                                Text("Browse Pro Widgets")
                            }
                        }
                    }
                }
            } else {
                items(activeUnlockedDesigns, key = { "unlocked_${it.id}" }) { design ->
                    val expiry = rewardState.unlockedDesignExpiries[design.id] ?: 0L
                    GlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, accentTint = GlassEmerald) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(design.title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                                Text(design.type.displayName, style = MaterialTheme.typography.labelMedium, color = glass.textMuted)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Rounded.Schedule, null, tint = GlassEmerald, modifier = Modifier.size(16.dp))
                                Text(formatRemainingDuration(expiry, now), style = MaterialTheme.typography.labelLarge, color = GlassEmerald)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "When an unlock expires, any widgets already placed on your home screen keep working. Only editing locked Pro designs requires more stored days or Premium.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textMuted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun RedeemPassCard(
    title: String,
    subtitle: String,
    costDays: Int,
    storedDays: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onRedeem: () -> Unit
) {
    val glass = GlazoraTheme.glass
    val canAfford = storedDays >= costDays
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        accentTint = if (canAfford) GlassGold else glass.accent
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background((if (canAfford) GlassGold else glass.accent).copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = if (canAfford) GlassGold else glass.accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
            }
            Button(
                onClick = onRedeem,
                enabled = canAfford,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = glass.accent,
                    contentColor = Color(0xFF060913)
                ),
                modifier = Modifier.testTag("redeem_all_pro_${costDays}d_button")
            ) {
                Icon(Icons.Rounded.Star, null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${costDays}d")
            }
        }
    }
}
