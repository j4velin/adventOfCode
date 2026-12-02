package aoc2025

import readInput
import kotlin.math.pow

object Day10 {

    private class Machine(
        private val expectedLedState: List<Boolean>,
        private val buttons: List<IntArray>,
        private val expectedJoltageUsage: List<Int>,
    ) {

        companion object {
            fun fromString(input: String): Machine {
                val split = input.split(' ')
                val state = split.first().drop(1).dropLast(1)
                val expectedLedState = state.map { it == '#' }
                val buttons = split.drop(1).dropLast(1).map { btn ->
                    btn.drop(1).dropLast(1).split(",").map { it.toInt() }
                }.map { it.toIntArray() }
                val joltageUsage = split.last().drop(1).dropLast(1).split(",").map { it.toInt() }
                return Machine(expectedLedState, buttons, joltageUsage)
            }
        }

        private val ledStateCache = mutableMapOf<List<Boolean>, Int>()
        fun pressButtonsForLed(): Int {
            val currentState = expectedLedState.map { false }
            ledStateCache[currentState] = 0
            buttons.indices.forEach { btnIndex ->
                pressButtonsForLedRec(currentState, btnIndex, 0)
            }
            return ledStateCache[expectedLedState] ?: throw IllegalStateException("Did not find button combination")
        }

        private fun pressButtonsForLedRec(currentState: List<Boolean>, buttonIndex: Int, pressesSoFar: Int) {
            if ((ledStateCache[expectedLedState] ?: Int.MAX_VALUE) <= pressesSoFar) {
                return
            }
            val button = buttons[buttonIndex]
            val newState = currentState.withIndex().map { (idx, value) ->
                if (idx in button) !value
                else value
            }
            val cacheEntry = ledStateCache[newState]
            if (cacheEntry != null && cacheEntry <= pressesSoFar + 1) {
                return
            } else {
                ledStateCache[newState] = pressesSoFar + 1
                buttons.indices.forEach { btnIndex ->
                    pressButtonsForLedRec(newState, btnIndex, pressesSoFar + 1)
                }
            }
        }

        private val singleButtonPresses = mutableMapOf<List<Boolean>, List<Int>>()
        fun pressButtonsForJoltage(): Int {

            for (i in 0..(2.0.pow(buttons.size).toInt())) {
                val key = buttons.indices.map { btnIndex -> (1 shl btnIndex) and i != 0 }
                val state = expectedJoltageUsage.map { 0 }.toMutableList()
                buttons.withIndex().filter { (idx, _) -> key[idx] }.forEach { (_, button) ->
                    state.withIndex().forEach { (stateIdx, stateBefore) ->
                        if (stateIdx in button) {
                            state[stateIdx] = stateBefore + 1
                        }
                    }
                }
                singleButtonPresses[key] = state
            }

            return solveJoltage(expectedJoltageUsage) ?: throw IllegalStateException("Did not find button combination")
        }

        private val joltageCache = mutableMapOf<List<Int>, Int>()
        private fun solveJoltage(target: List<Int>): Int? {
            if (target.all { it == 0 }) return 0
            if (joltageCache.containsKey(target)) return joltageCache[target]

            val validSingleButtonPresses = singleButtonPresses.filterValues { state ->
                target.withIndex().map { (idx, value) -> value - state[idx] }
                    .all { it >= 0 && it % 2 == 0 }
            }

            val minSingleButtonPressesPerState =
                validSingleButtonPresses.entries.groupBy { it.value }.mapValues { (_, listOfPresses) ->
                    listOfPresses.minOf { (presses, _) -> presses.count { it } }
                }

            if (minSingleButtonPressesPerState.isEmpty()) return null

            return minSingleButtonPressesPerState.entries.minOf { (state, buttonPresses) ->
                val remainingState = target.withIndex().map { (idx, value) -> (value - state[idx]) / 2 }
                val remainingButtonPresses = solveJoltage(remainingState)
                if (remainingButtonPresses == null) Int.MAX_VALUE
                else buttonPresses + 2 * remainingButtonPresses
            }.let { if (it == Int.MAX_VALUE) null else it }?.also { joltageCache[target] = it }
        }

    }

    fun part1(input: List<String>): Int {
        return input.map { Machine.fromString(it) }.sumOf { it.pressButtonsForLed() }
    }

    fun part2(input: List<String>): Int {
        return input.map { Machine.fromString(it) }.sumOf { it.pressButtonsForJoltage() }
    }
}

fun main() {
    val testInput = readInput("Day10_test", 2025)
    check(Day10.part1(testInput) == 7)
    check(Day10.part2(testInput) == 33)

    val input = readInput("Day10", 2025)
    println(Day10.part1(input))
    println(Day10.part2(input))
}
