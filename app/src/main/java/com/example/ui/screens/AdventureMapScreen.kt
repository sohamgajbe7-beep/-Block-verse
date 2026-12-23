package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.data.LevelDefinition
import com.example.data.PlayerProfile
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockverseTopBar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HotOrange
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarYellow

@Composable
fun AdventureMapScreen(
    profile: PlayerProfile,
    onBack: () -> Unit,
    onStartLevel: (Int) -> Unit
) {
    var pageStart by remember { mutableIntStateOf(1) }
    val ranges = listOf(
        1 to "1–20 Handcrafted",
        21 to "21–100",
        101 to "101–250",
        501 to "501–550",
        1001 to "1001–1050"
    )
    val count = if (pageStart == 1) 20 else 30
    val levels = remember(pageStart) { LevelCatalog.getLevelsPage(pageStart, count) }

    AmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BlockverseTopBar(
                title = "Adventure · 1,200 Levels",
                onBack = onBack,
                coins = profile.coins
            )

            // Info banner transparently labeling handcrafted vs procedural
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Unlocked: Level ${profile.highestUnlockedAdventureLevel} / ${LevelCatalog.TOTAL_LEVELS}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Levels 1–20 are handcrafted. Levels 21+ use a deterministic procedural generator.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onStartLevel(profile.highestUnlockedAdventureLevel) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp).testTag("adventure_play_current_button")
                    ) {
                        Text("Play", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Range Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ranges.take(3).forEach { (start, label) ->
                    FilterChip(
                        selected = pageStart == start,
                        onClick = { pageStart = start },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ranges.drop(3).forEach { (start, label) ->
                    FilterChip(
                        selected = pageStart == start,
                        onClick = { pageStart = start },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(levels, key = { it.levelNumber }) { lvl ->
                    val stars = profile.levelStars[lvl.levelNumber] ?: 0
                    // Allow unlocking any handcrafted preview level up to highest+2 or jumping to showcase procedural bands
                    val unlocked = lvl.levelNumber <= profile.highestUnlockedAdventureLevel || lvl.levelNumber > 20
                    LevelCard(
                        level = lvl,
                        stars = stars,
                        unlocked = unlocked,
                        onClick = { if (unlocked) onStartLevel(lvl.levelNumber) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: LevelDefinition,
    stars: Int,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    val accent = when {
        level.isHandcrafted -> ElectricCyan
        else -> NeonViolet
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (unlocked) 0.9f else 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, (if (unlocked) accent else Color.Gray).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(enabled = unlocked) { onClick() }
            .testTag("adventure_level_${level.levelNumber}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(accent.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    Text(
                        text = "${level.levelNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        color = accent,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(level.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = (if (level.isHandcrafted) EmeraldPulse else NeonViolet).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (level.isHandcrafted) "CRAFTED" else "PROCEDURAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (level.isHandcrafted) EmeraldPulse else NeonViolet,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = level.objectives.joinToString(" · ") { "${it.type.label} ${it.target}" } +
                        (level.maxMoves?.let { " · $it moves" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row {
                        (1..3).forEach { s ->
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (s <= stars) SolarYellow else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text("+${level.rewardCoins} coins · ${level.gridSize}×${level.gridSize}", style = MaterialTheme.typography.labelSmall, color = HotOrange)
                }
            }
            if (unlocked) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play level ${level.levelNumber}", tint = accent, modifier = Modifier.size(28.dp))
            }
        }
    }
}
