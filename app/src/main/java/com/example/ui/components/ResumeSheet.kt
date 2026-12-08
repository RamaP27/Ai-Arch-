package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JdAnalyzer
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.KeywordHighlightBg
import com.example.ui.theme.KeywordHighlightFg
import com.example.ui.theme.SlateAvatar
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SlatePrimary
import com.example.ui.theme.SlateSecondary
import com.example.ui.theme.SlateSidebar
import com.example.ui.theme.SlateSubtle
import com.example.ui.theme.TealAccent

@Composable
fun ResumeSheet(
    resume: ResumeData,
    template: ResumeTemplate,
    highlightKeywords: Boolean,
    scale: Float,
    modifier: Modifier = Modifier
) {
    val keywords = remember { JdAnalyzer.highlightKeywords }
    // Always render the resume paper itself as crisp white print sheet regardless of dark app chrome
    Surface(
        modifier = modifier.width((396f * scale).dp),
        shape = RoundedCornerShape(4.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
        when (template) {
            ResumeTemplate.CLASSIC_SIDEBAR -> ClassicSidebarSheet(
                resume = resume,
                highlightKeywords = highlightKeywords,
                keywords = keywords,
                scale = scale
            )
            ResumeTemplate.ATS_CLEAN -> AtsSingleColumnSheet(
                resume = resume,
                highlightKeywords = highlightKeywords,
                keywords = keywords,
                scale = scale
            )
        }
    }
}

@Composable
private fun ClassicSidebarSheet(
    resume: ResumeData,
    highlightKeywords: Boolean,
    keywords: List<String>,
    scale: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding((14f * scale).dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Slate Sidebar — faithful to Rama P's original PDF
            Column(
                modifier = Modifier
                    .weight(0.325f)
                    .fillMaxHeight()
                    .background(SlateSidebar)
                    .padding(horizontal = (9f * scale).dp, vertical = (12f * scale).dp)
            ) {
                Box(
                    modifier = Modifier
                        .size((38f * scale).dp)
                        .clip(CircleShape)
                        .background(SlateAvatar)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = resume.monogram.ifBlank { "RP" },
                        color = Color.White,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (13.5f * scale).sp
                    )
                }

                Spacer(Modifier.height((12f * scale).dp))
                SidebarHeading("CONTACT", scale)
                Spacer(Modifier.height((4f * scale).dp))
                ContactLine(Icons.Outlined.LocationOn, resume.location, scale)
                ContactLine(Icons.Outlined.Phone, resume.phone, scale)
                ContactLine(Icons.Outlined.Email, resume.email, scale)
                ContactLine(Icons.Outlined.Code, resume.github, scale)
                ContactLine(Icons.Outlined.Link, resume.linkedin, scale)

                Spacer(Modifier.height((10f * scale).dp))
                SidebarHeading("SKILLS", scale)
                Spacer(Modifier.height((4f * scale).dp))
                resume.skillGroups.forEach { group ->
                    Text(
                        text = group.title,
                        color = SlatePrimary,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (5.8f * scale).sp,
                        lineHeight = (7.4f * scale).sp
                    )
                    Text(
                        text = buildHighlightedText(group.items, highlightKeywords, keywords),
                        color = SlateSecondary,
                        fontFamily = BodyFontFamily,
                        fontSize = (5.4f * scale).sp,
                        lineHeight = (7.1f * scale).sp
                    )
                    Spacer(Modifier.height((4.5f * scale).dp))
                }

                Spacer(Modifier.height((6f * scale).dp))
                SidebarHeading("EDUCATION", scale)
                Spacer(Modifier.height((3.5f * scale).dp))
                Text(
                    text = resume.education.degree,
                    color = SlatePrimary,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (5.8f * scale).sp,
                    lineHeight = (7.4f * scale).sp
                )
                Text(
                    text = "${resume.education.institution} | ${resume.education.year}",
                    color = SlateSecondary,
                    fontFamily = BodyFontFamily,
                    fontSize = (5.4f * scale).sp,
                    lineHeight = (7.0f * scale).sp
                )

                Spacer(Modifier.height((9f * scale).dp))
                SidebarHeading("CERTIFICATIONS", scale)
                Spacer(Modifier.height((3.5f * scale).dp))
                resume.certifications.forEach { cert ->
                    Text(
                        text = "• $cert",
                        color = SlateSecondary,
                        fontFamily = BodyFontFamily,
                        fontSize = (5.3f * scale).sp,
                        lineHeight = (7.0f * scale).sp
                    )
                    Spacer(Modifier.height((2.2f * scale).dp))
                }
            }

            Spacer(Modifier.width((12f * scale).dp))

            // Right Main Content Column
            Column(
                modifier = Modifier
                    .weight(0.675f)
                    .padding(top = (4f * scale).dp)
            ) {
                Text(
                    text = resume.fullName,
                    color = SlateInk,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (18f * scale).sp,
                    letterSpacing = (0.8f * scale).sp
                )
                Spacer(Modifier.height((2f * scale).dp))
                Text(
                    text = buildHighlightedText(resume.headline.uppercase(), highlightKeywords, keywords),
                    color = SlateMuted,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (6.3f * scale).sp,
                    lineHeight = (8.4f * scale).sp,
                    letterSpacing = (0.45f * scale).sp
                )
                Spacer(Modifier.height((6f * scale).dp))
                HorizontalDivider(thickness = (0.8f * scale).dp, color = SlateSubtle)
                Spacer(Modifier.height((8f * scale).dp))

                MainSectionHeading("PROFILE", scale)
                Spacer(Modifier.height((3f * scale).dp))
                Text(
                    text = buildHighlightedText(resume.profileSummary, highlightKeywords, keywords),
                    color = SlatePrimary,
                    fontFamily = BodyFontFamily,
                    fontSize = (5.7f * scale).sp,
                    lineHeight = (7.8f * scale).sp
                )

                Spacer(Modifier.height((9f * scale).dp))
                MainSectionHeading("EXPERIENCE", scale)
                Spacer(Modifier.height((4f * scale).dp))

                resume.experiences.forEach { exp ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${exp.role} | ${exp.company}",
                            color = SlateInk,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (6.3f * scale).sp,
                            lineHeight = (8.0f * scale).sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width((4f * scale).dp))
                        Text(
                            text = exp.period,
                            color = SlateMuted,
                            fontFamily = BodyFontFamily,
                            fontSize = (5.4f * scale).sp,
                            lineHeight = (7.4f * scale).sp
                        )
                    }
                    Spacer(Modifier.height((2f * scale).dp))
                    exp.bullets.forEach { bullet ->
                        ResumeBulletRow(bullet.label, bullet.text, highlightKeywords, keywords, scale)
                    }
                    Spacer(Modifier.height((5.5f * scale).dp))
                }

                Spacer(Modifier.height((3f * scale).dp))
                MainSectionHeading("SELECTED PROJECTS & IMPACT", scale)
                Spacer(Modifier.height((4f * scale).dp))

                resume.projects.forEach { proj ->
                    Text(
                        text = buildHighlightedText(proj.title, highlightKeywords, keywords),
                        color = SlateInk,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (6.2f * scale).sp,
                        lineHeight = (7.9f * scale).sp
                    )
                    Spacer(Modifier.height((1.5f * scale).dp))
                    proj.bullets.forEach { bullet ->
                        ResumeBulletRow(bullet.label, bullet.text, highlightKeywords, keywords, scale)
                    }
                    Spacer(Modifier.height((4.5f * scale).dp))
                }
            }
        }

        Spacer(Modifier.height((6f * scale).dp))
        Text(
            text = resume.footerNote,
            color = SlateMuted,
            fontFamily = BodyFontFamily,
            fontSize = (5.6f * scale).sp
        )
    }
}

