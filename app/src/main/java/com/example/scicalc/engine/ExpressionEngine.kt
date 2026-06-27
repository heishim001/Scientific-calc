package com.example.scicalc.engine

import kotlin.math.*

/**
 * A small math-expression engine: tokenizer -> Shunting-Yard (infix -> RPN) -> RPN evaluator.
 * Supports + - * / ^ %, parentheses, unary minus, constants (pi, e),
 * and scientific functions (sin, cos, tan, asin, acos, atan,
 * sinh, cosh, tanh, log, ln, sqrt, fact via "!", nPr, nCr).
 *
 * Angle mode (degrees vs radians) is configurable and affects sin/cos/tan/asin/acos/atan.
 */

enum class AngleMode { DEGREES, RADIANS }

class ExpressionException(message: String) : Exception(message)

object ExpressionEngine {

    var angleMode: AngleMode = AngleMode.DEGREES

    private val functionNames = listOf(
        "asin", "acos", "atan", "sinh", "cosh", "tanh",
        "sin", "cos", "tan", "log", "ln", "sqrt", "abs"
    )

    private sealed class Token {
        data class Num(val value: Double) : Token()
        data class Op(val symbol: String) : Token()
        data class Func(val name: String) : Token()
        data class LParen(val dummy: Unit = Unit) : Token()
        data class RParen(val dummy: Unit = Unit) : Token()
        data class Comma(val dummy: Unit = Unit) : Token()
    }

    /** Public entry point: evaluate a raw expression string and return the numeric result. */
    fun evaluate(raw: String): Double {
        val expr = preprocess(raw)
        val tokens = tokenize(expr)
        val rpn = toRpn(tokens)
        return evalRpn(rpn)
    }

    // Replace calculator-friendly symbols with engine-friendly ones.
    private fun preprocess(raw: String): String {
        var s = raw
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .trim()
        // nPr / nCr shorthand: "5P3" -> "nPr(5,3)", "5C3" -> "nCr(5,3)"
        s = Regex("""(\d+(?:\.\d+)?)\s*[pP]\s*(\d+(?:\.\d+)?)""").replace(s) { m ->
            "nPr(${m.groupValues[1]},${m.groupValues[2]})"
        }
        s = Regex("""(\d+(?:\.\d+)?)\s*[cC]\s*(\d+(?:\.\d+)?)""").replace(s) { m ->
            "nCr(${m.groupValues[1]},${m.groupValues[2]})"
        }
        return s
    }

