package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.model.GeneratedContent
import java.io.File
import java.io.FileOutputStream

object StudyExportHelper {

    private const val PAGE_WIDTH_PT = 612   // US Letter 8.5 in @ 72 DPI
    private const val PAGE_HEIGHT_PT = 792  // US Letter 11 in @ 72 DPI
    private const val MARGIN_H = 48f
    private const val MARGIN_TOP = 48f
    private const val FOOTER_ZONE_HEIGHT = 48f
    private const val CONTENT_WIDTH = (PAGE_WIDTH_PT - (MARGIN_H * 2)).toInt()

    fun formatAsPlainText(
        content: GeneratedContent,
        showAnswerKey: Boolean,
        creditLine: String
    ): String = buildString {
        when (content) {
            is GeneratedContent.StudyNotes -> {
                appendLine(content.title)
                appendLine("Level: ${content.gradeLabel}")
                appendLine()
                appendLine(content.overview)
                appendLine()
                appendLine("KEY CONCEPTS")
                content.keyConcepts.forEach { concept ->
                    appendLine("• $concept")
                }
                appendLine()
                appendLine("IMPORTANT DEFINITIONS")
                content.definitions.forEach { def ->
                    appendLine("• ${def.term}: ${def.definition}")
                }
                appendLine()
                appendLine("SHORT-ANSWER REVIEW QUESTIONS")
                content.reviewQuestions.forEachIndexed { idx, rq ->
                    appendLine("${idx + 1}. ${rq.question}")
                    appendLine("   Hint: ${rq.sampleHint}")
                }
            }

            is GeneratedContent.McqQuiz -> {
                appendLine(content.title)
                appendLine("Level: ${content.gradeLabel}")
                appendLine()
                content.questions.forEachIndexed { index, item ->
                    appendLine("Q${index + 1}. ${item.question}")
                    item.options.forEachIndexed { optIdx, opt ->
                        val letter = ('A' + optIdx)
                        appendLine("   $letter) $opt")
                    }
                    val correctLetter = ('A' + item.correctIndex)
                    appendLine("   Answer: $correctLetter — ${item.explanation}")
                    appendLine()
                }
            }

            is GeneratedContent.PrintableTestPaper -> {
                appendLine(content.title)
                appendLine("Level: ${content.gradeLabel} | Time: ${content.timeAllowed} | Total Marks: ${content.totalMarks}")
                appendLine("Name: ________________________   Date: ______________")
                appendLine()
                appendLine("Instructions: ${content.instructions}")
                appendLine()
                appendLine("SECTION A — MULTIPLE-CHOICE QUESTIONS (${content.mcqs.size} Marks)")
                content.mcqs.forEachIndexed { index, mcq ->
                    appendLine("${index + 1}. ${mcq.question}")
                    mcq.options.forEachIndexed { optIdx, opt ->
                        appendLine("   ${'A' + optIdx}) $opt")
                    }
                }
                appendLine()
                appendLine("SECTION B — SHORT-ANSWER QUESTIONS")
                content.shortQuestions.forEachIndexed { index, sq ->
                    appendLine("${index + 1}. ${sq.question} [${sq.marks} marks]")
                }
                appendLine()
                appendLine("SECTION C — LONG QUESTION")
                appendLine("1. ${content.longQuestion.question} [${content.longQuestion.marks} marks]")

                if (showAnswerKey) {
                    appendLine()
                    appendLine("ANSWER KEY & MARKING GUIDE")
                    appendLine("Section A (MCQs):")
                    content.mcqs.forEachIndexed { index, mcq ->
                        val letter = 'A' + mcq.correctIndex
                        val answerText = mcq.options.getOrElse(mcq.correctIndex) { "" }
                        appendLine("  ${index + 1}. $letter) $answerText — ${mcq.explanation}")
                    }
                    appendLine("Section B (Short Questions):")
                    content.shortQuestions.forEachIndexed { index, sq ->
                        appendLine("  ${index + 1}. ${sq.modelAnswer}")
                    }
                    appendLine("Section C (Long Question Guide):")
                    appendLine("  ${content.longQuestion.markingGuide}")
                }
            }
        }
        appendLine()
        append(creditLine)
    }

    fun createTempCameraImageUri(context: Context): Uri? {
        return runCatching {
            val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
            val imageFile = File(dir, "textbook_snap_${System.currentTimeMillis()}.jpg")
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
        }.getOrNull()
    }

    fun printTestPaper(
        context: Context,
        paper: GeneratedContent.PrintableTestPaper,
        showAnswerKey: Boolean,
        creditLine: String
    ): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: return false

