package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalVisualThemeTokens
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientSpark(val x: Float, val y: Float, val r: Float, val speed: Float, val phase: Float)

@Composable
fun AmbientBackground(
    showHeroNebula: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tokens = LocalVisualThemeTokens.current
    val reducedMotion = LocalReducedMotion.current
    val sparks = remember {
        val rng = Random(2026)
        List(26) {
            AmbientSpark(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                r = 2f + rng.nextFloat() * 4.5f,
                speed = 0.015f + rng.nextFloat() * 0.04f,
                phase = rng.nextFloat() * 6.28f
            )
        }
    }

    val progress = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "ambient_bg")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_drift"
        )
        p
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(tokens.bgTop, tokens.bgBottom))
            )
    ) {
        if (showHeroNebula) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_nebula),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.38f,
                modifier = Modifier.fillMaxSize()
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Soft neon horizon glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.accentPrimary.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.14f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.18f, h * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tokens.accentSecondary.copy(alpha = 0.11f), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.78f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.88f, h * 0.78f)
            )

            // Faint geometric grid lines
            val gridStep = 64f
            val gridColor = tokens.accentPrimary.copy(alpha = 0.045f)
            val driftY = (progress * gridStep) % gridStep
            var gx = 0f
            while (gx <= w) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = -gridStep + driftY
            while (gy <= h) {
                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // Drifting glowing bokeh sparks
            sparks.forEach { sp ->
                val sy = ((sp.y - progress * (0.4f + sp.speed * 8f)) % 1f + 1f) % 1f
                val twinkle = 0.25f + 0.4f * (0.5f + 0.5f * sin(progress * 12.56f + sp.phase))
                drawCircle(
                    color = (if (sp.phase > 3f) tokens.accentPrimary else tokens.accentSecondary)
                        .copy(alpha = twinkle * 0.55f),
                    radius = sp.r,
                    center = Offset(sp.x * w, sy * h)
                )
            }
        }

        content()
    }
}
