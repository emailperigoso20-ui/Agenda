package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Room
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ClassSlotWithSubject
import com.example.data.SubjectEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.MonoBadgeStyle
import com.example.util.DateUtils

@Composable
fun ScheduleScreen(
  subjects: List<SubjectEntity>,
  classSlots: List<ClassSlotWithSubject>,
  onAddSubject: () -> Unit,
  onEditSubject: (SubjectEntity) -> Unit,
  onDeleteSubject: (SubjectEntity) -> Unit,
  onAddCommonSubjects: () -> Unit,
  onAddClassSlot: (Int) -> Unit,
  onDeleteClassSlot: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Grade, 1 = Matérias
  var selectedDay by remember { mutableIntStateOf(DateUtils.currentSchoolDayOfWeek()) }

  val daySlots =
    remember(classSlots, selectedDay) {
      classSlots.filter { it.slot.dayOfWeek == selectedDay }.sortedBy { it.slot.startTime }
    }

  Column(modifier = modifier.fillMaxSize()) {
    SingleChoiceSegmentedButtonRow(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
      SegmentedButton(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        modifier = Modifier.testTag("schedule_tab_grade"),
      ) {
        Text("Grade Semanal")
      }
      SegmentedButton(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        modifier = Modifier.testTag("schedule_tab_subjects"),
      ) {
        Text("Matérias (${subjects.size})")
      }
    }

    if (selectedTab == 0) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        (1..6).forEach { day ->
          val count = classSlots.count { it.slot.dayOfWeek == day }
          FilterChip(
            selected = selectedDay == day,
            onClick = { selectedDay = day },
            label = {
              Text(if (count > 0) "${DateUtils.dayOfWeekShort(day)} ($count)" else DateUtils.dayOfWeekShort(day))
            },
            modifier = Modifier.testTag("day_chip_$day"),
          )
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = DateUtils.dayOfWeekFull(selectedDay),
              style = MaterialTheme.typography.titleLarge,
            )
            if (subjects.isNotEmpty()) {
              FilledTonalButton(
                onClick = { onAddClassSlot(selectedDay) },
                modifier = Modifier.testTag("add_slot_button"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Adicionar aula")
              }
            }
          }
        }

        if (subjects.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.MenuBook,
              title = "Cadastre suas matérias primeiro",
              subtitle =
                "Antes de montar a grade da semana, adicione as disciplinas da escola ou carregue as matérias comuns com 1 toque.",
              actionLabel = "Carregar matérias comuns",
              onAction = onAddCommonSubjects,
              actionTestTag = "load_common_subjects_button",
            )
          }
        } else if (daySlots.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.Schedule,
              title = "Nenhuma aula em ${DateUtils.dayOfWeekFull(selectedDay)}",
              subtitle = "Adicione os horários das suas aulas para visualizar sua rotina diária.",
              actionLabel = "Adicionar aula",
              onAction = { onAddClassSlot(selectedDay) },
              actionTestTag = "empty_add_slot_button",
            )
          }
        } else {
          items(daySlots, key = { it.slot.id }) { entry ->
            val subColor = Color(entry.subject.colorHex)
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = subColor.copy(alpha = 0.14f),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = entry.slot.startTime,
                      style = MonoBadgeStyle,
                      color = subColor,
                      fontWeight = FontWeight.Bold,
                    )
                    if (entry.slot.endTime.isNotBlank()) {
                      Text(
                        text = entry.slot.endTime,
                        style = MonoBadgeStyle,
                        color = subColor.copy(alpha = 0.8f),
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = entry.subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  val room = entry.slot.roomOverride.ifBlank { entry.subject.room }
                  val details = buildList {
                    if (entry.subject.teacher.isNotBlank()) add(entry.subject.teacher)
                    if (room.isNotBlank()) add("Sala $room")
                  }
                  if (details.isNotEmpty()) {
                    Text(
                      text = details.joinToString(" • "),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                IconButton(
                  onClick = { onDeleteClassSlot(entry.slot.id) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Remover aula",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onAddSubject,
              modifier = Modifier.weight(1f).testTag("new_subject_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Nova matéria")
            }
            if (subjects.isEmpty()) {
              OutlinedButton(
                onClick = onAddCommonSubjects,
                modifier = Modifier.weight(1f).testTag("preset_subjects_button"),
              ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Matérias padrão")
              }
            }
          }
        }

        if (subjects.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Filled.MenuBook,
              title = "Nenhuma matéria cadastrada",
              subtitle = "Adicione suas disciplinas para organizar provas, notas e horários por cor.",
            )
          }
        } else {
          items(subjects, key = { it.id }) { subject ->
            val subColor = Color(subject.colorHex)
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable { onEditSubject(subject) },
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(subColor))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = subject.name, style = MaterialTheme.typography.titleMedium)
                  if (subject.teacher.isNotBlank() || subject.room.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      if (subject.teacher.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          Icon(
                            Icons.Filled.PersonOutline,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                          Spacer(modifier = Modifier.width(4.dp))
                          Text(
                            subject.teacher,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                      if (subject.room.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          Icon(
                            Icons.Filled.Room,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                          Spacer(modifier = Modifier.width(4.dp))
                          Text(
                            "Sala ${subject.room}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    }
                  }
                }
                IconButton(
                  onClick = { onDeleteSubject(subject) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Excluir matéria",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
