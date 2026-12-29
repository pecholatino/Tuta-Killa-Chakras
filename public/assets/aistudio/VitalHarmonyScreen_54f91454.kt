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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.material3.HorizontalDivider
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
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.IntroVoiceKey
import com.example.model.PlaybackMode
import com.example.model.Spatial8DSpeed
import com.example.model.VitalJourneyMode
import com.example.ui.VitalHarmonyConfig
import com.example.ui.components.IntiChakrasCompactHeader
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg

private val VitalCardBg = Color(0xFF141933)
private val VitalInnerBg = Color(0xFF0E1328)
private val VitalEmerald = Color(0xFF2E9E6E)
private val VitalEmeraldLight = Color(0xFF5EE0A3)
private val VitalMetaBg = Color(0xFF2D2546)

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
          .widthIn(max = 460.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      // Unified top bar matching 10 Tratamientos Rápidos (← Atrás + INTI CHAKRAS PRO)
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
              .testTag("btn_vital_volver"),
          shape = RoundedCornerShape(14.dp),
          color = VitalCardBg,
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

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(13.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "Armonización Vital",
            fontSize = 21.sp,
            fontWeight = FontWeight.Black,
            color = MoonGold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Recorrido continuo de todos los chakras con luz, sonido y voz",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = MutedLavender,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
          )
        }

        // Summary Hero Card with spectrum top bar
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = VitalCardBg,
          border = BorderStroke(1.2.dp, MoonGold.copy(alpha = 0.65f)),
          shadowElevation = 4.dp,
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(4.dp)
                  .background(Brush.horizontalGradient(spectrumColors))
            )

            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(shape = CircleShape, color = VitalMetaBg) {
                  Text(
                    text = "${sequence.size} etapas • ${config.minutesPerChakra} min c/u",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD6CCFF),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Surface(shape = CircleShape, color = MoonGold.copy(alpha = 0.18f)) {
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
                    color = freq.color,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                  ) {
                    Text(
                      text = "${freq.hz}",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Black,
                      color = if (freq.isLightColor) Color(0xFF1A1405) else Color.White,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }
              }

              Text(
                text = "Modo actual: ${activeIntroKey.soundDescriptor}",
                fontSize = 12.sp,
                color = CreamText.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        // Card 1: Recorrido energético + Tiempo por chakra
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = VitalCardBg,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        ) {
          Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Recorrido energético:",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGold,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              VitalJourneyMode.entries.forEach { mode ->
                val selected = config.journeyMode == mode
                Surface(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(14.dp))
                      .clickable { onSelectJourneyMode(mode) }
                      .testTag("opt_vital_journey_${mode.name.lowercase()}"),
                  shape = RoundedCornerShape(14.dp),
                  color = if (selected) MoonGold.copy(alpha = 0.14f) else VitalInnerBg,
                  border =
                    BorderStroke(
                      width = if (selected) 1.5.dp else 1.dp,
                      color = if (selected) MoonGold else Color.White.copy(alpha = 0.14f),
                    ),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Surface(
                      modifier = Modifier.size(40.dp),
                      shape = RoundedCornerShape(11.dp),
                      color = if (selected) MoonGold.copy(alpha = 0.22f) else VitalCardBg,
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(text = mode.emoji, fontSize = 20.sp)
                      }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = mode.title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MoonGold else Color.White,
                      )
                      Text(
                        text = mode.subtitle,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        color = MutedLavender,
                      )
                    }

                    if (selected) {
                      Surface(shape = CircleShape, color = MoonGold) {
                        Text(
                          text = "Activo",
                          fontSize = 10.5.sp,
                          fontWeight = FontWeight.Black,
                          color = DeepNightCard,
                          modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.10f))

            Text(
              text = "Tiempo por chakra:",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGold,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(1, 2, 3, 5).forEach { mins ->
                val active = config.minutesPerChakra == mins
                Surface(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(CircleShape)
                      .clickable { onSelectMinutesPerChakra(mins) }
                      .testTag("opt_vital_mins_$mins"),
                  shape = CircleShape,
                  color = if (active) MoonGold else Color.Transparent,
                  border =
                    BorderStroke(
                      width = 1.dp,
                      color = if (active) MoonGold else Color.White.copy(alpha = 0.24f),
                    ),
                ) {
                  Box(
                    modifier = Modifier.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "$mins min",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (active) DeepNightCard else Color.White,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }

        // Card 2: Modo de sonido y voz guía
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = VitalCardBg,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        ) {
          Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
          ) {
            Text(
              text = "Modo de sonido:",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGold,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              ChakraAudioStyle.entries.forEach { style ->
                val selected = config.audioStyle == style
                val title =
                  when (style) {
                    ChakraAudioStyle.PURE_SOLFEGGIO -> "🎵 Puro"
                    ChakraAudioStyle.SOLFEGGIO_BINAURAL -> "🎧 Binaural"
                    ChakraAudioStyle.SOLFEGGIO_8D -> "🌀 8D 360°"
                  }
                val sub =
                  when (style) {
                    ChakraAudioStyle.PURE_SOLFEGGIO -> "Solfeggio"
                    ChakraAudioStyle.SOLFEGGIO_BINAURAL -> "Hz + pulso"
                    ChakraAudioStyle.SOLFEGGIO_8D -> "Envolvente"
                  }
                Surface(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(13.dp))
                      .clickable { onSelectAudioStyle(style) }
                      .testTag("opt_vital_audio_${style.name.lowercase()}"),
                  shape = RoundedCornerShape(13.dp),
                  color = if (selected) MoonGold else VitalInnerBg,
                  border =
                    BorderStroke(
                      width = 1.dp,
                      color = if (selected) MoonGold else Color.White.copy(alpha = 0.2f),
                    ),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = title,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (selected) DeepNightCard else Color.White,
                      textAlign = TextAlign.Center,
                      maxLines = 1,
                    )
                    Text(
                      text = sub,
                      fontSize = 10.sp,
                      color = if (selected) DeepNightCard.copy(alpha = 0.8f) else MutedLavender,
                      maxLines = 1,
                    )
                  }
                }
              }
            }

            if (config.audioStyle == ChakraAudioStyle.SOLFEGGIO_BINAURAL) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Headphones,
                  contentDescription = null,
                  tint = MutedLavender,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Pulso binaural (usa audífonos):",
                  fontSize = 11.5.sp,
                  color = CreamText.copy(alpha = 0.88f),
                )
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                BinauralWavePreset.entries.forEach { preset ->
                  val active = config.binauralPreset == preset
                  Surface(
                    modifier =
                      Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectBinauralPreset(preset) }
                        .testTag("opt_vital_binaural_${preset.name.lowercase()}"),
                    shape = CircleShape,
                    color = if (active) MoonGold else Color.Transparent,
                    border =
                      BorderStroke(
                        1.dp,
                        if (active) MoonGold else Color.White.copy(alpha = 0.24f),
                      ),
                  ) {
                    Text(
                      text = preset.label,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (active) DeepNightCard else Color.White,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                  }
                }
              }
            } else if (config.audioStyle == ChakraAudioStyle.SOLFEGGIO_8D) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Headphones,
                  contentDescription = null,
                  tint = MutedLavender,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Velocidad envolvente 360° (usa audífonos):",
                  fontSize = 11.5.sp,
                  color = CreamText.copy(alpha = 0.88f),
                )
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                Spatial8DSpeed.entries.forEach { speed ->
                  val active = config.spatial8DSpeed == speed
                  Surface(
                    modifier =
                      Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelect8DSpeed(speed) }
                        .testTag("opt_vital_8d_${speed.name.lowercase()}"),
                    shape = CircleShape,
                    color = if (active) MoonGold else Color.Transparent,
                    border =
                      BorderStroke(
                        1.dp,
                        if (active) MoonGold else Color.White.copy(alpha = 0.24f),
                      ),
                  ) {
                    Text(
                      text = speed.label,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (active) DeepNightCard else Color.White,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                  }
                }
              }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.10f))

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
                  text = "🎙️ Voz guía al iniciar y cerrar",
                  fontSize = 13.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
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
                  fontSize = 11.5.sp,
                  color =
                    when (introVoiceState) {
                      is IntroVoiceUiState.Error -> Color(0xFFFFB4AB)
                      is IntroVoiceUiState.Preparing, is IntroVoiceUiState.Speaking -> MoonGold
                      IntroVoiceUiState.Idle ->
                        if (hasCustomIntroAudio) VitalEmeraldLight else MutedLavender
                    },
                )
              }
              Switch(
                checked = introVoiceEnabled,
                onCheckedChange = onToggleIntroVoice,
                modifier = Modifier.testTag("switch_vital_intro_voice"),
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = DeepNightCard,
                    checkedTrackColor = MoonGold,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
                    uncheckedBorderColor = Color.White.copy(alpha = 0.30f),
                  ),
              )
            }

            if (introVoiceEnabled) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = { onPreviewIntroVoice(activeIntroKey) },
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("btn_vital_preview_intro_voice"),
                  shape = RoundedCornerShape(13.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = VitalEmerald,
                      contentColor = Color.White,
                    ),
                ) {
                  Icon(
                    imageVector =
                      if (introVoiceState is IntroVoiceUiState.Speaking) Icons.Rounded.Stop
                      else Icons.Rounded.PlayArrow,
                    contentDescription = null,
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
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                }

                OutlinedButton(
                  onClick = { customIntroPicker.launch(arrayOf("audio/*")) },
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("btn_vital_import_intro_voice"),
                  shape = RoundedCornerShape(13.dp),
                  border = BorderStroke(1.2.dp, VitalEmerald),
                  contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AudioFile,
                    contentDescription = null,
                    tint = VitalEmeraldLight,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = if (hasCustomIntroAudio) "Cambiar MP3" else "Audio propio",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                  )
                }
              }

              if (hasCustomIntroAudio) {
                Surface(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { onDeleteCustomIntroAudio() }
                      .testTag("btn_vital_delete_intro_voice"),
                  shape = RoundedCornerShape(12.dp),
                  color = Color(0xFF4C1D24),
                  border = BorderStroke(1.dp, Color(0xFFFFB4AB).copy(alpha = 0.5f)),
                ) {
                  Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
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
                      fontSize = 12.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFFFB4AB),
                    )
                  }
                }
              }
            }
          }
        }

        // Primary CTA button (matching QuickTreatmentDetailScreen)
        Button(
          onClick = { onStartVitalSession(PlaybackMode.SCREEN_ONLY) },
          modifier =
            Modifier
              .fillMaxWidth()
              .height(54.dp)
              .testTag("btn_vital_iniciar"),
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = VitalEmerald,
              contentColor = Color.White,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(21.dp),
          )
          Spacer(modifier = Modifier.width(7.dp))
          Text(
            text = "Iniciar tratamiento ($totalMinutes min)",
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
          )
        }

        // Music mode bar
        Surface(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(50.dp)
              .alpha(if (hasAnyMusic) 1f else 0.78f)
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                if (hasAnyMusic) onStartVitalSession(PlaybackMode.MUSIC)
                else onOpenMantras()
              }
              .testTag("btn_vital_iniciar_musica"),
          shape = RoundedCornerShape(14.dp),
          color = VitalCardBg,
          border = BorderStroke(1.2.dp, VitalEmerald.copy(alpha = 0.75f)),
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.MusicNote,
              contentDescription = null,
              tint = VitalEmeraldLight,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
              text =
                if (hasAnyMusic) "Iniciar con música y mantras"
                else "Subir música en Mantras y Mi Voz",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
            )
          }
        }

        // Secondary QR bar directly below
        Surface(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(52.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onSendToPatient)
              .testTag("btn_vital_enviar_paciente"),
          shape = RoundedCornerShape(14.dp),
          color = VitalCardBg,
          border = BorderStroke(1.2.dp, MoonGold.copy(alpha = if (canSendToPatient) 0.85f else 0.55f)),
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (canSendToPatient) Icons.Rounded.QrCode2 else Icons.Rounded.Lock,
              contentDescription = null,
              tint = MoonGold,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text =
                if (canSendToPatient) "Enviar plan diario a usuario (QR)"
                else "Enviar plan diario a usuario (QR) • PRO",
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGold,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
