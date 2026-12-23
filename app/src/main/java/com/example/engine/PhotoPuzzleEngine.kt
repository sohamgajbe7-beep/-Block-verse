package com.example.engine

import kotlin.random.Random

/**
 * Swap-tile Photo Puzzle engine supporting 3x3, 4x4, 5x5, and 6x6 grids.
 * Any permutation is solvable by swapping two tiles directly (great touch UX).
 */
object PhotoPuzzleEngine {
    fun createShuffledOrder(gridSize: Int, random: Random = Random.Default): List<Int> {
        val total = gridSize * gridSize
        val list = (0 until total).toMutableList()
        repeat(total * 3) {
            val a = random.nextInt(total)
            val b = random.nextInt(total)
            val tmp = list[a]
            list[a] = list[b]
            list[b] = tmp
        }
        // Guarantee it isn't already solved on start
        if (isSolved(list) && total >= 2) {
            val tmp = list[0]
            list[0] = list[1]
            list[1] = tmp
        }
        return list
    }

    fun swap(tiles: List<Int>, indexA: Int, indexB: Int): List<Int> {
        if (indexA == indexB || indexA !in tiles.indices || indexB !in tiles.indices) return tiles
        val copy = tiles.toMutableList()
        val tmp = copy[indexA]
        copy[indexA] = copy[indexB]
        copy[indexB] = tmp
        return copy
    }

    fun isSolved(tiles: List<Int>): Boolean =
        tiles.indices.all { tiles[it] == it }

    fun correctCount(tiles: List<Int>): Int =
        tiles.indices.count { tiles[it] == it }
}
