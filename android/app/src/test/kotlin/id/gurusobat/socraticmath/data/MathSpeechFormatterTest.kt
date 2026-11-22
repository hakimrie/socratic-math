package id.gurusobat.socraticmath.data

import org.junit.Assert.assertEquals
import org.junit.Test

class MathSpeechFormatterTest {

    @Test
    fun prepareForSpeech_indonesian_normalizesMathAndMarkdown() {
        val input = "**Langkah 1:** Hitung $2 × x + 4 = 10$ dan $\\sqrt{9}$ atau $3²$."
        val result = MathSpeechFormatter.prepareForSpeech(input, AppLanguage.ID)
        assertEquals(
            "Langkah 1: Hitung 2 dikali x ditambah 4 sama dengan 10 dan \\sqrt{9} atau 3 kuadrat .",
            result
        )
    }

    @Test
    fun prepareForSpeech_english_normalizesMathAndMarkdown() {
        val input = "Try `x ÷ 2 ≤ 5` and \$y³ ≠ 8\$."
        val result = MathSpeechFormatter.prepareForSpeech(input, AppLanguage.EN)
        assertEquals(
            "Try x divided by 2 is less than or equal to 5 and y cubed is not equal to 8 .",
            result
        )
    }
}
