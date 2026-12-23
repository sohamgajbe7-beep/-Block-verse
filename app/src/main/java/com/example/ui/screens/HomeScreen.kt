package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.BannerAdView
import com.example.data.AppScreen
import com.example.data.GameSettings
import com.example.data.MascotMood
import com.example.data.MascotOutfit
import com.example.data.PlayerAvatar
import com.example.data.PlayerProfile
import com.example.data.SavedSession
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockyMascot
import com.example.ui.components.CoinPill
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.theme.BlockyPink
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HotOrange
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarYellow

@Composable
fun HomeScreen(
    profile: PlayerProfile,
    settings: GameSettings,
    savedSession: SavedSession?,
    mascotMood: MascotMood,
    mascotMessage: String,
    outfit: MascotOutfit,
    onPlayClassic: () -> Unit,
    onContinue: () -> Unit,
    onOpenScreen: (AppScreen) -> Unit,
    onStartTimeAttack: () -> Unit,
    onStartZen: () -> Unit,
    onStartDaily: () -> Unit,
    onToggleMute: () -> Unit,
    onShareChallenge: () -> Unit
) {
    val avatar = PlayerAvatar.entries.find { it.id == profile.avatarId } ?: PlayerAvatar.BLOCKY_FAN
    val reducedMotion = LocalReducedMotion.current
    val pulseScale = if (reducedMotion) 1f else {
        val inf = rememberInfiniteTransition(label = "cta_pulse")
        val s by inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "scale"
        )
        s
    }

    AmbientBackground(showHeroNebula = true) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Player Header Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PlayerAvatarBadge(avatar = avatar, sizeDp = 42)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Lv.${profile.level} · ${profile.rankTitle} · Score ${profile.totalScore}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                CoinPill(coins = profile.coins)
                                IconButton(
                                    onClick = onToggleMute,
                                    modifier = Modifier.testTag("home_mute_button")
                                ) {
                                    Icon(
                                        imageVector = if (settings.muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                        contentDescription = if (settings.muted) "Unmute audio" else "Mute audio",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onOpenScreen(AppScreen.SETTINGS) },
                                    modifier = Modifier.testTag("home_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { profile.xpProgress },
                                    color = ElectricCyan,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HotOrange.copy(alpha = 0.22f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = HotOrange, modifier = Modifier.size(14.dp))
                                        Text("${profile.dailyStreak}d", style = MaterialTheme.typography.labelSmall, color = HotOrange)
                                    }
                                }
                            }
                        }
                    }
                }

                // BLOCKVERSE 2026 Hero Logo + Mascot
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "BLOCKVERSE",
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp, letterSpacing = 1.sp),
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ElectricCyan
                            ) {
                                Text(
                                    text = "2026",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricNavyDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "Think Fast. Place Smart. Rule the Blocks.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan.copy(alpha = 0.9f)
                        )
                        Spacer(Modifier.height(10.dp))
                        BlockyMascot(
                            mood = mascotMood,
                            outfit = outfit,
                            message = mascotMessage,
                            size = 104.dp,
                            showSpeechBubble = true
                        )
                    }
                }

                // Primary Play & Continue Buttons
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPlayClassic,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                                .scale(pulseScale)
                                .testTag("home_play_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(listOf(ElectricCyan, Color(0xFF2979FF), NeonViolet)),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                                    Text(
                                        text = "PLAY NOW",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (savedSession != null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = EmeraldPulse.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.2.dp, EmeraldPulse.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                    .clickable { onContinue() }
                                    .testTag("home_continue_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Restore, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(22.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("CONTINUE GAME", style = MaterialTheme.typography.labelLarge, color = EmeraldPulse)
                                        Text(
                                            "${savedSession.mode.title} · Score ${savedSession.score} · ${savedSession.linesCleared} lines",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EmeraldPulse)
                                }
                            }
                        }
                    }
                }

                // Game Mode Grid (2 columns)
                item {
                    Text(
                        text = "GAME MODES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ModeTile(
                                title = "Adventure",
                                subtitle = "Lv.${profile.highestUnlockedAdventureLevel} / 1,200+",
                                badge = "STARS",
                                accent = HotOrange,
                                icon = Icons.Rounded.AutoAwesome,
                                modifier = Modifier.weight(1f).testTag("mode_adventure_card"),
                                onClick = { onOpenScreen(AppScreen.ADVENTURE_MAP) }
                            )
                            ModeTile(
                                title = "Daily Challenge",
                                subtitle = "Date-seeded board",
                                badge = "DAILY",
                                accent = SolarYellow,
                                icon = Icons.Rounded.CalendarMonth,
                                modifier = Modifier.weight(1f).testTag("mode_daily_card"),
                                onClick = onStartDaily
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ModeTile(
                                title = "Time Attack",
                                subtitle = "90s score rush",
                                badge = "ARCADE",
                                accent = NeonCoral,
                                icon = Icons.Rounded.Timer,
                                modifier = Modifier.weight(1f).testTag("mode_time_attack_card"),
                                onClick = onStartTimeAttack
                            )
                            ModeTile(
                                title = "Zen Mode",
                                subtitle = "Relax & flow",
                                badge = "CHILL",
                                accent = EmeraldPulse,
                                icon = Icons.Rounded.SelfImprovement,
                                modifier = Modifier.weight(1f).testTag("mode_zen_card"),
                                onClick = onStartZen
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ModeTile(
                                title = "Photo Puzzle",
                                subtitle = "Use your photos",
                                badge = "LOCAL",
                                accent = BlockyPink,
                                icon = Icons.Rounded.PhotoLibrary,
                                modifier = Modifier.weight(1f).testTag("mode_photo_card"),
                                onClick = { onOpenScreen(AppScreen.PHOTO_PUZZLE) }
                            )
                            ModeTile(
                                title = "Brain Training",
                                subtitle = "Tactical logic",
                                badge = "SMART",
                                accent = NeonViolet,
                                icon = Icons.Rounded.Psychology,
                                modifier = Modifier.weight(1f).testTag("mode_brain_card"),
                                onClick = { onOpenScreen(AppScreen.BRAIN_TRAINING) }
                            )
                        }
                    }
                }

                // Quick Hub Row: Social Challenge, Weekly Event, Achievements
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickPillAction(
                            label = "Quests",
                            icon = Icons.Rounded.EmojiEvents,
                            tint = SolarYellow,
                            modifier = Modifier.weight(1f).testTag("home_quests_button"),
                            onClick = { onOpenScreen(AppScreen.QUESTS_ACHIEVEMENTS) }
                        )
                        QuickPillAction(
                            label = "Events",
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = HotOrange,
                            modifier = Modifier.weight(1f).testTag("home_events_button"),
                            onClick = { onOpenScreen(AppScreen.DAILY_HUB) }
                        )
                        QuickPillAction(
                            label = "Share",
                            icon = Icons.Rounded.Share,
                            tint = ElectricCyan,
                            modifier = Modifier.weight(1f).testTag("home_share_button"),
                            onClick = onShareChallenge
                        )
                    }
                }

                // Anchored Banner Ad inside scroll content above bottom nav bar
                item {
                    Spacer(Modifier.height(4.dp))
                    BannerAdView(modifier = Modifier.testTag("home_banner_ad"))
                }
            }

            // Bottom Navigation Bar with explicit navigationBars inset padding
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem("Home", Icons.Rounded.Home, true, ElectricCyan) {}
                    BottomNavItem("Modes", Icons.Rounded.SportsEsports, false, HotOrange) { onOpenScreen(AppScreen.ADVENTURE_MAP) }
                    BottomNavItem("Shop", Icons.Rounded.ShoppingBag, false, BlockyPink) { onOpenScreen(AppScreen.SHOP) }
                    BottomNavItem("Ranks", Icons.Rounded.Leaderboard, false, SolarYellow) { onOpenScreen(AppScreen.LEADERBOARD) }
                    BottomNavItem("Quests", Icons.Rounded.EmojiEvents, false, EmeraldPulse) { onOpenScreen(AppScreen.QUESTS_ACHIEVEMENTS) }
                }
            }
        }
    }
}

@Composable
private fun ModeTile(
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(accent.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun QuickPillAction(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = modifier
            .height(48.dp)
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .background(if (selected) tint.copy(alpha = 0.22f) else Color.Transparent, CircleShape)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) tint else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
