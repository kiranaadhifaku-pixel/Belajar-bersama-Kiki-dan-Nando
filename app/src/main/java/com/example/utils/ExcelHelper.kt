package com.example.utils

import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SemesterType
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Pure-Kotlin OOXML (.xlsx) and CSV reader/writer so Excel import & export
 * works reliably offline without bloated third-party JARs.
 */
object ExcelHelper {

  fun writeXlsx(outputStream: OutputStream, sheetName: String, headers: List<String>, rows: List<List<String>>) {
    val safeSheet = escapeXml(sheetName.take(31).ifBlank { "Data" })
    ZipOutputStream(outputStream).use { zip ->
      fun putEntry(name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
      }

      putEntry(
        "[Content_Types].xml",
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""
      )

      putEntry(
        "_rels/.rels",
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
      )

      putEntry(
        "xl/workbook.xml",
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="$safeSheet" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""
      )

      putEntry(
        "xl/_rels/workbook.xml.rels",
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""
      )

      putEntry(
        "xl/styles.xml",
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0284C7"/></patternFill></fill>
  </fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
  </cellXfs>
</styleSheet>"""
      )

      val sb = StringBuilder()
      sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
      sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")

      fun appendRow(rowIndex: Int, cells: List<String>, isHeader: Boolean) {
        sb.append("""<row r="$rowIndex">""")
        cells.forEachIndexed { colIdx, value ->
          val colRef = colIndexToLetters(colIdx) + rowIndex
          val styleAttr = if (isHeader) """ s="1"""" else ""
          sb.append("""<c r="$colRef"$styleAttr t="inlineStr"><is><t>${escapeXml(value)}</t></is></c>""")
        }
        sb.append("</row>")
      }

      appendRow(1, headers, isHeader = true)
      rows.forEachIndexed { idx, row ->
        appendRow(idx + 2, row, isHeader = false)
      }

      sb.append("</sheetData></worksheet>")
      putEntry("xl/worksheets/sheet1.xml", sb.toString())
    }
  }

  fun parseQuestionsFromStream(
    inputStream: InputStream,
    defaultGrade: Int,
    defaultSemester: SemesterType,
  ): List<QuizQuestionEntity> {
    val bytes = inputStream.readBytes()
    if (bytes.isEmpty()) return emptyList()

    val isZip = bytes.size >= 2 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()
    val rawRows: List<List<String>> = if (isZip) {
      parseXlsxRows(bytes)
    } else {
      parseCsvRows(bytes.toString(Charsets.UTF_8))
    }

    if (rawRows.isEmpty()) return emptyList()

    val startIdx = if (rawRows.first().any {
        it.contains("pertanyaan", ignoreCase = true) ||
          it.contains("soal", ignoreCase = true) ||
          it.contains("kelas", ignoreCase = true)
      }
    ) 1 else 0

    val result = mutableListOf<QuizQuestionEntity>()
    for (i in startIdx until rawRows.size) {
      val row = rawRows[i]
      if (row.all { it.isBlank() }) continue

      if (row.size >= 9) {
        val grade = row[0].trim().toIntOrNull()?.coerceIn(1, 6) ?: defaultGrade
        val sem = if (row[1].contains("GENAP", ignoreCase = true) || row[1].trim() == "2") {
          SemesterType.GENAP
        } else if (row[1].contains("GANJIL", ignoreCase = true) || row[1].trim() == "1") {
          SemesterType.GANJIL
        } else {
          defaultSemester
        }
        val subject = row[2].trim().ifBlank { "Matematika" }
        val question = row[3].trim()
        val optA = row[4].trim()
        val optB = row[5].trim()
        val optC = row[6].trim()
        val optD = row[7].trim()
        val keyIdx = parseCorrectIndex(row[8])
        val reason = row.getOrNull(9)?.trim().orEmpty().ifBlank {
          "Sesuai Buku Kurikulum Merdeka Dinas Pendidikan Jawa Timur Kelas $grade."
        }
        if (question.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
          result.add(
            QuizQuestionEntity(
              materialId = null,
              subject = subject,
              gradeLevel = grade,
              semester = sem.name,
              questionText = question,
              optionA = optA,
              optionB = optB,
              optionC = optC.ifBlank { "-" },
              optionD = optD.ifBlank { "-" },
              correctOptionIndex = keyIdx,
              curriculumExplanation = reason,
              pointsValue = 25,
              isExamQuestion = true,
              isSynced = false,
            )
          )
        }
      } else if (row.size >= 6) {
        val question = row[0].trim()
        val optA = row[1].trim()
        val optB = row[2].trim()
        val optC = row[3].trim()
        val optD = row[4].trim()
        val keyIdx = parseCorrectIndex(row[5])
        val reason = row.getOrNull(6)?.trim().orEmpty().ifBlank {
          "Sesuai Buku Kurikulum Merdeka Dinas Pendidikan Jawa Timur Kelas $defaultGrade."
        }
        if (question.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
          result.add(
            QuizQuestionEntity(
              materialId = null,
              subject = "Umum",
              gradeLevel = defaultGrade,
              semester = defaultSemester.name,
              questionText = question,
              optionA = optA,
              optionB = optB,
              optionC = optC.ifBlank { "-" },
              optionD = optD.ifBlank { "-" },
              correctOptionIndex = keyIdx,
              curriculumExplanation = reason,
              pointsValue = 25,
              isExamQuestion = true,
              isSynced = false,
            )
          )
        }
      }
    }
    return result
  }

  private fun parseCorrectIndex(raw: String): Int {
    val clean = raw.trim().uppercase()
    return when (clean) {
      "A", "0", "1" -> 0
      "B" -> 1
      "C" -> 2
      "D" -> 3
      else -> clean.toIntOrNull()?.coerceIn(0, 3) ?: 0
    }
  }

  private fun parseXlsxRows(bytes: ByteArray): List<List<String>> {
    var sharedStringsXml: ByteArray? = null
    var firstSheetXml: ByteArray? = null

    ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
      var entry = zis.nextEntry
      while (entry != null) {
        when {
          entry.name.equals("xl/sharedStrings.xml", ignoreCase = true) -> {
            sharedStringsXml = zis.readBytes()
          }
          entry.name.equals("xl/worksheets/sheet1.xml", ignoreCase = true) ||
            (firstSheetXml == null && entry.name.startsWith("xl/worksheets/sheet") && entry.name.endsWith(".xml")) -> {
            firstSheetXml = zis.readBytes()
          }
        }
        zis.closeEntry()
        entry = zis.nextEntry
      }
    }

    val sharedStrings = sharedStringsXml?.let { parseSharedStrings(it) } ?: emptyList()
    val sheetBytes = firstSheetXml ?: return emptyList()
    return parseWorksheetXml(sheetBytes, sharedStrings)
  }

  private fun safeDocumentBuilder(): DocumentBuilderFactory {
    return DocumentBuilderFactory.newInstance().apply {
      isNamespaceAware = false
      runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
      runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
      runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
    }
  }

  private fun parseSharedStrings(xmlBytes: ByteArray): List<String> {
    val list = mutableListOf<String>()
    val doc = safeDocumentBuilder().newDocumentBuilder().parse(ByteArrayInputStream(xmlBytes))
    val siNodes = doc.getElementsByTagName("si")
    for (i in 0 until siNodes.length) {
      val siEl = siNodes.item(i) as? Element ?: continue
      val tNodes = siEl.getElementsByTagName("t")
      val sb = StringBuilder()
      for (j in 0 until tNodes.length) {
        sb.append(tNodes.item(j).textContent ?: "")
      }
      list.add(sb.toString())
    }
    return list
  }

  private fun parseWorksheetXml(xmlBytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
    val rows = mutableListOf<List<String>>()
    val doc = safeDocumentBuilder().newDocumentBuilder().parse(ByteArrayInputStream(xmlBytes))
    val rowNodes = doc.getElementsByTagName("row")
    for (r in 0 until rowNodes.length) {
      val rowEl = rowNodes.item(r) as? Element ?: continue
      val cellMap = mutableMapOf<Int, String>()
      val cellNodes = rowEl.getElementsByTagName("c")
      var seqCol = 0
      for (c in 0 until cellNodes.length) {
        val cellEl = cellNodes.item(c) as? Element ?: continue
        val ref = cellEl.getAttribute("r")
        val colIdx = if (ref.isNotBlank()) cellRefToColIndex(ref) else seqCol
        val type = cellEl.getAttribute("t")
        val rawVal = if (type == "inlineStr") {
          val tNodes = cellEl.getElementsByTagName("t")
          if (tNodes.length > 0) tNodes.item(0).textContent ?: "" else ""
        } else {
          val vNodes = cellEl.getElementsByTagName("v")
          if (vNodes.length > 0) vNodes.item(0).textContent ?: "" else ""
        }
        val resolved = if (type == "s") {
          val idx = rawVal.trim().toIntOrNull()
          if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else rawVal
        } else {
          rawVal
        }
        cellMap[colIdx] = resolved
        seqCol = colIdx + 1
      }
      if (cellMap.isNotEmpty()) {
        val maxCol = cellMap.keys.maxOrNull() ?: 0
        rows.add((0..maxCol).map { cellMap[it] ?: "" })
      }
    }
    return rows
  }

  private fun parseCsvRows(text: String): List<List<String>> {
    val lines = text.lines().filter { it.isNotBlank() }
    if (lines.isEmpty()) return emptyList()
    val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
    return lines.map { line ->
      val cells = mutableListOf<String>()
      val current = StringBuilder()
      var inQuotes = false
      var i = 0
      while (i < line.length) {
        val ch = line[i]
        if (ch == '"') {
          if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
            current.append('"')
            i++
          } else {
            inQuotes = !inQuotes
          }
        } else if (ch == delimiter && !inQuotes) {
          cells.add(current.toString().trim())
          current.clear()
        } else {
          current.append(ch)
        }
        i++
      }
      cells.add(current.toString().trim())
      cells
    }
  }

  private fun cellRefToColIndex(ref: String): Int {
    var col = 0
    for (ch in ref) {
      if (ch.isLetter()) {
        col = col * 26 + (ch.uppercaseChar() - 'A' + 1)
      } else {
        break
      }
    }
    return (col - 1).coerceAtLeast(0)
  }

  private fun colIndexToLetters(index: Int): String {
    var n = index + 1
    val sb = StringBuilder()
    while (n > 0) {
      val rem = (n - 1) % 26
      sb.append(('A'.code + rem).toChar())
      n = (n - 1) / 26
    }
    return sb.reverse().toString()
  }

  private fun escapeXml(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      when (ch) {
        '&' -> sb.append("&amp;")
        '<' -> sb.append("&lt;")
        '>' -> sb.append("&gt;")
        '"' -> sb.append("&quot;")
        '\'' -> sb.append("&apos;")
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }
}
