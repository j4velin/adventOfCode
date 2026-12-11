package aoc2026

import readInput
import kotlin.math.max
import kotlin.math.min

object Day11 {
    private data class Computer(private val commands: List<String>) {

        fun execute(init: Long): Long {
            var accumulator = init
            for (command in commands) {
                val right = command.substringAfter(" = ")
                if ("if" in right) {
                    val condition = right.substringAfter("if acc ")
                    val threshold = condition.substringAfterLast(" ").toLong()
                    if (condition.startsWith(">")) {
                        if (accumulator <= threshold) continue
                    } else {
                        if (accumulator >= threshold) continue
                    }
                }
                if (right.startsWith("acc")) {
                    accumulator += right.drop("acc + ".length).takeWhile { it != ' ' }.toLong()
                } else {
                    accumulator = right.takeWhile { it != ' ' }.toLong() - accumulator
                }
            }
            return accumulator
        }

        private fun merge(ranges: Set<LongRange>): Set<LongRange> {
            var result = ranges.sortedBy { it.first }

            do {
                val previousSize = result.size
                result = result.windowed(size = 2, step = 2, partialWindows = true).flatMap {
                    val first = it.first()
                    val second = it.last()
                    if (first.last + 1 >= second.first) {
                        listOf(LongRange(first.first, max(first.last, second.last)))
                    } else {
                        it
                    }
                }
            } while (result.size != previousSize)

            return result.toSet()
        }

        fun executeBackwards(ranges: Set<LongRange>, index: Int): Long {
            if (index == -1) return ranges.sumOf { it.last - it.first + 1 }

            val nextRanges = mutableSetOf<LongRange>()

            for (target in ranges) {
                val command = commands[index]
                val right = command.substringAfter(" = ")

                val previous = if (right.startsWith("acc")) {
                    val number = right.drop("acc + ".length).takeWhile { it != ' ' }.toLong()
                    // target = previous + number --> previous = target - number
                    LongRange(target.first - number, target.last - number)
                } else {
                    val number = right.takeWhile { it != ' ' }.toLong()
                    // target = number - previous --> previous = number - target (mirrored)
                    // example: [-5..10] = 5 + previous --> previous = 5 - [-5..10] = [10..-5] --> [-5..10] = [5-10..5-(-5)] = [5-target.last..5-target.first]
                    LongRange(number - target.last, number - target.first)
                }

                if ("if" in right) {
                    val condition = right.substringAfter("if acc ")
                    val threshold = condition.substringAfterLast(" ").toLong()
                    val validRangeForThisCommand = if (condition.startsWith(">")) {
                        (threshold + 1)..Long.MAX_VALUE
                    } else {
                        Long.MIN_VALUE..<threshold
                    }

                    val unionRange = LongRange(
                        max(previous.first, validRangeForThisCommand.first),
                        min(previous.last, validRangeForThisCommand.last)
                    )

                    if (!unionRange.isEmpty()) {
                        nextRanges.add(unionRange)
                    }

                    val skipRange = if (condition.startsWith(">")) {
                        // condition is skipped for all targets <= threshold
                        LongRange(target.first, min(target.last, threshold))
                    } else {
                        // condition is skipped for all targets >= threshold
                        LongRange(max(target.first, threshold), target.last)
                    }

                    if (!skipRange.isEmpty()) {
                        nextRanges.add(skipRange)
                    }
                } else {
                    nextRanges.add(previous)
                }
            }
            return executeBackwards(merge(nextRanges), index - 1)
        }
    }

    fun part1(input: List<String>): Long {
        val computer = Computer(input)
        return computer.execute(2026)
    }

    fun part2(input: List<String>): Long {
        val computer = Computer(input)
        val possibleStarts = computer.executeBackwards(setOf(2026L..2026L), input.size - 1)
        return possibleStarts
    }
}

fun main() {
    val testInput = readInput("Day11_test", 2026)
    check(Day11.part1(testInput) == 3545L)
    check(Day11.part2(testInput) == 40L)

    val input = readInput("Day11", 2026)
    println(Day11.part1(input))
    println(Day11.part2(input))
}
