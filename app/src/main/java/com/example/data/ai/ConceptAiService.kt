package com.example.data.ai

import android.util.Log
import com.example.data.model.ConceptEntry
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "ConceptAiService"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class GeneratedExplanation(
    val text: String,
    val modelUsed: String
)

private data class ModelPair(
    val systemInstruction: String,
    val primary: GenerativeModel,
    val fallback: GenerativeModel
)

class ConceptAiService {

    @Volatile
    private var cachedModels: ModelPair? = null

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel {
        val trimmedSystem = systemInstructionText.trim()
        val systemContent = if (trimmedSystem.isNotEmpty()) {
            content { text(trimmedSystem) }
        } else {
            null
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemContent,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )
    }

    private fun getOrCreateModels(systemInstruction: String): ModelPair {
        val normalized = systemInstruction.trim()
        val existing = cachedModels
        if (existing != null && existing.systemInstruction == normalized) {
            return existing
        }
        return synchronized(this) {
            val recheck = cachedModels
            if (recheck != null && recheck.systemInstruction == normalized) {
                recheck
            } else {
                // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400; use LOW.
                ModelPair(
                    systemInstruction = normalized,
                    primary = createModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, normalized),
                    fallback = createModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, normalized)
                ).also { cachedModels = it }
            }
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    suspend fun streamExplanation(
        entry: ConceptEntry,
        settings: PromptSettings,
        onPartialText: (String) -> Unit
    ): GeneratedExplanation {
        val prompt = PromptConfig.renderPrompt(settings.promptTemplate, entry)
        val models = getOrCreateModels(settings.systemInstruction)
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                streamWithModel(models.primary, PRIMARY_MODEL_NAME, prompt, onPartialText)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) {
            streamWithModel(models.fallback, FALLBACK_MODEL_NAME, prompt, onPartialText)
        }
    }

    private suspend fun streamWithModel(
        model: GenerativeModel,
        modelName: String,
        prompt: String,
        onPartialText: (String) -> Unit
    ): GeneratedExplanation {
        val accumulated = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                onPartialText(accumulated.toString())
            }
        }
        val finalText = accumulated.toString().trim()
        if (finalText.isBlank()) {
            throw IllegalStateException("The AI model returned an empty explanation.")
        }
        return GeneratedExplanation(
            text = finalText,
            modelUsed = modelName
        )
    }
}
