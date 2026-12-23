package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.BlockColor
import com.example.data.SkinStyle
import com.example.data.SpecialBlockType
import com.example.ui.theme.blockColorsFor
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a single glossy 3D-beveled block with specular highlights, neon glow,
 * skin style variations, special block emblems, ice layers, and optional color-blind symbols.
 */
fun DrawScope.drawGlossyBlock(
    topLeft: Offset,
    blockSize: Float,
    color: BlockColor,
    special: SpecialBlockType = SpecialBlockType.NONE,
    iceLayers: Int = 0,
    skin: SkinStyle = SkinStyle.GLOSSY_3D,
    colorBlindMode: Boolean = false,
    alpha: Float = 1f,
    isHint: Boolean = false,
    pulsePhase: Float = 0f
) {
    val pad = blockSize * 0.055f
    val s = (blockSize - pad * 2f).coerceAtLeast(2f)
    val x = topLeft.x + pad
    val y = topLeft.y + pad
    val cr = if (skin == SkinStyle.PIXEL_RETRO) CornerRadius(s * 0.06f) else CornerRadius(s * 0.22f)
    val pal = blockColorsFor(color, colorBlindMode)

    // Soft outer glow
    if (alpha > 0.4f && (special != SpecialBlockType.NONE || skin == SkinStyle.NEON_FRAME || isHint)) {
        val glowAlpha = (if (isHint) 0.42f else 0.28f + 0.1f * sin(pulsePhase)) * alpha
        drawRoundRect(
            color = (if (isHint) Color(0xFFFFE04D) else pal.glow).copy(alpha = glowAlpha),
            topLeft = Offset(x - 2f, y - 2f),
            size = Size(s + 4f, s + 4f),
            cornerRadius = cr
        )
    }

    val bodyBrush = if (color == BlockColor.RAINBOW || special == SpecialBlockType.RAINBOW) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFFF3B6B).copy(alpha = alpha),
                Color(0xFFFFD60A).copy(alpha = alpha),
                Color(0xFF00E676).copy(alpha = alpha),
                Color(0xFF00E5FF).copy(alpha = alpha),
                Color(0xFFA855F7).copy(alpha = alpha)
            ),
            start = Offset(x, y),
            end = Offset(x + s, y + s)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                pal.top.copy(alpha = alpha),
                pal.base.copy(alpha = alpha),
                pal.deep.copy(alpha = alpha)
            ),
            start = Offset(x, y),
            end = Offset(x + s * 0.2f, y + s)
        )
    }

    when (skin) {
        SkinStyle.NEON_FRAME -> {
            drawRoundRect(
                color = pal.deep.copy(alpha = 0.55f * alpha),
                topLeft = Offset(x, y),
                size = Size(s, s),
                cornerRadius = cr
            )
            drawRoundRect(
                color = pal.top.copy(alpha = alpha),
                topLeft = Offset(x + 1.5f, y + 1.5f),
                size = Size(s - 3f, s - 3f),
                cornerRadius = cr,
                style = Stroke(width = (s * 0.14f).coerceAtLeast(2f))
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.4f * alpha),
                topLeft = Offset(x + s * 0.22f, y + s * 0.22f),
                size = Size(s * 0.56f, s * 0.56f),
                cornerRadius = CornerRadius(s * 0.12f),
                style = Stroke(width = 1.5f)
            )
        }
        SkinStyle.CRYSTAL -> {
            drawRoundRect(
                brush = bodyBrush,
                topLeft = Offset(x, y),
                size = Size(s, s),
                cornerRadius = cr
            )
            val facet = Path().apply {
                moveTo(x + s * 0.5f, y + s * 0.08f)
                lineTo(x + s * 0.92f, y + s * 0.5f)
                lineTo(x + s * 0.5f, y + s * 0.92f)
                lineTo(x + s * 0.08f, y + s * 0.5f)
                close()
            }
            drawPath(facet, color = Color.White.copy(alpha = 0.28f * alpha))
            drawPath(facet, color = Color.White.copy(alpha = 0.45f * alpha), style = Stroke(1.3f))
        }
        SkinStyle.PIXEL_RETRO -> {
            drawRoundRect(
                color = pal.deep.copy(alpha = alpha),
                topLeft = Offset(x, y),
                size = Size(s, s),
                cornerRadius = cr
            )
            drawRoundRect(
                color = pal.base.copy(alpha = alpha),
                topLeft = Offset(x + s * 0.08f, y + s * 0.08f),
                size = Size(s * 0.84f, s * 0.84f),
                cornerRadius = CornerRadius(s * 0.04f)
            )
            drawRect(
                color = Color.White.copy(alpha = 0.35f * alpha),
                topLeft = Offset(x + s * 0.14f, y + s * 0.14f),
                size = Size(s * 0.72f, s * 0.16f)
            )
        }
        SkinStyle.GLOSSY_3D -> {
            // Subtle shadow under tile
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.28f * alpha),
                topLeft = Offset(x, y + s * 0.07f),
                size = Size(s, s),
                cornerRadius = cr
            )
            // Main 3D gradient body
            drawRoundRect(
                brush = bodyBrush,
                topLeft = Offset(x, y),
                size = Size(s, s),
                cornerRadius = cr
            )
            // Inner bevel frame
            drawRoundRect(
                color = Color.White.copy(alpha = 0.26f * alpha),
                topLeft = Offset(x + s * 0.06f, y + s * 0.06f),
                size = Size(s * 0.88f, s * 0.88f),
                cornerRadius = CornerRadius(s * 0.18f),
                style = Stroke(width = (s * 0.06f).coerceAtLeast(1.2f))
            )
            // Glossy top specular shine pill
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f * alpha),
                        Color.White.copy(alpha = 0.08f * alpha)
                    ),
                    startY = y + s * 0.07f,
                    endY = y + s * 0.48f
                ),
                topLeft = Offset(x + s * 0.12f, y + s * 0.08f),
                size = Size(s * 0.76f, s * 0.36f),
                cornerRadius = CornerRadius(s * 0.16f)
            )
            // Bottom inner rim highlight
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.22f * alpha),
                topLeft = Offset(x + s * 0.12f, y + s * 0.78f),
                size = Size(s * 0.76f, s * 0.14f),
                cornerRadius = CornerRadius(s * 0.08f)
            )
        }
    }

    // Frozen ice overlay
    if (iceLayers > 0) {
        drawRoundRect(
            color = Color(0xFFD6F5FF).copy(alpha = (if (iceLayers >= 2) 0.56f else 0.34f) * alpha),
            topLeft = Offset(x, y),
            size = Size(s, s),
            cornerRadius = cr
        )
        // Diagonal ice sheen / crack line
        val crack = Path().apply {
            moveTo(x + s * 0.2f, y + s * 0.15f)
            lineTo(x + s * 0.48f, y + s * 0.52f)
            lineTo(x + s * 0.36f, y + s * 0.66f)
            lineTo(x + s * 0.72f, y + s * 0.85f)
        }
        drawPath(
            path = crack,
            color = Color.White.copy(alpha = 0.85f * alpha),
            style = Stroke(width = if (iceLayers >= 2) 1.8f else 2.6f)
        )
    }

    // Special block center emblem
    val center = Offset(x + s * 0.5f, y + s * 0.5f)
    when (special) {
        SpecialBlockType.STAR -> drawStarEmblem(center, s * 0.31f, Color(0xFFFFF59D).copy(alpha = alpha))
        SpecialBlockType.BOMB -> {
            drawCircle(Color(0xFF1A1E2E).copy(alpha = alpha), radius = s * 0.24f, center = Offset(center.x, center.y + s * 0.04f))
            drawCircle(Color(0xFFFFD60A).copy(alpha = alpha), radius = s * 0.08f, center = Offset(center.x + s * 0.16f, center.y - s * 0.2f))
            drawLine(
                color = Color(0xFFFF8C42).copy(alpha = alpha),
                start = Offset(center.x, center.y - s * 0.14f),
                end = Offset(center.x + s * 0.14f, center.y - s * 0.19f),
                strokeWidth = 2.4f
            )
        }
        SpecialBlockType.LIGHTNING_ROW, SpecialBlockType.LIGHTNING_COL -> {
            val bolt = Path().apply {
                if (special == SpecialBlockType.LIGHTNING_ROW) {
                    moveTo(x + s * 0.15f, center.y)
                    lineTo(center.x - s * 0.05f, center.y - s * 0.18f)
                    lineTo(center.x - s * 0.02f, center.y - s * 0.03f)
                    lineTo(x + s * 0.85f, center.y)
                    lineTo(center.x + s * 0.05f, center.y + s * 0.18f)
                    lineTo(center.x + s * 0.02f, center.y + s * 0.03f)
                } else {
                    moveTo(center.x, y + s * 0.15f)
                    lineTo(center.x + s * 0.18f, center.y - s * 0.05f)
                    lineTo(center.x + s * 0.03f, center.y - s * 0.02f)
                    lineTo(center.x, y + s * 0.85f)
                    lineTo(center.x - s * 0.18f, center.y + s * 0.05f)
                    lineTo(center.x - s * 0.03f, center.y + s * 0.02f)
                }
                close()
            }
            drawPath(bolt, Color.White.copy(alpha = 0.94f * alpha))
        }
        SpecialBlockType.RAINBOW -> {
            drawCircle(Color.White.copy(alpha = 0.85f * alpha), radius = s * 0.24f, center = center, style = Stroke(width = s * 0.09f))
            drawCircle(Color.White.copy(alpha = 0.9f * alpha), radius = s * 0.09f, center = center)
        }
        SpecialBlockType.FRUIT -> {
            drawCircle(Color(0xFFFF2E63).copy(alpha = alpha), radius = s * 0.22f, center = Offset(center.x, center.y + s * 0.05f))
            drawCircle(Color.White.copy(alpha = 0.7f * alpha), radius = s * 0.06f, center = Offset(center.x - s * 0.07f, center.y - s * 0.02f))
            drawOval(
                color = Color(0xFF00E676).copy(alpha = alpha),
                topLeft = Offset(center.x, y + s * 0.18f),
                size = Size(s * 0.22f, s * 0.12f)
            )
        }
        SpecialBlockType.MYSTERY -> {
            drawCircle(Color.White.copy(alpha = 0.92f * alpha), radius = s * 0.22f, center = center, style = Stroke(width = s * 0.07f))
            drawCircle(Color.White.copy(alpha = 0.95f * alpha), radius = s * 0.055f, center = Offset(center.x, center.y + s * 0.1f))
        }
        SpecialBlockType.MULTIPLIER -> {
            drawRoundRect(
                color = Color(0xFF101936).copy(alpha = 0.8f * alpha),
                topLeft = Offset(center.x - s * 0.24f, center.y - s * 0.18f),
                size = Size(s * 0.48f, s * 0.36f),
                cornerRadius = CornerRadius(s * 0.1f)
            )
            drawLine(
                Color(0xFFFFD60A).copy(alpha = alpha),
                Offset(center.x - s * 0.11f, center.y - s * 0.08f),
                Offset(center.x + s * 0.11f, center.y + s * 0.08f),
                strokeWidth = 2.6f
            )
            drawLine(
                Color(0xFFFFD60A).copy(alpha = alpha),
                Offset(center.x + s * 0.11f, center.y - s * 0.08f),
                Offset(center.x - s * 0.11f, center.y + s * 0.08f),
                strokeWidth = 2.6f
            )
        }
        else -> {
            // Color-blind safe geometric glyph inside standard blocks
            if (colorBlindMode && alpha > 0.5f) {
                drawColorBlindSymbol(center, s * 0.16f, color, Color(0xFF0A1024).copy(alpha = 0.6f * alpha))
            }
        }
    }
}

