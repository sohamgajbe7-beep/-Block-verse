package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LeaderboardEntry
import com.example.data.PlayerAvatar
import com.example.data.PlayerProfile
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockverseTopBar
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HotOrange
import com.example.ui.theme.SolarYellow

@Composable
fun LeaderboardScreen(
    profile: PlayerProfile,
    entries: List<LeaderboardEntry>,
    isOnline: Boolean,
    onBack: () -> Unit
) {
    AmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BlockverseTopBar(title = "Leaderboard & Bests", onBack = onBack, coins = profile.coins)

            // Explicit transparency note distinguishing local demo rankings from online Firebase rankings
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, SolarYellow.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = SolarYellow, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (isOnline) "Live online leaderboard" else "Local Demo Leaderboard: sample bot players paired with your saved score. Built on LeaderboardRepository so online sync can plug in anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Personal Best Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PersonalBestMini("Best Classic", "${profile.bestClassicScore}", ElectricCyan, Modifier.weight(1f))
                PersonalBestMini("Max Combo", "${profile.highestCombo}×", HotOrange, Modifier.weight(1f))
                PersonalBestMini("Lines", "${profile.totalLinesCleared}", EmeraldPulse, Modifier.weight(1f))
                PersonalBestMini("Levels", "${profile.levelStars.size}", SolarYellow, Modifier.weight(1f))
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(entries, key = { _, e -> e.id }) { idx, entry ->
                    val rank = idx + 1
                    val avatar = PlayerAvatar.entries.find { it.id == entry.avatarId } ?: PlayerAvatar.NEON_CUBE
                    val highlight = if (entry.isCurrentPlayer) ElectricCyan else when (rank) {
                        1 -> SolarYellow
                        2 -> Color(0xFFD5E1FF)
                        3 -> HotOrange
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (entry.isCurrentPlayer) ElectricCyan.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(if (entry.isCurrentPlayer) 1.5.dp else 1.dp, highlight.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(highlight.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("#$rank", style = MaterialTheme.typography.labelLarge, color = highlight)
                            }
                            PlayerAvatarBadge(avatar = avatar, sizeDp = 40)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(entry.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    if (entry.isBot) {
                                        Text("DEMO BOT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        Text("YOU", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                    }
                                }
                                Text("Level ${entry.level}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "${entry.score}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (rank == 1) SolarYellow else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalBestMini(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = modifier.border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = tint)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
