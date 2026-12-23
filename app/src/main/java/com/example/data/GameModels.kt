package com.example.data

import androidx.compose.runtime.Immutable

enum class AppScreen {
    HOME,
    PLAY,
    ADVENTURE_MAP,
    DAILY_HUB,
    BRAIN_TRAINING,
    PHOTO_PUZZLE,
    SHOP,
    LEADERBOARD,
    QUESTS_ACHIEVEMENTS,
    SETTINGS
}

enum class GameMode(val title: String, val subtitle: String, val badge: String) {
    CLASSIC("Classic", "Endless 8×8 or 10×10 strategy", "ENDLESS"),
    ADVENTURE("Adventure", "1,000+ progressive levels", "LEVELS"),
    TIME_ATTACK("Time Attack", "Beat the 90-second rush", "ARCADE"),
    ZEN("Zen Mode", "Relaxing unlimited flow", "CHILL"),
    DAILY_CHALLENGE("Daily Challenge", "New date-seeded board daily", "DAILY"),
    BRAIN_TRAINING("Brain Training", "Smart logic target puzzles", "LOGIC")
}

enum class BlockColor(val label: String, val symbol: String) {
    CYAN("Cyan", "◆"),
    ORANGE("Orange", "▲"),
    YELLOW("Yellow", "●"),
    RED("Coral", "■"),
    GREEN("Emerald", "✚"),
    PURPLE("Violet", "★"),
    RAINBOW("Prism", "◈"),
    FROZEN("Ice", "❄")
}

enum class SpecialBlockType(val label: String, val shortCode: String, val description: String) {
    NONE("Standard", "", ""),
    RAINBOW("Rainbow", "R", "Clears all blocks of the target color"),
    BOMB("Bomb", "B", "Blasts a 3×3 area around impact"),
    LIGHTNING_ROW("Row Bolt", "⚡", "Clears the entire horizontal row"),
    LIGHTNING_COL("Col Bolt", "⇅", "Clears the entire vertical column"),
    STAR("Star", "★", "Collectible bonus XP & star objective"),
    FRUIT("Berry", "●", "Collectible adventure objective item"),
    FROZEN("Frozen", "❄", "Needs 2 clears to break completely"),
    MYSTERY("Mystery", "?", "Reveals a random coin, XP, or power-up"),
    MULTIPLIER("2× Boost", "2×", "Doubles points on your next clear")
}

enum class PowerUpType(
    val title: String,
    val shortTitle: String,
    val costCoins: Int,
    val description: String
) {
    UNDO("Undo", "Undo", 30, "Revert your last block placement"),
    REMOVE_PIECE("Drop One", "Swap1", 40, "Replace one tray piece"),
    HAMMER("Hammer", "Smash", 55, "Smash any single cell on the board"),
    SHUFFLE("Shuffle", "Mix", 35, "Deal 3 fresh tray pieces"),
    ROW_CLEAR("Row Beam", "Row", 70, "Laser-clear any entire row"),
    COL_CLEAR("Col Beam", "Col", 70, "Laser-clear any entire column"),
    RESCUE("Rescue", "Save", 90, "Clear center 4×4 when stuck")
}

enum class VisualTheme(
    val id: String,
    val title: String,
    val price: Int,
    val subtitle: String
) {
    ELECTRIC_NEON("electric_neon", "Electric Neon", 0, "Deep navy & electric cyan glow"),
    GALAXY("galaxy", "Deep Galaxy", 180, "Cosmic indigo & nebula magenta"),
    CYBERPUNK("cyberpunk", "Cyberpunk 2026", 240, "Hyper slate, acid lime & hot pink"),
    PASTEL("pastel", "Dream Pastel", 160, "Soft twilight & candy sheen")
}

enum class SkinStyle(
    val id: String,
    val title: String,
    val price: Int,
    val subtitle: String
) {
    GLOSSY_3D("glossy_3d", "Glossy 3D", 0, "Specular bevels & glass shine"),
    CRYSTAL("crystal", "Crystal Prism", 150, "Faceted translucent diamonds"),
    NEON_FRAME("neon_frame", "Cyber Frame", 200, "Glowing hollow neon borders"),
    PIXEL_RETRO("pixel_retro", "Pixel Classic", 120, "Crisp stepped arcade tiles")
}