private fun DrawScope.drawStarEmblem(center: Offset, outerR: Float, color: Color) {
    val innerR = outerR * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (-90.0 + i * 36.0) * (Math.PI / 180.0)
        val px = center.x + (r * cos(angle)).toFloat()
        val py = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawColorBlindSymbol(center: Offset, r: Float, color: BlockColor, tint: Color) {
    when (color) {
        BlockColor.CYAN -> { // Diamond
            val p = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r, center.y)
                lineTo(center.x, center.y + r)
                lineTo(center.x - r, center.y)
                close()
            }
            drawPath(p, tint)
        }
        BlockColor.ORANGE -> { // Triangle
            val p = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r, center.y + r * 0.85f)
                lineTo(center.x - r, center.y + r * 0.85f)
                close()
            }
            drawPath(p, tint)
        }
        BlockColor.YELLOW -> drawCircle(tint, radius = r * 0.85f, center = center)
        BlockColor.RED -> drawRect(tint, topLeft = Offset(center.x - r * 0.8f, center.y - r * 0.8f), size = Size(r * 1.6f, r * 1.6f))
        BlockColor.GREEN -> { // Cross
            drawLine(tint, Offset(center.x - r, center.y), Offset(center.x + r, center.y), strokeWidth = 3f)
            drawLine(tint, Offset(center.x, center.y - r), Offset(center.x, center.y + r), strokeWidth = 3f)
        }
        BlockColor.PURPLE -> drawStarEmblem(center, r * 1.1f, tint)
        else -> {}
    }
}
