package aoc2026

import readInput

object Day04 {

    private val colors = listOf('r', 'o', 'y', 'g', 'b', 'v')

    private fun findShortestPatternLength(input: String): Int {
        return colors.mapNotNull {
            findPatternRec(input.replace("?", ".").toRegex(), it.toString())
        }.minByOrNull { it.length }?.length ?: throw IllegalArgumentException("No pattern found for input: $input")
    }

    private fun findPatternRec(input: Regex, pattern: String): String? {
        val expandedPattern = pattern.repeat(input.pattern.length / pattern.length + 1).take(input.pattern.length)
        return if (input.matches(expandedPattern)) {
            pattern
        } else if (input.pattern.take(pattern.length).toRegex().matches(pattern)) {
            colors.map { pattern + it }.mapNotNull { findPatternRec(input, it) }.minByOrNull { it.length }
        } else {
            null
        }
    }

    private fun testPattern(length: Int, input: String): Boolean {
        val pattern = input.take(length).toCharArray()

        val unknowns = pattern.indices.filter { input[it] == '?' }
        for (unknown in unknowns) {
            for (i in input.indices) {
                val index = unknown + i * pattern.size
                if (input.length <= index) {
                    break
                }
                if (input[index] != '?') {
                    pattern[unknown] = input[index]
                    break
                }
            }
        }

        return if (input.indices.all { i -> pattern[i % length] == input[i] || input[i] == '?' }) {
            println("pattern matches input: ${pattern.joinToString("")}, ${pattern.size}")
            true
        } else {
            false
        }

    }

    fun part1(input: List<String>): Int {
        return input.sumOf { barcode -> findShortestPatternLength(barcode) }
    }

    fun part2(input: List<String>): Int {
        val barcode = input.joinToString("")

        var currentLenght = 1
        while (!testPattern(currentLenght, barcode)) {
            currentLenght++
        }

        return currentLenght
    }
}

fun main() {
    val testInput1 = readInput("Day04_test", 2026)
    check(Day04.part1(testInput1) == 16)
    val testInput2 = readInput("Day04_test2", 2026)
    check(Day04.part2(testInput2) == 16)

    val input = readInput("Day04", 2026)
    println(Day04.part1(input))
    println(Day04.part2(input))
}