enum class MascotOutfit(
    val id: String,
    val title: String,
    val price: Int,
    val badgeIcon: String
) {
    CYBER_VISOR("cyber_visor", "Cyber Visor", 0, "VISOR"),
    ROYAL_CROWN("royal_crown", "Gold Crown", 220, "CROWN"),
    WIZARD_HAT("wizard_hat", "Star Wizard", 180, "WIZ"),
    PARTY_HAT("party_hat", "Confetti Cap", 100, "PARTY"),
    HALO("halo", "Neon Halo", 260, "HALO"),
    HEADPHONES("headphones", "Beat Phones", 140, "AUDIO")
}

enum class PlayerAvatar(val id: String, val label: String, val price: Int, val color: BlockColor) {
    BLOCKY_FAN("blocky_fan", "Blocky", 0, BlockColor.PURPLE),
    NEON_CUBE("neon_cube", "Cube", 0, BlockColor.CYAN),
    STAR_ACE("star_ace", "Star", 100, BlockColor.YELLOW),
    BOLT_PRO("bolt_pro", "Bolt", 140, BlockColor.ORANGE),
    PRISM_LORD("prism_lord", "Prism", 200, BlockColor.RAINBOW),
    ICE_SAGE("ice_sage", "Frost", 160, BlockColor.GREEN)
}

enum class MascotMood {
    IDLE, HAPPY, EXCITED, COMBO, THINKING, WORRIED, LEVEL_UP, SAD
}

@Immutable
data class GridCoord(val row: Int, val col: Int)

@Immutable
data class PieceShape(
    val id: String,
    val name: String,
    val cells: List<GridCoord>,
    val color: BlockColor,
    val special: SpecialBlockType = SpecialBlockType.NONE,
    val weight: Int = 10
) {
    val width: Int get() = (cells.maxOfOrNull { it.col } ?: 0) + 1
    val height: Int get() = (cells.maxOfOrNull { it.row } ?: 0) + 1
}

@Immutable
data class BoardCell(
    val color: BlockColor,
    val special: SpecialBlockType = SpecialBlockType.NONE,
    val iceLayers: Int = 0
)

@Immutable
data class ObjectiveProgress(
    val type: ObjectiveType,
    val target: Int,
    val current: Int = 0
) {
    val isComplete: Boolean get() = current >= target
    val ratio: Float get() = if (target <= 0) 1f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

enum class ObjectiveType(val label: String) {
    SCORE("Score"),
    LINES("Lines"),
    STARS("Stars"),
    FRUITS("Berries"),
    BREAK_ICE("Break Ice"),
    SPECIALS("Specials")
}

@Immutable
data class LevelDefinition(
    val levelNumber: Int,
    val title: String,
    val gridSize: Int,
    val isHandcrafted: Boolean,
    val difficulty: Int, // 1..5
    val maxMoves: Int?, // null = unlimited
    val objectives: List<ObjectiveProgress>,
    val rewardCoins: Int,
    val rewardXp: Int,
    val prefilled: Map<GridCoord, BoardCell> = emptyMap(),
    val starThresholds: Triple<Int, Int, Int> = Triple(250, 500, 850)
)

@Immutable
data class DailyQuest(
    val id: String,
    val title: String,
    val target: Int,
    val progress: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    val claimed: Boolean
) {
    val isComplete: Boolean get() = progress >= target
}

@Immutable
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int,
    val rewardCoins: Int,
    val unlocked: Boolean
)

@Immutable
data class LeaderboardEntry(
    val id: String,
    val name: String,
    val avatarId: String,
    val score: Int,
    val level: Int,
    val isBot: Boolean,
    val isCurrentPlayer: Boolean = false
)

@Immutable
data class BrainChallenge(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: String,
    val rewardCoins: Int,
    val level: LevelDefinition
)

@Immutable
data class GameSettings(
    val darkMode: Boolean = true,
    val colorBlindMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val musicVolume: Float = 0.55f,
    val sfxVolume: Float = 0.85f,
    val muted: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val defaultGridSize: Int = 8,
    val showHintsButton: Boolean = true
)

