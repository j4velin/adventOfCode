package aoc2026

import readInput
import to2dCharArray
import PointL

object Day03 {
    fun part1(input: List<String>): Int {
        val map = input.to2dCharArray()
        var rectanglesFound = 0
        for (x in map.indices) {
            for (y in map.first().indices) {
                if (map[x][y] == '#') {
                    for (dx in 1..<(map.size - x)) {
                        if (y + dx < map.first().size
                            && map[x + dx][y] == '#'
                            && map[x + dx][y + dx] == '#'
                            && map[x][y + dx] == '#'
                        ) {
                            rectanglesFound++
                        }
                    }
                }
            }
        }
        return rectanglesFound
    }

    fun part2(input: List<String>): Int {
        val map = input.to2dCharArray()
        val grid = PointL(0, 0) to PointL(map.size - 1, map.first().size - 1)
        val rectanglesFound = mutableSetOf<Set<PointL>>()
        for (x in map.indices) {
            for (y in map.first().indices) {
                if (map[x][y] == '#') {
                    for (dx in 0..<(map.size - x)) {
                        for (dy in 0..<(map.first().size - y)) {
                            val possibleRectangle = setOf(
                                PointL(x, y),
                                PointL(x + dx, y + dy),
                                PointL(x + dx - dy, y + dy + dx),
                                PointL(x - dy, y + dx)
                            )
                            if (dx + dy > 0
                                && possibleRectangle.all { it isWithin grid }
                                && possibleRectangle.all { map[it.x.toInt()][it.y.toInt()] == '#' }
                            ) {
                                rectanglesFound.add(possibleRectangle)
                            }
                        }
                    }
                }
            }
        }
        return rectanglesFound.size
    }
}

fun main() {
    val testInput = readInput("Day03_test", 2026)
    check(Day03.part1(testInput) == 5)
    check(Day03.part2(testInput) == 6)

    val input = readInput("Day03", 2026)
    println(Day03.part1(input))
    println(Day03.part2(input))
}
