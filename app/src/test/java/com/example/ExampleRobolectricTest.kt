package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AgendaDatabase
import com.example.data.AgendaItemEntity
import com.example.data.AgendaItemType
import com.example.data.AgendaRepository
import com.example.data.PriorityLevel
import com.example.data.ShareCodec
import com.example.data.StudyNoteEntity
import com.example.data.SubjectEntity
import com.example.util.DateUtils
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Agenda Escolar", appName)
  }

  @Test
  fun `share code roundtrip preserves exams, subjects, and notes`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AgendaDatabase::class.java).allowMainThreadQueries().build()
    val repo = AgendaRepository(db.agendaDao())

    repo.saveSubject(SubjectEntity(name = "Matemática", teacher = "Prof. Silva", colorHex = 0xFF1A62BD))
    repo.saveAgendaItem(
      AgendaItemEntity(
        title = "Prova de Funções",
        subjectName = "Matemática",
        type = AgendaItemType.PROVA,
        dueDateEpochDay = DateUtils.todayEpochDay() + 2,
        dueTime = "08:00",
        priority = PriorityLevel.URGENTE,
        notes = "Capítulos 3 e 4",
      )
    )
    repo.saveStudyNote(
      StudyNoteEntity(
        title = "Fórmula de Bhaskara",
        content = "x = (-b ± √Δ) / 2a",
        subjectName = "Matemática",
      )
    )

    val snapshot = repo.getExportSnapshot(includeSubjectsAndNotes = true)
    val code = ShareCodec.encode(snapshot)
    assertTrue(code.startsWith("AGENDA1:"))

    val decoded = ShareCodec.decode("Confira a agenda:\n$code").getOrThrow()
    assertEquals(1, decoded.subjects.size)
    assertEquals(1, decoded.agendaItems.size)
    assertEquals(1, decoded.notes.size)
    assertEquals("Prova de Funções", decoded.agendaItems.first().title)

    // Merge into a fresh DB
    val db2 = Room.inMemoryDatabaseBuilder(context, AgendaDatabase::class.java).allowMainThreadQueries().build()
    val repo2 = AgendaRepository(db2.agendaDao())
    val stats = repo2.importBundle(decoded, replaceAll = false)
    assertEquals(1, stats.subjectsAdded)
    assertEquals(1, stats.itemsAdded)
    assertEquals(1, stats.notesAdded)

    // Re-importing same code does not duplicate
    val stats2 = repo2.importBundle(decoded, replaceAll = false)
    assertEquals(0, stats2.itemsAdded)
    assertEquals(0, stats2.subjectsAdded)

    db.close()
    db2.close()
  }
}
