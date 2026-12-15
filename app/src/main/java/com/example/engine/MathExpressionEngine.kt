package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.security.SecureRandom
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh
import kotlin.math.truncate

internal class MathExpressionEngine {

    private val secureRandom = SecureRandom()

    private sealed interface Token {
        data class Num(val value: Double) : Token
        data class Func(val name: String) : Token
        data object LParen : Token
        data object RParen : Token
        data object Comma : Token
        data object Plus : Token
        data object Minus : Token
        data object Mul : Token
        data object Div : Token
        data object Pow : Token
        data object Bang : Token
        data object Pct : Token
    }

    private val funcNames = setOf(
        "sin", "cos", "tan",
        "asin", "acos", "atan",
        "sinh", "cosh", "tanh",
        "asinh", "acosh", "atanh",
        "sqrt", "cbrt", "nthroot",
        "log", "ln", "logBase", "abs",
        "nPr", "nCr", "Pol", "Rec", "Rnd"
    )

    private val varNames = setOf("A", "B", "C", "D", "E", "F", "X", "Y", "M")

    fun cleanFloat(n: Double): Double {
        if (!n.isFinite()) return n
        if (abs(n) < 1e-13) return 0.0
        val rounded = BigDecimal(n).round(MathContext(12)).toDouble()
        return if (abs(rounded) < 1e-13) 0.0 else rounded
    }

