package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ViewSidebar
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ResumePreset
import com.example.model.ResumeTemplate
import com.example.ui.components.ResumeSheet
import com.example.viewmodel.ResumeUiState

@Composable
fun PreviewScreen(
    state: ResumeUiState,
    onSelectTemplate: (ResumeTemplate) -> Unit,
    onSwitchPreset: (ResumePreset) -> Unit,
    onToggleHighlight: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetZoom: () -> Unit,
    onOpenJdMatch: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        // Compact control ribbon above the studio mat
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("template_segmented_row")
                    ) {
                        ResumeTemplate.entries.forEachIndexed { index, tmpl ->
                            SegmentedButton(
                                selected = state.template == tmpl,
                                onClick = { onSelectTemplate(tmpl) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ResumeTemplate.entries.size
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (tmpl == ResumeTemplate.CLASSIC_SIDEBAR) {
                                            Icons.Outlined.ViewSidebar
                                        } else {
                                            Icons.Outlined.Description
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("template_${tmpl.name.lowercase()}")
                            ) {
                                Text(
                                    text = if (tmpl == ResumeTemplate.CLASSIC_SIDEBAR) "Sidebar" else "ATS Clean",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Live JD score badge pill — taps straight to JD Match screen
                    Surface(
                        onClick = onOpenJdMatch,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.testTag("score_badge_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${state.matchSummary.overallScore}% JD",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Secondary controls row: Preset toggle + Keyword Highlight + Zoom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = state.preset == ResumePreset.TAILORED,
                        onClick = { onSwitchPreset(ResumePreset.TAILORED) },
                        label = { Text(stringResource(R.string.mode_tailored)) },
                        modifier = Modifier.testTag("preset_tailored_chip")
                    )
                    FilterChip(
                        selected = state.preset == ResumePreset.ORIGINAL,
                        onClick = { onSwitchPreset(ResumePreset.ORIGINAL) },
                        label = { Text(stringResource(R.string.mode_original)) },
                        modifier = Modifier.testTag("preset_original_chip")
                    )
                    FilterChip(
                        selected = state.highlightKeywords,
                        onClick = onToggleHighlight,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Keywords") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("highlight_keywords_chip")
                    )
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onZoomOut,
                        modifier = Modifier.testTag("zoom_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomOut,
                            contentDescription = stringResource(R.string.cd_zoom_out),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "${(state.previewScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(
                        onClick = onZoomIn,
                        modifier = Modifier.testTag("zoom_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomIn,
                            contentDescription = stringResource(R.string.cd_zoom_in),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (state.previewScale != 1f) {
                        IconButton(
                            onClick = onResetZoom,
                            modifier = Modifier.testTag("zoom_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(R.string.cd_reset_zoom),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Studio Mat Canvas holding the A4 Resume Sheet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(verticalScroll)
                .horizontalScroll(horizontalScroll)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ResumeSheet(
                    resume = state.resume,
                    template = state.template,
                    highlightKeywords = state.highlightKeywords,
                    scale = state.previewScale,
                    modifier = Modifier.testTag("resume_preview_sheet")
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (state.preset == ResumePreset.TAILORED) {
                        "A4 Print Preview • Tailored faithfully to pasted JD (0 fabricated claims)"
                    } else {
                        "A4 Print Preview • Original attached PDF verbatim"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(80.dp))
            }
        }
    }
}
