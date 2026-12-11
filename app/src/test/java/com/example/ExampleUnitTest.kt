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
  fun rolesAndProfiles_haveNoTeacherRoleAndHaveHomeAccountsOnly() {
    val roles = UserRole.entries.map { it.name }
    assertEquals(listOf("ANAK", "ORANG_TUA"), roles)
    val users = CurriculumSeeder.buildInitialUsers()
    assertTrue(users.none { it.role.equals("GURU", ignoreCase = true) })
    assertTrue(users.any { it.role == UserRole.ANAK.name })
    assertTrue(users.any { it.role == UserRole.ORANG_TUA.name })
  }

  @Test
  fun curriculumSeeder_has25QuestionsForEachOf9SubjectsAndExpandedSummaries() {
    val materials = CurriculumSeeder.buildInitialMaterials()
    val questions = CurriculumSeeder.buildInitialQuestions(materials)
    val schedules = CurriculumSeeder.buildInitialSchedules(materials)

    assertEquals(9, SubjectCatalog.ALL_SUBJECTS.size)
    assertEquals(225, questions.size)

    for (subject in SubjectCatalog.ALL_SUBJECTS) {
      val subjMaterials = materials.filter { it.subject == subject }
      assertTrue("Missing material for $subject", subjMaterials.isNotEmpty())
      assertTrue(
        "Summary too short for $subject",
        subjMaterials.all { it.summaryText.length >= 250 },
      )

      val subjQuestions = questions.filter { it.subject == subject }
      assertEquals("Subject $subject must have 25 questions", 25, subjQuestions.size)
      assertTrue(subjQuestions.all { it.correctOptionIndex in 0..3 })
      assertTrue(subjQuestions.all { it.curriculumExplanation.isNotBlank() })
    }

    for (grade in 1..6) {
      for (sem in SemesterType.entries) {
        assertTrue(
          "Missing schedules for grade $grade $sem",
          schedules.any { it.gradeLevel == grade && it.semester == sem.name },
        )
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
