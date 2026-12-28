package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MaestroTab
import com.example.ui.MaestroViewModel
import com.example.ui.components.ConceptReaderScreen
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
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            floatingActionButton = {
                if (uiState.totalConcepts > 0 && uiState.selectedTab != MaestroTab.PROMPT) {
                    FloatingActionButton(
                        onClick = viewModel::openRandomConceptPopup,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.testTag("fab_random_concept")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = stringResource(R.string.cd_random_concept)
                        )
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    val dirSelected = uiState.selectedTab == MaestroTab.DIRECTORY
                    NavigationBarItem(
                        selected = dirSelected,
                        onClick = { viewModel.selectTab(MaestroTab.DIRECTORY) },
                        icon = {
                            Icon(
                                imageVector = if (dirSelected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook,
                                contentDescription = stringResource(R.string.nav_directory)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_directory)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_directory")
                    )

                    val libSelected = uiState.selectedTab == MaestroTab.LIBRARY
                    NavigationBarItem(
                        selected = libSelected,
                        onClick = { viewModel.selectTab(MaestroTab.LIBRARY) },
                        icon = {
                            Icon(
                                imageVector = if (libSelected) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories,
                                contentDescription = stringResource(R.string.nav_saved)
                            )
                        },
                        label = {
                            Text(
                                text = if (uiState.totalCached > 0) {
                                    "${stringResource(R.string.nav_saved)} (${uiState.totalCached})"
                                } else {
                                    stringResource(R.string.nav_saved)
                                }
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_library")
                    )

                    val promptSelected = uiState.selectedTab == MaestroTab.PROMPT
                    NavigationBarItem(
                        selected = promptSelected,
                        onClick = { viewModel.selectTab(MaestroTab.PROMPT) },
                        icon = {
                            Icon(
                                imageVector = if (promptSelected) Icons.Rounded.Tune else Icons.Outlined.Tune,
                                contentDescription = stringResource(R.string.nav_prompt)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_prompt)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_prompt")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val activeStage = uiState.selectedStage
                AnimatedContent(
                    targetState = Triple(uiState.selectedTab, activeStage?.stage, uiState.isCatalogLoading),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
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
