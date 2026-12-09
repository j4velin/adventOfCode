package aoc2026

import PointL
import print
import readInput
import to2dCharArray

private fun Array<CharArray>.printTime(): Long {
    var totalPrintTime = 0L
    for (x in this.indices) {
        for (y in this.first().indices) {
            val positionFactor = (y + 1000 * x) + 1
            val currentCharPrintTime = when (this[x][y]) {
                '|' -> 2
                '-' -> 3
                'F' -> 5
                '7' -> 7
                'L' -> 11
                'J' -> 13
                else -> 0
            }
            totalPrintTime += currentCharPrintTime * positionFactor
        }
    }
    return totalPrintTime
}

object Day09 {

    private fun getPossibleCharacter(grid: Array<CharArray>, x: Int, y: Int): Char? {
        val top = if (y > 0) grid[x][y - 1] else '#'
        val bottom = if (y < grid.first().size - 1) grid[x][y + 1] else '#'
        val left = if (x > 0) grid[x - 1][y] else '#'
        val right = if (x < grid.size - 1) grid[x + 1][y] else '#'

        val comingFromLeft = left == 'L' || left == 'F' || left == '-'
        val comingFromRight = right == 'J' || right == '7' || right == '-'
        val comingFromTop = top == '7' || top == 'F' || top == '|'
        val comingFromBottom = bottom == 'L' || bottom == 'J' || bottom == '|'

        val leftBlocked = left == '#' || left == '7' || left == 'J' || left == '|'
        val rightBlocked = right == '#' || right == 'L' || right == 'F' || right == '|'
        val topBlocked = top == '#' || top == 'L' || top == 'J' || top == '-'
        val bottomBlocked = bottom == '#' || bottom == '7' || bottom == 'F' || bottom == '-'

        return when {
            topBlocked && bottomBlocked -> '-'
            leftBlocked && rightBlocked -> '|'
            topBlocked && leftBlocked -> 'F'
            topBlocked && rightBlocked -> '7'
            bottomBlocked && leftBlocked -> 'L'
            bottomBlocked && rightBlocked -> 'J'

            comingFromLeft && comingFromRight -> '-'
            comingFromTop && comingFromBottom -> '|'
            comingFromLeft && comingFromTop -> 'J'
            comingFromLeft && comingFromBottom -> '7'
            comingFromRight && comingFromTop -> 'L'
            comingFromRight && comingFromBottom -> 'F'

            else -> null
        }
    }

    private fun getPossibleCharacters(grid: Array<CharArray>, x: Int, y: Int): Set<Char> {
        val top = if (y > 0) grid[x][y - 1] else '#'
        val bottom = if (y < grid.first().size - 1) grid[x][y + 1] else '#'
        val left = if (x > 0) grid[x - 1][y] else '#'
        val right = if (x < grid.size - 1) grid[x + 1][y] else '#'

        val comingFromLeft = left == 'L' || left == 'F' || left == '-'
        val comingFromRight = right == 'J' || right == '7' || right == '-'
        val comingFromTop = top == '7' || top == 'F' || top == '|'
        val comingFromBottom = bottom == 'L' || bottom == 'J' || bottom == '|'

        val leftBlocked = left == '#' || left == '7' || left == 'J' || left == '|'
        val rightBlocked = right == '#' || right == 'L' || right == 'F' || right == '|'
        val topBlocked = top == '#' || top == 'L' || top == 'J' || top == '-'
        val bottomBlocked = bottom == '#' || bottom == '7' || bottom == 'F' || bottom == '-'

        return setOf('-', '|', 'F', '7', 'L', 'J').filter { char ->
            when (char) {
                '-' -> !rightBlocked && !leftBlocked && !comingFromTop && !comingFromBottom
                '|' -> !topBlocked && !bottomBlocked && !comingFromLeft && !comingFromRight
                'F' -> !bottomBlocked && !rightBlocked && !comingFromTop && !comingFromLeft
                '7' -> !leftBlocked && !bottomBlocked && !comingFromTop && !comingFromRight
                'L' -> !topBlocked && !rightBlocked && !comingFromLeft && !comingFromBottom
                'J' -> !topBlocked && !leftBlocked && !comingFromRight && !comingFromBottom
                else -> throw IllegalStateException("Unknown character: $char")
            }
        }.toSet()
    }


    fun part1(input: List<String>): Array<CharArray> {
        val grid = input.to2dCharArray()
        var changed = true
        val validGrid = Pair(PointL(0, 0), PointL(grid.size - 1, grid.first().size - 1))
        while (changed) {
            changed = false
            for (x in grid.indices) {
                for (y in grid.first().indices) {
                    if (grid[x][y] == '.') {
                        val neighbours = PointL(x, y).getNeighbours(validGrid = validGrid)
                        if (neighbours.size < 4 || !neighbours.all { grid[it.x.toInt()][it.y.toInt()] == '.' }) {
                            val possibleCharacter = getPossibleCharacter(grid, x, y)
                            if (possibleCharacter != null) {
                                grid[x][y] = possibleCharacter
                                changed = true
                            }
                        }
                    }
                }
            }
        }
        return grid
    }

