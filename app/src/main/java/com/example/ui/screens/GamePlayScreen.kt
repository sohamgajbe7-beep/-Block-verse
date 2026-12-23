package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ads.BannerAdView
import com.example.data.ActiveGameState
import com.example.data.FloatingTextFX
import com.example.data.GameMode
import com.example.data.GameSettings
import com.example.data.GridCoord
import com.example.data.MascotMood
import com.example.data.MascotOutfit
import com.example.data.ObjectiveProgress
import com.example.data.ParticleFX
import com.example.data.PieceShape
import com.example.data.PlayerProfile
import com.example.data.PowerUpType
import com.example.data.SkinStyle
import com.example.data.SpecialBlockType
import com.example.engine.BlockPuzzleEngine
import com.example.ui.components.AmbientBackground
import com.example.ui.components.BlockyMascot
import com.example.ui.components.CoinPill
import com.example.ui.components.ParticleOverlay
import com.example.ui.components.ShareResultCardDialog
import com.example.ui.components.drawGlossyBlock
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricNavyDeep
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.HotOrange
import com.example.ui.theme.LocalColorBlindMode
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalVisualThemeTokens
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SolarYellow
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun GamePlayScreen(
    state: ActiveGameState,
    profile: PlayerProfile,
    settings: GameSettings,
    skin: SkinStyle,
    outfit: MascotOutfit,
    mascotMood: MascotMood,
    mascotMessage: String,
    particles: List<ParticleFX>,
    floatingTexts: List<FloatingTextFX>,
    rewardedReady: Boolean = false,
    onBack: () -> Unit,
    onPickup: () -> Unit,
    onPlace: (Int, Int, Int) -> Boolean,
    onPowerUp: (PowerUpType) -> Unit,
    onTargetCell: (GridCoord) -> Unit,
    onHint: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleMute: () -> Unit,
    onRestart: () -> Unit,
    onNextAdventureLevel: () -> Unit,
    onShareScore: (String, Int, Int, Int) -> Unit,
    onWatchAdForRescue: () -> Unit = {},
    onWatchAdForCoins: () -> Unit = {}
) {
    val tokens = LocalVisualThemeTokens.current
    val cb = LocalColorBlindMode.current
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current

    var boardBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var rootBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var selectedTrayIndex by remember { mutableStateOf<Int?>(null) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var showShareDialog by remember { mutableStateOf(false) }

    val latestBoardBounds by rememberUpdatedState(boardBoundsInRoot)
    val latestGridSize by rememberUpdatedState(state.gridSize)
    val latestCells by rememberUpdatedState(state.cells)
    val latestOnPlace by rememberUpdatedState(onPlace)
    val latestOnPickup by rememberUpdatedState(onPickup)

    val pulsePhase = if (reducedMotion) 0f else {
        val inf = rememberInfiniteTransition(label = "special_pulse")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 6.283f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
            label = "phase"
        )
        p
    }

    val shakeX = if (!reducedMotion && state.shakeIntensity > 0f) {
        (Random.nextFloat() * 2f - 1f) * state.shakeIntensity
    } else 0f
    val shakeY = if (!reducedMotion && state.shakeIntensity > 0f) {
        (Random.nextFloat() * 2f - 1f) * state.shakeIntensity
    } else 0f

    val draggingPiece = draggingIndex?.let { state.tray.getOrNull(it) }
    val cellPxOnBoard = if (boardBoundsInRoot.width > 0f) boardBoundsInRoot.width / state.gridSize else 0f

    // Single source of truth for lift offset, preview coordinate, and actual drop target
    val hoverGridCoord: GridCoord? = remember(draggingPiece, dragPointerInRoot, boardBoundsInRoot, state.gridSize) {
        if (draggingPiece == null) return@remember null
        computeDropGridCoord(
            piece = draggingPiece,
            pointerInRoot = dragPointerInRoot,
            boardBoundsInRoot = boardBoundsInRoot,
            gridSize = state.gridSize
        )
    }
    val isHoverValid = draggingPiece != null && hoverGridCoord != null &&
        BlockPuzzleEngine.canPlace(state.cells, draggingPiece, hoverGridCoord.row, hoverGridCoord.col)

    AmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { rootBoundsInRoot = it.boundsInRoot() }
                .offset { IntOffset(shakeX.roundToInt(), shakeY.roundToInt()) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .widthIn(max = 520.dp)
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Game HUD
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                state.levelDef != null && state.mode == GameMode.ADVENTURE -> "Level ${state.levelDef.levelNumber}"
                                state.levelDef != null -> state.levelDef.title
                                else -> state.mode.title
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${state.displayedScore}",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (state.multiplierActive > 1) {
                                Surface(shape = RoundedCornerShape(8.dp), color = SolarYellow) {
                                    Text(
                                        text = "${state.multiplierActive}×",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricNavyDeep,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (state.mode == GameMode.TIME_ATTACK) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (state.timeRemainingSeconds <= 15) NeonCoral.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = "Time left", tint = if (state.timeRemainingSeconds <= 15) NeonCoral else SolarYellow, modifier = Modifier.size(16.dp))
                                Text("${state.timeRemainingSeconds}s", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    } else if (state.levelDef?.maxMoves != null) {
                        val left = (state.levelDef.maxMoves - state.movesUsed).coerceAtLeast(0)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (left <= 4) NeonCoral.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("$left", style = MaterialTheme.typography.labelLarge, color = if (left <= 4) NeonCoral else ElectricCyan)
                                Text("MOVES", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        CoinPill(coins = profile.coins)
                    }
                    IconButton(onClick = onToggleMute, modifier = Modifier.testTag("game_mute_button")) {
                        Icon(
                            if (settings.muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = "Mute toggle",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onTogglePause, modifier = Modifier.testTag("game_pause_button")) {
                        Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(22.dp))
                    }
                }

                // Compact Mascot + Objective Chips Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BlockyMascot(
                        mood = mascotMood,
                        outfit = outfit,
                        message = mascotMessage,
                        size = 44.dp,
                        showSpeechBubble = state.objectives.isEmpty(),
                        horizontalBubble = true,
                        modifier = Modifier.weight(if (state.objectives.isEmpty()) 1f else 0.16f)
                    )
                    if (state.objectives.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .weight(0.84f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.objectives.forEach { obj -> ObjectiveChip(obj) }
                        }
                    }
                }

                // Active power-up targeting banner
                AnimatedVisibility(visible = state.activePowerUp != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SolarYellow.copy(alpha = 0.22f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SolarYellow, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "Tap a board cell to fire ${state.activePowerUp?.title.orEmpty()}!",
                            style = MaterialTheme.typography.labelLarge,
                            color = SolarYellow,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Main Board Canvas
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    val boardSide = minOf(maxWidth, maxHeight)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = tokens.boardBg,
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .size(boardSide)
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    listOf(tokens.accentPrimary.copy(alpha = 0.8f), tokens.accentSecondary.copy(alpha = 0.65f))
                                ),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .testTag("puzzle_board")
                    ) {
                        val innerPad = 6.dp
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPad)
                                .onGloballyPositioned { boardBoundsInRoot = it.boundsInRoot() }
                                .pointerInput(state.activePowerUp, state.gridSize, selectedTrayIndex, state.tray) {
                                    detectTapGestures { offset ->
                                        if (size.width <= 0) return@detectTapGestures
                                        val cs = size.width.toFloat() / state.gridSize
                                        val col = (offset.x / cs).toInt().coerceIn(0, state.gridSize - 1)
                                        val row = (offset.y / cs).toInt().coerceIn(0, state.gridSize - 1)
                                        if (state.activePowerUp != null) {
                                            onTargetCell(GridCoord(row, col))
                                        } else {
                                            val sel = selectedTrayIndex
                                            val selPiece = sel?.let { state.tray.getOrNull(it) }
                                            if (sel != null && selPiece != null) {
                                                // Center tapped piece on tapped cell
                                                val topR = (row - selPiece.height / 2).coerceIn(0, (state.gridSize - selPiece.height).coerceAtLeast(0))
                                                val topC = (col - selPiece.width / 2).coerceIn(0, (state.gridSize - selPiece.width).coerceAtLeast(0))
                                                if (latestOnPlace(sel, topR, topC)) {
                                                    selectedTrayIndex = null
                                                }
                                            }
                                        }
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val n = state.gridSize
                                val cs = size.width / n
                                val hint = state.hintPlacement
                                val hintPiece = hint?.let { state.tray.getOrNull(it.first) }

                                // 1. Empty board slots
                                for (r in 0 until n) {
                                    for (c in 0 until n) {
                                        val tl = Offset(c * cs + 2f, r * cs + 2f)
                                        drawRoundRect(
                                            color = tokens.cellEmpty,
                                            topLeft = tl,
                                            size = Size(cs - 4f, cs - 4f),
                                            cornerRadius = CornerRadius(cs * 0.16f)
                                        )
                                        drawRoundRect(
                                            color = tokens.cellBorder.copy(alpha = 0.45f),
                                            topLeft = tl,
                                            size = Size(cs - 4f, cs - 4f),
                                            cornerRadius = CornerRadius(cs * 0.16f),
                                            style = Stroke(width = 1f)
                                        )
                                    }
                                }

                                // 2. Hint glow cells
                                if (hint != null && hintPiece != null) {
                                    hintPiece.cells.forEach { off ->
                                        val r = hint.second.row + off.row
                                        val c = hint.second.col + off.col
                                        if (r in 0 until n && c in 0 until n) {
                                            drawGlossyBlock(
                                                topLeft = Offset(c * cs, r * cs),
                                                blockSize = cs,
                                                color = hintPiece.color,
                                                alpha = 0.42f,
                                                isHint = true,
                                                pulsePhase = pulsePhase,
                                                colorBlindMode = cb
                                            )
                                        }
                                    }
                                }

                                // 3. Occupied cells
                                for (r in 0 until n) {
                                    for (c in 0 until n) {
                                        val cell = state.cells.getOrNull(r)?.getOrNull(c) ?: continue
                                        drawGlossyBlock(
                                            topLeft = Offset(c * cs, r * cs),
                                            blockSize = cs,
                                            color = cell.color,
                                            special = cell.special,
                                            iceLayers = cell.iceLayers,
                                            skin = skin,
                                            colorBlindMode = cb,
                                            pulsePhase = pulsePhase
                                        )
                                    }
                                }

                                // 4. Live drag preview ghost
                                if (draggingPiece != null && hoverGridCoord != null) {
                                    draggingPiece.cells.forEach { off ->
                                        val r = hoverGridCoord.row + off.row
                                        val c = hoverGridCoord.col + off.col
                                        if (r in 0 until n && c in 0 until n) {
                                            if (isHoverValid) {
                                                drawGlossyBlock(
                                                    topLeft = Offset(c * cs, r * cs),
                                                    blockSize = cs,
                                                    color = draggingPiece.color,
                                                    special = draggingPiece.special,
                                                    skin = skin,
                                                    colorBlindMode = cb,
                                                    alpha = 0.52f
                                                )
                                            } else {
                                                drawRoundRect(
                                                    color = NeonCoral.copy(alpha = 0.45f),
                                                    topLeft = Offset(c * cs + 3f, r * cs + 3f),
                                                    size = Size(cs - 6f, cs - 6f),
                                                    cornerRadius = CornerRadius(cs * 0.16f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Combo burst overlay pill
                    this@Column.AnimatedVisibility(
                        visible = state.lastComboBanner != null && state.combo >= 2,
                        enter = scaleIn() + fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF0B1430).copy(alpha = 0.88f),
                            modifier = Modifier
                                .border(2.dp, Brush.horizontalGradient(listOf(SolarYellow, HotOrange)), RoundedCornerShape(50))
                                .padding(horizontal = 2.dp)
                        ) {
                            Text(
                                text = state.lastComboBanner ?: "",
                                style = MaterialTheme.typography.titleLarge,
                                color = SolarYellow,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // 3-Piece Drag Tray (supports BOTH instant drag-and-drop AND tap-to-select + tap-board!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (0 until 3).forEach { idx ->
                        val piece = state.tray.getOrNull(idx)
                        val isHinted = state.hintPlacement?.first == idx
                        val isSelected = selectedTrayIndex == idx && piece != null
                        val canFitSomewhere = remember(piece, state.cells) {
                            if (piece == null) false
                            else BlockPuzzleEngine.hasAnyValidMove(state.cells, listOf(piece))
                        }
                        var slotOrigin by remember { mutableStateOf(Offset.Zero) }
                        val latestSlotOrigin by rememberUpdatedState(slotOrigin)
                        val borderColor = when {
                            isSelected -> ElectricCyan
                            isHinted -> SolarYellow
                            !canFitSomewhere && piece != null -> NeonCoral.copy(alpha = 0.55f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isSelected) ElectricCyan.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                                )
                                .border(
                                    width = if (isSelected || isHinted) 2.5.dp else 1.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .onGloballyPositioned { slotOrigin = it.boundsInRoot().topLeft }
                                .pointerInput(piece, state.isGameOver, state.isLevelWon, state.isPaused) {
                                    if (piece == null || state.isGameOver || state.isLevelWon || state.isPaused) return@pointerInput
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val startPos = down.position
                                        var currentPointerRoot = latestSlotOrigin + startPos
                                        var movedEnoughToDrag = false
                                        val dragThresholdPx = 10f

                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            currentPointerRoot = latestSlotOrigin + change.position

                                            if (!movedEnoughToDrag) {
                                                val dist = (change.position - startPos).getDistance()
                                                if (dist >= dragThresholdPx) {
                                                    movedEnoughToDrag = true
                                                    selectedTrayIndex = null
                                                    draggingIndex = idx
                                                    dragPointerInRoot = currentPointerRoot
                                                    latestOnPickup()
                                                }
                                            } else {
                                                dragPointerInRoot = currentPointerRoot
                                                change.consume()
                                            }

                                            if (!change.pressed) {
                                                if (movedEnoughToDrag) {
                                                    val bBounds = latestBoardBounds
                                                    val gSize = latestGridSize
                                                    val target = computeDropGridCoord(
                                                        piece = piece,
                                                        pointerInRoot = currentPointerRoot,
                                                        boardBoundsInRoot = bBounds,
                                                        gridSize = gSize
                                                    )
                                                    draggingIndex = null
                                                    if (target != null) {
                                                        val overBoard = currentPointerRoot.y <= bBounds.bottom + (bBounds.height * 0.25f) &&
                                                            currentPointerRoot.x in (bBounds.left - 80f)..(bBounds.right + 80f)
                                                        if (BlockPuzzleEngine.canPlace(latestCells, piece, target.row, target.col)) {
                                                            latestOnPlace(idx, target.row, target.col)
                                                        } else if (overBoard) {
                                                            latestOnPlace(idx, target.row, target.col)
                                                        }
                                                    }
                                                } else {
                                                    // Quick tap selects/toggles this piece so player can tap the board to place
                                                    selectedTrayIndex = if (selectedTrayIndex == idx) null else idx
                                                    latestOnPickup()
                                                }
                                                break
                                            }
                                        }
                                        if (draggingIndex == idx) {
                                            draggingIndex = null
                                        }
                                    }
                                }
                                .testTag("tray_piece_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != null && draggingIndex != idx) {
                                PieceMiniPreview(
                                    piece = piece,
                                    skin = skin,
                                    colorBlindMode = cb,
                                    pulsePhase = pulsePhase,
                                    alpha = if (canFitSomewhere) 1f else 0.42f
                                )
                            } else if (piece == null) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), CircleShape)
                                )
                            }
                        }
                    }
                }

                // Power-Up & Hint Action Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PowerUpChip(PowerUpType.UNDO, profile.powerUpInventory[PowerUpType.UNDO] ?: 0, Icons.AutoMirrored.Rounded.Undo, state.activePowerUp == PowerUpType.UNDO) { onPowerUp(PowerUpType.UNDO) }
                    PowerUpChip(PowerUpType.HAMMER, profile.powerUpInventory[PowerUpType.HAMMER] ?: 0, Icons.Rounded.Build, state.activePowerUp == PowerUpType.HAMMER) { onPowerUp(PowerUpType.HAMMER) }
                    PowerUpChip(PowerUpType.SHUFFLE, profile.powerUpInventory[PowerUpType.SHUFFLE] ?: 0, Icons.Rounded.Shuffle, false) { onPowerUp(PowerUpType.SHUFFLE) }
                    PowerUpChip(PowerUpType.REMOVE_PIECE, profile.powerUpInventory[PowerUpType.REMOVE_PIECE] ?: 0, Icons.Rounded.SwapHoriz, false) { onPowerUp(PowerUpType.REMOVE_PIECE) }
                    PowerUpChip(PowerUpType.ROW_CLEAR, profile.powerUpInventory[PowerUpType.ROW_CLEAR] ?: 0, Icons.Rounded.ViewStream, state.activePowerUp == PowerUpType.ROW_CLEAR) { onPowerUp(PowerUpType.ROW_CLEAR) }
                    PowerUpChip(PowerUpType.COL_CLEAR, profile.powerUpInventory[PowerUpType.COL_CLEAR] ?: 0, Icons.Rounded.ViewColumn, state.activePowerUp == PowerUpType.COL_CLEAR) { onPowerUp(PowerUpType.COL_CLEAR) }
                    PowerUpChip(PowerUpType.RESCUE, profile.powerUpInventory[PowerUpType.RESCUE] ?: 0, Icons.Rounded.AutoFixHigh, false) { onPowerUp(PowerUpType.RESCUE) }
                    if (settings.showHintsButton) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SolarYellow.copy(alpha = 0.2f),
                            modifier = Modifier
                                .height(48.dp)
                                .border(1.dp, SolarYellow.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                .clickable { onHint() }
                                .testTag("powerup_hint_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = "Hint", tint = SolarYellow, modifier = Modifier.size(18.dp))
                                Text("Hint", style = MaterialTheme.typography.labelSmall, color = SolarYellow)
                            }
                        }
                    }
                }

                // Anchored AdMob Banner Ad below the power-up dock
                BannerAdView(modifier = Modifier.testTag("game_banner_ad"))
            }

            // Floating Dragged Piece Rendered Above Everything (offset above finger using shared formula!)
            if (draggingPiece != null && cellPxOnBoard > 0f) {
                val liftOffsetY = pieceLiftOffsetPx(draggingPiece, cellPxOnBoard)
                val pwPx = draggingPiece.width * cellPxOnBoard
                val phPx = draggingPiece.height * cellPxOnBoard
                val localX = dragPointerInRoot.x - rootBoundsInRoot.left - pwPx / 2f
                val localY = dragPointerInRoot.y - rootBoundsInRoot.top - liftOffsetY - phPx / 2f
                val pwDp = with(density) { pwPx.toDp() }
                val phDp = with(density) { phPx.toDp() }
                Canvas(
                    modifier = Modifier
                        .offset { IntOffset(localX.roundToInt(), localY.roundToInt()) }
                        .size(pwDp, phDp)
                ) {
                    val hostIdx = draggingPiece.cells.size / 2
                    draggingPiece.cells.forEachIndexed { i, off ->
                        drawGlossyBlock(
                            topLeft = Offset(off.col * cellPxOnBoard, off.row * cellPxOnBoard),
                            blockSize = cellPxOnBoard,
                            color = draggingPiece.color,
                            special = if (i == hostIdx) draggingPiece.special else SpecialBlockType.NONE,
                            skin = skin,
                            colorBlindMode = cb,
                            alpha = 0.96f,
                            pulsePhase = pulsePhase
                        )
                    }
                }
            }

            // Screen Flash Effect
            if (state.flashAlpha > 0f && !reducedMotion) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = state.flashAlpha))
                )
            }

            // Particles & Floating Scores Overlay
            ParticleOverlay(particles = particles, floatingTexts = floatingTexts)

            // Pause Dialog
            if (state.isPaused) {
                Dialog(onDismissRequest = onTogglePause) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.border(1.5.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("PAUSED", style = MaterialTheme.typography.headlineMedium, color = ElectricCyan)
                            BlockyMascot(mood = MascotMood.IDLE, outfit = outfit, message = "Take a breather!", size = 76.dp)
                            Button(
                                onClick = onTogglePause,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Resume", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = onRestart,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Restart", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Quit to Menu", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Level Won Celebration Modal
            if (state.isLevelWon) {
                Dialog(onDismissRequest = {}) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF0C1635),
                        modifier = Modifier.border(2.dp, Brush.linearGradient(listOf(SolarYellow, ElectricCyan)), RoundedCornerShape(28.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("STAGE CLEAR!", style = MaterialTheme.typography.displaySmall, color = SolarYellow)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..3).forEach { idx ->
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx <= state.starsEarned) SolarYellow else Color(0xFF2B3A6A),
                                        modifier = Modifier.size(if (idx == 2) 48.dp else 38.dp)
                                    )
                                }
                            }
                            BlockyMascot(mood = MascotMood.LEVEL_UP, outfit = outfit, showSpeechBubble = false, size = 82.dp)
                            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                EndStat("Score", "${state.score}", ElectricCyan)
                                EndStat("Coins", "+${state.coinsEarnedThisRun}", SolarYellow)
                                EndStat("XP", "+${state.xpEarnedThisRun}", EmeraldPulse)
                            }
                            Button(
                                onClick = onWatchAdForCoins,
                                colors = ButtonDefaults.buttonColors(containerColor = SolarYellow, contentColor = ElectricNavyDeep),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("win_rewarded_coins_button")
                            ) {
                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (rewardedReady) "Watch Ad: +100 Bonus Coins" else "Bonus Ad (+100 Coins)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            if (state.mode == GameMode.ADVENTURE) {
                                Button(
                                    onClick = onNextAdventureLevel,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = ElectricNavyDeep),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("next_level_button")
                                ) {
                                    Text("Next Level", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { showShareDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Share")
                                }
                                Button(
                                    onClick = onBack,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2F60), contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Menu")
                                }
                            }
                        }
                    }
                }
            }

            // Game Over Modal
            if (state.isGameOver) {
                Dialog(onDismissRequest = {}) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF0C1635),
                        modifier = Modifier.border(2.dp, NeonCoral.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (state.mode == GameMode.TIME_ATTACK && state.timeRemainingSeconds == 0) "TIME'S UP!" else "NO MOVES LEFT",
                                style = MaterialTheme.typography.headlineMedium,
                                color = NeonCoral
                            )
                            BlockyMascot(mood = MascotMood.SAD, outfit = outfit, showSpeechBubble = false, size = 78.dp)
                            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                                EndStat("Score", "${state.score}", SolarYellow)
                                EndStat("Combo", "${state.maxComboThisRun}×", HotOrange)
                                EndStat("Lines", "${state.linesCleared}", ElectricCyan)
                            }
                            if (state.mode != GameMode.TIME_ATTACK) {
                                Button(
                                    onClick = onWatchAdForRescue,
                                    colors = ButtonDefaults.buttonColors(containerColor = SolarYellow, contentColor = ElectricNavyDeep),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("gameover_rewarded_rescue_button")
                                ) {
                                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (rewardedReady) "Watch Ad: Free Rescue" else "Free Rescue (Ad Loading)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Button(
                                    onClick = { onPowerUp(PowerUpType.RESCUE) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("rescue_move_button")
                                ) {
                                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Rescue Center (${profile.powerUpInventory[PowerUpType.RESCUE] ?: 0})", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Button(
                                onClick = onRestart,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = ElectricNavyDeep),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("gameover_retry_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Play Again", style = MaterialTheme.typography.labelLarge)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { showShareDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2F60), contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Share")
                                }
                                Button(
                                    onClick = onBack,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2F60), contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Menu")
                                }
                            }
                        }
                    }
                }
            }

            if (showShareDialog) {
                ShareResultCardDialog(
                    headline = if (state.isLevelWon) "Stage Cleared!" else "${state.mode.title} Result",
                    score = state.score,
                    combo = state.maxComboThisRun,
                    lines = state.linesCleared,
                    playerName = profile.name,
                    onShare = {
                        onShareScore(
                            if (state.isLevelWon) "Level Clear!" else state.mode.title,
                            state.score,
                            state.maxComboThisRun,
                            state.linesCleared
                        )
                    },
                    onDismiss = { showShareDialog = false }
                )
            }
        }
    }
}

