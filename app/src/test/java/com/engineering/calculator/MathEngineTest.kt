package com.engineering.calculator

import com.engineering.calculator.math.AngleMode
import com.engineering.calculator.math.EvalResult
import com.engineering.calculator.math.MathEngine
import com.engineering.calculator.math.NotationMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class MathEngineTest {

    private fun evalDouble(
        expr: String,
        angle: AngleMode = AngleMode.DEG,
        ans: Double = 0.0
    ): Double {
        val result = MathEngine.evaluate(expr, angleMode = angle, lastAnswer = ans)
        assertTrue("Expected success for '$expr' but got $result", result is EvalResult.Success)
        return (result as EvalResult.Success).value
    }

    @Test
    fun basicArithmeticAndPrecedence() {
        assertEquals(14.0, evalDouble("2+3×4"), 1e-9)
        assertEquals(20.0, evalDouble("(2+3)×4"), 1e-9)
        assertEquals(-4.0, evalDouble("−2^2"), 1e-9)
        assertEquals(4.0, evalDouble("(−2)^2"), 1e-9)
        assertEquals(512.0, evalDouble("2^3^2"), 1e-9)
        assertEquals(0.125, evalDouble("2^−3"), 1e-9)
    }

    @Test
    fun implicitMultiplication() {
        assertEquals(14.0, evalDouble("2(3+4)"), 1e-9)
        assertEquals(2 * PI, evalDouble("2π"), 1e-9)
        assertEquals(1.5, evalDouble("3sin(30)"), 1e-9)
        assertEquals(30.0, evalDouble("(2+3)(4+2)"), 1e-9)
    }

    @Test
    fun trigonometryModes() {
        assertEquals(0.5, evalDouble("sin(30)", AngleMode.DEG), 1e-9)
        assertEquals(0.0, evalDouble("cos(90)", AngleMode.DEG), 1e-9)
        assertEquals(1.0, evalDouble("tan(45)", AngleMode.DEG), 1e-9)
        assertEquals(1.0, evalDouble("sin(π÷2)", AngleMode.RAD), 1e-9)
        assertEquals(1.0, evalDouble("sin(100)", AngleMode.GRAD), 1e-9)
        assertEquals(30.0, evalDouble("sin⁻¹(0.5)", AngleMode.DEG), 1e-9)
        assertEquals(60.0, evalDouble("cos⁻¹(0.5)", AngleMode.DEG), 1e-9)
    }

    @Test
    fun logsRootsFactorialAndModulo() {
        assertEquals(3.0, evalDouble("log(1000)"), 1e-9)
        assertEquals(2.0, evalDouble("ln(e^2)"), 1e-9)
        assertEquals(4.0, evalDouble("log₂(16)"), 1e-9)
        assertEquals(5.0, evalDouble("√(25)"), 1e-9)
        assertEquals(3.0, evalDouble("∛(27)"), 1e-9)
        assertEquals(3.0, evalDouble("27ⁿ√3"), 1e-9)
        assertEquals(120.0, evalDouble("5!"), 1e-9)
        assertEquals(1.0, evalDouble("0!"), 1e-9)
        assertEquals(1.0, evalDouble("10mod3"), 1e-9)
        assertEquals(30.0, evalDouble("200×15%"), 1e-9)
    }

    @Test
    fun errorHandlingAndFormatting() {
        assertTrue(MathEngine.evaluate("1÷0") is EvalResult.Error)
        assertTrue(MathEngine.evaluate("tan(90)", AngleMode.DEG) is EvalResult.Error)
        assertTrue(MathEngine.evaluate("ln(−2)") is EvalResult.Error)
        assertTrue(MathEngine.evaluate("√(−4)") is EvalResult.Error)
        assertTrue(MathEngine.evaluate("(−3)!") is EvalResult.Error)

        assertEquals("1,234.5", MathEngine.formatNumber(1234.5, NotationMode.NORM))
        assertEquals("47E-6", MathEngine.formatNumber(0.000047, NotationMode.ENG))
        assertEquals("12.345E3", MathEngine.formatNumber(12345.0, NotationMode.ENG))
        assertEquals("1.2345E4", MathEngine.formatNumber(12345.0, NotationMode.SCI))
    }

    @Test
    fun smartBackspaceDeletesWholeTokens() {
        assertEquals("2+", MathEngine.smartBackspace("2+sin("))
        assertEquals("5×", MathEngine.smartBackspace("5×sin⁻¹("))
        assertEquals("", MathEngine.smartBackspace("Ans"))
        assertEquals("12", MathEngine.smartBackspace("123"))
    }
}
