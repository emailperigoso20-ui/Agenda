package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AgendaItemEntity
import com.example.data.AgendaItemType
import com.example.ui.components.AgendaEventCard
import com.example.ui.components.EmptyStateCard

enum class AgendaFilter(val label: String) {
  PENDENTES("Pendentes"),
  TUDO("Tudo"),
  PROVAS("Provas"),
  TRABALHOS("Trabalhos"),
  TAREFAS("Tarefas"),
  CONCLUIDOS("Concluídos"),
}

@Composable
fun AgendaScreen(
  agendaItems: List<AgendaItemEntity>,
  onToggleDone: (AgendaItemEntity) -> Unit,
  onEditItem: (AgendaItemEntity) -> Unit,
  onDeleteItem: (AgendaItemEntity) -> Unit,
  onAddNew: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf(AgendaFilter.PENDENTES) }

  val filteredItems =
    remember(agendaItems, searchQuery, selectedFilter) {
      val query = searchQuery.trim()
      agendaItems.filter { item ->
        val matchesFilter =
          when (selectedFilter) {
            AgendaFilter.PENDENTES -> !item.isDone
            AgendaFilter.TUDO -> true
            AgendaFilter.PROVAS -> item.type == AgendaItemType.PROVA && !item.isDone
            AgendaFilter.TRABALHOS -> item.type == AgendaItemType.TRABALHO && !item.isDone
            AgendaFilter.TAREFAS -> item.type == AgendaItemType.TAREFA && !item.isDone
            AgendaFilter.CONCLUIDOS -> item.isDone
          }
        val matchesQuery =
          query.isEmpty() ||
            item.title.contains(query, ignoreCase = true) ||
            item.subjectName.contains(query, ignoreCase = true) ||
            item.notes.contains(query, ignoreCase = true)
        matchesFilter && matchesQuery
      }
    }

  Column(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Buscar prova, trabalho ou matéria...") },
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
        modifier = Modifier.fillMaxWidth().testTag("agenda_search_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AgendaFilter.entries.forEach { filter ->
          FilterChip(
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            label = { Text(filter.label) },
            modifier = Modifier.testTag("agenda_filter_${filter.name.lowercase()}"),
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (filteredItems.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Filled.EventNote,
            title =
              if (searchQuery.isNotBlank()) "Nenhum item encontrado"
              else "Nenhum compromisso em ${selectedFilter.label}",
            subtitle =
              if (searchQuery.isNotBlank()) "Tente buscar por outra palavra ou matéria."
              else "Toque no botão + para cadastrar uma prova, trabalho ou tarefa.",
            actionLabel = if (searchQuery.isBlank()) "Novo compromisso" else null,
            onAction = if (searchQuery.isBlank()) onAddNew else null,
            actionTestTag = "agenda_empty_add",
          )
        }
      } else {
        item {
          Text(
            text = "${filteredItems.size} compromisso(s)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        items(filteredItems, key = { it.id }) { item ->
          AgendaEventCard(
            item = item,
            onToggleDone = { onToggleDone(item) },
            onClick = { onEditItem(item) },
            onDelete = { onDeleteItem(item) },
          )
        }
      }
    }
  }
}
