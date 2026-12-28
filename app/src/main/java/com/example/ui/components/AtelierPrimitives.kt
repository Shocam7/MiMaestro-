package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StageGroup
import com.example.ui.MaestroTab
import kotlin.math.PI
import kotlin.math.sin

/**
 * Respects Android's system "Remove animations" accessibility preference.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Tactile spring compression on touch — gives paper cards & stones a calm physical weight.
 */
fun Modifier.tactilePress(
    pressedScale: Float = 0.97f,
    onClick: () -> Unit
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tactile_press_scale"
    )
    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * SIGNATURE MOMENT: The Living Mastery Horizon.
 * Visualizes all 13 stages as smooth river-stone tiles drifting gently across a calm
 * concentric ripple pond. Each stone glows in proportion to its saved mastery ratio
 * and acts as a real, accessible direct portal into that stage.
 */
@Composable
fun MasteryHorizonCard(
    stages: List<StageGroup>,
    totalCached: Int,
    totalConcepts: Int,
    onStageClick: (Int) -> Unit,
    onOpenRandomPopup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val progress = if (totalConcepts > 0) totalCached.toFloat() / totalConcepts.toFloat() else 0f
    val percent = (progress * 100f).toInt()

    val rippleProgress = if (reducedMotion) {
        0.35f
    } else {
        val infinite = rememberInfiniteTransition(label = "horizon_ripples")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ripple_phase"
        ).value
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceCard = MaterialTheme.colorScheme.surface
    val surfaceTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription =
                    "Study horizon: $totalCached of $totalConcepts concepts saved, $percent percent across ${stages.size} stages."
            },
        shape = RoundedCornerShape(30.dp),
        color = surfaceCard,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(surfaceTint, surfaceCard)
                    )
                )
        ) {
            // Calm concentric water-ripple ambient canvas
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(30.dp))
            ) {
                val origin = Offset(size.width * 0.84f, size.height * 0.24f)
                val maxRadius = size.maxDimension * 0.92f
                for (i in 0..2) {
                    val phase = (rippleProgress + i * 0.33f) % 1f
                    val radius = maxRadius * (0.12f + phase * 0.88f)
                    val alpha = (1f - phase) * 0.11f
                    drawCircle(
                        color = primaryColor.copy(alpha = alpha),
                        radius = radius,
                        center = origin,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }
                // Subtle botanical horizon baseline behind the stage stones
                drawLine(
                    color = primaryColor.copy(alpha = 0.12f),
                    start = Offset(24.dp.toPx(), size.height * 0.64f),
                    end = Offset(size.width - 24.dp.toPx(), size.height * 0.64f),
                    strokeWidth = 1.dp.toPx()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Top editorial readout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "STILLNESS IN MASTERY",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$totalCached",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "/ $totalConcepts concepts gathered",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }

                    // Minimal circular percentage medallion
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                drawArc(
                                    color = primaryColor.copy(alpha = 0.14f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                                drawArc(
                                    color = secondaryColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                                    useCenter = false,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                            Text(
                                text = "$percent%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Interactive River-Stone Constellation (Stages 00–12)
                if (stages.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        stages.forEachIndexed { idx, stage ->
                            val stageRatio = if (stage.totalConcepts > 0) {
                                stage.cachedConcepts.toFloat() / stage.totalConcepts.toFloat()
                            } else 0f
                            val waveOffset = (sin((idx * 0.85) * PI / 2.0) * 6.0).toFloat()

                            StageRiverStone(
                                stageNumber = stage.stage,
                                ratio = stageRatio,
                                stageTitle = stage.stageTitle,
                                activeColor = if (stageRatio >= 1f) secondaryColor else tertiaryColor,
                                modifier = Modifier
                                    .offset(y = waveOffset.dp)
                                    .padding(vertical = 8.dp),
                                onClick = { onStageClick(stage.stage) }
                            )
                        }
                    }
                }

                // Quiet action footer inside horizon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tap a stone to enter, or draw a surprise slip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .tactilePress(onClick = onOpenRandomPopup)
                            .testTag("hero_daily_insight_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Draw Slip",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StageRiverStone(
    stageNumber: Int,
    ratio: Float,
    stageTitle: String,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = stageNumber.toString().padStart(2, '0')
    val hasProgress = ratio > 0f
    val stoneBg = if (hasProgress) {
        activeColor.copy(alpha = (0.14f + ratio * 0.28f).coerceAtMost(0.45f))
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        modifier = modifier
            .size(width = 48.dp, height = 56.dp)
            .clip(RoundedCornerShape(22.dp))
            .tactilePress(pressedScale = 0.92f, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = "Stage $label: $stageTitle, ${(ratio * 100).toInt()} percent saved"
            },
        shape = RoundedCornerShape(22.dp),
        color = stoneBg,
        border = BorderStroke(
            width = if (hasProgress) 1.2.dp else 1.dp,
            color = if (hasProgress) activeColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = if (hasProgress) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (hasProgress) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(width = 16.dp, height = 3.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasProgress) activeColor else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}

/**
 * Floating Washi Navigation Dock — replaces the heavy full-width Material Bottom Bar + corner FAB.
 * Combines 3 spacious pill tabs with a tactile terracotta Oracle Orb for random concept discovery.
 */
@Composable
fun FloatingWashiDock(
    selectedTab: MaestroTab,
    totalCached: Int,
    showOracleOrb: Boolean,
    onSelectTab: (MaestroTab) -> Unit,
    onOpenRandom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Main floating translucent paper capsule
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 10.dp,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DockPillItem(
                        selected = selectedTab == MaestroTab.DIRECTORY,
                        label = stringResource(R.string.nav_directory),
                        selectedIcon = Icons.Rounded.MenuBook,
                        unselectedIcon = Icons.Outlined.MenuBook,
                        onClick = { onSelectTab(MaestroTab.DIRECTORY) },
                        modifier = Modifier.testTag("nav_tab_directory")
                    )

                    DockPillItem(
                        selected = selectedTab == MaestroTab.LIBRARY,
                        label = if (totalCached > 0) {
                            "${stringResource(R.string.nav_saved)} ($totalCached)"
                        } else {
                            stringResource(R.string.nav_saved)
                        },
                        selectedIcon = Icons.Rounded.AutoStories,
                        unselectedIcon = Icons.Outlined.AutoStories,
                        onClick = { onSelectTab(MaestroTab.LIBRARY) },
                        modifier = Modifier.testTag("nav_tab_library")
                    )

                    DockPillItem(
                        selected = selectedTab == MaestroTab.PROMPT,
                        label = stringResource(R.string.nav_prompt),
                        selectedIcon = Icons.Rounded.Tune,
                        unselectedIcon = Icons.Outlined.Tune,
                        onClick = { onSelectTab(MaestroTab.PROMPT) },
                        modifier = Modifier.testTag("nav_tab_prompt")
                    )
                }
            }

            // Integrated tactile Oracle Orb (Random Concept trigger)
            AnimatedVisibility(
                visible = showOracleOrb,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .tactilePress(pressedScale = 0.90f, onClick = onOpenRandom)
                        .testTag("fab_random_concept")
                        .semantics { role = Role.Button }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = stringResource(R.string.cd_random_concept),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockPillItem(
    selected: Boolean,
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        animationSpec = tween(220),
        label = "dock_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "dock_pill_fg"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(
                role = Role.Tab,
                onClick = onClick
            )
            .padding(
                horizontal = if (selected) 16.dp else 14.dp,
                vertical = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
            exit = fadeOut(tween(140)) + shrinkHorizontally(tween(180))
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Calm borderless linen search capsule with whisper-soft border focus.
 */
@Composable
fun WhisperSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    inputTag: String,
    clearButtonTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (query.isNotEmpty()) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.cd_search_concepts),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(inputTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag(clearButtonTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
    }
}

/**
 * Traditional Hanko-inspired stamp marker: a warm filled terracotta/sage seal when saved,
 * or an open quiet ink ring when unread.
 */
@Composable
fun HankoSealIndicator(
    isSaved: Boolean,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val sealColor = if (isSaved) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outline
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(9.dp))
            .background(
                if (isSaved) MaterialTheme.colorScheme.secondaryContainer
                else Color.Transparent
            )
            .border(
                width = 1.2.dp,
                color = if (isSaved) sealColor.copy(alpha = 0.5f) else sealColor.copy(alpha = 0.55f),
                shape = RoundedCornerShape(9.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isSaved) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(sealColor)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .border(1.2.dp, sealColor.copy(alpha = 0.7f), CircleShape)
            )
        }
    }
}

/**
 * Meditative breathing ink-ring used while AI composes an explanation.
 */
@Composable
fun BreathingInkIndicator(
    label: String,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val pulse = if (reducedMotion) {
        0.7f
    } else {
        val transition = rememberInfiniteTransition(label = "ink_breath")
        transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ink_pulse"
        ).value
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size((10f + 8f * pulse).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f * pulse))
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
