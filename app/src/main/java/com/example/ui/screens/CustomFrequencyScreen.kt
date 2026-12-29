package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundModeEngine
import com.example.model.BinauralPreset
import com.example.model.CustomFrequencyPreset
import com.example.model.OrbitSpeed
import com.example.model.QuickFrequencyTab
import com.example.model.QuickTabKind
import com.example.model.SolfeggioCatalog
import com.example.model.SoundMode
import com.example.model.formatHz
import com.example.ui.CustomGeneratorState
import com.example.ui.components.ChakraTopBar
import com.example.ui.components.TutaSectionCard
import com.example.ui.components.TutaSummaryRow
import com.example.ui.components.TutaWizardNavRow
import com.example.ui.components.TutaWizardStepBar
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
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomFrequencyScreen(
  state: CustomGeneratorState,
  canUseVoiceOption: Boolean,
  onCarrierSliderChange: (Float) -> Unit,
  onCarrierTextChange: (String) -> Unit,
  onQuickTabSelect: (QuickFrequencyTab) -> Unit,
  onSoundModeSelect: (SoundMode) -> Unit,
  onBeatHzSelect: (Double) -> Unit,
  onOrbitSpeedSelect: (OrbitSpeed) -> Unit,
  onDurationSelect: (Int) -> Unit,
  onLightSelect: (String) -> Unit,
  onVoiceToggle: (Boolean) -> Unit,
  onPreviewToggle: () -> Unit,
  onStartSession: () -> Unit,
  onSaveFavorite: (String) -> Unit,
  onApplyFavorite: (CustomFrequencyPreset) -> Unit,
  onDeleteFavorite: (String) -> Unit,
  onOpenSavedAiTreatment: (CustomFrequencyPreset) -> Unit = onApplyFavorite,
  onOpenRecordVoice: () -> Unit = {},
  onToggleVoicePreview: () -> Unit = {},
  canSendToPatient: Boolean = true,
  onSendToPatient: () -> Unit = {},
  onBack: () -> Unit,
) {
  var showSaveDialog by remember { mutableStateOf(false) }
  var favoriteNameInput by remember { mutableStateOf("") }
  var currentStep by remember { mutableIntStateOf(0) }

  val handleWizardBack: () -> Unit = {
    if (currentStep > 0) currentStep -= 1 else onBack()
  }

  BackHandler(onBack = handleWizardBack)

  val infiniteTransition = rememberInfiniteTransition(label = "custom_active_flash")
  val flashProgress by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "custom_active_flash_progress",
    )

  val specialWaveHz = state.activeSpecialWaveHz
  val isSpecialWaveSelected = specialWaveHz != null
  val shownHz = specialWaveHz ?: state.carrierHz
  val comfortGainPct = (SoundModeEngine.comfortGainForHz(state.carrierHz) * 100).toInt()
  val isOutOfRangeText =
    if (specialWaveHz != null && state.carrierText == formatHz(specialWaveHz)) {
      false
    } else {
      state.carrierText.toDoubleOrNull()?.let { it !in 80.0..1200.0 } ?: state.carrierText.isNotBlank()
    }
  val wizardSteps = remember { listOf("1. Configurar", "2. Resumen") }
  val selectedLight =
    remember(state.selectedLightKey) {
      SolfeggioCatalog.customLightColors.firstOrNull { it.key == state.selectedLightKey }
    }
  val soundSummaryLabel =
    when (state.soundMode) {
      SoundMode.PURE_TONE -> "Tono Puro · ${formatHz(state.carrierHz)} Hz"
      SoundMode.BINAURAL -> "Binaural ${formatHz(state.beatHz)} Hz (sobre ${formatHz(state.carrierHz)} Hz)"
      SoundMode.EIGHT_D -> "8D 360° · Órbita ${state.orbitSpeed.label}"
    }
  val voiceSummaryLabel =
    when {
      state.hasVoice && state.useRecordedVoice -> "Activada (grabada)"
      state.hasVoice && !state.useRecordedVoice -> "Desactivada (guardada)"
      state.useRecordedVoice -> "Activada (pendiente grabar)"
      else -> "Sin voz grabada"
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
        backLabel = if (currentStep == 0) "Atrás" else "Retornar",
        backTestTag = "btn_custom_top_back",
        onBack = handleWizardBack,
      )

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "Frecuencia Personalizada",
            fontSize = 19.sp,
            fontWeight = FontWeight.Black,
            color = MoonGold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Ajusta de 80 a 1200 Hz con sonoridad automática confortable",
            fontSize = 11.5.sp,
            color = CreamText.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )
        }

        TutaWizardStepBar(
          steps = wizardSteps,
          currentStep = currentStep,
          flashProgress = flashProgress,
          onStepClick = { step -> currentStep = step },
        )

        if (currentStep == 0) {

      // 1. Carrier Frequency Card
      GeneratorCard(
        title =
          if (isSpecialWaveSelected) "1. Frecuencia seleccionada (Onda cerebral)"
          else "1. Frecuencia base (80 – 1200 Hz)",
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = state.carrierText,
            onValueChange = onCarrierTextChange,
            modifier = Modifier.width(136.dp).testTag("input_custom_hz"),
            label = { Text("Hz") },
            singleLine = true,
            isError = isOutOfRangeText,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedTextColor = MoonGold,
                unfocusedTextColor = Color.White,
                focusedBorderColor = MoonGold,
                unfocusedBorderColor = MoonAmber.copy(alpha = 0.45f),
                focusedLabelColor = MoonGold,
                unfocusedLabelColor = MutedLavender,
              ),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${formatHz(shownHz)} Hz",
              fontSize = 22.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
            )
            Text(
              text =
                if (isSpecialWaveSelected) {
                  "Portadora audible: ${formatHz(state.carrierHz)} Hz · $comfortGainPct%"
                } else {
                  "Nivel suave automático: $comfortGainPct%"
                },
              fontSize = 11.5.sp,
              color = MutedLavender,
            )
          }
        }

        Slider(
          value =
            if (isSpecialWaveSelected) shownHz.toFloat().coerceIn(0f, 1200f)
            else state.carrierHz.toFloat().coerceIn(80f, 1200f),
          onValueChange = onCarrierSliderChange,
          valueRange = if (isSpecialWaveSelected) 0f..1200f else 80f..1200f,
          colors =
            SliderDefaults.colors(
              thumbColor = MoonGold,
              activeTrackColor = MoonGold,
              inactiveTrackColor = SlateCardSurface,
            ),
          modifier = Modifier.fillMaxWidth().testTag("slider_custom_hz"),
        )

        Text(
          text = "Accesos rápidos Solfeggio y chakras:",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = MutedLavender,
        )
        QuickFrequencyGrid(
          tabs = SolfeggioCatalog.solfeggioQuickTabs,
          state = state,
          flashProgress = flashProgress,
          onSelect = onQuickTabSelect,
        )

        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Ondas cerebrales (binaural) y afinación:",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = MutedLavender,
        )
        QuickFrequencyGrid(
          tabs = SolfeggioCatalog.specialQuickTabs,
          state = state,
          flashProgress = flashProgress,
          onSelect = onQuickTabSelect,
        )

        val activeWaveTab =
          SolfeggioCatalog.specialQuickTabs.firstOrNull {
            it.kind == QuickTabKind.BINAURAL_BEAT_HZ &&
              state.selectedQuickTabId == it.id &&
              state.soundMode == SoundMode.BINAURAL
          }
        if (activeWaveTab != null) {
          Text(
            text = "🎧 ${activeWaveTab.subtitle} ${activeWaveTab.hzLabel} activo sobre portadora ${formatHz(state.carrierHz)} Hz (usa audífonos).",
            fontSize = 10.5.sp,
            color = MoonGoldWarm,
            lineHeight = 14.sp,
          )
        }
      }

      // 2. Sound Mode Card
      GeneratorCard(title = "2. Tipo de sonido (Motor 3 modos)") {
        val brightGold = lerp(MoonGold, Color.White, 0.36f)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SoundMode.entries.forEach { mode ->
            val disabled = isSpecialWaveSelected && mode != SoundMode.BINAURAL
            val active = state.soundMode == mode && !disabled
            val cardColor =
              when {
                disabled -> DeepNightCard.copy(alpha = 0.55f)
                active -> lerp(SlateCardSurface, MoonAmber.copy(alpha = 0.28f), flashProgress)
                else -> NightIndigoBg
              }
            val cardBorderColor =
              when {
                disabled -> Color.White.copy(alpha = 0.07f)
                active -> lerp(MoonGold, Color.White, flashProgress)
                else -> Color.White.copy(alpha = 0.14f)
              }
            Surface(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .graphicsLayer { alpha = if (disabled) 0.42f else 1f }
                  .clip(RoundedCornerShape(14.dp))
                  .then(
                    if (!disabled) Modifier.clickable { onSoundModeSelect(mode) }
                    else Modifier
                  )
                  .testTag("mode_opt_${mode.key}"),
              shape = RoundedCornerShape(14.dp),
              color = cardColor,
              border =
                BorderStroke(
                  if (active) (1.5f + 1.0f * flashProgress).dp else 1.dp,
                  cardBorderColor,
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = mode.displayName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color =
                      when {
                        disabled -> MutedLavender.copy(alpha = 0.6f)
                        active -> MoonGold
                        else -> Color.White
                      },
                  )
                  Text(
                    text =
                      if (disabled) "No disponible en onda cerebral (usa Binaural)"
                      else mode.badgeText,
                    fontSize = 11.5.sp,
                    color =
                      when {
                        disabled -> MutedLavender.copy(alpha = 0.55f)
                        active -> CreamText
                        else -> MutedLavender
                      },
                  )
                }
                if (active) {
                  Surface(
                    shape = CircleShape,
                    color = lerp(MoonAmber, brightGold, flashProgress),
                  ) {
                    Text(
                      text = "Activo",
                      color = NightIndigoBg,
                      fontSize = 10.5.sp,
                      fontWeight = FontWeight.Black,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                } else if (disabled) {
                  Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.08f),
                  ) {
                    Text(
                      text = "Apagado",
                      color = MutedLavender.copy(alpha = 0.7f),
                      fontSize = 10.sp,
                      fontWeight = FontWeight.SemiBold,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
            }
          }
        }

        // Mode-specific controls
        when (state.soundMode) {
          SoundMode.BINAURAL -> {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Pulso binaural (${formatHz(state.beatHz)} Hz):",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGoldWarm,
            )
            val (fL, fR) = SoundModeEngine.binauralFrequencies(state.carrierHz, state.beatHz)
            Text(
              text = "Izq: ${"%.2f".format(fL)} Hz  |  Der: ${"%.2f".format(fR)} Hz",
              fontSize = 11.5.sp,
              color = MutedLavender,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              BinauralPreset.entries.forEach { preset ->
                val disabled = isSpecialWaveSelected && abs(preset.beatHz - (specialWaveHz ?: 0.0)) >= 0.05
                val selected = abs(state.beatHz - preset.beatHz) < 0.05 && !disabled
                SelectablePill(
                  label = preset.label,
                  selected = selected,
                  flashProgress = flashProgress,
                  enabled = !disabled,
                  onClick = { onBeatHzSelect(preset.beatHz) },
                  testTag = "chip_beat_${preset.name.lowercase()}",
                )
              }
            }
          }
          SoundMode.EIGHT_D -> {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Velocidad de órbita 360°:",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGoldWarm,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              OrbitSpeed.entries.forEach { speed ->
                SelectablePill(
                  label = speed.label,
                  selected = state.orbitSpeed == speed,
                  flashProgress = flashProgress,
                  onClick = { onOrbitSpeedSelect(speed) },
                  testTag = "chip_orbit_${speed.key}",
                )
              }
            }
          }
          SoundMode.PURE_TONE -> {
            Text(
              text = "Onda senoidal exacta en ambos oídos (${formatHz(state.carrierHz)} Hz). Ideal con o sin audífonos.",
              fontSize = 11.5.sp,
              color = MutedLavender,
            )
          }
        }
      }

      // 3. Duration & Light Color Card
      GeneratorCard(title = "3. Duración y color de luz en pantalla") {
        Text(
          text = "Duración de la sesión:",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = MutedLavender,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SolfeggioCatalog.durationOptionsMinutes.forEach { min ->
            SelectablePill(
              label = "$min min",
              selected = state.durationMinutes == min,
              flashProgress = flashProgress,
              onClick = { onDurationSelect(min) },
              testTag = "chip_dur_$min",
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Color de luz (incluye modo suave/oscuro):",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = MutedLavender,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SolfeggioCatalog.customLightColors.forEach { option ->
            val selected = state.selectedLightKey == option.key
            val lightBg =
              if (selected) lerp(SlateCardSurface, MoonAmber.copy(alpha = 0.25f), flashProgress)
              else NightIndigoBg
            val lightBorder =
              if (selected) lerp(MoonGold, Color.White, flashProgress)
              else Color.White.copy(alpha = 0.2f)
            Surface(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .clickable { onLightSelect(option.key) }
                  .testTag("chip_light_${option.key}"),
              shape = CircleShape,
              color = lightBg,
              shadowElevation = if (selected) (2f + 4f * flashProgress).dp else 0.dp,
              border =
                BorderStroke(
                  if (selected) (1.5f + 1.0f * flashProgress).dp else 1.dp,
                  lightBorder,
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(14.dp)
                      .clip(CircleShape)
                      .background(option.color)
                )
                Text(
                  text = option.name,
                  fontSize = 11.5.sp,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color = if (selected) Color.White else CreamText,
                )
              }
            }
          }
        }
      }

      // 4. Voice and Mantra Card
      GeneratorCard(title = "4. Acompañamiento con mi voz") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          val isVoiceActive = state.useRecordedVoice
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text =
                if (state.hasVoice) "🎙️ Reproducir mi voz grabada"
                else "🎙️ Acompañar con mi voz",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = if (isVoiceActive) Color.White else Color.White.copy(alpha = 0.42f),
            )
            Text(
              text =
                if (state.hasVoice) "Tu voz grabada lista con fade suave"
                else "Fade suave + silencio limpio al reproducir",
              fontSize = 11.sp,
              color = if (isVoiceActive) MutedLavender else MutedLavender.copy(alpha = 0.42f),
            )
          }
          Switch(
            checked = state.useRecordedVoice,
            onCheckedChange = onVoiceToggle,
            colors =
              SwitchDefaults.colors(
                checkedThumbColor = NightIndigoBg,
                checkedTrackColor = MoonGold,
              ),
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (state.hasVoice) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onOpenRecordVoice,
              modifier =
                Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(54.dp)
                  .testTag("btn_custom_regravar_voz"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.5.dp, SuccessEmerald),
              contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
                tint = SuccessEmerald,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "Regravar voz",
                color = Color(0xFFA7F3D0),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
            }

            Button(
              onClick = onToggleVoicePreview,
              modifier =
                Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(54.dp)
                  .testTag("btn_custom_escuchar_voz"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = if (state.isVoicePreviewing) RecordCoral else SuccessEmerald,
                  contentColor = Color.White,
                ),
              contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) {
              Icon(
                imageVector = if (state.isVoicePreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = if (state.isVoicePreviewing) "Detener" else "Escuchar voz",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
              )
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
                .testTag("btn_custom_record_voice"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, RecordCoral.copy(alpha = 0.85f)),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = null,
              tint = RecordCoral,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Grabar mi voz",
              color = Color(0xFFFFD5DC),
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      // Action Buttons: Preview 4s + Start Session + Save Favorite
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onPreviewToggle,
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("btn_preview_4s"),
          shape = RoundedCornerShape(14.dp),
          border =
            BorderStroke(
              1.5.dp,
              if (state.isPreviewing) RecordCoral else MoonGoldWarm,
            ),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        ) {
          Icon(
            imageVector = if (state.isPreviewing) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = if (state.isPreviewing) RecordCoral else MoonGoldWarm,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              if (state.isPreviewing) "Detener (${state.previewRemainingSec}s)"
              else "Probar sonido 4 seg",
            color = if (state.isPreviewing) RecordCoral else MoonGoldWarm,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }

        OutlinedButton(
          onClick = {
            favoriteNameInput =
              when (state.selectedQuickTabId) {
                "wave_schumann" -> "7.83 Hz · Schumann"
                "wave_gamma" -> "40 Hz · Gamma"
                else -> "${formatHz(shownHz)} Hz · ${state.soundMode.shortLabel}"
              }
            showSaveDialog = true
          },
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .testTag("btn_save_favorite"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.75f)),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.BookmarkAdd,
            contentDescription = "Guardar tratamiento personalizado",
            tint = MoonGold,
            modifier = Modifier.size(18.dp),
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

      TutaWizardNavRow(
        backLabel = "Retornar",
        nextLabel = "Siguiente",
        backTestTag = "btn_custom_retornar_step0",
        nextTestTag = "btn_custom_siguiente_resumen",
        onBack = onBack,
        onNext = { currentStep = 1 },
      )

      state.feedbackMessage?.let { msg ->
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = SuccessEmerald.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.6f)),
        ) {
          Text(
            text = msg,
            color = Color(0xFFA7F3D0),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }

      // 4. Local Saved Favorites (Custom + AI Treatments)
      GeneratorCard(title = "⭐ Mis tratamientos guardados") {
        if (state.favorites.isEmpty()) {
          Text(
            text = "Pulsa «Guardar» arriba para guardar esta frecuencia o usa «Guardar para repetir» en el Asistente IA. Aquí podrás repetirlos con 1 toque.",
            fontSize = 12.sp,
            color = MutedLavender,
            lineHeight = 17.sp,
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.favorites.forEach { preset ->
              val isAi = preset.isAiTreatment
              Surface(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      if (isAi) onOpenSavedAiTreatment(preset) else onApplyFavorite(preset)
                    }
                    .testTag("fav_preset_${preset.id}"),
                shape = RoundedCornerShape(12.dp),
                color = NightIndigoBg,
                border =
                  BorderStroke(
                    1.dp,
                    if (isAi) Color(0xFFA78BFA).copy(alpha = 0.55f)
                    else MoonAmber.copy(alpha = 0.35f),
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(text = preset.emoji, fontSize = 14.sp)
                      Text(
                        text = preset.name,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      Surface(
                        shape = CircleShape,
                        color =
                          if (isAi) Color(0xFF7C3AED).copy(alpha = 0.38f)
                          else Color(0xFF0D9488).copy(alpha = 0.38f),
                      ) {
                        Text(
                          text = if (isAi) "IA" else "Hz",
                          color = Color.White,
                          fontSize = 9.5.sp,
                          fontWeight = FontWeight.Black,
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                      }
                    }
                    Text(
                      text = "${formatHz(preset.carrierHz)} Hz · ${preset.soundMode.shortLabel} · ${preset.durationMinutes} min · ${preset.lightColorName}",
                      fontSize = 11.5.sp,
                      color = MutedLavender,
                    )
                    if (isAi && preset.mantra.isNotBlank()) {
                      Text(
                        text = "“${preset.mantra}”",
                        fontSize = 10.5.sp,
                        color = CreamText.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                  IconButton(
                    onClick = { onDeleteFavorite(preset.id) },
                    modifier = Modifier.testTag("btn_del_fav_${preset.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Eliminar favorito ${preset.name}",
                      tint = RecordCoral.copy(alpha = 0.9f),
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
      } else {
        // STEP 1: Clean summary of configured parameters + Iniciar sesión + Enviar QR + Retornar
        TutaSectionCard(title = "✨ Resumen de la sesión") {
          TutaSummaryRow(
            label = "Frecuencia",
            value =
              if (isSpecialWaveSelected) "${formatHz(shownHz)} Hz (portadora ${formatHz(state.carrierHz)} Hz)"
              else "${formatHz(shownHz)} Hz",
            valueColor = MoonGold,
          )
          TutaSummaryRow(label = "Modo de sonido", value = soundSummaryLabel)
          TutaSummaryRow(
            label = "Duración",
            value = "${state.durationMinutes} min",
            valueColor = Color(0xFF86EFAC),
          )
          TutaSummaryRow(
            label = "Color de luz",
            value = selectedLight?.name ?: state.selectedLightKey,
            dotColor = selectedLight?.color,
          )
          TutaSummaryRow(
            label = "Audífonos",
            value = if (state.soundMode.requiresHeadphones) "Recomendados" else "Opcionales",
          )
          TutaSummaryRow(label = "Mi voz", value = voiceSummaryLabel)
          TutaSummaryRow(label = "Nivel suave", value = "$comfortGainPct%")
        }

        Button(
          onClick = onStartSession,
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(54.dp)
              .testTag("btn_start_custom_session"),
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
            text = "Iniciar sesión (${state.durationMinutes} min)",
            fontSize = 15.5.sp,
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
              .testTag("btn_custom_enviar_paciente"),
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
              .testTag("btn_custom_retornar_resumen"),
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
            text = "Retornar a configurar",
            color = MoonGoldWarm,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      containerColor = DeepNightCard,
      titleContentColor = MoonGold,
      title = { Text("Guardar en favoritos", fontWeight = FontWeight.Black) },
      text = {
        OutlinedTextField(
          value = favoriteNameInput,
          onValueChange = { favoriteNameInput = it },
          label = { Text("Nombre del favorito") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_fav_name"),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedBorderColor = MoonGold,
              unfocusedBorderColor = MoonAmber.copy(alpha = 0.5f),
            ),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onSaveFavorite(favoriteNameInput)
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
}

@Composable
private fun GeneratorCard(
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
private fun SelectablePill(
  label: String,
  selected: Boolean,
  flashProgress: Float,
  enabled: Boolean = true,
  onClick: () -> Unit,
  testTag: String,
) {
  val brightGold = lerp(MoonGold, Color.White, 0.36f)
  val bgColor =
    when {
      !enabled -> DeepNightCard.copy(alpha = 0.50f)
      selected -> lerp(MoonAmber, brightGold, flashProgress)
      else -> NightIndigoBg
    }
  val borderColor =
    when {
      !enabled -> Color.White.copy(alpha = 0.08f)
      selected -> lerp(MoonGold, Color.White, flashProgress)
      else -> Color.White.copy(alpha = 0.20f)
    }
  val textColor =
    when {
      !enabled -> MutedLavender.copy(alpha = 0.45f)
      selected -> NightIndigoBg
      else -> CreamText
    }
  Surface(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .graphicsLayer { alpha = if (enabled) 1f else 0.40f }
        .clip(CircleShape)
        .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
        .testTag(testTag),
    shape = CircleShape,
    color = bgColor,
    shadowElevation = if (selected && enabled) (2f + 5f * flashProgress).dp else 0.dp,
    border =
      BorderStroke(
        if (selected && enabled) (1.5f + 0.75f * flashProgress).dp else 1.dp,
        borderColor,
      ),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = if (enabled) FontWeight.Bold else FontWeight.Medium,
        color = textColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun QuickFrequencyGrid(
  tabs: List<QuickFrequencyTab>,
  state: CustomGeneratorState,
  flashProgress: Float,
  onSelect: (QuickFrequencyTab) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    tabs.chunked(3).forEach { rowTabs ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rowTabs.forEach { tab ->
          val selected = state.selectedQuickTabId == tab.id
          QuickFrequencyTabChip(
            tab = tab,
            selected = selected,
            flashProgress = flashProgress,
            onClick = { onSelect(tab) },
            modifier = Modifier.weight(1f),
          )
        }
        repeat(3 - rowTabs.size) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun QuickFrequencyTabChip(
  tab: QuickFrequencyTab,
  selected: Boolean,
  flashProgress: Float,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val brightGold = lerp(MoonGold, Color.White, 0.36f)
  val bgColor =
    if (selected) lerp(MoonAmber, brightGold, flashProgress)
    else NightIndigoBg
  val borderColor =
    if (selected) lerp(tab.accentColor, Color.White, flashProgress)
    else tab.accentColor.copy(alpha = 0.42f)
  val borderWidth = if (selected) (1.5f + 1.0f * flashProgress).dp else 1.dp

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .heightIn(min = 50.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .testTag("chip_${tab.id}"),
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    shadowElevation = if (selected) (2f + 6f * flashProgress).dp else 0.dp,
    border = BorderStroke(borderWidth, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Box(
          modifier =
            Modifier
              .size(6.dp)
              .graphicsLayer {
                if (selected) {
                  val s = 0.9f + 0.4f * flashProgress
                  scaleX = s
                  scaleY = s
                  alpha = 0.65f + 0.35f * flashProgress
                }
              }
              .clip(CircleShape)
              .background(tab.accentColor)
              .then(
                if (selected) {
                  Modifier.border(
                    width = 0.75.dp,
                    color = NightIndigoBg.copy(alpha = 0.55f),
                    shape = CircleShape,
                  )
                } else {
                  Modifier
                }
              )
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = tab.hzLabel,
          fontSize = 12.sp,
          lineHeight = 14.sp,
          fontWeight = FontWeight.ExtraBold,
          color = if (selected) NightIndigoBg else Color.White,
          maxLines = 1,
          softWrap = false,
        )
      }
      Text(
        text = tab.subtitle,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) NightIndigoBg.copy(alpha = 0.88f) else MutedLavender,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}
