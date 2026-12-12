package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgendaDatabase
import com.example.data.AgendaItemEntity
import com.example.data.AgendaItemType
import com.example.data.AgendaRepository
import com.example.data.AgendaShareBundle
import com.example.data.ClassSlotEntity
import com.example.data.ClassSlotWithSubject
import com.example.data.PriorityLevel
import com.example.data.ShareCodec
import com.example.data.StudyNoteEntity
import com.example.data.SubjectEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShareUiState(
  val generatedCode: String = "",
  val exportSummary: String = "",
  val includeFullBackup: Boolean = false,
  val importInput: String = "",
  val importPreview: AgendaShareBundle? = null,
  val importError: String? = null,
)

class AgendaViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: AgendaRepository

  init {
    val db = AgendaDatabase.getInstance(application)
    repository = AgendaRepository(db.agendaDao())
  }

  val agendaItems: StateFlow<List<AgendaItemEntity>> =
    repository.agendaItems.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val subjects: StateFlow<List<SubjectEntity>> =
    repository.subjects.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val classSlots: StateFlow<List<ClassSlotWithSubject>> =
    repository.classSlots.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val studyNotes: StateFlow<List<StudyNoteEntity>> =
    repository.studyNotes.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _shareState = MutableStateFlow(ShareUiState())
  val shareState: StateFlow<ShareUiState> = _shareState.asStateFlow()

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  fun saveAgendaItem(
    existingId: Long = 0L,
    existingUid: String? = null,
    title: String,
    subjectName: String,
    subjectColorHex: Long,
    type: AgendaItemType,
    dueDateEpochDay: Long,
    dueTime: String,
    priority: PriorityLevel,
    notes: String,
    isDone: Boolean = false,
  ) {
    val cleanTitle = title.trim()
    if (cleanTitle.isEmpty()) return
    viewModelScope.launch {
      val item =
        if (existingId != 0L && existingUid != null) {
          AgendaItemEntity(
            id = existingId,
            uid = existingUid,
            title = cleanTitle,
            subjectName = subjectName.trim(),
            subjectColorHex = subjectColorHex,
            type = type,
            dueDateEpochDay = dueDateEpochDay,
            dueTime = dueTime.trim(),
            priority = priority,
            notes = notes.trim(),
            isDone = isDone,
          )
        } else {
          AgendaItemEntity(
            title = cleanTitle,
            subjectName = subjectName.trim(),
            subjectColorHex = subjectColorHex,
            type = type,
            dueDateEpochDay = dueDateEpochDay,
            dueTime = dueTime.trim(),
            priority = priority,
            notes = notes.trim(),
            isDone = isDone,
          )
        }
      repository.saveAgendaItem(item)
      _messages.tryEmit(if (existingId == 0L) "${type.label} adicionada!" else "Alterações salvas!")
    }
  }

  fun toggleAgendaItemDone(item: AgendaItemEntity) {
    viewModelScope.launch {
      val next = !item.isDone
      repository.toggleAgendaItemDone(item.id, next)
      _messages.tryEmit(if (next) "Marcado como concluído" else "Reaberto na agenda")
    }
  }

  fun deleteAgendaItem(id: Long) {
    viewModelScope.launch {
      repository.deleteAgendaItem(id)
      _messages.tryEmit("Item removido da agenda")
    }
  }

  fun saveSubject(
    existingId: Long = 0L,
    existingUid: String? = null,
    name: String,
    teacher: String,
    room: String,
    colorHex: Long,
  ) {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return
    viewModelScope.launch {
      val entity =
        if (existingId != 0L && existingUid != null) {
          SubjectEntity(
            id = existingId,
            uid = existingUid,
            name = cleanName,
            teacher = teacher.trim(),
            room = room.trim(),
            colorHex = colorHex,
          )
        } else {
          SubjectEntity(
            name = cleanName,
            teacher = teacher.trim(),
            room = room.trim(),
            colorHex = colorHex,
          )
        }
      repository.saveSubject(entity)
      _messages.tryEmit(if (existingId == 0L) "Matéria cadastrada!" else "Matéria atualizada!")
    }
  }

  fun deleteSubject(id: Long) {
    viewModelScope.launch {
      repository.deleteSubject(id)
      _messages.tryEmit("Matéria removida")
    }
  }

  fun addCommonSubjects() {
    viewModelScope.launch {
      repository.addCommonBrazilianSubjects()
      _messages.tryEmit("Matérias principais adicionadas!")
    }
  }

  fun addClassSlot(
    subjectId: Long,
    dayOfWeek: Int,
    startTime: String,
    endTime: String,
    roomOverride: String,
  ) {
    viewModelScope.launch {
      repository.addClassSlot(
        ClassSlotEntity(
          subjectId = subjectId,
          dayOfWeek = dayOfWeek,
          startTime = startTime.trim(),
          endTime = endTime.trim(),
          roomOverride = roomOverride.trim(),
        )
      )
      _messages.tryEmit("Horário de aula adicionado!")
    }
  }

  fun deleteClassSlot(id: Long) {
    viewModelScope.launch {
      repository.deleteClassSlot(id)
      _messages.tryEmit("Horário removido")
    }
  }

  fun saveStudyNote(
    existingId: Long = 0L,
    existingUid: String? = null,
    title: String,
    content: String,
    subjectName: String,
    subjectColorHex: Long,
    isPinned: Boolean = false,
  ) {
    val cleanTitle = title.trim().ifEmpty { "Anotação rápida" }
    val cleanContent = content.trim()
    if (cleanContent.isEmpty() && title.trim().isEmpty()) return
    viewModelScope.launch {
      val note =
        if (existingId != 0L && existingUid != null) {
          StudyNoteEntity(
            id = existingId,
            uid = existingUid,
            title = cleanTitle,
            content = cleanContent,
            subjectName = subjectName.trim(),
            subjectColorHex = subjectColorHex,
            isPinned = isPinned,
          )
        } else {
          StudyNoteEntity(
            title = cleanTitle,
            content = cleanContent,
            subjectName = subjectName.trim(),
            subjectColorHex = subjectColorHex,
            isPinned = isPinned,
          )
        }
      repository.saveStudyNote(note)
      _messages.tryEmit("Anotação salva!")
    }
  }

  fun toggleNotePinned(note: StudyNoteEntity) {
    viewModelScope.launch { repository.toggleNotePinned(note.id, !note.isPinned) }
  }

  fun deleteStudyNote(id: Long) {
    viewModelScope.launch {
      repository.deleteStudyNote(id)
      _messages.tryEmit("Anotação apagada")
    }
  }

  fun generateShareCode(includeFullBackup: Boolean) {
    viewModelScope.launch {
      val snapshot = repository.getExportSnapshot(includeSubjectsAndNotes = includeFullBackup)
      val totalCount =
        snapshot.agendaItems.size + snapshot.subjects.size + snapshot.notes.size
      if (totalCount == 0) {
        _shareState.value =
          _shareState.value.copy(
            generatedCode = "",
            includeFullBackup = includeFullBackup,
            exportSummary = "Nada para exportar ainda. Adicione provas, matérias ou anotações primeiro.",
          )
        return@launch
      }
      val code = ShareCodec.encode(snapshot)
      val summaryParts = buildList {
        if (snapshot.agendaItems.isNotEmpty()) {
          add("${snapshot.agendaItems.size} item(ns) na agenda")
        }
        if (snapshot.subjects.isNotEmpty()) {
          add("${snapshot.subjects.size} matéria(s)")
        }
        if (snapshot.classSlots.isNotEmpty()) {
          add("${snapshot.classSlots.size} horário(s)")
        }
        if (snapshot.notes.isNotEmpty()) {
          add("${snapshot.notes.size} anotação(ões)")
        }
      }
      _shareState.value =
        _shareState.value.copy(
          generatedCode = code,
          includeFullBackup = includeFullBackup,
          exportSummary = summaryParts.joinToString(" • "),
        )
    }
  }

  fun updateImportInput(text: String) {
    _shareState.value =
      _shareState.value.copy(
        importInput = text,
        importError = null,
        importPreview = null,
      )
  }

  fun previewImportCode() {
    val result = ShareCodec.decode(_shareState.value.importInput)
    result
      .onSuccess { bundle ->
        _shareState.value =
          _shareState.value.copy(importPreview = bundle, importError = null)
      }
      .onFailure { err ->
        _shareState.value =
          _shareState.value.copy(
            importPreview = null,
            importError = err.message ?: "Código inválido.",
          )
      }
  }

  fun confirmImport(replaceAll: Boolean) {
    val bundle = _shareState.value.importPreview ?: return
    viewModelScope.launch {
      val stats = repository.importBundle(bundle, replaceAll = replaceAll)
      val total =
        stats.itemsAdded + stats.subjectsAdded + stats.slotsAdded + stats.notesAdded
      _shareState.value =
        _shareState.value.copy(
          importInput = "",
          importPreview = null,
          importError = null,
        )
      val msg =
        if (total == 0) {
          "Todos os itens do código já estavam na sua agenda."
        } else {
          "Importado: ${stats.itemsAdded} evento(s), ${stats.subjectsAdded} matéria(s), ${stats.notesAdded} nota(s)."
        }
      _messages.tryEmit(msg)
    }
  }
}
