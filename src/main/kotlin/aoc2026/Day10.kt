package aoc2026

import PointL
import dijkstra
import multiplyOfLong
import readInput
import separateBy
import to2dCharArray

object Day10 {

    private class Region(val grid: Array<CharArray>) {
        val robots = mutableListOf<PointL>()
        val shelters = mutableSetOf<PointL>()

        init {
            for (x in grid.indices) {
                for (y in grid[0].indices) {
                    if (grid[x][y] == '@') {
                        robots.add(PointL(x, y))
                    } else if (grid[x][y] == 'S') {
                        shelters.add(PointL(x, y))
                    }
                }
            }
        }

        private fun calculateMinPathLengthToAllShelters(robot: PointL): Map<PointL, Int> {
            val result = mutableMapOf<PointL, Int>()
            dijkstra(
                start = robot,
                neighbourCondition = { _, next -> grid[next.x.toInt()][next.y.toInt()] != '#' },
                targetCondition = { false },
                costFunction = { _, currentCost, next ->
                    if (next in shelters) {
                        result[next] = minOf(currentCost.toInt() + 1, result.getOrDefault(next, Int.MAX_VALUE))
                    }
                    currentCost + 1L
                }
            )
            return result
        }

        fun minimumInstructionsForAllRobots(): Long {
            val remainingShelters = shelters.toMutableSet()
            val robotsToShelter = mutableMapOf<PointL, Pair<PointL, Int>>()
            robots.forEach { robot ->
                val shelters = calculateMinPathLengthToAllShelters(robot)
                if (shelters.size == 1) {
                    remainingShelters.remove(shelters.keys.first())
                    robotsToShelter[robot] = Pair(shelters.keys.first(), shelters.values.first())
                } else if (shelters.size > 1) {
                    // would make it harder but seems to not be the case in the input
                    error("Multiple shelters reachable for $robot: ${shelters.entries}")
                } else {
                    error("No shelters reachable for $robot")
                }
            }
            return robotsToShelter.values.sumOf { it.second }.toLong()
        }

        private val directions = setOf(PointL(1, 0), PointL(-1, 0), PointL(0, 1), PointL(0, -1))
        fun broadcast(): Long {

            var instructionCount = 0L
            var todo = mutableSetOf(robots.toList())
            val visited = mutableSetOf(robots.toList())

            while (todo.isNotEmpty()) {
                instructionCount++
                val nextTodo = mutableSetOf<List<PointL>>()
                directions.forEach { direction ->
                    val nextPositions = todo.map { positions ->
                        positions.map {
                            val newPosition = it + direction
                            if (grid[newPosition.x.toInt()][newPosition.y.toInt()] != '#') {
                                newPosition
                            } else {
                                it
                            }
                        }
                    }
                    nextPositions.forEach { nextPosition ->
                        if (visited.add(nextPosition)) {
                            if (nextPosition.all { it in shelters }) return instructionCount
                            nextTodo.add(nextPosition)
                        }
                    }
                }
                todo = nextTodo
            }
            error("no solution found")
        }
    }

    fun part1(input: List<String>): Long {
        val regions = input.separateBy { it.isEmpty() }.map { it.to2dCharArray() }.map { Region(it) }

        return regions.multiplyOfLong { it.minimumInstructionsForAllRobots() }
    }

    fun part2(input: List<String>): Long {
        val regions = input.separateBy { it.isEmpty() }.map { it.to2dCharArray() }.map { Region(it) }

        return regions.multiplyOfLong { it.broadcast() }
    }
}

fun main() {
    val testInput = readInput("Day10_test", 2026)
    check(Day10.part1(testInput) == 48384L)
    check(Day10.part2(testInput) == 21L * 16L * 34L)

    val input = readInput("Day10", 2026)
    println(Day10.part1(input))
    println(Day10.part2(input))
}
