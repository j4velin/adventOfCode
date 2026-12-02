package aoc2026

import readInput
import kotlin.sequences.indexOf

object Day02 {
    fun part1(waypoints: Sequence<Char>, program: String): Int {
        var currentPosition = 0
        program.forEach { nextWaypoint ->
            currentPosition += waypoints.drop(currentPosition + 1).indexOf(nextWaypoint) + 1
        }
        return currentPosition
    }

    fun part2(waypoints: Sequence<Char>, program: String): Int {
        var currentPosition = 0
        val remainingInstructions = program.groupBy { it }.mapValues { it.value.size }.toMutableMap()
        while (remainingInstructions.isNotEmpty()) {
            val bestInstructions = listOf('r', 'o', 'y', 'g', 'b', 'v').sortedByDescending {
                waypoints.drop(currentPosition + 1).indexOf(it)
            }
            val bestInstruction = bestInstructions.first { remainingInstructions.contains(it) }
            if (remainingInstructions[bestInstruction] == 1) {
                remainingInstructions.remove(bestInstruction)
            } else {
                remainingInstructions[bestInstruction] = remainingInstructions[bestInstruction]!! - 1
            }
            currentPosition += waypoints.drop(currentPosition + 1).indexOf(bestInstruction) + 1
        }
        return currentPosition
    }
}

fun main() {
    val waypoints = sequence {
        while (true) {
            "roygbvroygbvroygbvroygbvroygbvroygbvroygbvroygbv".forEach { yield(it) }
        }
    }
    check(Day02.part1(waypoints, "obbvb") == 16)
    check(Day02.part1(waypoints, "roygbv") == 11)
    check(Day02.part1(waypoints, "vbgyor") == 30)
    check(Day02.part1(waypoints, "vvvvvv") == 35)
    check(Day02.part2(waypoints, "rybryb") == 32)
    check(Day02.part2(waypoints, "vrvbvg") == 33)
    check(Day02.part2(waypoints, "groovyyoyo") == 55)
    check(Day02.part2(waypoints, "roygbvroygbvroygbv") == 103)

    val input = readInput("Day02", 2026).first()
    println(Day02.part1(waypoints, input))
    println(Day02.part2(waypoints, input))
}
