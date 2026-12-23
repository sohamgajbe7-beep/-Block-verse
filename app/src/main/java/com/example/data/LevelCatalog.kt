package com.example.data

import kotlin.random.Random

/**
 * Provides 20 genuinely handcrafted levels (isHandcrafted = true)
 * plus a deterministic procedural generator for levels 21..1200+ (isHandcrafted = false).
 */
object LevelCatalog {
    const val TOTAL_LEVELS = 1200
    const val HANDCRAFTED_COUNT = 20

    private val handcraftedCache: List<LevelDefinition> by lazy { buildHandcrafted() }

    fun getLevel(levelNumber: Int): LevelDefinition {
        val clamped = levelNumber.coerceIn(1, TOTAL_LEVELS)
        return if (clamped <= HANDCRAFTED_COUNT) {
            handcraftedCache[clamped - 1]
        } else {
            generateProceduralLevel(clamped)
        }
    }

    fun getHandcraftedLevels(): List<LevelDefinition> = handcraftedCache

    fun getLevelsPage(start: Int, count: Int): List<LevelDefinition> {
        val safeStart = start.coerceIn(1, TOTAL_LEVELS)
        val end = (safeStart + count - 1).coerceAtMost(TOTAL_LEVELS)
        return (safeStart..end).map { getLevel(it) }
    }

