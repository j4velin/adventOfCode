package aoc2026

import print
import readInput
import kotlin.math.sqrt
import kotlin.random.Random

object Day06 {

    private typealias Id = Int

    private lateinit var grid: Array<IntArray>

    private var nextStart: Id? = null

    private fun removeOutterRing(connections: MutableMap<Id, MutableSet<Id>>, ring: Int, elementsPerSide: Int) {
        val start = connections.filter { it.value.size == 2 }.keys.first()
        var current: Id? = start
        val visited = mutableSetOf<Id>()
        var x = ring
        var y = ring
        while (current != null) {
            visited.add(current)
            grid[x][y] = current
            if (visited.size < elementsPerSide) {
                x++
            } else if (visited.size < 2 * elementsPerSide - 1) {
                y++
            } else if (visited.size < 3 * elementsPerSide - 2) {
                x--
            } else {
                y--
            }

            val next = connections[current]!!
                .filter { it !in visited }
                .firstOrNull { connections[it]!!.size <= 3 }
            current = next
        }

        val possibleNextStarts =
            connections[start]!!.map { neighbour -> connections[neighbour]!!.filter { it != start } }

        nextStart = possibleNextStarts.flatten().first { start -> possibleNextStarts.all { start in it } }

        visited.forEach { idToRemove ->
            connections[idToRemove]!!.forEach { connectedId -> connections[connectedId]!!.remove(idToRemove) }
            connections.remove(idToRemove)
        }
    }

    fun part1(input: List<String>): Int {
        val connections: MutableMap<Id, MutableSet<Id>> = mutableMapOf()
        input.forEach { line ->
            val split = line.split("-")
            val first = split.first().toInt()
            val seconds = split.last().split(",").map { it.toInt() }

            connections[first] = (connections.getOrDefault(first, setOf()) + seconds).toMutableSet()

            seconds.forEach { second ->
                connections[second] = (connections.getOrDefault(second, setOf()) + first).toMutableSet()
            }
        }

        val size = sqrt(connections.keys.size.toDouble()).toInt()
        grid = Array(size) { IntArray(size) }

        var ring = 0

        while (connections.size > 1) {
            removeOutterRing(connections, ring, size - 2 * ring)
            ring++
        }


        return connections.keys.first()
    }

    private fun flipHorizontally(inputGrid: Array<IntArray>): Array<IntArray> {
        val size = inputGrid.size
        val newGrid = Array(size) { IntArray(size) }
        for (x in 0..<size) {
            for (y in 0..<size) {
                val newX = size - x - 1
                newGrid[newX][y] = inputGrid[x][y]
            }
        }
        return newGrid
    }

    private fun flipVertically(inputGrid: Array<IntArray>): Array<IntArray> {
        val size = inputGrid.size
        val newGrid = Array(size) { IntArray(size) }
        for (x in 0..<size) {
            for (y in 0..<size) {
                val newY = size - y - 1
                newGrid[x][newY] = inputGrid[x][y]
            }
        }
        return newGrid
    }

    private fun rotate(inputGrid: Array<IntArray>): Array<IntArray> {
        val size = inputGrid.size
        val newGrid = Array(size) { IntArray(size) }
        for (x in 0..<size) {
            for (y in 0..<size) {
                val newX = size - y - 1
                val newY = x
                newGrid[newX][newY] = inputGrid[x][y]
            }
        }
        return newGrid
    }

    private fun testGrid(inputGrid: Array<IntArray>): Boolean {
        return inputGrid[47][30] == 1 && inputGrid[29][59] == 2 && inputGrid[56][35] == 3
    }

    private fun flipAndRotate(inputGrid: Array<IntArray>): Array<IntArray> {
        var current = inputGrid
        while (!testGrid(current)) {
            when (Random.nextInt(3)) {
                0 -> current = flipHorizontally(current)
                1 -> current = flipVertically(current)
                2 -> current = rotate(inputGrid)
            }
        }
        return current
    }

    fun part2(): String {

        val size = grid.size

        println("grid size: $size")

        val finalGrid = flipAndRotate(grid)

        for (x in 0..<size) {
            for (y in 0..<size) {
                if (finalGrid[x][y] == 2026) return "$x,$y"
            }
        }

        throw IllegalArgumentException("2026 not found")
    }
}

fun main() {
    val testInput = readInput("Day06_test", 2026)
    check(Day06.part1(testInput) == 6)
    //check(Day06.part2(testInput) == 0)

    val input = readInput("Day06", 2026)
    println(Day06.part1(input))
    println(Day06.part2())
}