@Composable
private fun AtsSingleColumnSheet(
    resume: ResumeData,
    highlightKeywords: Boolean,
    keywords: List<String>,
    scale: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = (20f * scale).dp, vertical = (18f * scale).dp)
    ) {
        Text(
            text = resume.fullName,
            color = SlateInk,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (17f * scale).sp,
            letterSpacing = (0.5f * scale).sp
        )
        Text(
            text = buildHighlightedText(resume.headline, highlightKeywords, keywords),
            color = TealAccent,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (6.6f * scale).sp,
            lineHeight = (8.8f * scale).sp
        )
        Spacer(Modifier.height((3f * scale).dp))
        Text(
            text = "${resume.location}  •  ${resume.phone}  •  ${resume.email}  •  ${resume.github}  •  ${resume.linkedin}",
            color = SlateSecondary,
            fontFamily = BodyFontFamily,
            fontSize = (5.6f * scale).sp,
            lineHeight = (7.4f * scale).sp
        )
        Spacer(Modifier.height((5f * scale).dp))
        HorizontalDivider(thickness = (1.2f * scale).dp, color = SlateInk)
        Spacer(Modifier.height((8f * scale).dp))

        AtsSectionHeader("PROFESSIONAL SUMMARY", scale)
        Text(
            text = buildHighlightedText(resume.profileSummary, highlightKeywords, keywords),
            color = SlatePrimary,
            fontFamily = BodyFontFamily,
            fontSize = (5.9f * scale).sp,
            lineHeight = (8.0f * scale).sp
        )

        Spacer(Modifier.height((8f * scale).dp))
        AtsSectionHeader("CORE TECHNICAL SKILLS", scale)
        resume.skillGroups.forEach { sg ->
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = SlateInk)) {
                        append("${sg.title}: ")
                    }
                    append(buildHighlightedText(sg.items, highlightKeywords, keywords))
                },
                color = SlatePrimary,
                fontFamily = BodyFontFamily,
                fontSize = (5.75f * scale).sp,
                lineHeight = (7.8f * scale).sp
            )
            Spacer(Modifier.height((1.5f * scale).dp))
        }

        Spacer(Modifier.height((8f * scale).dp))
        AtsSectionHeader("EXPERIENCE", scale)
        resume.experiences.forEach { exp ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${exp.role} — ${exp.company}",
                    color = SlateInk,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (6.4f * scale).sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = exp.period,
                    color = SlateMuted,
                    fontFamily = BodyFontFamily,
                    fontSize = (5.6f * scale).sp
                )
            }
            Spacer(Modifier.height((1.5f * scale).dp))
            exp.bullets.forEach { bullet ->
                ResumeBulletRow(bullet.label, bullet.text, highlightKeywords, keywords, scale)
            }
            Spacer(Modifier.height((5f * scale).dp))
        }

        Spacer(Modifier.height((4f * scale).dp))
        AtsSectionHeader("SELECTED PROJECTS & IMPACT", scale)
        resume.projects.forEach { proj ->
            Text(
                text = buildHighlightedText(proj.title, highlightKeywords, keywords),
                color = SlateInk,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (6.3f * scale).sp
            )
            Spacer(Modifier.height((1.2f * scale).dp))
            proj.bullets.forEach { bullet ->
                ResumeBulletRow(bullet.label, bullet.text, highlightKeywords, keywords, scale)
            }
            Spacer(Modifier.height((4f * scale).dp))
        }

        Spacer(Modifier.height((4f * scale).dp))
        AtsSectionHeader("EDUCATION & CERTIFICATIONS", scale)
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = SlateInk)) {
                    append(resume.education.degree)
                }
                append(" — ${resume.education.institution} (${resume.education.year})")
            },
            color = SlatePrimary,
            fontFamily = BodyFontFamily,
            fontSize = (5.9f * scale).sp
        )
        Spacer(Modifier.height((2f * scale).dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = SlateInk)) {
                    append("Certifications: ")
                }
                append(resume.certifications.joinToString("  •  "))
            },
            color = SlateSecondary,
            fontFamily = BodyFontFamily,
            fontSize = (5.6f * scale).sp,
            lineHeight = (7.4f * scale).sp
        )

        Spacer(Modifier.height((8f * scale).dp))
        Text(
            text = resume.footerNote,
            color = SlateSubtle,
            fontFamily = BodyFontFamily,
            fontSize = (5.2f * scale).sp
        )
    }
}

