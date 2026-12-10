package id.gurusobat.socraticmath.a2ui

import org.json.JSONArray
import org.json.JSONObject

/**
 * Guru-Sobat A2UI v1.0 Custom Catalog (`guru_sobat_math_v1`) protocol models and parser.
 *
 * Isolates declarative generative UI payloads emitted by Cloud Gemini turns so On-Device
 * Gemini Nano remains fast and unaffected. Malformed or partial payloads degrade gracefully
 * to plain Socratic text.
 */
object A2uiCatalogSpec {
    const val PROTOCOL_VERSION = "1.0"
    const val CATALOG_ID = "guru_sobat_math_v1"

    fun buildCloudPromptDirective(isEnglish: Boolean): String {
        val langNote = if (isEnglish) {
            "Keep all labels, prompts, and hints inside the A2UI JSON in natural English."
        } else {
            "Gunakan Bahasa Indonesia yang ramah untuk semua label, prompt, dan petunjuk di dalam JSON A2UI."
        }
        return """
[OPTIONAL A2UI INTERACTIVE SURFACE - CLOUD ONLY]
After your 2-4 sentence Socratic response, ONLY when an interactive math widget genuinely helps the student (e.g., choosing the next step, filling a missing term, or revealing an optional hint), you MAY append ONE fenced ```a2ui``` JSON block using catalog "$CATALOG_ID".
Rules:
- Never leak the final answer inside the A2UI JSON.
- $langNote
- Allowed components in "components":
  1. "Column": { "children": ["id1", "id2"] }
  2. "Row": { "children": ["id1", "id2"] }
  3. "MathKatexCard": { "title": "...", "latex": "...", "caption": "...", "tone": "info|success|warning" }
  4. "SocraticStepChoice": { "prompt": "...", "options": [{ "id": "...", "label": "..." }], "actionName": "submit_step_choice" }
  5. "EquationFillBlank": { "prompt": "...", "prefix": "3x = 14 + ", "placeholder": "?", "suffix": "", "submitLabel": "Cek Langkah", "bindPath": "blankAnswer", "actionName": "submit_fill_blank" }
  6. "HintAccordion": { "title": "...", "body": "...", "levelLabel": "Level 2", "initiallyExpanded": false }
- Envelope format:
```a2ui
{"version":"1.0","surfaceId":"socratic-turn","catalogId":"$CATALOG_ID","rootId":"root","dataModel":{"blankAnswer":""},"components":[{"id":"root","component":{"Column":{"children":["c1"]}}},{"id":"c1","component":{"SocraticStepChoice":{"prompt":"...","options":[{"id":"opt1","label":"..."}],"actionName":"submit_step_choice"}}}]}
```
        """.trimIndent()
    }
}

data class A2uiSurface(
    val version: String,
    val surfaceId: String,
    val catalogId: String,
    val rootId: String,
    val dataModel: Map<String, String>,
    val components: Map<String, A2uiComponent>
)

sealed interface A2uiComponent {
    data class Column(val children: List<String>) : A2uiComponent
    data class Row(val children: List<String>) : A2uiComponent
    data class MathKatexCard(
        val title: String?,
        val latex: String,
        val caption: String?,
        val tone: String
    ) : A2uiComponent

    data class SocraticStepOption(val id: String, val label: String)

    data class SocraticStepChoice(
        val prompt: String,
        val options: List<SocraticStepOption>,
        val actionName: String
    ) : A2uiComponent

    data class EquationFillBlank(
        val prompt: String,
        val prefix: String,
        val placeholder: String,
        val suffix: String,
        val submitLabel: String,
        val bindPath: String,
        val actionName: String
    ) : A2uiComponent

    data class HintAccordion(
        val title: String,
        val body: String,
        val levelLabel: String?,
        val initiallyExpanded: Boolean
    ) : A2uiComponent
}

data class A2uiActionEvent(
    val surfaceId: String,
    val actionName: String,
    val userMessageText: String,
    val payload: Map<String, String> = emptyMap()
)

data class A2uiExtractionResult(
    val cleanText: String,
    val surface: A2uiSurface?
)

object A2uiProtocolParser {
    private val COMPLETED_FENCE_REGEX = Regex(
        pattern = "```a2ui\\s*\\n([\\s\\S]*?)```",
        options = setOf(RegexOption.IGNORE_CASE)
    )
    private val STREAMING_FENCE_START_REGEX = Regex(
        pattern = "```a2ui[\\s\\S]*$",
        options = setOf(RegexOption.IGNORE_CASE)
    )

    /**
     * Hides any in-progress ```a2ui block while tokens are still streaming so the student
     * never sees raw JSON flashing in the chat bubble.
     */
    fun stripStreamingA2uiBlock(rawText: String): String {
        val withoutCompleted = COMPLETED_FENCE_REGEX.replace(rawText, "")
        return STREAMING_FENCE_START_REGEX.replace(withoutCompleted, "").trimEnd()
    }

