package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ResumePreset
import com.example.viewmodel.ResumeUiState
import com.example.viewmodel.ResumeViewModel

@Composable
fun EditScreen(
    state: ResumeUiState,
    viewModel: ResumeViewModel,
    onShowMessage: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val resume = state.resume
    var expandedSection by remember { mutableStateOf("header") }
    val tailoredMsg = stringResource(R.string.msg_preset_tailored)
    val originalMsg = stringResource(R.string.msg_preset_original)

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
                bottom = contentPadding.calculateBottomPadding() + 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "preset_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            viewModel.switchPreset(ResumePreset.TAILORED)
                            onShowMessage(tailoredMsg)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_tailored_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Tailored", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.switchPreset(ResumePreset.ORIGINAL)
                            onShowMessage(originalMsg)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_original_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Original PDF", maxLines = 1)
                    }
                }
            }

            item(key = "sec_header") {
                CollapsibleEditorCard(
                    title = "Header, Contact & Profile",
                    subtitle = "${resume.fullName} • ${resume.location}",
                    icon = Icons.Outlined.Person,
                    expanded = expandedSection == "header",
                    onToggle = { expandedSection = if (expandedSection == "header") "" else "header" },
                    tag = "edit_section_header"
                ) {
                    OutlinedTextField(
                        value = resume.fullName,
                        onValueChange = { viewModel.updateHeader(fullName = it) },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = resume.headline,
                        onValueChange = { viewModel.updateHeader(headline = it) },
                        label = { Text("Headline / Target Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = resume.profileSummary,
                        onValueChange = { viewModel.updateHeader(profileSummary = it) },
                        label = { Text("Profile Summary") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = resume.location,
                            onValueChange = { viewModel.updateHeader(location = it) },
                            label = { Text("Location") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = resume.phone,
                            onValueChange = { viewModel.updateHeader(phone = it) },
                            label = { Text("Phone") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = resume.email,
                        onValueChange = { viewModel.updateHeader(email = it) },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = resume.github,
                            onValueChange = { viewModel.updateHeader(github = it) },
                            label = { Text("GitHub") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = resume.linkedin,
                            onValueChange = { viewModel.updateHeader(linkedin = it) },
                            label = { Text("LinkedIn") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = resume.footerNote,
                        onValueChange = { viewModel.updateHeader(footerNote = it) },
                        label = { Text("PDF Footer Line") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "sec_skills") {
                CollapsibleEditorCard(
                    title = "Technical Skills",
                    subtitle = "${resume.skillGroups.size} skill categories",
                    icon = Icons.Outlined.Build,
                    expanded = expandedSection == "skills",
                    onToggle = { expandedSection = if (expandedSection == "skills") "" else "skills" },
                    tag = "edit_section_skills"
                ) {
                    resume.skillGroups.forEach { group ->
                        OutlinedTextField(
                            value = group.title,
                            onValueChange = { viewModel.updateSkillGroup(group.id, it, group.items) },
                            label = { Text("Category") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = group.items,
                            onValueChange = { viewModel.updateSkillGroup(group.id, group.title, it) },
                            label = { Text("Skills (comma-separated)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            item(key = "sec_experience") {
                CollapsibleEditorCard(
                    title = "Work Experience",
                    subtitle = "${resume.experiences.size} roles • OpenStreetMap & IBM",
                    icon = Icons.Outlined.WorkOutline,
                    expanded = expandedSection == "experience",
                    onToggle = { expandedSection = if (expandedSection == "experience") "" else "experience" },
                    tag = "edit_section_experience"
                ) {
                    resume.experiences.forEach { exp ->
                        Text(
                            text = "${exp.role} | ${exp.company}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = exp.period,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        exp.bullets.forEach { bullet ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedTextField(
                                        value = bullet.label,
                                        onValueChange = {
                                            viewModel.updateExperienceBullet(exp.id, bullet.id, it, bullet.text)
                                        },
                                        label = { Text("Lead Label") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = bullet.text,
                                        onValueChange = {
                                            viewModel.updateExperienceBullet(exp.id, bullet.id, bullet.label, it)
                                        },
                                        label = { Text("Bullet Text") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (exp.bullets.size > 1) {
                                    IconButton(
                                        onClick = { viewModel.deleteExperienceBullet(exp.id, bullet.id) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = stringResource(R.string.cd_delete_item),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                        TextButton(
                            onClick = { viewModel.addExperienceBullet(exp.id) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Add bullet")
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            item(key = "sec_projects") {
                CollapsibleEditorCard(
                    title = "Selected Projects & Impact",
                    subtitle = "${resume.projects.size} projects",
                    icon = Icons.Outlined.RocketLaunch,
                    expanded = expandedSection == "projects",
                    onToggle = { expandedSection = if (expandedSection == "projects") "" else "projects" },
                    tag = "edit_section_projects"
                ) {
                    resume.projects.forEach { proj ->
                        Text(
                            text = proj.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        proj.bullets.forEach { bullet ->
                            OutlinedTextField(
                                value = bullet.label,
                                onValueChange = {
                                    viewModel.updateProjectBullet(proj.id, bullet.id, it, bullet.text)
                                },
                                label = { Text("Lead Label") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = bullet.text,
                                onValueChange = {
                                    viewModel.updateProjectBullet(proj.id, bullet.id, bullet.label, it)
                                },
                                label = { Text("Bullet Description") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            item(key = "sec_education") {
                CollapsibleEditorCard(
                    title = "Education & Certifications",
                    subtitle = "${resume.education.institution} • ${resume.certifications.size} certs",
                    icon = Icons.Outlined.School,
                    expanded = expandedSection == "education",
                    onToggle = { expandedSection = if (expandedSection == "education") "" else "education" },
                    tag = "edit_section_education"
                ) {
                    OutlinedTextField(
                        value = resume.education.degree,
                        onValueChange = {
                            viewModel.updateEducation(it, resume.education.institution, resume.education.year)
                        },
                        label = { Text("Degree") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = resume.education.institution,
                            onValueChange = {
                                viewModel.updateEducation(resume.education.degree, it, resume.education.year)
                            },
                            label = { Text("Institution") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = resume.education.year,
                            onValueChange = {
                                viewModel.updateEducation(resume.education.degree, resume.education.institution, it)
                            },
                            label = { Text("Year") },
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Certifications",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    resume.certifications.forEachIndexed { idx, cert ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = cert,
                                onValueChange = { viewModel.updateCertification(idx, it) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (resume.certifications.size > 1) {
                                IconButton(onClick = { viewModel.removeCertification(idx) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = stringResource(R.string.cd_delete_item),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                    TextButton(
                        onClick = { viewModel.addCertification() },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Add certification")
                    }
                }
            }
        }
    }
}

@Composable
private fun CollapsibleEditorCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    tag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = stringResource(R.string.cd_edit_section),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(2.dp))
                    content()
                }
            }
        }
    }
}
