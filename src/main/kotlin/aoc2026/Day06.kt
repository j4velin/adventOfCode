package aoc2026

import readInput
import kotlin.math.sqrt

object Day06 {

    private typealias Id = Int

    private lateinit var grid: Array<IntArray>

    private var nextStart: Id? = null

    private lateinit var originalConnections: Map<Id, Set<Id>>

    private fun removeOutterRingAndBuildGrid(connections: MutableMap<Id, MutableSet<Id>>, ring: Int, elementsPerSide: Int) {
        val possibleStarts = connections.filter { it.value.size == 2 }
        var x = ring
        var y = ring

        val start = if (ring == 0) {
            possibleStarts.keys.first()
        } else {
            val left = originalConnections[grid[x - 1][y]]!!
            val top = originalConnections[grid[x][y - 1]]!!
            possibleStarts.filter {
                it.key in left && it.key in top
            }.keys.single()
        }

        var current: Id? = start
        val visited = mutableSetOf<Id>()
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

        originalConnections = HashMap(connections)

        val size = sqrt(connections.keys.size.toDouble()).toInt()
        grid = Array(size) { IntArray(size) }

        var ring = 0

        while (connections.size > 1) {
            removeOutterRingAndBuildGrid(connections, ring, size - 2 * ring)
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


    fun part2(): String {

        val size = grid.size

        val permutations = mutableMapOf<Pair<Id, Id>, Array<IntArray>>()
        val todo = ArrayDeque<Array<IntArray>>()
        todo.add(grid)
        while (todo.isNotEmpty()) {
            val current = todo.removeFirst()
            val key = Pair(current[1][2], current[3][4])
            if (permutations[key] == null) {
                permutations[key] = current
                todo.add(flipHorizontally(current))
                todo.add(flipVertically(current))
                todo.add(rotate(current))
            }
        }

        var finalGrid: Array<IntArray>? = null

        var offset = 0
        while (finalGrid == null) {
            val diff1to2inX = 47 - 29 + offset
            val diff1to2inY = 30 - 59 + offset
            val goodPermutations = permutations.values.filter {
                var point1: Pair<Int, Int>? = null
                var point2: Pair<Int, Int>? = null

                loop@ for (x in 0..<size) {
                    for (y in 0..<size) {
                        if (it[x][y] == 1) point1 = Pair(x, y)
                        if (it[x][y] == 2) point2 = Pair(x, y)
                        if (point1 != null && point2 != null) break@loop
                    }
                }

                point1!!.first - point2!!.first == diff1to2inX && point1.second - point2.second == diff1to2inY
            }

            if (goodPermutations.isNotEmpty()) {
                finalGrid = goodPermutations.first()
            } else {
                offset++
            }
        }

        var dx = 0
        var dy = 0

        loop@ for (x in 0..<size) {
            for (y in 0..<size) {
                if (finalGrid[x][y] == 1) {
                    dx = 47 - x
                    dy = 30 - y
                    break@loop
                }
            }
        }

        for (x in 0..<size) {
            for (y in 0..<size) {
                if (finalGrid[x][y] == 2026) {
                    return "${x + dx},${y + dy}"
                }
            }
        }

        error("2026 not found")
    }
}

fun main() {
    val testInput = readInput("Day06_test", 2026)
    check(Day06.part1(testInput) == 6)

    val input = readInput("Day06", 2026)
    println(Day06.part1(input))
    println(Day06.part2())
}
