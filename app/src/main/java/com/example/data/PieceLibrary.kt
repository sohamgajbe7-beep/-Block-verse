package com.example.data

import kotlin.random.Random

object PieceLibrary {
    private data class ShapeTemplate(
        val id: String,
        val name: String,
        val coords: List<Pair<Int, Int>>,
        val baseWeight: Int,
        val tier: Int // 1=easy, 2=medium, 3=advanced
    )

    private val templates = listOf(
        // Single & 2-block
        ShapeTemplate("dot", "Dot", listOf(0 to 0), 10, 1),
        ShapeTemplate("h2", "Pair H", listOf(0 to 0, 0 to 1), 12, 1),
        ShapeTemplate("v2", "Pair V", listOf(0 to 0, 1 to 0), 12, 1),
        // Straight 3, 4, 5
        ShapeTemplate("h3", "Bar 3", listOf(0 to 0, 0 to 1, 0 to 2), 14, 1),
        ShapeTemplate("v3", "Col 3", listOf(0 to 0, 1 to 0, 2 to 0), 14, 1),
        ShapeTemplate("h4", "Bar 4", listOf(0 to 0, 0 to 1, 0 to 2, 0 to 3), 10, 2),
        ShapeTemplate("v4", "Col 4", listOf(0 to 0, 1 to 0, 2 to 0, 3 to 0), 10, 2),
        ShapeTemplate("h5", "Line 5", listOf(0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4), 5, 3),
        ShapeTemplate("v5", "Pillar 5", listOf(0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0), 5, 3),
        // Squares
        ShapeTemplate("sq2", "Quad", listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1), 14, 1),
        ShapeTemplate("rect23h", "Brick 2×3", listOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2), 6, 3),
        ShapeTemplate("rect23v", "Tower 3×2", listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1, 2 to 0, 2 to 1), 6, 3),
        ShapeTemplate("sq3", "Mega 3×3", listOf(
            0 to 0, 0 to 1, 0 to 2,
            1 to 0, 1 to 1, 1 to 2,
            2 to 0, 2 to 1, 2 to 2
        ), 5, 3),
        // Small Corners (3 cells)
        ShapeTemplate("c3a", "Mini L", listOf(0 to 0, 1 to 0, 1 to 1), 11, 1),
        ShapeTemplate("c3b", "Mini J", listOf(0 to 1, 1 to 0, 1 to 1), 11, 1),
        ShapeTemplate("c3c", "Mini 7", listOf(0 to 0, 0 to 1, 1 to 1), 11, 1),
        ShapeTemplate("c3d", "Mini F", listOf(0 to 0, 0 to 1, 1 to 0), 11, 1),
        // Large L & J shapes (4 cells)
        ShapeTemplate("l4", "L Piece", listOf(0 to 0, 1 to 0, 2 to 0, 2 to 1), 10, 2),
        ShapeTemplate("j4", "J Piece", listOf(0 to 1, 1 to 1, 2 to 0, 2 to 1), 10, 2),
        ShapeTemplate("l4r", "L Flat", listOf(0 to 0, 0 to 1, 0 to 2, 1 to 0), 9, 2),
        ShapeTemplate("j4r", "J Flat", listOf(0 to 0, 0 to 1, 0 to 2, 1 to 2), 9, 2),
        // Big 3×3 corners (5 cells)
        ShapeTemplate("big_l", "Big L", listOf(0 to 0, 1 to 0, 2 to 0, 2 to 1, 2 to 2), 6, 3),
        ShapeTemplate("big_7", "Big 7", listOf(0 to 0, 0 to 1, 0 to 2, 1 to 2, 2 to 2), 6, 3),
        // T shapes
        ShapeTemplate("t_up", "T Up", listOf(0 to 1, 1 to 0, 1 to 1, 1 to 2), 10, 2),
        ShapeTemplate("t_down", "T Down", listOf(0 to 0, 0 to 1, 0 to 2, 1 to 1), 10, 2),
        ShapeTemplate("t_left", "T Left", listOf(0 to 1, 1 to 0, 1 to 1, 2 to 1), 9, 2),
        ShapeTemplate("t_right", "T Right", listOf(0 to 0, 1 to 0, 1 to 1, 2 to 0), 9, 2),
        // Zigzags (S & Z)
        ShapeTemplate("s_h", "Zig S", listOf(0 to 1, 0 to 2, 1 to 0, 1 to 1), 9, 2),
        ShapeTemplate("z_h", "Zag Z", listOf(0 to 0, 0 to 1, 1 to 1, 1 to 2), 9, 2),
        ShapeTemplate("s_v", "Step V", listOf(0 to 0, 1 to 0, 1 to 1, 2 to 1), 8, 2),
        // Irregular Plus / U
        ShapeTemplate("plus", "Plus", listOf(0 to 1, 1 to 0, 1 to 1, 1 to 2, 2 to 1), 4, 3),
        ShapeTemplate("u_shape", "U Cap", listOf(0 to 0, 0 to 2, 1 to 0, 1 to 1, 1 to 2), 4, 3)
    )

    private val standardColors = listOf(
        BlockColor.CYAN,
        BlockColor.ORANGE,
        BlockColor.YELLOW,
        BlockColor.RED,
        BlockColor.GREEN,
        BlockColor.PURPLE
    )

    fun generateTray(
        random: Random = Random.Default,
        difficultyBias: Int = 2, // 1=friendly, 2=balanced, 3=challenging
        allowSpecials: Boolean = true,
        starBoost: Boolean = false
    ): List<PieceShape> {
        val pool = templates.map { t ->
            val adjusted = when {
                difficultyBias <= 1 && t.tier == 3 -> (t.baseWeight / 2).coerceAtLeast(1)
                difficultyBias <= 1 && t.tier == 1 -> t.baseWeight + 6
                difficultyBias >= 3 && t.tier == 3 -> t.baseWeight + 5
                else -> t.baseWeight
            }
            t to adjusted
        }
        val totalWeight = pool.sumOf { it.second }

        var largeCount = 0
        return List(3) { idx ->
            val effectivePool = if (largeCount >= 1) {
                pool.filter { it.first.tier < 3 }
            } else {
                pool
            }
            val effectiveWeight = effectivePool.sumOf { it.second }
            var roll = random.nextInt(effectiveWeight)
            var picked = effectivePool.first().first
            for ((tpl, w) in effectivePool) {
                roll -= w
                if (roll < 0) {
                    picked = tpl
                    break
                }
            }
            if (picked.tier >= 3) largeCount++
            val special = if (allowSpecials) pickSpecial(random, starBoost, idx == 1) else SpecialBlockType.NONE
            val color = if (special == SpecialBlockType.RAINBOW) {
                BlockColor.RAINBOW
            } else {
                standardColors[random.nextInt(standardColors.size)]
            }
            PieceShape(
                id = "${picked.id}_${random.nextInt(100000)}_$idx",
                name = picked.name,
                cells = picked.coords.map { GridCoord(it.first, it.second) },
                color = color,
                special = special,
                weight = picked.baseWeight
            )
        }
    }

    private fun pickSpecial(random: Random, starBoost: Boolean, midSlot: Boolean): SpecialBlockType {
        val r = random.nextFloat()
        return when {
            starBoost && midSlot && r < 0.35f -> SpecialBlockType.STAR
            r < 0.045f -> SpecialBlockType.RAINBOW
            r < 0.095f -> SpecialBlockType.BOMB
            r < 0.135f -> SpecialBlockType.LIGHTNING_ROW
            r < 0.175f -> SpecialBlockType.LIGHTNING_COL
            r < 0.225f -> SpecialBlockType.STAR
            r < 0.265f -> SpecialBlockType.MULTIPLIER
            r < 0.305f -> SpecialBlockType.MYSTERY
            else -> SpecialBlockType.NONE
        }
    }

    fun singlePiece(special: SpecialBlockType = SpecialBlockType.NONE, color: BlockColor = BlockColor.CYAN): PieceShape {
        return PieceShape(
            id = "single_${System.nanoTime()}",
            name = special.label.ifEmpty { "Dot" },
            cells = listOf(GridCoord(0, 0)),
            color = if (special == SpecialBlockType.RAINBOW) BlockColor.RAINBOW else color,
            special = special
        )
    }

    fun colorForIndex(i: Int): BlockColor = standardColors[i.mod(standardColors.size)]
}
