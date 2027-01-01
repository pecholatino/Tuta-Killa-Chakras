package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundModeEngine
import com.example.model.SolfeggioCatalog
import com.example.model.SoundMode
import com.example.model.formatHz
import com.example.ui.ProtocolActiveUiState
import com.example.ui.components.TutaKillaCompactHeader
import com.example.ui.components.TutaOptionPill
import com.example.ui.components.TutaSectionCard
import com.example.ui.components.TutaSummaryRow
import com.example.ui.components.TutaWizardNavRow
import com.example.ui.components.rememberSelectionFlash
import com.example.ui.theme.AmberPhraseBorder
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProtocolSessionScreen(
  state: ProtocolActiveUiState,
  canUseVoiceOption: Boolean,
  onDurationChange: (Int) -> Unit,
  onVoiceToggle: (Boolean) -> Unit,
  onOpenRecordVoice: () -> Unit,
  onToggleVoicePreview: () -> Unit = {},
  onPreviewToggle: () -> Unit,
  onSaveTreatment: ((String) -> Unit)? = null,
  savedFeedbackMessage: String? = null,
  onStart: () -> Unit,
  canSendToPatient: Boolean = true,
  onSendToPatient: () -> Unit = {},
  onPause: () -> Unit,
  onResume: () -> Unit,
  onStopAndBack: () -> Unit,
) {
  val context = LocalContext.current
  val config = state.config
  var showSaveDialog by remember { mutableStateOf(false) }
  var saveNameInput by remember { mutableStateOf("") }
  var currentStep by remember(config?.protocolId) { mutableIntStateOf(0) }

  DisposableEffect(state.isRunning) {
    val window = (context as? Activity)?.window
    if (state.isRunning) {
      window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    onDispose {
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  val handleWizardBack: () -> Unit = {
    if (!state.isRunning && currentStep > 0) {
      currentStep -= 1
    } else {
      onStopAndBack()
    }
  }

  BackHandler(onBack = handleWizardBack)

  if (config == null) {
    Box(
      modifier = Modifier.fillMaxSize().background(NightIndigoBg),
      contentAlignment = Alignment.Center,
    ) {
      Button(onClick = onStopAndBack) { Text("Volver") }
    }
    return
  }

  if (!state.isRunning) {
    val flashProgress = rememberSelectionFlash("protocol_wizard_flash")
    val audioSpecLabel =
      if (config.multiPhaseSteps.size >= 2) {
        "${config.multiPhaseSteps.size} fases independientes (${config.durationMinutes} min)"
      } else {
        when (config.soundMode) {
          SoundMode.PURE_TONE -> "${formatHz(config.carrierHz)} Hz · Puro"
          SoundMode.BINAURAL -> "${formatHz(config.carrierHz)} Hz · Binaural ${formatHz(config.beatHz)} Hz"
          SoundMode.EIGHT_D -> "${formatHz(config.carrierHz)} Hz · 8D ${config.orbitSpeed.label}"
        }
      }
    val voiceStatusLabel =
      when {
        state.hasProtocolVoice && config.useRecordedVoice -> "Activada (grabada)"
        state.hasProtocolVoice && !config.useRecordedVoice -> "Desactivada (guardada)"
        config.useRecordedVoice -> "Activada (pendiente grabar)"
        else -> "Sin voz grabada"
      }

    Box(
      modifier = Modifier.fillMaxSize().background(NightIndigoBg),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 460.dp)
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          TutaKillaCompactHeader()
        }

        Column(
          modifier =
            Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 14.dp, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = if (currentStep == 0) "Descripción y tiempo" else "Resumen de la sesión",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = MoonGold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
          )

          if (currentStep == 0) {
            // STEP 0: Description + Duration + Voice + Audio preview -> Retornar | Seguir
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = DeepNightCard,
              border = BorderStroke(1.2.dp, config.lightColor.copy(alpha = 0.65f)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                Text(text = config.emoji, fontSize = 34.sp)
                Text(
                  text = config.title,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Black,
                  color = Color.White,
                  textAlign = TextAlign.Center,
                  lineHeight = 21.sp,
                )
                Text(
                  text = config.subtitle,
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = MoonGold,
                  textAlign = TextAlign.Center,
                )
                val effectiveRequiresHeadphones =
                  if (config.multiPhaseSteps.size >= 2) {
                    config.multiPhaseSteps.any { it.soundMode.requiresHeadphones }
                  } else {
                    config.soundMode.requiresHeadphones
                  }
                val badgeLabel =
                  if (config.multiPhaseSteps.size >= 2 && effectiveRequiresHeadphones) {
                    "🎧 Usar audífonos (multifase)"
                  } else {
                    config.soundMode.badgeText
                  }
                Surface(
                  shape = CircleShape,
                  color = NightIndigoBg,
                  border = BorderStroke(1.dp, config.lightColor.copy(alpha = 0.55f)),
                ) {
                  Text(
                    text = badgeLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CreamText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                if (config.affirmationText.isNotBlank()) {
                  Surface(
                    modifier = Modifier.fillMaxWidth().testTag("protocol_mantra_card"),
                    shape = RoundedCornerShape(12.dp),
                    color = com.example.ui.theme.AmberPhraseBg,
                    border = BorderStroke(1.5.dp, AmberPhraseBorder),
                  ) {
                    Column(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      Text(
                        text = "🕉️ Mantra del tratamiento",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7A5620),
                      )
                      Text(
                        text = "“${config.affirmationText}”",
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1A1F3A),
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp,
                      )
                    }
                  }
                }
                if (config.guideNote.isNotBlank()) {
                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = NightIndigoBg,
                  ) {
                    Text(
                      text = "🧭 ${config.guideNote}",
                      fontSize = 12.sp,
                      lineHeight = 16.5.sp,
                      color = MutedLavender,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                  }
                }
              }
            }

            if (config.multiPhaseSteps.size >= 2) {
              TutaSectionCard(title = "🎼 Secuencia multifase (${config.multiPhaseSteps.size} etapas)") {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                  config.multiPhaseSteps.forEachIndexed { idx, phase ->
                    Surface(
                      modifier = Modifier.fillMaxWidth(),
                      shape = RoundedCornerShape(10.dp),
                      color = NightIndigoBg,
                      border = BorderStroke(1.dp, phase.lightColor.copy(alpha = 0.5f)),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Box(
                          modifier = Modifier.size(10.dp).clip(CircleShape).background(phase.lightColor),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                          Text(
                            text = "${idx + 1}. ${phase.phaseTitle} · ${phase.durationMinutes} min",
                            color = MoonGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                          )
                          Text(
                            text = phase.soundSpecLabel(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                          )
                          if (phase.purpose.isNotBlank()) {
                            Text(
                              text = phase.purpose,
                              color = MutedLavender,
                              fontSize = 10.5.sp,
                              lineHeight = 14.sp,
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            TutaSectionCard(title = "⏱ Duración de la sesión") {
              val suggestedDuration = remember(config.protocolId) { config.durationMinutes }
              val durationOptions = remember(config.protocolId, config.durationMinutes) {
                val base = SolfeggioCatalog.durationOptionsMinutes
                if (suggestedDuration > 0 && suggestedDuration !in base) {
                  (base + suggestedDuration).sorted()
                } else {
                  base
                }
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                durationOptions.forEach { min ->
                  val isSelected = config.durationMinutes == min
                  val isInitialSuggested = min == suggestedDuration
                  TutaOptionPill(
                    label = if (isInitialSuggested) "$min min (sugerido)" else "$min min",
                    selected = isSelected,
                    flashProgress = flashProgress,
                    testTag = "chip_protocol_dur_$min",
                    onClick = { onDurationChange(min) },
                  )
                }
              }
            }

            TutaSectionCard(title = "🎙 Acompañamiento con mi voz") {
              if (canUseVoiceOption || state.hasProtocolVoice) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  val isVoiceActive = config.useRecordedVoice
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text =
                        if (state.hasProtocolVoice) "Reproducir mi voz grabada"
                        else "Acompañar con mi voz de hoy",
                      fontSize = 12.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isVoiceActive) Color.White else Color.White.copy(alpha = 0.48f),
                    )
                    Text(
                      text =
                        if (state.hasProtocolVoice) "Tu mantra grabado listo con fade suave"
                        else "Fade suave + silencio limpio al reproducir",
                      fontSize = 11.sp,
                      color = if (isVoiceActive) MutedLavender else MutedLavender.copy(alpha = 0.48f),
                    )
                  }
                  Switch(
                    checked = config.useRecordedVoice,
                    onCheckedChange = onVoiceToggle,
                    colors =
                      SwitchDefaults.colors(
                        checkedThumbColor = NightIndigoBg,
                        checkedTrackColor = MoonGold,
                      ),
                  )
                }
              }

              if (state.hasProtocolVoice) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = onOpenRecordVoice,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().height(48.dp).testTag("btn_ready_regravar_voz"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, com.example.ui.theme.SuccessEmerald),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                  ) {
                    Icon(imageVector = Icons.Rounded.Mic, contentDescription = null, tint = com.example.ui.theme.SuccessEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Regravar voz", color = Color(0xFFA7F3D0), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                  }

                  Button(
                    onClick = onToggleVoicePreview,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().height(48.dp).testTag("btn_ready_escuchar_voz"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (state.isVoicePreviewing) RecordCoral else com.example.ui.theme.SuccessEmerald,
                      contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                  ) {
                    Icon(imageVector = if (state.isVoicePreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (state.isVoicePreviewing) "Detener" else "Escuchar voz", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                  }
                }
              } else {
                OutlinedButton(
                  onClick = onOpenRecordVoice,
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .testTag("btn_ready_record_voice"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.5.dp, RecordCoral.copy(alpha = 0.85f)),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = RecordCoral,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Grabar mi voz",
                    color = Color(0xFFFFD5DC),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = onPreviewToggle,
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().height(48.dp).testTag("btn_ready_preview"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.5.dp, if (state.previewing) RecordCoral else MoonGoldWarm),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                  Icon(
                    imageVector = if (state.previewing) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = if (state.previewing) RecordCoral else MoonGoldWarm,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = if (state.previewing) "Detener vista" else "Probar sonido 4 seg",
                    color = if (state.previewing) RecordCoral else MoonGoldWarm,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                }

                if (onSaveTreatment != null) {
                  OutlinedButton(
                    onClick = {
                      saveNameInput = config.title.take(30)
                      showSaveDialog = true
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("btn_ready_save_treatment"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, MoonAmber.copy(alpha = 0.78f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.BookmarkAdd,
                      contentDescription = "Guardar tratamiento",
                      tint = MoonGold,
                      modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Guardar",
                      color = MoonGold,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                    )
                  }
                }
              }

              if (!savedFeedbackMessage.isNullOrBlank()) {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(10.dp),
                  color = com.example.ui.theme.SuccessEmerald.copy(alpha = 0.18f),
                  border = BorderStroke(1.dp, com.example.ui.theme.SuccessEmerald.copy(alpha = 0.65f)),
                ) {
                  Text(
                    text = savedFeedbackMessage,
                    color = Color(0xFFA7F3D0),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(2.dp))

            TutaWizardNavRow(
              backLabel = "Retornar",
              nextLabel = "Seguir",
              backTestTag = "btn_protocol_retornar_step0",
              nextTestTag = "btn_protocol_seguir_resumen",
              onBack = onStopAndBack,
              onNext = { currentStep = 1 },
            )
          } else {
            // STEP 1: Summary of all settings + Start session + Send QR plan + Retornar
            TutaSectionCard(title = "✨ Detalles de la sesión") {
              TutaSummaryRow(label = "Tratamiento", value = "${config.emoji} ${config.title}", valueColor = MoonGold)
              TutaSummaryRow(label = "Sonido", value = audioSpecLabel)
              TutaSummaryRow(label = "Duración", value = "${config.durationMinutes} min", valueColor = Color(0xFF86EFAC))
              TutaSummaryRow(label = "Color de luz", value = config.lightColorName, dotColor = config.lightColor)
              TutaSummaryRow(
                label = "Audífonos",
                value = if (config.soundMode.requiresHeadphones) "Recomendados" else "Opcionales",
              )
              TutaSummaryRow(label = "Mi voz", value = voiceStatusLabel)
              if (config.affirmationText.isNotBlank()) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Text(
                  text = "🕉️ “${config.affirmationText}”",
                  color = CreamText,
                  fontSize = 12.5.sp,
                  fontStyle = FontStyle.Italic,
                  lineHeight = 17.sp,
                )
              }
            }

            Button(
              onClick = onStart,
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(52.dp).testTag("btn_ready_start"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Iniciar sesión (${config.durationMinutes} min)",
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Black,
              )
            }

            OutlinedButton(
              onClick = onSendToPatient,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("btn_ready_enviar_paciente"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = if (canSendToPatient) 0.7f else 0.45f)),
            ) {
              Icon(
                imageVector = if (canSendToPatient) Icons.Rounded.QrCode2 else Icons.Rounded.Lock,
                contentDescription = null,
                tint = MoonGold,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(7.dp))
              Text(
                text =
                  if (canSendToPatient) "Enviar plan diario a usuario (QR)"
                  else "Enviar plan diario a usuario (QR) · PRO",
                color = MoonGold,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }

            OutlinedButton(
              onClick = { currentStep = 0 },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("btn_protocol_retornar_resumen"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.6f)),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = MoonGoldWarm,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Retornar a descripción y tiempo",
                color = MoonGoldWarm,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
        }
      }
    }

    if (showSaveDialog && onSaveTreatment != null) {
      AlertDialog(
        onDismissRequest = { showSaveDialog = false },
        containerColor = DeepNightCard,
        titleContentColor = MoonGold,
        title = { Text("Guardar tratamiento", fontWeight = FontWeight.Black) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Guarda esta combinación con su duración, sonido, luz y mantra en Mis Tratamientos Guardados.",
              color = CreamText,
              fontSize = 12.5.sp,
            )
            OutlinedTextField(
              value = saveNameInput,
              onValueChange = { saveNameInput = it },
              label = { Text("Nombre") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("input_ready_save_name"),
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
              onSaveTreatment(saveNameInput)
              showSaveDialog = false
            },
            colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
          ) {
            Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          TextButton(onClick = { showSaveDialog = false }) {
            Text("Cancelar", color = MoonGoldWarm)
          }
        },
      )
    }
    return
  }

  // Fullscreen synchronized light + audio session view
  val textColor = if (state.isDarkText) Color(0xFF111111) else Color.White
  val minutes = state.remainingSeconds / 60
  val secs = state.remainingSeconds % 60
  val formattedTime = "$minutes:${secs.toString().padStart(2, '0')}"

  val audioReadout =
    when (config.soundMode) {
      SoundMode.PURE_TONE -> "Tono Puro: ${formatHz(config.carrierHz)} Hz (Izq = Der)"
      SoundMode.BINAURAL -> {
        val (fL, fR) = SoundModeEngine.binauralFrequencies(config.carrierHz, config.beatHz)
        "Izq: ${"%.2f".format(fL)} Hz  |  Der: ${"%.2f".format(fR)} Hz"
      }
      SoundMode.EIGHT_D -> "8D 360°: ${formatHz(config.carrierHz)} Hz · Órbita ${config.orbitSpeed.label}"
    }

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          brush =
            Brush.radialGradient(
              colors = listOf(state.secondaryGlowColor, state.backgroundColor),
            )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 420.dp)
          .fillMaxWidth()
          .heightIn(min = maxHeight)
          .verticalScroll(rememberScrollState())
          .padding(start = 20.dp, end = 20.dp, top = 56.dp, bottom = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("protocol_active_header"),
        shape = RoundedCornerShape(16.dp),
        color = textColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.25f)),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = config.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = textColor,
            textAlign = TextAlign.Center,
          )
          Text(
            text = config.subtitle,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )
          if (config.journeySteps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Etapa ${state.journeyStepIndex + 1} / ${config.journeySteps.size}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = textColor.copy(alpha = 0.90f),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              config.journeySteps.forEachIndexed { idx, step ->
                val isCurrent = idx == state.journeyStepIndex
                val isDone = idx < state.journeyStepIndex
                Box(
                  modifier =
                    Modifier
                      .size(if (isCurrent) 11.dp else 7.dp)
                      .clip(CircleShape)
                      .background(
                        when {
                          isCurrent -> step.color
                          isDone -> step.color.copy(alpha = 0.55f)
                          else -> textColor.copy(alpha = 0.25f)
                        }
                      )
                )
              }
            }
          }
          if (config.journeySteps.isEmpty() && config.multiPhaseSteps.size >= 2) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Fase ${state.multiPhaseStepIndex + 1} / ${config.multiPhaseSteps.size} · ${state.activePhaseStep?.phaseTitle.orEmpty()}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = textColor.copy(alpha = 0.92f),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              config.multiPhaseSteps.forEachIndexed { idx, step ->
                val isCurrent = idx == state.multiPhaseStepIndex
                val isDone = idx < state.multiPhaseStepIndex
                Box(
                  modifier =
                    Modifier
                      .size(if (isCurrent) 11.dp else 7.dp)
                      .clip(CircleShape)
                      .background(
                        when {
                          isCurrent -> step.lightColor
                          isDone -> step.lightColor.copy(alpha = 0.55f)
                          else -> textColor.copy(alpha = 0.25f)
                        }
                      )
                )
              }
            }
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Breathing / 8D Orbital Canvas Halo
        Box(
          modifier = Modifier.size(168.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.40f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
              color = textColor.copy(alpha = 0.22f),
              radius = radius,
              center = center,
              style = Stroke(width = 2.5.dp.toPx()),
            )
            if (config.soundMode == SoundMode.EIGHT_D) {
              val angle = state.orbitProgress * 2.0 * PI - PI / 2.0
              val orbX = center.x + (radius * cos(angle)).toFloat()
              val orbY = center.y + (radius * sin(angle)).toFloat()
              drawCircle(
                color = textColor.copy(alpha = 0.92f),
                radius = 9.dp.toPx(),
                center = Offset(orbX, orbY),
              )
            } else {
              val pulseR = radius * (0.72f + 0.16f * sin(state.orbitProgress * 2.0 * PI).toFloat())
              drawCircle(
                color = textColor.copy(alpha = 0.16f),
                radius = pulseR,
                center = center,
              )
            }
          }
          Text(text = config.emoji, fontSize = 54.sp)
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = state.phaseLabel,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.5.sp,
          color = textColor.copy(alpha = 0.9f),
          textAlign = TextAlign.Center,
        )

        Text(
          text = formattedTime,
          fontSize = 76.sp,
          fontWeight = FontWeight.Black,
          color = textColor,
          lineHeight = 82.sp,
        )

        Text(
          text = audioReadout,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = textColor.copy(alpha = 0.80f),
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Surface(shape = CircleShape, color = textColor.copy(alpha = 0.14f)) {
          Text(
            text = config.soundMode.badgeText,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }

        val activeBreathGuide = state.activePhaseStep?.breathGuide
        if (!activeBreathGuide.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "🌬️ $activeBreathGuide",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 310.dp),
          )
        }

        if (config.affirmationText.isNotBlank()) {
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "\"${config.affirmationText}\"",
            fontSize = 14.sp,
            fontStyle = FontStyle.Italic,
            lineHeight = 20.sp,
            color = textColor.copy(alpha = 0.90f),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (!state.isPaused) {
          Button(
            onClick = onPause,
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .height(50.dp)
                .testTag("btn_protocol_pause"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
            contentPadding = PaddingValues(vertical = 12.dp),
          ) {
            Text(text = "⏸ Pausar", fontSize = 15.sp, fontWeight = FontWeight.Bold)
          }
        } else {
          Button(
            onClick = onResume,
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .height(50.dp)
                .testTag("btn_protocol_resume"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = AmberPhraseBorder, contentColor = Color.Black),
            contentPadding = PaddingValues(vertical = 12.dp),
          ) {
            Text(text = "▶ Continuar", fontSize = 15.sp, fontWeight = FontWeight.Bold)
          }
        }

        OutlinedButton(
          onClick = onStopAndBack,
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .height(50.dp)
              .testTag("btn_protocol_exit"),
          shape = CircleShape,
          border = BorderStroke(1.dp, textColor.copy(alpha = 0.55f)),
          contentPadding = PaddingValues(vertical = 12.dp),
        ) {
          Text(
            text = "✕ Salir",
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
