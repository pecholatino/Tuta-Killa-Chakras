package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.IntroVoiceUiState
import com.example.audio.SoundModeEngine
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.IntroVoiceKey
import com.example.model.MantraItem
import com.example.model.PlaybackMode
import com.example.model.Spatial8DSpeed
import com.example.ui.AudioKind
import com.example.ui.ChakraSessionConfig
import com.example.ui.ChakraSoundPreviewState
import com.example.ui.MantraStudioState
import com.example.ui.StudioPhase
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
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SuccessEmerald

/**
 * Unified 4-step guided wizard shared by "7 Chakras y Solfeggio" and "Mantras y Mi Voz":
 *   0 = Voz y audio (exact CustomFrequencyScreen voice card + Probar 4s + Iniciar) -> Retornar | Siguiente
 *   1 = Modo de sonido (Puro / Binaural / 8D + Probar 4s)                           -> Retornar | Siguiente
 *   2 = Tiempos (duración + repetición voz + voz guía)                              -> Retornar | Continuar
 *   3 = Resumen (parámetros elegidos + Iniciar sesión + Enviar QR)                  -> Retornar
 */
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
  studioState: MantraStudioState = MantraStudioState(),
  soundPreviewState: ChakraSoundPreviewState = ChakraSoundPreviewState(),
  onSelectAudioStyle: (ChakraAudioStyle) -> Unit,
  onSelectBinauralPreset: (BinauralWavePreset) -> Unit,
  onSelect8DSpeed: (Spatial8DSpeed) -> Unit,
  onSelectDuration: (Int) -> Unit,
  onSelectVoiceRepeat: (Int) -> Unit,
  onSelectMantra: (String) -> Unit,
  onToggleUseRecordedVoice: (Boolean) -> Unit = {},
  onToggleIntroVoice: (Boolean) -> Unit,
  onPreviewIntroVoice: (IntroVoiceKey) -> Unit,
  onOpenMantraStudio: (String) -> Unit,
  onStartRecording: () -> Unit = {},
  onStopAndSaveRecording: () -> Unit = {},
  onCancelRecording: () -> Unit = {},
  onImportAudio: (AudioKind, Uri) -> Unit = { _, _ -> },
  onDeleteAudio: (AudioKind) -> Unit = {},
  onPermissionResult: (granted: Boolean, permanentlyDenied: Boolean) -> Unit = { _, _ -> },
  onPermissionGrantedOnResume: () -> Unit = {},
  onToggleSoundPreview: () -> Unit = {},
  onToggleVoicePreview: () -> Unit,
  onToggleMusicPreview: () -> Unit,
  onUpgradeToPro: () -> Unit,
  onSendToPatient: () -> Unit = {},
  onStartSession: (PlaybackMode) -> Unit,
  onBack: () -> Unit,
) {
  var currentStep by remember { mutableIntStateOf(0) }
  var showMantraPicker by remember { mutableStateOf(false) }
  var showProUpgradeDialog by remember { mutableStateOf(false) }
  var deleteConfirmKind by remember { mutableStateOf<AudioKind?>(null) }
  var hasRequestedMicOnce by remember { mutableStateOf(false) }

  val flashProgress = rememberSelectionFlash("chakra_wizard_flash")
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current

  val isRecordingNow = studioState.phase == StudioPhase.RECORDING
  val freq = config.frequency
  val hasSelectedVoice = mantraVoiceSet.contains(selectedMantra.id) || studioState.hasExistingVoice
  val hasSelectedMusic = mantraMusicSet.contains(selectedMantra.id) || studioState.hasExistingMusic
  val comfortGainPct = (SoundModeEngine.comfortGainForHz(freq.hz.toDouble()) * 100).toInt()
  val introKey = IntroVoiceKey.forChakra(config.audioStyle, isVitalJourney = false)

  fun handleStepBack() {
    if (isRecordingNow) {
      onCancelRecording()
    } else if (currentStep > 0) {
      currentStep -= 1
    } else {
      onBack()
    }
  }

  BackHandler { handleStepBack() }

  val micPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
      if (isGranted) {
        onStartRecording()
      } else {
        val activity = context.findWizardActivity()
        val canAskAgain =
          activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(
              activity,
              Manifest.permission.RECORD_AUDIO,
            )
        onPermissionResult(false, hasRequestedMicOnce && !canAskAgain)
      }
    }

  val audioImportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onImportAudio(AudioKind.MUSIC, uri)
    }

  DisposableEffect(lifecycleOwner, studioState.phase) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME && studioState.phase == StudioPhase.PERMISSION_NEEDED) {
        val granted =
          ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) onPermissionGrantedOnResume()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  fun requestMicOrRecord() {
    if (!canUseVoice) {
      showProUpgradeDialog = true
      return
    }
    val granted =
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    if (granted) {
      onStartRecording()
    } else {
      hasRequestedMicOnce = true
      micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  fun launchBestPlaybackMode() {
    val mode =
      when {
        config.useRecordedVoice && hasSelectedVoice && canUseVoice -> PlaybackMode.VOICE
        hasSelectedMusic && !config.useRecordedVoice -> PlaybackMode.MUSIC
        else -> PlaybackMode.SCREEN_ONLY
      }
    onStartSession(mode)
  }

  val wizardSteps = remember { listOf("1. Voz", "2. Sonido", "3. Tiempo", "4. Listo") }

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
        onBack = ::handleStepBack,
      )

      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Compact centered header
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Row(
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
              text = "${freq.hz} Hz · ${freq.spanishName}",
              fontSize = 18.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
              textAlign = TextAlign.Center,
            )
          }
          Text(
            text = "${selectedMantra.title} · Nivel suave $comfortGainPct%",
            fontSize = 11.5.sp,
            color = CreamText.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Sleek flashing wizard step bar
        TutaWizardStepBar(
          steps = wizardSteps,
          currentStep = currentStep,
          flashProgress = flashProgress,
          onStepClick = { if (!isRecordingNow) currentStep = it },
        )

        when (currentStep) {
          // ── STEP 1: VOZ Y AUDIO (exact CustomFrequencyScreen voice card + Probar 4s + Iniciar) ──
          0 -> {
            // Compact mantra preview chip with optional switcher
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              color = DeepNightCard,
              border = BorderStroke(1.dp, freq.color.copy(alpha = 0.42f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "MANTRA ACTIVO · ${selectedMantra.bijaOrTag}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedLavender,
                  )
                  Text(
                    text = "“${selectedMantra.text}”",
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = MoonGold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                OutlinedButton(
                  onClick = { showMantraPicker = true },
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .testTag("btn_cambiar_mantra"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.55f)),
                  contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = "Cambiar mantra",
                    tint = MoonGold,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }

            // EXACT format copied from CustomFrequencyScreen section 6
            TutaSectionCard(title = "1. Acompañamiento con mi voz") {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                val isVoiceActive = config.useRecordedVoice
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                  Text(
                    text =
                      if (hasSelectedVoice) "Reproducir mi voz grabada"
                      else "Acompañar con mi voz",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isVoiceActive) Color.White else Color.White.copy(alpha = 0.45f),
                  )
                  Text(
                    text =
                      if (hasSelectedVoice) "Tu voz grabada lista con fade suave"
                      else "Fade suave + silencio limpio al reproducir",
                    fontSize = 11.sp,
                    color = if (isVoiceActive) MutedLavender else MutedLavender.copy(alpha = 0.45f),
                  )
                }
                Switch(
                  checked = config.useRecordedVoice,
                  onCheckedChange = onToggleUseRecordedVoice,
                  modifier = Modifier.testTag("switch_chakra_use_voice"),
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = NightIndigoBg,
                      checkedTrackColor = MoonGold,
                    ),
                )
              }

              if (!canUseVoice) {
                OutlinedButton(
                  onClick = { showProUpgradeDialog = true },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .testTag("btn_chakra_cfg_grabar"),
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.2.dp, MoonAmber.copy(alpha = 0.65f)),
                ) {
                  Icon(Icons.Rounded.Lock, contentDescription = null, tint = MoonGoldWarm, modifier = Modifier.size(17.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Grabar mi voz (Plan PRO)", color = MoonGoldWarm, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
              } else if (studioState.phase == StudioPhase.PERMISSION_NEEDED) {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  color = NightIndigoBg,
                  border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.45f)),
                ) {
                  Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text =
                        if (studioState.isPermissionPermanentlyDenied) "Micrófono bloqueado en Ajustes"
                        else "Permiso de micrófono necesario para grabar",
                      fontSize = 12.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = MoonGold,
                      textAlign = TextAlign.Center,
                    )
                    if (studioState.isPermissionPermanentlyDenied) {
                      OutlinedButton(
                        onClick = {
                          context.startActivity(
                            Intent(
                              Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                              Uri.fromParts("package", context.packageName, null),
                            )
                          )
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MoonGoldWarm),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                      ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = MoonGoldWarm, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir Ajustes", color = MoonGoldWarm, fontWeight = FontWeight.Bold)
                      }
                    } else {
                      OutlinedButton(
                        onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.3.dp, RecordCoral),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                      ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = RecordCoral, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Permitir micrófono", color = Color(0xFFFFD5DC), fontWeight = FontWeight.Bold)
                      }
                    }
                  }
                }
              } else if (isRecordingNow) {
                InlineWaveformStrip(amplitudes = studioState.amplitudes)
                val totalSecs = (studioState.elapsedMs / 1000L).toInt()
                Text(
                  text = "${(totalSecs / 60).toString().padStart(2, '0')}:${(totalSecs % 60).toString().padStart(2, '0')} · Recitando...",
                  modifier = Modifier.fillMaxWidth(),
                  textAlign = TextAlign.Center,
                  style =
                    TextStyle(
                      fontSize = 16.sp,
                      fontWeight = FontWeight.Black,
                      fontFeatureSettings = "tnum",
                      color = Color.White,
                    ),
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = onCancelRecording,
                    modifier = Modifier.weight(0.8f).minimumInteractiveComponentSize().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.5f)),
                  ) {
                    Text("Cancelar", color = MutedLavender, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                  Button(
                    onClick = onStopAndSaveRecording,
                    modifier =
                      Modifier
                        .weight(1.3f)
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("btn_chakra_detener_grabar"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
                  ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Guardar voz", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                  }
                }
              } else if (hasSelectedVoice) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = { requestMicOrRecord() },
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .testTag("btn_chakra_regravar_voz"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, SuccessEmerald),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                  ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Regrabar voz", color = Color(0xFFA7F3D0), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                  }

                  Button(
                    onClick = onToggleVoicePreview,
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .testTag("btn_chakra_oir_voz"),
                    shape = RoundedCornerShape(14.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = if (isPlayingVoicePreview) RecordCoral else SuccessEmerald,
                        contentColor = Color.White,
                      ),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                  ) {
                    Icon(
                      imageVector = if (isPlayingVoicePreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                      text = if (isPlayingVoicePreview) "Detener" else "Escuchar voz",
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                    )
                  }

                  OutlinedButton(
                    onClick = { deleteConfirmKind = AudioKind.VOICE },
                    modifier = Modifier.minimumInteractiveComponentSize().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                  ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Borrar voz", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                  }
                }

                if (isPlayingVoicePreview) {
                  LinearProgressIndicator(
                    progress = { previewProgress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    color = MoonGold,
                    trackColor = Color.White.copy(alpha = 0.14f),
                  )
                }
              } else {
                OutlinedButton(
                  onClick = { requestMicOrRecord() },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .testTag("btn_chakra_cfg_grabar"),
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.5.dp, RecordCoral.copy(alpha = 0.85f)),
                ) {
                  Icon(Icons.Rounded.Mic, contentDescription = null, tint = RecordCoral, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Grabar mi voz", color = Color(0xFFFFD5DC), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
              }

              studioState.errorMessage?.let { err ->
                Text(
                  text = err,
                  color = Color(0xFFFFB4AB),
                  fontSize = 11.5.sp,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth(),
                )
              }

              if (!isRecordingNow) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  OutlinedButton(
                    onClick = { audioImportLauncher.launch(arrayOf("audio/*")) },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                  ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MoonGoldWarm, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                      text = if (hasSelectedMusic) "Cambiar MP3" else "Subir audio MP3",
                      color = MoonGoldWarm,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                    )
                  }

                  if (hasSelectedMusic) {
                    OutlinedButton(
                      onClick = onToggleMusicPreview,
                      modifier =
                        Modifier
                          .minimumInteractiveComponentSize()
                          .height(48.dp)
                          .testTag("btn_chakra_oir_musica"),
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, if (isPlayingMusicPreview) RecordCoral else SuccessEmerald),
                      contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                      Icon(
                        imageVector = if (isPlayingMusicPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isPlayingMusicPreview) RecordCoral else Color(0xFF6EE7B7),
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(3.dp))
                      Text(
                        text = if (isPlayingMusicPreview) "Parar" else "Oír",
                        color = if (isPlayingMusicPreview) RecordCoral else Color(0xFFA7F3D0),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }
            }

            // Probar sonido 4 seg (copied straight from CustomFrequencyScreen)
            OutlinedButton(
              onClick = onToggleSoundPreview,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("btn_chakra_preview_4s"),
              shape = RoundedCornerShape(14.dp),
              border =
                BorderStroke(
                  1.5.dp,
                  if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm,
                ),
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

            // Iniciar sesión XX min (copied straight from CustomFrequencyScreen)
            Button(
              onClick = ::launchBestPlaybackMode,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(52.dp)
                  .testTag("btn_chakra_iniciar_pantalla"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd, contentColor = Color.White),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Iniciar sesión (${config.durationMinutes} min)",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Black,
              )
            }

            TutaWizardNavRow(
              onBack = ::handleStepBack,
              onNext = {
                if (isRecordingNow) onCancelRecording()
                currentStep = 1
              },
              nextLabel = "Siguiente",
            )
          }

          // ── STEP 2: MODO DE SONIDO ──
          1 -> {
            TutaSectionCard(title = "2. Tipo de sonido (Motor 3 modos)") {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChakraAudioStyle.entries.forEach { style ->
                  TutaSelectableRowCard(
                    title = style.title,
                    subtitle = style.subtitle,
                    selected = config.audioStyle == style,
                    flashProgress = flashProgress,
                    onClick = { onSelectAudioStyle(style) },
                    testTag = "opt_audio_${style.name.lowercase()}",
                  )
                }
              }

              when (config.audioStyle) {
                ChakraAudioStyle.SOLFEGGIO_BINAURAL -> {
                  val (fL, fR) =
                    SoundModeEngine.binauralFrequencies(freq.hz.toDouble(), config.binauralPreset.beatHz)
                  Text(
                    text = "Izq: ${"%.2f".format(fL)} Hz  |  Der: ${"%.2f".format(fR)} Hz (usa audífonos)",
                    fontSize = 11.sp,
                    color = MutedLavender,
                  )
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
                        testTag = "opt_binaural_${preset.name.lowercase()}",
                      )
                    }
                  }
                }
                ChakraAudioStyle.SOLFEGGIO_8D -> {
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
                      TutaOptionPill(
                        label = speed.label,
                        selected = config.spatial8DSpeed == speed,
                        flashProgress = flashProgress,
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

            OutlinedButton(
              onClick = onToggleSoundPreview,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("btn_chakra_preview_4s_step2"),
              shape = RoundedCornerShape(14.dp),
              border =
                BorderStroke(
                  1.5.dp,
                  if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm,
                ),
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
              onBack = { currentStep = 0 },
              onNext = { currentStep = 2 },
              nextLabel = "Siguiente",
            )
          }

          // ── STEP 3: TIEMPOS ──
          2 -> {
            TutaSectionCard(title = "3. Duración y tiempos") {
              Text(
                text = "Duración total de la sesión:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MutedLavender,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                listOf(5, 10, 15, 20, 30).forEach { mins ->
                  TutaOptionPill(
                    label = "$mins min",
                    selected = config.durationMinutes == mins,
                    flashProgress = flashProgress,
                    onClick = { onSelectDuration(mins) },
                    testTag = "opt_dur_$mins",
                  )
                }
              }

              if (canUseVoice && hasSelectedVoice) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Text(
                  text = "Repetir mi voz cada:",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = MutedLavender,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  listOf(20, 30, 45).forEach { sec ->
                    TutaOptionPill(
                      label = "${sec}s",
                      selected = config.voiceRepeatSeconds == sec,
                      flashProgress = flashProgress,
                      onClick = { onSelectVoiceRepeat(sec) },
                      testTag = "opt_voice_repeat_$sec",
                    )
                  }
                }
              }

              HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                  Text(
                    text = "Voz guía al iniciar y cerrar",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (introVoiceEnabled) Color.White else Color.White.copy(alpha = 0.5f),
                  )
                  Text(
                    text =
                      when (introVoiceState) {
                        is IntroVoiceUiState.Preparing -> "Preparando voz..."
                        is IntroVoiceUiState.Speaking -> introVoiceState.detail
                        is IntroVoiceUiState.Error -> introVoiceState.message
                        IntroVoiceUiState.Idle -> introKey.soundDescriptor
                      },
                    fontSize = 11.sp,
                    color = MutedLavender,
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
            }

            TutaWizardNavRow(
              onBack = { currentStep = 1 },
              onNext = { currentStep = 3 },
              nextLabel = "Continuar",
            )
          }

          // ── STEP 4: RESUMEN + INICIAR + QR ──
          3 -> {
            TutaSectionCard(title = "4. Parámetros elegidos") {
              TutaSummaryRow(
                label = "Frecuencia y luz",
                value = "${freq.hz} Hz · ${freq.sanskritName}",
                dotColor = freq.color,
              )
              TutaSummaryRow(
                label = "Mantra activo",
                value = selectedMantra.title,
                valueColor = MoonGold,
              )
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
                label = "Duración total",
                value = "${config.durationMinutes} min",
                valueColor = MoonGold,
              )
              TutaSummaryRow(
                label = "Voz / Audio",
                value =
                  when {
                    config.useRecordedVoice && hasSelectedVoice && canUseVoice ->
                      "Mi voz cada ${config.voiceRepeatSeconds}s"
                    hasSelectedMusic -> "Audio / MP3 cargado"
                    else -> "Solo luz y frecuencia"
                  },
                valueColor =
                  if (config.useRecordedVoice && hasSelectedVoice) Color(0xFFA7F3D0)
                  else CreamText,
              )
              TutaSummaryRow(
                label = "Voz guía",
                value = if (introVoiceEnabled) "Activada" else "Desactivada",
              )
            }

            // Primary Launch Button
            Button(
              onClick = ::launchBestPlaybackMode,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(54.dp)
                  .testTag("btn_chakra_resumen_iniciar"),
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd, contentColor = Color.White),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Iniciar sesión (${config.durationMinutes} min)",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Black,
              )
            }

            // Directly below: Send daily plan to consultant QR
            OutlinedButton(
              onClick = onSendToPatient,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("btn_chakra_enviar_paciente"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.7f)),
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

            OutlinedButton(
              onClick = { currentStep = 2 },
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

  if (showMantraPicker) {
    AlertDialog(
      onDismissRequest = { showMantraPicker = false },
      containerColor = DeepNightCard,
      titleContentColor = MoonGold,
      title = { Text("Elige un mantra guía", fontWeight = FontWeight.Black, fontSize = 17.sp) },
      text = {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(allMantras, key = { it.id }) { m ->
            val isCurrent = m.id == selectedMantra.id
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
              border = BorderStroke(if (isCurrent) 1.5.dp else 1.dp, if (isCurrent) MoonGold else Color.White.copy(alpha = 0.14f)),
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text(
                  text = m.title,
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isCurrent) MoonGold else Color.White,
                )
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

  deleteConfirmKind?.let { kind ->
    AlertDialog(
      onDismissRequest = { deleteConfirmKind = null },
      containerColor = DeepNightCard,
      titleContentColor = Color.White,
      textContentColor = CreamText,
      title = { Text("¿Borrar tu voz grabada?", fontWeight = FontWeight.Bold) },
      text = { Text("Podrás grabar o subir otro audio cuando quieras.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteAudio(kind)
            deleteConfirmKind = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = RecordCoral),
        ) {
          Text("Sí, borrar", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteConfirmKind = null }) {
          Text("Cancelar", color = MoonGoldWarm)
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
      title = { Text("Función del Plan PRO", fontWeight = FontWeight.Black) },
      text = {
        Text(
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
private fun InlineWaveformStrip(amplitudes: List<Float>) {
  Surface(
    modifier = Modifier.fillMaxWidth().height(54.dp),
    shape = RoundedCornerShape(12.dp),
    color = NightIndigoBg,
    border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.55f)),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)) {
      val bars = amplitudes.ifEmpty { List(24) { 0.1f } }
      val gap = 4.dp.toPx()
      val barWidth = ((size.width - gap * (bars.size - 1)) / bars.size).coerceAtLeast(3f)
      bars.forEachIndexed { idx, amp ->
        val h = (amp.coerceIn(0.08f, 1f) * size.height)
        val x = idx * (barWidth + gap)
        val y = (size.height - h) / 2f
        drawRoundRect(
          color = RecordCoral,
          topLeft = Offset(x, y),
          size = Size(barWidth, h),
          cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
        )
      }
    }
  }
}

private tailrec fun Context.findWizardActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findWizardActivity()
    else -> null
  }
