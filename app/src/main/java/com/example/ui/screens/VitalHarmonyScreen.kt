package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.ui.VitalHarmonyConfig
import com.example.ui.components.ChakraTopBar
import com.example.ui.components.TutaOptionPill
import com.example.ui.components.TutaSectionCard
import com.example.ui.components.TutaSelectableRowCard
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VitalHarmonyScreen(
  config: VitalHarmonyConfig,
  hasAnyMusic: Boolean,
  canSendToPatient: Boolean = true,
  introVoiceEnabled: Boolean,
  introVoiceState: IntroVoiceUiState,
  hasCustomIntroAudio: Boolean,
  onSelectJourneyMode: (VitalJourneyMode) -> Unit,
  onSelectMinutesPerChakra: (Int) -> Unit,
  onSelectAudioStyle: (ChakraAudioStyle) -> Unit,
  onSelectBinauralPreset: (BinauralWavePreset) -> Unit,
  onSelect8DSpeed: (Spatial8DSpeed) -> Unit,
  onToggleIntroVoice: (Boolean) -> Unit,
  onPreviewIntroVoice: (IntroVoiceKey) -> Unit,
  onImportCustomIntroAudio: (Uri) -> Unit,
  onDeleteCustomIntroAudio: () -> Unit,
  onSendToPatient: () -> Unit = {},
  onStartVitalSession: (PlaybackMode) -> Unit,
  onOpenMantras: () -> Unit,
  onBackToPortada: () -> Unit,
) {
  BackHandler { onBackToPortada() }

  val sequence = config.journeyMode.sequence()
  val totalMinutes = sequence.size * config.minutesPerChakra
  val activeIntroKey = IntroVoiceKey.forChakra(config.audioStyle, isVitalJourney = true)
  val spectrumColors = sequence.map { it.color }
  val customIntroPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onImportCustomIntroAudio(uri)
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
        backTestTag = "btn_vital_volver",
        onBack = onBackToPortada,
      )

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Centered header matching CustomFrequencyScreen
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "Armonización Vital",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = MoonGold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Recorrido continuo de los chakras con luz, sonido y voz",
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = CreamText.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )
        }

        // Refined Summary Card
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
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = CircleShape,
                  color = NightIndigoBg,
                  border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                ) {
                  Text(
                    text = "${sequence.size} etapas · ${config.minutesPerChakra} min c/u",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CreamText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Surface(
                  shape = CircleShape,
                  color = NightIndigoBg,
                  border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.5f)),
                ) {
                  Text(
                    text = "$totalMinutes min total",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MoonGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                sequence.forEach { freq ->
                  Surface(
                    shape = CircleShape,
                    color = NightIndigoBg,
                    border = BorderStroke(1.dp, freq.color.copy(alpha = 0.45f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      Box(
                        modifier =
                          Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(freq.color)
                      )
                      Text(
                        text = "${freq.hz}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CreamText,
                      )
                    }
                  }
                }
              }

              Text(
                text = activeIntroKey.soundDescriptor,
                fontSize = 11.5.sp,
                color = MutedLavender,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        // 1. Recorrido energético
        TutaSectionCard(title = "1. Recorrido energético") {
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
                onClick = { onSelectJourneyMode(mode) },
                testTag = "opt_vital_journey_${mode.name.lowercase()}",
                leading = {
                  Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MoonGold.copy(alpha = 0.16f) else DeepNightCard,
                    border =
                      BorderStroke(
                        1.dp,
                        if (selected) MoonGold.copy(alpha = 0.55f)
                        else Color.White.copy(alpha = 0.12f),
                      ),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) MoonGold else MutedLavender,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                },
              )
            }
          }
        }

        // 2. Tiempo por chakra
        TutaSectionCard(title = "2. Tiempo por chakra") {
          Text(
            text = "Duración total calculada: $totalMinutes min (${sequence.size} etapas)",
            fontSize = 11.5.sp,
            color = MutedLavender,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(1, 2, 3, 5).forEach { mins ->
              TutaOptionPill(
                label = "$mins min",
                selected = config.minutesPerChakra == mins,
                onClick = { onSelectMinutesPerChakra(mins) },
                testTag = "opt_vital_mins_$mins",
              )
            }
          }
        }

        // 3. Tipo de sonido (Motor 3 modos) — matches CustomFrequencyScreen section 2
        TutaSectionCard(title = "3. Tipo de sonido (Motor 3 modos)") {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChakraAudioStyle.entries.forEach { style ->
              TutaSelectableRowCard(
                title = style.title,
                subtitle = style.subtitle,
                selected = config.audioStyle == style,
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
              Spacer(modifier = Modifier.height(2.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Headphones,
                  contentDescription = null,
                  tint = MoonGoldWarm,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = "Pulso binaural (usa audífonos) · Ej. inicio Izq ${"%.1f".format(fL)} / Der ${"%.1f".format(fR)} Hz",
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
                    onClick = { onSelectBinauralPreset(preset) },
                    testTag = "opt_vital_binaural_${preset.name.lowercase()}",
                  )
                }
              }
            }
            ChakraAudioStyle.SOLFEGGIO_8D -> {
              Spacer(modifier = Modifier.height(2.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Headphones,
                  contentDescription = null,
                  tint = MoonGoldWarm,
                  modifier = Modifier.size(15.dp),
                )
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

        // 4. Voz guía al iniciar y cerrar
        TutaSectionCard(title = "4. Voz guía al iniciar y cerrar") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f).padding(end = 10.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "Acompañamiento hablado",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (introVoiceEnabled) Color.White else Color.White.copy(alpha = 0.55f),
              )
              Text(
                text =
                  when (introVoiceState) {
                    is IntroVoiceUiState.Preparing -> "Preparando voz cálida..."
                    is IntroVoiceUiState.Speaking -> introVoiceState.detail
                    is IntroVoiceUiState.Error -> introVoiceState.message
                    IntroVoiceUiState.Idle ->
                      if (hasCustomIntroAudio) "Audio propio listo sin internet"
                      else "Adaptada a ${activeIntroKey.soundDescriptor}"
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
                onClick = { onPreviewIntroVoice(activeIntroKey) },
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_vital_preview_intro_voice"),
                shape = RoundedCornerShape(14.dp),
                border =
                  BorderStroke(
                    1.2.dp,
                    if (introVoiceState is IntroVoiceUiState.Speaking) RecordCoral
                    else SuccessEmerald.copy(alpha = 0.85f),
                  ),
                contentPadding = PaddingValues(horizontal = 8.dp),
              ) {
                Icon(
                  imageVector =
                    if (introVoiceState is IntroVoiceUiState.Speaking) Icons.Rounded.Stop
                    else Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint =
                    if (introVoiceState is IntroVoiceUiState.Speaking) RecordCoral
                    else Color(0xFF6EE7B7),
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text =
                    when (introVoiceState) {
                      is IntroVoiceUiState.Preparing -> "Preparando..."
                      is IntroVoiceUiState.Speaking -> "Detener voz"
                      else -> "Escuchar voz"
                    },
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (introVoiceState is IntroVoiceUiState.Speaking) RecordCoral
                    else Color(0xFFA7F3D0),
                  maxLines = 1,
                )
              }

              OutlinedButton(
                onClick = { customIntroPicker.launch(arrayOf("audio/*")) },
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_vital_import_intro_voice"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.65f)),
                contentPadding = PaddingValues(horizontal = 8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AudioFile,
                  contentDescription = null,
                  tint = MoonGold,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = if (hasCustomIntroAudio) "Cambiar MP3" else "Audio propio",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = MoonGold,
                  maxLines = 1,
                )
              }
            }

            if (hasCustomIntroAudio) {
              OutlinedButton(
                onClick = { onDeleteCustomIntroAudio() },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_vital_delete_intro_voice"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.7f)),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Quitar audio propio",
                  tint = Color(0xFFFFB4AB),
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Quitar audio propio",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFFB4AB),
                )
              }
            }
          }
        }

        // Single refined primary green CTA matching CustomFrequencyScreen
        Button(
          onClick = { onStartVitalSession(PlaybackMode.SCREEN_ONLY) },
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(54.dp)
              .testTag("btn_vital_iniciar"),
          shape = RoundedCornerShape(16.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = HealingGreenDarkEnd,
              contentColor = Color.White,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Iniciar tratamiento ($totalMinutes min)",
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Black,
          )
        }

        // Sleek secondary outlined music button
        OutlinedButton(
          onClick = {
            if (hasAnyMusic) onStartVitalSession(PlaybackMode.MUSIC)
            else onOpenMantras()
          },
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .alpha(if (hasAnyMusic) 1f else 0.85f)
              .testTag("btn_vital_iniciar_musica"),
          shape = RoundedCornerShape(14.dp),
          border =
            BorderStroke(
              1.2.dp,
              if (hasAnyMusic) SuccessEmerald else MoonGoldWarm.copy(alpha = 0.65f),
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = if (hasAnyMusic) Color(0xFF6EE7B7) else MoonGoldWarm,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(7.dp))
          Text(
            text =
              if (hasAnyMusic) "Iniciar con música y mantras"
              else "Subir música en Mantras y Mi Voz",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (hasAnyMusic) Color(0xFFA7F3D0) else MoonGoldWarm,
            maxLines = 1,
          )
        }

        // Subtle gold-outlined QR sharing bar
        OutlinedButton(
          onClick = onSendToPatient,
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .testTag("btn_vital_enviar_paciente"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MoonAmber.copy(alpha = if (canSendToPatient) 0.65f else 0.45f)),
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
      }
    }
  }
}
