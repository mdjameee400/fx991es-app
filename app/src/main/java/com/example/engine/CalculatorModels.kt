package com.example.engine

internal enum class AngleUnit(val shortCode: String) {
    DEG("D"),
    RAD("R"),
    GRAD("G")
}

internal data class ExactRepresentation(
    val num: String,
    val den: String
)

internal data class EvaluationResult(
    val value: Double,
    val exact: ExactRepresentation?,
    val updatedX: Double? = null,
    val updatedY: Double? = null
)

internal sealed class CalculatorError(message: String) : RuntimeException(message) {
    class MathError : CalculatorError("Math ERROR")
    class SyntaxError : CalculatorError("Syntax ERROR")
}

internal enum class KeyCode {
    ON, MODE, SHIFT, ALPHA,
    UP, DOWN, LEFT, RIGHT,
    CALC, INT, INV, LOGAB,
    FRAC, SQRT, SQ, POW, LOG, LN,
    NEG, DMS, HYP, SIN, COS, TAN,
    RCL, ENG, LPAREN, RPAREN, SD, MPLUS,
    N7, N8, N9, DEL, AC,
    N4, N5, N6, MUL, DIV,
    N1, N2, N3, ADD, SUB,
    N0, DOT, EXP10, ANS, EQUALS
}

internal data class HistoryItem(
    val id: Long = 0L,
    val expression: String,
    val resultNumeric: Double,
    val exactNum: String?,
    val exactDen: String?,
    val timestamp: Long = System.currentTimeMillis()
) {
    val exact: ExactRepresentation?
        get() = if (exactNum != null && exactDen != null) {
            ExactRepresentation(exactNum, exactDen)
        } else {
            null
        }
}
