package aoc2026

import PointL
import readInput

object Day07 {

    private typealias LocationId = String

    private sealed class Instruction(val id: LocationId)
    private class KnownInstruction(id: LocationId, val coords: PointL) : Instruction(id)
    private class InTheMiddleOfInstruction(id: LocationId, val p1: LocationId, val p2: LocationId) : Instruction(id) {
        override fun equals(other: Any?): Boolean {
            val otherInstruction = other as? InTheMiddleOfInstruction ?: return false
            return id == otherInstruction.id && p1 == otherInstruction.p1 && p2 == otherInstruction.p2
        }

        override fun hashCode(): Int {
            var result = id.hashCode()
            result = 31 * result + p1.hashCode()
            result = 31 * result + p2.hashCode()
            return result
        }
    }

    private class OffsetInstruction(id: LocationId, val delta: Pair<Long, Long>, val other: LocationId) :
        Instruction(id) {
        override fun equals(other: Any?): Boolean {
            val otherInstruction = other as? OffsetInstruction ?: return false
            return id == otherInstruction.id && this.other == otherInstruction.other
        }

        override fun hashCode(): Int {
            var result = id.hashCode()
            result = 31 * result + other.hashCode()
            return result
        }
    }

    private val coordinatesFound = mutableMapOf<LocationId, PointL>()

    private fun findCoordinatesFor(
        id: LocationId,
        instructions: Map<LocationId, Set<Instruction>>,
        comingFrom: Set<LocationId>,
    ): PointL? {
        if (coordinatesFound.containsKey(id)) {
            return coordinatesFound[id]!!
        }
        val possibleInstructions = instructions[id]?.filter {
            when (it) {
                is KnownInstruction -> true
                is InTheMiddleOfInstruction -> it.p1 !in comingFrom && it.p2 !in comingFrom
                is OffsetInstruction -> it.other !in comingFrom
            }
        }
        if (possibleInstructions.isNullOrEmpty()) {
            return null
        }

        return possibleInstructions.firstNotNullOfOrNull { instruction ->
            when (instruction) {
                is KnownInstruction -> instruction.coords
                is InTheMiddleOfInstruction -> {
                    val p1 = findCoordinatesFor(instruction.p1, instructions, comingFrom + id)
                    val p2 = findCoordinatesFor(instruction.p2, instructions, comingFrom + id)
                    if (p1 != null && p2 != null) {
                        PointL((p1.x + p2.x) / 2, (p1.y + p2.y) / 2)
                    } else {
                        null
                    }
                }

                is OffsetInstruction -> {
                    val otherCoords = findCoordinatesFor(instruction.other, instructions, comingFrom + id)
                    if (otherCoords != null) {
                        PointL(otherCoords.x + instruction.delta.first, otherCoords.y + instruction.delta.second)
                    } else {
                        null
                    }
                }
            }?.also { coordinatesFound[id] = it }
        }
    }

    private fun parseInput(input: List<String>): Map<LocationId, Set<Instruction>> {
        return input.map { line ->
            val id: LocationId = line.substringBefore(" ")
            val instruction = when {
                line.contains("is at") -> {
                    val coords = line.substringAfterLast(" ").split(",").map { it.toLong() }
                    KnownInstruction(id, PointL(coords[0], coords[1]))
                }

                line.contains("from") -> {
                    val offsets =
                        line.substringAfter(" is ").substringBeforeLast(" from ").split(",").map { it.toLong() }
                    val other = line.substringAfterLast("from ")

                    OffsetInstruction(
                        id = id,
                        delta = Pair(offsets[0], offsets[1]),
                        other = other
                    )
                }

                line.contains("between") -> {
                    val points = line.substringAfter(" is between ").split(" and ")
                    InTheMiddleOfInstruction(id, points[0], points[1])
                }

                else -> throw IllegalArgumentException("Unknown instruction: $line")
            }
            instruction
        }.groupBy { it.id }.mapValues { it.value.toSet() }
    }

    fun part1(input: List<String>): String {
        coordinatesFound.clear()
        val instructions = parseInput(input)
        return findCoordinatesFor("SHOVEL", instructions, emptySet())?.let { "${it.x},${it.y}" }
            ?: throw IllegalStateException("Not found")
    }

    fun part2(input: List<String>): String {
        val instructions = parseInput(input)
        val allIds = instructions.flatMap {
            buildSet {
                add(it.key)
                for (instruction in it.value) {
                    when (instruction) {
                        is OffsetInstruction -> add(instruction.other)
                        is InTheMiddleOfInstruction -> {
                            add(instruction.p1)
                            add(instruction.p2)
                        }

                        is KnownInstruction -> {}
                    }
                }
            }
        }.toSet()

        val newInstructions = instructions.toMutableMap()

        while (coordinatesFound["X"] == null) {
            for (id in allIds) {
                findCoordinatesFor(id, newInstructions, emptySet())
            }

            println(coordinatesFound.size)

            for (instruction in newInstructions.values.flatten()) {
                when (instruction) {
                    is OffsetInstruction -> {
                        val newInstruction = OffsetInstruction(
                            id = instruction.other,
                            delta = Pair(-instruction.delta.first, -instruction.delta.second),
                            other = instruction.id
                        )
                        newInstructions[instruction.other] =
                            newInstructions.getOrDefault(instruction.other, emptySet()).toMutableSet()
                                .apply { add(newInstruction) }
                    }

                    is InTheMiddleOfInstruction -> {
                        val left = instruction.p1
                        val right = instruction.p2
                        val center = instruction.id
                        if (coordinatesFound.containsKey(left) && coordinatesFound.containsKey(center)) {
                            val newInstruction = OffsetInstruction(
                                id = right,
                                delta = Pair(
                                    coordinatesFound[center]!!.x - coordinatesFound[left]!!.x,
                                    coordinatesFound[center]!!.y - coordinatesFound[left]!!.y
                                ),
                                other = center
                            )
                            newInstructions[right] =
                                newInstructions.getOrDefault(right, emptySet()).toMutableSet()
                                    .apply { add(newInstruction) }
                        }
                        if (coordinatesFound.containsKey(right) && coordinatesFound.containsKey(center)) {
                            val newInstruction = OffsetInstruction(
                                id = left,
                                delta = Pair(
                                    coordinatesFound[center]!!.x - coordinatesFound[right]!!.x,
                                    coordinatesFound[center]!!.y - coordinatesFound[right]!!.y
                                ),
                                other = center
                            )
                            newInstructions[left] =
                                newInstructions.getOrDefault(left, emptySet()).toMutableSet()
                                    .apply { add(newInstruction) }
                        }
                    }

                    is KnownInstruction -> {}
                }
            }
        }

        return coordinatesFound["X"]!!.let { "${it.x},${it.y}" }
    }
}

fun main() {
    val testInput = readInput("Day07_test", 2026)
    check(Day07.part1(testInput) == "10185,13797")

    val input = readInput("Day07", 2026)
    println(Day07.part1(input))
    println(Day07.part2(input))
}
