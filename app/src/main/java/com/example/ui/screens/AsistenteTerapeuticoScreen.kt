package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiResponseSource
import com.example.model.ChatMessage
import com.example.model.CustomFrequencyPreset
import com.example.model.MessageSender
import com.example.model.TherapeuticAiAssistant
import com.example.model.TreatmentProtocol
import com.example.model.formatHz
import com.example.ui.TherapeuticAiUiState
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SuccessEmerald

@Composable
fun AsistenteTerapeuticoScreen(
  aiState: TherapeuticAiUiState,
  savedTreatments: List<CustomFrequencyPreset> = emptyList(),
  feedbackMessage: String? = null,
  onSendQuery: (String) -> Unit,
  onToggleCloudMode: (Boolean) -> Unit,
  onRetryLastOffline: (String) -> Unit,
  onConfirmOfflineMode: () -> Unit = {},
  onDismissOfflineConfirm: () -> Unit = {},
  onDismissError: () -> Unit,
  onBack: () -> Unit,
  onLoadProtocolAndRecord: (TreatmentProtocol, String) -> Unit,
  onSaveAiTreatment: (TreatmentProtocol, String, String) -> Unit = { _, _, _ -> },
  onLoadSavedTreatment: (CustomFrequencyPreset) -> Unit = {},
  onDeleteSavedTreatment: (String) -> Unit = {},
) {
  BackHandler { onBack() }

  var inputText by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  var pendingSave by remember { mutableStateOf<Pair<TreatmentProtocol, String>?>(null) }
  var saveNameInput by remember { mutableStateOf("") }
  var showSavedDialog by remember { mutableStateOf(false) }

  LaunchedEffect(aiState.messages.size, aiState.isLoading) {
    val totalItems = aiState.messages.size + (if (aiState.isLoading) 1 else 0)
    if (totalItems > 0) {
      listState.animateScrollToItem(totalItems - 1)
    }
  }

  fun sendMessage(textToSend: String) {
    if (textToSend.isBlank() || aiState.isLoading) return
    val clean = textToSend.trim()
    inputText = ""
    onSendQuery(clean)
  }

  Box(
    modifier = Modifier.fillMaxSize().background(NightIndigoBg)
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
      // Top Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("btn_ai_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Volver atrás",
              tint = MoonGold,
              modifier = Modifier.size(22.dp),
            )
          }
          Box(
            modifier =
              Modifier
                .size(36.dp)
                .background(Color(0xFF7C3AED).copy(alpha = 0.28f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = "🤖", fontSize = 18.sp)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Asistente Terapéutico IA",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (aiState.useCloudAi) "Híbrido · Gemini + Multifase Offline" else "Motor Experto Multifase Offline",
              fontSize = 11.sp,
              color = CreamText.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable { showSavedDialog = true }
              .testTag("btn_ai_open_saved"),
          shape = CircleShape,
          color = Color(0xFF34205E),
          border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.75f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = "Ver tratamientos guardados",
              tint = MoonGold,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = if (savedTreatments.isEmpty()) "Guardados" else "Guardados (${savedTreatments.size})",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
            )
          }
        }
      }

      // Mode selector pills (IA Híbrida Gemini sin App Check vs IA Experta Offline)
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val cloudSelected = aiState.useCloudAi
        val offlineSelected = !aiState.useCloudAi

        Surface(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable(enabled = !aiState.isLoading) { onToggleCloudMode(true) }
              .testTag("btn_ai_mode_cloud"),
          shape = RoundedCornerShape(12.dp),
          color = if (cloudSelected) Color(0xFF4C1D95).copy(alpha = 0.55f) else DeepNightCard.copy(alpha = 0.72f),
          border = BorderStroke(
            width = if (cloudSelected) 1.5.dp else 1.dp,
            color = if (cloudSelected) Color(0xFFC4B5FD) else Color(0xFFA78BFA).copy(alpha = 0.35f),
          ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Cloud,
              contentDescription = "Activar IA Híbrida Gemini",
              tint = if (cloudSelected) Color(0xFFE9D5FF) else MutedLavender.copy(alpha = 0.8f),
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "IA Híbrida · Gemini",
              fontSize = 11.5.sp,
              fontWeight = if (cloudSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (cloudSelected) Color.White else MutedLavender.copy(alpha = 0.85f),
              maxLines = 1,
            )
          }
        }

        Surface(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable(enabled = !aiState.isLoading) { onToggleCloudMode(false) }
              .testTag("btn_ai_mode_offline"),
          shape = RoundedCornerShape(12.dp),
          color = if (offlineSelected) Color(0xFF0F766E).copy(alpha = 0.45f) else DeepNightCard.copy(alpha = 0.72f),
          border = BorderStroke(
            width = if (offlineSelected) 1.5.dp else 1.dp,
            color = if (offlineSelected) Color(0xFF5EEAD4) else Color(0xFF5EEAD4).copy(alpha = 0.25f),
          ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CloudOff,
              contentDescription = "Activar IA Experta Offline",
              tint = if (offlineSelected) Color(0xFF99F6E4) else MutedLavender.copy(alpha = 0.8f),
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "IA Experta Offline",
              fontSize = 11.5.sp,
              fontWeight = if (offlineSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (offlineSelected) Color.White else MutedLavender.copy(alpha = 0.85f),
              maxLines = 1,
            )
          }
        }
      }

      if (!feedbackMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = SuccessEmerald.copy(alpha = 0.18f),
          border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.65f)),
        ) {
          Text(
            text = feedbackMessage,
            color = Color(0xFFA7F3D0),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          )
        }
      }

      // Transparent Error Card (surfaces real Firebase AI / App Check / timeout errors cleanly)
      if (!aiState.errorMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("ai_error_banner"),
          shape = RoundedCornerShape(12.dp),
          color = RecordCoral.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.75f)),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "⚠️ Error de Gemini: ${aiState.errorMessage}",
              color = Color(0xFFFFE4E6),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              lineHeight = 16.sp,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              aiState.lastFailedQuery?.let { failed ->
                Button(
                  onClick = { onRetryLastOffline(failed) },
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("btn_ai_use_offline_fallback"),
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = MoonGoldWarm),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                  Text(
                    text = "Usar motor offline",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = NightIndigoBg,
                  )
                }
                OutlinedButton(
                  onClick = { onSendQuery(failed) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_ai_retry_cloud"),
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                  Text(text = "Reintentar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
              } ?: TextButton(onClick = onDismissError) {
                Text("Cerrar", color = Color.White, fontSize = 12.sp)
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Quick Suggestions horizontal row
      LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(TherapeuticAiAssistant.sampleSuggestions) { suggestion ->
          Surface(
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .clickable(enabled = !aiState.isLoading) { sendMessage(suggestion) }
                .testTag("chip_suggestion"),
            shape = RoundedCornerShape(16.dp),
            color = DeepNightCard,
            border = BorderStroke(1.dp, MoonGold.copy(alpha = 0.5f)),
          ) {
            Text(
              text = suggestion,
              fontSize = 12.sp,
              color = CreamText,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Chat Messages List
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(aiState.messages, key = { it.id }) { msg ->
          ChatBubble(
            message = msg,
            onLoadProtocol = { protocol, mantra ->
              onLoadProtocolAndRecord(protocol, mantra)
            },
            onRequestSave = { protocol, mantra ->
              pendingSave = protocol to mantra
              saveNameInput = "IA · ${protocol.title.take(26)}"
            },
          )
        }

        if (aiState.isLoading) {
          item(key = "ai_loading_card") {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = DeepNightCard,
              border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.65f)),
              modifier = Modifier.fillMaxWidth(0.92f).testTag("ai_loading_indicator"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.5.dp,
                  color = MoonGold,
                )
                Text(
                  text = aiState.statusMessage ?: "Analizando consulta y diseñando 4 fases...",
                  color = CreamText,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Bottom Input Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          enabled = !aiState.isLoading,
          placeholder = { Text("Escribe tus dolencias o síntomas aquí...", color = CreamText.copy(alpha = 0.5f), fontSize = 13.sp) },
          modifier = Modifier.weight(1f).testTag("input_ai_query"),
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MoonGold,
            unfocusedBorderColor = MoonGold.copy(alpha = 0.4f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = MoonGold,
            focusedContainerColor = DeepNightCard,
            unfocusedContainerColor = DeepNightCard,
          ),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
          keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
          maxLines = 2,
        )

        Button(
          onClick = { sendMessage(inputText) },
          enabled = !aiState.isLoading && inputText.isNotBlank(),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_send_ai"),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MoonGoldWarm),
        ) {
          Text(text = "Enviar", fontWeight = FontWeight.Bold, color = NightIndigoBg)
        }
      }
    }
  }

  if (aiState.pendingOfflineConfirmQuery != null) {
    AlertDialog(
      onDismissRequest = onDismissOfflineConfirm,
      containerColor = DeepNightCard,
      titleContentColor = MoonGold,
      title = { Text("📡 Sin conexión a internet", fontWeight = FontWeight.Black) },
      text = {
        Text(
          text =
            "${aiState.pendingOfflineReason ?: "No se detectó conexión a internet."}\n\n" +
              "El modo IA Híbrida · Gemini requiere internet y no se cambiará automáticamente.\n\n" +
              "¿Confirmas cambiar al Motor Experto Offline para responder tu consulta?",
          color = CreamText,
          fontSize = 13.sp,
          lineHeight = 18.5.sp,
        )
      },
      confirmButton = {
        Button(
          onClick = onConfirmOfflineMode,
          colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_confirm_offline_mode"),
        ) {
          Text("Usar Offline", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = onDismissOfflineConfirm,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_cancel_offline_mode"),
        ) {
          Text("Mantener IA Híbrida", color = MoonGoldWarm)
        }
      },
    )
  }

  pendingSave?.let { (proto, mantra) ->
    AlertDialog(
      onDismissRequest = { pendingSave = null },
      containerColor = DeepNightCard,
      titleContentColor = MoonGold,
      title = { Text("Guardar tratamiento IA", fontWeight = FontWeight.Black) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Se guardará la secuencia multifase, los colores de luz y el mantra único para repetirlo cuando quieras.",
            color = CreamText,
            fontSize = 12.5.sp,
          )
          OutlinedTextField(
            value = saveNameInput,
            onValueChange = { saveNameInput = it },
            label = { Text("Nombre para recordar") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_ai_save_name"),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = MoonGold,
                unfocusedBorderColor = MoonAmber.copy(alpha = 0.5f),
              ),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onSaveAiTreatment(proto, mantra, saveNameInput)
            pendingSave = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
          modifier = Modifier.testTag("btn_confirm_ai_save"),
        ) {
          Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingSave = null }) {
          Text("Cancelar", color = MoonGoldWarm)
        }
      },
    )
  }

  if (showSavedDialog) {
    AlertDialog(
      onDismissRequest = { showSavedDialog = false },
      containerColor = DeepNightCard,
      titleContentColor = MoonGold,
      title = {
        Text("⭐ Mis Tratamientos Guardados", fontWeight = FontWeight.Black, fontSize = 17.sp)
      },
      text = {
        if (savedTreatments.isEmpty()) {
          Text(
            text =
              "Aún no tienes tratamientos guardados.\n\nPulsa «Guardar» dentro de una recomendación del Asistente IA o en Frecuencia Personalizada para repetirla cuando quieras.",
            color = MutedLavender,
            fontSize = 13.sp,
            lineHeight = 19.sp,
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(savedTreatments, key = { it.id }) { preset ->
              Surface(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      showSavedDialog = false
                      onLoadSavedTreatment(preset)
                    }
                    .testTag("ai_saved_item_${preset.id}"),
                shape = RoundedCornerShape(12.dp),
                color = NightIndigoBg,
                border =
                  BorderStroke(
                    1.dp,
                    if (preset.isAiTreatment) Color(0xFFA78BFA).copy(alpha = 0.65f)
                    else Color(0xFF40E0D0).copy(alpha = 0.55f),
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      Text(text = preset.emoji, fontSize = 14.sp)
                      Text(
                        text = preset.name,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      Surface(
                        shape = CircleShape,
                        color =
                          if (preset.isAiTreatment) Color(0xFF7C3AED).copy(alpha = 0.35f)
                          else Color(0xFF0D9488).copy(alpha = 0.35f),
                      ) {
                        Text(
                          text = if (preset.multiPhaseSteps.size >= 2) "4F" else if (preset.isAiTreatment) "IA" else "Hz",
                          color = Color.White,
                          fontSize = 9.5.sp,
                          fontWeight = FontWeight.Black,
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                      }
                    }
                    val subtitleText =
                      if (preset.multiPhaseSteps.size >= 2) {
                        "${preset.multiPhaseSteps.size} fases · ${preset.durationMinutes} min"
                      } else {
                        "${formatHz(preset.carrierHz)} Hz · ${preset.soundMode.shortLabel} · ${preset.durationMinutes} min"
                      }
                    Text(
                      text = subtitleText,
                      color = MutedLavender,
                      fontSize = 11.sp,
                    )
                    if (preset.mantra.isNotBlank()) {
                      Text(
                        text = "“${preset.mantra}”",
                        color = CreamText.copy(alpha = 0.8f),
                        fontSize = 10.5.sp,
                        fontStyle = FontStyle.Italic,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                  IconButton(
                    onClick = { onDeleteSavedTreatment(preset.id) },
                    modifier = Modifier.testTag("btn_ai_del_saved_${preset.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Eliminar ${preset.name}",
                      tint = RecordCoral.copy(alpha = 0.9f),
                      modifier = Modifier.size(19.dp),
                    )
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showSavedDialog = false }) {
          Text("Cerrar", color = MoonGold, fontWeight = FontWeight.Bold)
        }
      },
    )
  }
}

@Composable
fun ChatBubble(
  message: ChatMessage,
  onLoadProtocol: (TreatmentProtocol, String) -> Unit,
  onRequestSave: (TreatmentProtocol, String) -> Unit = { _, _ -> },
) {
  val isUser = message.sender == MessageSender.USER
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isUser) 16.dp else 4.dp,
        bottomEnd = if (isUser) 4.dp else 16.dp,
      ),
      color = if (isUser) SlateCardSurface else DeepNightCard,
      border = BorderStroke(1.dp, if (isUser) MoonGold.copy(alpha = 0.3f) else Color(0xFFA78BFA).copy(alpha = 0.65f)),
      modifier = Modifier.fillMaxWidth(0.94f),
      shadowElevation = 3.dp,
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (!isUser && message.source != null) {
          val isCloud = message.source == AiResponseSource.GEMINI_CLOUD
          Surface(
            shape = CircleShape,
            color = if (isCloud) Color(0xFF4C1D95).copy(alpha = 0.5f) else Color(0xFF0F766E).copy(alpha = 0.35f),
            border = BorderStroke(1.dp, if (isCloud) Color(0xFFC4B5FD).copy(alpha = 0.45f) else Color(0xFF5EEAD4).copy(alpha = 0.5f)),
          ) {
            Text(
              text = if (isCloud) "✨ ${message.source.badgeLabel}" else "⚡ ${message.source.badgeLabel}",
              color = if (isCloud) Color(0xFFE9D5FF) else Color(0xFF99F6E4),
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            )
          }
        }

        if (!message.safetyAlert.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = RecordCoral.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.75f)),
            modifier = Modifier.fillMaxWidth().testTag("ai_safety_alert_card"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = "Aviso de seguridad",
                tint = Color(0xFFFCA5A5),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = message.safetyAlert,
                color = Color(0xFFFFE4E6),
                fontSize = 11.8.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }

        val formattedMessage =
          remember(message.id, message.text, message.generatedMantra) {
            formatAiMessageText(message)
          }
        Text(
          text = formattedMessage,
          fontSize = 13.5.sp,
          lineHeight = 19.5.sp,
          color = Color.White,
        )

        if (message.recommendedProtocol != null && message.generatedMantra != null) {
          val proto = message.recommendedProtocol
          val mantra = message.generatedMantra
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.dp, MoonGold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              // Header Row
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = proto.emoji, fontSize = 18.sp)
                  Text(
                    text = proto.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MoonGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MoonAmber.copy(alpha = 0.25f),
                  border = BorderStroke(1.dp, MoonGold.copy(alpha = 0.45f)),
                ) {
                  Text(
                    text = "⏱ ${proto.durationMinutes} min",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFDE68A),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                  )
                }
              }

              // Phases breakdown
              if (proto.multiPhaseSteps.size >= 2) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  proto.multiPhaseSteps.forEachIndexed { idx, phase ->
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = DeepNightCard,
                      border = BorderStroke(1.dp, phase.lightColor.copy(alpha = 0.35f)),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Box(
                          modifier = Modifier.size(9.dp).clip(CircleShape).background(phase.lightColor),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                          Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                          ) {
                            Text(
                              text = "${idx + 1}. ${phase.phaseTitle}",
                              color = MoonGoldWarm,
                              fontSize = 11.5.sp,
                              fontWeight = FontWeight.Bold,
                            )
                            Text(
                              text = "${phase.durationMinutes} min",
                              color = Color(0xFFFDE68A),
                              fontSize = 11.sp,
                              fontWeight = FontWeight.Medium,
                            )
                          }
                          Text(
                            text = "${phase.soundSpecLabel()} · Luz ${phase.lightColorName}",
                            color = Color(0xFFE2E8F0),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Normal,
                          )
                          if (phase.purpose.isNotBlank()) {
                            Text(
                              text = phase.purpose,
                              color = MutedLavender,
                              fontSize = 10.sp,
                              lineHeight = 13.5.sp,
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }

              // Mantra banner
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = NightIndigoBg,
                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = "✨", fontSize = 13.sp)
                  Text(
                    text = "“$mantra”",
                    color = Color(0xFFFDE68A),
                    fontSize = 11.5.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 15.sp,
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              // Buttons
              Button(
                onClick = { onLoadProtocol(proto, mantra) },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("btn_load_ai_treatment"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MoonGold),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              ) {
                Text(
                  text = "Continuar · Configurar sesión (${proto.durationMinutes} min)",
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.Black,
                  color = NightIndigoBg,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = null,
                  tint = NightIndigoBg,
                  modifier = Modifier.size(18.dp),
                )
              }

              OutlinedButton(
                onClick = { onRequestSave(proto, mantra) },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("btn_save_ai_treatment"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.85f)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.BookmarkAdd,
                  contentDescription = null,
                  tint = MoonGold,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "Guardar para repetir",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFEDE9FE),
                )
              }
            }
          }
        }
      }
    }
  }
}