    private fun tokenize(s: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                    tokens.add(Token.Num(s.substring(start, i).toDouble()))
                }
                c.isLetter() -> {
                    val start = i
                    while (i < s.length && s[i].isLetter()) i++
                    val word = s.substring(start, i)
                    when (word.lowercase()) {
                        "pi" -> tokens.add(Token.Num(PI))
                        "e" -> tokens.add(Token.Num(E))
                        "npr" -> tokens.add(Token.Func("nPr"))
                        "ncr" -> tokens.add(Token.Func("nCr"))
                        else -> {
                            if (functionNames.contains(word.lowercase())) {
                                tokens.add(Token.Func(word.lowercase()))
                            } else {
                                throw ExpressionException("Unknown identifier: $word")
                            }
                        }
                    }
                }
                c == '(' -> { tokens.add(Token.LParen()); i++ }
                c == ')' -> { tokens.add(Token.RParen()); i++ }
                c == ',' -> { tokens.add(Token.Comma()); i++ }
                c == '!' -> { tokens.add(Token.Op("!")); i++ }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '%' -> {
                    tokens.add(Token.Op(c.toString())); i++
                }
                else -> throw ExpressionException("Unexpected character: $c")
            }
        }
        return tokens
    }

    private fun precedence(op: String): Int = when (op) {
        "u-" -> 4
        "!" -> 5
        "^" -> 3
        "*", "/", "%" -> 2
        "+", "-" -> 1
        else -> 0
    }

    private fun isRightAssoc(op: String) = op == "^" || op == "u-"

    // Shunting-yard: infix tokens -> RPN token list (numbers, ops, function markers)
    private fun toRpn(tokens: List<Token>): List<Token> {
        val output = mutableListOf<Token>()
        val opStack = mutableListOf<Token>()

        fun isUnaryContext(prevToken: Token?): Boolean {
            return prevToken == null ||
                (prevToken is Token.Op && prevToken.symbol != "!") ||
                prevToken is Token.LParen ||
                prevToken is Token.Comma
        }

        var prev: Token? = null
        for (tok in tokens) {
            when (tok) {
                is Token.Num -> { output.add(tok); prev = tok }
                is Token.Func -> { opStack.add(tok); prev = tok }
                is Token.LParen -> { opStack.add(tok); prev = tok }
                is Token.Comma -> {
                    while (opStack.isNotEmpty() && opStack.last() !is Token.LParen) {
                        output.add(opStack.removeAt(opStack.size - 1))
                    }
                    prev = tok
                }
                is Token.RParen -> {
                    while (opStack.isNotEmpty() && opStack.last() !is Token.LParen) {
                        output.add(opStack.removeAt(opStack.size - 1))
                    }
                    if (opStack.isEmpty()) throw ExpressionException("Mismatched parentheses")
                    opStack.removeAt(opStack.size - 1) // pop '('
                    if (opStack.isNotEmpty() && opStack.last() is Token.Func) {
                        output.add(opStack.removeAt(opStack.size - 1))
                    }
                    prev = tok
                }
                is Token.Op -> {
                    if (tok.symbol == "!") {
                        // postfix unary: apply immediately at high precedence
                        while (opStack.isNotEmpty() && opStack.last() is Token.Op &&
                            precedence((opStack.last() as Token.Op).symbol) > precedence("!")
                        ) {
                            output.add(opStack.removeAt(opStack.size - 1))
                        }
                        output.add(tok)
                        prev = tok
                    } else {
                        val symbol = if (tok.symbol == "-" && isUnaryContext(prev)) "u-" else tok.symbol
                        while (opStack.isNotEmpty() && opStack.last() is Token.Op) {
                            val topSym = (opStack.last() as Token.Op).symbol
                            val shouldPop = (precedence(topSym) > precedence(symbol)) ||
                                (precedence(topSym) == precedence(symbol) && !isRightAssoc(symbol))
                            if (shouldPop) {
                                output.add(opStack.removeAt(opStack.size - 1))
                            } else break
                        }
                        opStack.add(Token.Op(symbol))
                        prev = tok
                    }
                }
            }
        }
        while (opStack.isNotEmpty()) {
            val t = opStack.removeAt(opStack.size - 1)
            if (t is Token.LParen) throw ExpressionException("Mismatched parentheses")
            output.add(t)
        }
        return output
    }

    private fun evalRpn(rpn: List<Token>): Double {
        val stack = mutableListOf<Double>()

        fun toRadiansIfNeeded(x: Double) = if (angleMode == AngleMode.DEGREES) Math.toRadians(x) else x
        fun fromRadiansIfNeeded(x: Double) = if (angleMode == AngleMode.DEGREES) Math.toDegrees(x) else x

        fun factorial(n: Double): Double {
            if (n < 0 || n != floor(n)) throw ExpressionException("Factorial needs a non-negative integer")
            var result = 1.0
            var k = 2
            while (k <= n.toInt()) { result *= k; k++ }
            return result
        }

        for (tok in rpn) {
            when (tok) {
                is Token.Num -> stack.add(tok.value)
                is Token.Op -> {
                    when (tok.symbol) {
                        "!" -> {
                            val a = stack.removeAt(stack.size - 1)
                            stack.add(factorial(a))
                        }
                        "u-" -> {
                            val a = stack.removeAt(stack.size - 1)
                            stack.add(-a)
                        }
                        else -> {
                            if (stack.size < 2) throw ExpressionException("Malformed expression")
                            val b = stack.removeAt(stack.size - 1)
                            val a = stack.removeAt(stack.size - 1)
                            val r = when (tok.symbol) {
                                "+" -> a + b
                                "-" -> a - b
                                "*" -> a * b
                                "/" -> {
                                    if (b == 0.0) throw ExpressionException("Division by zero")
                                    a / b
                                }
                                "%" -> a % b
                                "^" -> a.pow(b)
                                else -> throw ExpressionException("Unknown operator ${tok.symbol}")
                            }
                            stack.add(r)
                        }
                    }
                }
                is Token.Func -> {
                    when (tok.name) {
                        "npr", "nPr", "ncr", "nCr" -> {
                            val r = stack.removeAt(stack.size - 1)
                            val n = stack.removeAt(stack.size - 1)
                            val result = if (tok.name.lowercase() == "npr") {
                                factorial(n) / factorial(n - r)
                            } else {
                                factorial(n) / (factorial(r) * factorial(n - r))
                            }
                            stack.add(result)
                        }
                        else -> {
                            val a = stack.removeAt(stack.size - 1)
                            val r = when (tok.name) {
                                "sin" -> sin(toRadiansIfNeeded(a))
                                "cos" -> cos(toRadiansIfNeeded(a))
                                "tan" -> tan(toRadiansIfNeeded(a))
                                "asin" -> fromRadiansIfNeeded(asin(a))
                                "acos" -> fromRadiansIfNeeded(acos(a))
                                "atan" -> fromRadiansIfNeeded(atan(a))
                                "sinh" -> sinh(a)
                                "cosh" -> cosh(a)
                                "tanh" -> tanh(a)
                                "log" -> log10(a)
                                "ln" -> ln(a)
                                "sqrt" -> {
                                    if (a < 0) throw ExpressionException("Cannot take sqrt of negative number")
                                    sqrt(a)
                                }
                                "abs" -> abs(a)
                                else -> throw ExpressionException("Unknown function ${tok.name}")
                            }
                            stack.add(r)
                        }
                    }
                }
                else -> throw ExpressionException("Unexpected token in RPN")
            }
        }
        if (stack.size != 1) throw ExpressionException("Malformed expression")
        val result = stack[0]
        if (result.isNaN() || result.isInfinite()) throw ExpressionException("Math error")
        return result
    }
}