@Immutable
data class PlayerProfile(
    val name: String = "BlockMaster",
    val avatarId: String = PlayerAvatar.BLOCKY_FAN.id,
    val coins: Int = 350,
    val xp: Int = 120,
    val level: Int = 1,
    val totalScore: Int = 0,
    val bestClassicScore: Int = 0,
    val bestTimeAttackScore: Int = 0,
    val highestCombo: Int = 0,
    val totalLinesCleared: Int = 0,
    val totalBlocksPlaced: Int = 0,
    val totalStarsCollected: Int = 0,
    val totalSpecialsCleared: Int = 0,
    val totalPerfectClears: Int = 0,
    val dailyChallengesWon: Int = 0,
    val photoPuzzlesSolved: Int = 0,
    val fastestLevelSeconds: Int = 0,
    val dailyStreak: Int = 1,
    val lastLoginDay: String = "",
    val lastDailyClaimDay: String = "",
    val highestUnlockedAdventureLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val selectedThemeId: String = VisualTheme.ELECTRIC_NEON.id,
    val selectedSkinId: String = SkinStyle.GLOSSY_3D.id,
    val selectedOutfitId: String = MascotOutfit.CYBER_VISOR.id,
    val unlockedThemeIds: Set<String> = setOf(VisualTheme.ELECTRIC_NEON.id),
    val unlockedSkinIds: Set<String> = setOf(SkinStyle.GLOSSY_3D.id),
    val unlockedOutfitIds: Set<String> = setOf(MascotOutfit.CYBER_VISOR.id),
    val unlockedAvatarIds: Set<String> = setOf(PlayerAvatar.BLOCKY_FAN.id, PlayerAvatar.NEON_CUBE.id),
    val powerUpInventory: Map<PowerUpType, Int> = mapOf(
        PowerUpType.UNDO to 3,
        PowerUpType.REMOVE_PIECE to 2,
        PowerUpType.HAMMER to 2,
        PowerUpType.SHUFFLE to 2,
        PowerUpType.ROW_CLEAR to 1,
        PowerUpType.COL_CLEAR to 1,
        PowerUpType.RESCUE to 1
    ),
    val brainCompletedIds: Set<String> = emptySet(),
    val weeklyEventBest: Int = 0,
    val recentGamesScores: List<Int> = emptyList()
) {
    val xpForNextLevel: Int get() = 250 + (level - 1) * 150
    val xpProgress: Float get() = (xp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)
    val rankTitle: String
        get() = when {
            level >= 30 -> "Grandmaster"
            level >= 20 -> "Legend"
            level >= 12 -> "Neon Ace"
            level >= 7 -> "Block Pro"
            level >= 4 -> "Strategist"
            else -> "Rookie"
        }
}

@Immutable
data class SavedSession(
    val mode: GameMode,
    val gridSize: Int,
    val adventureLevel: Int,
    val score: Int,
    val linesCleared: Int,
    val combo: Int,
    val movesUsed: Int,
    val multiplierActive: Int,
    val elapsedSeconds: Int,
    val cells: List<List<BoardCell?>>,
    val tray: List<PieceShape?>,
    val objectives: List<ObjectiveProgress>,
    val dailySeed: String? = null
)

@Immutable
data class ParticleFX(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: BlockColor,
    val size: Float,
    val life: Float,
    val maxLife: Float,
    val isConfetti: Boolean = false
)

@Immutable
data class FloatingTextFX(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val color: BlockColor,
    val scale: Float = 1f,
    val life: Float = 1f
)

@Immutable
data class UndoSnapshot(
    val cells: List<List<BoardCell?>>,
    val tray: List<PieceShape?>,
    val score: Int,
    val combo: Int,
    val linesCleared: Int,
    val movesUsed: Int,
    val multiplierActive: Int,
    val objectives: List<ObjectiveProgress>
)

@Immutable
data class ActiveGameState(
    val mode: GameMode = GameMode.CLASSIC,
    val gridSize: Int = 8,
    val levelDef: LevelDefinition? = null,
    val cells: List<List<BoardCell?>> = List(8) { List(8) { null } },
    val tray: List<PieceShape?> = emptyList(),
    val score: Int = 0,
    val displayedScore: Int = 0,
    val linesCleared: Int = 0,
    val combo: Int = 0,
    val maxComboThisRun: Int = 0,
    val movesUsed: Int = 0,
    val multiplierActive: Int = 1,
    val timeRemainingSeconds: Int = 90,
    val elapsedSeconds: Int = 0,
    val objectives: List<ObjectiveProgress> = emptyList(),
    val undoStack: List<UndoSnapshot> = emptyList(),
    val activePowerUp: PowerUpType? = null,
    val hintPlacement: Pair<Int, GridCoord>? = null, // trayIndex to topLeft
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isLevelWon: Boolean = false,
    val starsEarned: Int = 0,
    val coinsEarnedThisRun: Int = 0,
    val xpEarnedThisRun: Int = 0,
    val clearingCells: Set<GridCoord> = emptySet(),
    val lastComboBanner: String? = null,
    val lastEventMessage: String? = null,
    val flashAlpha: Float = 0f,
    val shakeIntensity: Float = 0f,
    val isPerfectClear: Boolean = false,
    val dailySeed: String? = null,
    val brainChallengeId: String? = null
)

@Immutable
data class PhotoPuzzleTile(
    val correctIndex: Int,
    val currentIndex: Int
)
