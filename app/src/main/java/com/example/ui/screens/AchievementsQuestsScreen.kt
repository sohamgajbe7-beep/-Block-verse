package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.Achievement
import com.example.data.DailyQuest
import com.example.data.PlayerProfile
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockverseTopBar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HotOrange
import com.example.ui.theme.SolarYellow

@Composable
fun AchievementsQuestsScreen(
    profile: PlayerProfile,
    quests: List<DailyQuest>,
    achievements: List<Achievement>,
    todayClaimed: Boolean,
    onBack: () -> Unit,
    onClaimStreak: () -> Unit,
    onClaimQuest: (String) -> Unit
) {
    AmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BlockverseTopBar(title = "Quests & Badges", onBack = onBack, coins = profile.coins)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Daily Streak Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = HotOrange.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, HotOrange.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = HotOrange, modifier = Modifier.size(34.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${profile.dailyStreak}-Day Login Streak", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text("Daily reward: +${60 + profile.dailyStreak.coerceAtMost(7) * 20} coins & +75 XP", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(
                                onClick = onClaimStreak,
                                enabled = !todayClaimed,
                                colors = ButtonDefaults.buttonColors(containerColor = HotOrange, contentColor = ElectricNavyDeep),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(if (todayClaimed) "Claimed" else "Claim", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    Text("DAILY QUESTS", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                }

                items(quests, key = { it.id }) { q ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        modifier = Modifier.fillMaxWidth().border(1.dp, (if (q.isComplete) EmeraldPulse else ElectricCyan).copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${q.progress}/${q.target} · +${q.rewardCoins}c +${q.rewardXp} XP", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = { onClaimQuest(q.id) },
                                    enabled = q.isComplete && !q.claimed,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ElectricNavyDeep),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(if (q.claimed) "Done" else if (q.isComplete) "Claim" else "${q.progress}/${q.target}")
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (q.progress.toFloat() / q.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                color = if (q.isComplete) EmeraldPulse else ElectricCyan,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }

                item {
                    Text("ACHIEVEMENTS (${achievements.count { it.unlocked }}/${achievements.size})", style = MaterialTheme.typography.labelSmall, color = SolarYellow, modifier = Modifier.padding(top = 6.dp))
                }

                items(achievements, key = { it.id }) { a ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = if (a.unlocked) 0.94f else 0.7f),
                        modifier = Modifier.fillMaxWidth().border(1.dp, (if (a.unlocked) SolarYellow else MaterialTheme.colorScheme.outline).copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (a.unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (a.unlocked) SolarYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(a.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(a.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                LinearProgressIndicator(
                                    progress = { (a.progress.toFloat() / a.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    color = if (a.unlocked) SolarYellow else ElectricCyan,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
                                )
                            }
                            Text("+${a.rewardCoins}c", style = MaterialTheme.typography.labelLarge, color = SolarYellow)
                        }
                    }
                }
            }
        }
    }
}
