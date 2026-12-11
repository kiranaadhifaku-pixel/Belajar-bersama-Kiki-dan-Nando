package com.example.utils

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SemesterType
import java.io.FileOutputStream
import java.io.OutputStream

object PdfPrintHelper {
  // Standard ISO A4 size in PostScript points (72 dpi): 595 x 842
  private const val A4_WIDTH = 595
  private const val A4_HEIGHT = 842
  private const val MARGIN = 42f

  fun printExamPaperA4(
    context: Context,
    title: String,
    grade: Int,
    semester: SemesterType,
    questions: List<QuizQuestionEntity>,
    includeAnswerKey: Boolean = true,
  ) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
    val jobName = "Soal_Ujian_KikiNando_Kelas${grade}_${semester.shortLabel}"
    val attributes = PrintAttributes.Builder()
      .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
      .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
      .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
      .build()

    val adapter = object : PrintDocumentAdapter() {
      private var pdfDocument: PrintedPdfDocument? = null

      override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?,
      ) {
        pdfDocument = PrintedPdfDocument(context, newAttributes)
        if (cancellationSignal?.isCanceled == true) {
          callback.onLayoutCancelled()
          return
        }
        val info = PrintDocumentInfo.Builder("$jobName.pdf")
          .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
          .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
          .build()
        callback.onLayoutFinished(info, true)
      }