    private fun buildHandcrafted(): List<LevelDefinition> {
        val list = mutableListOf<LevelDefinition>()

        // L1: Welcome Warmup
        list += LevelDefinition(
            1, "Neon Awakening", 8, true, 1, 14,
            listOf(ObjectiveProgress(ObjectiveType.LINES, 2), ObjectiveProgress(ObjectiveType.SCORE, 140)),
            50, 75,
            prefilled = mapOf(
                GridCoord(3, 0) to cell(BlockColor.CYAN),
                GridCoord(3, 1) to cell(BlockColor.CYAN),
                GridCoord(3, 2) to cell(BlockColor.ORANGE),
                GridCoord(3, 5) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(3, 6) to cell(BlockColor.ORANGE),
                GridCoord(3, 7) to cell(BlockColor.CYAN)
            ),
            starThresholds = Triple(140, 260, 420)
        )

        // L2: Star Collector
        list += LevelDefinition(
            2, "Star Catcher", 8, true, 1, 16,
            listOf(ObjectiveProgress(ObjectiveType.STARS, 3), ObjectiveProgress(ObjectiveType.LINES, 3)),
            60, 85,
            prefilled = mapOf(
                GridCoord(2, 2) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(2, 5) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(5, 3) to cell(BlockColor.PURPLE, SpecialBlockType.STAR),
                GridCoord(2, 1) to cell(BlockColor.CYAN),
                GridCoord(2, 6) to cell(BlockColor.CYAN),
                GridCoord(5, 4) to cell(BlockColor.GREEN)
            ),
            starThresholds = Triple(180, 340, 520)
        )

        // L3: Berry Orchard
        list += LevelDefinition(
            3, "Berry Pop", 8, true, 1, 18,
            listOf(ObjectiveProgress(ObjectiveType.FRUITS, 4)),
            65, 90,
            prefilled = mapOf(
                GridCoord(1, 3) to cell(BlockColor.RED, SpecialBlockType.FRUIT),
                GridCoord(3, 1) to cell(BlockColor.ORANGE, SpecialBlockType.FRUIT),
                GridCoord(4, 6) to cell(BlockColor.RED, SpecialBlockType.FRUIT),
                GridCoord(6, 4) to cell(BlockColor.GREEN, SpecialBlockType.FRUIT),
                GridCoord(3, 3) to cell(BlockColor.PURPLE),
                GridCoord(4, 4) to cell(BlockColor.PURPLE)
            ),
            starThresholds = Triple(200, 380, 600)
        )

        // L4: First Freeze
        list += LevelDefinition(
            4, "Frost Gate", 8, true, 2, 20,
            listOf(ObjectiveProgress(ObjectiveType.BREAK_ICE, 4), ObjectiveProgress(ObjectiveType.LINES, 4)),
            75, 100,
            prefilled = mapOf(
                GridCoord(3, 2) to ice(),
                GridCoord(3, 5) to ice(),
                GridCoord(4, 2) to ice(),
                GridCoord(4, 5) to ice(),
                GridCoord(3, 3) to cell(BlockColor.CYAN),
                GridCoord(4, 4) to cell(BlockColor.CYAN)
            ),
            starThresholds = Triple(260, 460, 720)
        )

        // L5: Crossroad
        list += LevelDefinition(
            5, "Laser Cross", 8, true, 2, 18,
            listOf(ObjectiveProgress(ObjectiveType.SCORE, 400), ObjectiveProgress(ObjectiveType.LINES, 5)),
            85, 115,
            prefilled = (0..7).filter { it !in 3..4 }.associate { i ->
                GridCoord(3, i) to cell(if (i % 2 == 0) BlockColor.ORANGE else BlockColor.YELLOW)
            } + mapOf(
                GridCoord(4, 3) to cell(BlockColor.CYAN, SpecialBlockType.LIGHTNING_ROW),
                GridCoord(4, 4) to cell(BlockColor.PURPLE, SpecialBlockType.LIGHTNING_COL)
            ),
            starThresholds = Triple(400, 620, 900)
        )

        // L6: Diamond Core
        list += LevelDefinition(
            6, "Diamond Core", 8, true, 2, 20,
            listOf(ObjectiveProgress(ObjectiveType.STARS, 4), ObjectiveProgress(ObjectiveType.BREAK_ICE, 4)),
            90, 120,
            prefilled = mapOf(
                GridCoord(2, 3) to ice(),
                GridCoord(2, 4) to ice(),
                GridCoord(5, 3) to ice(),
                GridCoord(5, 4) to ice(),
                GridCoord(3, 2) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(3, 5) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(4, 2) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(4, 5) to cell(BlockColor.YELLOW, SpecialBlockType.STAR)
            ),
            starThresholds = Triple(320, 560, 860)
        )

        // L7: Bomb Alley
        list += LevelDefinition(
            7, "Blast Alley", 8, true, 2, 18,
            listOf(ObjectiveProgress(ObjectiveType.FRUITS, 5), ObjectiveProgress(ObjectiveType.SPECIALS, 2)),
            95, 125,
            prefilled = mapOf(
                GridCoord(1, 1) to cell(BlockColor.RED, SpecialBlockType.BOMB),
                GridCoord(6, 6) to cell(BlockColor.RED, SpecialBlockType.BOMB),
                GridCoord(1, 4) to cell(BlockColor.ORANGE, SpecialBlockType.FRUIT),
                GridCoord(2, 2) to cell(BlockColor.GREEN, SpecialBlockType.FRUIT),
                GridCoord(4, 1) to cell(BlockColor.RED, SpecialBlockType.FRUIT),
                GridCoord(5, 5) to cell(BlockColor.ORANGE, SpecialBlockType.FRUIT),
                GridCoord(6, 3) to cell(BlockColor.GREEN, SpecialBlockType.FRUIT)
            ),
            starThresholds = Triple(360, 620, 920)
        )

        // L8: Checkerboard
        list += LevelDefinition(
            8, "Prism Grid", 8, true, 2, 22,
            listOf(ObjectiveProgress(ObjectiveType.LINES, 6), ObjectiveProgress(ObjectiveType.SCORE, 520)),
            100, 130,
            prefilled = (1..6 step 2).flatMap { r ->
                (1..6 step 2).map { c ->
                    GridCoord(r, c) to cell(
                        if ((r + c) % 4 == 0) BlockColor.PURPLE else BlockColor.CYAN,
                        if (r == 3 && c == 3) SpecialBlockType.RAINBOW else SpecialBlockType.NONE
                    )
                }
            }.toMap(),
            starThresholds = Triple(520, 780, 1100)
        )

        // L9: Twin Towers
        list += LevelDefinition(
            9, "Twin Spires", 8, true, 3, 22,
            listOf(ObjectiveProgress(ObjectiveType.BREAK_ICE, 6), ObjectiveProgress(ObjectiveType.STARS, 3)),
            110, 140,
            prefilled = (1..6).filter { it != 3 && it != 4 }.flatMap { r ->
                listOf(
                    GridCoord(r, 1) to ice(),
                    GridCoord(r, 6) to ice()
                )
            }.toMap().toMutableMap().apply {
                remove(GridCoord(1, 1))
                remove(GridCoord(6, 6))
                put(GridCoord(3, 3), cell(BlockColor.YELLOW, SpecialBlockType.STAR))
                put(GridCoord(4, 4), cell(BlockColor.YELLOW, SpecialBlockType.STAR))
                put(GridCoord(1, 4), cell(BlockColor.YELLOW, SpecialBlockType.STAR))
            },
            starThresholds = Triple(460, 740, 1080)
        )

        // L10: Milestone Grand Board (10×10!)
        list += LevelDefinition(
            10, "Apex Citadel", 10, true, 3, 24,
            listOf(
                ObjectiveProgress(ObjectiveType.LINES, 8),
                ObjectiveProgress(ObjectiveType.STARS, 5),
                ObjectiveProgress(ObjectiveType.SCORE, 800)
            ),
            160, 210,
            prefilled = mapOf(
                GridCoord(2, 2) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(2, 7) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(7, 2) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(7, 7) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(4, 4) to cell(BlockColor.RAINBOW, SpecialBlockType.RAINBOW),
                GridCoord(5, 5) to cell(BlockColor.YELLOW, SpecialBlockType.STAR),
                GridCoord(4, 5) to ice(),
                GridCoord(5, 4) to ice()
            ),
            starThresholds = Triple(800, 1200, 1750)
        )

        // L11..L20 handcrafted patterns
        val names = listOf(
            "Solar Ring", "Crystal Bridge", "Neon Frame", "Mystery Vault", "Turbo Wave",
            "Ice Fortress", "Star Nebula", "Combo Canyon", "Volt Temple", "Blockverse Core"
        )
        for (idx in 0 until 10) {
            val lvlNum = 11 + idx
            val is10 = lvlNum % 5 == 0
            val gs = if (is10) 10 else 8
            val mid = gs / 2
            val pre = mutableMapOf<GridCoord, BoardCell>()
            when (idx) {
                0 -> { // Solar Ring
                    for (c in 2 until gs - 2) {
                        pre[GridCoord(1, c)] = cell(BlockColor.ORANGE)
                        pre[GridCoord(gs - 2, c)] = cell(BlockColor.YELLOW)
                    }
                    pre[GridCoord(mid - 1, mid - 1)] = cell(BlockColor.YELLOW, SpecialBlockType.STAR)
                    pre[GridCoord(mid, mid)] = cell(BlockColor.RED, SpecialBlockType.FRUIT)
                }
                1 -> { // Crystal Bridge
                    for (c in 0 until gs) {
                        if (c != mid - 1 && c != mid) {
                            pre[GridCoord(mid - 1, c)] = ice()
                        }
                    }
                    pre[GridCoord(mid, 1)] = cell(BlockColor.CYAN, SpecialBlockType.LIGHTNING_ROW)
                    pre[GridCoord(mid, gs - 2)] = cell(BlockColor.YELLOW, SpecialBlockType.STAR)
                }
                2 -> { // Neon Frame
                    listOf(0, gs - 1).forEach { edge ->
                        listOf(0, 1, gs - 2, gs - 1).forEach { k ->
                            pre[GridCoord(edge, k)] = cell(BlockColor.PURPLE)
                        }
                    }
                    pre[GridCoord(mid, mid)] = cell(BlockColor.RAINBOW, SpecialBlockType.RAINBOW)
                    pre[GridCoord(2, mid)] = cell(BlockColor.RED, SpecialBlockType.FRUIT)
                    pre[GridCoord(gs - 3, mid - 1)] = cell(BlockColor.ORANGE, SpecialBlockType.FRUIT)
                }
                3 -> { // Mystery Vault
                    pre[GridCoord(2, 2)] = cell(BlockColor.PURPLE, SpecialBlockType.MYSTERY)
                    pre[GridCoord(2, gs - 3)] = cell(BlockColor.PURPLE, SpecialBlockType.MYSTERY)
                    pre[GridCoord(gs - 3, 2)] = cell(BlockColor.PURPLE, SpecialBlockType.MYSTERY)
                    pre[GridCoord(gs - 3, gs - 3)] = cell(BlockColor.PURPLE, SpecialBlockType.MYSTERY)
                    pre[GridCoord(mid, mid - 1)] = ice()
                    pre[GridCoord(mid - 1, mid)] = ice()
                }
                4 -> { // Turbo Wave (10x10)
                    for (c in 0 until gs step 2) {
                        pre[GridCoord(2 + (c % 3), c)] = cell(PieceLibrary.colorForIndex(c))
                        pre[GridCoord(gs - 3 - (c % 2), c)] = cell(BlockColor.YELLOW, if (c % 4 == 0) SpecialBlockType.STAR else SpecialBlockType.NONE)
                    }
                    pre[GridCoord(mid, mid)] = cell(BlockColor.ORANGE, SpecialBlockType.MULTIPLIER)
                }
                5 -> { // Ice Fortress
                    for (r in 2..5) {
                        for (c in 2..5) {
                            if (r == 2 || r == 5 || c == 2 || c == 5) {
                                pre[GridCoord(r, c)] = ice()
                            }
                        }
                    }
                    pre[GridCoord(3, 3)] = cell(BlockColor.RED, SpecialBlockType.BOMB)
                    pre[GridCoord(4, 4)] = cell(BlockColor.YELLOW, SpecialBlockType.STAR)
                }
                6 -> { // Star Nebula
                    listOf(
                        1 to 1, 1 to 6, 3 to 3, 3 to 4, 5 to 2, 5 to 5, 6 to 3
                    ).forEach { (r, c) ->
                        pre[GridCoord(r, c)] = cell(BlockColor.YELLOW, SpecialBlockType.STAR)
                    }
                    pre[GridCoord(4, 0)] = cell(BlockColor.CYAN, SpecialBlockType.LIGHTNING_ROW)
                }
                7 -> { // Combo Canyon
                    for (r in 1 until gs - 1) {
                        pre[GridCoord(r, 2)] = cell(BlockColor.GREEN)
                        pre[GridCoord(r, gs - 3)] = cell(BlockColor.ORANGE)
                    }
                    pre[GridCoord(mid, mid)] = cell(BlockColor.ORANGE, SpecialBlockType.MULTIPLIER)
                    pre[GridCoord(2, mid)] = cell(BlockColor.RED, SpecialBlockType.FRUIT)
                    pre[GridCoord(gs - 3, mid)] = cell(BlockColor.RED, SpecialBlockType.FRUIT)
                }
                8 -> { // Volt Temple
                    for (c in 1 until gs - 1 step 2) {
                        pre[GridCoord(2, c)] = cell(BlockColor.CYAN, SpecialBlockType.LIGHTNING_COL)
                        pre[GridCoord(5, c)] = ice()
                    }
                    pre[GridCoord(3, 3)] = cell(BlockColor.YELLOW, SpecialBlockType.STAR)
                    pre[GridCoord(4, 4)] = cell(BlockColor.YELLOW, SpecialBlockType.STAR)
                }
                else -> { // L20 Blockverse Core (10x10 boss level)
                    for (i in 1 until gs - 1) {
                        if (i != mid && i != mid - 1) {
                            pre[GridCoord(i, i)] = ice()
                            pre[GridCoord(i, gs - 1 - i)] = cell(
                                if (i % 2 == 0) BlockColor.YELLOW else BlockColor.RED,
                                if (i % 2 == 0) SpecialBlockType.STAR else SpecialBlockType.FRUIT
                            )
                        }
                    }
                    pre[GridCoord(mid - 1, mid - 1)] = cell(BlockColor.RAINBOW, SpecialBlockType.RAINBOW)
                    pre[GridCoord(mid, mid)] = cell(BlockColor.RED, SpecialBlockType.BOMB)
                }
            }
            val diff = (3 + idx / 4).coerceAtMost(5)
            val iceCount = pre.values.count { it.iceLayers > 0 }
            val starCount = pre.values.count { it.special == SpecialBlockType.STAR }
            val fruitCount = pre.values.count { it.special == SpecialBlockType.FRUIT }
            val objs = mutableListOf<ObjectiveProgress>()
            objs += ObjectiveProgress(ObjectiveType.LINES, 5 + idx / 2)
            if (iceCount > 0) objs += ObjectiveProgress(ObjectiveType.BREAK_ICE, iceCount)
            if (starCount > 0) objs += ObjectiveProgress(ObjectiveType.STARS, starCount)
            if (fruitCount > 0) objs += ObjectiveProgress(ObjectiveType.FRUITS, fruitCount)
            if (objs.size < 2) objs += ObjectiveProgress(ObjectiveType.SCORE, 550 + idx * 80)
            val baseTarget = 500 + idx * 95
            list += LevelDefinition(
                levelNumber = lvlNum,
                title = names[idx],
                gridSize = gs,
                isHandcrafted = true,
                difficulty = diff,
                maxMoves = 20 + (idx / 2) * 2 + (if (is10) 4 else 0),
                objectives = objs.take(3),
                rewardCoins = 100 + idx * 15 + (if (is10) 60 else 0),
                rewardXp = 130 + idx * 20,
                prefilled = pre,
                starThresholds = Triple(baseTarget, (baseTarget * 1.45f).toInt(), (baseTarget * 2f).toInt())
            )
        }
        return list
    }

