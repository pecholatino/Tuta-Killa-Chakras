package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChakraCatalog
import com.example.model.MantraCategory
import com.example.model.MantraItem
import com.example.ui.components.ChakraTopBar
import com.example.ui.components.TutaOptionPill
import com.example.ui.components.rememberSelectionFlash
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SuccessEmerald

enum class MantraHubTab {
  CHAKRA,
  SACRED,
  CUSTOM,
}

@Composable
fun MantraHubScreen(
  customMantras: List<MantraItem>,
  mantraVoiceSet: Set<String>,
  mantraMusicSet: Set<String>,
  onOpenMantraStudio: (MantraItem) -> Unit,
  onUseMantraInSession: (MantraItem) -> Unit,
  onCreateCustomMantra: (title: String, tag: String, text: String, meaning: String) -> Unit,
  onDeleteCustomMantra: (String) -> Unit,
  onBackToPortada: () -> Unit,
) {
  BackHandler { onBackToPortada() }

  var activeTab by remember { mutableStateOf(MantraHubTab.CHAKRA) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var deleteTarget by remember { mutableStateOf<MantraItem?>(null) }
  val flashProgress = rememberSelectionFlash("mantra_hub_flash")

  val displayedMantras =
    when (activeTab) {
      MantraHubTab.CHAKRA -> ChakraCatalog.chakraMantras
      MantraHubTab.SACRED -> ChakraCatalog.sacredMantras
      MantraHubTab.CUSTOM -> customMantras
    }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(NightIndigoBg),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 520.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      ChakraTopBar(
        backLabel = "Atrás",
        backTestTag = "btn_mantras_volver",
        onBack = onBackToPortada,
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "Mantras y Mi Voz",
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Elige un mantra y pulsa Continuar para grabar tu voz y configurar",
              fontSize = 12.sp,
              lineHeight = 16.sp,
              color = CreamText.copy(alpha = 0.85f),
              textAlign = TextAlign.Center,
            )
          }
        }

        // Flashing category tabs
        item {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(
              MantraHubTab.CHAKRA to "Chakras (${ChakraCatalog.chakraMantras.size})",
              MantraHubTab.SACRED to "Sagrados (${ChakraCatalog.sacredMantras.size})",
              MantraHubTab.CUSTOM to "Míos (${customMantras.size})",
            ).forEach { (tab, label) ->
              TutaOptionPill(
                label = label,
                selected = activeTab == tab,
                flashProgress = flashProgress,
                onClick = { activeTab = tab },
                testTag = "tab_mantra_${tab.name.lowercase()}",
              )
            }
          }
        }

        // Compact create button
        item {
          OutlinedButton(
            onClick = { showCreateDialog = true },
            modifier =
              Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .testTag("btn_crear_mantra"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.65f)),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              tint = MoonGold,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Crear mi propio mantra",
              color = MoonGold,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        if (displayedMantras.isEmpty()) {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = DeepNightCard,
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.28f)),
            ) {
              Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Aún no has creado mantras propios",
                  fontSize = 14.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = "Crea tus afirmaciones para grabarlas con tu voz y combinarlas con cualquier frecuencia.",
                  fontSize = 12.sp,
                  lineHeight = 17.sp,
                  color = MutedLavender,
                  textAlign = TextAlign.Center,
                )
                Button(
                  onClick = { showCreateDialog = true },
                  colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.height(48.dp).testTag("btn_crear_primer_mantra"),
                ) {
                  Text("Crear mi primer mantra", color = Color.White, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        } else {
          items(displayedMantras, key = { it.id }) { mantra ->
            MantraLibraryCard(
              mantra = mantra,
              hasVoice = mantraVoiceSet.contains(mantra.id),
              hasMusic = mantraMusicSet.contains(mantra.id),
              onContinue = { onUseMantraInSession(mantra) },
              onDeleteCustom =
                if (mantra.category == MantraCategory.CUSTOM) {
                  { deleteTarget = mantra }
                } else null,
            )
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    CreateMantraDialog(
      onDismiss = { showCreateDialog = false },
      onSave = { title, tag, text, meaning ->
        onCreateCustomMantra(title, tag, text, meaning)
        activeTab = MantraHubTab.CUSTOM
        showCreateDialog = false
      },
    )
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = DeepNightCard,
      titleContentColor = Color.White,
      textContentColor = CreamText,
      title = { Text("¿Eliminar \"${target.title}\"?", fontWeight = FontWeight.Bold) },
      text = { Text("También se borrará la grabación o audio asociado a este mantra.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteCustomMantra(target.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = RecordCoral),
          modifier = Modifier.testTag("btn_confirmar_eliminar_mantra"),
        ) {
          Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) {
          Text("Cancelar", color = MoonGoldWarm)
        }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MantraLibraryCard(
  mantra: MantraItem,
  hasVoice: Boolean,
  hasMusic: Boolean,
  onContinue: () -> Unit,
  onDeleteCustom: (() -> Unit)?,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onContinue)
        .testTag("card_mantra_${mantra.id}"),
    shape = RoundedCornerShape(18.dp),
    color = DeepNightCard,
    border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.28f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(mantra.accentColor.copy(alpha = 0.85f))
      )

      Column(
        modifier = Modifier.padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(mantra.accentColor)
          )
          Text(
            text = mantra.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (onDeleteCustom != null) {
            IconButton(
              onClick = onDeleteCustom,
              modifier = Modifier.testTag("btn_eliminar_mantra_${mantra.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Eliminar mantra",
                tint = RecordCoral.copy(alpha = 0.9f),
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(11.dp),
          color = NightIndigoBg,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        ) {
          Text(
            text = "“${mantra.text}”",
            fontSize = 12.5.sp,
            fontStyle = FontStyle.Italic,
            lineHeight = 17.sp,
            color = MoonGold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FlowRow(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = NightIndigoBg,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            ) {
              Text(
                text = mantra.bijaOrTag,
                color = CreamText,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            if (hasVoice) {
              Surface(
                shape = CircleShape,
                color = NightIndigoBg,
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.55f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(11.dp),
                  )
                  Text(
                    text = "Voz",
                    color = Color(0xFFA7F3D0),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
            if (hasMusic) {
              Surface(
                shape = CircleShape,
                color = NightIndigoBg,
                border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.45f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = MoonGoldWarm,
                    modifier = Modifier.size(11.dp),
                  )
                  Text(
                    text = "Audio",
                    color = MoonGoldWarm,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }

          // Single clean Continuar action per mantra (no redundant dual buttons)
          OutlinedButton(
            onClick = onContinue,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .testTag("btn_usar_mantra_${mantra.id}"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.2.dp, MoonAmber.copy(alpha = 0.72f)),
            contentPadding = PaddingValues(horizontal = 12.dp),
          ) {
            Text(
              text = "Continuar",
              color = MoonGold,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = MoonGold,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CreateMantraDialog(
  onDismiss: () -> Unit,
  onSave: (title: String, tag: String, text: String, meaning: String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var tag by remember { mutableStateOf("") }
  var text by remember { mutableStateOf("") }
  var meaning by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DeepNightCard,
    titleContentColor = MoonGold,
    textContentColor = Color.White,
    title = { Text("Crear mi propio mantra", fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Título del mantra") },
          placeholder = { Text("Ej. Paz en mi hogar") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = dialogFieldColors(),
          modifier = Modifier.testTag("input_mantra_titulo"),
        )
        OutlinedTextField(
          value = tag,
          onValueChange = { tag = it },
          label = { Text("Palabra clave / Bija (opcional)") },
          placeholder = { Text("Ej. OM / PAZ") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = dialogFieldColors(),
          modifier = Modifier.testTag("input_mantra_tag"),
        )
        OutlinedTextField(
          value = text,
          onValueChange = { text = it },
          label = { Text("Frase o mantra para recitar") },
          placeholder = { Text("Ej. Respiro luz, suelto el miedo...") },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          colors = dialogFieldColors(),
          modifier = Modifier.testTag("input_mantra_texto"),
        )
        OutlinedTextField(
          value = meaning,
          onValueChange = { meaning = it },
          label = { Text("Intención (opcional)") },
          placeholder = { Text("Ej. Calma diaria y gratitud") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = dialogFieldColors(),
          modifier = Modifier.testTag("input_mantra_intencion"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(title, tag, text, meaning) },
        enabled = title.isNotBlank() && text.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.testTag("btn_guardar_mantra_nuevo"),
      ) {
        Text("Guardar mantra", color = Color.White, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancelar", color = MoonGoldWarm)
      }
    },
  )
}

@Composable
private fun dialogFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = NightIndigoBg,
    unfocusedContainerColor = NightIndigoBg,
    focusedBorderColor = MoonGold,
    unfocusedBorderColor = MoonAmber.copy(alpha = 0.35f),
    focusedLabelColor = MoonGold,
    unfocusedLabelColor = MutedLavender,
    cursorColor = MoonGold,
  )