@Composable
private fun SidebarHeading(title: String, scale: Float) {
    Text(
        text = title,
        color = SlatePrimary,
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (6.8f * scale).sp,
        letterSpacing = (0.6f * scale).sp
    )
}

@Composable
private fun MainSectionHeading(title: String, scale: Float) {
    Text(
        text = title,
        color = SlateInk,
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (7.2f * scale).sp,
        letterSpacing = (0.6f * scale).sp
    )
}

@Composable
private fun AtsSectionHeader(title: String, scale: Float) {
    Text(
        text = title,
        color = SlateInk,
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (7.0f * scale).sp,
        letterSpacing = (0.65f * scale).sp
    )
    Spacer(Modifier.height((2f * scale).dp))
    HorizontalDivider(thickness = (0.6f * scale).dp, color = SlateBorder)
    Spacer(Modifier.height((3.5f * scale).dp))
}

@Composable
private fun ContactLine(icon: ImageVector, value: String, scale: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = (2.4f * scale).dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SlateMuted,
            modifier = Modifier.size((7.5f * scale).dp)
        )
        Spacer(Modifier.width((3.5f * scale).dp))
        Text(
            text = value,
            color = SlateSecondary,
            fontFamily = BodyFontFamily,
            fontSize = (5.3f * scale).sp,
            lineHeight = (6.8f * scale).sp
        )
    }
}

