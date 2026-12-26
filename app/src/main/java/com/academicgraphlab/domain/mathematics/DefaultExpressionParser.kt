package com.academicgraphlab.domain.mathematics

import com.academicgraphlab.core.validation.ExpressionLimitException
import com.academicgraphlab.core.validation.ExpressionLimits

/**
 * Pratt parser. Precedence: addition/subtraction, multiplication/division
 * (including approved implicit forms), unary sign, then exponentiation.
 * Power is right-associative; -x^2 means -(x^2). Implicit multiplication is
 * limited to number-variable and number-parenthesis forms.
 */
class DefaultExpressionParser : ExpressionParser {
    override fun parse(text: String, limits: ExpressionLimits): ParseOutcome {
        return try {
            limits.checkText(text)
            if (text.isBlank()) return ParseOutcome.InvalidSyntax("Expression is empty", 0)
            Parser(Lexer(text).tokenize(), limits).parse()
        } catch (e: ExpressionLimitException) {
            ParseOutcome.Rejected(e.message ?: "Expression limit exceeded")
        } catch (e: LexicalFailure) {
            ParseOutcome.InvalidSyntax(e.message ?: "Invalid character", e.offset)
        } catch (e: ParseFailure) {
            ParseOutcome.InvalidSyntax(e.message ?: "Invalid expression", e.offset)
        }
    }
}

private enum class TokenType { NUMBER, IDENTIFIER, PLUS, MINUS, STAR, SLASH, CARET, LEFT, RIGHT, COMMA, DEGREE, END }
private data class Token(val type: TokenType, val text: String, val offset: Int, val number: Double? = null)
private class LexicalFailure(message: String, val offset: Int) : IllegalArgumentException(message)
private class ParseFailure(message: String, val offset: Int) : IllegalArgumentException(message)

private class Lexer(private val source: String) {
    private var index = 0
    private val tokens = ArrayList<Token>()

    fun tokenize(): List<Token> {
        while (index < source.length) {
            when {
                source[index].isWhitespace() -> index++
                source[index].isDigit() || source[index] == '.' -> number()
                source[index].isLetter() || source[index] == '_' -> identifier()
                source[index] in SUPERSCRIPT_DIGITS || source[index] == '⁻' || source[index] == '⁺' -> superscript()
                else -> symbol()
            }
        }
        tokens += Token(TokenType.END, "", source.length)
        return tokens
    }

    private fun number() {
        val start = index
        var digits = 0
        while (index < source.length && source[index].isDigit()) { index++; digits++ }
        if (index < source.length && source[index] == '.') {
            index++
            while (index < source.length && source[index].isDigit()) { index++; digits++ }
        }
        if (digits == 0) throw LexicalFailure("Expected digits in number", start)
        if (index < source.length && (source[index] == 'e' || source[index] == 'E')) {
            val exponentAt = index++
            val hasSign = index < source.length && (source[index] == '+' || source[index] == '-')
            if (hasSign) index++
            val firstDigit = index
            while (index < source.length && source[index].isDigit()) index++
            if (firstDigit == index) {
                if (hasSign) throw LexicalFailure("Malformed scientific-notation exponent", exponentAt)
                index = exponentAt // e is a separate constant/identifier: e.g. 2e
            }
        }
        val raw = source.substring(start, index)
        val value = raw.toDoubleOrNull() ?: throw LexicalFailure("Invalid number '$raw'", start)
        if (!value.isFinite()) throw LexicalFailure("Number is outside the supported numeric range", start)
        tokens += Token(TokenType.NUMBER, raw, start, value)
    }

    private fun identifier() {
        val start = index++
        while (index < source.length && (source[index].isLetterOrDigit() || source[index] == '_')) index++
        val raw = source.substring(start, index).lowercase()
        tokens += Token(TokenType.IDENTIFIER, if (raw == "π") "pi" else raw, start)
    }

    private fun superscript() {
        val start = index
        tokens += Token(TokenType.CARET, "^", start)
        if (source[index] == '⁻' || source[index] == '⁺') {
            tokens += Token(if (source[index] == '⁻') TokenType.MINUS else TokenType.PLUS, source[index].toString(), index)
            index++
        }
        val digits = StringBuilder()
        while (index < source.length && source[index] in SUPERSCRIPT_DIGITS) {
            digits.append(SUPERSCRIPT_DIGITS.getValue(source[index]))
            index++
        }
        if (digits.isEmpty()) throw LexicalFailure("Superscript exponent requires a digit", start)
        val value = digits.toString().toDouble()
        tokens += Token(TokenType.NUMBER, digits.toString(), start, value)
    }

    private fun symbol() {
        val start = index
        val type = when (source[index++]) {
            '+' -> TokenType.PLUS
            '-', '−' -> TokenType.MINUS
            '*', '×', '·' -> TokenType.STAR
            '/', '÷' -> TokenType.SLASH
            '^' -> TokenType.CARET
            '(' -> TokenType.LEFT
            ')' -> TokenType.RIGHT
            ',' -> TokenType.COMMA
            '°' -> TokenType.DEGREE
            else -> throw LexicalFailure("Unsupported character '${source[start]}'", start)
        }
        tokens += Token(type, source.substring(start, index), start)
    }

    private companion object {
        val SUPERSCRIPT_DIGITS = mapOf('⁰' to '0', '¹' to '1', '²' to '2', '³' to '3',
            '⁴' to '4', '⁵' to '5', '⁶' to '6', '⁷' to '7', '⁸' to '8', '⁹' to '9')
    }
}

