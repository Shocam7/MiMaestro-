package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ActiveConceptSheet
import com.example.data.model.ExplanationState
import com.example.ui.theme.ReaderSageBg
import com.example.ui.theme.ReaderSageInk
import com.example.ui.theme.ReaderSepiaBg
import com.example.ui.theme.ReaderSepiaInk
import com.example.ui.theme.ReaderWashiBg
import com.example.ui.theme.ReaderWashiInk

private enum class PaperMood(val label: String) {
    SYSTEM("Auto"),
    WASHI("Washi"),
    SAGE("Sage"),
    SEPIA("Sepia")
}

@Composable
fun ConceptReaderScreen(
    sheet: ActiveConceptSheet,
    onBack: () -> Unit,
    onRegenerate: () -> Unit,
    onRetry: () -> Unit,
    onOpenRandom: () -> Unit
) {
    BackHandler(onBack = onBack)

    val concept = sheet.concept
    val scrollState = rememberScrollState()
    val darkTheme = isSystemInDarkTheme()

    var paperMood by remember { mutableStateOf(PaperMood.SYSTEM) }
    var fontScale by remember { mutableFloatStateOf(1f) }

    val targetPaperBg = when (paperMood) {
        PaperMood.SYSTEM -> MaterialTheme.colorScheme.background
        PaperMood.WASHI -> ReaderWashiBg
        PaperMood.SAGE -> ReaderSageBg
        PaperMood.SEPIA -> ReaderSepiaBg
    }
    val targetInkColor = when (paperMood) {
        PaperMood.SYSTEM -> MaterialTheme.colorScheme.onBackground
        PaperMood.WASHI -> ReaderWashiInk
        PaperMood.SAGE -> ReaderSageInk
        PaperMood.SEPIA -> ReaderSepiaInk
    }

    val paperBg by animateColorAsState(
        targetValue = targetPaperBg,
        animationSpec = tween(320),
        label = "reader_paper_bg"
    )
    val inkColor by animateColorAsState(
        targetValue = targetInkColor,
        animationSpec = tween(320),
        label = "reader_ink_color"
    )
    val mutedInk = inkColor.copy(alpha = 0.64f)

    val scrollProgress = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg)
            .statusBarsPadding()
    ) {
        // Scroll-driven hairline ink reading progress thread
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(inkColor.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(scrollProgress)
                    .height(2.5.dp)
                    .background(MaterialTheme.colorScheme.secondary)
            )
        }

        // Whisper-quiet Top Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("reader_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = inkColor
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = "FOLIO ${concept.stage.toString().padStart(2, '0')} · ${concept.topic.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = concept.stageTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (sheet.state is ExplanationState.Ready) {
                IconButton(
                    onClick = onRegenerate,
                    modifier = Modifier.testTag("reader_regenerate_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_regenerate),
                        tint = mutedInk
                    )
                }
            }
        }

        // Generous Editorial Reading Scroll
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ConceptIdBadge(id = concept.id)
                    ExplanationStatusPill(state = sheet.state)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = concept.concept,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 42.sp
                    ),
                    color = inkColor
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Delicate double botanical hairline
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(1.5.dp)
                            .background(inkColor.copy(alpha = 0.22f))
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                ExplanationBodyContent(
                    state = sheet.state,
                    onRetry = onRetry,
                    fontScale = fontScale,
                    inkColor = inkColor
                )

                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        // Sanctuary Bottom Comfort Bar (Paper Mood + Font Size + Draw Random)
        Surface(
            color = paperBg.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, inkColor.copy(alpha = 0.09f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Paper Mood swatches + Font comfort stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaperMoodSwatch(
                        color = if (darkTheme) Color(0xFF1F2622) else ReaderWashiBg,
                        selected = paperMood == PaperMood.SYSTEM || paperMood == PaperMood.WASHI,
                        label = "Washi paper mood",
                        onClick = {
                            paperMood = if (paperMood == PaperMood.WASHI) PaperMood.SYSTEM else PaperMood.WASHI
                        }
                    )
                    PaperMoodSwatch(
                        color = ReaderSageBg,
                        selected = paperMood == PaperMood.SAGE,
                        label = "Sage mist paper mood",
                        onClick = { paperMood = PaperMood.SAGE }
                    )
                    PaperMoodSwatch(
                        color = ReaderSepiaBg,
                        selected = paperMood == PaperMood.SEPIA,
                        label = "Warm sepia paper mood",
                        onClick = { paperMood = PaperMood.SEPIA }
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Tactile Font-Scale Stepper
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = inkColor.copy(alpha = 0.06f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { fontScale = (fontScale - 0.1f).coerceAtLeast(0.85f) }
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = "Decrease reading text size"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "A-",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = inkColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { fontScale = (fontScale + 0.1f).coerceAtMost(1.35f) }
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = "Increase reading text size"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "A+",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = inkColor
                                )
                            }
                        }
                    }
                }

                // Draw Random Insight pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .tactilePress(
                            onClick = {
                                onBack()
                                onOpenRandom()
                            }
                        )
                        .testTag("reader_random_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Random",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaperMoodSwatch(
    color: Color,
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label }
    )
}
