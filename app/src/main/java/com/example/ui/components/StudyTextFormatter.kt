package com.example.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import java.text.Normalizer

object StudyTextFormatter {

    private val HTML_ENTITIES = mapOf(
        "&nbsp;" to " ",
        "&amp;" to "&",
        "&lt;" to "<",
        "&gt;" to ">",
        "&quot;" to "\"",
        "&#39;" to "'",
        "&apos;" to "'",
        "&ndash;" to "–",
        "&mdash;" to "—",
        "&times;" to "×",
        "&divide;" to "÷",
        "&le;" to "≤",
        "&ge;" to "≥",
        "&ne;" to "≠",
        "&rarr;" to "→",
        "&larr;" to "←",
        "&deg;" to "°",
        "&Delta;" to "Δ",
        "&alpha;" to "α",
        "&beta;" to "β",
        "&pi;" to "π",
        "&radic;" to "√",
        "&plusmn;" to "±",
    )

    private val LATEX_COMMANDS = listOf(
        "\\Longleftrightarrow" to "⇔",
        "\\Leftrightarrow" to "⇔",
        "\\longleftrightarrow" to "↔",
        "\\leftrightarrow" to "↔",
        "\\Longrightarrow" to "⇒",
        "\\Rightarrow" to "⇒",
        "\\longrightarrow" to "→",
        "\\rightarrow" to "→",
        "\\Leftarrow" to "⇐",
        "\\leftarrow" to "←",
        "\\implies" to "⇒",
        "\\iff" to "⇔",
        "\\to" to "→",
        "\\leq" to "≤",
        "\\le" to "≤",
        "\\geq" to "≥",
        "\\ge" to "≥",
        "\\neq" to "≠",
        "\\ne" to "≠",
        "\\approx" to "≈",
        "\\equiv" to "≡",
        "\\pm" to "±",
        "\\mp" to "∓",
        "\\times" to "×",
        "\\cdot" to "·",
        "\\div" to "÷",
        "\\infty" to "∞",
        "\\Delta" to "Δ",
        "\\delta" to "δ",
        "\\alpha" to "α",
        "\\beta" to "β",
        "\\gamma" to "γ",
        "\\theta" to "θ",
        "\\lambda" to "λ",
        "\\omega" to "ω",
        "\\Omega" to "Ω",
        "\\Sigma" to "Σ",
        "\\sum" to "∑",
        "\\pi" to "π",
        "\\notin" to "∉",
        "\\in" to "∈",
        "\\subseteq" to "⊆",
        "\\subset" to "⊂",
        "\\forall" to "∀",
        "\\exists" to "∃",
        "\\angle" to "∠",
        "\\perp" to "⊥",
        "\\parallel" to "∥",
        "\\degree" to "°",
        "\\circ" to "°",
        "\\ldots" to "...",
        "\\dots" to "...",
        "\\quad" to " ",
        "\\qquad" to "  ",
        "\\," to " ",
        "\\;" to " ",
        "\\!" to "",
    )

