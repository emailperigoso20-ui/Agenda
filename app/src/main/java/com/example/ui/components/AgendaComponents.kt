package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AgendaItemEntity
import com.example.data.AgendaItemType
import com.example.data.PriorityLevel
import com.example.data.StudyNoteEntity
import com.example.data.SubjectEntity
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.StatusImportant
import com.example.ui.theme.StatusImportantBg
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBg
import com.example.ui.theme.SubjectColors
import com.example.util.DateUtils

@Composable
fun AgendaEventCard(
  item: AgendaItemEntity,
  onToggleDone: () -> Unit,
  onClick: () -> Unit,
  onDelete: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val today = remember { DateUtils.todayEpochDay() }
  val daysDiff = item.dueDateEpochDay - today
  val badgeLabel = DateUtils.formatRelativeBadge(item.dueDateEpochDay, item.isDone)
  val subjectColor = Color(item.subjectColorHex)

  val (badgeBg, badgeText) =
    when {
      item.isDone -> StatusSuccessBg to StatusSuccess
      daysDiff < 0 -> StatusUrgentBg to StatusUrgent
      daysDiff == 0L || item.priority == PriorityLevel.URGENTE -> StatusUrgentBg to StatusUrgent
      daysDiff == 1L || item.priority == PriorityLevel.IMPORTANTE ->
        StatusImportantBg to StatusImportant
      else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

  val cardAlpha = if (item.isDone) 0.68f else 1f
  val containerColor by
    animateColorAsState(
      targetValue =
        if (item.isDone) MaterialTheme.colorScheme.surfaceContainerLow
        else MaterialTheme.colorScheme.surface,
      label = "cardColor",
    )

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .alpha(cardAlpha)
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("agenda_item_card_${item.id}"),
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    tonalElevation = if (item.isDone) 0.dp else 2.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      // Subject color accent stripe
      Box(
        modifier =
          Modifier.width(4.dp)
            .height(54.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(subjectColor)
      )
      Spacer(modifier = Modifier.width(12.dp))

      IconButton(
        onClick = onToggleDone,
        modifier =
          Modifier.size(36.dp)
            .minimumInteractiveComponentSize()
            .testTag("toggle_done_button_${item.id}"),
      ) {
        Icon(
          imageVector =
            if (item.isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
          contentDescription =
            if (item.isDone) "Marcar como pendente" else "Marcar como concluído",
          tint = if (item.isDone) StatusSuccess else subjectColor,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = subjectColor.copy(alpha = 0.14f),
          ) {
            Text(
              text = item.type.label,
              style = MaterialTheme.typography.labelSmall,
              color = subjectColor,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          if (item.subjectName.isNotBlank()) {
            Text(
              text = item.subjectName,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = item.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        if (item.notes.isNotBlank()) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = item.notes,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
            Text(
              text = badgeLabel,
              style = MaterialTheme.typography.labelSmall,
              color = badgeText,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.CalendarToday,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text =
                buildString {
                  append(DateUtils.formatShortDate(item.dueDateEpochDay))
                  if (item.dueTime.isNotBlank()) {
                    append(" • ${item.dueTime}")
                  }
                },
              style = MonoBadgeStyle,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (onDelete != null) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_item_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = "Excluir item",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  actionTestTag: String = "empty_action_button",
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onAction, modifier = Modifier.testTag(actionTestTag)) {
          Text(actionLabel)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AgendaItemEditorSheet(
  initialItem: AgendaItemEntity? = null,
  initialType: AgendaItemType = AgendaItemType.PROVA,
  subjects: List<SubjectEntity>,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    subjectName: String,
    subjectColorHex: Long,
    type: AgendaItemType,
    dueDateEpochDay: Long,
    dueTime: String,
    priority: PriorityLevel,
    notes: String,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var title by remember { mutableStateOf(initialItem?.title ?: "") }
  var subjectName by remember { mutableStateOf(initialItem?.subjectName ?: "") }
  var subjectColorHex by remember {
    mutableLongStateOf(initialItem?.subjectColorHex ?: SubjectColors.first())
  }
  var selectedType by remember { mutableStateOf(initialItem?.type ?: initialType) }
  var dueDateEpochDay by remember {
    mutableLongStateOf(initialItem?.dueDateEpochDay ?: DateUtils.todayEpochDay())
  }
  var dueTime by remember { mutableStateOf(initialItem?.dueTime ?: "") }
  var priority by remember { mutableStateOf(initialItem?.priority ?: PriorityLevel.NORMAL) }
  var notes by remember { mutableStateOf(initialItem?.notes ?: "") }
  var showDatePicker by remember { mutableStateOf(false) }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = if (initialItem == null) "Novo compromisso escolar" else "Editar compromisso",
        style = MaterialTheme.typography.headlineSmall,
      )

      // Type chips
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AgendaItemType.entries.forEach { type ->
          FilterChip(
            selected = selectedType == type,
            onClick = { selectedType = type },
            label = { Text(type.label) },
            modifier = Modifier.testTag("type_chip_${type.name.lowercase()}"),
          )
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Título (ex.: Prova de Equações, Trabalho de História)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("agenda_title_input"),
      )

      OutlinedTextField(
        value = subjectName,
        onValueChange = { input ->
          subjectName = input
          val match = subjects.firstOrNull { it.name.equals(input.trim(), ignoreCase = true) }
          if (match != null) {
            subjectColorHex = match.colorHex
          }
        },
        label = { Text("Matéria") },
        leadingIcon = { Icon(Icons.Filled.MenuBook, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("agenda_subject_input"),
      )

      if (subjects.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          subjects.forEach { subject ->
            val selected = subjectName.equals(subject.name, ignoreCase = true)
            FilterChip(
              selected = selected,
              onClick = {
                subjectName = subject.name
                subjectColorHex = subject.colorHex
              },
              label = { Text(subject.name) },
              leadingIcon = {
                Box(
                  modifier =
                    Modifier.size(10.dp).clip(CircleShape).background(Color(subject.colorHex))
                )
              },
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = { showDatePicker = true },
          modifier = Modifier.weight(1.2f).height(54.dp).testTag("agenda_date_button"),
          shape = MaterialTheme.shapes.small,
        ) {
          Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(DateUtils.formatFullDate(dueDateEpochDay), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        OutlinedTextField(
          value = dueTime,
          onValueChange = { if (it.length <= 5) dueTime = it },
          label = { Text("Hora (opc.)") },
          placeholder = { Text("08:00") },
          leadingIcon = { Icon(Icons.Filled.AccessTime, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.weight(0.9f).testTag("agenda_time_input"),
        )
      }

      Text(text = "Prioridade", style = MaterialTheme.typography.labelLarge)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PriorityLevel.entries.forEach { level ->
          FilterChip(
            selected = priority == level,
            onClick = { priority = level },
            label = { Text(level.label) },
            leadingIcon =
              if (priority == level) {
                { Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp)) }
              } else null,
          )
        }
      }

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("Conteúdo / Observações (capítulos, páginas, grupo...)") },
        leadingIcon = { Icon(Icons.Filled.EventNote, contentDescription = null) },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("agenda_notes_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).testTag("cancel_agenda_button"),
        ) {
          Text("Cancelar")
        }
        Button(
          onClick = {
            if (title.isNotBlank()) {
              onSave(
                title,
                subjectName,
                subjectColorHex,
                selectedType,
                dueDateEpochDay,
                dueTime,
                priority,
                notes,
              )
            }
          },
          enabled = title.isNotBlank(),
          modifier = Modifier.weight(1f).testTag("save_agenda_button"),
        ) {
          Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Salvar")
        }
      }
    }
  }

  if (showDatePicker) {
    val pickerState =
      rememberDatePickerState(
        initialSelectedDateMillis = DateUtils.epochDayToUtcPickerMillis(dueDateEpochDay)
      )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let {
              dueDateEpochDay = DateUtils.utcPickerMillisToEpochDay(it)
            }
            showDatePicker = false
          }
        ) {
          Text("Confirmar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }
}

@Composable
fun SubjectEditorDialog(
  initialSubject: SubjectEntity? = null,
  onDismiss: () -> Unit,
  onSave: (name: String, teacher: String, room: String, colorHex: Long) -> Unit,
) {
  var name by remember { mutableStateOf(initialSubject?.name ?: "") }
  var teacher by remember { mutableStateOf(initialSubject?.teacher ?: "") }
  var room by remember { mutableStateOf(initialSubject?.room ?: "") }
  var selectedColor by remember {
    mutableLongStateOf(initialSubject?.colorHex ?: SubjectColors.first())
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(if (initialSubject == null) "Nova matéria" else "Editar matéria")
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nome da matéria") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("subject_name_input"),
        )
        OutlinedTextField(
          value = teacher,
          onValueChange = { teacher = it },
          label = { Text("Professor(a) (opcional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = room,
          onValueChange = { room = it },
          label = { Text("Sala / Turma (opcional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Cor da matéria", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SubjectColors.forEach { hex ->
            val isSelected = selectedColor == hex
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .background(Color(hex))
                  .border(
                    width = if (isSelected) 3.dp else 0.dp,
                    color =
                      if (isSelected) MaterialTheme.colorScheme.onSurface
                      else Color.Transparent,
                    shape = CircleShape,
                  )
                  .clickable { selectedColor = hex },
              contentAlignment = Alignment.Center,
            ) {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Cor selecionada",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, teacher, room, selectedColor) },
        enabled = name.isNotBlank(),
        modifier = Modifier.testTag("save_subject_button"),
      ) {
        Text("Salvar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}

@Composable
fun ClassSlotEditorDialog(
  subjects: List<SubjectEntity>,
  initialDayOfWeek: Int,
  onDismiss: () -> Unit,
  onSave: (subjectId: Long, dayOfWeek: Int, startTime: String, endTime: String, room: String) -> Unit,
) {
  var selectedSubjectId by remember { mutableLongStateOf(subjects.firstOrNull()?.id ?: 0L) }
  var dayOfWeek by remember { mutableIntStateOf(initialDayOfWeek) }
  var startTime by remember { mutableStateOf("07:30") }
  var endTime by remember { mutableStateOf("08:20") }
  var roomOverride by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Adicionar aula ao horário") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Matéria", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          subjects.forEach { subject ->
            FilterChip(
              selected = selectedSubjectId == subject.id,
              onClick = { selectedSubjectId = subject.id },
              label = { Text(subject.name) },
              leadingIcon = {
                Box(
                  modifier =
                    Modifier.size(10.dp).clip(CircleShape).background(Color(subject.colorHex))
                )
              },
            )
          }
        }

        Text("Dia da semana", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          (1..6).forEach { day ->
            FilterChip(
              selected = dayOfWeek == day,
              onClick = { dayOfWeek = day },
              label = { Text(DateUtils.dayOfWeekShort(day)) },
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = startTime,
            onValueChange = { if (it.length <= 5) startTime = it },
            label = { Text("Início") },
            placeholder = { Text("07:30") },
            leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("slot_start_input"),
          )
          OutlinedTextField(
            value = endTime,
            onValueChange = { if (it.length <= 5) endTime = it },
            label = { Text("Fim") },
            placeholder = { Text("08:20") },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("slot_end_input"),
          )
        }

        OutlinedTextField(
          value = roomOverride,
          onValueChange = { roomOverride = it },
          label = { Text("Sala (opcional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (selectedSubjectId != 0L && startTime.isNotBlank()) {
            onSave(selectedSubjectId, dayOfWeek, startTime, endTime, roomOverride)
          }
        },
        enabled = selectedSubjectId != 0L && startTime.isNotBlank(),
        modifier = Modifier.testTag("save_slot_button"),
      ) {
        Text("Adicionar")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancelar") }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyNoteEditorSheet(
  initialNote: StudyNoteEntity? = null,
  subjects: List<SubjectEntity>,
  onDismiss: () -> Unit,
  onSave: (title: String, content: String, subjectName: String, subjectColorHex: Long) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember { mutableStateOf(initialNote?.title ?: "") }
  var content by remember { mutableStateOf(initialNote?.content ?: "") }
  var subjectName by remember { mutableStateOf(initialNote?.subjectName ?: "") }
  var subjectColorHex by remember {
    mutableLongStateOf(initialNote?.subjectColorHex ?: SubjectColors.first())
  }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = if (initialNote == null) "Nova anotação" else "Editar anotação",
        style = MaterialTheme.typography.headlineSmall,
      )

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Título da anotação") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
      )

      if (subjects.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AssistChip(
            onClick = {
              subjectName = ""
              subjectColorHex = SubjectColors.first()
            },
            label = { Text("Geral") },
          )
          subjects.forEach { subject ->
            FilterChip(
              selected = subjectName.equals(subject.name, ignoreCase = true),
              onClick = {
                subjectName = subject.name
                subjectColorHex = subject.colorHex
              },
              label = { Text(subject.name) },
              leadingIcon = {
                Box(
                  modifier =
                    Modifier.size(10.dp).clip(CircleShape).background(Color(subject.colorHex))
                )
              },
            )
          }
        }
      }

      OutlinedTextField(
        value = content,
        onValueChange = { content = it },
        label = { Text("Escreva seus resumos, fórmulas ou lembretes...") },
        minLines = 5,
        maxLines = 10,
        modifier = Modifier.fillMaxWidth().testTag("note_content_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
          Text("Cancelar")
        }
        Button(
          onClick = { onSave(title, content, subjectName, subjectColorHex) },
          enabled = title.isNotBlank() || content.isNotBlank(),
          modifier = Modifier.weight(1f).testTag("save_note_button"),
        ) {
          Text("Salvar")
        }
      }
    }
  }
}
