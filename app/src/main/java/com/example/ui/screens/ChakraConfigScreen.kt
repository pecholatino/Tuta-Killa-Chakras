package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.audio.IntroVoiceUiState
import com.example.audio.SoundModeEngine
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.IntroVoiceKey
import com.example.model.MantraItem
import com.example.model.PlaybackMode
import com.example.model.Spatial8DSpeed
import com.example.ui.ChakraSessionConfig
import com.example.ui.components.ChakraTopBar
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChakraConfigScreen(
  config: ChakraSessionConfig,
  selectedMantra: MantraItem,
  allMantras: List<MantraItem>,
  mantraVoiceSet: Set<String>,
  mantraMusicSet: Set<String>,
  canUseVoice: Boolean,
  canSendToPatient: Boolean = true,
  isPlayingVoicePreview: Boolean,
  isPlayingMusicPreview: Boolean,
  previewProgress: Float,
  introVoiceEnabled: Boolean,
  introVoiceState: IntroVoiceUiState,
  onSelectAudioStyle: (ChakraAudioStyle) -> Unit,
  onSelectBinauralPreset: (BinauralWavePreset) -> Unit,
  onSelect8DSpeed: (Spatial8DSpeed) -> Unit,
  onSelectDuration: (Int) -> Unit,
  onSelectVoiceRepeat: (Int) -> Unit,
  onSelectMantra: (String) -> Unit,
  onToggleIntroVoice: (Boolean) -> Unit,
  onPreviewIntroVoice: (IntroVoiceKey) -> Unit,
  onOpenMantraStudio: (String) -> Unit,
  onToggleVoicePreview: () -> Unit,
  onToggleMusicPreview: () -> Unit,
  onUpgradeToPro: () -> Unit,
  onSendToPatient: () -> Unit = {},
  onStartSession: (PlaybackMode) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val freq = config.frequency
  val hasSelectedVoice = mantraVoiceSet.contains(selectedMantra.id)
  val hasAnyMusic = mantraMusicSet.contains(selectedMantra.id) || mantraMusicSet.isNotEmpty()
  val comfortGainPct = (SoundModeEngine.comfortGainForHz(freq.hz.toDouble()) * 100).toInt()
  val introKey = IntroVoiceKey.forChakra(config.audioStyle, isVitalJourney = false)

  var showMantraPicker by remember { mutableStateOf(false) }
  var showProUpgradeDialog by remember { mutableStateOf(false) }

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
        backTestTag = "btn_chakra_cfg_volver",
        onBack = onBack,
      )

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Centered header mirroring CustomFrequencyScreen
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = "${freq.hz} Hz • ${freq.spanishName}",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = MoonGold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "${freq.sanskritName} · ${freq.purpose}",
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = CreamText.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )
        }

        // 1. Frequency & Active Mantra Card
        ConfigSectionCard(title = "1. Frecuencia y mantra activo") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = CircleShape,
              color = NightIndigoBg,
              border = BorderStroke(1.dp, freq.color.copy(alpha = 0.72f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(9.dp)
                      .clip(CircleShape)
                      .background(freq.color)
                )
                Text(
                  text = "${freq.hz} Hz · ${freq.sanskritName}",
                  color = Color.White,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }

            Surface(
              shape = CircleShape,
              color = NightIndigoBg,
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.45f)),
            ) {
              Text(
                text = "${config.durationMinutes} min · $comfortGainPct%",
                color = MoonGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }

          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NightIndigoBg,
            border = BorderStroke(1.dp, freq.color.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "MANTRA ACTIVO · ${selectedMantra.bijaOrTag}",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                color = MutedLavender,
                textAlign = TextAlign.Center,
              )
              Text(
                text = "“${selectedMantra.text}”",
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                color = MoonGold,
                textAlign = TextAlign.Center,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { showMantraPicker = true },
              modifier =
                Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("btn_cambiar_mantra"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.65f)),
              contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = null,
                tint = MoonGold,
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Cambiar mantra",
                color = MoonGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            OutlinedButton(
              onClick = {
                if (canUseVoice) onOpenMantraStudio(selectedMantra.id)
                else showProUpgradeDialog = true
              },
              modifier =
                Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("btn_chakra_cfg_grabar"),
              shape = RoundedCornerShape(14.dp),
              border =
                BorderStroke(
                  1.2.dp,
                  if (canUseVoice) RecordCoral.copy(alpha = 0.85f)
                  else MoonAmber.copy(alpha = 0.5f),
                ),
              contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
              Icon(
                imageVector = if (canUseVoice) Icons.Rounded.Mic else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (canUseVoice) RecordCoral else MoonGoldWarm,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = if (canUseVoice) "Estudio / Audio" else "Voz (PRO)",
                color = if (canUseVoice) Color(0xFFFFD5DC) else MoonGoldWarm,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // 2. Sound Mode Card (matches CustomFrequencyScreen section 2)
        ConfigSectionCard(title = "2. Tipo de sonido (Motor 3 modos)") {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChakraAudioStyle.entries.forEach { style ->
              val active = config.audioStyle == style
              Surface(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectAudioStyle(style) }
                    .testTag("opt_audio_${style.name.lowercase()}"),
                shape = RoundedCornerShape(14.dp),
                color = if (active) SlateCardSurface else NightIndigoBg,
                border =
                  BorderStroke(
                    if (active) 1.6.dp else 1.dp,
                    if (active) MoonGold else Color.White.copy(alpha = 0.14f),
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = style.title,
                      fontSize = 13.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (active) MoonGold else Color.White,
                    )
                    Text(
                      text = style.subtitle,
                      fontSize = 11.sp,
                      color = if (active) CreamText else MutedLavender,
                    )
                  }
                  if (active) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(shape = CircleShape, color = MoonGold) {
                      Text(
                        text = "Activo",
                        color = NightIndigoBg,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          when (config.audioStyle) {
            ChakraAudioStyle.SOLFEGGIO_BINAURAL -> {
              val (fL, fR) =
                SoundModeEngine.binauralFrequencies(freq.hz.toDouble(), config.binauralPreset.beatHz)
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Pulso binaural · Izq: ${"%.2f".format(fL)} Hz  |  Der: ${"%.2f".format(fR)} Hz",
                fontSize = 11.sp,
                color = MutedLavender,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                BinauralWavePreset.entries.forEach { preset ->
                  ConfigPill(
                    label = preset.label,
                    selected = config.binauralPreset == preset,
                    onClick = { onSelectBinauralPreset(preset) },
                    testTag = "opt_binaural_${preset.name.lowercase()}",
                  )
                }
              }
            }
            ChakraAudioStyle.SOLFEGGIO_8D -> {
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Velocidad de órbita 360° (usa audífonos):",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = MoonGoldWarm,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Spatial8DSpeed.entries.forEach { speed ->
                  ConfigPill(
                    label = speed.label,
                    selected = config.spatial8DSpeed == speed,
                    onClick = { onSelect8DSpeed(speed) },
                    testTag = "opt_8d_${speed.name.lowercase()}",
                  )
                }
              }
            }
            ChakraAudioStyle.PURE_SOLFEGGIO -> {
              Text(
                text = "Onda senoidal exacta en ambos oídos (${freq.hz} Hz). Ideal con o sin audífonos.",
                fontSize = 11.sp,
                color = MutedLavender,
              )
            }
          }
        }

        // 3. Duration Card
        ConfigSectionCard(title = "3. Duración de la sesión") {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(5, 10, 15, 20, 30).forEach { mins ->
              ConfigPill(
                label = "$mins min",
                selected = config.durationMinutes == mins,
                onClick = { onSelectDuration(mins) },
                testTag = "opt_dur_$mins",
              )
            }
          }
        }

        // 4. Voice & Audio Accompaniment Card (matches CustomFrequencyScreen section 6)
        ConfigSectionCard(title = "4. Acompañamiento con mi voz y audio") {
          // Intro/closing voice guide switch
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = "Voz guía al iniciar y cerrar",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (introVoiceEnabled) Color.White else Color.White.copy(alpha = 0.55f),
              )
              Text(
                text =
                  when (introVoiceState) {
                    is IntroVoiceUiState.Preparing -> "Preparando voz guía..."
                    is IntroVoiceUiState.Speaking -> introVoiceState.detail
                    is IntroVoiceUiState.Error -> introVoiceState.message
                    IntroVoiceUiState.Idle -> introKey.soundDescriptor
                  },
                fontSize = 11.sp,
                color =
                  when (introVoiceState) {
                    is IntroVoiceUiState.Error -> Color(0xFFFFB4AB)
                    is IntroVoiceUiState.Preparing, is IntroVoiceUiState.Speaking -> MoonGold
                    IntroVoiceUiState.Idle -> MutedLavender
                  },
              )
            }
            if (introVoiceEnabled) {
              OutlinedButton(
                onClick = { onPreviewIntroVoice(introKey) },
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .padding(end = 6.dp)
                    .testTag("btn_chakra_preview_intro_voice"),
                shape = CircleShape,
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.8f)),
                contentPadding = PaddingValues(horizontal = 10.dp),
              ) {
                Text(
                  text = if (introVoiceState is IntroVoiceUiState.Speaking) "Parar" else "Oír",
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFA7F3D0),
                )
              }
            }
            Switch(
              checked = introVoiceEnabled,
              onCheckedChange = onToggleIntroVoice,
              modifier = Modifier.testTag("switch_chakra_intro_voice"),
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = NightIndigoBg,
                  checkedTrackColor = MoonGold,
                ),
            )
          }

          HorizontalDivider(color = Color.White.copy(alpha = 0.10f))

          // Recorded mantra voice row
          if (canUseVoice && hasSelectedVoice) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Repetir mi voz cada:",
                fontSize = 11.5.sp,
                color = MutedLavender,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(20, 30, 45).forEach { sec ->
                  ConfigPill(
                    label = "${sec}s",
                    selected = config.voiceRepeatSeconds == sec,
                    onClick = { onSelectVoiceRepeat(sec) },
                    testTag = "opt_voice_repeat_$sec",
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = { onOpenMantraStudio(selectedMantra.id) },
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_chakra_regravar_voz"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, SuccessEmerald),
                contentPadding = PaddingValues(horizontal = 6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Mic,
                  contentDescription = null,
                  tint = SuccessEmerald,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Editar voz",
                  color = Color(0xFFA7F3D0),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }

              OutlinedButton(
                onClick = onToggleVoicePreview,
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_chakra_oir_voz"),
                shape = RoundedCornerShape(14.dp),
                border =
                  BorderStroke(
                    1.2.dp,
                    if (isPlayingVoicePreview) RecordCoral else MoonGoldWarm,
                  ),
                contentPadding = PaddingValues(horizontal = 6.dp),
              ) {
                Icon(
                  imageVector = if (isPlayingVoicePreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint = if (isPlayingVoicePreview) RecordCoral else MoonGoldWarm,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isPlayingVoicePreview) "Detener" else "Oír mi voz",
                  color = if (isPlayingVoicePreview) RecordCoral else MoonGoldWarm,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }
            }

            if (isPlayingVoicePreview) {
              LinearProgressIndicator(
                progress = { previewProgress },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = MoonGold,
                trackColor = Color.White.copy(alpha = 0.14f),
              )
            }
          } else {
            OutlinedButton(
              onClick = {
                if (canUseVoice) onOpenMantraStudio(selectedMantra.id)
                else showProUpgradeDialog = true
              },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(48.dp),
              shape = RoundedCornerShape(14.dp),
              border =
                BorderStroke(
                  1.4.dp,
                  if (canUseVoice) RecordCoral.copy(alpha = 0.85f)
                  else MoonAmber.copy(alpha = 0.5f),
                ),
            ) {
              Icon(
                imageVector = if (canUseVoice) Icons.Rounded.Mic else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (canUseVoice) RecordCoral else MoonGoldWarm,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  if (canUseVoice) "Grabar mi voz para este mantra"
                  else "Grabar mi voz (Plan PRO)",
                color = if (canUseVoice) Color(0xFFFFD5DC) else MoonGoldWarm,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          if (hasAnyMusic) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "🎵 Audio / música de mantra listo",
                fontSize = 11.5.sp,
                color = CreamText,
                modifier = Modifier.weight(1f),
              )
              OutlinedButton(
                onClick = onToggleMusicPreview,
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_chakra_oir_musica"),
                shape = RoundedCornerShape(14.dp),
                border =
                  BorderStroke(
                    1.2.dp,
                    if (isPlayingMusicPreview) RecordCoral else MoonGoldWarm,
                  ),
                contentPadding = PaddingValues(horizontal = 12.dp),
              ) {
                Icon(
                  imageVector = if (isPlayingMusicPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint = if (isPlayingMusicPreview) RecordCoral else MoonGoldWarm,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isPlayingMusicPreview) "Parar" else "Oír audio",
                  color = if (isPlayingMusicPreview) RecordCoral else MoonGoldWarm,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            if (isPlayingMusicPreview) {
              LinearProgressIndicator(
                progress = { previewProgress },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = MoonGold,
                trackColor = Color.White.copy(alpha = 0.14f),
              )
            }
          }
        }

        // Secondary launch options in refined outlined style (replaces clunky stacked green blocks)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = {
              when {
                !canUseVoice -> showProUpgradeDialog = true
                hasSelectedVoice -> onStartSession(PlaybackMode.VOICE)
                else -> onOpenMantraStudio(selectedMantra.id)
              }
            },
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .testTag("btn_chakra_iniciar_voz"),
            shape = RoundedCornerShape(14.dp),
            border =
              BorderStroke(
                1.3.dp,
                if (canUseVoice && hasSelectedVoice) SuccessEmerald
                else MoonGoldWarm.copy(alpha = 0.65f),
              ),
            contentPadding = PaddingValues(horizontal = 8.dp),
          ) {
            Icon(
              imageVector = if (canUseVoice) Icons.Rounded.Mic else Icons.Rounded.Lock,
              contentDescription = null,
              tint = if (canUseVoice && hasSelectedVoice) Color(0xFF6EE7B7) else MoonGoldWarm,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text =
                when {
                  !canUseVoice -> "Con mi voz (PRO)"
                  hasSelectedVoice -> "Con mi voz"
                  else -> "Grabar voz"
                },
              color = if (canUseVoice && hasSelectedVoice) Color(0xFFA7F3D0) else MoonGoldWarm,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }

          OutlinedButton(
            onClick = {
              if (hasAnyMusic) onStartSession(PlaybackMode.MUSIC)
              else onOpenMantraStudio(selectedMantra.id)
            },
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .testTag("btn_chakra_iniciar_musica"),
            shape = RoundedCornerShape(14.dp),
            border =
              BorderStroke(
                1.3.dp,
                if (hasAnyMusic) SuccessEmerald else MoonGoldWarm.copy(alpha = 0.65f),
              ),
            contentPadding = PaddingValues(horizontal = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MusicNote,
              contentDescription = null,
              tint = if (hasAnyMusic) Color(0xFF6EE7B7) else MoonGoldWarm,
              modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = if (hasAnyMusic) "Con música" else "Subir audio",
              color = if (hasAnyMusic) Color(0xFFA7F3D0) else MoonGoldWarm,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }

        // Single refined primary green CTA (exact match to CustomFrequencyScreen)
        Button(
          onClick = { onStartSession(PlaybackMode.SCREEN_ONLY) },
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(54.dp)
              .testTag("btn_chakra_iniciar_pantalla"),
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
            text = "Iniciar sesión luz + ${freq.hz} Hz (${config.durationMinutes} min)",
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Subtle outlined QR sharing bar (replaces clunky green box)
        OutlinedButton(
          onClick = onSendToPatient,
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .testTag("btn_chakra_enviar_paciente"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.65f)),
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
              else "Enviar plan por QR (Plan PRO)",
            color = MoonGold,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showMantraPicker) {
    AlertDialog(
      onDismissRequest = { showMantraPicker = false },
      containerColor = DeepNightCard,
      titleContentColor = MoonGold,
      title = {
        Text(
          text = "Elige un mantra guía",
          fontWeight = FontWeight.Black,
          fontSize = 17.sp,
        )
      },
      text = {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(allMantras, key = { it.id }) { m ->
            val isCurrent = m.id == selectedMantra.id
            val hasV = mantraVoiceSet.contains(m.id)
            val hasM = mantraMusicSet.contains(m.id)
            Surface(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    onSelectMantra(m.id)
                    showMantraPicker = false
                  },
              shape = RoundedCornerShape(12.dp),
              color = if (isCurrent) SlateCardSurface else NightIndigoBg,
              border =
                BorderStroke(
                  if (isCurrent) 1.5.dp else 1.dp,
                  if (isCurrent) MoonGold else Color.White.copy(alpha = 0.14f),
                ),
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = m.title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrent) MoonGold else Color.White,
                    modifier = Modifier.weight(1f),
                  )
                  if (hasV) {
                    Text(text = "🎙️", fontSize = 12.sp)
                  }
                  if (hasM) {
                    Text(text = "🎵", fontSize = 12.sp)
                  }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "“${m.text}”",
                  fontSize = 11.5.sp,
                  fontStyle = FontStyle.Italic,
                  color = CreamText.copy(alpha = 0.88f),
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showMantraPicker = false }) {
          Text("Cerrar", color = MoonGoldWarm, fontWeight = FontWeight.Bold)
        }
      },
    )
  }

  if (showProUpgradeDialog) {
    AlertDialog(
      onDismissRequest = { showProUpgradeDialog = false },
      containerColor = DeepNightCard,
      titleContentColor = MoonGoldWarm,
      textContentColor = CreamText,
      title = {
        Text(text = "Función del Plan PRO", fontWeight = FontWeight.Black)
      },
      text = {
        Text(
          text =
            "Tu Plan Básico incluye los 7 Chakras, 174/285 Hz, luz sincronizada, tono puro/binaural/8D, mantras guía y música.\n\nPara grabar y escuchar tus mantras con tu propia voz, actualiza al Plan PRO."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showProUpgradeDialog = false
            onUpgradeToPro()
          },
          colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
        ) {
          Text("Subir a Plan PRO", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showProUpgradeDialog = false }) {
          Text("Ahora no", color = MoonGoldWarm)
        }
      },
    )
  }
}

@Composable
private fun ConfigSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = DeepNightCard,
    border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.28f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MoonGold,
      )
      content()
    }
  }
}

@Composable
private fun ConfigPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = CircleShape,
    color = if (selected) MoonGold else NightIndigoBg,
    border =
      BorderStroke(
        if (selected) 1.5.dp else 1.dp,
        if (selected) MoonGold else Color.White.copy(alpha = 0.20f),
      ),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = if (selected) NightIndigoBg else CreamText,
        maxLines = 1,
      )
    }
  }
}
