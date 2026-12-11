package com.example

import com.example.data.local.CurriculumSeeder
import com.example.data.local.SemesterType
import com.example.utils.ExcelHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class ExampleUnitTest {
  @Test
  fun curriculumSeeder_coversAllGrades1To6AndBothSemesters() {
    val materials = CurriculumSeeder.buildInitialMaterials()
    val questions = CurriculumSeeder.buildInitialQuestions(materials)
    val schedules = CurriculumSeeder.buildInitialSchedules(materials)

    for (grade in 1..6) {
      for (sem in SemesterType.entries) {
        assertTrue(
          "Missing materials for grade $grade $sem",
          materials.any { it.gradeLevel == grade && it.semester == sem.name },
        )
        assertTrue(
          "Missing questions for grade $grade $sem",
          questions.any { it.gradeLevel == grade && it.semester == sem.name },
        )
        assertTrue(
          "Missing schedules for grade $grade $sem",
          schedules.any { it.gradeLevel == grade && it.semester == sem.name },
        )
      }
    }
    assertTrue(questions.all { it.curriculumExplanation.isNotBlank() })
  }

  @Test
  fun excelHelper_xlsxRoundTripParsesQuestionsCorrectly() {
    val out = ByteArrayOutputStream()
    ExcelHelper.writeXlsx(
      outputStream = out,
      sheetName = "SoalUjian",
      headers = listOf("Kelas", "Semester", "Mapel", "Pertanyaan", "OpsiA", "OpsiB", "OpsiC", "OpsiD", "Kunci", "AlasanKurikulum"),
      rows = listOf(
        listOf("4", "GANJIL", "Matematika", "Berapa 12 x 5?", "50", "60", "70", "80", "B", "12 dikali 5 sama dengan 60."),
        listOf("6", "GENAP", "IPAS", "Planet terdekat dari Matahari adalah ...", "Venus", "Mars", "Merkurius", "Bumi", "C", "Sesuai Buku IPAS Kelas VI, Merkurius adalah planet pertama."),
      ),
    )

    val imported = ExcelHelper.parseQuestionsFromStream(
      inputStream = ByteArrayInputStream(out.toByteArray()),
      defaultGrade = 4,
      defaultSemester = SemesterType.GANJIL,
    )
    assertEquals(2, imported.size)
    assertEquals(4, imported[0].gradeLevel)
    assertEquals("GANJIL", imported[0].semester)
    assertEquals("Matematika", imported[0].subject)
    assertEquals(1, imported[0].correctOptionIndex)
    assertEquals(6, imported[1].gradeLevel)
    assertEquals("GENAP", imported[1].semester)
    assertEquals(2, imported[1].correctOptionIndex)
  }
}
