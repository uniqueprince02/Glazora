package com.example.util

import java.util.Locale

/**
 * Pure Kotlin safe arithmetic expression evaluator for the Calculator widget.
 * Supports +, -, *, /, decimals, unary minus, and standard operator precedence.
 */
object CalculatorEvaluator {
    fun evaluate(expression: String): String {
        val cleaned = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")
        if (cleaned.isEmpty()) return "0"

        return runCatching {
            val parser = Parser(cleaned)
            val result = parser.parseExpression()
            if (!result.isFinite()) return "Error"
            formatResult(result)
        }.getOrElse { "Error" }
    }

    private fun formatResult(value: Double): String {
        if (value == -0.0) return "0"
        val asLong = value.toLong()
        return if (value == asLong.toDouble() && kotlin.math.abs(value) < 1e12) {
            asLong.toString()
        } else {
            String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
        }
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) return Double.NaN
                        x /= d
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos >= s.length) return 0.0
            return when (s[pos]) {
                '+' -> { pos++; parseFactor() }
                '-' -> { pos++; -parseFactor() }
                else -> {
                    val start = pos
                    while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
                    if (start == pos) throw IllegalArgumentException("Unexpected char")
                    s.substring(start, pos).toDouble()
                }
            }
        }
    }
}