    private val SUPERSCRIPT_DIGITS = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
        '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
        '+' to '⁺', '-' to '⁻', 'n' to 'ⁿ',
    )

    private val SUBSCRIPT_DIGITS = mapOf(
        '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
        '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉',
    )

    private val BLOCK_DOLLAR_REGEX = Regex("\\$\\$([\\s\\S]*?)\\$\\$")
    private val INLINE_DOLLAR_REGEX = Regex("(?<![0-9])\\$([^$\\n]+?)\\$(?![0-9])")
    private val PAREN_MATH_REGEX = Regex("\\\\\\(([\\s\\S]*?)\\\\\\)")
    private val BRACKET_MATH_REGEX = Regex("\\\\\\[([\\s\\S]*?)\\\\]")
    private val FRAC_REGEX = Regex("\\\\d?frac\\{([^{}]+)\\}\\{([^{}]+)\\}")
    private val SQRT_REGEX = Regex("\\\\sqrt(?:\\[([^\\]]+)\\])?\\{([^{}]+)\\}")
    private val TEXT_WRAP_REGEX = Regex("\\\\(?:text|mathrm|mathbf|mathit|textbf|textit)\\{([^{}]+)\\}")
    private val BRACED_DEGREE_REGEX = Regex("\\^\\{?\\\\circ\\}?")
    private val BRACED_SUP_REGEX = Regex("\\^\\{([0-9n+\\-]{1,3})\\}")
    private val SINGLE_SUP_REGEX = Regex("\\^([0-9n])(?![A-Za-z0-9])")
    private val BRACED_SUB_REGEX = Regex("_\\{([0-9]{1,3})\\}")
    private val CHEM_SUB_REGEX = Regex("(?<=[A-Za-z)\\]])_([0-9])(?![0-9a-z])")
    private val HEADING_LINE_REGEX = Regex("^#{1,6}\\s+(.+)$")
    private val BULLET_LINE_REGEX = Regex("^[\\-*+]\\s+(.+)$")
    private val INLINE_SPAN_REGEX = Regex("(\\*\\*[^*\\n]+?\\*\\*|__[^_\\n]+?__|`[^`\\n]+?`)")

    fun cleanStudyMarkup(raw: String): String {
        if (raw.isEmpty()) return ""
        var text = Normalizer.normalize(raw, Normalizer.Form.NFC)
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .replace("\uFFFD", "")
            .replace("\u200B", "")
            .replace("\uFEFF", "")

        for ((entity, replacement) in HTML_ENTITIES) {
            if (entity in text) {
                text = text.replace(entity, replacement)
            }
        }

        // Unwrap math delimiters while preserving normal currency text
        text = BLOCK_DOLLAR_REGEX.replace(text) { it.groupValues[1].trim() }
        text = INLINE_DOLLAR_REGEX.replace(text) { it.groupValues[1] }
        text = PAREN_MATH_REGEX.replace(text) { it.groupValues[1] }
        text = BRACKET_MATH_REGEX.replace(text) { it.groupValues[1].trim() }

        // Simplify structural LaTeX commands
        repeat(2) {
            text = TEXT_WRAP_REGEX.replace(text) { it.groupValues[1] }
            text = FRAC_REGEX.replace(text) { match ->
                val num = match.groupValues[1].trim()
                val den = match.groupValues[2].trim()
                val numFmt = if (num.length <= 2 && !num.contains(' ')) num else "($num)"
                val denFmt = if (den.length <= 2 && !den.contains(' ')) den else "($den)"
                "$numFmt/$denFmt"
            }
            text = SQRT_REGEX.replace(text) { match ->
                val rootIdx = match.groupValues[1].trim()
                val inner = match.groupValues[2].trim()
                val prefix = if (rootIdx.isNotEmpty()) "${toSuperscript(rootIdx)}√" else "√"
                if (inner.length <= 2 && !inner.contains(' ')) "$prefix$inner" else "$prefix($inner)"
            }
        }

        text = text
            .replace("\\left(", "(")
            .replace("\\right)", ")")
            .replace("\\left[", "[")
            .replace("\\right]", "]")
            .replace("\\left\\{", "{")
            .replace("\\right\\}", "}")
            .replace("\\left|", "|")
            .replace("\\right|", "|")

        text = BRACED_DEGREE_REGEX.replace(text, "°")

        for ((cmd, sym) in LATEX_COMMANDS) {
            if (cmd in text) {
                text = text.replace(cmd, sym)
            }
        }

        text = BRACED_SUP_REGEX.replace(text) { toSuperscript(it.groupValues[1]) }
        text = SINGLE_SUP_REGEX.replace(text) { toSuperscript(it.groupValues[1]) }
        text = BRACED_SUB_REGEX.replace(text) { toSubscript(it.groupValues[1]) }
        text = CHEM_SUB_REGEX.replace(text) { toSubscript(it.groupValues[1]) }

        // Clean excessive blank lines and trailing whitespace
        return text
            .lines()
            .joinToString("\n") { it.trimEnd() }
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    fun cleanPlainStudyText(raw: String): String {
        val cleaned = cleanStudyMarkup(raw)
        if (cleaned.isEmpty()) return ""
        return cleaned
            .lines()
            .joinToString("\n") { line ->
                val trimmed = line.trimStart()
                val noHeading = HEADING_LINE_REGEX.matchEntire(trimmed)?.groupValues?.get(1) ?: trimmed
                val normalizedBullet = BULLET_LINE_REGEX.matchEntire(noHeading)?.let { "• ${it.groupValues[1]}" }
                    ?: noHeading
                normalizedBullet
                    .replace(Regex("\\*\\*([^*\\n]+?)\\*\\*"), "$1")
                    .replace(Regex("__([^_\\n]+?)__"), "$1")
                    .replace(Regex("`([^`\\n]+?)`"), "$1")
            }
            .trim()
    }

    fun buildFormattedAnnotatedString(
        raw: String,
        headingColor: Color,
    ): AnnotatedString {
        val cleaned = cleanStudyMarkup(raw)
        if (cleaned.isEmpty()) return AnnotatedString("")

        val lines = cleaned.lines()
        return buildAnnotatedString {
            lines.forEachIndexed { lineIdx, rawLine ->
                val trimmed = rawLine.trim()
                if (trimmed == "---" || trimmed == "***") {
                    if (lineIdx > 0 && lineIdx < lines.lastIndex) {
                        append("\n")
                    }
                    return@forEachIndexed
                }

                val headingMatch = HEADING_LINE_REGEX.matchEntire(trimmed)
                if (headingMatch != null) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = headingColor)) {
                        appendInlineFormatted(headingMatch.groupValues[1].trim())
                    }
                } else {
                    val bulletMatch = BULLET_LINE_REGEX.matchEntire(trimmed)
                    if (bulletMatch != null) {
                        append("• ")
                        appendInlineFormatted(bulletMatch.groupValues[1].trim())
                    } else {
                        appendInlineFormatted(rawLine)
                    }
                }

                if (lineIdx < lines.lastIndex) {
                    append("\n")
                }
            }
        }
    }

    private fun AnnotatedString.Builder.appendInlineFormatted(text: String) {
        var cursor = 0
        for (match in INLINE_SPAN_REGEX.findAll(text)) {
            if (match.range.first > cursor) {
                append(text.substring(cursor, match.range.first))
            }
            val token = match.value
            val inner = when {
                token.startsWith("**") && token.endsWith("**") -> token.substring(2, token.length - 2)
                token.startsWith("__") && token.endsWith("__") -> token.substring(2, token.length - 2)
                token.startsWith("`") && token.endsWith("`") -> token.substring(1, token.length - 1)
                else -> token
            }
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                append(inner)
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }

    private fun toSuperscript(value: String): String {
        val converted = value.map { SUPERSCRIPT_DIGITS[it] ?: return "^$value" }
        return converted.joinToString("")
    }

    private fun toSubscript(value: String): String {
        val converted = value.map { SUBSCRIPT_DIGITS[it] ?: return "_$value" }
        return converted.joinToString("")
    }
}

@Composable
fun FormattedStudyText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    headingColor: Color = MaterialTheme.colorScheme.primary,
) {
    val formatted = remember(text, headingColor) {
        StudyTextFormatter.buildFormattedAnnotatedString(
            raw = text,
            headingColor = headingColor,
        )
    }
    Text(
        text = formatted,
        style = style,
        color = color,
        modifier = modifier,
    )
}
