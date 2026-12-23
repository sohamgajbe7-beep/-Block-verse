package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicTrack
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.Achievement
import com.example.data.ActiveGameState
import com.example.data.AppScreen
import com.example.data.BlockColor
import com.example.data.BrainChallenge
import com.example.data.CatalogData
import com.example.data.DailyQuest
import com.example.data.FloatingTextFX
import com.example.data.GameMode
import com.example.data.GameSettings
import com.example.data.GridCoord
import com.example.data.LeaderboardEntry
import com.example.data.LeaderboardRepository
import com.example.data.LevelCatalog
import com.example.data.LevelDefinition
import com.example.data.LocalGameStore
import com.example.data.LocalLeaderboardRepository
import com.example.data.MascotMood
import com.example.data.MascotOutfit
import com.example.data.ObjectiveProgress
import com.example.data.ObjectiveType
import com.example.data.ParticleFX
import com.example.data.PieceLibrary
import com.example.data.PlayerAvatar
import com.example.data.PlayerProfile
import com.example.data.PowerUpType
import com.example.data.SavedSession
import com.example.data.SkinStyle
import com.example.data.UndoSnapshot
import com.example.data.VisualTheme
import com.example.engine.BlockPuzzleEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalGameStore(application)
    val leaderboardRepo: LeaderboardRepository = LocalLeaderboardRepository()
    private val sound = SoundEngine(application)

    private val _screen = MutableStateFlow(AppScreen.HOME)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val backStack = mutableListOf<AppScreen>()

    private val _profile = MutableStateFlow(store.loadProfile())
    val profile: StateFlow<PlayerProfile> = _profile.asStateFlow()

    private val _settings = MutableStateFlow(store.loadSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private val _quests = MutableStateFlow(store.loadDailyQuests())
    val quests: StateFlow<List<DailyQuest>> = _quests.asStateFlow()

    private val _achievements = MutableStateFlow(store.loadAchievements())
    val achievements: StateFlow<List<Achievement>> = _achievements.asStateFlow()

    private val _savedSession = MutableStateFlow(store.loadActiveSession())
    val savedSession: StateFlow<SavedSession?> = _savedSession.asStateFlow()

    private val _gameState = MutableStateFlow(ActiveGameState())
    val gameState: StateFlow<ActiveGameState> = _gameState.asStateFlow()

    private val _mascotMood = MutableStateFlow(MascotMood.HAPPY)
    val mascotMood: StateFlow<MascotMood> = _mascotMood.asStateFlow()

    private val _mascotMessage = MutableStateFlow("Ready to rule the blocks?")
    val mascotMessage: StateFlow<String> = _mascotMessage.asStateFlow()

    private val _particles = MutableStateFlow<List<ParticleFX>>(emptyList())
    val particles: StateFlow<List<ParticleFX>> = _particles.asStateFlow()

    private val _floatingTexts = MutableStateFlow<List<FloatingTextFX>>(emptyList())
    val floatingTexts: StateFlow<List<FloatingTextFX>> = _floatingTexts.asStateFlow()

    private val _achievementToast = MutableStateFlow<Achievement?>(null)
    val achievementToast: StateFlow<Achievement?> = _achievementToast.asStateFlow()

    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()

    private var timerJob: Job? = null
    private var fxJob: Job? = null
    private var nextFxId = 1L

    init {
        sound.updateSettings(_settings.value)
        checkDailyStreak()
        refreshLeaderboard()
        startFxLoop()
        sound.startMusic(MusicTrack.PUZZLE_CHILL)
    }

    private fun checkDailyStreak() {
        val today = store.todayKey()
        val p = _profile.value
        if (p.lastLoginDay != today) {
            val newStreak = if (p.lastLoginDay.isNotBlank()) p.dailyStreak + 1 else 1
            val updated = p.copy(
                dailyStreak = newStreak,
                lastLoginDay = today
            )
            saveProfileState(updated)
            updateAchievement("streak_3", newStreak)
        }
    }

    private fun saveProfileState(updated: PlayerProfile) {
        _profile.value = updated
        store.saveProfile(updated)
        refreshLeaderboard()
    }

    private fun refreshLeaderboard() {
        _leaderboard.value = leaderboardRepo.getEntries(_profile.value)
    }

    fun selectedTheme(): VisualTheme =
        VisualTheme.entries.find { it.id == _profile.value.selectedThemeId } ?: VisualTheme.ELECTRIC_NEON

    fun selectedSkin(): SkinStyle =
        SkinStyle.entries.find { it.id == _profile.value.selectedSkinId } ?: SkinStyle.GLOSSY_3D

    fun selectedOutfit(): MascotOutfit =
        MascotOutfit.entries.find { it.id == _profile.value.selectedOutfitId } ?: MascotOutfit.CYBER_VISOR

    fun navigateTo(target: AppScreen, pushBack: Boolean = true) {
        clickSfx()
        if (target == _screen.value) return
        if (pushBack) {
            backStack.add(_screen.value)
        }
        _screen.value = target
        when (target) {
            AppScreen.HOME -> sound.startMusic(MusicTrack.PUZZLE_CHILL)
            AppScreen.PLAY -> {
                val track = if (_gameState.value.mode == GameMode.TIME_ATTACK) {
                    MusicTrack.ARCADE_ENERGY
                } else {
                    MusicTrack.PUZZLE_CHILL
                }
                sound.startMusic(track)
            }
            AppScreen.LEADERBOARD -> refreshLeaderboard()
            else -> {}
        }
    }

    fun navigateBack() {
        clickSfx()
        if (_screen.value == AppScreen.PLAY) {
            persistCurrentSessionIfActive()
            stopGameTimer()
        }
        if (backStack.isNotEmpty()) {
            _screen.value = backStack.removeAt(backStack.lastIndex)
        } else {
            _screen.value = AppScreen.HOME
        }
        if (_screen.value == AppScreen.HOME) {
            sound.startMusic(MusicTrack.PUZZLE_CHILL)
        }
    }

    fun goHome() {
        clickSfx()
        if (_screen.value == AppScreen.PLAY) {
            persistCurrentSessionIfActive()
            stopGameTimer()
        }
        backStack.clear()
        _screen.value = AppScreen.HOME
        sound.startMusic(MusicTrack.PUZZLE_CHILL)
    }

    fun clickSfx() {
        sound.play(SoundEffect.BUTTON_CLICK)
    }

    fun pickupSfx() {
        sound.play(SoundEffect.BLOCK_PICKUP)
        sound.vibrate(10L, 55)
    }

    fun invalidSfx() {
        sound.play(SoundEffect.INVALID_PLACE)
        sound.vibrate(35L, 120)
        setMascot(MascotMood.WORRIED, "Oops, that doesn't fit there!")
    }

    fun onAppPause() {
        persistCurrentSessionIfActive()
        sound.pauseMusic()
    }

    fun onAppResume() {
        sound.resumeMusic()
    }

    // ---- GAME LAUNCHERS ----

    fun startClassic(gridSize: Int = _settings.value.defaultGridSize) {
        val tray = PieceLibrary.generateTray(difficultyBias = smartDifficultyBias())
        _gameState.value = ActiveGameState(
            mode = GameMode.CLASSIC,
            gridSize = gridSize,
            cells = BlockPuzzleEngine.emptyGrid(gridSize),
            tray = tray
        )
        setMascot(MascotMood.HAPPY, "Let's chase a new best!")
        incrementQuest("dq_challenges", 1)
        navigateTo(AppScreen.PLAY)
        startGameTimer()
    }

    fun startZen(gridSize: Int = _settings.value.defaultGridSize) {
        val tray = PieceLibrary.generateTray(difficultyBias = 1, allowSpecials = true)
        _gameState.value = ActiveGameState(
            mode = GameMode.ZEN,
            gridSize = gridSize,
            cells = BlockPuzzleEngine.emptyGrid(gridSize),
            tray = tray
        )
        setMascot(MascotMood.IDLE, "Breathe in. Place smart.")
        navigateTo(AppScreen.PLAY)
        startGameTimer()
    }

    fun startTimeAttack() {
        val tray = PieceLibrary.generateTray(difficultyBias = 1, allowSpecials = true)
        _gameState.value = ActiveGameState(
            mode = GameMode.TIME_ATTACK,
            gridSize = 8,
            cells = BlockPuzzleEngine.emptyGrid(8),
            tray = tray,
            timeRemainingSeconds = 90
        )
        setMascot(MascotMood.EXCITED, "90 seconds! Go fast!")
        incrementQuest("dq_challenges", 1)
        navigateTo(AppScreen.PLAY)
        startGameTimer()
    }

    fun startAdventureLevel(levelNumber: Int) {
        val def = LevelCatalog.getLevel(levelNumber)
        startLevelDefinition(def, GameMode.ADVENTURE, null)
    }

    fun startBrainChallenge(challenge: BrainChallenge) {
        startLevelDefinition(challenge.level, GameMode.BRAIN_TRAINING, challenge.id)
    }

    private fun startLevelDefinition(def: LevelDefinition, mode: GameMode, brainId: String?) {
        val starNeeded = def.objectives.any { it.type == ObjectiveType.STARS }
        val grid = BlockPuzzleEngine.buildLevelGrid(def)
        val tray = PieceLibrary.generateTray(
            random = Random(def.levelNumber * 313 + 91),
            difficultyBias = if (def.difficulty <= 2) 1 else 2,
            allowSpecials = true,
            starBoost = starNeeded
        )
        _gameState.value = ActiveGameState(
            mode = mode,
            gridSize = def.gridSize,
            levelDef = def,
            cells = grid,
            tray = tray,
            objectives = def.objectives,
            brainChallengeId = brainId
        )
        setMascot(MascotMood.THINKING, "Lv.${def.levelNumber}: ${def.title}")
        incrementQuest("dq_challenges", 1)
        navigateTo(AppScreen.PLAY)
        startGameTimer()
    }

    fun startDailyChallenge() {
        val today = store.todayKey()
        val seed = today.hashCode()
        val rng = Random(seed)
        val grid = MutableList(8) { MutableList<com.example.data.BoardCell?>(8) { null } }
        repeat(6) {
            val r = rng.nextInt(8)
            val c = rng.nextInt(8)
            grid[r][c] = com.example.data.BoardCell(
                color = PieceLibrary.colorForIndex(rng.nextInt(6)),
                special = if (it < 3) com.example.data.SpecialBlockType.STAR else com.example.data.SpecialBlockType.NONE
            )
        }
        val def = LevelDefinition(
            levelNumber = 0,
            title = "Daily $today",
            gridSize = 8,
            isHandcrafted = false,
            difficulty = 3,
            maxMoves = 22,
            objectives = listOf(
                ObjectiveProgress(ObjectiveType.LINES, 5),
                ObjectiveProgress(ObjectiveType.STARS, 3),
                ObjectiveProgress(ObjectiveType.SCORE, 600)
            ),
            rewardCoins = 180,
            rewardXp = 220,
            starThresholds = Triple(600, 900, 1300)
        )
        val tray = PieceLibrary.generateTray(random = rng, difficultyBias = 2, allowSpecials = true, starBoost = true)
        _gameState.value = ActiveGameState(
            mode = GameMode.DAILY_CHALLENGE,
            gridSize = 8,
            levelDef = def,
            cells = grid,
            tray = tray,
            objectives = def.objectives,
            dailySeed = today
        )
        setMascot(MascotMood.EXCITED, "Daily Challenge is live!")
        incrementQuest("dq_challenges", 1)
        navigateTo(AppScreen.PLAY)
        startGameTimer()
    }

    fun continueSavedGame() {
        val s = _savedSession.value ?: return startClassic()
        val levelDef = if (s.mode == GameMode.ADVENTURE && s.adventureLevel > 0) {
            LevelCatalog.getLevel(s.adventureLevel)
        } else null
        _gameState.value = ActiveGameState(
            mode = s.mode,
            gridSize = s.gridSize,
            levelDef = levelDef,
            cells = s.cells,
            tray = s.tray,
            score = s.score,
            displayedScore = s.score,
            linesCleared = s.linesCleared,
            combo = s.combo,
            movesUsed = s.movesUsed,
            multiplierActive = s.multiplierActive,
            elapsedSeconds = s.elapsedSeconds,
            objectives = s.objectives,
            dailySeed = s.dailySeed
        )
        setMascot(MascotMood.HAPPY, "Welcome back! Keep going!")
        navigateTo(AppScreen.PLAY)
        startGameTimer()
    }

    fun restartCurrentMode() {
        clickSfx()
        val gs = _gameState.value
        when {
            gs.mode == GameMode.ADVENTURE && gs.levelDef != null -> startAdventureLevel(gs.levelDef.levelNumber)
            gs.mode == GameMode.BRAIN_TRAINING && gs.brainChallengeId != null -> {
                CatalogData.brainChallenges.find { it.id == gs.brainChallengeId }?.let { startBrainChallenge(it) }
            }
            gs.mode == GameMode.DAILY_CHALLENGE -> startDailyChallenge()
            gs.mode == GameMode.TIME_ATTACK -> startTimeAttack()
            gs.mode == GameMode.ZEN -> startZen(gs.gridSize)
            else -> startClassic(gs.gridSize)
        }
    }

    // ---- CORE PLACEMENT ----

    fun tryPlacePiece(trayIndex: Int, topLeftRow: Int, topLeftCol: Int): Boolean {
        val st = _gameState.value
        if (st.isGameOver || st.isLevelWon || st.isPaused) return false
        val piece = st.tray.getOrNull(trayIndex) ?: return false
        if (!BlockPuzzleEngine.canPlace(st.cells, piece, topLeftRow, topLeftCol)) {
            invalidSfx()
            return false
        }

        // Save undo snapshot before mutating
        val snap = UndoSnapshot(
            cells = st.cells,
            tray = st.tray,
            score = st.score,
            combo = st.combo,
            linesCleared = st.linesCleared,
            movesUsed = st.movesUsed,
            multiplierActive = st.multiplierActive,
            objectives = st.objectives
        )

        val outcome = BlockPuzzleEngine.evaluatePlacement(
            cells = st.cells,
            piece = piece,
            topLeftRow = topLeftRow,
            topLeftCol = topLeftCol,
            currentCombo = st.combo,
            currentMultiplier = st.multiplierActive
        )

        val updatedTray = st.tray.toMutableList()
        updatedTray[trayIndex] = null
        val refilledTray = if (updatedTray.all { it == null }) {
            PieceLibrary.generateTray(
                difficultyBias = smartDifficultyBias(),
                allowSpecials = true,
                starBoost = st.objectives.any { it.type == ObjectiveType.STARS && !it.isComplete }
            )
        } else {
            updatedTray
        }

        val newScore = st.score + outcome.scoreGained
        val newMoves = st.movesUsed + 1
        val newLines = st.linesCleared + outcome.linesClearedCount
        val newMaxCombo = maxOf(st.maxComboThisRun, outcome.newCombo)
        val newObjectives = BlockPuzzleEngine.updateObjectives(st.objectives, newScore, outcome)

        // Audio & haptics
        when {
            outcome.rainbowTriggered -> {
                sound.play(SoundEffect.RAINBOW_POWER)
                sound.vibratePattern(longArrayOf(0, 30, 35, 50))
            }
            outcome.bombTriggered -> {
                sound.play(SoundEffect.BOMB_EXPLODE)
                sound.vibrate(65L, 210)
            }
            outcome.linesClearedCount >= 3 -> {
                sound.play(SoundEffect.MULTI_CLEAR)
                sound.vibratePattern(longArrayOf(0, 30, 30, 45))
            }
            outcome.linesClearedCount == 2 -> {
                sound.play(SoundEffect.DOUBLE_CLEAR)
                sound.vibrate(38L, 155)
            }
            outcome.linesClearedCount == 1 -> {
                sound.play(SoundEffect.SINGLE_CLEAR)
                sound.vibrate(25L, 115)
            }
            else -> {
                sound.play(SoundEffect.VALID_PLACE)
                sound.vibrate(14L, 70)
            }
        }
        if (outcome.starsCollected > 0) sound.play(SoundEffect.STAR_COLLECT)
        if (outcome.newCombo >= 2) sound.play(SoundEffect.COMBO_ACTIVATE)

        // FX bursts
        if (outcome.clearedCoords.isNotEmpty() && !_settings.value.reducedMotion) {
            spawnClearParticles(outcome.clearedCoords, st.gridSize, piece.color, outcome.isPerfectClear)
        }
        if (outcome.scoreGained > 0) {
            val label = buildString {
                append("+${outcome.scoreGained}")
                if (outcome.isPerfectClear) append(" PERFECT!")
                else if (outcome.linesClearedCount >= 3) append(" MEGA!")
            }
            spawnFloatingText(label, if (outcome.linesClearedCount >= 2) BlockColor.YELLOW else piece.color, if (outcome.linesClearedCount >= 2) 1.25f else 1f)
        }

        // Mascot reaction
        val comboBanner = if (outcome.newCombo >= 2) "COMBO ×${outcome.newCombo}!" else null
        when {
            outcome.isPerfectClear -> setMascot(MascotMood.LEVEL_UP, "PERFECT CLEAR!! Legendary!")
            outcome.newCombo >= 5 -> setMascot(MascotMood.COMBO, "UNSTOPPABLE ${outcome.newCombo}× COMBO!!")
            outcome.newCombo >= 2 -> setMascot(MascotMood.COMBO, "Sweet ${outcome.newCombo}× combo!")
            outcome.mysteryMessage != null -> setMascot(MascotMood.EXCITED, outcome.mysteryMessage)
            outcome.linesClearedCount >= 2 -> setMascot(MascotMood.EXCITED, "Awesome multi-clear!")
            outcome.linesClearedCount == 1 -> setMascot(MascotMood.HAPPY, "Clean line clear!")
            else -> if (Random.nextFloat() < 0.25f) setMascot(MascotMood.IDLE, "Nice placement!")
        }

        // Check win / game over
        val levelWon = st.levelDef != null && newObjectives.isNotEmpty() && newObjectives.all { it.isComplete }
        val maxMovesHit = st.levelDef?.maxMoves != null && newMoves >= st.levelDef.maxMoves && !levelWon
        val noValidMoves = if (st.mode == GameMode.ZEN) {
            false // Zen mode automatically rescues with a 1×1 rainbow dot if tray gets stuck!
        } else {
            !BlockPuzzleEngine.hasAnyValidMove(outcome.newCells, refilledTray)
        }

        // In Zen mode, ensure player never deadlocks
        val finalTray = if (st.mode == GameMode.ZEN && !BlockPuzzleEngine.hasAnyValidMove(outcome.newCells, refilledTray)) {
            listOf(PieceLibrary.singlePiece(com.example.data.SpecialBlockType.RAINBOW), PieceLibrary.singlePiece(), refilledTray.lastOrNull())
        } else {
            refilledTray
        }

        val gameOver = !levelWon && (maxMovesHit || noValidMoves)
        val stars = if (levelWon && st.levelDef != null) {
            BlockPuzzleEngine.computeStars(newScore, st.levelDef.starThresholds)
        } else 0

        val eventMsg = outcome.mysteryMessage ?: when {
            outcome.isPerfectClear -> "PERFECT BOARD CLEAR +350!"
            outcome.rainbowTriggered -> "Rainbow Blast!"
            outcome.bombTriggered -> "Boom! 3×3 Cleared!"
            else -> null
        }

        _gameState.value = st.copy(
            cells = outcome.newCells,
            tray = finalTray,
            score = newScore,
            linesCleared = newLines,
            combo = outcome.newCombo,
            maxComboThisRun = newMaxCombo,
            movesUsed = newMoves,
            multiplierActive = outcome.newMultiplier,
            objectives = newObjectives,
            undoStack = (st.undoStack + snap).takeLast(6),
            hintPlacement = null,
            activePowerUp = null,
            isLevelWon = levelWon,
            isGameOver = gameOver,
            starsEarned = stars,
            coinsEarnedThisRun = st.coinsEarnedThisRun + outcome.bonusCoins,
            xpEarnedThisRun = st.xpEarnedThisRun + outcome.bonusXp,
            clearingCells = outcome.clearedCoords,
            lastComboBanner = comboBanner,
            lastEventMessage = eventMsg,
            flashAlpha = if (outcome.rainbowTriggered || outcome.bombTriggered || outcome.isPerfectClear) 0.42f else if (outcome.linesClearedCount >= 2) 0.22f else 0f,
            shakeIntensity = if (outcome.bombTriggered || outcome.linesClearedCount >= 3 || outcome.isPerfectClear) 14f else if (outcome.linesClearedCount >= 2) 7f else 0f,
            isPerfectClear = outcome.isPerfectClear
        )

        // Update profile stats & quests
        applyProgressRewards(
            scoreGained = outcome.scoreGained,
            totalRunScore = newScore,
            linesGained = outcome.linesClearedCount,
            combo = outcome.newCombo,
            stars = outcome.starsCollected,
            specials = outcome.specialsTriggered,
            coins = outcome.bonusCoins,
            xp = outcome.bonusXp,
            perfect = outcome.isPerfectClear
        )

        if (levelWon) {
            handleLevelWon()
        } else if (gameOver) {
            handleGameOver()
        } else {
            persistCurrentSessionIfActive()
        }
        return true
    }

    private fun handleLevelWon() {
        stopGameTimer()
        sound.play(SoundEffect.LEVEL_COMPLETE)
        sound.startMusic(MusicTrack.CELEBRATION)
        spawnConfettiBurst()
        val st = _gameState.value
        val def = st.levelDef ?: return
        var p = _profile.value
        val rewardCoins = def.rewardCoins
        val rewardXp = def.rewardXp
        val newStarsMap = p.levelStars.toMutableMap()
        if (st.mode == GameMode.ADVENTURE) {
            val prev = newStarsMap[def.levelNumber] ?: 0
            if (st.starsEarned > prev) newStarsMap[def.levelNumber] = st.starsEarned
        }
        val nextUnlocked = if (st.mode == GameMode.ADVENTURE) {
            maxOf(p.highestUnlockedAdventureLevel, (def.levelNumber + 1).coerceAtMost(LevelCatalog.TOTAL_LEVELS))
        } else p.highestUnlockedAdventureLevel

        val fastest = if (p.fastestLevelSeconds == 0) st.elapsedSeconds else minOf(p.fastestLevelSeconds, st.elapsedSeconds.coerceAtLeast(1))
        val newDailyWins = if (st.mode == GameMode.DAILY_CHALLENGE) p.dailyChallengesWon + 1 else p.dailyChallengesWon
        val newBrainDone = if (st.mode == GameMode.BRAIN_TRAINING && st.brainChallengeId != null) {
            p.brainCompletedIds + st.brainChallengeId
        } else p.brainCompletedIds

        p = addXpAndCoins(
            p.copy(
                levelStars = newStarsMap,
                highestUnlockedAdventureLevel = nextUnlocked,
                fastestLevelSeconds = fastest,
                dailyChallengesWon = newDailyWins,
                brainCompletedIds = newBrainDone,
                weeklyEventBest = maxOf(p.weeklyEventBest, st.score)
            ),
            rewardXp,
            rewardCoins
        )
        saveProfileState(p)
        _savedSession.value = null
        store.saveActiveSession(null)
        _gameState.update {
            it.copy(
                coinsEarnedThisRun = it.coinsEarnedThisRun + rewardCoins,
                xpEarnedThisRun = it.xpEarnedThisRun + rewardXp
            )
        }
        setMascot(MascotMood.LEVEL_UP, "Stage Clear! ${st.starsEarned} Stars!")
        updateAchievement("level_explorer", newStarsMap.size)
        updateAchievement("daily_champion", newDailyWins)
        updateAchievement("brain_acolyte", newBrainDone.size)
    }

    private fun handleGameOver() {
        stopGameTimer()
        sound.play(SoundEffect.GAME_OVER)
        val st = _gameState.value
        val p = _profile.value
        val updated = p.copy(
            bestClassicScore = if (st.mode == GameMode.CLASSIC) maxOf(p.bestClassicScore, st.score) else p.bestClassicScore,
            bestTimeAttackScore = if (st.mode == GameMode.TIME_ATTACK) maxOf(p.bestTimeAttackScore, st.score) else p.bestTimeAttackScore,
            weeklyEventBest = maxOf(p.weeklyEventBest, st.score),
            recentGamesScores = (p.recentGamesScores + st.score).takeLast(12)
        )
        saveProfileState(updated)
        _savedSession.value = null
        store.saveActiveSession(null)
        setMascot(MascotMood.SAD, "No moves left! Rescue or retry?")
    }

    // ---- POWER-UPS ----

    fun activatePowerUp(type: PowerUpType) {
        val st = _gameState.value
        if (st.isGameOver && type != PowerUpType.RESCUE) return
        val count = _profile.value.powerUpInventory[type] ?: 0
        if (count <= 0) {
            if (_profile.value.coins >= type.costCoins) {
                buyPowerUp(type)
            } else {
                invalidSfx()
                setMascot(MascotMood.WORRIED, "Need ${type.costCoins} coins for ${type.shortTitle}!")
                return
            }
        }
        when (type) {
            PowerUpType.UNDO -> {
                val snap = st.undoStack.lastOrNull() ?: run {
                    invalidSfx()
                    return
                }
                consumePowerUp(type)
                _gameState.value = st.copy(
                    cells = snap.cells,
                    tray = snap.tray,
                    score = snap.score,
                    combo = snap.combo,
                    linesCleared = snap.linesCleared,
                    movesUsed = snap.movesUsed,
                    multiplierActive = snap.multiplierActive,
                    objectives = snap.objectives,
                    undoStack = st.undoStack.dropLast(1),
                    isGameOver = false
                )
                sound.play(SoundEffect.LEVEL_UNLOCK)
                setMascot(MascotMood.HAPPY, "Rewound your last move!")
            }
            PowerUpType.SHUFFLE -> {
                consumePowerUp(type)
                val newTray = PieceLibrary.generateTray(difficultyBias = 1, allowSpecials = true)
                _gameState.value = st.copy(tray = newTray, hintPlacement = null, isGameOver = false)
                sound.play(SoundEffect.RAINBOW_POWER)
                setMascot(MascotMood.EXCITED, "Fresh pieces dealt!")
            }
            PowerUpType.REMOVE_PIECE -> {
                val idx = st.tray.indexOfFirst { it != null }
                if (idx == -1) return
                consumePowerUp(type)
                val tray = st.tray.toMutableList()
                tray[idx] = PieceLibrary.singlePiece(com.example.data.SpecialBlockType.NONE, PieceLibrary.colorForIndex(Random.nextInt(6)))
                _gameState.value = st.copy(tray = tray, hintPlacement = null, isGameOver = false)
                sound.play(SoundEffect.COIN_COLLECT)
                setMascot(MascotMood.HAPPY, "Swapped a piece to a Dot!")
            }
            PowerUpType.RESCUE -> {
                consumePowerUp(type)
                val (grid, cleared) = BlockPuzzleEngine.applyRescueCenter(st.cells)
                if (!_settings.value.reducedMotion) spawnClearParticles(cleared, st.gridSize, BlockColor.CYAN, false)
                _gameState.value = st.copy(
                    cells = grid,
                    isGameOver = false,
                    flashAlpha = 0.35f,
                    shakeIntensity = 10f
                )
                sound.play(SoundEffect.BOMB_EXPLODE)
                setMascot(MascotMood.EXCITED, "Rescue blast! Back in action!")
                startGameTimer()
            }
            PowerUpType.HAMMER, PowerUpType.ROW_CLEAR, PowerUpType.COL_CLEAR -> {
                val toggled = if (st.activePowerUp == type) null else type
                _gameState.value = st.copy(activePowerUp = toggled)
                clickSfx()
                if (toggled != null) setMascot(MascotMood.THINKING, "Tap any cell for ${type.title}!")
            }
        }
    }

    fun applyTargetedPowerUp(coord: GridCoord) {
        val st = _gameState.value
        val active = st.activePowerUp ?: return
        consumePowerUp(active)
        when (active) {
            PowerUpType.HAMMER -> {
                val grid = BlockPuzzleEngine.applyHammer(st.cells, coord)
                spawnClearParticles(setOf(coord), st.gridSize, BlockColor.ORANGE, false)
                _gameState.value = st.copy(cells = grid, activePowerUp = null, shakeIntensity = 6f)
                sound.play(SoundEffect.BOMB_EXPLODE)
            }
            PowerUpType.ROW_CLEAR -> {
                val (grid, cleared) = BlockPuzzleEngine.applyRowClear(st.cells, coord.row)
                spawnClearParticles(cleared, st.gridSize, BlockColor.CYAN, false)
                _gameState.value = st.copy(cells = grid, activePowerUp = null, flashAlpha = 0.28f, shakeIntensity = 8f)
                sound.play(SoundEffect.RAINBOW_POWER)
            }
            PowerUpType.COL_CLEAR -> {
                val (grid, cleared) = BlockPuzzleEngine.applyColClear(st.cells, coord.col)
                spawnClearParticles(cleared, st.gridSize, BlockColor.PURPLE, false)
                _gameState.value = st.copy(cells = grid, activePowerUp = null, flashAlpha = 0.28f, shakeIntensity = 8f)
                sound.play(SoundEffect.RAINBOW_POWER)
            }
            else -> {}
        }
        setMascot(MascotMood.EXCITED, "${active.title} boom!")
        persistCurrentSessionIfActive()
    }

    fun requestHint() {
        clickSfx()
        val st = _gameState.value
        val best = BlockPuzzleEngine.findBestHint(st.cells, st.tray)
        if (best != null) {
            _gameState.value = st.copy(hintPlacement = best)
            setMascot(MascotMood.THINKING, "Try placing Piece #${best.first + 1} on the glowing spot!")
        } else {
            setMascot(MascotMood.WORRIED, "No valid moves — try Shuffle or Rescue!")
        }
    }

    fun togglePause() {
        clickSfx()
        _gameState.update { it.copy(isPaused = !it.isPaused) }
    }

    // ---- SHOP / CUSTOMIZATION ----

    fun buyOrEquipTheme(theme: VisualTheme) {
        val p = _profile.value
        if (theme.id in p.unlockedThemeIds) {
            saveProfileState(p.copy(selectedThemeId = theme.id))
            clickSfx()
        } else if (p.coins >= theme.price) {
            saveProfileState(p.copy(
                coins = p.coins - theme.price,
                unlockedThemeIds = p.unlockedThemeIds + theme.id,
                selectedThemeId = theme.id
            ))
            sound.play(SoundEffect.REWARD_CELEBRATION)
            setMascot(MascotMood.EXCITED, "${theme.title} equipped!")
        } else invalidSfx()
    }

    fun buyOrEquipSkin(skin: SkinStyle) {
        val p = _profile.value
        if (skin.id in p.unlockedSkinIds) {
            saveProfileState(p.copy(selectedSkinId = skin.id))
            clickSfx()
        } else if (p.coins >= skin.price) {
            saveProfileState(p.copy(
                coins = p.coins - skin.price,
                unlockedSkinIds = p.unlockedSkinIds + skin.id,
                selectedSkinId = skin.id
            ))
            sound.play(SoundEffect.REWARD_CELEBRATION)
        } else invalidSfx()
    }

    fun buyOrEquipOutfit(outfit: MascotOutfit) {
        val p = _profile.value
        if (outfit.id in p.unlockedOutfitIds) {
            saveProfileState(p.copy(selectedOutfitId = outfit.id))
            clickSfx()
        } else if (p.coins >= outfit.price) {
            saveProfileState(p.copy(
                coins = p.coins - outfit.price,
                unlockedOutfitIds = p.unlockedOutfitIds + outfit.id,
                selectedOutfitId = outfit.id
            ))
            sound.play(SoundEffect.REWARD_CELEBRATION)
            setMascot(MascotMood.LEVEL_UP, "Love my new ${outfit.title}!")
        } else invalidSfx()
    }

    fun buyOrEquipAvatar(avatar: PlayerAvatar) {
        val p = _profile.value
        if (avatar.id in p.unlockedAvatarIds) {
            saveProfileState(p.copy(avatarId = avatar.id))
            clickSfx()
        } else if (p.coins >= avatar.price) {
            saveProfileState(p.copy(
                coins = p.coins - avatar.price,
                unlockedAvatarIds = p.unlockedAvatarIds + avatar.id,
                avatarId = avatar.id
            ))
            sound.play(SoundEffect.REWARD_CELEBRATION)
        } else invalidSfx()
    }

    fun buyPowerUp(type: PowerUpType) {
        val p = _profile.value
        if (p.coins < type.costCoins) {
            invalidSfx()
            return
        }
        val inv = p.powerUpInventory.toMutableMap()
        inv[type] = (inv[type] ?: 0) + 1
        saveProfileState(p.copy(coins = p.coins - type.costCoins, powerUpInventory = inv))
        sound.play(SoundEffect.COIN_COLLECT)
    }

    private fun consumePowerUp(type: PowerUpType) {
        val p = _profile.value
        val inv = p.powerUpInventory.toMutableMap()
        inv[type] = ((inv[type] ?: 1) - 1).coerceAtLeast(0)
        saveProfileState(p.copy(powerUpInventory = inv))
    }

    // ---- REWARDED AD GRANTS ----

    fun grantRewardedCoins(amount: Int = 100) {
        val p = _profile.value
        saveProfileState(p.copy(coins = p.coins + amount))
        _gameState.update { it.copy(coinsEarnedThisRun = it.coinsEarnedThisRun + amount) }
        sound.play(SoundEffect.REWARD_CELEBRATION)
        spawnConfettiBurst()
        setMascot(MascotMood.EXCITED, "Reward earned: +$amount Coins!")
    }

    fun grantFreeRescue() {
        val st = _gameState.value
        val (grid, cleared) = BlockPuzzleEngine.applyRescueCenter(st.cells)
        if (!_settings.value.reducedMotion) spawnClearParticles(cleared, st.gridSize, BlockColor.CYAN, false)
        _gameState.value = st.copy(
            cells = grid,
            isGameOver = false,
            flashAlpha = 0.35f,
            shakeIntensity = 10f
        )
        sound.play(SoundEffect.BOMB_EXPLODE)
        setMascot(MascotMood.EXCITED, "Free Ad Rescue! Back in action!")
        startGameTimer()
    }

    fun notifyAdUnavailable() {
        setMascot(MascotMood.THINKING, "Ad is still loading — try again in a moment!")
    }

    // ---- QUESTS / STREAK / PHOTO PUZZLE ----

    fun claimDailyStreakReward() {
        val today = store.todayKey()
        val p = _profile.value
        if (p.lastDailyClaimDay == today) return
        val reward = 60 + (p.dailyStreak.coerceAtMost(7) * 20)
        saveProfileState(addXpAndCoins(p.copy(lastDailyClaimDay = today), 75, reward))
        sound.play(SoundEffect.REWARD_CELEBRATION)
        spawnConfettiBurst()
        setMascot(MascotMood.EXCITED, "Streak bonus +$reward coins!")
    }

    fun claimQuest(questId: String) {
        val list = _quests.value.toMutableList()
        val idx = list.indexOfFirst { it.id == questId }
        if (idx == -1) return
        val q = list[idx]
        if (!q.isComplete || q.claimed) return
        list[idx] = q.copy(claimed = true)
        _quests.value = list
        store.saveDailyQuests(list)
        saveProfileState(addXpAndCoins(_profile.value, q.rewardXp, q.rewardCoins))
        sound.play(SoundEffect.REWARD_CELEBRATION)
        spawnConfettiBurst()
    }

    fun onPhotoPuzzleSolved(gridSize: Int, seconds: Int) {
        val coins = 60 + gridSize * 20
        val xp = 80 + gridSize * 25
        val p = _profile.value
        val updated = addXpAndCoins(p.copy(photoPuzzlesSolved = p.photoPuzzlesSolved + 1), xp, coins)
        saveProfileState(updated)
        updateAchievement("photo_artist", updated.photoPuzzlesSolved)
        sound.play(SoundEffect.LEVEL_COMPLETE)
        spawnConfettiBurst()
        setMascot(MascotMood.LEVEL_UP, "Solved in ${seconds}s! +$coins coins!")
    }

    // ---- SETTINGS ----

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        store.saveSettings(next)
        sound.updateSettings(next)
    }

    fun toggleMute() {
        updateSettings { it.copy(muted = !it.muted) }
    }

    fun updatePlayerName(newName: String) {
        val clean = newName.trim().take(18).ifEmpty { "BlockMaster" }
        saveProfileState(_profile.value.copy(name = clean))
    }

    fun resetAllProgress() {
        store.clearAll()
        _profile.value = PlayerProfile()
        _settings.value = GameSettings()
        _quests.value = CatalogData.defaultDailyQuests()
        _achievements.value = CatalogData.achievementDefinitions()
        _savedSession.value = null
        sound.updateSettings(_settings.value)
        refreshLeaderboard()
        setMascot(MascotMood.HAPPY, "Fresh start! Let's play!")
    }

    fun dismissAchievementToast() {
        _achievementToast.value = null
    }

    fun shareScoreText(headline: String, score: Int, combo: Int, lines: Int) {
        val text = "BLOCKVERSE 2026 — $headline\n" +
            "Player: ${_profile.value.name} (Lv.${_profile.value.level})\n" +
            "Score: $score | Best Combo: ${combo}x | Lines: $lines\n" +
            "Think Fast. Place Smart. Can you beat my score?"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "Share Blockverse Score").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { getApplication<Application>().startActivity(chooser) }
    }

    // ---- INTERNAL PROGRESSION & LOOPS ----

    private fun applyProgressRewards(
        scoreGained: Int,
        totalRunScore: Int,
        linesGained: Int,
        combo: Int,
        stars: Int,
        specials: Int,
        coins: Int,
        xp: Int,
        perfect: Boolean
    ) {
        var p = _profile.value
        p = p.copy(
            totalScore = p.totalScore + scoreGained,
            totalBlocksPlaced = p.totalBlocksPlaced + 1,
            totalLinesCleared = p.totalLinesCleared + linesGained,
            totalStarsCollected = p.totalStarsCollected + stars,
            totalSpecialsCleared = p.totalSpecialsCleared + specials,
            totalPerfectClears = p.totalPerfectClears + (if (perfect) 1 else 0),
            highestCombo = maxOf(p.highestCombo, combo),
            bestClassicScore = if (_gameState.value.mode == GameMode.CLASSIC) maxOf(p.bestClassicScore, totalRunScore) else p.bestClassicScore,
            bestTimeAttackScore = if (_gameState.value.mode == GameMode.TIME_ATTACK) maxOf(p.bestTimeAttackScore, totalRunScore) else p.bestTimeAttackScore
        )
        p = addXpAndCoins(p, xp, coins)
        saveProfileState(p)

        if (linesGained > 0) incrementQuest("dq_lines", linesGained)
        if (stars > 0) incrementQuest("dq_stars", stars)
        if (combo >= 2) setQuestAtLeast("dq_combo", combo)

        updateAchievement("first_block", p.totalBlocksPlaced)
        updateAchievement("combo_master", p.highestCombo)
        updateAchievement("perfect_clear", p.totalPerfectClears)
        updateAchievement("lines_100", p.totalLinesCleared)
        updateAchievement("puzzle_genius", maxOf(p.bestClassicScore, totalRunScore))
        updateAchievement("rainbow_collector", p.totalSpecialsCleared)
        updateAchievement("high_roller", p.level)
    }

    private fun addXpAndCoins(profile: PlayerProfile, xpAdd: Int, coinsAdd: Int): PlayerProfile {
        var xp = profile.xp + xpAdd
        var lvl = profile.level
        var leveledUp = false
        while (xp >= 250 + (lvl - 1) * 150) {
            xp -= 250 + (lvl - 1) * 150
            lvl++
            leveledUp = true
        }
        if (leveledUp) {
            sound.play(SoundEffect.LEVEL_UNLOCK)
            setMascot(MascotMood.LEVEL_UP, "LEVEL $lvl!! Blocky leveled up!")
        }
        return profile.copy(xp = xp, level = lvl, coins = profile.coins + coinsAdd + if (leveledUp) 100 else 0)
    }

    private fun incrementQuest(id: String, delta: Int) {
        val list = _quests.value.map { q ->
            if (q.id == id && !q.claimed) q.copy(progress = (q.progress + delta).coerceAtMost(q.target)) else q
        }
        _quests.value = list
        store.saveDailyQuests(list)
    }

    private fun setQuestAtLeast(id: String, value: Int) {
        val list = _quests.value.map { q ->
            if (q.id == id && !q.claimed) q.copy(progress = maxOf(q.progress, value).coerceAtMost(q.target)) else q
        }
        _quests.value = list
        store.saveDailyQuests(list)
    }

    private fun updateAchievement(id: String, value: Int) {
        var newlyUnlocked: Achievement? = null
        val updated = _achievements.value.map { a ->
            if (a.id != id) return@map a
            val nextProg = maxOf(a.progress, value).coerceAtMost(a.target)
            if (!a.unlocked && nextProg >= a.target) {
                val unlocked = a.copy(progress = nextProg, unlocked = true)
                newlyUnlocked = unlocked
                unlocked
            } else {
                a.copy(progress = nextProg)
            }
        }
        _achievements.value = updated
        store.saveAchievements(updated)
        newlyUnlocked?.let { ach ->
            saveProfileState(_profile.value.copy(coins = _profile.value.coins + ach.rewardCoins))
            _achievementToast.value = ach
            sound.play(SoundEffect.ACHIEVEMENT)
            viewModelScope.launch {
                delay(3600)
                if (_achievementToast.value?.id == ach.id) _achievementToast.value = null
            }
        }
    }

    private fun smartDifficultyBias(): Int {
        val avg = _profile.value.recentGamesScores.takeLast(3).average()
        return when {
            avg.isNaN() || avg < 450 -> 1
            avg > 1800 -> 3
            else -> 2
        }
    }

    private fun persistCurrentSessionIfActive() {
        val st = _gameState.value
        if (st.isGameOver || st.isLevelWon || st.score == 0 && st.movesUsed == 0) return
        if (st.mode == GameMode.TIME_ATTACK) return
        val session = SavedSession(
            mode = st.mode,
            gridSize = st.gridSize,
            adventureLevel = st.levelDef?.levelNumber ?: 0,
            score = st.score,
            linesCleared = st.linesCleared,
            combo = st.combo,
            movesUsed = st.movesUsed,
            multiplierActive = st.multiplierActive,
            elapsedSeconds = st.elapsedSeconds,
            cells = st.cells,
            tray = st.tray,
            objectives = st.objectives,
            dailySeed = st.dailySeed
        )
        _savedSession.value = session
        store.saveActiveSession(session)
    }

    private fun setMascot(mood: MascotMood, message: String) {
        _mascotMood.value = mood
        _mascotMessage.value = message
    }

    private fun startGameTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val st = _gameState.value
                if (st.isPaused || st.isGameOver || st.isLevelWon || _screen.value != AppScreen.PLAY) continue
                if (st.mode == GameMode.TIME_ATTACK) {
                    val left = (st.timeRemainingSeconds - 1).coerceAtLeast(0)
                    _gameState.update { it.copy(timeRemainingSeconds = left, elapsedSeconds = it.elapsedSeconds + 1) }
                    if (left == 0) {
                        _gameState.update { it.copy(isGameOver = true) }
                        handleGameOver()
                    }
                } else {
                    _gameState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    private fun stopGameTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun spawnClearParticles(coords: Set<GridCoord>, gridSize: Int, fallbackColor: BlockColor, isPerfect: Boolean) {
        val list = mutableListOf<ParticleFX>()
        val rng = Random.Default
        coords.take(18).forEach { coord ->
            val bx = (coord.col + 0.5f) / gridSize * 0.84f + 0.08f
            val by = (coord.row + 0.5f) / gridSize * 0.42f + 0.22f
            repeat(if (isPerfect) 5 else 3) {
                val angle = rng.nextFloat() * 6.283f
                val speed = 0.008f + rng.nextFloat() * 0.022f
                list += ParticleFX(
                    id = nextFxId++,
                    x = bx,
                    y = by,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.008f,
                    color = if (isPerfect) PieceLibrary.colorForIndex(rng.nextInt(6)) else fallbackColor,
                    size = 6f + rng.nextFloat() * 7f,
                    life = 1f,
                    maxLife = 1f,
                    isConfetti = false
                )
            }
        }
        _particles.update { (it + list).takeLast(140) }
    }

    private fun spawnConfettiBurst() {
        if (_settings.value.reducedMotion) return
        val rng = Random.Default
        val confetti = List(48) {
            ParticleFX(
                id = nextFxId++,
                x = rng.nextFloat(),
                y = -0.05f - rng.nextFloat() * 0.2f,
                vx = (rng.nextFloat() - 0.5f) * 0.012f,
                vy = 0.012f + rng.nextFloat() * 0.016f,
                color = PieceLibrary.colorForIndex(rng.nextInt(6)),
                size = 8f + rng.nextFloat() * 6f,
                life = 1.6f,
                maxLife = 1.6f,
                isConfetti = true
            )
        }
        _particles.update { (it + confetti).takeLast(160) }
    }

    private fun spawnFloatingText(text: String, color: BlockColor, scale: Float) {
        _floatingTexts.update {
            (it + FloatingTextFX(nextFxId++, text, 0.5f, 0.28f, color, scale, 1f)).takeLast(4)
        }
    }

    private fun startFxLoop() {
        fxJob?.cancel()
        fxJob = viewModelScope.launch {
            while (isActive) {
                delay(24)
                if (_particles.value.isNotEmpty()) {
                    _particles.update { list ->
                        list.mapNotNull { p ->
                            val nextLife = p.life - 0.032f
                            if (nextLife <= 0f) null
                            else p.copy(
                                x = p.x + p.vx,
                                y = p.y + p.vy,
                                vy = p.vy + (if (p.isConfetti) 0.0004f else 0.0011f),
                                life = nextLife
                            )
                        }
                    }
                }
                if (_floatingTexts.value.isNotEmpty()) {
                    _floatingTexts.update { list ->
                        list.mapNotNull { ft ->
                            val nextLife = ft.life - 0.025f
                            if (nextLife <= 0f) null else ft.copy(life = nextLife)
                        }
                    }
                }
                val st = _gameState.value
                if (st.flashAlpha > 0f || st.shakeIntensity > 0f || st.displayedScore != st.score) {
                    val step = ((st.score - st.displayedScore) / 4).let { if (it == 0 && st.score != st.displayedScore) if (st.score > st.displayedScore) 1 else -1 else it }
                    _gameState.update {
                        it.copy(
                            displayedScore = it.displayedScore + step,
                            flashAlpha = (it.flashAlpha - 0.04f).coerceAtLeast(0f),
                            shakeIntensity = (it.shakeIntensity - 1.6f).coerceAtLeast(0f)
                        )
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopGameTimer()
        fxJob?.cancel()
        sound.release()
    }
}
