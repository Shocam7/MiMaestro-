package com.example.data.ai

import androidx.compose.runtime.Immutable
import com.example.data.model.ConceptEntry

@Immutable
data class PromptSettings(
    val systemInstruction: String = PromptConfig.DEFAULT_SYSTEM_INSTRUCTION,
    val promptTemplate: String = PromptConfig.DEFAULT_PROMPT_TEMPLATE
) {
    val isDefault: Boolean
        get() = systemInstruction.trim() == PromptConfig.DEFAULT_SYSTEM_INSTRUCTION.trim() &&
            promptTemplate.trim() == PromptConfig.DEFAULT_PROMPT_TEMPLATE.trim()
}

data class PromptPlaceholder(
    val token: String,
    val label: String
)

/**
 * Editable prompt configuration and default templates for Mi Maestro.
 * User edits are persisted permanently on-device via DataStore Preferences.
 */
object PromptConfig {
    const val DEFAULT_SYSTEM_INSTRUCTION: String =
        "You are an expert banking and finance educator. Provide clear, structured, well-organized explanations using concise headings and bullet points."

    const val DEFAULT_PROMPT_TEMPLATE: String =
        "Explain the following banking and finance concept:\n" +
            "Concept: {{concept}}\n" +
            "Stage {{stage}}: {{stage_title}}\n" +
            "Topic: {{topic}}\n" +
            "ID: {{id}}"

    val PLACEHOLDERS: List<PromptPlaceholder> = listOf(
        PromptPlaceholder("{{concept}}", "Concept"),
        PromptPlaceholder("{{stage}}", "Stage #"),
        PromptPlaceholder("{{stage_title}}", "Stage Title"),
        PromptPlaceholder("{{topic}}", "Topic"),
        PromptPlaceholder("{{id}}", "ID")
    )

    fun renderPrompt(template: String, entry: ConceptEntry): String {
        return template
            .replace("{{concept}}", entry.concept)
            .replace("{{stage}}", entry.stage.toString())
            .replace("{{stage_title}}", entry.stageTitle)
            .replace("{{topic}}", entry.topic)
            .replace("{{id}}", entry.id)
    }

    fun defaults(): PromptSettings = PromptSettings(
        systemInstruction = DEFAULT_SYSTEM_INSTRUCTION,
        promptTemplate = DEFAULT_PROMPT_TEMPLATE
    )
}