private data class AiHighlightSpan(
  val start: Int,
  val end: Int,
  val displayText: String,
  val style: SpanStyle,
)

private fun formatAiMessageText(message: ChatMessage): AnnotatedString {
  if (message.sender == MessageSender.USER) return AnnotatedString(message.text)

  val raw = message.text
  // Highlights ONLY the user's petition between *"xxxx"* or ("xxxx") in bright yellow
  val queryPattern = Regex("""(?<!\*)\*["“]([^"”*]+)["”]\*(?!\*)|\("([^"]+)"\)""")
  val mantraLiteral = message.generatedMantra?.trim()?.takeIf { it.isNotEmpty() }?.let { "\"$it\"" }
  val boldPattern = Regex("""\*\*([^*]+)\*\*""")

  val spans = mutableListOf<AiHighlightSpan>()

  queryPattern.findAll(raw).forEach { match ->
    val innerText = match.groupValues[1].ifEmpty { match.groupValues[2] }
    spans.add(
      AiHighlightSpan(
        start = match.range.first,
        end = match.range.last + 1,
        displayText = "\"$innerText\"",
        style = SpanStyle(
          color = Color(0xFFFFD54F), // Amarillo brillante solo para el texto escrito de la petición
          fontWeight = FontWeight.Bold,
          fontSize = 13.8.sp,
        ),
      )
    )
  }

  if (mantraLiteral != null) {
    val mantraIdx = raw.indexOf(mantraLiteral)
    if (mantraIdx >= 0) {
      spans.add(
        AiHighlightSpan(
          start = mantraIdx,
          end = mantraIdx + mantraLiteral.length,
          displayText = mantraLiteral,
          style = SpanStyle(
            color = Color(0xFFFDE68A),
            fontWeight = FontWeight.SemiBold,
            fontStyle = FontStyle.Italic,
            fontSize = 14.2.sp,
          ),
        )
      )
    }
  }

  boldPattern.findAll(raw).forEach { match ->
    val endExclusive = match.range.last + 1
    val overlapsExisting = spans.any { match.range.first < it.end && endExclusive > it.start }
    if (!overlapsExisting) {
      spans.add(
        AiHighlightSpan(
          start = match.range.first,
          end = endExclusive,
          displayText = match.groupValues[1],
          style = SpanStyle(
            color = Color(0xFFD8B4FE), // Color morado original para encabezados y negritas
            fontWeight = FontWeight.Bold,
          ),
        )
      )
    }
  }

  val ordered = spans.sortedBy { it.start }
  return buildAnnotatedString {
    var cursor = 0
    for (span in ordered) {
      if (span.start < cursor) continue
      if (span.start > cursor) {
        append(raw.substring(cursor, span.start))
      }
      withStyle(span.style) {
        append(span.displayText)
      }
      cursor = span.end
    }
    if (cursor < raw.length) {
      append(raw.substring(cursor))
    }
  }
}
