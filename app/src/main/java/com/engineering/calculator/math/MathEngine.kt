package com.engineering.calculator.math

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class AngleMode(val label: String) {
    DEG("DEG"),
    RAD("RAD"),
    GRAD("GRAD")
}

enum class NotationMode(val label: String) {
    NORM("NORM"),
    SCI("SCI"),
    ENG("ENG")
}

sealed interface EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult
    data class Error(val message: String) : EvalResult
}

object MathEngine {

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Constant(val name: String, val value: Double) : Token
        data class Function(val name: String) : Token
        data class Operator(val symbol: String) : Token
        data object LParen : Token
        data object RParen : Token
        data object Factorial : Token
        data object Percent : Token
    }

    private val functionNames = listOf(
        "asinh", "acosh", "atanh",
        "asin", "acos", "atan",
        "sinh", "cosh", "tanh",
        "sin", "cos", "tan",
        "log2", "log", "ln",
        "sqrt", "cbrt", "abs", "exp"
    )

    val multiCharInsertTokens = listOf(
        "asinh(", "acosh(", "atanh(",
        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
        "sinh(", "cosh(", "tanh(",
        "sin(", "cos(", "tan(",
        "log₂(", "log(", "ln(",
        "abs(", "exp(", "mod", "Ans", "ⁿ√", "∛(", "√("
    )

    fun evaluate(
        rawExpression: String,
        angleMode: AngleMode = AngleMode.DEG,
        notationMode: NotationMode = NotationMode.NORM,
        lastAnswer: Double = 0.0,
        autoCloseParens: Boolean = true
    ): EvalResult {
        val cleaned = preprocess(rawExpression, autoCloseParens)
        if (cleaned.isBlank()) {
            return EvalResult.Error("عبارت خالی است")
        }

        return try {
            val tokens = tokenize(cleaned, lastAnswer)
            if (tokens.isEmpty()) {
                return EvalResult.Error("عبارت خالی است")
            }
            val withImplicitMult = insertImplicitMultiplication(tokens)
            val parser = Parser(withImplicitMult, angleMode)
            val value = parser.parse()
            val sanitized = sanitizeZero(value)
            if (sanitized.isNaN()) {
                EvalResult.Error("خطای دامنه")
            } else if (sanitized.isInfinite()) {
                EvalResult.Error("سرریز عددی")
            } else {
                EvalResult.Success(sanitized, formatNumber(sanitized, notationMode))
            }
        } catch (e: CalcException) {
            EvalResult.Error(e.message ?: "خطا در محاسبه")
        } catch (_: Exception) {
            EvalResult.Error("عبارت نامعتبر")
        }
    }

    fun countUnclosedParens(raw: String): Int {
        var open = 0
        for (ch in raw) {
            if (ch == '(') open++
            else if (ch == ')') open--
        }
        return open.coerceAtLeast(0)
    }

    fun smartBackspace(expression: String): String {
        if (expression.isEmpty()) return ""
        for (token in multiCharInsertTokens) {
            if (expression.endsWith(token)) {
                return expression.dropLast(token.length)
            }
        }
        return expression.dropLast(1)
    }

    fun formatNumber(value: Double, mode: NotationMode = NotationMode.NORM): String {
        val clean = sanitizeZero(value)
        if (clean.isNaN()) return "خطای دامنه"
        if (clean.isInfinite()) return "سرریز عددی"
        if (clean == 0.0) return "0"

        return when (mode) {
            NotationMode.SCI -> formatScientific(clean, engineering = false)
            NotationMode.ENG -> formatScientific(clean, engineering = true)
            NotationMode.NORM -> {
                val absVal = abs(clean)
                if (absVal >= 1e12 || absVal < 1e-7) {
                    formatScientific(clean, engineering = false)
                } else {
                    formatPlain(clean)
                }
            }
        }
    }

    private fun formatPlain(value: Double): String {
        val rounded = try {
            BigDecimal.valueOf(value)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros()
        } catch (_: NumberFormatException) {
            return formatScientific(value, engineering = false)
        }
        if (rounded.compareTo(BigDecimal.ZERO) == 0) return "0"
        val plain = rounded.toPlainString()
        val parts = plain.split(".")
        val intPart = parts[0]
        val negative = intPart.startsWith("-")
        val digits = if (negative) intPart.substring(1) else intPart
        val grouped = digits.reversed().chunked(3).joinToString(",").reversed()
        val prefix = if (negative) "-$grouped" else grouped
        return if (parts.size == 2 && parts[1].isNotEmpty()) "$prefix.${parts[1]}" else prefix
    }

    private fun formatScientific(value: Double, engineering: Boolean): String {
        val negative = value < 0
        val absVal = abs(value)
        val rawExp = floor(log10(absVal)).toInt()
        val exponent = if (engineering) {
            val rem = Math.floorMod(rawExp, 3)
            rawExp - rem
        } else {
            rawExp
        }
        val mantissa = absVal / 10.0.pow(exponent)
        val scaledMantissa = BigDecimal.valueOf(mantissa)
            .setScale(if (engineering) 6 else 8, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()
        val sign = if (negative) "-" else ""
        return if (exponent == 0) "$sign$scaledMantissa" else "$sign${scaledMantissa}E$exponent"
    }

    private fun sanitizeZero(v: Double): Double {
        if (v.isNaN() || v.isInfinite()) return v
        return if (abs(v) < 1e-13) 0.0 else v
    }

    private fun preprocess(input: String, autoCloseParens: Boolean): String {
        val normalized = buildString(input.length) {
            for (ch in input) {
                when (ch) {
                    in '۰'..'۹' -> append(('0' + (ch - '۰')))
                    in '٠'..'٩' -> append(('0' + (ch - '٠')))
                    '−', '–' -> append('-')
                    '×', '·', '✕' -> append('*')
                    '÷' -> append('/')
                    ',' -> Unit // ignore thousand separators if pasted
                    '٫' -> append('.')
                    else -> append(ch)
                }
            }
        }
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .replace("sinh⁻¹", "asinh")
            .replace("cosh⁻¹", "acosh")
            .replace("tanh⁻¹", "atanh")
            .replace("log₂", "log2")
            .replace("ⁿ√", "yroot")
            .replace("∛", "cbrt")
            .replace("√", "sqrt")
            .replace("²", "^2")
            .replace("³", "^3")
            .replace(" ", "")

        return if (autoCloseParens) {
            val missing = countUnclosedParens(normalized)
            if (missing > 0) normalized + ")".repeat(missing) else normalized
        } else {
            normalized
        }
    }

    private fun tokenize(expr: String, lastAnswer: Double): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val n = expr.length

        while (i < n) {
            val ch = expr[i]

            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var hasDot = false
                    while (i < n && (expr[i].isDigit() || expr[i] == '.')) {
                        if (expr[i] == '.') {
                            if (hasDot) throw CalcException("عدد نامعتبر")
                            hasDot = true
                        }
                        i++
                    }
                    // Handle scientific notation like 1.5E-3 or 2E4
                    if (i < n && (expr[i] == 'E') &&
                        (i + 1 < n && (expr[i + 1].isDigit() || ((expr[i + 1] == '+' || expr[i + 1] == '-') && i + 2 < n && expr[i + 2].isDigit())))
                    ) {
                        i++
                        if (expr[i] == '+' || expr[i] == '-') i++
                        while (i < n && expr[i].isDigit()) i++
                    }
                    val numStr = expr.substring(start, i)
                    val value = numStr.toDoubleOrNull() ?: throw CalcException("عدد نامعتبر")
                    tokens.add(Token.Number(value))
                }

                ch == '(' -> {
                    tokens.add(Token.LParen)
                    i++
                }

                ch == ')' -> {
                    tokens.add(Token.RParen)
                    i++
                }

                ch == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }

                ch == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }

                ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^' -> {
                    tokens.add(Token.Operator(ch.toString()))
                    i++
                }

                ch == 'π' -> {
                    tokens.add(Token.Constant("π", PI))
                    i++
                }

                expr.startsWith("Ans", i) -> {
                    tokens.add(Token.Constant("Ans", lastAnswer))
                    i += 3
                }

                expr.startsWith("yroot", i) -> {
                    tokens.add(Token.Operator("yroot"))
                    i += 5
                }

                expr.startsWith("mod", i) -> {
                    tokens.add(Token.Operator("mod"))
                    i += 3
                }

                ch == 'e' -> {
                    // Distinguish constant e from function exp
                    val fn = functionNames.firstOrNull { expr.startsWith(it, i) }
                    if (fn != null) {
                        tokens.add(Token.Function(fn))
                        i += fn.length
                    } else {
                        tokens.add(Token.Constant("e", kotlin.math.E))
                        i++
                    }
                }

                else -> {
                    val fn = functionNames.firstOrNull { expr.startsWith(it, i) }
                    if (fn != null) {
                        tokens.add(Token.Function(fn))
                        i += fn.length
                    } else if (expr.startsWith("pi", i, ignoreCase = true)) {
                        tokens.add(Token.Constant("π", PI))
                        i += 2
                    } else {
                        throw CalcException("نماد ناشناخته: $ch")
                    }
                }
            }
        }
        return tokens
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        val result = mutableListOf<Token>()
        for (i in tokens.indices) {
            val curr = tokens[i]
            if (result.isNotEmpty()) {
                val prev = result.last()
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.Constant ||
                    prev is Token.RParen ||
                    prev is Token.Factorial ||
                    prev is Token.Percent
                val currStartsValue = curr is Token.Number ||
                    curr is Token.Constant ||
                    curr is Token.Function ||
                    curr is Token.LParen
                if (prevEndsValue && currStartsValue) {
                    result.add(Token.Operator("*"))
                }
            }
            result.add(curr)
        }
        return result
    }

    private class CalcException(message: String) : RuntimeException(message)

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode
    ) {
        private var pos = 0

        fun parse(): Double {
            val value = parseExpression()
            if (pos < tokens.size) {
                throw CalcException("عبارت نامعتبر")
            }
            return value
        }

        private fun peek(): Token? = if (pos < tokens.size) tokens[pos] else null

        private fun consume(): Token = tokens[pos++]

        private fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val token = peek()
                if (token is Token.Operator && (token.symbol == "+" || token.symbol == "-")) {
                    consume()
                    val right = parseTerm()
                    left = if (token.symbol == "+") left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val token = peek()
                if (token is Token.Operator &&
                    (token.symbol == "*" || token.symbol == "/" || token.symbol == "mod")
                ) {
                    consume()
                    val right = parseUnary()
                    left = when (token.symbol) {
                        "*" -> left * right
                        "/" -> {
                            if (abs(right) == 0.0) throw CalcException("تقسیم بر صفر")
                            left / right
                        }
                        "mod" -> {
                            if (abs(right) == 0.0) throw CalcException("تقسیم بر صفر")
                            left % right
                        }
                        else -> left
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val token = peek()
            if (token is Token.Operator && (token.symbol == "+" || token.symbol == "-")) {
                consume()
                val value = parseUnary()
                return if (token.symbol == "-") -value else value
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            var base = parsePostfix()
            val token = peek()
            if (token is Token.Operator && (token.symbol == "^" || token.symbol == "yroot")) {
                consume()
                val exponent = parseUnary()
                base = if (token.symbol == "^") {
                    base.pow(exponent)
                } else {
                    if (abs(exponent) == 0.0) throw CalcException("خطای دامنه")
                    if (base < 0.0) {
                        val intExp = exponent.roundToLong()
                        if (abs(exponent - intExp) < 1e-12 && abs(intExp % 2L) == 1L) {
                            -((-base).pow(1.0 / exponent))
                        } else {
                            throw CalcException("خطای دامنه")
                        }
                    } else {
                        base.pow(1.0 / exponent)
                    }
                }
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Factorial -> {
                        consume()
                        value = factorial(value)
                    }
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw CalcException("عبارت ناقص")
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.Constant -> {
                    consume()
                    token.value
                }
                is Token.LParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RParen) {
                        throw CalcException("پرانتز بسته نشده")
                    }
                    consume()
                    inner
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() is Token.LParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() !is Token.RParen) {
                            throw CalcException("پرانتز بسته نشده")
                        }
                        consume()
                        inner
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw CalcException("عبارت نامعتبر")
            }
        }

        private fun toRadians(x: Double): Double = when (angleMode) {
            AngleMode.DEG -> x * PI / 180.0
            AngleMode.RAD -> x
            AngleMode.GRAD -> x * PI / 200.0
        }

        private fun fromRadians(r: Double): Double = when (angleMode) {
            AngleMode.DEG -> r * 180.0 / PI
            AngleMode.RAD -> r
            AngleMode.GRAD -> r * 200.0 / PI
        }

        private fun applyFunction(name: String, x: Double): Double = when (name) {
            "sin" -> sanitizeZero(sin(toRadians(x)))
            "cos" -> sanitizeZero(cos(toRadians(x)))
            "tan" -> {
                val c = cos(toRadians(x))
                if (abs(c) < 1e-12) throw CalcException("تعریف‌نشده")
                sanitizeZero(sin(toRadians(x)) / c)
            }
            "asin" -> {
                if (x < -1.0 || x > 1.0) throw CalcException("خطای دامنه")
                sanitizeZero(fromRadians(asin(x)))
            }
            "acos" -> {
                if (x < -1.0 || x > 1.0) throw CalcException("خطای دامنه")
                sanitizeZero(fromRadians(acos(x)))
            }
            "atan" -> sanitizeZero(fromRadians(atan(x)))
            "sinh" -> sinh(x)
            "cosh" -> cosh(x)
            "tanh" -> tanh(x)
            "asinh" -> asinh(x)
            "acosh" -> {
                if (x < 1.0) throw CalcException("خطای دامنه")
                acosh(x)
            }
            "atanh" -> {
                if (x <= -1.0 || x >= 1.0) throw CalcException("خطای دامنه")
                atanh(x)
            }
            "ln" -> {
                if (x <= 0.0) throw CalcException("خطای دامنه")
                ln(x)
            }
            "log" -> {
                if (x <= 0.0) throw CalcException("خطای دامنه")
                log10(x)
            }
            "log2" -> {
                if (x <= 0.0) throw CalcException("خطای دامنه")
                log2(x)
            }
            "sqrt" -> {
                if (x < 0.0) throw CalcException("خطای دامنه")
                sqrt(x)
            }
            "cbrt" -> cbrt(x)
            "abs" -> abs(x)
            "exp" -> exp(x)
            else -> throw CalcException("تابع ناشناخته: $name")
        }

        private fun factorial(x: Double): Double {
            if (x < 0.0) throw CalcException("خطای دامنه")
            val rounded = x.roundToLong()
            if (abs(x - rounded) > 1e-12) {
                throw CalcException("فاکتوریل فقط برای اعداد صحیح")
            }
            if (rounded > 170L) {
                throw CalcException("سرریز عددی")
            }
            var acc = 1.0
            for (k in 2..rounded.toInt()) {
                acc *= k
            }
            return acc
        }
    }
}
