package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MascotMood
import com.example.data.MascotOutfit
import com.example.ui.theme.BlockyPink
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarYellow

/**
 * Animated BLOCKY Mascot — friendly glossy pink brain character with
 * expressive mood rings, spring bounce animations, outfit badges, and speech bubble.
 */
@Composable
fun BlockyMascot(
    mood: MascotMood,
    outfit: MascotOutfit,
    message: String? = null,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier,
    showSpeechBubble: Boolean = true,
    horizontalBubble: Boolean = false
) {
    val reducedMotion = LocalReducedMotion.current
    val inf = rememberInfiniteTransition(label = "blocky_float")
    val bobOffset by if (reducedMotion) {
        animateFloatAsState(0f, label = "bob_static")
    } else {
        inf.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (mood == MascotMood.COMBO || mood == MascotMood.EXCITED) 520 else 1600,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bob"
        )
    }

    val targetScale = when (mood) {
        MascotMood.COMBO, MascotMood.LEVEL_UP -> 1.12f
        MascotMood.EXCITED, MascotMood.HAPPY -> 1.06f
        MascotMood.WORRIED, MascotMood.SAD -> 0.96f
        else -> 1f
    }
    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 320f),
        label = "mood_scale"
    )
    val tilt by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.COMBO -> -6f
            MascotMood.HAPPY -> 4f
            MascotMood.WORRIED -> -4f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.55f),
        label = "mood_tilt"
    )

    val ringColor = when (mood) {
        MascotMood.COMBO, MascotMood.LEVEL_UP -> SolarYellow
        MascotMood.EXCITED, MascotMood.HAPPY -> EmeraldPulse
        MascotMood.WORRIED, MascotMood.SAD -> NeonCoral
        MascotMood.THINKING -> NeonViolet
        MascotMood.IDLE -> ElectricCyan
    }

    val avatarNode: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(size)
                .offset(y = bobOffset.dp)
                .scale(animScale)
                .rotate(tilt),
            contentAlignment = Alignment.Center
        ) {
            // Glowing aura ring
            Box(
                modifier = Modifier
                    .size(size)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(ringColor.copy(alpha = 0.45f), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
            )
            // Mascot portrait
            Image(
                painter = painterResource(id = R.drawable.img_blocky_mascot),
                contentDescription = "Blocky mascot feeling ${mood.name.lowercase()}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size * 0.88f)
                    .clip(CircleShape)
                    .border(
                        width = 2.5.dp,
                        brush = Brush.linearGradient(listOf(ringColor, BlockyPink)),
                        shape = CircleShape
                    )
            )
            // Equipped costume badge floating above
            if (outfit != MascotOutfit.CYBER_VISOR) {
                val (icon, tint) = when (outfit) {
                    MascotOutfit.ROYAL_CROWN -> Icons.Rounded.WorkspacePremium to SolarYellow
                    MascotOutfit.WIZARD_HAT -> Icons.Rounded.AutoAwesome to NeonViolet
                    MascotOutfit.PARTY_HAT -> Icons.Rounded.Celebration to BlockyPink
                    MascotOutfit.HALO -> Icons.Rounded.RadioButtonUnchecked to ElectricCyan
                    MascotOutfit.HEADPHONES -> Icons.Rounded.Headphones to EmeraldPulse
                    MascotOutfit.CYBER_VISOR -> Icons.Rounded.Star to ElectricCyan
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0E1838).copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .border(1.5.dp, tint, CircleShape)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = outfit.title,
                        tint = tint,
                        modifier = Modifier
                            .padding(5.dp)
                            .size((size.value * 0.22f).coerceIn(14f, 22f).dp)
                    )
                }
            }
            // Mood badge bottom-right for visual feedback (sound-independent!)
            if (mood != MascotMood.IDLE) {
                val badgeText = when (mood) {
                    MascotMood.COMBO -> "🔥"
                    MascotMood.LEVEL_UP -> "UP!"
                    MascotMood.EXCITED -> "★"
                    MascotMood.HAPPY -> "✓"
                    MascotMood.WORRIED -> "!"
                    MascotMood.SAD -> "…"
                    MascotMood.THINKING -> "?"
                    MascotMood.IDLE -> ""
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ringColor,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color(0xFF070C1D),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }

    if (horizontalBubble && showSpeechBubble && !message.isNullOrBlank()) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            avatarNode()
            Surface(
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                modifier = Modifier.border(1.dp, ringColor.copy(alpha = 0.55f), RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp))
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            avatarNode()
            if (showSpeechBubble && !message.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier.border(1.dp, ringColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
