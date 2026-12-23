package com.example.engine

import com.example.data.BoardCell
import com.example.data.BlockColor
import com.example.data.GridCoord
import com.example.data.LevelDefinition
import com.example.data.ObjectiveProgress
import com.example.data.ObjectiveType
import com.example.data.PieceShape
import com.example.data.SpecialBlockType
import kotlin.random.Random

data class PlacementOutcome(
    val newCells: List<List<BoardCell?>>,
    val placedCoords: List<GridCoord>,
    val clearedCoords: Set<GridCoord>,
    val crackedIceCoords: Set<GridCoord>,
    val linesClearedCount: Int,
    val scoreGained: Int,
    val newCombo: Int,
    val newMultiplier: Int,
    val starsCollected: Int,
    val fruitsCollected: Int,
    val iceBroken: Int,
    val specialsTriggered: Int,
    val bonusCoins: Int,
    val bonusXp: Int,
    val isPerfectClear: Boolean,
    val mysteryMessage: String?,
    val rainbowTriggered: Boolean,
    val bombTriggered: Boolean
)

object BlockPuzzleEngine {

    fun emptyGrid(size: Int): List<List<BoardCell?>> =
        List(size) { List(size) { null } }

    fun buildLevelGrid(level: LevelDefinition): List<List<BoardCell?>> {
        val grid = MutableList(level.gridSize) { MutableList<BoardCell?>(level.gridSize) { null } }
        level.prefilled.forEach { (coord, cell) ->
            if (coord.row in 0 until level.gridSize && coord.col in 0 until level.gridSize) {
                grid[coord.row][coord.col] = cell
            }
        }
        return grid
    }

    fun canPlace(
        cells: List<List<BoardCell?>>,
        piece: PieceShape,
        topLeftRow: Int,
        topLeftCol: Int
    ): Boolean {
        val size = cells.size
        for (offset in piece.cells) {
            val r = topLeftRow + offset.row
            val c = topLeftCol + offset.col
            if (r !in 0 until size || c !in 0 until size) return false
            if (cells[r][c] != null) return false
        }
        return true
    }

