package aoc2026

import readInput

object Day08 {

    private fun extendSeed(current: String, step: Int): String {
        return if (step == 0) {
            current
        } else {
            val append = current.drop(step - 1).take(step)
            current + append.reversed()
        }
    }

    private fun getPassword(input: List<String>): String {
        val seed = input.first().substringAfter(" ")
        val start = input[1].substringAfter(": ").toInt()
        val length = input.last().substringAfter(": ").toInt()
        var extendedSeed = seed
        var step = 0
        while (extendedSeed.length < start + length) {
            extendedSeed = extendSeed(extendedSeed, step)
            step++
        }
        return extendedSeed.drop(start - 1).take(length)
    }

    fun part1(input: List<String>): String {
        return getPassword(input)
    }

    fun part2(input: List<String>): String {
        return ""
    }
}

fun main() {
    val testInput = readInput("Day08_test", 2026)
    check(Day08.part1(testInput) == "dceacbed")
    check(Day08.part2(testInput) == "edebcaac")

    val input = readInput("Day08", 2026)
    println(Day08.part1(input))
    println(Day08.part2(input))
}
