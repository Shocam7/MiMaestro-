package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MaestroTab
import com.example.ui.MaestroViewModel
import com.example.ui.components.ConceptReaderScreen
import com.example.ui.components.FloatingWashiDock
import com.example.ui.components.RandomConceptPopup
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PromptSettingsScreen
import com.example.ui.screens.StageDetailScreen
import com.example.ui.theme.MiMaestroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MiMaestroTheme {
                MiMaestroApp()
            }
        }
    }
}

@Composable
fun MiMaestroApp() {
    val context = LocalContext.current
    val viewModel: MaestroViewModel = viewModel(factory = MaestroViewModel.Factory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val readerSheet = uiState.readerSheet
    val randomPopup = uiState.randomPopup

    if (readerSheet != null) {
        ConceptReaderScreen(
            sheet = readerSheet,
            onBack = viewModel::dismissConceptReader,
            onRegenerate = { viewModel.regenerateExplanation(isRandomPopup = false) },
            onRetry = { viewModel.retryExplanation(isRandomPopup = false) },
            onOpenRandom = viewModel::openRandomConceptPopup
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val activeStage = uiState.selectedStage

            // Full-bleed calm content canvas beneath the floating dock
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                AnimatedContent(
                    targetState = Triple(uiState.selectedTab, activeStage?.stage, uiState.isCatalogLoading),
                    transitionSpec = {
                        (fadeIn(tween(260)) + scaleIn(initialScale = 0.985f, animationSpec = tween(260)))
                            .togetherWith(fadeOut(tween(180)))
                    },
                    label = "main_nav_transition"
                ) { (tab, _, _) ->
                    when {
                        tab == MaestroTab.DIRECTORY && activeStage != null -> {
                            StageDetailScreen(
                                stage = activeStage,
                                cachedMap = uiState.cachedMap,
                                onBack = { viewModel.selectStage(null) },
                                onConceptClick = viewModel::openConceptReader
                            )
                        }

                        tab == MaestroTab.DIRECTORY -> {
                            DirectoryScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onFilterChange = viewModel::updateFilter,
                                onStageClick = viewModel::selectStage,
                                onConceptClick = viewModel::openConceptReader,
                                onOpenRandomPopup = viewModel::openRandomConceptPopup,
                                onRetryCatalog = viewModel::retryCatalogLoad
                            )
                        }

                        tab == MaestroTab.LIBRARY -> {
                            LibraryScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::updateLibrarySearchQuery,
                                onConceptClick = viewModel::openConceptReader,
                                onOpenRandomPopup = viewModel::openRandomConceptPopup
                            )
                        }

                        else -> {
                            val sampleConcept = uiState.allConcepts.firstOrNull {
                                it.id == "S05-T04-C01"
                            } ?: uiState.allConcepts.firstOrNull()
                            PromptSettingsScreen(
                                savedSettings = uiState.promptSettings,
                                sampleConcept = sampleConcept,
                                onSave = viewModel::savePromptSettings,
                                onReset = viewModel::resetPromptSettings
                            )
                        }
                    }
                }
            }

            // Floating Washi Dock pinned cleanly at the bottom
            FloatingWashiDock(
                selectedTab = uiState.selectedTab,
                totalCached = uiState.totalCached,
                showOracleOrb = uiState.totalConcepts > 0 && uiState.selectedTab != MaestroTab.PROMPT,
                onSelectTab = viewModel::selectTab,
                onOpenRandom = viewModel::openRandomConceptPopup,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (randomPopup != null) {
        RandomConceptPopup(
            sheet = randomPopup,
            onDismiss = viewModel::dismissRandomPopup,
            onAnotherRandom = viewModel::openRandomConceptPopup,
            onRegenerate = { viewModel.regenerateExplanation(isRandomPopup = true) },
            onRetry = { viewModel.retryExplanation(isRandomPopup = true) }
        )
    }
}
