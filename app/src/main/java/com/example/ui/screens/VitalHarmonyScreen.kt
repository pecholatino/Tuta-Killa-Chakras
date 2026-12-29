package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.IntroVoiceUiState
import com.example.audio.SoundModeEngine
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.IntroVoiceKey
import com.example.model.PlaybackMode
import com.example.model.Spatial8DSpeed
import com.example.model.VitalJourneyMode
import com.example.ui.ChakraSoundPreviewState
import com.example.ui.VitalHarmonyConfig
import com.example.ui.components.ChakraTopBar
import com.example.ui.components.TutaOptionPill
import com.example.ui.components.TutaSectionCard
import com.example.ui.components.TutaSelectableRowCard
import com.example.ui.components.TutaSummaryRow
import com.example.ui.components.TutaWizardNavRow
import com.example.ui.components.TutaWizardStepBar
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

/**
 * Guided 5-step wizard for Armonización Vital:
 *   0 = Recorrido (7↑ / 9 tonos / 7↓)               -> Continuar
 *   1 = Voz y audio (+ Probar 4s + Iniciar)          -> Retornar | Siguiente
 *   2 = Modo de sonido (Puro / Binaural / 8D + 4s)   -> Retornar | Siguiente
 *   3 = Tiempos (min por chakra + total)             -> Retornar | Continuar
 *   4 = Resumen (parámetros + Iniciar + Enviar QR)   -> Retornar
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VitalHarmonyScreen(
  config: VitalHarmonyConfig,
  hasAnyMusic: Boolean,
  canSendToPatient: Boolean = true,
  introVoiceEnabled: Boolean,
  introVoiceState: IntroVoiceUiState,
  hasCustomIntroAudio: Boolean,
  soundPreviewState: ChakraSoundPreviewState = ChakraSoundPreviewState(),
  onSelectJourneyMode: (VitalJourneyMode) -> Unit,
  onSelectMinutesPerChakra: (Int) -> Unit,
  onSelectAudioStyle: (ChakraAudioStyle) -> Unit,
  onSelectBinauralPreset: (BinauralWavePreset) -> Unit,
  onSelect8DSpeed: (Spatial8DSpeed) -> Unit,
  onToggleIntroVoice: (Boolean) -> Unit,
  onPreviewIntroVoice: (IntroVoiceKey) -> Unit,
  onImportCustomIntroAudio: (Uri) -> Unit,
  onDeleteCustomIntroAudio: () -> Unit,
  onToggleSoundPreview: () -> Unit = {},
  onSendToPatient: () -> Unit = {},
  onStartVitalSession: (PlaybackMode) -> Unit,
  onOpenMantras: () -> Unit,
  onBackToPortada: () -> Unit,
) {
  var currentStep by remember { mutableIntStateOf(0) }
  val flashProgress = rememberSelectionFlash("vital_wizard_flash")

  fun handleStepBack() {
    if (currentStep > 0) currentStep -= 1 else onBackToPortada()
  }

  BackHandler { handleStepBack() }

  val sequence = config.journeyMode.sequence()
  val totalMinutes = sequence.size * config.minutesPerChakra
  val activeIntroKey = IntroVoiceKey.forChakra(config.audioStyle, isVitalJourney = true)
  val spectrumColors = sequence.map { it.color }
  val customIntroPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onImportCustomIntroAudio(uri)
    }

  val wizardSteps = remember { listOf("1. Ruta", "2. Voz", "3. Sonido", "4. Tiempo", "5. Listo") }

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
        backTestTag = "btn_vital_volver",
        onBack = ::handleStepBack,
      )

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "Armonización Vital",
            fontSize = 19.sp,
            fontWeight = FontWeight.Black,
            color = MoonGold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "${config.journeyMode.shortLabel} · ${sequence.size} etapas · $totalMinutes min total",
            fontSize = 11.5.sp,
            color = CreamText.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )
        }

        // Sleek flashing step indicator
        TutaWizardStepBar(
          steps = wizardSteps,
          currentStep = currentStep,
          flashProgress = flashProgress,
          onStepClick = { currentStep = it },
        )

        when (currentStep) {
          // ── STEP 1: RECORRIDO ──
          0 -> {
            TutaSectionCard(title = "1. Elige tu recorrido energético") {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VitalJourneyMode.entries.forEach { mode ->
                  val selected = config.journeyMode == mode
                  val icon =
                    when (mode) {
                      VitalJourneyMode.SEVEN_CHAKRAS_ASC -> Icons.Rounded.ArrowUpward
                      VitalJourneyMode.FULL_SOLFEGGIO_9 -> Icons.Rounded.AllInclusive
                      VitalJourneyMode.SEVEN_CHAKRAS_DESC -> Icons.Rounded.ArrowDownward
                    }
                  TutaSelectableRowCard(
                    title = mode.title,
                    subtitle = mode.subtitle,
                    selected = selected,
                    flashProgress = flashProgress,
                    onClick = { onSelectJourneyMode(mode) },
                    testTag = "opt_vital_journey_${mode.name.lowercase()}",
                    leading = {
                      Surface(
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MoonGold.copy(alpha = 0.16f) else DeepNightCard,
                        border = BorderStroke(1.dp, if (selected) MoonGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)),
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          Icon(icon, contentDescription = null, tint = if (selected) MoonGold else MutedLavender, modifier = Modifier.size(18.dp))
                        }
                      }
                    },
                  )
                }
              }

              FlowRow(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                sequence.forEach { freq ->
                  Surface(
                    shape = CircleShape,
                    color = NightIndigoBg,
                    border = BorderStroke(1.dp, freq.color.copy(alpha = 0.48f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(freq.color))
                      Text("${freq.hz}", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = CreamText)
                    }
                  }
                }
              }
            }

            Button(
              onClick = { currentStep = 1 },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(50.dp).testTag("btn_vital_continuar_step1"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MoonGold, contentColor = NightIndigoBg),
            ) {
              Text("Continuar", fontSize = 14.sp, fontWeight = FontWeight.Black)
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          }

          // ── STEP 2: VOZ Y AUDIO (exact CustomFrequencyScreen voice card + Probar 4s + Iniciar) ──
          1 -> {
            TutaSectionCard(title = "2. Acompañamiento con mi voz") {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                  Text(
                    text = if (hasCustomIntroAudio) "Reproducir mi audio guía propio" else "Acompañar con voz guía",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (introVoiceEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                  )
                  Text(
                    text =
                      when (introVoiceState) {
                        is IntroVoiceUiState.Preparing -> "Preparando voz cálida..."
                        is IntroVoiceUiState.Speaking -> introVoiceState.detail
                        is IntroVoiceUiState.Error -> introVoiceState.message
                        IntroVoiceUiState.Idle ->
                          if (hasCustomIntroAudio) "Audio propio listo con fade suave"
                          else "Fade suave al iniciar y cerrar el recorrido"
                      },
                    fontSize = 11.sp,
                    color =
                      when (introVoiceState) {
                        is IntroVoiceUiState.Error -> Color(0xFFFFB4AB)
                        is IntroVoiceUiState.Preparing, is IntroVoiceUiState.Speaking -> MoonGold
                        IntroVoiceUiState.Idle ->
                          if (hasCustomIntroAudio) Color(0xFFA7F3D0) else MutedLavender
                      },
                  )
                }
                Switch(
                  checked = introVoiceEnabled,
                  onCheckedChange = onToggleIntroVoice,
                  modifier = Modifier.testTag("switch_vital_intro_voice"),
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = NightIndigoBg,
                      checkedTrackColor = MoonGold,
                    ),
                )
              }

              if (introVoiceEnabled) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = { customIntroPicker.launch(arrayOf("audio/*")) },
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .testTag("btn_vital_import_intro_voice"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.3.dp, MoonAmber.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                  ) {
                    Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = MoonGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = if (hasCustomIntroAudio) "Cambiar MP3" else "Audio propio",
                      color = MoonGold,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                    )
                  }

                  Button(
                    onClick = { onPreviewIntroVoice(activeIntroKey) },
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .testTag("btn_vital_preview_intro_voice"),
                    shape = RoundedCornerShape(14.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = if (introVoiceState is IntroVoiceUiState.Speaking) RecordCoral else SuccessEmerald,
                        contentColor = Color.White,
                      ),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                  ) {
                    Icon(
                      imageVector = if (introVoiceState is IntroVoiceUiState.Speaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                      contentDescription = null,
                      modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text =
                        when (introVoiceState) {
                          is IntroVoiceUiState.Preparing -> "Preparando..."
                          is IntroVoiceUiState.Speaking -> "Detener"
                          else -> "Escuchar voz"
                        },
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                    )
                  }
                }

                if (hasCustomIntroAudio) {
                  OutlinedButton(
                    onClick = onDeleteCustomIntroAudio,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_vital_delete_intro_voice"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.65f)),
                  ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Quitar audio propio", tint = Color(0xFFFFB4AB), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Quitar audio propio", color = Color(0xFFFFB4AB), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }

              if (hasAnyMusic) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                OutlinedButton(
                  onClick = { onStartVitalSession(PlaybackMode.MUSIC) },
                  modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_vital_iniciar_musica"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.7f)),
                ) {
                  Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(17.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Iniciar con música y mantras", color = Color(0xFFA7F3D0), fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            OutlinedButton(
              onClick = onToggleSoundPreview,
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_vital_preview_4s"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.5.dp, if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm),
            ) {
              Icon(
                imageVector = if (soundPreviewState.isPreviewing) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  if (soundPreviewState.isPreviewing) "Detener (${soundPreviewState.remainingSec}s)"
                  else "Probar sonido 4 seg",
                color = if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
              )
            }

            Button(
              onClick = { onStartVitalSession(PlaybackMode.SCREEN_ONLY) },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(52.dp).testTag("btn_vital_iniciar"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd, contentColor = Color.White),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Iniciar sesión ($totalMinutes min)", fontSize = 15.5.sp, fontWeight = FontWeight.Black)
            }

            TutaWizardNavRow(
              onBack = { currentStep = 0 },
              onNext = { currentStep = 2 },
              nextLabel = "Siguiente",
            )
          }

          // ── STEP 3: MODO DE SONIDO ──
          2 -> {
            TutaSectionCard(title = "3. Tipo de sonido (Motor 3 modos)") {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChakraAudioStyle.entries.forEach { style ->
                  TutaSelectableRowCard(
                    title = style.title,
                    subtitle = style.subtitle,
                    selected = config.audioStyle == style,
                    flashProgress = flashProgress,
                    onClick = { onSelectAudioStyle(style) },
                    testTag = "opt_vital_audio_${style.name.lowercase()}",
                  )
                }
              }

              when (config.audioStyle) {
                ChakraAudioStyle.SOLFEGGIO_BINAURAL -> {
                  val firstHz = sequence.first().hz.toDouble()
                  val (fL, fR) =
                    SoundModeEngine.binauralFrequencies(firstHz, config.binauralPreset.beatHz)
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = MoonGoldWarm, modifier = Modifier.size(15.dp))
                    Text(
                      text = "Inicio Izq ${"%.1f".format(fL)} / Der ${"%.1f".format(fR)} Hz (usa audífonos)",
                      fontSize = 11.sp,
                      color = MutedLavender,
                    )
                  }
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    BinauralWavePreset.entries.forEach { preset ->
                      TutaOptionPill(
                        label = preset.label,
                        selected = config.binauralPreset == preset,
                        flashProgress = flashProgress,
                        onClick = { onSelectBinauralPreset(preset) },
                        testTag = "opt_vital_binaural_${preset.name.lowercase()}",
                      )
                    }
                  }
                }
                ChakraAudioStyle.SOLFEGGIO_8D -> {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = MoonGoldWarm, modifier = Modifier.size(15.dp))
                    Text(
                      text = "Velocidad de órbita 360° (usa audífonos):",
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = MoonGoldWarm,
                    )
                  }
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Spatial8DSpeed.entries.forEach { speed ->
                      TutaOptionPill(
                        label = speed.label,
                        selected = config.spatial8DSpeed == speed,
                        flashProgress = flashProgress,
                        onClick = { onSelect8DSpeed(speed) },
                        testTag = "opt_vital_8d_${speed.name.lowercase()}",
                      )
                    }
                  }
                }
                ChakraAudioStyle.PURE_SOLFEGGIO -> {
                  Text(
                    text = "Onda senoidal exacta en ambos oídos en cada etapa. Ideal con o sin audífonos.",
                    fontSize = 11.sp,
                    color = MutedLavender,
                  )
                }
              }
            }

            OutlinedButton(
              onClick = onToggleSoundPreview,
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_vital_preview_4s_step3"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.5.dp, if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm),
            ) {
              Icon(
                imageVector = if (soundPreviewState.isPreviewing) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  if (soundPreviewState.isPreviewing) "Detener (${soundPreviewState.remainingSec}s)"
                  else "Probar sonido 4 seg",
                color = if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
              )
            }

            TutaWizardNavRow(
              onBack = { currentStep = 1 },
              onNext = { currentStep = 3 },
              nextLabel = "Siguiente",
            )
          }

          // ── STEP 4: TIEMPOS ──
          3 -> {
            TutaSectionCard(title = "4. Tiempo por chakra") {
              Text(
                text = "Duración total calculada: $totalMinutes min (${sequence.size} etapas)",
                fontSize = 12.sp,
                color = MoonGold,
                fontWeight = FontWeight.Bold,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                listOf(1, 2, 3, 5).forEach { mins ->
                  TutaOptionPill(
                    label = "$mins min",
                    selected = config.minutesPerChakra == mins,
                    flashProgress = flashProgress,
                    onClick = { onSelectMinutesPerChakra(mins) },
                    testTag = "opt_vital_mins_$mins",
                  )
                }
              }
            }

            TutaWizardNavRow(
              onBack = { currentStep = 2 },
              onNext = { currentStep = 4 },
              nextLabel = "Continuar",
            )
          }

          // ── STEP 5: RESUMEN + INICIAR + QR ──
          4 -> {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              color = DeepNightCard,
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.35f)),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(3.dp)
                      .background(Brush.horizontalGradient(spectrumColors))
                )
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "5. Parámetros elegidos",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MoonGold,
                  )
                  TutaSummaryRow(label = "Recorrido", value = config.journeyMode.title, valueColor = MoonGold)
                  TutaSummaryRow(label = "Etapas", value = "${sequence.size} chakras/tonos")
                  TutaSummaryRow(label = "Tiempo por etapa", value = "${config.minutesPerChakra} min")
                  TutaSummaryRow(label = "Duración total", value = "$totalMinutes min", valueColor = MoonGold)
                  TutaSummaryRow(
                    label = "Modo de sonido",
                    value =
                      when (config.audioStyle) {
                        ChakraAudioStyle.PURE_SOLFEGGIO -> "Puro Solfeggio"
                        ChakraAudioStyle.SOLFEGGIO_BINAURAL -> "Binaural · ${config.binauralPreset.label}"
                        ChakraAudioStyle.SOLFEGGIO_8D -> "8D 360° · ${config.spatial8DSpeed.label}"
                      },
                  )
                  TutaSummaryRow(
                    label = "Voz guía",
                    value =
                      when {
                        !introVoiceEnabled -> "Desactivada"
                        hasCustomIntroAudio -> "Audio propio MP3"
                        else -> "Activada"
                      },
                    valueColor = if (introVoiceEnabled) Color(0xFFA7F3D0) else CreamText,
                  )
                }
              }
            }

            Button(
              onClick = { onStartVitalSession(PlaybackMode.SCREEN_ONLY) },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(54.dp).testTag("btn_vital_resumen_iniciar"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd, contentColor = Color.White),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Iniciar sesión ($totalMinutes min)", fontSize = 15.5.sp, fontWeight = FontWeight.Black)
            }

            OutlinedButton(
              onClick = onSendToPatient,
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_vital_enviar_paciente"),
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
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MoonGold,
                maxLines = 1,
              )
            }

            OutlinedButton(
              onClick = { currentStep = 3 },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
            ) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = MutedLavender, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("Retornar a tiempos", color = MutedLavender, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
