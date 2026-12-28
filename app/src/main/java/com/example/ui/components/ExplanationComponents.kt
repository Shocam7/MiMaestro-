package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ConceptEntry
import com.example.data.model.ExplanationState
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.DateFormat
import java.util.Date

@Composable
fun ConceptIdBadge(
    id: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = id,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ExplanationStatusPill(
    state: ExplanationState,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()

    when (state) {
        is ExplanationState.Loading, is ExplanationState.Streaming -> {
            val pulse = if (reducedMotion) {
                0.85f
            } else {
                rememberInfiniteTransition(label = "stream_pulse").animateFloat(
                    initialValue = 0.45f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(900, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse_alpha"
                ).value
            }
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .size(13.dp)
                            .alpha(pulse)
                    )
                    Text(
                        text = stringResource(
                            if (state is ExplanationState.Streaming) R.string.status_live
                            else R.string.status_generating
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        is ExplanationState.Ready -> {
            val isCached = state.fromCache
            Surface(
                modifier = modifier,
                shape = RoundedCornerShape(50),
                color = if (isCached) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isCached) Icons.Rounded.OfflinePin else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (isCached) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(
                            if (isCached) R.string.status_cached else R.string.status_live
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCached) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }
        }

        else -> Unit
    }
}

@Composable
fun ExplanationBodyContent(
    state: ExplanationState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    fontScale: Float = 1f,
    inkColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(modifier = modifier.fillMaxWidth()) {
        when (state) {
            ExplanationState.Idle, ExplanationState.Loading -> {
                BreathingInkIndicator(
                    label = "Preparing a clear explanation…",
                    modifier = Modifier.padding(bottom = 18.dp)
                )
                ExplanationShimmerSkeleton()
            }

            is ExplanationState.Streaming -> {
                MarkdownExplanationText(
                    markdown = state.text,
                    fontScale = fontScale,
                    inkColor = inkColor
                )
                Spacer(modifier = Modifier.height(16.dp))
                BreathingInkIndicator(label = "Composing…")
            }

            is ExplanationState.Ready -> {
                MarkdownExplanationText(
                    markdown = state.text,
                    fontScale = fontScale,
                    inkColor = inkColor
                )
                Spacer(modifier = Modifier.height(26.dp))
                HorizontalDivider(color = inkColor.copy(alpha = 0.12f))
                Spacer(modifier = Modifier.height(12.dp))
                val formattedDate = DateFormat.getDateInstance(DateFormat.MEDIUM)
                    .format(Date(state.generatedAtMillis))
                Text(
                    text = if (state.fromCache) {
                        "Kept offline · $formattedDate"
                    } else {
                        "Composed & kept · $formattedDate"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = inkColor.copy(alpha = 0.62f)
                )
            }

            is ExplanationState.Error -> {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Could not load explanation",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier.testTag("retry_explanation_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = stringResource(R.string.retry))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplanationShimmerSkeleton() {
    val reducedMotion = rememberReducedMotion()
    val alpha = if (reducedMotion) {
        0.55f
    } else {
        rememberInfiniteTransition(label = "skeleton").animateFloat(
            initialValue = 0.28f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "skeleton_alpha"
        ).value
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SkeletonBar(fraction = 0.48f, heightDp = 16, alpha = alpha)
        Spacer(modifier = Modifier.height(2.dp))
        SkeletonBar(fraction = 1f, heightDp = 12, alpha = alpha)
        SkeletonBar(fraction = 0.92f, heightDp = 12, alpha = alpha)
        SkeletonBar(fraction = 0.78f, heightDp = 12, alpha = alpha)
        Spacer(modifier = Modifier.height(8.dp))
        SkeletonBar(fraction = 0.38f, heightDp = 15, alpha = alpha)
        SkeletonBar(fraction = 0.96f, heightDp = 12, alpha = alpha)
        SkeletonBar(fraction = 0.86f, heightDp = 12, alpha = alpha)
        SkeletonBar(fraction = 0.64f, heightDp = 12, alpha = alpha)
    }
}

@Composable
private fun SkeletonBar(
    fraction: Float,
    heightDp: Int,
    alpha: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(heightDp.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = alpha))
    )
}

@Composable
fun ConceptRowCard(
    entry: ConceptEntry,
    isCached: Boolean,
    showStageAndTopic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusDescription = stringResource(
        if (isCached) R.string.cd_cached_indicator else R.string.cd_uncached_indicator
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .tactilePress(onClick = onClick)
            .testTag("concept_row_${entry.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCached) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.32f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HankoSealIndicator(
                isSaved = isCached,
                modifier = Modifier.semantics { contentDescription = statusDescription }
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConceptIdBadge(id = entry.id)
                    if (showStageAndTopic) {
                        Text(
                            text = "Folio ${entry.stage.toString().padStart(2, '0')} · ${entry.topic}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = entry.concept,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
