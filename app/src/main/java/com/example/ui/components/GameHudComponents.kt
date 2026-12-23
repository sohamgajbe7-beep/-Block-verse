package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.FloatingTextFX
import com.example.data.ParticleFX
import com.example.data.PlayerAvatar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HotOrange
import com.example.ui.theme.LocalColorBlindMode
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarYellow
import com.example.ui.theme.blockColorsFor

@Composable
fun BlockverseTopBar(
    title: String,
    onBack: () -> Unit,
    coins: Int? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("top_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (coins != null) {
            CoinPill(coins = coins)
        }
        trailing?.invoke()
    }
}

@Composable
fun CoinPill(coins: Int, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        modifier = modifier.border(1.dp, SolarYellow.copy(alpha = 0.55f), RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Coins",
                tint = SolarYellow,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$coins",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun PlayerAvatarBadge(
    avatar: PlayerAvatar,
    sizeDp: Int = 44,
    modifier: Modifier = Modifier
) {
    val cb = LocalColorBlindMode.current
    val pal = blockColorsFor(avatar.color, cb)
    val icon: ImageVector = when (avatar) {
        PlayerAvatar.BLOCKY_FAN -> Icons.Rounded.EmojiEvents
        PlayerAvatar.NEON_CUBE -> Icons.Rounded.Diamond
        PlayerAvatar.STAR_ACE -> Icons.Rounded.Star
        PlayerAvatar.BOLT_PRO -> Icons.Rounded.Bolt
        PlayerAvatar.PRISM_LORD -> Icons.Rounded.EmojiEvents
        PlayerAvatar.ICE_SAGE -> Icons.Rounded.Diamond
    }
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(pal.top, pal.deep)))
            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = avatar.label,
            tint = Color.White,
            modifier = Modifier.size((sizeDp * 0.52f).dp)
        )
    }
}

@Composable
fun ParticleOverlay(
    particles: List<ParticleFX>,
    floatingTexts: List<FloatingTextFX>,
    modifier: Modifier = Modifier
) {
    val cb = LocalColorBlindMode.current
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val ratio = (p.life / p.maxLife).coerceIn(0f, 1f)
                val pal = blockColorsFor(p.color, cb)
                val cx = p.x * size.width
                val cy = p.y * size.height
                if (p.isConfetti) {
                    drawRect(
                        color = pal.base.copy(alpha = ratio),
                        topLeft = Offset(cx, cy),
                        size = Size(p.size * 1.4f, p.size * 0.75f)
                    )
                } else {
                    drawCircle(
                        color = pal.glow.copy(alpha = ratio * 0.85f),
                        radius = p.size * (0.4f + ratio * 0.8f),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = ratio * 0.75f),
                        radius = p.size * 0.35f * ratio,
                        center = Offset(cx, cy)
                    )
                }
            }
        }
        // Floating crisp score texts positioned by normalized coords
        floatingTexts.forEach { ft ->
            val pal = blockColorsFor(ft.color, cb)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 60.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = ft.text,
                    color = pal.top.copy(alpha = ft.life.coerceIn(0f, 1f)),
                    fontSize = (20f * ft.scale).sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = ((1f - ft.life) * 32f).dp)
                )
            }
        }
    }
}

@Composable
fun AchievementToastBanner(
    title: String,
    rewardCoins: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0E1B3E),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(1.5.dp, Brush.horizontalGradient(listOf(SolarYellow, ElectricCyan)), RoundedCornerShape(18.dp))
            .clickable { onDismiss() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SolarYellow.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SolarYellow, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ACHIEVEMENT UNLOCKED!",
                    style = MaterialTheme.typography.labelSmall,
                    color = SolarYellow
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            CoinPill(coins = rewardCoins)
        }
    }
}

@Composable
fun ShareResultCardDialog(
    headline: String,
    score: Int,
    combo: Int,
    lines: Int,
    playerName: String,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF0C1533),
            modifier = Modifier.border(
                2.dp,
                Brush.linearGradient(listOf(ElectricCyan, NeonViolet, HotOrange)),
                RoundedCornerShape(26.dp)
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "BLOCKVERSE 2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = playerName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9FB0D9)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ShareStat("SCORE", "$score", SolarYellow)
                    ShareStat("COMBO", "${combo}×", HotOrange)
                    ShareStat("LINES", "$lines", EmeraldPulse)
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("share_card_send_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Challenge Friends", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2D5A), contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Close", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ShareStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FB0D9))
    }
}
