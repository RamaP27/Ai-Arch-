package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.JdAnalyzer
import com.example.data.PersistedStudioState
import com.example.data.ResumePresets
import com.example.data.ResumeStorage
import com.example.model.AppDestination
import com.example.model.JdCategory
import com.example.model.JdRequirement
import com.example.model.MatchSummary
import com.example.model.ResumeBullet
import com.example.model.ResumeData
import com.example.model.ResumePreset
import com.example.model.ResumeTemplate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class ResumeUiState(
    val resume: ResumeData,
    val template: ResumeTemplate = ResumeTemplate.CLASSIC_SIDEBAR,
    val preset: ResumePreset = ResumePreset.TAILORED,
    val currentDestination: AppDestination = AppDestination.PREVIEW,
    val highlightKeywords: Boolean = false,
    val previewScale: Float = 1f,
    val selectedJdCategory: JdCategory? = null,
    val optedInRequirementIds: Set<String> = emptySet(),
    val matchSummary: MatchSummary,
    val isExporting: Boolean = false
)

class ResumeViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = ResumeStorage(application)

    private val _uiState: MutableStateFlow<ResumeUiState>
    val uiState: StateFlow<ResumeUiState>

    init {
        val loaded = storage.load()
        val initialResume = loaded?.resume ?: ResumePresets.tailoredResume()
        val initialOptedIn = loaded?.optedInRequirementIds ?: emptySet()
        _uiState = MutableStateFlow(
            ResumeUiState(
                resume = initialResume,
                template = loaded?.template ?: ResumeTemplate.CLASSIC_SIDEBAR,
                preset = loaded?.preset ?: ResumePreset.TAILORED,
                optedInRequirementIds = initialOptedIn,
                matchSummary = JdAnalyzer.evaluate(initialResume, initialOptedIn)
            )
        )
        uiState = _uiState.asStateFlow()
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun selectTemplate(template: ResumeTemplate) {
        _uiState.update { it.copy(template = template) }
        persistCurrent()
    }

    fun switchPreset(preset: ResumePreset) {
        val freshResume = when (preset) {
            ResumePreset.TAILORED -> ResumePresets.tailoredResume()
            ResumePreset.ORIGINAL -> ResumePresets.originalResume()
        }
        val clearedOptIns = emptySet<String>()
        _uiState.update {
            it.copy(
                resume = freshResume,
                preset = preset,
                optedInRequirementIds = clearedOptIns,
                matchSummary = JdAnalyzer.evaluate(freshResume, clearedOptIns)
            )
        }
        persistCurrent()
    }

    fun toggleHighlightKeywords() {
        _uiState.update { it.copy(highlightKeywords = !it.highlightKeywords) }
    }

    fun adjustPreviewScale(delta: Float) {
        _uiState.update {
            val next = (it.previewScale + delta).coerceIn(0.85f, 1.45f)
            it.copy(previewScale = next)
        }
    }

    fun resetPreviewScale() {
        _uiState.update { it.copy(previewScale = 1f) }
    }

    fun selectJdCategory(category: JdCategory?) {
        _uiState.update { it.copy(selectedJdCategory = category) }
    }

    fun setExporting(exporting: Boolean) {
        _uiState.update { it.copy(isExporting = exporting) }
    }

    /**
     * Allows Rama P to explicitly confirm and add (or remove) a JD skill token
     * so unverified skills are NEVER auto-fabricated.
     */
    fun toggleRequirementOptIn(req: JdRequirement) {
        _uiState.update { state ->
            val currentlyOpted = state.optedInRequirementIds.contains(req.id)
            val newOpted = if (currentlyOpted) {
                state.optedInRequirementIds - req.id
            } else {
                state.optedInRequirementIds + req.id
            }

            val updatedGroups = state.resume.skillGroups.map { group ->
                val isTarget = group.id == req.suggestedSkillGroupId ||
                    (state.resume.skillGroups.none { it.id == req.suggestedSkillGroupId } && group == state.resume.skillGroups.first())
                if (!isTarget) {
                    group
                } else {
                    val token = req.suggestedSkillToken
                    val updatedItems = if (!currentlyOpted) {
                        if (group.items.contains(token, ignoreCase = true)) group.items
                        else "${group.items.trimEnd(',', ' ')}, $token"
                    } else {
                        group.items
                            .replace(", $token", "", ignoreCase = true)
                            .replace("$token, ", "", ignoreCase = true)
                            .replace(token, "", ignoreCase = true)
                            .trim(',', ' ')
                    }
                    group.copy(items = updatedItems)
                }
            }

            val updatedResume = state.resume.copy(skillGroups = updatedGroups)
            state.copy(
                resume = updatedResume,
                optedInRequirementIds = newOpted,
                matchSummary = JdAnalyzer.evaluate(updatedResume, newOpted)
            )
        }
        persistCurrent()
    }

    fun updateHeader(
        fullName: String? = null,
        headline: String? = null,
        location: String? = null,
        phone: String? = null,
        email: String? = null,
        github: String? = null,
        linkedin: String? = null,
        profileSummary: String? = null,
        footerNote: String? = null
    ) {
        mutateResume { r ->
            r.copy(
                fullName = fullName ?: r.fullName,
                headline = headline ?: r.headline,
                location = location ?: r.location,
                phone = phone ?: r.phone,
                email = email ?: r.email,
                github = github ?: r.github,
                linkedin = linkedin ?: r.linkedin,
                profileSummary = profileSummary ?: r.profileSummary,
                footerNote = footerNote ?: r.footerNote
            )
        }
    }

    fun updateSkillGroup(id: String, title: String, items: String) {
        mutateResume { r ->
            r.copy(skillGroups = r.skillGroups.map { sg ->
                if (sg.id == id) sg.copy(title = title, items = items) else sg
            })
        }
    }

    fun updateExperienceBullet(expId: String, bulletId: String, label: String, text: String) {
        mutateResume { r ->
            r.copy(experiences = r.experiences.map { exp ->
                if (exp.id != expId) exp
                else exp.copy(bullets = exp.bullets.map { b ->
                    if (b.id == bulletId) b.copy(label = label, text = text) else b
                })
            })
        }
    }

    fun addExperienceBullet(expId: String) {
        mutateResume { r ->
            r.copy(experiences = r.experiences.map { exp ->
                if (exp.id != expId) exp
                else exp.copy(
                    bullets = exp.bullets + ResumeBullet(
                        id = "b_${UUID.randomUUID().toString().take(6)}",
                        label = "Key Impact",
                        text = "Describe measurable architecture or delivery outcome."
                    )
                )
            })
        }
    }

    fun deleteExperienceBullet(expId: String, bulletId: String) {
        mutateResume { r ->
            r.copy(experiences = r.experiences.map { exp ->
                if (exp.id != expId) exp
                else exp.copy(bullets = exp.bullets.filterNot { it.id == bulletId })
            })
        }
    }

    fun updateProjectBullet(projectId: String, bulletId: String, label: String, text: String) {
        mutateResume { r ->
            r.copy(projects = r.projects.map { proj ->
                if (proj.id != projectId) proj
                else proj.copy(bullets = proj.bullets.map { b ->
                    if (b.id == bulletId) b.copy(label = label, text = text) else b
                })
            })
        }
    }

    fun updateEducation(degree: String, institution: String, year: String) {
        mutateResume { r ->
            r.copy(education = r.education.copy(degree = degree, institution = institution, year = year))
        }
    }

    fun updateCertification(index: Int, value: String) {
        mutateResume { r ->
            val mutable = r.certifications.toMutableList()
            if (index in mutable.indices) mutable[index] = value
            r.copy(certifications = mutable)
        }
    }

    fun addCertification() {
        mutateResume { r ->
            r.copy(certifications = r.certifications + "New Certification (Year)")
        }
    }

    fun removeCertification(index: Int) {
        mutateResume { r ->
            r.copy(certifications = r.certifications.filterIndexed { i, _ -> i != index })
        }
    }

    private fun mutateResume(transform: (ResumeData) -> ResumeData) {
        _uiState.update { state ->
            val updated = transform(state.resume)
            state.copy(
                resume = updated,
                matchSummary = JdAnalyzer.evaluate(updated, state.optedInRequirementIds)
            )
        }
        persistCurrent()
    }

    private fun persistCurrent() {
        val s = _uiState.value
        storage.save(
            PersistedStudioState(
                resume = s.resume,
                template = s.template,
                preset = s.preset,
                optedInRequirementIds = s.optedInRequirementIds
            )
        )
    }
}
