package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ads.BannerAdView
import com.example.data.BlockColor
import com.example.data.MascotMood
import com.example.data.MascotOutfit
import com.example.data.PlayerAvatar
import com.example.data.PlayerProfile
import com.example.data.PowerUpType
import com.example.data.SkinStyle
import com.example.data.VisualTheme
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockverseTopBar
import com.example.ui.components.BlockyMascot
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.drawGlossyBlock
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.SolarYellow

@Composable
fun ShopCustomizationScreen(
    profile: PlayerProfile,
    rewardedReady: Boolean = false,
    onBack: () -> Unit,
    onTheme: (VisualTheme) -> Unit,
    onSkin: (SkinStyle) -> Unit,
    onOutfit: (MascotOutfit) -> Unit,
    onAvatar: (PlayerAvatar) -> Unit,
    onBuyPowerUp: (PowerUpType) -> Unit,
    onWatchAdForCoins: () -> Unit = {}
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Themes", "Skins", "Blocky", "Power-Ups")

    AmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BlockverseTopBar(title = "Shop & Style", onBack = onBack, coins = profile.coins)
            Text(
                text = "Earned coins & optional rewarded ads · Zero real-money purchases",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SolarYellow.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.2.dp, SolarYellow.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = "Watch rewarded ad",
                                tint = SolarYellow,
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Free +100 Coins", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    if (rewardedReady) "Watch a short optional video ad" else "Ad loading — tap to retry",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onWatchAdForCoins,
                                colors = ButtonDefaults.buttonColors(containerColor = SolarYellow, contentColor = ElectricNavyDeep),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp).testTag("shop_rewarded_ad_button")
                            ) {
                                Text("Watch Ad", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                when (tab) {
                    0 -> items(VisualTheme.entries) { theme ->
                        val owned = theme.id in profile.unlockedThemeIds
                        val active = theme.id == profile.selectedThemeId
                        ShopRowCard(
                            title = theme.title,
                            subtitle = theme.subtitle,
                            actionLabel = if (active) "Equipped" else if (owned) "Equip" else "${theme.price}c",
                            active = active,
                            owned = owned,
                            onClick = { onTheme(theme) }
                        )
                    }
                    1 -> items(SkinStyle.entries) { skin ->
                        val owned = skin.id in profile.unlockedSkinIds
                        val active = skin.id == profile.selectedSkinId
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, (if (active) EmeraldPulse else ElectricCyan).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Canvas(modifier = Modifier.size(48.dp)) {
                                    drawGlossyBlock(Offset.Zero, size.minDimension, BlockColor.CYAN, skin = skin)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skin.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(skin.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                ShopButton(if (active) "Equipped" else if (owned) "Equip" else "${skin.price}c", active, owned) { onSkin(skin) }
                            }
                        }
                    }
                    2 -> {
                        item {
                            Text("MASCOT OUTFITS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        items(MascotOutfit.entries) { outfit ->
                            val owned = outfit.id in profile.unlockedOutfitIds
                            val active = outfit.id == profile.selectedOutfitId
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                modifier = Modifier.fillMaxWidth().border(1.dp, (if (active) EmeraldPulse else ElectricCyan).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    BlockyMascot(mood = MascotMood.HAPPY, outfit = outfit, showSpeechBubble = false, size = 54.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(outfit.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Costume badge for Blocky", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    ShopButton(if (active) "Worn" else if (owned) "Wear" else "${outfit.price}c", active, owned) { onOutfit(outfit) }
                                }
                            }
                        }
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text("PLAYER AVATARS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        items(PlayerAvatar.entries) { av ->
                            val owned = av.id in profile.unlockedAvatarIds
                            val active = av.id == profile.avatarId
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                modifier = Modifier.fillMaxWidth().border(1.dp, (if (active) EmeraldPulse else ElectricCyan).copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    PlayerAvatarBadge(avatar = av, sizeDp = 46)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(av.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Profile emblem", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    ShopButton(if (active) "Active" else if (owned) "Use" else "${av.price}c", active, owned) { onAvatar(av) }
                                }
                            }
                        }
                    }
                    else -> items(PowerUpType.entries) { p ->
                        val have = profile.powerUpInventory[p] ?: 0
                        ShopRowCard(
                            title = "${p.title} (Owned: $have)",
                            subtitle = p.description,
                            actionLabel = "+1 (${p.costCoins}c)",
                            active = false,
                            owned = false,
                            onClick = { onBuyPowerUp(p) }
                        )
                    }
                }
            }

            BannerAdView(modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

@Composable
private fun ShopRowCard(
    title: String,
    subtitle: String,
    actionLabel: String,
    active: Boolean,
    owned: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, (if (active) EmeraldPulse else ElectricCyan).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ShopButton(actionLabel, active, owned, onClick)
        }
    }
}

@Composable
private fun ShopButton(label: String, active: Boolean, owned: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !active,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (owned) ElectricCyan else SolarYellow,
            contentColor = ElectricNavyDeep,
            disabledContainerColor = EmeraldPulse.copy(alpha = 0.25f),
            disabledContentColor = EmeraldPulse
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}
