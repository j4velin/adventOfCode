package aoc2026

import readInput

object Day01 {
    fun part1(input: List<String>): Long {
        return input.groupBy { it }.mapValues { it.value.size }.entries.sortedByDescending { it.value }.take(3)
            .map { it.key.toLong() }.reduce { acc, lng -> acc * lng }
    }

    fun part2(input: List<String>): Long {
        return input.groupBy { it }.mapValues { it.value.size }.entries.sortedBy { it.value }.take(3)
            .map { it.key.toLong() }.reduce { acc, lng -> acc * lng }
    }
}

fun main() {
    val testInput = readInput("Day01_test", 2026)
    check(Day01.part1(testInput) == 186276L)
    check(Day01.part2(testInput) == 193050L)

    val input = readInput("Day01", 2026)
    println(Day01.part1(input))
    println(Day01.part2(input))
}
