package com.example.data

import kotlinx.coroutines.flow.Flow

class AgendaRepository(private val dao: AgendaDao) {
  val subjects: Flow<List<SubjectEntity>> = dao.observeSubjects()
  val classSlots: Flow<List<ClassSlotWithSubject>> = dao.observeAllClassSlots()
  val agendaItems: Flow<List<AgendaItemEntity>> = dao.observeAgendaItems()
  val studyNotes: Flow<List<StudyNoteEntity>> = dao.observeStudyNotes()

  suspend fun saveSubject(subject: SubjectEntity): Long {
    return if (subject.id == 0L) {
      dao.insertSubject(subject)
    } else {
      dao.updateSubject(subject)
      subject.id
    }
  }

  suspend fun deleteSubject(id: Long) = dao.deleteSubjectById(id)

  suspend fun addClassSlot(slot: ClassSlotEntity): Long = dao.insertClassSlot(slot)

  suspend fun deleteClassSlot(id: Long) = dao.deleteClassSlotById(id)

  suspend fun saveAgendaItem(item: AgendaItemEntity): Long {
    return if (item.id == 0L) {
      dao.insertAgendaItem(item)
    } else {
      dao.updateAgendaItem(item)
      item.id
    }
  }

  suspend fun toggleAgendaItemDone(id: Long, isDone: Boolean) = dao.setAgendaItemDone(id, isDone)

  suspend fun deleteAgendaItem(id: Long) = dao.deleteAgendaItemById(id)

  suspend fun saveStudyNote(note: StudyNoteEntity): Long {
    val updated = note.copy(updatedAt = System.currentTimeMillis())
    return if (updated.id == 0L) {
      dao.insertStudyNote(updated)
    } else {
      dao.updateStudyNote(updated)
      updated.id
    }
  }

  suspend fun toggleNotePinned(id: Long, isPinned: Boolean) = dao.setStudyNotePinned(id, isPinned)

  suspend fun deleteStudyNote(id: Long) = dao.deleteStudyNoteById(id)

  suspend fun addCommonBrazilianSubjects() {
    val defaults =
      listOf(
        SubjectEntity(name = "Matemática", colorHex = 0xFF1A62BD),
        SubjectEntity(name = "Português", colorHex = 0xFFE65100),
        SubjectEntity(name = "História", colorHex = 0xFF8E24AA),
        SubjectEntity(name = "Geografia", colorHex = 0xFF00897B),
        SubjectEntity(name = "Ciências / Biologia", colorHex = 0xFF2E7D32),
        SubjectEntity(name = "Física", colorHex = 0xFF0277BD),
        SubjectEntity(name = "Química", colorHex = 0xFFC62828),
        SubjectEntity(name = "Inglês", colorHex = 0xFFAD1457),
      )
    for (sub in defaults) {
      if (dao.getSubjectByName(sub.name) == null) {
        dao.insertSubject(sub)
      }
    }
  }

  suspend fun getExportSnapshot(includeSubjectsAndNotes: Boolean): AgendaShareBundle {
    val allItems = dao.getAllAgendaItemsOnce()
    val items =
      if (includeSubjectsAndNotes) {
        allItems
      } else {
        allItems.filter { !it.isDone }
      }
    val subjects = if (includeSubjectsAndNotes) dao.getAllSubjectsOnce() else emptyList()
    val slots = if (includeSubjectsAndNotes) dao.getAllClassSlotsOnce() else emptyList()
    val notes = if (includeSubjectsAndNotes) dao.getAllStudyNotesOnce() else emptyList()

    val subjectUidById = subjects.associate { it.id to it.uid }

    return AgendaShareBundle(
      version = 1,
      exportedAt = System.currentTimeMillis(),
      mode = if (includeSubjectsAndNotes) "FULL" else "EVENTS",
      subjects =
        subjects.map {
          SharedSubject(
            uid = it.uid,
            name = it.name,
            teacher = it.teacher,
            room = it.room,
            colorHex = it.colorHex,
          )
        },
      classSlots =
        slots.mapNotNull { slot ->
          val sUid = subjectUidById[slot.subjectId] ?: return@mapNotNull null
          SharedClassSlot(
            subjectUid = sUid,
            dayOfWeek = slot.dayOfWeek,
            startTime = slot.startTime,
            endTime = slot.endTime,
            roomOverride = slot.roomOverride,
          )
        },
      agendaItems =
        items.map {
          SharedAgendaItem(
            uid = it.uid,
            title = it.title,
            subjectName = it.subjectName,
            subjectColorHex = it.subjectColorHex,
            type = it.type.name,
            dueDateEpochDay = it.dueDateEpochDay,
            dueTime = it.dueTime,
            priority = it.priority.name,
            notes = it.notes,
            isDone = if (includeSubjectsAndNotes) it.isDone else false,
          )
        },
      notes =
        notes.map {
          SharedStudyNote(
            uid = it.uid,
            title = it.title,
            content = it.content,
            subjectName = it.subjectName,
            subjectColorHex = it.subjectColorHex,
            isPinned = it.isPinned,
            updatedAt = it.updatedAt,
          )
        },
    )
  }

