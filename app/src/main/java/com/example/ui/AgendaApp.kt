package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AgendaItemEntity
import com.example.data.AgendaItemType
import com.example.data.StudyNoteEntity
import com.example.data.SubjectEntity
import com.example.ui.components.AgendaItemEditorSheet
import com.example.ui.components.ClassSlotEditorDialog
import com.example.ui.components.StudyNoteEditorSheet
import com.example.ui.components.SubjectEditorDialog
import com.example.ui.screens.AgendaScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.ShareImportScreen
import com.example.ui.screens.TodayScreen
import com.example.util.DateUtils
import kotlinx.coroutines.launch

const val ROUTE_TODAY = "hoje"
const val ROUTE_AGENDA = "agenda"
const val ROUTE_SCHEDULE = "horarios"
const val ROUTE_NOTES = "notas"
const val ROUTE_SHARE_IMPORT = "compartilhar"

private data class TopLevelDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TopLevelDestinations =
  listOf(
    TopLevelDestination(ROUTE_TODAY, "Hoje", Icons.Filled.Home, Icons.Outlined.Home, "nav_hoje"),
    TopLevelDestination(
      ROUTE_AGENDA,
      "Agenda",
      Icons.Filled.EventNote,
      Icons.Outlined.EventNote,
      "nav_agenda",
    ),
    TopLevelDestination(
      ROUTE_SCHEDULE,
      "Horários",
      Icons.Filled.CalendarMonth,
      Icons.Outlined.CalendarMonth,
      "nav_horarios",
    ),
    TopLevelDestination(
      ROUTE_NOTES,
      "Notas",
      Icons.Filled.Description,
      Icons.Outlined.Description,
      "nav_notas",
    ),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaApp(viewModel: AgendaViewModel = viewModel()) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_TODAY

  val agendaItems by viewModel.agendaItems.collectAsStateWithLifecycle()
  val subjects by viewModel.subjects.collectAsStateWithLifecycle()
  val classSlots by viewModel.classSlots.collectAsStateWithLifecycle()
  val studyNotes by viewModel.studyNotes.collectAsStateWithLifecycle()
  val shareState by viewModel.shareState.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LaunchedEffect(Unit) {
    viewModel.messages.collect { message -> snackbarHostState.showSnackbar(message) }
  }

  // Modal / Dialog states
  var showAgendaEditor by remember { mutableStateOf(false) }
  var editingAgendaItem by remember { mutableStateOf<AgendaItemEntity?>(null) }
  var defaultAgendaType by remember { mutableStateOf(AgendaItemType.PROVA) }

  var showNoteEditor by remember { mutableStateOf(false) }
  var editingNote by remember { mutableStateOf<StudyNoteEntity?>(null) }

  var showSubjectEditor by remember { mutableStateOf(false) }
  var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }

  var showSlotEditor by remember { mutableStateOf(false) }
  var slotInitialDay by remember { mutableIntStateOf(DateUtils.currentSchoolDayOfWeek()) }

  val isShareScreen = currentRoute == ROUTE_SHARE_IMPORT

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail && !isShareScreen) {
        NavigationRail(modifier = Modifier.fillMaxHeight()) {
          Spacer(modifier = Modifier.weight(1f))
          TopLevelDestinations.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTab(dest.route) },
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = dest.label,
                )
              },
              label = { Text(dest.label) },
              modifier = Modifier.testTag(dest.testTag),
            )
          }
          Spacer(modifier = Modifier.weight(1f))
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          if (!isShareScreen) {
            CenterAlignedTopAppBar(
              title = {
                Text(
                  text =
                    when (currentRoute) {
                      ROUTE_AGENDA -> "Provas e Tarefas"
                      ROUTE_SCHEDULE -> "Grade e Matérias"
                      ROUTE_NOTES -> "Anotações"
                      else -> "Agenda Escolar"
                    },
                  style = MaterialTheme.typography.titleLarge,
                )
              },
              actions = {
                FilledTonalButton(
                  onClick = { navController.navigate(ROUTE_SHARE_IMPORT) },
                  modifier = Modifier.padding(end = 10.dp).testTag("topbar_share_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Compartilhar")
                }
              },
            )
          }
        },
        bottomBar = {
          if (!useNavRail && !isShareScreen) {
            NavigationBar {
              TopLevelDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTab(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = { Text(dest.label) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
        floatingActionButton = {
          if (!isShareScreen && currentRoute != ROUTE_TODAY) {
            FloatingActionButton(
              onClick = {
                when (currentRoute) {
                  ROUTE_AGENDA -> {
                    editingAgendaItem = null
                    defaultAgendaType = AgendaItemType.PROVA
                    showAgendaEditor = true
                  }
                  ROUTE_SCHEDULE -> {
                    editingSubject = null
                    showSubjectEditor = true
                  }
                  ROUTE_NOTES -> {
                    editingNote = null
                    showNoteEditor = true
                  }
                }
              },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("main_fab"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = "Adicionar")
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_TODAY,
            modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
          ) {
            composable(ROUTE_TODAY) {
              TodayScreen(
                agendaItems = agendaItems,
                classSlots = classSlots,
                notesCount = studyNotes.size,
                onQuickAddItem = { type ->
                  editingAgendaItem = null
                  defaultAgendaType = type
                  showAgendaEditor = true
                },
                onQuickAddNote = {
                  editingNote = null
                  showNoteEditor = true
                },
                onToggleDone = viewModel::toggleAgendaItemDone,
                onEditItem = { item ->
                  editingAgendaItem = item
                  showAgendaEditor = true
                },
                onOpenSchedule = { navigateToTab(ROUTE_SCHEDULE) },
                onOpenAgenda = { navigateToTab(ROUTE_AGENDA) },
                onOpenShareImport = { navController.navigate(ROUTE_SHARE_IMPORT) },
              )
            }
            composable(ROUTE_AGENDA) {
              AgendaScreen(
                agendaItems = agendaItems,
                onToggleDone = viewModel::toggleAgendaItemDone,
                onEditItem = { item ->
                  editingAgendaItem = item
                  showAgendaEditor = true
                },
                onDeleteItem = { item -> viewModel.deleteAgendaItem(item.id) },
                onAddNew = {
                  editingAgendaItem = null
                  defaultAgendaType = AgendaItemType.PROVA
                  showAgendaEditor = true
                },
              )
            }
            composable(ROUTE_SCHEDULE) {
              ScheduleScreen(
                subjects = subjects,
                classSlots = classSlots,
                onAddSubject = {
                  editingSubject = null
                  showSubjectEditor = true
                },
                onEditSubject = { subject ->
                  editingSubject = subject
                  showSubjectEditor = true
                },
                onDeleteSubject = { subject -> viewModel.deleteSubject(subject.id) },
                onAddCommonSubjects = viewModel::addCommonSubjects,
                onAddClassSlot = { day ->
                  slotInitialDay = day
                  showSlotEditor = true
                },
                onDeleteClassSlot = viewModel::deleteClassSlot,
              )
            }
            composable(ROUTE_NOTES) {
              NotesScreen(
                notes = studyNotes,
                onAddNote = {
                  editingNote = null
                  showNoteEditor = true
                },
                onEditNote = { note ->
                  editingNote = note
                  showNoteEditor = true
                },
                onTogglePin = viewModel::toggleNotePinned,
                onDeleteNote = { note -> viewModel.deleteStudyNote(note.id) },
              )
            }
            composable(ROUTE_SHARE_IMPORT) {
              ShareImportScreen(
                shareState = shareState,
                onGenerateCode = viewModel::generateShareCode,
                onImportInputChange = viewModel::updateImportInput,
                onPreviewImport = viewModel::previewImportCode,
                onConfirmImport = { replaceAll ->
                  viewModel.confirmImport(replaceAll)
                  navController.popBackStack()
                },
                onCopyFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                onBack = { navController.popBackStack() },
              )
            }
          }
        }
      }
    }
  }

  if (showAgendaEditor) {
    AgendaItemEditorSheet(
      initialItem = editingAgendaItem,
      initialType = defaultAgendaType,
      subjects = subjects,
      onDismiss = { showAgendaEditor = false },
      onSave = { title, subjectName, colorHex, type, epochDay, dueTime, priority, notes ->
        viewModel.saveAgendaItem(
          existingId = editingAgendaItem?.id ?: 0L,
          existingUid = editingAgendaItem?.uid,
          title = title,
          subjectName = subjectName,
          subjectColorHex = colorHex,
          type = type,
          dueDateEpochDay = epochDay,
          dueTime = dueTime,
          priority = priority,
          notes = notes,
          isDone = editingAgendaItem?.isDone ?: false,
        )
        showAgendaEditor = false
      },
    )
  }

  if (showSubjectEditor) {
    SubjectEditorDialog(
      initialSubject = editingSubject,
      onDismiss = { showSubjectEditor = false },
      onSave = { name, teacher, room, colorHex ->
        viewModel.saveSubject(
          existingId = editingSubject?.id ?: 0L,
          existingUid = editingSubject?.uid,
          name = name,
          teacher = teacher,
          room = room,
          colorHex = colorHex,
        )
        showSubjectEditor = false
      },
    )
  }

  if (showSlotEditor && subjects.isNotEmpty()) {
    ClassSlotEditorDialog(
      subjects = subjects,
      initialDayOfWeek = slotInitialDay,
      onDismiss = { showSlotEditor = false },
      onSave = { subjectId, dayOfWeek, startTime, endTime, room ->
        viewModel.addClassSlot(
          subjectId = subjectId,
          dayOfWeek = dayOfWeek,
          startTime = startTime,
          endTime = endTime,
          roomOverride = room,
        )
        showSlotEditor = false
      },
    )
  }

  if (showNoteEditor) {
    StudyNoteEditorSheet(
      initialNote = editingNote,
      subjects = subjects,
      onDismiss = { showNoteEditor = false },
      onSave = { title, content, subjectName, colorHex ->
        viewModel.saveStudyNote(
          existingId = editingNote?.id ?: 0L,
          existingUid = editingNote?.uid,
          title = title,
          content = content,
          subjectName = subjectName,
          subjectColorHex = colorHex,
          isPinned = editingNote?.isPinned ?: false,
        )
        showNoteEditor = false
      },
    )
  }
}