      override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback,
      ) {
        val doc = pdfDocument ?: PrintedPdfDocument(context, attributes)
        try {
          drawExamPages(doc, title, grade, semester, questions, includeAnswerKey)
          doc.writeTo(FileOutputStream(destination.fileDescriptor))
          callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
          callback.onWriteFailed(e.message)
        } finally {
          doc.close()
          pdfDocument = null
        }
      }
    }

    printManager.print(jobName, adapter, attributes)
  }

  fun exportReportPdf(
    outputStream: OutputStream,
    reportTitle: String,
    subtitle: String,
    sections: List<Pair<String, List<String>>>,
  ) {
    val doc = PdfDocument()
    try {
      val headerPaint = Paint().apply {
        color = Color.rgb(2, 132, 199)
        textSize = 16f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
      val subPaint = Paint().apply {
        color = Color.rgb(71, 85, 105)
        textSize = 10.5f
      }
      val sectionPaint = Paint().apply {
        color = Color.rgb(15, 23, 42)
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
      val bodyPaint = Paint().apply {
        color = Color.rgb(30, 41, 59)
        textSize = 10f
      }
      val linePaint = Paint().apply {
        color = Color.rgb(203, 213, 225)
        strokeWidth = 1f
      }

      var pageNum = 1
      var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
      var canvas = page.canvas
      var y = MARGIN + 10f

      canvas.drawText("BELAJAR BERSAMA KIKI DAN NANDO • KURIKULUM MERDEKA JATIM", MARGIN, y, subPaint)
      y += 20f
      canvas.drawText(reportTitle, MARGIN, y, headerPaint)
      y += 16f
      canvas.drawText(subtitle, MARGIN, y, subPaint)
      y += 10f
      canvas.drawLine(MARGIN, y, A4_WIDTH - MARGIN, y, linePaint)
      y += 20f

      fun ensureSpace(needed: Float) {
        if (y + needed > A4_HEIGHT - MARGIN) {
          doc.finishPage(page)
          pageNum++
          page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
          canvas = page.canvas
          y = MARGIN + 10f
        }
      }

      val maxWidth = A4_WIDTH - MARGIN * 2
      for ((secTitle, lines) in sections) {
        ensureSpace(32f)
        canvas.drawText(secTitle, MARGIN, y, sectionPaint)
        y += 16f
        for (line in lines) {
          val wrapped = wrapText(line, bodyPaint, maxWidth)
          for (w in wrapped) {
            ensureSpace(15f)
            canvas.drawText(w, MARGIN + 6f, y, bodyPaint)
            y += 14f
          }
        }
        y += 10f
      }

      doc.finishPage(page)
      doc.writeTo(outputStream)
    } finally {
      doc.close()
    }
  }

  private fun drawExamPages(
    doc: PdfDocument,
    title: String,
    grade: Int,
    semester: SemesterType,
    questions: List<QuizQuestionEntity>,
    includeAnswerKey: Boolean,
  ) {
    val titlePaint = Paint().apply {
      color = Color.BLACK
      textSize = 14f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val subPaint = Paint().apply {
      color = Color.DKGRAY
      textSize = 10f
    }
    val qPaint = Paint().apply {
      color = Color.BLACK
      textSize = 10.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val optPaint = Paint().apply {
      color = Color.BLACK
      textSize = 10f
    }
    val borderPaint = Paint().apply {
      color = Color.BLACK
      style = Paint.Style.STROKE
      strokeWidth = 1.2f
    }

    var pageNum = 1
    var page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
    var canvas = page.canvas
    var y = MARGIN

    // Official Kop Header
    canvas.drawText("DINAS PENDIDIKAN PROVINSI JAWA TIMUR • KURIKULUM MERDEKA", MARGIN, y, subPaint)
    y += 16f
    canvas.drawText("NASKAH SOAL UJIAN — BELAJAR BERSAMA KIKI & NANDO", MARGIN, y, titlePaint)
    y += 16f
    canvas.drawText("$title | Kelas $grade SD | ${semester.label}", MARGIN, y, subPaint)
    y += 10f
    canvas.drawLine(MARGIN, y, A4_WIDTH - MARGIN, y, borderPaint)
    y += 12f
    canvas.drawRect(MARGIN, y, A4_WIDTH - MARGIN, y + 42f, borderPaint)
    canvas.drawText("Nama Siswa : _______________________________    NISN : ___________________", MARGIN + 10f, y + 16f, optPaint)
    canvas.drawText("Kelas / No : ___________                         Nilai : _______", MARGIN + 10f, y + 33f, optPaint)
    y += 58f

    fun nextPage() {
      doc.finishPage(page)
      pageNum++
      page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
      canvas = page.canvas
      y = MARGIN
    }

    val maxW = A4_WIDTH - MARGIN * 2
    questions.forEachIndexed { idx, q ->
      val qLines = wrapText("${idx + 1}. [${q.subject}] ${q.questionText}", qPaint, maxW)
      val opts = listOf("A. ${q.optionA}", "B. ${q.optionB}", "C. ${q.optionC}", "D. ${q.optionD}")
      val needed = qLines.size * 14f + opts.size * 14f + 16f
      if (y + needed > A4_HEIGHT - MARGIN) nextPage()

      for (line in qLines) {
        canvas.drawText(line, MARGIN, y, qPaint)
        y += 14f
      }
      for (opt in opts) {
        val oLines = wrapText(opt, optPaint, maxW - 18f)
        for (ol in oLines) {
          if (y + 14f > A4_HEIGHT - MARGIN) nextPage()
          canvas.drawText(ol, MARGIN + 16f, y, optPaint)
          y += 13f
        }
      }
      y += 8f
    }

    if (includeAnswerKey && questions.isNotEmpty()) {
      nextPage()
      canvas.drawText("KUNCI JAWABAN & PEMBAHASAN SESUAI BUKU KURIKULUM", MARGIN, y, titlePaint)
      y += 18f
      canvas.drawLine(MARGIN, y, A4_WIDTH - MARGIN, y, borderPaint)
      y += 16f

      val letters = listOf("A", "B", "C", "D")
      questions.forEachIndexed { idx, q ->
        val key = letters.getOrElse(q.correctOptionIndex) { "A" }
        val lines = wrapText("${idx + 1}. Kunci: $key — ${q.curriculumExplanation}", optPaint, maxW)
        if (y + lines.size * 14f > A4_HEIGHT - MARGIN) nextPage()
        for (l in lines) {
          canvas.drawText(l, MARGIN, y, optPaint)
          y += 14f
        }
        y += 6f
      }
    }

    doc.finishPage(page)
  }

  private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
    if (text.isBlank()) return listOf("")
    val words = text.split(Regex("\\s+"))
    val lines = mutableListOf<String>()
    var current = StringBuilder()
    for (w in words) {
      val test = if (current.isEmpty()) w else "$current $w"
      if (paint.measureText(test) <= maxWidth) {
        current = StringBuilder(test)
      } else {
        if (current.isNotEmpty()) lines.add(current.toString())
        current = StringBuilder(w)
      }
    }
    if (current.isNotEmpty()) lines.add(current.toString())
    return lines
  }
}