  suspend fun importBundle(bundle: AgendaShareBundle, replaceAll: Boolean): ImportStats {
    if (replaceAll) {
      dao.clearClassSlots()
      dao.clearSubjects()
      dao.clearAgendaItems()
      dao.clearStudyNotes()
    }

    var addedSubjects = 0
    var addedSlots = 0
    var addedItems = 0
    var addedNotes = 0

    val uidToLocalSubjectId = mutableMapOf<String, Long>()

    for (sub in bundle.subjects) {
      val existing = dao.getSubjectByUid(sub.uid) ?: dao.getSubjectByName(sub.name)
      if (existing != null) {
        uidToLocalSubjectId[sub.uid] = existing.id
      } else {
        val newId =
          dao.insertSubject(
            SubjectEntity(
              uid = sub.uid,
              name = sub.name,
              teacher = sub.teacher,
              room = sub.room,
              colorHex = sub.colorHex,
            )
          )
        uidToLocalSubjectId[sub.uid] = newId
        addedSubjects++
      }
    }

    val existingSlots = dao.getAllClassSlotsOnce()
    for (slot in bundle.classSlots) {
      val localSubId = uidToLocalSubjectId[slot.subjectUid] ?: continue
      val duplicate =
        existingSlots.any {
          it.subjectId == localSubId &&
            it.dayOfWeek == slot.dayOfWeek &&
            it.startTime == slot.startTime
        }
      if (!duplicate) {
        dao.insertClassSlot(
          ClassSlotEntity(
            subjectId = localSubId,
            dayOfWeek = slot.dayOfWeek.coerceIn(1, 6),
            startTime = slot.startTime,
            endTime = slot.endTime,
            roomOverride = slot.roomOverride,
          )
        )
        addedSlots++
      }
    }

    val existingItems = dao.getAllAgendaItemsOnce()
    for (item in bundle.agendaItems) {
      val byUid = dao.getAgendaItemByUid(item.uid)
      val bySignature =
        existingItems.any {
          it.title.equals(item.title, ignoreCase = true) &&
            it.dueDateEpochDay == item.dueDateEpochDay &&
            it.subjectName.equals(item.subjectName, ignoreCase = true)
        }
      if (byUid == null && !bySignature) {
        val itemType = runCatching { AgendaItemType.valueOf(item.type) }.getOrDefault(AgendaItemType.PROVA)
        val priority = runCatching { PriorityLevel.valueOf(item.priority) }.getOrDefault(PriorityLevel.NORMAL)
        dao.insertAgendaItem(
          AgendaItemEntity(
            uid = item.uid,
            title = item.title,
            subjectName = item.subjectName,
            subjectColorHex = item.subjectColorHex,
            type = itemType,
            dueDateEpochDay = item.dueDateEpochDay,
            dueTime = item.dueTime,
            priority = priority,
            notes = item.notes,
            isDone = item.isDone,
          )
        )
        addedItems++
      }
    }

    val existingNotes = dao.getAllStudyNotesOnce()
    for (note in bundle.notes) {
      val byUid = dao.getStudyNoteByUid(note.uid)
      val bySignature =
        existingNotes.any {
          it.title.equals(note.title, ignoreCase = true) &&
            it.content == note.content
        }
      if (byUid == null && !bySignature) {
        dao.insertStudyNote(
          StudyNoteEntity(
            uid = note.uid,
            title = note.title,
            content = note.content,
            subjectName = note.subjectName,
            subjectColorHex = note.subjectColorHex,
            isPinned = note.isPinned,
            updatedAt = note.updatedAt,
          )
        )
        addedNotes++
      }
    }

    return ImportStats(
      subjectsAdded = addedSubjects,
      slotsAdded = addedSlots,
      itemsAdded = addedItems,
      notesAdded = addedNotes,
    )
  }
}

data class ImportStats(
  val subjectsAdded: Int,
  val slotsAdded: Int,
  val itemsAdded: Int,
  val notesAdded: Int,
)
