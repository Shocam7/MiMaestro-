package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ConceptRepository
import com.example.data.ai.ConceptAiService
import com.example.data.ai.PromptConfig
import com.example.data.ai.PromptSettings
import com.example.data.local.ConceptsAssetLoader
import com.example.data.local.MiMaestroDatabase
import com.example.data.local.PromptPreferences
import com.example.data.model.ActiveConceptSheet
import com.example.data.model.CachedExplanation
import com.example.data.model.ConceptEntry
import com.example.data.model.ConceptFilter
import com.example.data.model.ExplanationState
import com.example.data.model.StageGroup
import com.example.data.model.TopicGroup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val TAG = "MaestroViewModel"

enum class MaestroTab {
    DIRECTORY,
    LIBRARY,
    PROMPT
}

data class SavedLibraryItem(
    val concept: ConceptEntry,
    val explanation: CachedExplanation
)

data class MaestroUiState(
    val isCatalogLoading: Boolean = true,
    val catalogError: String? = null,
    val allConcepts: List<ConceptEntry> = emptyList(),
    val stages: List<StageGroup> = emptyList(),
    val totalConcepts: Int = 0,
    val totalCached: Int = 0,
    val cachedMap: Map<String, CachedExplanation> = emptyMap(),
    val searchQuery: String = "",
    val activeFilter: ConceptFilter = ConceptFilter.ALL,
    val librarySearchQuery: String = "",
    val selectedTab: MaestroTab = MaestroTab.DIRECTORY,
    val selectedStageNumber: Int? = null,
    val filteredSearchResults: List<ConceptEntry> = emptyList(),
    val savedLibraryItems: List<SavedLibraryItem> = emptyList(),
    val randomPopup: ActiveConceptSheet? = null,
    val readerSheet: ActiveConceptSheet? = null,
    val promptSettings: PromptSettings = PromptConfig.defaults()
) {
    val selectedStage: StageGroup?
        get() = selectedStageNumber?.let { num -> stages.firstOrNull { it.stage == num } }
}

