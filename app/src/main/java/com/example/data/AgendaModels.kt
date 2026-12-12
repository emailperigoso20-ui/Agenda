package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.util.UUID

enum class AgendaItemType(val label: String) {
  PROVA("Prova"),
  TRABALHO("Trabalho"),
  TAREFA("Tarefa"),
  LEMBRETE("Lembrete"),
}

enum class PriorityLevel(val label: String) {
  NORMAL("Normal"),
  IMPORTANTE("Importante"),
  URGENTE("Urgente"),
}

@Entity(tableName = "subjects")
data class SubjectEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val uid: String = UUID.randomUUID().toString(),
  val name: String,
  val teacher: String = "",
  val room: String = "",
  val colorHex: Long = 0xFF1A62BD,
)

@Entity(
  tableName = "class_slots",
  foreignKeys =
    [
      ForeignKey(
        entity = SubjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["subjectId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index("subjectId")],
)
data class ClassSlotEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val subjectId: Long,
  val dayOfWeek: Int, // 1=Seg .. 6=Sáb
  val startTime: String,
  val endTime: String,
  val roomOverride: String = "",
)

data class ClassSlotWithSubject(
  @Embedded val slot: ClassSlotEntity,
  @Relation(parentColumn = "subjectId", entityColumn = "id") val subject: SubjectEntity,
)

@Entity(tableName = "agenda_items")
data class AgendaItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val uid: String = UUID.randomUUID().toString(),
  val title: String,
  val subjectName: String,
  val subjectColorHex: Long = 0xFF1A62BD,
  val type: AgendaItemType = AgendaItemType.PROVA,
  val dueDateEpochDay: Long,
  val dueTime: String = "",
  val priority: PriorityLevel = PriorityLevel.NORMAL,
  val notes: String = "",
  val isDone: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val uid: String = UUID.randomUUID().toString(),
  val title: String,
  val content: String,
  val subjectName: String = "",
  val subjectColorHex: Long = 0xFF1A62BD,
  val isPinned: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)