private class Parser(private val tokens: List<Token>, private val limits: ExpressionLimits) {
    private var position = 0
    private var nodes = 0

    fun parse(): ParseOutcome {
        val ast = expression(0, 1)
        if (current().type != TokenType.END) throw ParseFailure("Unexpected '${current().text}' after expression", current().offset)
        checkTreeDepth(ast)
        return ParseOutcome.Success(ast)
    }

    private fun expression(minBp: Int, depth: Int): ExpressionNode {
        checkParserDepth(depth)
        var left = prefix(depth)
        if (current().type == TokenType.DEGREE) {
            if (left !is ExpressionNode.NumberLiteral) throw ParseFailure("Degree symbol may follow only a number", current().offset)
            advance()
        }
        while (true) {
            val token = current()
            val explicitBp = when (token.type) {
                TokenType.PLUS, TokenType.MINUS -> 10
                TokenType.STAR, TokenType.SLASH -> 20
                TokenType.CARET -> 40
                else -> null
            }
            val implicit = explicitBp == null && implicitMultiply(left, token)
            val bp = explicitBp ?: if (implicit) 20 else null
            if (bp == null || bp < minBp) break
            val op = if (implicit) BinaryOperator.MULTIPLY else when (token.type) {
                TokenType.PLUS -> BinaryOperator.ADD
                TokenType.MINUS -> BinaryOperator.SUBTRACT
                TokenType.STAR -> BinaryOperator.MULTIPLY
                TokenType.SLASH -> BinaryOperator.DIVIDE
                TokenType.CARET -> BinaryOperator.POWER
                else -> error("Not an operator")
            }
            if (!implicit) advance()
            val rhs = expression(if (op == BinaryOperator.POWER) bp else bp + 1, depth + 1)
            left = node(depth, ExpressionNode.Binary(op, left, rhs))
        }
        return left
    }

    private fun prefix(depth: Int): ExpressionNode {
        val token = advance()
        return when (token.type) {
            TokenType.NUMBER -> node(depth, ExpressionNode.NumberLiteral(token.number!!))
            TokenType.IDENTIFIER -> if (current().type == TokenType.LEFT) function(token, depth)
                else node(depth, ExpressionNode.Variable(token.text))
            TokenType.MINUS -> node(depth, ExpressionNode.Unary(UnaryOperator.NEGATE, expression(30, depth + 1)))
            TokenType.PLUS -> expression(30, depth + 1)
            TokenType.LEFT -> {
                if (current().type == TokenType.RIGHT) throw ParseFailure("Parentheses cannot be empty", current().offset)
                val nested = expression(0, depth + 1)
                expect(TokenType.RIGHT, "Expected ')' to close this group")
                nested
            }
            else -> throw ParseFailure("Expected a number, variable, function, or '('", token.offset)
        }
    }

    private fun function(name: Token, depth: Int): ExpressionNode {
        expect(TokenType.LEFT, "Expected '(' after function name")
        val args = ArrayList<ExpressionNode>()
        if (current().type != TokenType.RIGHT) {
            while (true) {
                args += expression(0, depth + 1)
                if (current().type != TokenType.COMMA) break
                advance()
                if (current().type == TokenType.RIGHT || current().type == TokenType.END)
                    throw ParseFailure("Expected an argument after ','", current().offset)
            }
        }
        expect(TokenType.RIGHT, "Expected ')' after function arguments")
        return node(depth, ExpressionNode.FunctionCall(name.text, args))
    }

    private fun implicitMultiply(left: ExpressionNode, next: Token): Boolean {
        if (left !is ExpressionNode.NumberLiteral) return false
        return next.type == TokenType.LEFT ||
            (next.type == TokenType.IDENTIFIER && tokens.getOrNull(position + 1)?.type != TokenType.LEFT)
    }

    private fun node(depth: Int, value: ExpressionNode): ExpressionNode {
        checkParserDepth(depth)
        nodes++
        if (nodes > limits.maxAstNodes) throw ExpressionLimitException("Expression exceeds the maximum of ${limits.maxAstNodes} AST nodes")
        return value
    }

    private fun checkParserDepth(value: Int) {
        if (value > limits.maxAstDepth) throw ExpressionLimitException("Expression exceeds the maximum AST depth of ${limits.maxAstDepth}")
    }

    private fun checkTreeDepth(root: ExpressionNode) {
        val pending = ArrayDeque<Pair<ExpressionNode, Int>>()
        pending.addLast(root to 1)
        while (pending.isNotEmpty()) {
            val (node, depth) = pending.removeLast()
            checkParserDepth(depth)
            when (node) {
                is ExpressionNode.NumberLiteral, is ExpressionNode.Variable -> Unit
                is ExpressionNode.Unary -> pending.addLast(node.operand to depth + 1)
                is ExpressionNode.Binary -> {
                    pending.addLast(node.left to depth + 1)
                    pending.addLast(node.right to depth + 1)
                }
                is ExpressionNode.FunctionCall -> node.arguments.forEach { pending.addLast(it to depth + 1) }
            }
        }
    }

    private fun expect(type: TokenType, message: String) {
        if (current().type != type) throw ParseFailure(message, current().offset)
        advance()
    }
    private fun current() = tokens[position]
    private fun advance() = tokens[position++]
}