    private fun generateProceduralLevel(levelNumber: Int): LevelDefinition {
        val rng = Random(levelNumber * 7919 + 2026)
        val isLarge = levelNumber % 5 == 0
        val gridSize = if (isLarge) 10 else 8
        val diff = ((levelNumber / 18) + 2).coerceIn(2, 5)
        val targetLines = (4 + (levelNumber % 9) + diff).coerceAtMost(20)
        val targetScore = 450 + (levelNumber * 12).coerceAtMost(3500) + (diff * 120)

        val pre = mutableMapOf<GridCoord, BoardCell>()
        val targetStars = if (levelNumber % 2 == 0) (3 + rng.nextInt(4)) else 0
        val targetIce = if (levelNumber % 3 == 0) (4 + rng.nextInt(5)) else 0
        val targetFruits = if (levelNumber % 4 == 1) (3 + rng.nextInt(4)) else 0

        val used = mutableSetOf<GridCoord>()
        fun pickFree(): GridCoord {
            repeat(80) {
                val coord = GridCoord(rng.nextInt(gridSize), rng.nextInt(gridSize))
                if (used.add(coord)) return coord
            }
            return GridCoord(0, 0)
        }

        repeat(targetIce) { pre[pickFree()] = ice() }
        repeat(targetStars) { pre[pickFree()] = cell(BlockColor.YELLOW, SpecialBlockType.STAR) }
        repeat(targetFruits) {
            pre[pickFree()] = cell(
                if (rng.nextBoolean()) BlockColor.RED else BlockColor.ORANGE,
                SpecialBlockType.FRUIT
            )
        }
        val extraFill = (3 + rng.nextInt(6)).coerceAtMost(gridSize * 2)
        repeat(extraFill) {
            val sp = when {
                rng.nextFloat() < 0.14f -> SpecialBlockType.BOMB
                rng.nextFloat() < 0.25f -> SpecialBlockType.LIGHTNING_ROW
                rng.nextFloat() < 0.35f -> SpecialBlockType.MYSTERY
                else -> SpecialBlockType.NONE
            }
            pre[pickFree()] = cell(PieceLibrary.colorForIndex(rng.nextInt(6)), sp)
        }

        val objs = mutableListOf<ObjectiveProgress>()
        objs += ObjectiveProgress(ObjectiveType.LINES, targetLines)
        if (targetIce > 0) objs += ObjectiveProgress(ObjectiveType.BREAK_ICE, targetIce)
        if (targetStars > 0) objs += ObjectiveProgress(ObjectiveType.STARS, targetStars)
        if (targetFruits > 0) objs += ObjectiveProgress(ObjectiveType.FRUITS, targetFruits)
        if (objs.size == 1) objs += ObjectiveProgress(ObjectiveType.SCORE, targetScore)

        val sectorNames = listOf("Volt", "Nova", "Prism", "Cyber", "Apex", "Pulse", "Echo", "Orbit")
        val nounNames = listOf("Grid", "Sector", "Chamber", "Vault", "Core", "Matrix", "Deck", "Ring")
        val title = "${sectorNames[levelNumber % sectorNames.size]} ${nounNames[(levelNumber / 3) % nounNames.size]}"

        return LevelDefinition(
            levelNumber = levelNumber,
            title = title,
            gridSize = gridSize,
            isHandcrafted = false,
            difficulty = diff,
            maxMoves = (18 + targetLines + diff).coerceAtMost(42),
            objectives = objs.take(3),
            rewardCoins = 75 + (diff * 20) + (if (isLarge) 40 else 0),
            rewardXp = 110 + (diff * 25),
            prefilled = pre,
            starThresholds = Triple(targetScore, (targetScore * 1.4f).toInt(), (targetScore * 1.9f).toInt())
        )
    }

    private fun cell(color: BlockColor, special: SpecialBlockType = SpecialBlockType.NONE) =
        BoardCell(color = color, special = special, iceLayers = 0)

    private fun ice() = BoardCell(color = BlockColor.FROZEN, special = SpecialBlockType.FROZEN, iceLayers = 2)
}
