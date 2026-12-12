package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgendaDao {
  // Subjects
  @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE ASC")
  fun observeSubjects(): Flow<List<SubjectEntity>>

  @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE ASC")
  suspend fun getAllSubjectsOnce(): List<SubjectEntity>

  @Query("SELECT * FROM subjects WHERE uid = :uid LIMIT 1")
  suspend fun getSubjectByUid(uid: String): SubjectEntity?

  @Query("SELECT * FROM subjects WHERE LOWER(name) = LOWER(:name) LIMIT 1")
  suspend fun getSubjectByName(name: String): SubjectEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubject(subject: SubjectEntity): Long

  @Update
  suspend fun updateSubject(subject: SubjectEntity)

  @Query("DELETE FROM subjects WHERE id = :id")
  suspend fun deleteSubjectById(id: Long)

  @Query("DELETE FROM subjects")
  suspend fun clearSubjects()

  // Class Slots
  @Transaction
  @Query("SELECT * FROM class_slots ORDER BY dayOfWeek ASC, startTime ASC")
  fun observeAllClassSlots(): Flow<List<ClassSlotWithSubject>>

  @Query("SELECT * FROM class_slots ORDER BY dayOfWeek ASC, startTime ASC")
  suspend fun getAllClassSlotsOnce(): List<ClassSlotEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertClassSlot(slot: ClassSlotEntity): Long

  @Query("DELETE FROM class_slots WHERE id = :id")
  suspend fun deleteClassSlotById(id: Long)

  @Query("DELETE FROM class_slots")
  suspend fun clearClassSlots()

  // Agenda Items
  @Query("SELECT * FROM agenda_items ORDER BY isDone ASC, dueDateEpochDay ASC, dueTime ASC")
  fun observeAgendaItems(): Flow<List<AgendaItemEntity>>

  @Query("SELECT * FROM agenda_items ORDER BY dueDateEpochDay ASC, dueTime ASC")
  suspend fun getAllAgendaItemsOnce(): List<AgendaItemEntity>

  @Query("SELECT * FROM agenda_items WHERE uid = :uid LIMIT 1")
  suspend fun getAgendaItemByUid(uid: String): AgendaItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAgendaItem(item: AgendaItemEntity): Long

  @Update
  suspend fun updateAgendaItem(item: AgendaItemEntity)

  @Query("UPDATE agenda_items SET isDone = :isDone WHERE id = :id")
  suspend fun setAgendaItemDone(id: Long, isDone: Boolean)

  @Query("DELETE FROM agenda_items WHERE id = :id")
  suspend fun deleteAgendaItemById(id: Long)

  @Query("DELETE FROM agenda_items")
  suspend fun clearAgendaItems()

  // Study Notes
  @Query("SELECT * FROM study_notes ORDER BY isPinned DESC, updatedAt DESC")
  fun observeStudyNotes(): Flow<List<StudyNoteEntity>>

  @Query("SELECT * FROM study_notes ORDER BY isPinned DESC, updatedAt DESC")
  suspend fun getAllStudyNotesOnce(): List<StudyNoteEntity>

  @Query("SELECT * FROM study_notes WHERE uid = :uid LIMIT 1")
  suspend fun getStudyNoteByUid(uid: String): StudyNoteEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStudyNote(note: StudyNoteEntity): Long

  @Update
  suspend fun updateStudyNote(note: StudyNoteEntity)

  @Query("UPDATE study_notes SET isPinned = :isPinned WHERE id = :id")
  suspend fun setStudyNotePinned(id: Long, isPinned: Boolean)

  @Query("DELETE FROM study_notes WHERE id = :id")
  suspend fun deleteStudyNoteById(id: Long)

  @Query("DELETE FROM study_notes")
  suspend fun clearStudyNotes()
}