private fun pieceLiftOffsetPx(piece: PieceShape, cellPxOnBoard: Float): Float =
    cellPxOnBoard * (piece.height * 0.5f + 1.15f)

private fun computeDropGridCoord(
    piece: PieceShape,
    pointerInRoot: Offset,
    boardBoundsInRoot: Rect,
    gridSize: Int
): GridCoord? {
    if (boardBoundsInRoot.width <= 0f || gridSize <= 0) return null
    val cellPx = boardBoundsInRoot.width / gridSize
    val liftY = pieceLiftOffsetPx(piece, cellPx)
    val pieceCenterX = pointerInRoot.x
    val pieceCenterY = pointerInRoot.y - liftY
    val topLeftX = pieceCenterX - (piece.width * cellPx) / 2f
    val topLeftY = pieceCenterY - (piece.height * cellPx) / 2f
    val rawCol = ((topLeftX - boardBoundsInRoot.left) / cellPx).roundToInt()
    val rawRow = ((topLeftY - boardBoundsInRoot.top) / cellPx).roundToInt()
    val maxRow = (gridSize - piece.height).coerceAtLeast(0)
    val maxCol = (gridSize - piece.width).coerceAtLeast(0)
    // Only snap when the piece center is within generous bounds around the board
    val margin = cellPx * 1.1f
    if (pieceCenterX < boardBoundsInRoot.left - margin ||
        pieceCenterX > boardBoundsInRoot.right + margin ||
        pieceCenterY < boardBoundsInRoot.top - margin ||
        pieceCenterY > boardBoundsInRoot.bottom + margin
    ) {
        return null
    }
    return GridCoord(rawRow.coerceIn(0, maxRow), rawCol.coerceIn(0, maxCol))
}

