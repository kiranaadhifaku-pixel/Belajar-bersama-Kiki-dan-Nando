package com.example

import com.example.data.local.CurriculumSeeder
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog
import com.example.data.local.UserRole
import com.example.ui.components.AvatarPreset
import com.example.utils.ExcelHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class ExampleUnitTest {

  @Test
  fun rolesAndInitialData_haveNoTeacherRoleAndNoVirtualProfiles() {
    val roles = UserRole.entries.map { it.name }
    assertEquals(listOf("ANAK", "ORANG_TUA"), roles)
    assertTrue(CurriculumSeeder.buildInitialUsers().isEmpty())
    assertTrue(CurriculumSeeder.buildInitialStudents().isEmpty())
    assertTrue(CurriculumSeeder.buildInitialResults().isEmpty())
    assertTrue(CurriculumSeeder.buildInitialStudyLogs().isEmpty())
    assertTrue(CurriculumSeeder.buildInitialBadges().none { it.isUnlocked })
  }

  @Test
  fun curriculumSeeder_has108Summaries1350PerGradeQuestionsAnd30MinDailySchedules() {
    val materials = CurriculumSeeder.buildInitialMaterials()
    val questions = CurriculumSeeder.buildInitialQuestions(materials)
    val schedules = CurriculumSeeder.buildInitialSchedules(materials)

    assertEquals(9, SubjectCatalog.ALL_SUBJECTS.size)
    // 6 grades x 2 semesters x 9 subjects = 108 complete summaries
    assertEquals(108, materials.size)
    // 6 grades x 9 subjects x 25 questions = 1350 questions
    assertEquals(1350, questions.size)

    for (grade in 1..6) {
      for (sem in SemesterType.entries) {
        for (subject in SubjectCatalog.ALL_SUBJECTS) {
          val mat = materials.filter {
            it.gradeLevel == grade && it.semester == sem.name && it.subject == subject
          }
          assertEquals("Expected 1 material for Grade $grade ${sem.name} $subject", 1, mat.size)
          assertTrue(
            "Summary too short for Grade $grade ${sem.name} $subject",
            mat.first().summaryText.length >= 250,
          )
        }

        // 7 days (Senin..Minggu) x 2 subjects/day = 14 entries per grade+semester
        val gradeSemSchedules = schedules.filter { it.gradeLevel == grade && it.semester == sem.name }
        assertEquals(14, gradeSemSchedules.size)
        for (day in 1..7) {
          val dayEntries = gradeSemSchedules.filter { it.dayOfWeek == day }
          assertEquals("Day $day Grade $grade ${sem.name} must have 2 subjects", 2, dayEntries.size)
        }
      }

      for (subject in SubjectCatalog.ALL_SUBJECTS) {
        val gradeSubjQuestions = questions.filter { it.gradeLevel == grade && it.subject == subject }
        assertEquals("Grade $grade $subject must have 25 questions", 25, gradeSubjQuestions.size)
        assertEquals(13, gradeSubjQuestions.count { it.semester == SemesterType.GANJIL.name })
        assertEquals(12, gradeSubjQuestions.count { it.semester == SemesterType.GENAP.name })
        assertTrue(gradeSubjQuestions.all { it.correctOptionIndex in 0..3 })
        assertTrue(gradeSubjQuestions.all { it.curriculumExplanation.isNotBlank() })
      }
    }

    assertFalse(SubjectCatalog.MOTIVATION_QUOTES.isEmpty())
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

  @Test
  fun avatarPresets_haveUniqueKeysAndCoverRoles() {
    val keys = AvatarPreset.entries.map { it.key }
    assertEquals(5, keys.size)
    assertEquals(keys.size, keys.distinct().size)
    assertTrue(keys.all { it.isNotBlank() })
    assertEquals(AvatarPreset.SISWA_PUTRA, AvatarPreset.defaultForRole(UserRole.ANAK))
    assertEquals(AvatarPreset.ORANG_TUA, AvatarPreset.defaultForRole(UserRole.ORANG_TUA))
  }
}
