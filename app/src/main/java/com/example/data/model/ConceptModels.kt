package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class ConceptEntry(
    val id: String,
    val stage: Int,
    val stageTitle: String,
    val topic: String,
    val concept: String
)

@Immutable
data class CachedExplanation(
    val conceptId: String,
    val explanationText: String,
    val modelUsed: String,
    val generatedAtMillis: Long
)

@Immutable
data class TopicGroup(
    val topicName: String,
    val concepts: List<ConceptEntry>,
    val cachedCount: Int
)

@Immutable
data class StageGroup(
    val stage: Int,
    val stageTitle: String,
    val topics: List<TopicGroup>,
    val totalConcepts: Int,
    val cachedConcepts: Int
)

enum class ConceptFilter {
    ALL,
    SAVED,
    UNREAD
}

sealed interface ExplanationState {
    data object Idle : ExplanationState
    data object Loading : ExplanationState
    data class Streaming(val text: String) : ExplanationState
    data class Ready(
        val text: String,
        val fromCache: Boolean,
        val generatedAtMillis: Long,
        val modelUsed: String
    ) : ExplanationState
    data class Error(val message: String) : ExplanationState
}

@Immutable
data class ActiveConceptSheet(
    val concept: ConceptEntry,
    val state: ExplanationState,
    val isRandomPopup: Boolean
)