class MaestroViewModel(
    private val repository: ConceptRepository
) : ViewModel() {

    private val _catalog = MutableStateFlow<List<ConceptEntry>>(emptyList())
    private val _isCatalogLoading = MutableStateFlow(true)
    private val _catalogError = MutableStateFlow<String?>(null)

    private val _searchQuery = MutableStateFlow("")
    private val _activeFilter = MutableStateFlow(ConceptFilter.ALL)
    private val _librarySearchQuery = MutableStateFlow("")
    private val _selectedTab = MutableStateFlow(MaestroTab.DIRECTORY)
    private val _selectedStageNumber = MutableStateFlow<Int?>(null)

    private val _randomPopup = MutableStateFlow<ActiveConceptSheet?>(null)
    val randomPopup: StateFlow<ActiveConceptSheet?> = _randomPopup.asStateFlow()

    private val _readerSheet = MutableStateFlow<ActiveConceptSheet?>(null)
    val readerSheet: StateFlow<ActiveConceptSheet?> = _readerSheet.asStateFlow()

    private var popupJob: Job? = null
    private var readerJob: Job? = null
    private var lastRandomConceptId: String? = null
    private var launchPopupShown = false

    val uiState: StateFlow<MaestroUiState> = combine(
        combine(_catalog, _isCatalogLoading, _catalogError, repository.cachedExplanations) { catalog, loading, error, cached ->
            CatalogSnapshot(catalog, loading, error, cached)
        },
        combine(_searchQuery, _activeFilter, _librarySearchQuery, _selectedTab, _selectedStageNumber) { query, filter, libQuery, tab, stageNum ->
            NavigationSnapshot(query, filter, libQuery, tab, stageNum)
        },
        repository.promptSettings,
        _randomPopup,
        _readerSheet
    ) { catSnap, navSnap, promptSettings, popup, reader ->
        val stages = buildStageGroups(catSnap.catalog, catSnap.cached)
        val filteredResults = filterConcepts(
            catalog = catSnap.catalog,
            cached = catSnap.cached,
            query = navSnap.searchQuery,
            filter = navSnap.activeFilter
        )
        val savedItems = buildSavedLibraryItems(
            catalog = catSnap.catalog,
            cached = catSnap.cached,
            query = navSnap.librarySearchQuery
        )
        MaestroUiState(
            isCatalogLoading = catSnap.isLoading,
            catalogError = catSnap.error,
            allConcepts = catSnap.catalog,
            stages = stages,
            totalConcepts = catSnap.catalog.size,
            totalCached = catSnap.cached.size,
            cachedMap = catSnap.cached,
            searchQuery = navSnap.searchQuery,
            activeFilter = navSnap.activeFilter,
            librarySearchQuery = navSnap.librarySearchQuery,
            selectedTab = navSnap.selectedTab,
            selectedStageNumber = navSnap.selectedStageNumber,
            filteredSearchResults = filteredResults,
            savedLibraryItems = savedItems,
            randomPopup = popup,
            readerSheet = reader,
            promptSettings = promptSettings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MaestroUiState()
    )

    init {
        loadCatalogAndLaunchRandomPopup()
    }

    private fun loadCatalogAndLaunchRandomPopup() {
        viewModelScope.launch {
            _isCatalogLoading.value = true
            _catalogError.value = null
            try {
                val entries = repository.loadCatalog()
                _catalog.value = entries
                _isCatalogLoading.value = false
                if (!launchPopupShown && entries.isNotEmpty()) {
                    launchPopupShown = true
                    openRandomConceptPopup()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load concepts JSON catalog", e)
                _catalogError.value = e.localizedMessage ?: "Unable to load concept database."
                _isCatalogLoading.value = false
            }
        }
    }

    fun retryCatalogLoad() {
        loadCatalogAndLaunchRandomPopup()
    }

    fun selectTab(tab: MaestroTab) {
        _selectedTab.value = tab
    }

    fun selectStage(stageNumber: Int?) {
        _selectedStageNumber.value = stageNumber
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(filter: ConceptFilter) {
        _activeFilter.value = filter
    }

    fun updateLibrarySearchQuery(query: String) {
        _librarySearchQuery.value = query
    }

    fun openRandomConceptPopup() {
        val list = _catalog.value
        if (list.isEmpty()) return

        val candidates = if (list.size > 1 && lastRandomConceptId != null) {
            list.filter { it.id != lastRandomConceptId }
        } else {
            list
        }
        val chosen = candidates[Random.nextInt(candidates.size)]
        lastRandomConceptId = chosen.id

        popupJob?.cancel()
        _randomPopup.value = ActiveConceptSheet(
            concept = chosen,
            state = ExplanationState.Loading,
            isRandomPopup = true
        )
        popupJob = loadExplanationInto(
            entry = chosen,
            forceRegenerate = false,
            isRandomPopup = true
        )
    }

    fun dismissRandomPopup() {
        popupJob?.cancel()
        popupJob = null
        _randomPopup.value = null
    }

    fun openConceptReader(entry: ConceptEntry) {
        readerJob?.cancel()
        _readerSheet.value = ActiveConceptSheet(
            concept = entry,
            state = ExplanationState.Loading,
            isRandomPopup = false
        )
        readerJob = loadExplanationInto(
            entry = entry,
            forceRegenerate = false,
            isRandomPopup = false
        )
    }

    fun dismissConceptReader() {
        readerJob?.cancel()
        readerJob = null
        _readerSheet.value = null
    }

    fun regenerateExplanation(isRandomPopup: Boolean) {
        val targetFlow = if (isRandomPopup) _randomPopup else _readerSheet
        val current = targetFlow.value ?: return
        if (isRandomPopup) {
            popupJob?.cancel()
            popupJob = loadExplanationInto(
                entry = current.concept,
                forceRegenerate = true,
                isRandomPopup = true
            )
        } else {
            readerJob?.cancel()
            readerJob = loadExplanationInto(
                entry = current.concept,
                forceRegenerate = true,
                isRandomPopup = false
            )
        }
    }

    fun retryExplanation(isRandomPopup: Boolean) {
        regenerateExplanation(isRandomPopup)
    }

    fun savePromptSettings(
        settings: PromptSettings,
        onComplete: (Result<Unit>) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.savePromptSettings(settings)
                onComplete(Result.success(Unit))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save prompt settings", e)
                onComplete(Result.failure(e))
            }
        }
    }

    fun resetPromptSettings(onComplete: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.resetPromptSettings()
                onComplete(Result.success(Unit))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to reset prompt settings", e)
                onComplete(Result.failure(e))
            }
        }
    }

    private fun loadExplanationInto(
        entry: ConceptEntry,
        forceRegenerate: Boolean,
        isRandomPopup: Boolean
    ): Job {
        val targetFlow = if (isRandomPopup) _randomPopup else _readerSheet
        return viewModelScope.launch {
            try {
                if (!forceRegenerate) {
                    val cached = repository.getCachedExplanation(entry.id)
                    if (cached != null && cached.explanationText.isNotBlank()) {
                        targetFlow.value = ActiveConceptSheet(
                            concept = entry,
                            state = ExplanationState.Ready(
                                text = cached.explanationText,
                                fromCache = true,
                                generatedAtMillis = cached.generatedAtMillis,
                                modelUsed = cached.modelUsed
                            ),
                            isRandomPopup = isRandomPopup
                        )
                        return@launch
                    }
                }

                targetFlow.value = ActiveConceptSheet(
                    concept = entry,
                    state = ExplanationState.Loading,
                    isRandomPopup = isRandomPopup
                )

                val saved = repository.generateAndCacheExplanation(
                    entry = entry,
                    onPartialText = { partial ->
                        if (partial.isNotBlank()) {
                            targetFlow.value = ActiveConceptSheet(
                                concept = entry,
                                state = ExplanationState.Streaming(partial),
                                isRandomPopup = isRandomPopup
                            )
                        }
                    }
                )

                targetFlow.value = ActiveConceptSheet(
                    concept = entry,
                    state = ExplanationState.Ready(
                        text = saved.explanationText,
                        fromCache = false,
                        generatedAtMillis = saved.generatedAtMillis,
                        modelUsed = saved.modelUsed
                    ),
                    isRandomPopup = isRandomPopup
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Explanation generation timed out for ${entry.id}", e)
                targetFlow.value = ActiveConceptSheet(
                    concept = entry,
                    state = ExplanationState.Error(
                        "Generation timed out. Please check your connection and try again."
                    ),
                    isRandomPopup = isRandomPopup
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate explanation for ${entry.id}", e)
                targetFlow.value = ActiveConceptSheet(
                    concept = entry,
                    state = ExplanationState.Error(
                        e.localizedMessage ?: "Unable to generate explanation right now."
                    ),
                    isRandomPopup = isRandomPopup
                )
            }
        }
    }

    private fun buildStageGroups(
        catalog: List<ConceptEntry>,
        cached: Map<String, CachedExplanation>
    ): List<StageGroup> {
        if (catalog.isEmpty()) return emptyList()
        return catalog
            .groupBy { it.stage }
            .toSortedMap()
            .map { (stageNum, stageConcepts) ->
                val stageTitle = stageConcepts.firstOrNull()?.stageTitle.orEmpty()
                val topics = stageConcepts
                    .groupBy { it.topic }
                    .map { (topicName, topicConcepts) ->
                        TopicGroup(
                            topicName = topicName,
                            concepts = topicConcepts,
                            cachedCount = topicConcepts.count { cached.containsKey(it.id) }
                        )
                    }
                StageGroup(
                    stage = stageNum,
                    stageTitle = stageTitle,
                    topics = topics,
                    totalConcepts = stageConcepts.size,
                    cachedConcepts = stageConcepts.count { cached.containsKey(it.id) }
                )
            }
    }

    private fun filterConcepts(
        catalog: List<ConceptEntry>,
        cached: Map<String, CachedExplanation>,
        query: String,
        filter: ConceptFilter
    ): List<ConceptEntry> {
        val trimmed = query.trim().lowercase()
        return catalog.filter { entry ->
            val isSaved = cached.containsKey(entry.id)
            val matchesFilter = when (filter) {
                ConceptFilter.ALL -> true
                ConceptFilter.SAVED -> isSaved
                ConceptFilter.UNREAD -> !isSaved
            }
            if (!matchesFilter) return@filter false
            if (trimmed.isEmpty()) return@filter true
            entry.concept.lowercase().contains(trimmed) ||
                entry.topic.lowercase().contains(trimmed) ||
                entry.stageTitle.lowercase().contains(trimmed) ||
                entry.id.lowercase().contains(trimmed)
        }
    }

    private fun buildSavedLibraryItems(
        catalog: List<ConceptEntry>,
        cached: Map<String, CachedExplanation>,
        query: String
    ): List<SavedLibraryItem> {
        if (catalog.isEmpty() || cached.isEmpty()) return emptyList()
        val byId = catalog.associateBy { it.id }
        val trimmed = query.trim().lowercase()
        return cached.values
            .sortedByDescending { it.generatedAtMillis }
            .mapNotNull { exp ->
                val entry = byId[exp.conceptId] ?: return@mapNotNull null
                if (trimmed.isNotEmpty()) {
                    val matches = entry.concept.lowercase().contains(trimmed) ||
                        entry.topic.lowercase().contains(trimmed) ||
                        entry.stageTitle.lowercase().contains(trimmed) ||
                        entry.id.lowercase().contains(trimmed) ||
                        exp.explanationText.lowercase().contains(trimmed)
                    if (!matches) return@mapNotNull null
                }
                SavedLibraryItem(concept = entry, explanation = exp)
            }
    }

    private data class CatalogSnapshot(
        val catalog: List<ConceptEntry>,
        val isLoading: Boolean,
        val error: String?,
        val cached: Map<String, CachedExplanation>
    )

    private data class NavigationSnapshot(
        val searchQuery: String,
        val activeFilter: ConceptFilter,
        val librarySearchQuery: String,
        val selectedTab: MaestroTab,
        val selectedStageNumber: Int?
    )

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = MiMaestroDatabase.getInstance(context.applicationContext)
            val loader = ConceptsAssetLoader(context.applicationContext)
            val aiService = ConceptAiService()
            val promptPrefs = PromptPreferences(context.applicationContext)
            val repository = ConceptRepository(
                assetLoader = loader,
                explanationDao = db.explanationDao(),
                aiService = aiService,
                promptPreferences = promptPrefs
            )
            return MaestroViewModel(repository) as T
        }
    }
}