    fun evaluate(
        rawInput: String,
        angleUnit: AngleUnit,
        ans: Double,
        vars: Map<String, Double>
    ): EvaluationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return EvaluationResult(0.0, ExactRepresentation("0", "1"))
        }

        val tokens = tokenize(trimmed, ans, vars)
        if (tokens.isEmpty()) {
            return EvaluationResult(0.0, ExactRepresentation("0", "1"))
        }

        var pos = 0
        var updatedX: Double? = null
        var updatedY: Double? = null

        fun peek(): Token? = tokens.getOrNull(pos)

        fun consume(expected: Class<out Token>? = null): Token {
            val tok = tokens.getOrNull(pos) ?: throw CalculatorError.SyntaxError()
            if (expected != null && !expected.isInstance(tok)) {
                throw CalculatorError.SyntaxError()
            }
            pos++
            return tok
        }

        fun toRadians(value: Double): Double = when (angleUnit) {
            AngleUnit.DEG -> value * PI / 180.0
            AngleUnit.GRAD -> value * PI / 200.0
            AngleUnit.RAD -> value
        }

        fun fromRadians(rad: Double): Double = when (angleUnit) {
            AngleUnit.DEG -> cleanFloat(rad * 180.0 / PI)
            AngleUnit.GRAD -> cleanFloat(rad * 200.0 / PI)
            AngleUnit.RAD -> cleanFloat(rad)
        }

        fun fnSin(x: Double): Double {
            if (!x.isFinite()) throw CalculatorError.MathError()
            if (angleUnit == AngleUnit.DEG) {
                val mod = ((x % 360.0) + 360.0) % 360.0
                if (mod == 0.0 || mod == 180.0) return 0.0
                if (mod == 90.0) return 1.0
                if (mod == 270.0) return -1.0
            }
            return cleanFloat(sin(toRadians(x)))
        }

        fun fnCos(x: Double): Double {
            if (!x.isFinite()) throw CalculatorError.MathError()
            if (angleUnit == AngleUnit.DEG) {
                val mod = ((x % 360.0) + 360.0) % 360.0
                if (mod == 90.0 || mod == 270.0) return 0.0
                if (mod == 0.0) return 1.0
                if (mod == 180.0) return -1.0
            }
            return cleanFloat(cos(toRadians(x)))
        }

        fun fnTan(x: Double): Double {
            if (!x.isFinite()) throw CalculatorError.MathError()
            when (angleUnit) {
                AngleUnit.DEG -> {
                    val mod180 = ((x % 180.0) + 180.0) % 180.0
                    if (abs(mod180 - 90.0) < 1e-12) throw CalculatorError.MathError()
                    if (mod180 == 0.0) return 0.0
                    if (mod180 == 45.0) return 1.0
                    if (mod180 == 135.0) return -1.0
                }
                AngleUnit.RAD -> {
                    val modPi = ((x % PI) + PI) % PI
                    if (abs(modPi - PI / 2.0) < 1e-12) throw CalculatorError.MathError()
                }
                AngleUnit.GRAD -> {
                    val mod200 = ((x % 200.0) + 200.0) % 200.0
                    if (abs(mod200 - 100.0) < 1e-12) throw CalculatorError.MathError()
                }
            }
            val out = tan(toRadians(x))
            if (!out.isFinite() || abs(out) > 1e14) throw CalculatorError.MathError()
            return cleanFloat(out)
        }

        fun evalFunctionCall(funcName: String, args: List<Double>): Double {
            return when (funcName) {
                "sin" -> if (args.size == 1) fnSin(args[0]) else throw CalculatorError.SyntaxError()
                "cos" -> if (args.size == 1) fnCos(args[0]) else throw CalculatorError.SyntaxError()
                "tan" -> if (args.size == 1) fnTan(args[0]) else throw CalculatorError.SyntaxError()
                "asin" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite() || x < -1.0 || x > 1.0) throw CalculatorError.MathError()
                    fromRadians(asin(x))
                }
                "acos" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite() || x < -1.0 || x > 1.0) throw CalculatorError.MathError()
                    fromRadians(acos(x))
                }
                "atan" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite()) throw CalculatorError.MathError()
                    fromRadians(atan(x))
                }
                "sinh" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val out = sinh(args[0])
                    if (!out.isFinite()) throw CalculatorError.MathError()
                    cleanFloat(out)
                }
                "cosh" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val out = cosh(args[0])
                    if (!out.isFinite()) throw CalculatorError.MathError()
                    cleanFloat(out)
                }
                "tanh" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    if (!args[0].isFinite()) throw CalculatorError.MathError()
                    cleanFloat(tanh(args[0]))
                }
                "asinh" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    if (!args[0].isFinite()) throw CalculatorError.MathError()
                    cleanFloat(asinh(args[0]))
                }
                "acosh" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite() || x < 1.0) throw CalculatorError.MathError()
                    cleanFloat(acosh(x))
                }
                "atanh" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite() || x <= -1.0 || x >= 1.0) throw CalculatorError.MathError()
                    cleanFloat(atanh(x))
                }
                "sqrt" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite() || x < 0.0) throw CalculatorError.MathError()
                    cleanFloat(sqrt(x))
                }
                "cbrt" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    if (!args[0].isFinite()) throw CalculatorError.MathError()
                    cleanFloat(cbrt(args[0]))
                }
                "nthroot" -> {
                    if (args.size != 2) throw CalculatorError.SyntaxError()
                    val n = args[0]
                    val x = args[1]
                    if (!n.isFinite() || !x.isFinite() || n == 0.0) throw CalculatorError.MathError()
                    if (x < 0.0) {
                        if (!isWholeInteger(n) || abs(n.toLong() % 2L) != 1L) {
                            throw CalculatorError.MathError()
                        }
                        -cleanFloat(abs(x).pow(1.0 / abs(n)))
                    } else {
                        cleanFloat(x.pow(1.0 / n))
                    }
                }
                "log" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite() || x <= 0.0) throw CalculatorError.MathError()
                    cleanFloat(log10(x))
                }
                "ln" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    if (!x.isFinite() || x <= 0.0) throw CalculatorError.MathError()
                    cleanFloat(ln(x))
                }
                "logBase" -> {
                    if (args.size != 2) throw CalculatorError.SyntaxError()
                    val base = args[0]
                    val value = args[1]
                    if (!base.isFinite() || !value.isFinite() || base <= 0.0 || base == 1.0 || value <= 0.0) {
                        throw CalculatorError.MathError()
                    }
                    cleanFloat(ln(value) / ln(base))
                }
                "abs" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    if (!args[0].isFinite()) throw CalculatorError.MathError()
                    cleanFloat(abs(args[0]))
                }
                "nPr" -> {
                    if (args.size != 2) throw CalculatorError.SyntaxError()
                    nPr(args[0], args[1])
                }
                "nCr" -> {
                    if (args.size != 2) throw CalculatorError.SyntaxError()
                    nCr(args[0], args[1])
                }
                "Rnd" -> {
                    if (args.size != 1) throw CalculatorError.SyntaxError()
                    if (!args[0].isFinite()) throw CalculatorError.MathError()
                    cleanFloat(round(args[0]))
                }
                "Pol" -> {
                    if (args.size != 2) throw CalculatorError.SyntaxError()
                    val x = args[0]
                    val y = args[1]
                    val r = cleanFloat(hypot(x, y))
                    val theta = fromRadians(atan2(y, x))
                    updatedX = r
                    updatedY = theta
                    r
                }
                "Rec" -> {
                    if (args.size != 2) throw CalculatorError.SyntaxError()
                    val r = args[0]
                    val theta = args[1]
                    val rad = toRadians(theta)
                    val x = cleanFloat(r * cos(rad))
                    val y = cleanFloat(r * sin(rad))
                    updatedX = x
                    updatedY = y
                    x
                }
                else -> throw CalculatorError.SyntaxError()
            }
        }

        lateinit var parseAdditive: () -> Double
        lateinit var parseUnary: () -> Double

        fun parsePrimary(): Double {
            return when (val t = peek()) {
                is Token.Num -> {
                    consume(Token.Num::class.java)
                    t.value
                }
                is Token.Func -> {
                    val fn = consume(Token.Func::class.java) as Token.Func
                    if (peek() !is Token.LParen) {
                        val singleArg = parseUnary()
                        evalFunctionCall(fn.name, listOf(singleArg))
                    } else {
                        consume(Token.LParen::class.java)
                        val args = mutableListOf<Double>()
                        if (peek() != null && peek() !is Token.RParen) {
                            args.add(parseAdditive())
                            while (peek() is Token.Comma) {
                                consume(Token.Comma::class.java)
                                args.add(parseAdditive())
                            }
                        }
                        if (peek() is Token.RParen) {
                            consume(Token.RParen::class.java)
                        } else if (peek() != null) {
                            throw CalculatorError.SyntaxError()
                        }
                        evalFunctionCall(fn.name, args)
                    }
                }
                is Token.LParen -> {
                    consume(Token.LParen::class.java)
                    val inner = parseAdditive()
                    if (peek() is Token.RParen) {
                        consume(Token.RParen::class.java)
                    } else if (peek() != null) {
                        throw CalculatorError.SyntaxError()
                    }
                    inner
                }
                else -> throw CalculatorError.SyntaxError()
            }
        }

        fun parsePostfix(): Double {
            var value = parsePrimary()
            while (peek() is Token.Bang || peek() is Token.Pct) {
                when (consume()) {
                    is Token.Bang -> value = factorial(value)
                    is Token.Pct -> value = cleanFloat(value / 100.0)
                    else -> {}
                }
            }
            return value
        }

        fun parsePower(): Double {
            val base = parsePostfix()
            if (peek() is Token.Pow) {
                consume(Token.Pow::class.java)
                val exp = parseUnary()
                if (!base.isFinite() || !exp.isFinite()) throw CalculatorError.MathError()
                if (base == 0.0 && exp < 0.0) throw CalculatorError.MathError()
                if (base < 0.0 && !isWholeInteger(exp)) {
                    val fracExp = exp - truncate(exp)
                    if (abs(fracExp) > 1e-12) throw CalculatorError.MathError()
                }
                val res = base.pow(exp)
                if (!res.isFinite()) throw CalculatorError.MathError()
                return cleanFloat(res)
            }
            return base
        }

        parseUnary = {
            if (peek() is Token.Plus || peek() is Token.Minus) {
                val op = consume()
                val operand = parseUnary()
                if (!operand.isFinite()) throw CalculatorError.MathError()
                if (op is Token.Minus) {
                    if (operand == 0.0) 0.0 else cleanFloat(-operand)
                } else {
                    cleanFloat(operand)
                }
            } else {
                parsePower()
            }
        }

        fun parseMultiplicative(): Double {
            var left = parseUnary()
            while (peek() is Token.Mul || peek() is Token.Div) {
                val op = consume()
                val right = parseUnary()
                left = if (op is Token.Mul) {
                    cleanFloat(left * right)
                } else {
                    if (right == 0.0) throw CalculatorError.MathError()
                    cleanFloat(left / right)
                }
                if (!left.isFinite()) throw CalculatorError.MathError()
            }
            return left
        }

        parseAdditive = {
            var left = parseMultiplicative()
            while (peek() is Token.Plus || peek() is Token.Minus) {
                val op = consume()
                val right = parseMultiplicative()
                left = if (op is Token.Plus) {
                    cleanFloat(left + right)
                } else {
                    cleanFloat(left - right)
                }
                if (!left.isFinite()) throw CalculatorError.MathError()
            }
            left
        }

        val result = parseAdditive()
        if (pos != tokens.size) {
            throw CalculatorError.SyntaxError()
        }
        if (!result.isFinite()) {
            throw CalculatorError.MathError()
        }

        val cleaned = cleanFloat(result)
        return EvaluationResult(
            value = cleaned,
            exact = computeExactRepresentation(cleaned),
            updatedX = updatedX,
            updatedY = updatedY
        )
    }

    private fun tokenize(
        rawInput: String,
        ans: Double,
        vars: Map<String, Double>
    ): List<Token> {
        val s = rawInput
            .replace('−', '-')
            .replace('×', '*')
            .replace('÷', '/')

        val tokens = mutableListOf<Token>()
        var i = 0

        while (i < s.length) {
            val ch = s[i]
            if (ch.isWhitespace()) {
                i++
                continue
            }

            if (ch.isDigit() || ch == '.') {
                val sb = StringBuilder()
                var dotCount = 0
                while (i < s.length && (s[i].isDigit() || s[i] == '.')) {
                    if (s[i] == '.') {
                        dotCount++
                        if (dotCount > 1) throw CalculatorError.SyntaxError()
                    }
                    sb.append(s[i])
                    i++
                }
                var numStr = sb.toString()
                if (numStr == ".") throw CalculatorError.SyntaxError()

                numStr = if (numStr.contains('.')) {
                    val parts = numStr.split('.')
                    val intPart = parts[0].trimStart('0').ifEmpty { "0" }
                    "$intPart.${parts[1]}"
                } else {
                    numStr.trimStart('0').ifEmpty { "0" }
                }

                val value = numStr.toDoubleOrNull() ?: throw CalculatorError.MathError()
                if (!value.isFinite()) throw CalculatorError.MathError()
                tokens.add(Token.Num(value))
                continue
            }

            if (ch.isLetter() || ch == 'π' || ch == '#') {
                val sb = StringBuilder()
                while (i < s.length && (s[i].isLetterOrDigit() || s[i] == '#' || s[i] == 'π')) {
                    sb.append(s[i])
                    i++
                    if (sb.toString() == "π") break
                }
                when (val ident = sb.toString()) {
                    "Ans" -> tokens.add(Token.Num(ans))
                    "π" -> tokens.add(Token.Num(PI))
                    "e" -> tokens.add(Token.Num(kotlin.math.E))
                    "Ran#" -> tokens.add(Token.Num(cleanFloat(secureRandom.nextDouble())))
                    in funcNames -> tokens.add(Token.Func(ident))
                    in varNames -> tokens.add(Token.Num(vars[ident] ?: 0.0))
                    else -> throw CalculatorError.SyntaxError()
                }
                continue
            }

            when (ch) {
                '(' -> tokens.add(Token.LParen)
                ')' -> tokens.add(Token.RParen)
                ',' -> tokens.add(Token.Comma)
                '+' -> tokens.add(Token.Plus)
                '-' -> tokens.add(Token.Minus)
                '*' -> tokens.add(Token.Mul)
                '/' -> tokens.add(Token.Div)
                '^' -> tokens.add(Token.Pow)
                '!' -> tokens.add(Token.Bang)
                '%' -> tokens.add(Token.Pct)
                else -> throw CalculatorError.SyntaxError()
            }
            i++
        }

        val expanded = mutableListOf<Token>()
        for (cur in tokens) {
            if (expanded.isNotEmpty()) {
                val prev = expanded.last()
                val prevEndsValue = prev is Token.Num ||
                    prev is Token.RParen ||
                    prev is Token.Bang ||
                    prev is Token.Pct
                val curStartsTerm = cur is Token.Num ||
                    cur is Token.LParen ||
                    cur is Token.Func
                if (prevEndsValue && curStartsTerm) {
                    expanded.add(Token.Mul)
                }
            }
            expanded.add(cur)
        }

        return expanded
    }

    private fun isWholeInteger(n: Double): Boolean {
        return n.isFinite() && abs(n - round(n)) < 1e-12
    }

    private fun factorial(n: Double): Double {
        if (!n.isFinite() || n < 0.0 || !isWholeInteger(n) || n > 170.0) {
            throw CalculatorError.MathError()
        }
        val limit = n.roundToLong().toInt()
        var res = 1.0
        for (i in 2..limit) {
            res *= i
            if (!res.isFinite()) throw CalculatorError.MathError()
        }
        return res
    }

    private fun nPr(n: Double, r: Double): Double {
        if (!n.isFinite() || !r.isFinite() || !isWholeInteger(n) || !isWholeInteger(r) || n < 0.0 || r < 0.0 || r > n || n > 170.0) {
            throw CalculatorError.MathError()
        }
        val nInt = n.roundToLong().toInt()
        val rInt = r.roundToLong().toInt()
        var res = 1.0
        for (i in 0 until rInt) {
            res *= (nInt - i)
            if (!res.isFinite()) throw CalculatorError.MathError()
        }
        return res
    }

    private fun nCr(n: Double, r: Double): Double {
        if (!n.isFinite() || !r.isFinite() || !isWholeInteger(n) || !isWholeInteger(r) || n < 0.0 || r < 0.0 || r > n || n > 170.0) {
            throw CalculatorError.MathError()
        }
        val nInt = n.roundToLong().toInt()
        val rInt = r.roundToLong().toInt()
        val k = minOf(rInt, nInt - rInt)
        var res = 1.0
        for (i in 1..k) {
            res = (res * (nInt - k + i)) / i
            if (!res.isFinite()) throw CalculatorError.MathError()
        }
        return round(res)
    }

    private fun gcdInt(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = y
            y = x % y
            x = t
        }
        return if (x == 0) 1 else x
    }

    fun computeExactRepresentation(value: Double): ExactRepresentation? {
        if (!value.isFinite()) return null
        val sign = if (value < 0.0) -1 else 1
        val absVal = abs(value)
        if (absVal < 1e-12) {
            return ExactRepresentation("0", "1")
        }

        var bestFraction: ExactRepresentation? = null
        var bestErr = 1e-9
        for (den in 1..1000) {
            val num = round(absVal * den).toInt()
            val err = abs(absVal - num.toDouble() / den.toDouble())
            if (err < bestErr) {
                val g = gcdInt(num, den)
                val sn = (if (sign < 0) "-" else "") + (num / g).toString()
                val sd = (den / g).toString()
                bestErr = err
                bestFraction = ExactRepresentation(sn, sd)
            }
            if (bestErr < 1e-11) break
        }
        if (bestFraction != null) return bestFraction

        val rads = intArrayOf(2, 3, 5, 6, 7, 10, 11, 13)
        var bestRadical: ExactRepresentation? = null
        var bestRadErr = 1e-9

        for (r in rads) {
            val sqrtR = sqrt(r.toDouble())
            val ratio = absVal / sqrtR
            for (den in 1..60) {
                val k = round(ratio * den).toInt()
                if (k > 0) {
                    val approx = (k.toDouble() / den.toDouble()) * sqrtR
                    val err = abs(absVal - approx)
                    if (err < bestRadErr) {
                        val g = gcdInt(k, den)
                        val sk = k / g
                        val sd = den / g
                        val prefix = (if (sign < 0) "-" else "") + (if (sk == 1) "" else sk.toString())
                        bestRadErr = err
                        bestRadical = ExactRepresentation("${prefix}√$r", sd.toString())
                    }
                }
            }
        }
        return bestRadical
    }

    fun formatNumberOutput(num: Double): String {
        if (!num.isFinite()) return "Math ERROR"
        val c = cleanFloat(num)
        if (c == 0.0) return "0"

        val absC = abs(c)
        if (absC >= 1e10 || absC < 1e-4) {
            val expStr = String.format(java.util.Locale.US, "%.7e", c)
            val regex = Regex("""^(-?\d+(?:\.\d+)?)e([+-]\d+)$""")
            val match = regex.matchEntire(expStr)
            if (match != null) {
                val mantissa = match.groupValues[1].replace(Regex("""\.?0+$"""), "")
                val expNum = match.groupValues[2].toInt().toString()
                return "${mantissa}×10^$expNum"
            }
        }

        val bd = BigDecimal(c).round(MathContext(10)).stripTrailingZeros()
        return bd.toPlainString()
    }

    fun formatDisplayExpression(expr: String): String {
        return expr
            .replace("nthroot(", "ˣ√(")
            .replace("logBase(", "log□(")
            .replace("sqrt(", "√(")
            .replace("cbrt(", "∛(")
            .replace("asin(", "sin⁻¹(")
            .replace("acos(", "cos⁻¹(")
            .replace("atan(", "tan⁻¹(")
            .replace("asinh(", "sinh⁻¹(")
            .replace("acosh(", "cosh⁻¹(")
            .replace("atanh(", "tanh⁻¹(")
            .replace('*', '×')
            .replace('/', '÷')
    }
}
