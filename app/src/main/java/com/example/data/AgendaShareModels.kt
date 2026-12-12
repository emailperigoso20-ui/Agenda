package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AgendaShareBundle(
  val version: Int = 1,
  val exportedAt: Long = 0L,
  val mode: String = "EVENTS",
  val subjects: List<SharedSubject> = emptyList(),
  val classSlots: List<SharedClassSlot> = emptyList(),
  val agendaItems: List<SharedAgendaItem> = emptyList(),
  val notes: List<SharedStudyNote> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SharedSubject(
  val uid: String,
  val name: String,
  val teacher: String = "",
  val room: String = "",
  val colorHex: Long = 0xFF1A62BD,
)

@JsonClass(generateAdapter = true)
data class SharedClassSlot(
  val subjectUid: String,
  val dayOfWeek: Int,
  val startTime: String,
  val endTime: String,
  val roomOverride: String = "",
)

@JsonClass(generateAdapter = true)
data class SharedAgendaItem(
  val uid: String,
  val title: String,
  val subjectName: String,
  val subjectColorHex: Long = 0xFF1A62BD,
  val type: String,
  val dueDateEpochDay: Long,
  val dueTime: String = "",
  val priority: String = "NORMAL",
  val notes: String = "",
  val isDone: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class SharedStudyNote(
  val uid: String,
  val title: String,
  val content: String,
  val subjectName: String = "",
  val subjectColorHex: Long = 0xFF1A62BD,
  val isPinned: Boolean = false,
  val updatedAt: Long = 0L,
)
