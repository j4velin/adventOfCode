package aoc2026

import readInput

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

        fun executeBackwards(target: Long, index: Int): Set<Long> {
            if (index == -1) return setOf(target)

            val command = commands[index]
            val right = command.substringAfter(" = ")

            val previous = if (right.startsWith("acc")) {
                val number = right.drop("acc + ".length).takeWhile { it != ' ' }.toLong()
                // target = previous + number --> previous = target - number
                target - number
            } else {
                val number = right.takeWhile { it != ' ' }.toLong()
                // target = number - previous --> previous = number - target
                number - target
            }

            return if ("if" in right) {
                val condition = right.substringAfter("if acc ")
                val threshold = condition.substringAfterLast(" ").toLong()
                val validRangeForThisCommand = if (condition.startsWith(">")) {
                    (threshold + 1)..Long.MAX_VALUE
                } else {
                    Long.MIN_VALUE..<threshold
                }
                val commandExecuted = if (previous in validRangeForThisCommand) {
                    executeBackwards(previous, index - 1)
                } else {
                    emptySet()
                }

                val commandSkipped = if (target !in validRangeForThisCommand) {
                    executeBackwards(target, index - 1)
                } else {
                    emptySet()
                }

                commandSkipped + commandExecuted
            } else {
                executeBackwards(previous, index - 1)
            }
        }

    }

    fun part1(input: List<String>): Long {
        val computer = Computer(input)
        return computer.execute(2026)
    }

    fun part2(input: List<String>): Int {
        val computer = Computer(input)
        val possibleStarts = computer.executeBackwards(2026, input.size - 1)
        println("possibleStarts: ${possibleStarts.size}")
        val re = possibleStarts.count { computer.execute(it) == 2026L }
        println("survived: $re")
        return re
    }
}

fun main() {
    val testInput = readInput("Day11_test", 2026)
    check(Day11.part1(testInput) == 3545L)
    check(Day11.part2(testInput) == 40)

    val input = readInput("Day11", 2026)
    println(Day11.part1(input))
    println(Day11.part2(input))
}