        val jobName = "StudySnap_${paper.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(32)}"
        val adapter = TestPaperPrintAdapter(
            paper = paper,
            showAnswerKey = showAnswerKey,
            creditLine = creditLine
        )
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
        return true
    }

    fun shareTestPaperPdf(
        context: Context,
        paper: GeneratedContent.PrintableTestPaper,
        showAnswerKey: Boolean,
        creditLine: String,
        chooserTitle: String
    ): Boolean {
        return runCatching {
            val pdfDir = File(context.cacheDir, "shared_pdfs").apply { mkdirs() }
            val safeTitle = paper.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(36)
            val pdfFile = File(pdfDir, "StudySnap_${safeTitle}_${System.currentTimeMillis()}.pdf")

            val document = buildTestPaperPdf(paper, showAnswerKey, creditLine)
            try {
                FileOutputStream(pdfFile).use { output ->
                    document.writeTo(output)
                }
            } finally {
                document.close()
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, paper.title)
                putExtra(Intent.EXTRA_TEXT, creditLine)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    /**
     * Renders a crisp, multi-page academic exam sheet PDF with zero app chrome and
     * the mandatory credit footer drawn cleanly at the bottom of EVERY page.
     */
    fun buildTestPaperPdf(
        paper: GeneratedContent.PrintableTestPaper,
        showAnswerKey: Boolean,
        creditLine: String
    ): PdfDocument {
        val document = PdfDocument()

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B18")
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#26348B")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B18")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B18")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5A554E")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5A554E")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C7BFB2")
            strokeWidth = 0.8f
        }
        val writingLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D8D1C7")
            strokeWidth = 0.6f
        }

        val maxBodyY = PAGE_HEIGHT_PT - FOOTER_ZONE_HEIGHT - 10f
        var pageNumber = 0
        var currentPage: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var cursorY = MARGIN_TOP

        fun drawPageFooter(targetCanvas: Canvas, pageNum: Int) {
            val footerRuleY = PAGE_HEIGHT_PT - FOOTER_ZONE_HEIGHT + 6f
            targetCanvas.drawLine(MARGIN_H, footerRuleY, PAGE_WIDTH_PT - MARGIN_H, footerRuleY, dividerPaint)
            val textY = footerRuleY + 18f
            targetCanvas.drawText(creditLine, MARGIN_H, textY, footerPaint)
            val pageLabel = "Page $pageNum"
            val labelWidth = footerPaint.measureText(pageLabel)
            targetCanvas.drawText(pageLabel, PAGE_WIDTH_PT - MARGIN_H - labelWidth, textY, footerPaint)
        }

        fun startNewPage() {
            currentPage?.let { page ->
                drawPageFooter(page.canvas, pageNumber)
                document.finishPage(page)
            }
            pageNumber += 1
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, pageNumber).create()
            val newPage = document.startPage(pageInfo)
            currentPage = newPage
            canvas = newPage.canvas
            cursorY = MARGIN_TOP
        }

        fun createLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
            return StaticLayout.Builder
                .obtain(text, 0, text.length, paint, width.coerceAtLeast(60))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2.5f, 1.0f)
                .setIncludePad(false)
                .build()
        }

        fun ensureSpace(neededHeight: Float) {
            if (currentPage == null || cursorY + neededHeight > maxBodyY) {
                startNewPage()
            }
        }

        fun drawWrappedText(
            text: String,
            paint: TextPaint,
            indent: Float = 0f,
            spacingAfter: Float = 6f
        ) {
            val layout = createLayout(text, paint, (CONTENT_WIDTH - indent).toInt())
            ensureSpace(layout.height.toFloat() + spacingAfter)
            val c = canvas ?: return
            c.save()
            c.translate(MARGIN_H + indent, cursorY)
            layout.draw(c)
            c.restore()
            cursorY += layout.height + spacingAfter
        }

        fun drawWritingLines(count: Int, spacing: Float = 20f) {
            repeat(count) {
                ensureSpace(spacing)
                val c = canvas ?: return
                val lineY = cursorY + spacing - 5f
                c.drawLine(MARGIN_H + 14f, lineY, PAGE_WIDTH_PT - MARGIN_H, lineY, writingLinePaint)
                cursorY += spacing
            }
            cursorY += 4f
        }

        // Start Page 1 — Academic Exam Masthead
        startNewPage()
        drawWrappedText(paper.title, titlePaint, spacingAfter = 4f)
        drawWrappedText(
            "${paper.gradeLabel}   •   Time Allowed: ${paper.timeAllowed}   •   Total Marks: ${paper.totalMarks}",
            mutedPaint,
            spacingAfter = 10f
        )
        drawWrappedText(
            "Student Name: ___________________________________     Date: ___________________",
            bodyPaint,
            spacingAfter = 8f
        )
        canvas?.drawLine(MARGIN_H, cursorY, PAGE_WIDTH_PT - MARGIN_H, cursorY, dividerPaint)
        cursorY += 10f

        drawWrappedText("Instructions: ${paper.instructions}", mutedPaint, spacingAfter = 14f)

        // Section A — MCQs
        drawWrappedText(
            "SECTION A — MULTIPLE-CHOICE QUESTIONS (${paper.mcqs.size} Marks)",
            sectionPaint,
            spacingAfter = 8f
        )
        paper.mcqs.forEachIndexed { idx, mcq ->
            val questionLayout = createLayout("${idx + 1}. ${mcq.question}", boldBodyPaint, CONTENT_WIDTH)
            val optionsLayouts = mcq.options.mapIndexed { optIdx, opt ->
                createLayout("${'A' + optIdx}) $opt", bodyPaint, CONTENT_WIDTH - 18)
            }
            val blockHeight = questionLayout.height + optionsLayouts.sumOf { it.height + 3 } + 10
            ensureSpace(blockHeight.toFloat())
            drawWrappedText("${idx + 1}. ${mcq.question}", boldBodyPaint, spacingAfter = 4f)
            mcq.options.forEachIndexed { optIdx, opt ->
                drawWrappedText("${'A' + optIdx}) $opt", bodyPaint, indent = 16f, spacingAfter = 3f)
            }
            cursorY += 5f
        }

        cursorY += 6f

        // Section B — Short Questions
        val shortMarks = paper.shortQuestions.sumOf { it.marks }
        drawWrappedText(
            "SECTION B — SHORT-ANSWER QUESTIONS ($shortMarks Marks)",
            sectionPaint,
            spacingAfter = 8f
        )
        paper.shortQuestions.forEachIndexed { idx, sq ->
            val qText = "${idx + 1}. ${sq.question}  [${sq.marks} marks]"
            val qLayout = createLayout(qText, boldBodyPaint, CONTENT_WIDTH)
            ensureSpace(qLayout.height + 46f)
            drawWrappedText(qText, boldBodyPaint, spacingAfter = 4f)
            drawWritingLines(count = 2, spacing = 19f)
        }

        cursorY += 6f

        // Section C — Long Question
        drawWrappedText(
            "SECTION C — LONG QUESTION (${paper.longQuestion.marks} Marks)",
            sectionPaint,
            spacingAfter = 8f
        )
        val longQText = "1. ${paper.longQuestion.question}  [${paper.longQuestion.marks} marks]"
        val longLayout = createLayout(longQText, boldBodyPaint, CONTENT_WIDTH)
        ensureSpace(longLayout.height + 68f)
        drawWrappedText(longQText, boldBodyPaint, spacingAfter = 6f)
        drawWritingLines(count = 4, spacing = 20f)

        // Optional Answer Key (starts cleanly on a new page for easy teacher detachment)
        if (showAnswerKey) {
            startNewPage()
            drawWrappedText("ANSWER KEY & MARKING GUIDE", titlePaint, spacingAfter = 4f)
            drawWrappedText("${paper.title} • ${paper.gradeLabel}", mutedPaint, spacingAfter = 10f)
            canvas?.drawLine(MARGIN_H, cursorY, PAGE_WIDTH_PT - MARGIN_H, cursorY, dividerPaint)
            cursorY += 12f

            drawWrappedText("Section A — Multiple-Choice Answers", sectionPaint, spacingAfter = 6f)
            paper.mcqs.forEachIndexed { idx, mcq ->
                val letter = 'A' + mcq.correctIndex
                val ansText = mcq.options.getOrElse(mcq.correctIndex) { "" }
                drawWrappedText(
                    "${idx + 1}. $letter) $ansText — ${mcq.explanation}",
                    bodyPaint,
                    indent = 8f,
                    spacingAfter = 5f
                )
            }

            cursorY += 8f
            drawWrappedText("Section B — Short-Answer Model Solutions", sectionPaint, spacingAfter = 6f)
            paper.shortQuestions.forEachIndexed { idx, sq ->
                drawWrappedText(
                    "${idx + 1}. ${sq.modelAnswer}",
                    bodyPaint,
                    indent = 8f,
                    spacingAfter = 6f
                )
            }

            cursorY += 8f
            drawWrappedText("Section C — Long Question Marking Guide", sectionPaint, spacingAfter = 6f)
            drawWrappedText(
                paper.longQuestion.markingGuide,
                bodyPaint,
                indent = 8f,
                spacingAfter = 8f
            )
        }

        // Finish the last active page with the mandatory credit footer
        currentPage?.let { page ->
            drawPageFooter(page.canvas, pageNumber)
            document.finishPage(page)
        }

        return document
    }

    private class TestPaperPrintAdapter(
        private val paper: GeneratedContent.PrintableTestPaper,
        private val showAnswerKey: Boolean,
        private val creditLine: String
    ) : PrintDocumentAdapter() {

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback?,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback?.onLayoutCancelled()
                return
            }
            val safeName = paper.title.replace(Regex("[^A-Za-z0-9]+"), "_").take(36)
            val info = PrintDocumentInfo.Builder("StudySnap_${safeName}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                .build()
            callback?.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor?,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback?.onWriteCancelled()
                return
            }
            val dest = destination ?: run {
                callback?.onWriteFailed("Missing output file descriptor")
                return
            }
            val document = buildTestPaperPdf(paper, showAnswerKey, creditLine)
            try {
                FileOutputStream(dest.fileDescriptor).use { out ->
                    document.writeTo(out)
                }
                callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback?.onWriteFailed(e.localizedMessage ?: "Failed to render PDF")
            } finally {
                document.close()
            }
        }
    }
}
