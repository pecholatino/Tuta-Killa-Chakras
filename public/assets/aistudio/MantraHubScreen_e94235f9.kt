package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChakraCatalog
import com.example.model.MantraCategory
import com.example.model.MantraItem
import com.example.ui.components.IntiChakrasCompactHeader
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SuccessEmerald

private val MantraCardBg = Color(0xFF141933)
private val MantraMetaBg = Color(0xFF2D2546)
private val MantraVioletBg = Color(0xFF282046)
private val MantraVioletBorder = Color(0xFF8B6CF6)
private val MantraEmerald = Color(0xFF2E9E6E)
private val MantraQuoteBg = Color(0xFF0E1328)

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
          .widthIn(max = 460.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      // Unified top bar matching 10 Tratamientos Rápidos
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onBackToPortada)
              .testTag("btn_mantras_volver"),
          shape = RoundedCornerShape(14.dp),
          color = MantraCardBg,
          border = BorderStroke(1.1.dp, MoonGoldWarm.copy(alpha = 0.65f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Atrás",
              tint = MoonGoldWarm,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Atrás",
              color = MoonGoldWarm,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
          IntiChakrasCompactHeader()
        }

        Spacer(modifier = Modifier.width(6.dp))
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Mantras y Mi Voz",
              fontSize = 21.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Graba tu voz, sube audio o crea tus propios mantras",
              fontSize = 13.sp,
              lineHeight = 18.sp,
              color = MutedLavender,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 12.dp),
            )
          }
        }

        // Filter strip matching 10 Tratamientos Rápidos
        item {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val tabs =
              listOf(
                Triple(MantraHubTab.CHAKRA, "🌈", "Chakras (9)"),
                Triple(MantraHubTab.SACRED, "🕉️", "Sagrados (6)"),
                Triple(MantraHubTab.CUSTOM, "✨", "Míos (${customMantras.size})"),
              )
            tabs.forEach { (cat, emoji, label) ->
              val selected = activeTab == cat
              val isCustom = cat == MantraHubTab.CUSTOM
              Surface(
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { activeTab = cat }
                    .testTag("tab_mantra_${cat.name.lowercase()}"),
                shape = CircleShape,
                color =
                  when {
                    selected && isCustom -> MantraVioletBorder.copy(alpha = 0.35f)
                    selected -> MoonGold
                    isCustom -> MantraVioletBg
                    else -> MantraCardBg
                  },
                border =
                  BorderStroke(
                    width = if (selected && isCustom) 1.8.dp else 1.dp,
                    color =
                      when {
                        selected -> MoonGold
                        isCustom -> MantraVioletBorder.copy(alpha = 0.72f)
                        else -> Color.White.copy(alpha = 0.22f)
                      },
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = emoji, fontSize = 13.sp)
                  Text(
                    text = label,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected && !isCustom) DeepNightCard else Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Primary action button to create a custom mantra
        item {
          Surface(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { showCreateDialog = true }
                .testTag("btn_crear_mantra"),
            shape = RoundedCornerShape(14.dp),
            color = MantraCardBg,
            border = BorderStroke(1.2.dp, MoonGold.copy(alpha = 0.78f)),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = MoonGold,
                modifier = Modifier.size(19.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Crear mi propio mantra",
                color = MoonGold,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        if (displayedMantras.isEmpty()) {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(20.dp),
              color = MantraCardBg,
              border = BorderStroke(1.dp, MantraVioletBorder.copy(alpha = 0.45f)),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(text = "🕉️", fontSize = 34.sp)
                Text(
                  text = "Aún no has creado mantras propios",
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text =
                    "Escribe tus afirmaciones o mantras favoritos para grabarlos con tu voz y usarlos con cualquier frecuencia.",
                  fontSize = 12.5.sp,
                  lineHeight = 18.sp,
                  color = MutedLavender,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                  onClick = { showCreateDialog = true },
                  colors = ButtonDefaults.buttonColors(containerColor = MantraEmerald),
                  shape = RoundedCornerShape(13.dp),
                  modifier = Modifier.height(48.dp),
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
              onOpenStudio = { onOpenMantraStudio(mantra) },
              onUseInSession = { onUseMantraInSession(mantra) },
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
      textContentColor = Color(0xFFE8EAF6),
      title = { Text("¿Eliminar \"${target.title}\"?", fontWeight = FontWeight.Bold) },
      text = { Text("También se borrará la grabación o audio asociado a este mantra.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteCustomMantra(target.id)
            deleteTarget = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = RecordCoral),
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

@Composable
private fun MantraLibraryCard(
  mantra: MantraItem,
  hasVoice: Boolean,
  hasMusic: Boolean,
  onOpenStudio: () -> Unit,
  onUseInSession: () -> Unit,
  onDeleteCustom: (() -> Unit)?,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onOpenStudio)
        .testTag("card_mantra_${mantra.id}"),
    shape = RoundedCornerShape(20.dp),
    color = MantraCardBg,
    border = BorderStroke(1.2.dp, mantra.accentColor.copy(alpha = 0.55f)),
    shadowElevation = 4.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(mantra.accentColor)
      )

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            modifier = Modifier.size(54.dp),
            shape = RoundedCornerShape(14.dp),
            color = mantra.accentColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, mantra.accentColor.copy(alpha = 0.5f)),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
              Text(
                text = mantra.bijaOrTag.take(5),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
              )
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(shape = CircleShape, color = MantraMetaBg) {
                Text(
                  text = mantra.bijaOrTag,
                  color = Color(0xFFD6CCFF),
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
              }
              if (hasVoice) {
                Surface(shape = CircleShape, color = SuccessEmerald.copy(alpha = 0.25f)) {
                  Text(
                    text = "Voz lista",
                    color = Color(0xFFA7F3D0),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
              if (hasMusic) {
                Surface(shape = CircleShape, color = MantraVioletBg) {
                  Text(
                    text = "Audio",
                    color = Color(0xFFD6CCFF),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }

            Text(
              text = mantra.title,
              fontSize = 16.sp,
              lineHeight = 20.sp,
              fontWeight = FontWeight.Black,
              color = Color.White,
            )
          }

          if (onDeleteCustom != null) {
            IconButton(
              onClick = onDeleteCustom,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Eliminar mantra",
                tint = Color(0xFFFCA5A5),
              )
            }
          }
        }

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = MantraQuoteBg,
          border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
        ) {
          Text(
            text = "“${mantra.text}”",
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic,
            lineHeight = 18.sp,
            color = MoonGold,
            modifier = Modifier.padding(11.dp),
          )
        }

        Text(
          text = mantra.meaning,
          fontSize = 12.5.sp,
          lineHeight = 17.sp,
          color = CreamText.copy(alpha = 0.88f),
        )

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            modifier =
              Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(13.dp))
                .clickable(onClick = onOpenStudio),
            shape = RoundedCornerShape(13.dp),
            color = NightIndigoBg.copy(alpha = 0.6f),
            border = BorderStroke(1.1.dp, MoonGold.copy(alpha = 0.72f)),
          ) {
            Row(
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Grabar o subir audio",
                tint = MoonGold,
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Grabar / Audio",
                color = MoonGold,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }
          }

          Button(
            onClick = onUseInSession,
            modifier =
              Modifier
                .weight(1.15f)
                .height(48.dp),
            shape = RoundedCornerShape(13.dp),
            contentPadding = PaddingValues(horizontal = 10.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MantraEmerald,
                contentColor = Color.White,
              ),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Usar en sesión",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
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
    title = { Text("✨ Crear mi propio mantra", fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Título del mantra") },
          placeholder = { Text("Ej. Paz en mi hogar") },
          singleLine = true,
          colors = dialogFieldColors(),
        )
        OutlinedTextField(
          value = tag,
          onValueChange = { tag = it },
          label = { Text("Palabra clave / Bija (opcional)") },
          placeholder = { Text("Ej. OM / PAZ") },
          singleLine = true,
          colors = dialogFieldColors(),
        )
        OutlinedTextField(
          value = text,
          onValueChange = { text = it },
          label = { Text("Frase o mantra para recitar") },
          placeholder = { Text("Ej. Respiro luz, suelto el miedo...") },
          minLines = 2,
          maxLines = 4,
          colors = dialogFieldColors(),
        )
        OutlinedTextField(
          value = meaning,
          onValueChange = { meaning = it },
          label = { Text("Intención (opcional)") },
          placeholder = { Text("Ej. Calma diaria y gratitud") },
          singleLine = true,
          colors = dialogFieldColors(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(title, tag, text, meaning) },
        enabled = title.isNotBlank() && text.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = MantraEmerald),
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
    focusedBorderColor = MoonGold,
    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
    focusedLabelColor = MoonGold,
    unfocusedLabelColor = MutedLavender,
  )