    fun hasAnyValidMove(cells: List<List<BoardCell?>>, tray: List<PieceShape?>): Boolean {
        val size = cells.size
        for (piece in tray) {
            if (piece == null) continue
            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (canPlace(cells, piece, r, c)) return true
                }
            }
        }
        return false
    }

    /**
     * Finds the highest-value valid move for the optional Smart Hint helper.
     */
    fun findBestHint(cells: List<List<BoardCell?>>, tray: List<PieceShape?>): Pair<Int, GridCoord>? {
        val size = cells.size
        var bestScore = Int.MIN_VALUE
        var best: Pair<Int, GridCoord>? = null

        tray.forEachIndexed { trayIdx, piece ->
            if (piece == null) return@forEachIndexed
            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (!canPlace(cells, piece, r, c)) continue
                    val outcome = evaluatePlacement(
                        cells = cells,
                        piece = piece,
                        topLeftRow = r,
                        topLeftCol = c,
                        currentCombo = 0,
                        currentMultiplier = 1,
                        random = Random(42)
                    )
                    val heuristic = outcome.linesClearedCount * 200 +
                        outcome.clearedCoords.size * 15 +
                        outcome.starsCollected * 100 +
                        outcome.fruitsCollected * 100 +
                        outcome.iceBroken * 80 +
                        (if (piece.special != SpecialBlockType.NONE) 35 else 0) +
                        countAdjacentNeighbors(cells, piece, r, c) * 6
                    if (heuristic > bestScore) {
                        bestScore = heuristic
                        best = trayIdx to GridCoord(r, c)
                    }
                }
            }
        }
        return best
    }

    private fun countAdjacentNeighbors(
        cells: List<List<BoardCell?>>,
        piece: PieceShape,
        topLeftRow: Int,
        topLeftCol: Int
    ): Int {
        val size = cells.size
        var count = 0
        for (off in piece.cells) {
            val r = topLeftRow + off.row
            val c = topLeftCol + off.col
            if (r > 0 && cells[r - 1][c] != null) count++
            if (r < size - 1 && cells[r + 1][c] != null) count++
            if (c > 0 && cells[r][c - 1] != null) count++
            if (c < size - 1 && cells[r][c + 1] != null) count++
        }
        return count
    }

    fun evaluatePlacement(
        cells: List<List<BoardCell?>>,
        piece: PieceShape,
        topLeftRow: Int,
        topLeftCol: Int,
        currentCombo: Int,
        currentMultiplier: Int,
        random: Random = Random.Default
    ): PlacementOutcome {
        val size = cells.size
        val mutable = cells.map { it.toMutableList() }.toMutableList()
        val placedCoords = mutableListOf<GridCoord>()

        // Assign special only to the center-ish cell of the piece so visuals stay clean & balanced
        val specialHostIdx = piece.cells.size / 2
        piece.cells.forEachIndexed { idx, off ->
            val r = topLeftRow + off.row
            val c = topLeftCol + off.col
            val sp = if (idx == specialHostIdx) piece.special else SpecialBlockType.NONE
            mutable[r][c] = BoardCell(
                color = if (sp == SpecialBlockType.RAINBOW) BlockColor.RAINBOW else piece.color,
                special = sp,
                iceLayers = 0
            )
            placedCoords += GridCoord(r, c)
        }

        // Detect full rows & columns
        val fullRows = mutableListOf<Int>()
        val fullCols = mutableListOf<Int>()
        for (r in 0 until size) {
            if ((0 until size).all { c -> mutable[r][c] != null }) fullRows += r
        }
        for (c in 0 until size) {
            if ((0 until size).all { r -> mutable[r][c] != null }) fullCols += c
        }

        val toClear = mutableSetOf<GridCoord>()
        fullRows.forEach { r -> for (c in 0 until size) toClear += GridCoord(r, c) }
        fullCols.forEach { c -> for (r in 0 until size) toClear += GridCoord(r, c) }

        val linesCleared = fullRows.size + fullCols.size

        // Trigger instant-effect specials on placement if they are Rainbow/Bomb/Lightning
        var rainbowTriggered = false
        var bombTriggered = false
        var specialsTriggered = 0
        var starsCollected = 0
        var fruitsCollected = 0
        var bonusCoins = 0
        var bonusXp = 0
        var newMultiplier = currentMultiplier
        var mysteryMessage: String? = null

        val hostCoord = placedCoords.getOrNull(specialHostIdx)
        if (hostCoord != null && piece.special != SpecialBlockType.NONE) {
            when (piece.special) {
                SpecialBlockType.BOMB -> {
                    bombTriggered = true
                    specialsTriggered++
                    for (dr in -1..1) for (dc in -1..1) {
                        val nr = hostCoord.row + dr
                        val nc = hostCoord.col + dc
                        if (nr in 0 until size && nc in 0 until size && mutable[nr][nc] != null) {
                            toClear += GridCoord(nr, nc)
                        }
                    }
                }
                SpecialBlockType.RAINBOW -> {
                    rainbowTriggered = true
                    specialsTriggered++
                    val targetColor = findDominantColor(mutable)
                    if (targetColor != null) {
                        for (r in 0 until size) for (c in 0 until size) {
                            if (mutable[r][c]?.color == targetColor) {
                                toClear += GridCoord(r, c)
                            }
                        }
                    }
                    toClear += hostCoord
                }
                SpecialBlockType.LIGHTNING_ROW -> {
                    specialsTriggered++
                    for (c in 0 until size) {
                        if (mutable[hostCoord.row][c] != null) toClear += GridCoord(hostCoord.row, c)
                    }
                }
                SpecialBlockType.LIGHTNING_COL -> {
                    specialsTriggered++
                    for (r in 0 until size) {
                        if (mutable[r][hostCoord.col] != null) toClear += GridCoord(r, hostCoord.col)
                    }
                }
                else -> {}
            }
        }

        // Chain-react any specials caught inside toClear
        val processedSpecials = mutableSetOf<GridCoord>()
        val queue = ArrayDeque<GridCoord>()
        queue.addAll(toClear)
        while (queue.isNotEmpty()) {
            val coord = queue.removeFirst()
            if (!processedSpecials.add(coord)) continue
            val cell = mutable[coord.row][coord.col] ?: continue
            when (cell.special) {
                SpecialBlockType.BOMB -> {
                    if (coord != hostCoord) specialsTriggered++
                    bombTriggered = true
                    for (dr in -1..1) for (dc in -1..1) {
                        val nr = coord.row + dr
                        val nc = coord.col + dc
                        val ncCoord = GridCoord(nr, nc)
                        if (nr in 0 until size && nc in 0 until size && mutable[nr][nc] != null && toClear.add(ncCoord)) {
                            queue.addLast(ncCoord)
                        }
                    }
                }
                SpecialBlockType.LIGHTNING_ROW -> {
                    if (coord != hostCoord) specialsTriggered++
                    for (c in 0 until size) {
                        val ncCoord = GridCoord(coord.row, c)
                        if (mutable[coord.row][c] != null && toClear.add(ncCoord)) queue.addLast(ncCoord)
                    }
                }
                SpecialBlockType.LIGHTNING_COL -> {
                    if (coord != hostCoord) specialsTriggered++
                    for (r in 0 until size) {
                        val ncCoord = GridCoord(r, coord.col)
                        if (mutable[r][coord.col] != null && toClear.add(ncCoord)) queue.addLast(ncCoord)
                    }
                }
                SpecialBlockType.RAINBOW -> {
                    if (coord != hostCoord) specialsTriggered++
                    rainbowTriggered = true
                    val targetColor = findDominantColor(mutable)
                    if (targetColor != null) {
                        for (r in 0 until size) for (c in 0 until size) {
                            val ncCoord = GridCoord(r, c)
                            if (mutable[r][c]?.color == targetColor && toClear.add(ncCoord)) queue.addLast(ncCoord)
                        }
                    }
                }
                SpecialBlockType.STAR -> {
                    starsCollected++
                    bonusXp += 30
                    bonusCoins += 10
                }
                SpecialBlockType.FRUIT -> {
                    fruitsCollected++
                    bonusXp += 20
                    bonusCoins += 8
                }
                SpecialBlockType.MULTIPLIER -> {
                    specialsTriggered++
                    newMultiplier = (newMultiplier * 2).coerceAtMost(4)
                }
                SpecialBlockType.MYSTERY -> {
                    specialsTriggered++
                    when (random.nextInt(3)) {
                        0 -> {
                            bonusCoins += 35
                            mysteryMessage = "Mystery +35 Coins!"
                        }
                        1 -> {
                            bonusXp += 55
                            mysteryMessage = "Mystery +55 XP!"
                        }
                        else -> {
                            newMultiplier = (newMultiplier * 2).coerceAtMost(4)
                            mysteryMessage = "Mystery 2× Boost!"
                        }
                    }
                }
                else -> {}
            }
        }

        // Apply clears & crack frozen ice layers
        val crackedIce = mutableSetOf<GridCoord>()
        val actuallyCleared = mutableSetOf<GridCoord>()
        var iceBroken = 0
        for (coord in toClear) {
            val cell = mutable[coord.row][coord.col] ?: continue
            if (cell.iceLayers > 1) {
                mutable[coord.row][coord.col] = cell.copy(iceLayers = cell.iceLayers - 1)
                crackedIce += coord
            } else {
                if (cell.iceLayers == 1) iceBroken++
                mutable[coord.row][coord.col] = null
                actuallyCleared += coord
            }
        }

        // Check Perfect Clear (entire board empty after a clear!)
        val boardEmpty = actuallyCleared.isNotEmpty() && mutable.all { row -> row.all { it == null } }

        // Compute score & combo
        val placedPoints = piece.cells.size * 10
        val newCombo = if (linesCleared > 0 || actuallyCleared.size >= 5) currentCombo + 1 else 0
        val comboBonus = if (newCombo > 1) newCombo * 35 else 0
        val multiLineBonus = when {
            linesCleared >= 4 -> 320
            linesCleared == 3 -> 190
            linesCleared == 2 -> 100
            linesCleared == 1 -> 40
            else -> 0
        }
        val cellClearPoints = actuallyCleared.size * 15
        val perfectBonus = if (boardEmpty) 350 else 0

        val rawClearScore = cellClearPoints + multiLineBonus + comboBonus + perfectBonus
        val effectiveMultiplier = if (rawClearScore > 0) newMultiplier else 1
        val totalScore = placedPoints + (rawClearScore * effectiveMultiplier)

        // Reset multiplier after it boosts a scoring clear
        val nextMultiplier = if (rawClearScore > 0 && currentMultiplier > 1) 1 else newMultiplier
        val earnedCoins = bonusCoins + linesCleared * 5 + (if (boardEmpty) 40 else 0) + (if (newCombo >= 3) newCombo * 3 else 0)
        val earnedXp = bonusXp + piece.cells.size * 2 + linesCleared * 18 + (if (boardEmpty) 60 else 0)

        return PlacementOutcome(
            newCells = mutable.map { it.toList() },
            placedCoords = placedCoords,
            clearedCoords = actuallyCleared,
            crackedIceCoords = crackedIce,
            linesClearedCount = linesCleared,
            scoreGained = totalScore,
            newCombo = newCombo,
            newMultiplier = nextMultiplier,
            starsCollected = starsCollected,
            fruitsCollected = fruitsCollected,
            iceBroken = iceBroken,
            specialsTriggered = specialsTriggered,
            bonusCoins = earnedCoins,
            bonusXp = earnedXp,
            isPerfectClear = boardEmpty,
            mysteryMessage = mysteryMessage,
            rainbowTriggered = rainbowTriggered,
            bombTriggered = bombTriggered
        )
    }

    private fun findDominantColor(grid: List<List<BoardCell?>>): BlockColor? {
        val counts = mutableMapOf<BlockColor, Int>()
        grid.forEach { row ->
            row.forEach { cell ->
                if (cell != null && cell.color != BlockColor.RAINBOW && cell.color != BlockColor.FROZEN) {
                    counts[cell.color] = (counts[cell.color] ?: 0) + 1
                }
            }
        }
        return counts.maxByOrNull { it.value }?.key
    }

    fun applyHammer(cells: List<List<BoardCell?>>, target: GridCoord): List<List<BoardCell?>> {
        val copy = cells.map { it.toMutableList() }
        if (target.row in copy.indices && target.col in copy[0].indices) {
            copy[target.row][target.col] = null
        }
        return copy
    }

    fun applyRowClear(cells: List<List<BoardCell?>>, row: Int): Pair<List<List<BoardCell?>>, Set<GridCoord>> {
        val copy = cells.map { it.toMutableList() }
        val cleared = mutableSetOf<GridCoord>()
        if (row in copy.indices) {
            for (c in copy[row].indices) {
                if (copy[row][c] != null) {
                    cleared += GridCoord(row, c)
                    copy[row][c] = null
                }
            }
        }
        return copy to cleared
    }

    fun applyColClear(cells: List<List<BoardCell?>>, col: Int): Pair<List<List<BoardCell?>>, Set<GridCoord>> {
        val copy = cells.map { it.toMutableList() }
        val cleared = mutableSetOf<GridCoord>()
        if (copy.isNotEmpty() && col in copy[0].indices) {
            for (r in copy.indices) {
                if (copy[r][col] != null) {
                    cleared += GridCoord(r, col)
                    copy[r][col] = null
                }
            }
        }
        return copy to cleared
    }

    fun applyRescueCenter(cells: List<List<BoardCell?>>): Pair<List<List<BoardCell?>>, Set<GridCoord>> {
        val size = cells.size
        val copy = cells.map { it.toMutableList() }
        val cleared = mutableSetOf<GridCoord>()
        val start = (size - 4) / 2
        for (r in start until start + 4) {
            for (c in start until start + 4) {
                if (copy[r][c] != null) {
                    cleared += GridCoord(r, c)
                    copy[r][c] = null
                }
            }
        }
        return copy to cleared
    }

    fun updateObjectives(
        current: List<ObjectiveProgress>,
        newScore: Int,
        outcome: PlacementOutcome
    ): List<ObjectiveProgress> {
        return current.map { obj ->
            when (obj.type) {
                ObjectiveType.SCORE -> obj.copy(current = maxOf(obj.current, newScore))
                ObjectiveType.LINES -> obj.copy(current = obj.current + outcome.linesClearedCount)
                ObjectiveType.STARS -> obj.copy(current = obj.current + outcome.starsCollected)
                ObjectiveType.FRUITS -> obj.copy(current = obj.current + outcome.fruitsCollected)
                ObjectiveType.BREAK_ICE -> obj.copy(current = obj.current + outcome.iceBroken)
                ObjectiveType.SPECIALS -> obj.copy(current = obj.current + outcome.specialsTriggered)
            }
        }
    }

    fun computeStars(score: Int, thresholds: Triple<Int, Int, Int>): Int = when {
        score >= thresholds.third -> 3
        score >= thresholds.second -> 2
        else -> 1
    }
}
