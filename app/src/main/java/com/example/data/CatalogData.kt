package com.example.data

object CatalogData {
    val botLeaderboard: List<LeaderboardEntry> = listOf(
        LeaderboardEntry("bot_1", "NovaSpark", PlayerAvatar.PRISM_LORD.id, 18450, 28, isBot = true),
        LeaderboardEntry("bot_2", "VoltKid26", PlayerAvatar.BOLT_PRO.id, 15220, 23, isBot = true),
        LeaderboardEntry("bot_3", "AstraPixel", PlayerAvatar.STAR_ACE.id, 12980, 19, isBot = true),
        LeaderboardEntry("bot_4", "CyberMia", PlayerAvatar.NEON_CUBE.id, 10440, 16, isBot = true),
        LeaderboardEntry("bot_5", "ZenTaro", PlayerAvatar.ICE_SAGE.id, 8760, 13, isBot = true),
        LeaderboardEntry("bot_6", "KairoFlow", PlayerAvatar.BLOCKY_FAN.id, 6820, 10, isBot = true),
        LeaderboardEntry("bot_7", "LumiDrop", PlayerAvatar.STAR_ACE.id, 4950, 7, isBot = true),
        LeaderboardEntry("bot_8", "EchoHex", PlayerAvatar.NEON_CUBE.id, 2840, 4, isBot = true)
    )

    fun defaultDailyQuests(): List<DailyQuest> = listOf(
        DailyQuest("dq_challenges", "Play 3 Games Today", 3, 0, 120, 100, false),
        DailyQuest("dq_combo", "Reach a 3× Combo", 3, 0, 150, 120, false),
        DailyQuest("dq_lines", "Clear 20 Lines", 20, 0, 180, 150, false),
        DailyQuest("dq_stars", "Collect 10 Stars", 10, 0, 160, 130, false)
    )

    fun achievementDefinitions(): List<Achievement> = listOf(
        Achievement("first_block", "First Block", "Place your very first block", 1, 0, 40, false),
        Achievement("combo_master", "Combo Master", "Hit a 5× consecutive combo", 5, 0, 150, false),
        Achievement("perfect_clear", "Perfect Clear", "Wipe the entire board clean", 1, 0, 250, false),
        Achievement("lines_100", "Century Clear", "Clear 100 total lines", 100, 0, 220, false),
        Achievement("puzzle_genius", "Puzzle Genius", "Score 3,000 in a single run", 3000, 0, 260, false),
        Achievement("level_explorer", "Level Explorer", "Complete 10 Adventure levels", 10, 0, 200, false),
        Achievement("daily_champion", "Daily Champion", "Complete 3 Daily Challenges", 3, 0, 180, false),
        Achievement("rainbow_collector", "Special Hunter", "Trigger 20 special blocks", 20, 0, 190, false),
        Achievement("photo_artist", "Memory Maker", "Solve 1 Photo Puzzle", 1, 0, 120, false),
        Achievement("brain_acolyte", "Brain Scholar", "Finish 2 Brain Training boards", 2, 0, 160, false),
        Achievement("streak_3", "On Fire", "Reach a 3-day streak", 3, 0, 140, false),
        Achievement("high_roller", "Block Legend", "Reach Player Level 10", 10, 0, 300, false)
    )

