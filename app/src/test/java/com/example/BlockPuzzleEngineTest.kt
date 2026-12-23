package com.example

import com.example.data.BlockColor
import com.example.data.BoardCell
import com.example.data.GridCoord
import com.example.data.LevelCatalog
import com.example.data.PieceShape
import com.example.data.SpecialBlockType
import com.example.engine.BlockPuzzleEngine
import com.example.engine.PhotoPuzzleEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockPuzzleEngineTest {

    @Test
    fun simultaneousRowAndColumnClear() {
        val grid = MutableList(8) { MutableList<BoardCell?>(8) { null } }
        for (i in 0 until 8) {
            if (i != 3) {
                grid[3][i] = BoardCell(BlockColor.CYAN)
                grid[i][3] = BoardCell(BlockColor.ORANGE)
            }
        }
        val dot = PieceShape("d", "Dot", listOf(GridCoord(0, 0)), BlockColor.YELLOW)
        assertTrue(BlockPuzzleEngine.canPlace(grid, dot, 3, 3))
        val out = BlockPuzzleEngine.evaluatePlacement(grid, dot, 3, 3, 0, 1)
        assertEquals(2, out.linesClearedCount)
        assertTrue(out.isPerfectClear)
        assertEquals(1, out.newCombo)
        assertTrue(out.scoreGained > 500)
    }

    @Test
    fun invalidPlacementRejected() {
        val grid = BlockPuzzleEngine.emptyGrid(8).map { it.toMutableList() }
        grid[0][0] = BoardCell(BlockColor.RED)
        val dot = PieceShape("d", "Dot", listOf(GridCoord(0, 0)), BlockColor.CYAN)
        assertFalse(BlockPuzzleEngine.canPlace(grid, dot, 0, 0))
        assertFalse(BlockPuzzleEngine.canPlace(grid, dot, 8, 0))
        assertFalse(BlockPuzzleEngine.canPlace(grid, dot, -1, 0))
    }

    @Test
    fun gameOverDetectedWhenFull() {
        val fullGrid = List(8) { List(8) { BoardCell(BlockColor.GREEN) } }
        val dot = PieceShape("d", "Dot", listOf(GridCoord(0, 0)), BlockColor.CYAN)
        assertFalse(BlockPuzzleEngine.hasAnyValidMove(fullGrid, listOf(dot)))
    }

    @Test
    fun bombClears3x3Area() {
        val grid = BlockPuzzleEngine.emptyGrid(8).map { it.toMutableList() }
        grid[3][3] = BoardCell(BlockColor.CYAN)
        grid[3][5] = BoardCell(BlockColor.ORANGE)
        grid[4][4] = BoardCell(BlockColor.PURPLE)
        val bomb = PieceShape("b", "Bomb", listOf(GridCoord(0, 0)), BlockColor.RED, SpecialBlockType.BOMB)
        val out = BlockPuzzleEngine.evaluatePlacement(grid, bomb, 3, 4, 0, 1)
        assertTrue(out.bombTriggered)
        assertEquals(4, out.clearedCoords.size)
    }

    @Test
    fun handcraftedAndProceduralLevelsVerified() {
        assertTrue(LevelCatalog.getLevel(1).isHandcrafted)
        assertTrue(LevelCatalog.getLevel(20).isHandcrafted)
        assertFalse(LevelCatalog.getLevel(21).isHandcrafted)
        assertEquals(1200, LevelCatalog.getLevel(1200).levelNumber)
    }

    @Test
    fun photoPuzzleSwapAndSolve() {
        val shuffled = PhotoPuzzleEngine.createShuffledOrder(3)
        assertFalse(PhotoPuzzleEngine.isSolved(shuffled))
        val solved = (0 until 9).toList()
        assertTrue(PhotoPuzzleEngine.isSolved(solved))
        val swapped = PhotoPuzzleEngine.swap(solved, 0, 1)
        assertFalse(PhotoPuzzleEngine.isSolved(swapped))
        assertTrue(PhotoPuzzleEngine.isSolved(PhotoPuzzleEngine.swap(swapped, 0, 1)))
    }

    @Test
    fun trayFairnessLimitsGiantPieces() {
        val largeIds = setOf("h5", "v5", "rect23h", "rect23v", "sq3", "big_l", "big_7", "plus", "u_shape")
        repeat(100) { seed ->
            val tray = com.example.data.PieceLibrary.generateTray(kotlin.random.Random(seed))
            assertEquals(3, tray.size)
            val largeCount = tray.count { piece ->
                largeIds.any { piece.id.startsWith("${it}_") }
            }
            assertTrue("Expected at most 1 giant piece per tray, got $largeCount", largeCount <= 1)
        }
    }
}