    /**
     * Extracts the clean prose text and optional validated [A2uiSurface] from a completed
     * Cloud Gemini response.
     */
    fun extractAndParse(rawText: String): A2uiExtractionResult {
        val match = COMPLETED_FENCE_REGEX.find(rawText)
            ?: return A2uiExtractionResult(cleanText = stripStreamingA2uiBlock(rawText), surface = null)

        val cleanText = COMPLETED_FENCE_REGEX.replace(rawText, "").trim()
        val jsonPayload = match.groupValues.getOrNull(1)?.trim().orEmpty()
        val surface = parseSurfaceJson(jsonPayload)
        return A2uiExtractionResult(cleanText = cleanText, surface = surface)
    }

    fun parseSurfaceJson(jsonText: String): A2uiSurface? {
        if (jsonText.isBlank()) return null
        return try {
            val rootObj = JSONObject(jsonText)
            val catalogId = rootObj.optString("catalogId", A2uiCatalogSpec.CATALOG_ID)
            if (catalogId != A2uiCatalogSpec.CATALOG_ID) return null

            val version = rootObj.optString("version", A2uiCatalogSpec.PROTOCOL_VERSION)
            val surfaceId = rootObj.optString("surfaceId", "socratic-turn")
            val rootId = rootObj.optString("rootId", "root")

            val dataModel = mutableMapOf<String, String>()
            rootObj.optJSONObject("dataModel")?.let { dm ->
                val keys = dm.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    dataModel[key] = dm.optString(key, "")
                }
            }

            val componentsArr = rootObj.optJSONArray("components") ?: return null
            val components = mutableMapOf<String, A2uiComponent>()
            for (i in 0 until componentsArr.length()) {
                val item = componentsArr.optJSONObject(i) ?: continue
                val id = item.optString("id", "").trim()
                val compObj = item.optJSONObject("component") ?: continue
                if (id.isEmpty()) continue
                parseComponent(compObj)?.let { parsed ->
                    components[id] = parsed
                }
            }

            if (!components.containsKey(rootId)) return null
            A2uiSurface(
                version = version,
                surfaceId = surfaceId,
                catalogId = catalogId,
                rootId = rootId,
                dataModel = dataModel,
                components = components
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun parseComponent(compObj: JSONObject): A2uiComponent? {
        compObj.optJSONObject("Column")?.let { col ->
            return A2uiComponent.Column(children = col.optJSONArray("children").toStringList())
        }
        compObj.optJSONObject("Row")?.let { row ->
            return A2uiComponent.Row(children = row.optJSONArray("children").toStringList())
        }
        compObj.optJSONObject("MathKatexCard")?.let { card ->
            val latex = card.optString("latex", "").trim()
            if (latex.isEmpty()) return null
            return A2uiComponent.MathKatexCard(
                title = card.optString("title", "").ifBlank { null },
                latex = latex,
                caption = card.optString("caption", "").ifBlank { null },
                tone = card.optString("tone", "info").lowercase()
            )
        }
        compObj.optJSONObject("SocraticStepChoice")?.let { choice ->
            val prompt = choice.optString("prompt", "").trim()
            val optsArr = choice.optJSONArray("options") ?: return null
            val options = buildList {
                for (i in 0 until optsArr.length()) {
                    val o = optsArr.optJSONObject(i) ?: continue
                    val id = o.optString("id", "opt_$i")
                    val label = o.optString("label", "").trim()
                    if (label.isNotEmpty()) {
                        add(A2uiComponent.SocraticStepOption(id = id, label = label))
                    }
                }
            }
            if (options.isEmpty()) return null
            return A2uiComponent.SocraticStepChoice(
                prompt = prompt,
                options = options,
                actionName = choice.optString("actionName", "submit_step_choice")
            )
        }
        compObj.optJSONObject("EquationFillBlank")?.let { blank ->
            return A2uiComponent.EquationFillBlank(
                prompt = blank.optString("prompt", "").trim(),
                prefix = blank.optString("prefix", ""),
                placeholder = blank.optString("placeholder", "?"),
                suffix = blank.optString("suffix", ""),
                submitLabel = blank.optString("submitLabel", "Cek Langkah"),
                bindPath = blank.optString("bindPath", "blankAnswer"),
                actionName = blank.optString("actionName", "submit_fill_blank")
            )
        }
        compObj.optJSONObject("HintAccordion")?.let { hint ->
            val body = hint.optString("body", "").trim()
            if (body.isEmpty()) return null
            return A2uiComponent.HintAccordion(
                title = hint.optString("title", "Petunjuk"),
                body = body,
                levelLabel = hint.optString("levelLabel", "").ifBlank { null },
                initiallyExpanded = hint.optBoolean("initiallyExpanded", false)
            )
        }
        return null
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val v = optString(i, "").trim()
                if (v.isNotEmpty()) add(v)
            }
        }
    }
}
