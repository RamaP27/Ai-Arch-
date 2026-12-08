package com.example.model

enum class ResumeTemplate(val label: String, val subtitle: String) {
    CLASSIC_SIDEBAR(
        label = "Classic Sidebar",
        subtitle = "Matches your original 2-column slate sidebar PDF layout"
    ),
    ATS_CLEAN(
        label = "ATS Single-Column",
        subtitle = "Clean single-column hierarchy optimized for ATS parsers"
    )
}

enum class ResumePreset(val label: String) {
    TAILORED("JD-Tailored"),
    ORIGINAL("Original PDF")
}

enum class AppDestination(val label: String, val route: String) {
    PREVIEW("Preview", "preview"),
    MATCH("JD Match", "jd_match"),
    EDIT("Edit", "edit"),
    EXPORT("Export", "export")
}

data class SkillGroup(
    val id: String,
    val title: String,
    val items: String
)

data class ResumeBullet(
    val id: String,
    val label: String,
    val text: String
)

data class ExperienceEntry(
    val id: String,
    val role: String,
    val company: String,
    val period: String,
    val bullets: List<ResumeBullet>
)

data class ProjectEntry(
    val id: String,
    val title: String,
    val bullets: List<ResumeBullet>
)

data class EducationEntry(
    val degree: String,
    val institution: String,
    val year: String
)

data class ResumeData(
    val fullName: String,
    val monogram: String,
    val headline: String,
    val location: String,
    val phone: String,
    val email: String,
    val github: String,
    val linkedin: String,
    val profileSummary: String,
    val skillGroups: List<SkillGroup>,
    val education: EducationEntry,
    val certifications: List<String>,
    val experiences: List<ExperienceEntry>,
    val projects: List<ProjectEntry>,
    val footerNote: String
) {
    /** Concatenated lowercase representation for real-time keyword matching. */
    fun toSearchableText(): String = buildString {
        append(headline).append(' ')
        append(profileSummary).append(' ')
        skillGroups.forEach { append(it.title).append(' ').append(it.items).append(' ') }
        experiences.forEach { exp ->
            append(exp.role).append(' ').append(exp.company).append(' ')
            exp.bullets.forEach { append(it.label).append(' ').append(it.text).append(' ') }
        }
        projects.forEach { proj ->
            append(proj.title).append(' ')
            proj.bullets.forEach { append(it.label).append(' ').append(it.text).append(' ') }
        }
        certifications.forEach { append(it).append(' ') }
        append(education.degree).append(' ').append(education.institution)
    }.lowercase()
}

enum class JdCategory(val title: String) {
    MUST_HAVE_AI("Must-Have AI Skills"),
    ENGINEERING("Engineering Requirements"),
    RESPONSIBILITIES("Key Responsibilities"),
    PREFERRED("Preferred Skills")
}

enum class MatchStatus(val label: String) {
    MATCHED("Matched"),
    TRANSFERABLE("Transferable"),
    GAP("Gap")
}

data class JdRequirement(
    val id: String,
    val category: JdCategory,
    val text: String,
    val matchKeywords: List<String>,
    val transferableKeywords: List<String> = emptyList(),
    val evidenceHint: String,
    val suggestedSkillGroupId: String,
    val suggestedSkillToken: String
)

data class EvaluatedRequirement(
    val requirement: JdRequirement,
    val status: MatchStatus,
    val matchedTerms: List<String>,
    val isOptedIn: Boolean
)

data class MatchSummary(
    val overallScore: Int,
    val matchedCount: Int,
    val transferableCount: Int,
    val gapCount: Int,
    val totalCount: Int,
    val evaluated: List<EvaluatedRequirement>
)
