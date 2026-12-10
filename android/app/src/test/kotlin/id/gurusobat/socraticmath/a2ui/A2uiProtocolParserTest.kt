package id.gurusobat.socraticmath.a2ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class A2uiProtocolParserTest {

    @Test
    fun `stripStreamingA2uiBlock hides partial fenced json during streaming`() {
        val streaming = """
            Bagus sekali! Sekarang coba tentukan langkah berikutnya.
            ```a2ui
            {"version":"1.0","surfaceId":"socratic-turn","catalogId":"guru_sobat_math_v1"
        """.trimIndent()

        val stripped = A2uiProtocolParser.stripStreamingA2uiBlock(streaming)
        assertEquals("Bagus sekali! Sekarang coba tentukan langkah berikutnya.", stripped)
    }

    @Test
    fun `extractAndParse parses valid guru_sobat_math_v1 surface`() {
        val raw = """
            Mari kita pecah persamaan $3x - 7 = 14$ ini bersama-sama. Apa langkah pertamamu?
            ```a2ui
            {
              "version": "1.0",
              "surfaceId": "socratic-turn",
              "catalogId": "guru_sobat_math_v1",
              "rootId": "root",
              "dataModel": { "blankAnswer": "" },
              "components": [
                { "id": "root", "component": { "Column": { "children": ["card1", "choice1", "blank1", "hint1"] } } },
                { "id": "card1", "component": { "MathKatexCard": { "title": "Persamaan Awal", "latex": "3x - 7 = 14", "tone": "info" } } },
                { "id": "choice1", "component": { "SocraticStepChoice": { "prompt": "Pilih langkah awal:", "options": [{ "id": "add7", "label": "Tambah 7 di kedua ruas" }] } } },
                { "id": "blank1", "component": { "EquationFillBlank": { "prompt": "Lengkapi:", "prefix": "3x = 14 + ", "placeholder": "?", "bindPath": "blankAnswer" } } },
                { "id": "hint1", "component": { "HintAccordion": { "title": "Butuh petunjuk?", "body": "Lawan dari -7 adalah +7.", "levelLabel": "Level 1", "initiallyExpanded": false } } }
              ]
            }
            ```
        """.trimIndent()

        val result = A2uiProtocolParser.extractAndParse(raw)
        assertEquals("Mari kita pecah persamaan $3x - 7 = 14$ ini bersama-sama. Apa langkah pertamamu?", result.cleanText)
        assertNotNull(result.surface)
        val surface = result.surface!!
        assertEquals(5, surface.components.size)
        assertTrue(surface.components["card1"] is A2uiComponent.MathKatexCard)
        assertTrue(surface.components["choice1"] is A2uiComponent.SocraticStepChoice)
        assertTrue(surface.components["blank1"] is A2uiComponent.EquationFillBlank)
        assertTrue(surface.components["hint1"] is A2uiComponent.HintAccordion)
    }

    @Test
    fun `extractAndParse degrades gracefully on unknown catalog or invalid json`() {
        val badJson = """
            Coba periksa lagi tanda negatifnya ya.
            ```a2ui
            { not valid json
            ```
        """.trimIndent()
        val res1 = A2uiProtocolParser.extractAndParse(badJson)
        assertEquals("Coba periksa lagi tanda negatifnya ya.", res1.cleanText)
        assertNull(res1.surface)

        val wrongCatalog = """
            Coba lagi!
            ```a2ui
            {"version":"1.0","catalogId":"unknown_catalog","rootId":"root","components":[{"id":"root","component":{"Column":{"children":[]}}}]}
            ```
        """.trimIndent()
        val res2 = A2uiProtocolParser.extractAndParse(wrongCatalog)
        assertNull(res2.surface)
    }
}
