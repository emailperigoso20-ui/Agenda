package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudyNoteEntity
import com.example.ui.components.EmptyStateCard
import com.example.util.DateUtils

@Composable
fun NotesScreen(
  notes: List<StudyNoteEntity>,
  onAddNote: () -> Unit,
  onEditNote: (StudyNoteEntity) -> Unit,
  onTogglePin: (StudyNoteEntity) -> Unit,
  onDeleteNote: (StudyNoteEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }

  val filteredNotes =
    remember(notes, searchQuery) {
      val q = searchQuery.trim()
      if (q.isEmpty()) notes
      else {
        notes.filter {
          it.title.contains(q, ignoreCase = true) ||
            it.content.contains(q, ignoreCase = true) ||
            it.subjectName.contains(q, ignoreCase = true)
        }
      }
    }

  Column(modifier = modifier.fillMaxSize()) {
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Buscar nas anotações...") },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Filled.Close, contentDescription = "Limpar busca")
          }
        }
      },
      singleLine = true,
      shape = MaterialTheme.shapes.large,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .testTag("notes_search_input"),
    )

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 88.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (filteredNotes.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Filled.Description,
            title = if (searchQuery.isBlank()) "Seu caderno de anotações" else "Nenhuma nota encontrada",
            subtitle =
              if (searchQuery.isBlank())
                "Guarde resumos de aula, fórmulas, links de pesquisa e lembretes salvos offline no aparelho."
              else "Tente outra palavra-chave.",
            actionLabel = if (searchQuery.isBlank()) "Criar anotação" else null,
            onAction = if (searchQuery.isBlank()) onAddNote else null,
            actionTestTag = "notes_empty_add",
          )
        }
      } else {
        items(filteredNotes, key = { it.id }) { note ->
          val accent = Color(note.subjectColorHex)
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { onEditNote(note) }
                .testTag("note_card_${note.id}"),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = if (note.isPinned) 3.dp else 1.dp,
            border =
              BorderStroke(
                width = 1.dp,
                color =
                  if (note.isPinned) accent.copy(alpha = 0.55f)
                  else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
              ),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (note.subjectName.isNotBlank()) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accent))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = note.subjectName,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                      )
                    }
                  }
                  Spacer(modifier = Modifier.weight(1f))
                } else {
                  Spacer(modifier = Modifier.weight(1f))
                }

                IconButton(
                  onClick = { onTogglePin(note) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector =
                      if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (note.isPinned) "Desafixar" else "Fixar nota",
                    tint =
                      if (note.isPinned) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                IconButton(
                  onClick = { onDeleteNote(note) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Apagar anotação",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )

              if (note.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = note.content,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 4,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Atualizada em ${DateUtils.formatTimestamp(note.updatedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
              )
            }
          }
        }
      }
    }
  }
}
