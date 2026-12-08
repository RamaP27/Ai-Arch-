package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EvaluatedRequirement
import com.example.model.JdCategory
import com.example.model.JdRequirement
import com.example.model.MatchStatus
import com.example.model.MatchSummary
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberStatus
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseOnContainer
import com.example.ui.theme.RoseStatus
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealOnContainer
import com.example.viewmodel.ResumeUiState

@Composable
fun JdMatchScreen(
    state: ResumeUiState,
    onSelectCategory: (JdCategory?) -> Unit,
    onToggleOptIn: (JdRequirement) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val summary = state.matchSummary
    val filteredItems = if (state.selectedJdCategory == null) {
        summary.evaluated
    } else {
        summary.evaluated.filter { it.requirement.category == state.selectedJdCategory }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "score_hero") {
                MatchHeroCard(summary = summary)
            }

            item(key = "integrity_banner") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Honest tailoring active: Unverified JD skills (like FastAPI, LangGraph, or pgvector) are never added automatically. Tap \"I have this\" on any requirement below to confirm and inject it into your Skills & PDF.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            item(key = "category_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.selectedJdCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All (${summary.totalCount})") },
                        modifier = Modifier.testTag("jd_filter_all")
                    )
                    JdCategory.entries.forEach { cat ->
                        val count = summary.evaluated.count { it.requirement.category == cat }
                        FilterChip(
                            selected = state.selectedJdCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = {
                                val shortName = when (cat) {
                                    JdCategory.MUST_HAVE_AI -> "AI Skills"
                                    JdCategory.ENGINEERING -> "Engineering"
                                    JdCategory.RESPONSIBILITIES -> "Responsibilities"
                                    JdCategory.PREFERRED -> "Preferred"
                                }
                                Text("$shortName ($count)")
                            },
                            modifier = Modifier.testTag("jd_filter_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            items(filteredItems, key = { it.requirement.id }) { item ->
                RequirementCard(
                    item = item,
                    onToggleOptIn = { onToggleOptIn(item.requirement) }
                )
            }
        }
    }
}

@Composable
private fun MatchHeroCard(summary: MatchSummary) {
    val animatedSweep by animateFloatAsState(
        targetValue = (summary.overallScore / 100f) * 360f,
        animationSpec = tween(durationMillis = 650),
        label = "match_ring_sweep"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val ringColor = when {
        summary.overallScore >= 70 -> TealAccent
        summary.overallScore >= 45 -> AmberStatus
        else -> RoseStatus
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("jd_score_hero_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f
                    )
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${summary.overallScore}%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "WEIGHTED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ATS Job Fit Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "AI / Backend Python Engineer JD",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniStatPill("${summary.matchedCount} Match", TealContainer, TealOnContainer)
                    MiniStatPill("${summary.transferableCount} Adj", AmberContainer, AmberOnContainer)
                    MiniStatPill("${summary.gapCount} Gap", RoseContainer, RoseOnContainer)
                }
            }
        }
    }
}

@Composable
private fun MiniStatPill(label: String, bg: Color, fg: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun RequirementCard(
    item: EvaluatedRequirement,
    onToggleOptIn: () -> Unit
) {
    val (badgeBg, badgeFg, icon) = when (item.status) {
        MatchStatus.MATCHED -> Triple(TealContainer, TealOnContainer, Icons.Rounded.CheckCircle)
        MatchStatus.TRANSFERABLE -> Triple(AmberContainer, AmberOnContainer, Icons.Rounded.SwapHoriz)
        MatchStatus.GAP -> Triple(RoseContainer, RoseOnContainer, Icons.Rounded.RadioButtonUnchecked)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("jd_req_${item.requirement.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.requirement.category.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = badgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (item.isOptedIn) "Added" else item.status.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeFg
                        )
                    }
                }
            }

            Text(
                text = item.requirement.text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = item.requirement.evidenceHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (item.matchedTerms.isNotEmpty()) {
                Text(
                    text = "Detected: ${item.matchedTerms.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TealAccent
                )
            }

            if (item.status != MatchStatus.MATCHED || item.isOptedIn || item.requirement.id in setOf("eng_python", "eng_postgres", "eng_k8s", "eng_otel", "ai_rag", "ai_llm_prod")) {
                Spacer(Modifier.height(2.dp))
                OutlinedButton(
                    onClick = onToggleOptIn,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("opt_in_${item.requirement.id}")
                ) {
                    Icon(
                        imageVector = if (item.isOptedIn) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (item.isOptedIn) {
                            "Added: ${item.requirement.suggestedSkillToken} (Tap to remove)"
                        } else {
                            "I have this — Add \"${item.requirement.suggestedSkillToken}\""
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
