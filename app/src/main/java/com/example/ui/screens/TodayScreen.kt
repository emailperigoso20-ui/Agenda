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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AgendaItemEntity
import com.example.data.AgendaItemType
import com.example.data.ClassSlotWithSubject
import com.example.ui.components.AgendaEventCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.MonoBadgeStyle
import com.example.util.DateUtils

@Composable
fun TodayScreen(
  agendaItems: List<AgendaItemEntity>,
  classSlots: List<ClassSlotWithSubject>,
  notesCount: Int,
  onQuickAddItem: (AgendaItemType) -> Unit,
  onQuickAddNote: () -> Unit,
  onToggleDone: (AgendaItemEntity) -> Unit,
  onEditItem: (AgendaItemEntity) -> Unit,
  onOpenSchedule: () -> Unit,
  onOpenAgenda: () -> Unit,
  onOpenShareImport: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val todayEpochDay = remember { DateUtils.todayEpochDay() }
  val todaySchoolDay = remember { DateUtils.currentSchoolDayOfWeek() }
  val todayClasses =
    remember(classSlots, todaySchoolDay) {
      classSlots.filter { it.slot.dayOfWeek == todaySchoolDay }
    }

  val pendingItems = remember(agendaItems) { agendaItems.filter { !it.isDone } }
  val upcomingItems =
    remember(pendingItems, todayEpochDay) {
      pendingItems.filter { it.dueDateEpochDay <= todayEpochDay + 14 }.take(8)
    }
  val examCount = pendingItems.count { it.type == AgendaItemType.PROVA }
  val workCount = pendingItems.count { it.type == AgendaItemType.TRABALHO }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Atmospheric hero card
    item {
      HeroSummaryCard(
        todayHeader = DateUtils.formatTodayHeader(),
        examCount = examCount,
        workCount = workCount,
        todayClassCount = todayClasses.size,
        notesCount = notesCount,
      )
    }

    // Quick creation actions
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        QuickActionPill(
          icon = Icons.Filled.Quiz,
          label = "+ Prova",
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          testTag = "quick_add_prova",
          onClick = { onQuickAddItem(AgendaItemType.PROVA) },
        )
        QuickActionPill(
          icon = Icons.Filled.Assignment,
          label = "+ Trabalho",
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          testTag = "quick_add_trabalho",
          onClick = { onQuickAddItem(AgendaItemType.TRABALHO) },
        )
        QuickActionPill(
          icon = Icons.Filled.NoteAdd,
          label = "+ Anotação",
          containerColor = MaterialTheme.colorScheme.tertiaryContainer,
          contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          testTag = "quick_add_nota",
          onClick = onQuickAddNote,
        )
        QuickActionPill(
          icon = Icons.Filled.Share,
          label = "Turma / Backup",
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          contentColor = MaterialTheme.colorScheme.onSurface,
          testTag = "quick_open_share",
          onClick = onOpenShareImport,
        )
      }
    }

    // Today's classes section
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Aulas de ${DateUtils.dayOfWeekFull(todaySchoolDay)}",
          style = MaterialTheme.typography.titleLarge,
        )
        TextButton(onClick = onOpenSchedule, modifier = Modifier.testTag("see_full_schedule")) {
          Text("Ver grade")
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      if (todayClasses.isEmpty()) {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(MaterialTheme.shapes.medium)
              .clickable(onClick = onOpenSchedule),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text("Sem aulas cadastradas hoje", style = MaterialTheme.typography.titleSmall)
              Text(
                "Toque para montar sua grade de horários escolar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          todayClasses.forEach { entry ->
            val subColor = Color(entry.subject.colorHex)
            Surface(
              modifier = Modifier.width(156.dp),
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
              border = BorderStroke(1.dp, subColor.copy(alpha = 0.35f)),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(subColor))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "${entry.slot.startTime}–${entry.slot.endTime}",
                    style = MonoBadgeStyle,
                    color = subColor,
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = entry.subject.name,
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                val room = entry.slot.roomOverride.ifBlank { entry.subject.room }
                if (room.isNotBlank()) {
                  Text(
                    text = "Sala $room",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Upcoming exams & deadlines
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(text = "Próximas provas e prazos", style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onOpenAgenda, modifier = Modifier.testTag("see_all_agenda")) {
          Text("Ver tudo (${pendingItems.size})")
        }
      }
    }

    if (upcomingItems.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Filled.EventAvailable,
          title = "Agenda livre nos próximos dias",
          subtitle =
            "Adicione suas próximas provas, trabalhos e tarefas ou importe o código compartilhado por um colega da turma.",
          actionLabel = "Adicionar compromisso",
          onAction = { onQuickAddItem(AgendaItemType.PROVA) },
          actionTestTag = "empty_today_add_button",
        )
      }
    } else {
      items(upcomingItems, key = { it.id }) { item ->
        AgendaEventCard(
          item = item,
          onToggleDone = { onToggleDone(item) },
          onClick = { onEditItem(item) },
        )
      }
    }

    // Offline & backup reminder banner matching Section 6 & 12 of the guide
    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.QrCode2,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Funciona 100% offline no aparelho",
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text =
                "Use Compartilhar para enviar provas para a turma ou guardar um código de backup.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          FilledTonalButton(
            onClick = onOpenShareImport,
            modifier = Modifier.testTag("today_share_banner_button"),
          ) {
            Text("Abrir")
          }
        }
      }
    }
  }
}

@Composable
private fun HeroSummaryCard(
  todayHeader: String,
  examCount: Int,
  workCount: Int,
  todayClassCount: Int,
  notesCount: Int,
) {
  val gradientBrush =
    Brush.linearGradient(
      colors = listOf(Color(0xFF1A62BD), Color(0xFF103E7A)),
    )
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.extraLarge)
        .background(gradientBrush)
        .drawBehind {
          drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = size.height * 0.65f,
            center = Offset(size.width * 0.92f, size.height * 0.15f),
          )
          drawCircle(
            color = Color(0xFFF09A3E).copy(alpha = 0.18f),
            radius = size.height * 0.35f,
            center = Offset(size.width * 0.85f, size.height * 0.88f),
          )
        }
        .padding(20.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = todayHeader,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.82f),
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Sua rotina escolar",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
        }
        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.16f),
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.AutoStories,
              contentDescription = null,
              tint = Color.White,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HeroStatBadge(
          count = examCount.toString(),
          label = if (examCount == 1) "Prova" else "Provas",
          modifier = Modifier.weight(1f),
        )
        HeroStatBadge(
          count = workCount.toString(),
          label = if (workCount == 1) "Trabalho" else "Trabalhos",
          modifier = Modifier.weight(1f),
        )
        HeroStatBadge(
          count = todayClassCount.toString(),
          label = if (todayClassCount == 1) "Aula hoje" else "Aulas hoje",
          modifier = Modifier.weight(1f),
        )
        HeroStatBadge(
          count = notesCount.toString(),
          label = if (notesCount == 1) "Nota" else "Notas",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun HeroStatBadge(count: String, label: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = Color.White.copy(alpha = 0.14f),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = count,
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.85f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun QuickActionPill(
  icon: ImageVector,
  label: String,
  containerColor: Color,
  contentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
      )
    }
  }
}
