package com.example.data

import com.example.data.ai.ConceptAiService
import com.example.data.ai.PromptSettings
import com.example.data.local.ConceptExplanationDao
import com.example.data.local.ConceptExplanationEntity
import com.example.data.local.ConceptsAssetLoader
import com.example.data.local.PromptPreferences
import com.example.data.model.CachedExplanation
import com.example.data.model.ConceptEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ConceptRepository(
    private val assetLoader: ConceptsAssetLoader,
    private val explanationDao: ConceptExplanationDao,
    private val aiService: ConceptAiService,
    private val promptPreferences: PromptPreferences
) {
    val cachedExplanations: Flow<Map<String, CachedExplanation>> =
        explanationDao.observeAll().map { entities ->
            entities.associate { entity ->
                entity.conceptId to entity.toDomain()
            }
        }

    val cachedExplanationsList: Flow<List<CachedExplanation>> =
        explanationDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    val promptSettings: Flow<PromptSettings> = promptPreferences.promptSettings

    suspend fun getPromptSettings(): PromptSettings = promptPreferences.getCurrent()

    suspend fun savePromptSettings(settings: PromptSettings) {
        promptPreferences.save(settings)
    }

    suspend fun resetPromptSettings() {
        promptPreferences.resetToDefaults()
    }

    suspend fun loadCatalog(): List<ConceptEntry> = assetLoader.loadConcepts()

    suspend fun getCachedExplanation(conceptId: String): CachedExplanation? =
        explanationDao.getById(conceptId)?.toDomain()

    suspend fun generateAndCacheExplanation(
        entry: ConceptEntry,
        onPartialText: (String) -> Unit
    ): CachedExplanation {
        val currentSettings = promptPreferences.getCurrent()
        val result = aiService.streamExplanation(entry, currentSettings, onPartialText)
        val timestamp = System.currentTimeMillis()
        val entity = ConceptExplanationEntity(
            conceptId = entry.id,
            explanationText = result.text,
            modelUsed = result.modelUsed,
            generatedAtMillis = timestamp
        )
        explanationDao.upsert(entity)
        return entity.toDomain()
    }

    suspend fun deleteCachedExplanation(conceptId: String) {
        explanationDao.deleteById(conceptId)
    }

    private fun ConceptExplanationEntity.toDomain() = CachedExplanation(
        conceptId = conceptId,
        explanationText = explanationText,
        modelUsed = modelUsed,
        generatedAtMillis = generatedAtMillis
    )
}
