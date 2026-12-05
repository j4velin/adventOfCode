package aoc2026

import readInput

object Day05 {

    private fun calculate(input: Long, instruction: String): Long {
        return when {
            instruction.startsWith("*") -> input * instruction.drop(1).toLong()
            instruction.startsWith("/") -> input / instruction.drop(1).toLong()
            instruction.contains("->") -> {
                val split = instruction.split("->")
                input.toString().replace(split.first(), split.last()).toLong()
            }

            instruction == "oct" -> input.toString(8).toLong()
            instruction == "bksp" -> if (input >= 10) input.toString().dropLast(1).toLong() else 0L
            else -> if (input == 0L) instruction.toLong() else (input.toString() + instruction).toLong()
        }
    }

    private val numbersFound = mutableMapOf<Long, Int>()
    private fun clickButtons(input: Long, buttonsClickedSoFar: Int, buttons: List<String>, maxButtonClicks: Int) {
        if ((numbersFound[input] == null || numbersFound[input]!! > buttonsClickedSoFar) && buttonsClickedSoFar <= maxButtonClicks) {
            numbersFound[input] = buttonsClickedSoFar
            buttons.forEach {
                val result = calculate(input, it)
                if (result <= 9999) {
                    clickButtons(result, buttonsClickedSoFar + 1, buttons, maxButtonClicks)
                }
            }
        }
    }


    fun part1(input: List<String>): Long {
        numbersFound.clear()
        val buttons = input.first().split(" ").map { it.drop(1).dropLast(1) }
        clickButtons(0L, 0, buttons, 3)
        return numbersFound.keys.sum()
    }

    fun part2(input: List<String>): Long {
        numbersFound.clear()
        val buttons = input.first().split(" ").map { it.drop(1).dropLast(1) }
        clickButtons(0L, 0, buttons, Integer.MAX_VALUE)
        return numbersFound.keys.sum()
    }
}

fun main() {
    val testInput = readInput("Day05_test", 2026)
    check(Day05.part1(testInput) == 4268L)
    check(Day05.part2(testInput) == 35332647L)

    val input = readInput("Day05", 2026)
    println(Day05.part1(input))
    println(Day05.part2(input))
}
