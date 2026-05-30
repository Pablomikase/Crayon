package com.pdaa.crayon.parents.gate

import org.junit.Test
import kotlin.random.Random

class MathChallengeTest {

    @Test
    fun `generate produces challenge with correct answer for addition`() {
        val random = Random(seed = 0)
        repeat(50) {
            val challenge = MathChallenge.generate(random)
            if (challenge.operator == MathChallenge.Operator.PLUS) {
                assert(challenge.answer == challenge.operand1 + challenge.operand2) {
                    "Addition mismatch: ${challenge.displayText}, got ${challenge.answer}"
                }
            }
        }
    }

    @Test
    fun `generate produces challenge with correct answer for subtraction`() {
        val random = Random(seed = 1)
        repeat(50) {
            val challenge = MathChallenge.generate(random)
            if (challenge.operator == MathChallenge.Operator.MINUS) {
                assert(challenge.answer == challenge.operand1 - challenge.operand2) {
                    "Subtraction answer mismatch: ${challenge.displayText}"
                }
            }
        }
    }

    @Test
    fun `generate produces challenge with correct answer for multiplication`() {
        val random = Random(seed = 2)
        repeat(50) {
            val challenge = MathChallenge.generate(random)
            if (challenge.operator == MathChallenge.Operator.TIMES) {
                assert(challenge.answer == challenge.operand1 * challenge.operand2) {
                    "Multiplication answer mismatch: ${challenge.displayText}"
                }
            }
        }
    }

    @Test
    fun `subtraction always produces non-negative result`() {
        val random = Random(seed = 3)
        repeat(100) {
            val challenge = MathChallenge.generate(random)
            if (challenge.operator == MathChallenge.Operator.MINUS) {
                assert(challenge.answer >= 0) {
                    "Subtraction produced negative result: ${challenge.displayText} = ${challenge.answer}"
                }
            }
        }
    }

    @Test
    fun `addition results are greater than 5 to be non-trivial`() {
        val random = Random(seed = 4)
        repeat(100) {
            val challenge = MathChallenge.generate(random)
            if (challenge.operator == MathChallenge.Operator.PLUS) {
                assert(challenge.answer > 5) {
                    "Addition result too trivial: ${challenge.displayText} = ${challenge.answer}"
                }
            }
        }
    }

    @Test
    fun `displayText formats correctly`() {
        val challenge = MathChallenge(7, 4, MathChallenge.Operator.PLUS, 11)
        assert(challenge.displayText == "7 + 4 = ?") {
            "Expected '7 + 4 = ?', got '${challenge.displayText}'"
        }

        val sub = MathChallenge(15, 8, MathChallenge.Operator.MINUS, 7)
        assert(sub.displayText == "15 − 8 = ?") {
            "Expected '15 − 8 = ?', got '${sub.displayText}'"
        }

        val mul = MathChallenge(3, 5, MathChallenge.Operator.TIMES, 15)
        assert(mul.displayText == "3 × 5 = ?") {
            "Expected '3 × 5 = ?', got '${mul.displayText}'"
        }
    }

    @Test
    fun `generate covers all operator types`() {
        val random = Random(seed = 5)
        val operators = mutableSetOf<MathChallenge.Operator>()
        repeat(100) {
            operators.add(MathChallenge.generate(random).operator)
        }
        assert(operators.size == 3) {
            "Expected all 3 operators, got: $operators"
        }
    }
}
