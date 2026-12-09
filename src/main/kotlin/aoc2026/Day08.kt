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

    private fun part2Rec(indexToSearch: Long, seed: String): Char {
        if (indexToSearch < seed.length) {
            return seed[indexToSearch.toInt()]
        }
        var stringLength = seed.length.toLong()
        var steps = 0L
        while (stringLength <= indexToSearch) {
            steps++
            stringLength += steps
        }

        // in step n, we added n characters
        val sizeWithoutLastStep = stringLength - steps
        val indexWithinLastStep = indexToSearch - sizeWithoutLastStep

        // within those n-1 characters, we need the once as index 'size (=n-1) - indexWithinLastStep'
        val indexWithinTheCopyOfThePreviousStep = (steps - 1) - indexWithinLastStep
        val absolutePreviousIndex = indexWithinTheCopyOfThePreviousStep + (steps - 1)

        return part2Rec(absolutePreviousIndex, seed)
    }

    fun part2(input: List<String>): String {
        val seed = input.first().substringAfter(" ")
        val start = input[1].substringAfter(": ").toLong() + 100000000000000L
        val length = input.last().substringAfter(": ").toInt()

        var password = ""
        repeat(length) { i ->
            password += part2Rec(start + i - 1, seed)
        }

        return password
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
