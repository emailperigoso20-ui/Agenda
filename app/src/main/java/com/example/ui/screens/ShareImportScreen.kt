package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ShareUiState
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareImportScreen(
  shareState: ShareUiState,
  onGenerateCode: (includeFullBackup: Boolean) -> Unit,
  onImportInputChange: (String) -> Unit,
  onPreviewImport: () -> Unit,
  onConfirmImport: (replaceAll: Boolean) -> Unit,
  onCopyFeedback: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Compartilhar, 1 = Importar
  var includeFullBackup by remember { mutableStateOf(false) }

  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current

  LaunchedEffect(includeFullBackup) { onGenerateCode(includeFullBackup) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Compartilhar e Importar") },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("share_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
          }
        },
      )
    }
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("tab_compartilhar"),
        ) {
          Text("Compartilhar")
        }
        SegmentedButton(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("tab_importar"),
        ) {
          Text("Importar agenda")
        }
      }

      if (selectedTab == 0) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Backup completo (incluir horários e notas)",
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text =
                  if (includeFullBackup)
                    "Exporta provas, trabalhos, matérias, grade de horários e anotações."
                  else "Exporta apenas provas, trabalhos e tarefas pendentes para a turma.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = includeFullBackup,
              onCheckedChange = { includeFullBackup = it },
              modifier = Modifier.testTag("backup_full_switch"),
            )
          }
        }

        if (shareState.generatedCode.isEmpty()) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = shareState.exportSummary.ifBlank { "Nenhum dado disponível para compartilhar." },
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
          }
        } else {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Pacote pronto: ${shareState.exportSummary}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
              ) {
                Text(
                  text = shareState.generatedCode,
                  style = MonoBadgeStyle,
                  maxLines = 6,
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(shareState.generatedCode))
                    onCopyFeedback("Código copiado!")
                  },
                  modifier = Modifier.weight(1f).testTag("copy_share_code_button"),
                ) {
                  Icon(
                    Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Copiar")
                }
                Button(
                  onClick = {
                    val shareText =
                      "Agenda Escolar (${shareState.exportSummary}):\n\n${shareState.generatedCode}\n\nAbra o app Agenda Escolar > Turma > Importar agenda e cole este código."
                    val sendIntent =
                      Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                      }
                    context.startActivity(
                      Intent.createChooser(sendIntent, "Enviar agenda para a turma")
                    )
                  },
                  modifier = Modifier.weight(1f).testTag("send_share_code_button"),
                ) {
                  Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Enviar")
                }
              }
            }
          }
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              Icons.Filled.WarningAmber,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
              text =
                "Dica: antes de formatar ou desinstalar o app, ative \"Backup completo\" e guarde o código em suas mensagens ou e-mail.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      } else {
        Text(
          text = "Cole o código gerado pelo colega ou do seu backup:",
          style = MaterialTheme.typography.titleSmall,
        )

        OutlinedTextField(
          value = shareState.importInput,
          onValueChange = onImportInputChange,
          placeholder = { Text("AGENDA1:...") },
          minLines = 4,
          maxLines = 7,
          textStyle = MonoBadgeStyle,
          modifier = Modifier.fillMaxWidth().testTag("import_code_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = {
              val clip = clipboardManager.getText()?.text
              if (clip.isNullOrBlank()) {
                onCopyFeedback("Área de transferência vazia")
              } else {
                onImportInputChange(clip)
              }
            },
            modifier = Modifier.weight(1f).testTag("paste_code_button"),
          ) {
            Icon(Icons.Filled.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Colar")
          }
          Button(
            onClick = onPreviewImport,
            enabled = shareState.importInput.isNotBlank(),
            modifier = Modifier.weight(1f).testTag("read_import_code_button"),
          ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ler código")
          }
        }

        if (shareState.importError != null) {
          Surface(shape = MaterialTheme.shapes.medium, color = StatusUrgentBg) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = StatusUrgent)
              Text(
                text = shareState.importError,
                style = MaterialTheme.typography.bodyMedium,
                color = StatusUrgent,
              )
            }
          }
        }

        shareState.importPreview?.let { bundle ->
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = StatusSuccessBg,
            border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = StatusSuccess)
                Text(
                  text = "Código válido encontrado!",
                  style = MaterialTheme.typography.titleSmall,
                  color = StatusSuccess,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text =
                  "Conteúdo: ${bundle.agendaItems.size} prova(s)/trabalho(s), ${bundle.subjects.size} matéria(s), ${bundle.classSlots.size} horário(s) e ${bundle.notes.size} anotação(ões).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = { onConfirmImport(false) },
                  modifier = Modifier.weight(1f).testTag("confirm_merge_import_button"),
                ) {
                  Text("Mesclar agenda")
                }
                OutlinedButton(
                  onClick = { onConfirmImport(true) },
                  modifier = Modifier.weight(1f).testTag("confirm_replace_import_button"),
                ) {
                  Text("Substituir tudo")
                }
              }
            }
          }
        }
      }
    }
  }
}
