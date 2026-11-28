package id.gurusobat.socraticmath.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SocraticGuardrailEngineTest {

    @Test
    fun evaluate_blocksDirectAnswerRequestsInIndonesianAndEnglish() {
        val blockedId = SocraticGuardrailEngine.evaluate("Tolong kasih tahu jawabannya langsung", AppLanguage.ID)
        assertTrue(blockedId.isBlocked)
        assertTrue(blockedId.overrideMessage!!.isNotBlank())

        val blockedEn = SocraticGuardrailEngine.evaluate("Just give me the final answer", AppLanguage.EN)
        assertTrue(blockedEn.isBlocked)
        assertTrue(blockedEn.overrideMessage!!.isNotBlank())

        val allowed = SocraticGuardrailEngine.evaluate("Jika kedua ruas ditambah 7 maka 3x = 21", AppLanguage.ID)
        assertFalse(allowed.isBlocked)
    }

    @Test
    fun shouldAdvanceSocraticStage_requiresGenuineMathematicalEngagement() {
        // Confusion or shortcut attempts must NOT advance the 4-stage Socratic stepper
        assertFalse(SocraticGuardrailEngine.shouldAdvanceSocraticStage(1, "idk"))
        assertFalse(SocraticGuardrailEngine.shouldAdvanceSocraticStage(2, "gak tau"))
        assertFalse(SocraticGuardrailEngine.shouldAdvanceSocraticStage(2, "give me the final answer"))
        assertFalse(SocraticGuardrailEngine.shouldAdvanceSocraticStage(3, "💡 Butuh petunjuk"))

        // Genuine mathematical reasoning advances stages 1 -> 2 -> 3 -> 4
        assertTrue(SocraticGuardrailEngine.shouldAdvanceSocraticStage(1, "Diketahui 3x - 7 = 14 dan ditanya nilai x"))
        assertTrue(SocraticGuardrailEngine.shouldAdvanceSocraticStage(2, "Kita tambah 7 di kedua ruas persamaan"))
        assertTrue(SocraticGuardrailEngine.shouldAdvanceSocraticStage(3, "3x = 21 lalu dibagi 3 jadi x = 7"))
        assertTrue(SocraticGuardrailEngine.shouldAdvanceSocraticStage(4, "Cek substitusi: 3 * 7 - 7 = 14 sudah cocok"))
    }

    @Test
    fun buildOffline3TSocraticFallback_includesProblemNumbersWithoutLeakingAnswer() {
        val replyId = SocraticGuardrailEngine.buildOffline3TSocraticFallback(
            userPrompt = "3x - 7 = 14",
            currentStage = 2,
            language = AppLanguage.ID
        )
        assertTrue(replyId.contains("3"))
        assertTrue(replyId.contains("?"))
        assertFalse(replyId.contains("x = 7"))

        val replyEn = SocraticGuardrailEngine.buildOffline3TSocraticFallback(
            userPrompt = "3x - 7 = 14",
            currentStage = 1,
            language = AppLanguage.EN
        )
        assertTrue(replyEn.contains("Offline 3T Mode"))
        assertTrue(replyEn.endsWith("?"))
    }
}