@Composable
private fun PieceMiniPreview(
    piece: PieceShape,
    skin: SkinStyle,
    colorBlindMode: Boolean,
    pulsePhase: Float,
    alpha: Float = 1f
) {
    Canvas(modifier = Modifier.size(82.dp)) {
        val maxDim = maxOf(piece.width, piece.height, 3).toFloat()
        val cs = (size.minDimension / maxDim) * 0.90f
        val offsetX = (size.width - piece.width * cs) / 2f
        val offsetY = (size.height - piece.height * cs) / 2f
        val hostIdx = piece.cells.size / 2
        piece.cells.forEachIndexed { idx, cell ->
            drawGlossyBlock(
                topLeft = Offset(offsetX + cell.col * cs, offsetY + cell.row * cs),
                blockSize = cs,
                color = piece.color,
                special = if (idx == hostIdx) piece.special else SpecialBlockType.NONE,
                skin = skin,
                colorBlindMode = colorBlindMode,
                alpha = alpha,
                pulsePhase = pulsePhase
            )
        }
    }
}

@Composable
private fun ObjectiveChip(obj: ObjectiveProgress) {
    val tint = if (obj.isComplete) EmeraldPulse else ElectricCyan
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.16f),
        modifier = Modifier.border(1.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (obj.isComplete) "✓ ${obj.type.label}" else "${obj.type.label} ${obj.current}/${obj.target}",
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}

@Composable
private fun PowerUpChip(
    type: PowerUpType,
    count: Int,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (active) SolarYellow else if (count > 0) ElectricCyan.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) SolarYellow.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = Modifier
            .height(48.dp)
            .border(1.2.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag("powerup_${type.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = type.title, tint = if (active) SolarYellow else ElectricCyan, modifier = Modifier.size(17.dp))
            Column {
                Text(type.shortTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = if (count > 0) "x$count" else "${type.costCoins}c",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (count > 0) EmeraldPulse else SolarYellow
                )
            }
        }
    }
}

@Composable
private fun EndStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FB0D9))
    }
}