@Composable
private fun ResumeBulletRow(
    label: String,
    text: String,
    highlightKeywords: Boolean,
    keywords: List<String>,
    scale: Float
) {
    Row(modifier = Modifier.padding(bottom = (1.6f * scale).dp)) {
        Text(
            text = "• ",
            color = SlateInk,
            fontSize = (5.6f * scale).sp,
            lineHeight = (7.5f * scale).sp
        )
        Text(
            text = buildAnnotatedString {
                if (label.isNotBlank()) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = SlateInk)) {
                        append("$label: ")
                    }
                }
                append(buildHighlightedText(text, highlightKeywords, keywords))
            },
            color = SlatePrimary,
            fontFamily = BodyFontFamily,
            fontSize = (5.6f * scale).sp,
            lineHeight = (7.5f * scale).sp
        )
    }
}

private fun buildHighlightedText(
    source: String,
    enabled: Boolean,
    keywords: List<String>
): AnnotatedString {
    if (!enabled || source.isBlank()) return AnnotatedString(source)
    val lower = source.lowercase()
    val ranges = mutableListOf<IntRange>()
    for (kw in keywords) {
        val kwLower = kw.lowercase()
        var start = 0
        while (start < lower.length) {
            val idx = lower.indexOf(kwLower, start)
            if (idx < 0) break
            val beforeOk = idx == 0 || !lower[idx - 1].isLetterOrDigit()
            val afterIdx = idx + kwLower.length
            val afterOk = afterIdx >= lower.length || !lower[afterIdx].isLetterOrDigit()
            if (beforeOk && afterOk) {
                ranges.add(idx until afterIdx)
            }
            start = idx + kwLower.length
        }
    }
    if (ranges.isEmpty()) return AnnotatedString(source)

    val merged = ranges.sortedBy { it.first }.fold(mutableListOf<IntRange>()) { acc, r ->
        val last = acc.lastOrNull()
        if (last != null && r.first <= last.last + 1) {
            acc[acc.lastIndex] = last.first..maxOf(last.last, r.last)
        } else {
            acc.add(r)
        }
        acc
    }

    return buildAnnotatedString {
        var cursor = 0
        for (range in merged) {
            if (range.first > cursor) {
                append(source.substring(cursor, range.first))
            }
            withStyle(
                SpanStyle(
                    background = KeywordHighlightBg,
                    color = KeywordHighlightFg,
                    fontWeight = FontWeight.SemiBold
                )
            ) {
                append(source.substring(range.first, range.last + 1))
            }
            cursor = range.last + 1
        }
        if (cursor < source.length) {
            append(source.substring(cursor))
        }
    }
}
