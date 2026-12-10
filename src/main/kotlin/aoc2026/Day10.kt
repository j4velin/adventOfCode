package aoc2026

import PointL
import dijkstra
import multiplyOfLong
import readInput
import separateBy
import to2dCharArray
import java.util.PriorityQueue
import kotlin.math.min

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

        private fun calculateMinPathLengthToShelters(start: PointL): Long {
            return dijkstra(
                start = start,
                neighbourCondition = { _, next -> grid[next.x.toInt()][next.y.toInt()] != '#' },

                // there is only one shelter in each "section" of a "region" (1 robot -> 1 shelter reachable)
                targetCondition = { it in shelters },
            ).first
        }

        fun minimumInstructionsForAllRobots(): Long {
            val robotsToShelter = mutableMapOf<PointL, Long>()
            robots.forEach { robot ->
                val distance = calculateMinPathLengthToShelters(robot)
                robotsToShelter[robot] = distance
            }
            return robotsToShelter.values.sum()
        }

        private val directions = setOf(PointL(1, 0), PointL(-1, 0), PointL(0, 1), PointL(0, -1))
        fun broadcast(): Long {

            val minDistanceToShelter = mutableMapOf<PointL, Long>()
            shelters.forEach { shelter ->
                minDistanceToShelter[shelter] = 0L
                dijkstra(
                    start = shelter,
                    neighbourCondition = { _, next -> grid[next.x.toInt()][next.y.toInt()] != '#' },
                    targetCondition = { false },
                    costFunction = { _, current, next ->
                        minDistanceToShelter[next] =
                            min(minDistanceToShelter.getOrDefault(next, Long.MAX_VALUE), current + 1)
                        current + 1
                    },
                )
            }

            val todo = PriorityQueue<Pair<Long, List<PointL>>>(compareBy { pair ->
                // lower bound: if there is a robot n steps away from shelter, we need at least n additional broadcasts
                pair.first + pair.second.maxOf { minDistanceToShelter[it]!! }
            })
            todo.add(0L to robots)

            val visited = mutableSetOf<List<PointL>>()
            while (todo.isNotEmpty()) {
                val current = todo.poll()
                if (!visited.add(current.second)) continue
                if (current.second.all { it in shelters }) return current.first

                directions.forEach { direction ->
                    val nextPositions = current.second.map { position ->
                        val newPosition = position + direction
                        if (grid[newPosition.x.toInt()][newPosition.y.toInt()] != '#') {
                            newPosition
                        } else {
                            position
                        }
                    }

                    if (nextPositions !in visited) {
                        todo.add(current.first + 1 to nextPositions)
                    }
                }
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
