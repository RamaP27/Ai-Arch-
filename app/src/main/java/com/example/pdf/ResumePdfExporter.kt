package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.StyleSpan
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ResumeData
import com.example.model.ResumeTemplate
import java.io.File
import java.io.OutputStream

object ResumePdfExporter {
    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842

    fun writeToUri(
        context: Context,
        uri: Uri,
        resume: ResumeData,
        template: ResumeTemplate
    ): Result<Unit> = runCatching {
        val out = context.contentResolver.openOutputStream(uri)
            ?: error("Unable to open output stream for PDF")
        out.use { stream ->
            generatePdf(context, resume, template, stream)
        }
    }

    fun writeToShareCache(
        context: Context,
        resume: ResumeData,
        template: ResumeTemplate,
        fileName: String
    ): Result<Uri> = runCatching {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.outputStream().use { stream ->
            generatePdf(context, resume, template, stream)
        }
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun generatePdf(
        context: Context,
        resume: ResumeData,
        template: ResumeTemplate,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()
        val displayTf = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
        val bodyTf = ResourcesCompat.getFont(context, R.font.inter) ?: Typeface.SANS_SERIF

        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        when (template) {
            ResumeTemplate.CLASSIC_SIDEBAR -> drawClassicSidebar(canvas, resume, displayTf, bodyTf)
            ResumeTemplate.ATS_CLEAN -> drawAtsSingleColumn(canvas, resume, displayTf, bodyTf)
        }

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    private fun drawClassicSidebar(
        canvas: Canvas,
        resume: ResumeData,
        displayTf: Typeface,
        bodyTf: Typeface
    ) {
        val marginOuter = 26f
        val sidebarWidth = 178f
        val sidebarTop = 26f
        val sidebarBottom = A4_HEIGHT - 34f
        val mainLeft = marginOuter + sidebarWidth + 22f
        val mainWidth = (A4_WIDTH - mainLeft - marginOuter).toInt()
        val sidePad = 14f
        val sideContentWidth = (sidebarWidth - sidePad * 2).toInt()

        // White paper background
        canvas.drawColor(Color.WHITE)

        // Slate sidebar matching original PDF (#DCE3EA)
        val sidebarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCE3EA")
            style = Paint.Style.FILL
        }
        canvas.drawRect(marginOuter, sidebarTop, marginOuter + sidebarWidth, sidebarBottom, sidebarPaint)

        // Monogram circle (#7B8794)
        val circleCx = marginOuter + sidebarWidth / 2f
        val circleCy = sidebarTop + 44f
        val circleRadius = 26f
        val avatarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7B8794")
        }
        canvas.drawCircle(circleCx, circleCy, circleRadius, avatarPaint)

        val monoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val monoY = circleCy - (monoPaint.descent() + monoPaint.ascent()) / 2f
        canvas.drawText(resume.monogram.ifBlank { "RP" }, circleCx, monoY, monoPaint)

        // Sidebar text styles
        val sideHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 8.5f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val sideSubTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 7.4f
            typeface = Typeface.create(bodyTf, Typeface.BOLD)
        }
        val sideBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 7.1f
            typeface = bodyTf
        }

        var sideY = circleCy + circleRadius + 22f
        val sideX = marginOuter + sidePad

        // CONTACT
        canvas.drawText("CONTACT", sideX, sideY, sideHeaderPaint)
        sideY += 11f
        listOf(
            "Location: ${resume.location}",
            "Phone: ${resume.phone}",
            resume.email,
            resume.github,
            resume.linkedin
        ).forEach { line ->
            sideY = drawWrappedText(canvas, line, sideBodyPaint, sideX, sideY, sideContentWidth, 1.15f) + 3.5f
        }

        // SKILLS
        sideY += 12f
        canvas.drawText("SKILLS", sideX, sideY, sideHeaderPaint)
        sideY += 10f
        resume.skillGroups.forEach { group ->
            if (sideY < sidebarBottom - 120f) {
                sideY = drawWrappedText(canvas, group.title, sideSubTitlePaint, sideX, sideY, sideContentWidth, 1.1f) + 1.5f
                sideY = drawWrappedText(canvas, group.items, sideBodyPaint, sideX, sideY, sideContentWidth, 1.18f) + 6.5f
            }
        }

        // EDUCATION
        sideY += 8f
        canvas.drawText("EDUCATION", sideX, sideY, sideHeaderPaint)
        sideY += 10f
        sideY = drawWrappedText(canvas, resume.education.degree, sideSubTitlePaint, sideX, sideY, sideContentWidth, 1.1f) + 2f
        sideY = drawWrappedText(
            canvas,
            "${resume.education.institution} | ${resume.education.year}",
            sideBodyPaint,
            sideX,
            sideY,
            sideContentWidth,
            1.1f
        ) + 12f

        // CERTIFICATIONS
        canvas.drawText("CERTIFICATIONS", sideX, sideY, sideHeaderPaint)
        sideY += 10f
        resume.certifications.forEach { cert ->
            if (sideY < sidebarBottom - 10f) {
                sideY = drawWrappedText(canvas, "• $cert", sideBodyPaint, sideX, sideY, sideContentWidth, 1.15f) + 3.5f
            }
        }

        // MAIN COLUMN
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 24f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 8.4f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            letterSpacing = 0.07f
        }
        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.2f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 8.4f
            typeface = Typeface.create(bodyTf, Typeface.BOLD)
        }
        val periodPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 7.5f
            typeface = bodyTf
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 7.45f
            typeface = bodyTf
        }
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            strokeWidth = 0.8f
        }

        var y = sidebarTop + 26f
        canvas.drawText(resume.fullName, mainLeft, y, namePaint)
        y += 8f
        y = drawWrappedText(canvas, resume.headline.uppercase(), headlinePaint, mainLeft, y, mainWidth, 1.25f) + 10f
        canvas.drawLine(mainLeft, y, A4_WIDTH - marginOuter, y, rulePaint)
        y += 16f

        // PROFILE
        canvas.drawText("PROFILE", mainLeft, y, sectionPaint)
        y += 8f
        y = drawWrappedText(canvas, resume.profileSummary, bodyPaint, mainLeft, y, mainWidth, 1.24f) + 14f

        // EXPERIENCE
        canvas.drawText("EXPERIENCE", mainLeft, y, sectionPaint)
        y += 10f
        resume.experiences.forEach { exp ->
            if (y > sidebarBottom - 40f) return@forEach
            val headerWidth = mainWidth - 82
            val roleBottom = drawWrappedText(
                canvas,
                "${exp.role} | ${exp.company}",
                rolePaint,
                mainLeft,
                y,
                headerWidth,
                1.15f
            )
            canvas.drawText(exp.period, A4_WIDTH - marginOuter, y + 8f, periodPaint)
            y = roleBottom + 3f

            exp.bullets.forEach { bullet ->
                if (y > sidebarBottom - 20f) return@forEach
                val span = SpannableStringBuilder().apply {
                    append("• ")
                    if (bullet.label.isNotBlank()) {
                        val start = length
                        append("${bullet.label}: ")
                        setSpan(StyleSpan(Typeface.BOLD), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    append(bullet.text)
                }
                y = drawSpannedText(canvas, span, bodyPaint, mainLeft + 2f, y, mainWidth - 2, 1.18f) + 2.4f
            }
            y += 6f
        }

        // SELECTED PROJECTS & IMPACT
        if (y < sidebarBottom - 45f) {
            y += 4f
            canvas.drawText("SELECTED PROJECTS & IMPACT", mainLeft, y, sectionPaint)
            y += 10f
            resume.projects.forEach { proj ->
                if (y > sidebarBottom - 24f) return@forEach
                y = drawWrappedText(canvas, proj.title, rolePaint, mainLeft, y, mainWidth, 1.15f) + 2.5f
                proj.bullets.forEach { bullet ->
                    if (y > sidebarBottom - 16f) return@forEach
                    val span = SpannableStringBuilder().apply {
                        append("• ")
                        if (bullet.label.isNotBlank()) {
                            val start = length
                            append("${bullet.label}: ")
                            setSpan(StyleSpan(Typeface.BOLD), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        }
                        append(bullet.text)
                    }
                    y = drawSpannedText(canvas, span, bodyPaint, mainLeft + 2f, y, mainWidth - 2, 1.18f) + 2.2f
                }
                y += 5f
            }
        }

        // Footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 7.5f
            typeface = bodyTf
        }
        canvas.drawText(resume.footerNote, marginOuter, A4_HEIGHT - 16f, footerPaint)
    }

    private fun drawAtsSingleColumn(
        canvas: Canvas,
        resume: ResumeData,
        displayTf: Typeface,
        bodyTf: Typeface
    ) {
        val marginX = 36f
        val contentWidth = (A4_WIDTH - marginX * 2).toInt()
        val bottomLimit = A4_HEIGHT - 34f

        canvas.drawColor(Color.WHITE)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 21f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            letterSpacing = 0.03f
        }
        val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D9488")
            textSize = 8.6f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 7.6f
            typeface = bodyTf
        }
        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.0f
            typeface = Typeface.create(displayTf, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 8.4f
            typeface = Typeface.create(bodyTf, Typeface.BOLD)
        }
        val periodPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 7.6f
            typeface = bodyTf
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 7.55f
            typeface = bodyTf
        }
        val accentRule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            strokeWidth = 1.4f
        }
        val thinRule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.7f
        }

        var y = 38f
        canvas.drawText(resume.fullName, marginX, y, namePaint)
        y += 6f
        y = drawWrappedText(canvas, resume.headline, headlinePaint, marginX, y, contentWidth, 1.2f) + 4f
        val contactLine = "${resume.location}  •  ${resume.phone}  •  ${resume.email}  •  ${resume.github}  •  ${resume.linkedin}"
        y = drawWrappedText(canvas, contactLine, contactPaint, marginX, y, contentWidth, 1.15f) + 6f
        canvas.drawLine(marginX, y, A4_WIDTH - marginX, y, accentRule)
        y += 14f

        // SUMMARY
        canvas.drawText("PROFESSIONAL SUMMARY", marginX, y, sectionPaint)
        y += 4f
        canvas.drawLine(marginX, y, A4_WIDTH - marginX, y, thinRule)
        y += 6f
        y = drawWrappedText(canvas, resume.profileSummary, bodyPaint, marginX, y, contentWidth, 1.22f) + 12f

        // TECHNICAL SKILLS
        canvas.drawText("CORE TECHNICAL SKILLS", marginX, y, sectionPaint)
        y += 4f
        canvas.drawLine(marginX, y, A4_WIDTH - marginX, y, thinRule)
        y += 6f
        resume.skillGroups.forEach { sg ->
            val span = SpannableStringBuilder().apply {
                val start = length
                append("${sg.title}: ")
                setSpan(StyleSpan(Typeface.BOLD), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                append(sg.items)
            }
            y = drawSpannedText(canvas, span, bodyPaint, marginX, y, contentWidth, 1.16f) + 2.5f
        }
        y += 10f

        // EXPERIENCE
        canvas.drawText("EXPERIENCE", marginX, y, sectionPaint)
        y += 4f
        canvas.drawLine(marginX, y, A4_WIDTH - marginX, y, thinRule)
        y += 7f
        resume.experiences.forEach { exp ->
            if (y > bottomLimit - 40f) return@forEach
            val roleBottom = drawWrappedText(
                canvas,
                "${exp.role} — ${exp.company}",
                rolePaint,
                marginX,
                y,
                contentWidth - 95,
                1.15f
            )
            canvas.drawText(exp.period, A4_WIDTH - marginX, y + 8f, periodPaint)
            y = roleBottom + 2.5f
            exp.bullets.forEach { bullet ->
                if (y > bottomLimit - 24f) return@forEach
                val span = SpannableStringBuilder().apply {
                    append("• ")
                    if (bullet.label.isNotBlank()) {
                        val s = length
                        append("${bullet.label}: ")
                        setSpan(StyleSpan(Typeface.BOLD), s, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    append(bullet.text)
                }
                y = drawSpannedText(canvas, span, bodyPaint, marginX + 6f, y, contentWidth - 6, 1.16f) + 2.2f
            }
            y += 5.5f
        }

        // PROJECTS
        if (y < bottomLimit - 55f) {
            y += 4f
            canvas.drawText("SELECTED PROJECTS & IMPACT", marginX, y, sectionPaint)
            y += 4f
            canvas.drawLine(marginX, y, A4_WIDTH - marginX, y, thinRule)
            y += 7f
            resume.projects.forEach { proj ->
                if (y > bottomLimit - 26f) return@forEach
                y = drawWrappedText(canvas, proj.title, rolePaint, marginX, y, contentWidth, 1.15f) + 2f
                proj.bullets.forEach { bullet ->
                    val span = SpannableStringBuilder().apply {
                        append("• ")
                        if (bullet.label.isNotBlank()) {
                            val s = length
                            append("${bullet.label}: ")
                            setSpan(StyleSpan(Typeface.BOLD), s, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        }
                        append(bullet.text)
                    }
                    y = drawSpannedText(canvas, span, bodyPaint, marginX + 6f, y, contentWidth - 6, 1.16f) + 2f
                }
                y += 4f
            }
        }

        // EDUCATION & CERTIFICATIONS
        if (y < bottomLimit - 35f) {
            y += 4f
            canvas.drawText("EDUCATION & CERTIFICATIONS", marginX, y, sectionPaint)
            y += 4f
            canvas.drawLine(marginX, y, A4_WIDTH - marginX, y, thinRule)
            y += 7f
            val eduSpan = SpannableStringBuilder().apply {
                val s = length
                append("${resume.education.degree} ")
                setSpan(StyleSpan(Typeface.BOLD), s, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                append("— ${resume.education.institution} (${resume.education.year})")
            }
            y = drawSpannedText(canvas, eduSpan, bodyPaint, marginX, y, contentWidth, 1.15f) + 3f
            val certsSpan = SpannableStringBuilder().apply {
                val s = length
                append("Certifications: ")
                setSpan(StyleSpan(Typeface.BOLD), s, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                append(resume.certifications.joinToString("  •  "))
            }
            drawSpannedText(canvas, certsSpan, bodyPaint, marginX, y, contentWidth, 1.18f)
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 7.2f
            typeface = bodyTf
        }
        canvas.drawText(resume.footerNote, marginX, A4_HEIGHT - 16f, footerPaint)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int,
        lineMult: Float
    ): Float {
        if (width <= 0) return y
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, lineMult)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun drawSpannedText(
        canvas: Canvas,
        text: CharSequence,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int,
        lineMult: Float
    ): Float {
        if (width <= 0) return y
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, lineMult)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }
}
