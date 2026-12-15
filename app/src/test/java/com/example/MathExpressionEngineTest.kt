package com.example

import com.example.engine.AngleUnit
import com.example.engine.CalculatorError
import com.example.engine.MathExpressionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MathExpressionEngineTest {

    private val engine = MathExpressionEngine()
    private val emptyVars = mapOf(
        "A" to 0.0, "B" to 0.0, "C" to 0.0,
        "D" to 0.0, "E" to 0.0, "F" to 0.0,
        "X" to 0.0, "Y" to 0.0, "M" to 0.0
    )

    @Test
    fun `unary minus and power precedence match Casio V-P-A-M`() {
        val negSquare = engine.evaluate("-5^2", AngleUnit.DEG, 0.0, emptyVars)
        assertEquals(-25.0, negSquare.value, 1e-9)

        val parenNegSquare = engine.evaluate("(-5)^2", AngleUnit.DEG, 0.0, emptyVars)
        assertEquals(25.0, parenNegSquare.value, 1e-9)

        val rightAssocPower = engine.evaluate("2^3^2", AngleUnit.DEG, 0.0, emptyVars)
        assertEquals(512.0, rightAssocPower.value, 1e-9)
    }

    @Test
    fun `implicit multiplication and leading zeros work cleanly`() {
        val res = engine.evaluate("2sin(30)+05(4)", AngleUnit.DEG, 0.0, emptyVars)
        assertEquals(21.0, res.value, 1e-9)
    }

    @Test
    fun `exact radical surd formatting matches sample equation`() {
        val res = engine.evaluate("sqrt(2)÷2+sqrt(2)÷3", AngleUnit.DEG, 0.0, emptyVars)
        assertNotNull(res.exact)
        assertEquals("5√2", res.exact?.num)
        assertEquals("6", res.exact?.den)
    }

    @Test
    fun `combinatorics factorial and Pol Rec coordinate transforms`() {
        val comb = engine.evaluate("nCr(10,3)+nPr(5,2)+4!", AngleUnit.DEG, 0.0, emptyVars)
        assertEquals(164.0, comb.value, 1e-9)

        val pol = engine.evaluate("Pol(3,4)", AngleUnit.DEG, 0.0, emptyVars)
        assertEquals(5.0, pol.value, 1e-9)
        assertEquals(5.0, pol.updatedX ?: 0.0, 1e-9)
        assertEquals(53.130102354, pol.updatedY ?: 0.0, 1e-6)
    }

    @Test
    fun `division by zero and domain violations throw MathError`() {
        assertThrows(CalculatorError.MathError::class.java) {
            engine.evaluate("5÷0", AngleUnit.DEG, 0.0, emptyVars)
        }
        assertThrows(CalculatorError.MathError::class.java) {
            engine.evaluate("tan(90)", AngleUnit.DEG, 0.0, emptyVars)
        }
        assertThrows(CalculatorError.MathError::class.java) {
            engine.evaluate("asin(2)", AngleUnit.DEG, 0.0, emptyVars)
        }
    }

    @Test
    fun `malformed syntax throws SyntaxError`() {
        assertThrows(CalculatorError.SyntaxError::class.java) {
            engine.evaluate("5++", AngleUnit.DEG, 0.0, emptyVars)
        }
    }
}
