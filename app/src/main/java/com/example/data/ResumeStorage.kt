package com.example.data

import android.content.Context
import com.example.model.EducationEntry
import com.example.model.ExperienceEntry
import com.example.model.ProjectEntry
import com.example.model.ResumeBullet
import com.example.model.ResumeData
import com.example.model.ResumePreset
import com.example.model.ResumeTemplate
import com.example.model.SkillGroup
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class PersistedStudioState(
    val resume: ResumeData,
    val template: ResumeTemplate,
    val preset: ResumePreset,
    val optedInRequirementIds: Set<String>
)

class ResumeStorage(context: Context) {
    private val stateFile = File(context.filesDir, "resume_studio_state_v1.json")

    fun load(): PersistedStudioState? {
        if (!stateFile.exists()) return null
        return runCatching {
            val root = JSONObject(stateFile.readText())
            val template = ResumeTemplate.entries.firstOrNull {
                it.name == root.optString("template")
            } ?: ResumeTemplate.CLASSIC_SIDEBAR
            val preset = ResumePreset.entries.firstOrNull {
                it.name == root.optString("preset")
            } ?: ResumePreset.TAILORED
            val optedInArr = root.optJSONArray("optedIn") ?: JSONArray()
            val optedIn = buildSet {
                for (i in 0 until optedInArr.length()) {
                    add(optedInArr.getString(i))
                }
            }
            PersistedStudioState(
                resume = decodeResume(root.getJSONObject("resume")),
                template = template,
                preset = preset,
                optedInRequirementIds = optedIn
            )
        }.getOrNull()
    }

    fun save(state: PersistedStudioState) {
        runCatching {
            val root = JSONObject().apply {
                put("template", state.template.name)
                put("preset", state.preset.name)
                put("optedIn", JSONArray(state.optedInRequirementIds.toList()))
                put("resume", encodeResume(state.resume))
            }
            stateFile.writeText(root.toString(2))
        }
    }

    private fun encodeResume(r: ResumeData): JSONObject = JSONObject().apply {
        put("fullName", r.fullName)
        put("monogram", r.monogram)
        put("headline", r.headline)
        put("location", r.location)
        put("phone", r.phone)
        put("email", r.email)
        put("github", r.github)
        put("linkedin", r.linkedin)
        put("profileSummary", r.profileSummary)
        put("footerNote", r.footerNote)
        put("education", JSONObject().apply {
            put("degree", r.education.degree)
            put("institution", r.education.institution)
            put("year", r.education.year)
        })
        put("certifications", JSONArray(r.certifications))
        put("skillGroups", JSONArray().apply {
            r.skillGroups.forEach { sg ->
                put(JSONObject().apply {
                    put("id", sg.id)
                    put("title", sg.title)
                    put("items", sg.items)
                })
            }
        })
        put("experiences", JSONArray().apply {
            r.experiences.forEach { exp ->
                put(JSONObject().apply {
                    put("id", exp.id)
                    put("role", exp.role)
                    put("company", exp.company)
                    put("period", exp.period)
                    put("bullets", encodeBullets(exp.bullets))
                })
            }
        })
        put("projects", JSONArray().apply {
            r.projects.forEach { proj ->
                put(JSONObject().apply {
                    put("id", proj.id)
                    put("title", proj.title)
                    put("bullets", encodeBullets(proj.bullets))
                })
            }
        })
    }

    private fun encodeBullets(bullets: List<ResumeBullet>): JSONArray = JSONArray().apply {
        bullets.forEach { b ->
            put(JSONObject().apply {
                put("id", b.id)
                put("label", b.label)
                put("text", b.text)
            })
        }
    }

    private fun decodeResume(o: JSONObject): ResumeData {
        val eduObj = o.getJSONObject("education")
        val certsArr = o.getJSONArray("certifications")
        val skillsArr = o.getJSONArray("skillGroups")
        val expArr = o.getJSONArray("experiences")
        val projArr = o.getJSONArray("projects")

        return ResumeData(
            fullName = o.getString("fullName"),
            monogram = o.optString("monogram", "RP"),
            headline = o.getString("headline"),
            location = o.getString("location"),
            phone = o.getString("phone"),
            email = o.getString("email"),
            github = o.getString("github"),
            linkedin = o.getString("linkedin"),
            profileSummary = o.getString("profileSummary"),
            footerNote = o.optString("footerNote", "Rama P — Resume Page 1 of 1"),
            education = EducationEntry(
                degree = eduObj.getString("degree"),
                institution = eduObj.getString("institution"),
                year = eduObj.getString("year")
            ),
            certifications = List(certsArr.length()) { certsArr.getString(it) },
            skillGroups = List(skillsArr.length()) { i ->
                val s = skillsArr.getJSONObject(i)
                SkillGroup(s.getString("id"), s.getString("title"), s.getString("items"))
            },
            experiences = List(expArr.length()) { i ->
                val e = expArr.getJSONObject(i)
                ExperienceEntry(
                    id = e.getString("id"),
                    role = e.getString("role"),
                    company = e.getString("company"),
                    period = e.getString("period"),
                    bullets = decodeBullets(e.getJSONArray("bullets"))
                )
            },
            projects = List(projArr.length()) { i ->
                val p = projArr.getJSONObject(i)
                ProjectEntry(
                    id = p.getString("id"),
                    title = p.getString("title"),
                    bullets = decodeBullets(p.getJSONArray("bullets"))
                )
            }
        )
    }

    private fun decodeBullets(arr: JSONArray): List<ResumeBullet> = List(arr.length()) { i ->
        val b = arr.getJSONObject(i)
        ResumeBullet(b.getString("id"), b.getString("label"), b.getString("text"))
    }
}