    private fun checkForLoop(grid: Array<CharArray>, start: PointL): Int? {

        val x = start.x.toInt()
        val y = start.y.toInt()
        val top = if (y > 0) grid[x][y - 1] else '#'
        val bottom = if (y < grid.first().size - 1) grid[x][y + 1] else '#'
        val left = if (x > 0) grid[x - 1][y] else '#'
        val right = if (x < grid.size - 1) grid[x + 1][y] else '#'
        when (grid[x][y]) {
            '-' -> if (left == '.' || right == '.') return null
            '|' -> if (top == '.' || bottom == '.') return null
            'F' -> if (bottom == '.' || right == '.') return null
            '7' -> if (bottom == '.' || left == '.') return null
            'L' -> if (top == '.' || right == '.') return null
            'J' -> if (top == '.' || left == '.') return null
            else -> throw IllegalStateException("Unknown character: ${grid[x][y]}")
        }

        var current = start
        val visited = mutableSetOf<PointL>()
        do {
            visited.add(current)
            val currentChar = grid[current.x.toInt()][current.y.toInt()]

            val top = current.move(0, -1)
            val bottom = current.move(0, 1)
            val left = current.move(-1, 0)
            val right = current.move(1, 0)

            val next = when (currentChar) {
                '-' -> if (left in visited) right else left
                '|' -> if (top in visited) bottom else top
                'F' -> if (right in visited) bottom else right
                '7' -> if (left in visited) bottom else left
                'L' -> if (right in visited) top else right
                'J' -> if (left in visited) top else left
                '.' -> {
                    return null
                }

                else -> throw IllegalStateException("Unknown character: ${grid[current.x.toInt()][current.y.toInt()]}")
            }
            current = next
        } while (current !in visited)

        return visited.size
    }

    private fun part2Rec(grid: Array<CharArray>, maxLoopSize: Int): Array<CharArray>? {
        val nextCells = mutableMapOf<Int, Set<PointL>>()
        for (x in grid.indices) {
            for (y in grid.first().indices) {
                if (grid[x][y] == '.') {
                    val possibleCharacters = getPossibleCharacters(grid, x, y)
                    nextCells[possibleCharacters.size] =
                        nextCells.getOrDefault(possibleCharacters.size, emptySet()) + PointL(x, y)
                }
            }
        }

        val next = nextCells.entries.sortedBy { it.key }.flatMap { it.value }
        for (p in next) {
            val x = p.x.toInt()
            val y = p.y.toInt()
            val singleCharacter = getPossibleCharacter(grid, x, y)
            if (singleCharacter != null) {
                val newGrid = Array(grid.size) { grid[it].copyOf() }
                newGrid[x][y] = singleCharacter
                val loop = checkForLoop(newGrid, p)
                if (loop != null && loop < maxLoopSize) {
                    return null
                } else {
                    grid[x][y] = singleCharacter
                }
            } else {
                val possibleCharacters = getPossibleCharacters(grid, x, y)
                if (possibleCharacters.isEmpty()) return null
                val possibleSolution = possibleCharacters.firstNotNullOfOrNull { char ->
                    val newGrid = Array(grid.size) { grid[it].copyOf() }
                    newGrid[x][y] = char
                    val loop = checkForLoop(newGrid, p)
                    if (loop != null && loop < maxLoopSize) {
                        null
                    } else {
                        part2Rec(newGrid, maxLoopSize)
                    }
                }
                if (possibleSolution != null) {
                    grid[x][y] = possibleSolution[x][y]
                }
            }
        }

        return grid
    }

    fun part2(grid: Array<CharArray>): Array<CharArray> {
        var blocked = 0
        for (x in grid.indices) {
            for (y in grid.first().indices) {
                if (grid[x][y] == '#') blocked++
            }
        }
        val maxLoopSize = grid.size * grid.first().size - blocked
        val re = part2Rec(grid, maxLoopSize) ?: throw IllegalStateException("No solution found")
        re.print()
        return re
    }
}

fun main() {
    val testInput = readInput("Day09_test", 2026)
    val example = Day09.part1(testInput)
    check(example.printTime() == 290521L)
    //check(Day09.part2(example).printTime() == 662985L)

    val input = readInput("Day09", 2026)
    val actual = Day09.part1(input)
    println(actual.printTime())
    //println(Day09.part2(actual).printTime())
}
