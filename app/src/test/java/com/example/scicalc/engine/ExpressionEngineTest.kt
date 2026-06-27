package com.example.scicalc.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class ExpressionEngineTest {

    @Before
    fun setUp() {
        ExpressionEngine.angleMode = AngleMode.DEGREES
    }

    private fun assertResult(expr: String, expected: Double, delta: Double = 1e-9) {
        assertEquals(expected, ExpressionEngine.evaluate(expr), delta)
    }

    @Test fun additionAndPrecedence() = assertResult("2+3*4", 14.0)
    @Test fun parenthesesOverridePrecedence() = assertResult("(2+3)*4", 20.0)
    @Test fun divisionAndSubtraction() = assertResult("10/2-3", 2.0)
    @Test fun exponentiation() = assertResult("2^3", 8.0)
    @Test fun unaryMinusAtStart() = assertResult("-5+3", -2.0)
    @Test fun subtractingNegative() = assertResult("3-(-2)", 5.0)
    @Test fun factorial() = assertResult("5!", 120.0)
    @Test fun squareRoot() = assertResult("sqrt(16)", 4.0)
    @Test fun log10() = assertResult("log(100)", 2.0)
    @Test fun naturalLog() = assertResult("ln(1)", 0.0)
    @Test fun permutations() = assertResult("5P3", 60.0)
    @Test fun combinations() = assertResult("5C3", 10.0)

    @Test fun sineInDegrees() = assertResult("sin(90)", 1.0, 1e-9)
    @Test fun cosineInDegrees() = assertResult("cos(0)", 1.0, 1e-9)

    @Test fun sineInRadians() {
        ExpressionEngine.angleMode = AngleMode.RADIANS
        assertResult("sin(pi/2)", 1.0, 1e-9)
    }

    @Test fun hyperbolicSine() = assertResult("sinh(0)", 0.0)

    @Test fun divisionByZeroThrows() {
        assertThrows(ExpressionException::class.java) {
            ExpressionEngine.evaluate("5/0")
        }
    }

    @Test fun negativeSquareRootThrows() {
        assertThrows(ExpressionException::class.java) {
            ExpressionEngine.evaluate("sqrt(-4)")
        }
    }
}
