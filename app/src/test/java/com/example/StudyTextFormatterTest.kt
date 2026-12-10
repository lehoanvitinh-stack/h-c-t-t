package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.components.StudyTextFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer

class StudyTextFormatterTest {

    @Test
    fun `cleanStudyMarkup normalizes decomposed Vietnamese NFD to NFC`() {
        val nfd = Normalizer.normalize("Phương trình bậc hai và đường tròn", Normalizer.Form.NFD)
        val cleaned = StudyTextFormatter.cleanStudyMarkup(nfd)

        assertTrue(Normalizer.isNormalized(cleaned, Normalizer.Form.NFC))
        assertEquals("Phương trình bậc hai và đường tròn", cleaned)
    }

    @Test
    fun `cleanStudyMarkup converts LaTeX math and HTML entities into clean Unicode`() {
        val raw = "Xét &Delta; = \$b^2 - 4ac\$ với nghiệm \$x = \\frac{-b \\pm \\sqrt{\\Delta}}{2a}\$ \\Rightarrow x \\ge 0 &amp; H_2O."
        val cleaned = StudyTextFormatter.cleanStudyMarkup(raw)

        assertFalse(cleaned.contains("$"))
        assertFalse(cleaned.contains("\\frac"))
        assertFalse(cleaned.contains("\\sqrt"))
        assertFalse(cleaned.contains("\\Rightarrow"))
        assertFalse(cleaned.contains("&amp;"))
        assertTrue(cleaned.contains("b²"))
        assertTrue(cleaned.contains("±"))
        assertTrue(cleaned.contains("√"))
        assertTrue(cleaned.contains("⇒"))
        assertTrue(cleaned.contains("≥"))
        assertTrue(cleaned.contains("H₂O"))
    }

    @Test
    fun `buildFormattedAnnotatedString strips raw Markdown markers and applies bold spans`() {
        val raw = """
            ### 1. Kiến thức trọng tâm
            * **Định lý Vi-ét:** tổng nghiệm ${'$'}x_1 + x_2 = -\frac{b}{a}${'$'}
            - Chú ý `a \neq 0`
        """.trimIndent()

        val annotated = StudyTextFormatter.buildFormattedAnnotatedString(
            raw = raw,
            headingColor = Color.Blue,
        )
        val rendered = annotated.text

        assertFalse(rendered.contains("###"))
        assertFalse(rendered.contains("**"))
        assertFalse(rendered.contains("`"))
        assertFalse(rendered.contains("\\neq"))
        assertTrue(rendered.contains("• Định lý Vi-ét:"))
        assertTrue(rendered.contains("x₁ + x₂"))
        assertTrue(rendered.contains("≠"))
        assertTrue(annotated.spanStyles.isNotEmpty())
    }
}