    val brainChallenges: List<BrainChallenge> by lazy {
        listOf(
            BrainChallenge(
                id = "bt_exact_row",
                title = "Icebreaker Logic",
                description = "Crack all 6 frozen seals in just 12 moves.",
                difficulty = "MEDIUM",
                rewardCoins = 120,
                level = LevelDefinition(
                    9001, "Icebreaker Logic", 8, true, 3, 12,
                    listOf(ObjectiveProgress(ObjectiveType.BREAK_ICE, 6), ObjectiveProgress(ObjectiveType.LINES, 3)),
                    120, 140,
                    prefilled = mapOf(
                        GridCoord(2, 2) to BoardCell(BlockColor.FROZEN, SpecialBlockType.FROZEN, 2),
                        GridCoord(2, 5) to BoardCell(BlockColor.FROZEN, SpecialBlockType.FROZEN, 2),
                        GridCoord(4, 1) to BoardCell(BlockColor.FROZEN, SpecialBlockType.FROZEN, 2),
                        GridCoord(4, 6) to BoardCell(BlockColor.FROZEN, SpecialBlockType.FROZEN, 2),
                        GridCoord(5, 3) to BoardCell(BlockColor.FROZEN, SpecialBlockType.FROZEN, 2),
                        GridCoord(5, 4) to BoardCell(BlockColor.FROZEN, SpecialBlockType.FROZEN, 2)
                    ),
                    starThresholds = Triple(220, 380, 560)
                )
            ),
            BrainChallenge(
                id = "bt_star_sprint",
                title = "Star Precision",
                description = "Collect all 5 stars efficiently within 10 moves.",
                difficulty = "HARD",
                rewardCoins = 150,
                level = LevelDefinition(
                    9002, "Star Precision", 8, true, 4, 10,
                    listOf(ObjectiveProgress(ObjectiveType.STARS, 5)),
                    150, 175,
                    prefilled = mapOf(
                        GridCoord(1, 3) to BoardCell(BlockColor.YELLOW, SpecialBlockType.STAR),
                        GridCoord(3, 1) to BoardCell(BlockColor.YELLOW, SpecialBlockType.STAR),
                        GridCoord(3, 6) to BoardCell(BlockColor.YELLOW, SpecialBlockType.STAR),
                        GridCoord(6, 2) to BoardCell(BlockColor.YELLOW, SpecialBlockType.STAR),
                        GridCoord(6, 5) to BoardCell(BlockColor.YELLOW, SpecialBlockType.STAR),
                        GridCoord(3, 3) to BoardCell(BlockColor.CYAN, SpecialBlockType.LIGHTNING_ROW)
                    ),
                    starThresholds = Triple(250, 420, 650)
                )
            ),
            BrainChallenge(
                id = "bt_score_surge",
                title = "Surge Equation",
                description = "Reach 650 points in 10 tactical moves using multipliers.",
                difficulty = "EXPERT",
                rewardCoins = 180,
                level = LevelDefinition(
                    9003, "Surge Equation", 8, true, 5, 10,
                    listOf(ObjectiveProgress(ObjectiveType.SCORE, 650), ObjectiveProgress(ObjectiveType.LINES, 4)),
                    180, 210,
                    prefilled = mapOf(
                        GridCoord(2, 3) to BoardCell(BlockColor.ORANGE, SpecialBlockType.MULTIPLIER),
                        GridCoord(5, 4) to BoardCell(BlockColor.ORANGE, SpecialBlockType.MULTIPLIER),
                        GridCoord(3, 0) to BoardCell(BlockColor.PURPLE),
                        GridCoord(3, 1) to BoardCell(BlockColor.PURPLE),
                        GridCoord(3, 6) to BoardCell(BlockColor.CYAN),
                        GridCoord(3, 7) to BoardCell(BlockColor.CYAN),
                        GridCoord(4, 3) to BoardCell(BlockColor.RED, SpecialBlockType.BOMB)
                    ),
                    starThresholds = Triple(650, 900, 1300)
                )
            ),
            BrainChallenge(
                id = "bt_berry_grid",
                title = "Orchard Matrix",
                description = "Harvest 6 berries across a 10×10 board.",
                difficulty = "MEDIUM",
                rewardCoins = 140,
                level = LevelDefinition(
                    9004, "Orchard Matrix", 10, true, 3, 16,
                    listOf(ObjectiveProgress(ObjectiveType.FRUITS, 6)),
                    140, 160,
                    prefilled = mapOf(
                        GridCoord(1, 2) to BoardCell(BlockColor.RED, SpecialBlockType.FRUIT),
                        GridCoord(1, 7) to BoardCell(BlockColor.ORANGE, SpecialBlockType.FRUIT),
                        GridCoord(4, 4) to BoardCell(BlockColor.GREEN, SpecialBlockType.FRUIT),
                        GridCoord(5, 5) to BoardCell(BlockColor.RED, SpecialBlockType.FRUIT),
                        GridCoord(8, 2) to BoardCell(BlockColor.ORANGE, SpecialBlockType.FRUIT),
                        GridCoord(8, 7) to BoardCell(BlockColor.GREEN, SpecialBlockType.FRUIT)
                    ),
                    starThresholds = Triple(350, 560, 820)
                )
            )
        )
    }

    val weeklyEventTitle = "Neon Prism Cup"
    val weeklyEventSubtitle = "Score big before Sunday reset for exclusive badges & coins!"
    val weeklyEventTarget = 2500
    val weeklyEventRewardCoins = 400
}
