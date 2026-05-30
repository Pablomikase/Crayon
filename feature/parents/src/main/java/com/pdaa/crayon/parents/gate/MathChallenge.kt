package com.pdaa.crayon.parents.gate

import kotlin.random.Random

data class MathChallenge(val operand1: Int, val operand2: Int, val operator: Operator, val answer: Int) {
    enum class Operator(val symbol: String) {
        PLUS("+"),
        MINUS("−"),
        TIMES("×"),
    }

    val displayText: String
        get() = "$operand1 ${operator.symbol} $operand2 = ?"

    companion object {
        private const val OPERATOR_COUNT = 3
        private const val ADD_MIN = 3
        private const val ADD_MAX = 10
        private const val SUB_MIN_A = 10
        private const val SUB_MAX_A = 20
        private const val SUB_MIN_B = 2
        private const val MUL_MIN = 2
        private const val MUL_MAX = 6

        fun generate(random: Random = Random): MathChallenge = when (random.nextInt(OPERATOR_COUNT)) {
            0 -> generateAddition(random)
            1 -> generateSubtraction(random)
            else -> generateMultiplication(random)
        }

        private fun generateAddition(random: Random): MathChallenge {
            val a = random.nextInt(ADD_MIN, ADD_MAX)
            val b = random.nextInt(ADD_MIN, ADD_MAX)
            return MathChallenge(a, b, Operator.PLUS, a + b)
        }

        private fun generateSubtraction(random: Random): MathChallenge {
            val a = random.nextInt(SUB_MIN_A, SUB_MAX_A)
            val b = random.nextInt(SUB_MIN_B, a)
            return MathChallenge(a, b, Operator.MINUS, a - b)
        }

        private fun generateMultiplication(random: Random): MathChallenge {
            val a = random.nextInt(MUL_MIN, MUL_MAX)
            val b = random.nextInt(MUL_MIN, MUL_MAX)
            return MathChallenge(a, b, Operator.TIMES, a * b)
        }
    }
}
