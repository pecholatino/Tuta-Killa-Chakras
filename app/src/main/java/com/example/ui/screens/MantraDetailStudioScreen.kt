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
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.SoundModeEngine
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.ChakraCatalog
import com.example.model.ChakraFrequency
import com.example.model.MantraItem
import com.example.model.Spatial8DSpeed
import com.example.ui.AudioKind
import com.example.ui.ChakraSoundPreviewState
import com.example.ui.MantraPreviewPlaybackState
import com.example.ui.MantraStudioState
import com.example.ui.StudioPhase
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MantraDetailStudioScreen(
  mantra: MantraItem,
  studioState: MantraStudioState,
  previewState: MantraPreviewPlaybackState,
  soundPreviewState: ChakraSoundPreviewState = ChakraSoundPreviewState(),
  audioStyle: ChakraAudioStyle = ChakraAudioStyle.PURE_SOLFEGGIO,
  binauralPreset: BinauralWavePreset = BinauralWavePreset.THETA,
  spatial8DSpeed: Spatial8DSpeed = Spatial8DSpeed.MEDIUM,
  canUseVoice: Boolean,
  onSelectAudioStyle: (ChakraAudioStyle) -> Unit = {},
  onSelectBinauralPreset: (BinauralWavePreset) -> Unit = {},
  onSelect8DSpeed: (Spatial8DSpeed) -> Unit = {},
  onToggleSoundPreview: (ChakraFrequency) -> Unit = {},
  onStartRecording: () -> Unit,
  onStopAndSaveRecording: () -> Unit,
  onCancelRecording: () -> Unit,
  onToggleVoicePreview: () -> Unit,
  onToggleMusicPreview: () -> Unit,
  onImportAudio: (AudioKind, Uri) -> Unit,
  onDeleteAudio: (AudioKind) -> Unit,
  onPermissionResult: (granted: Boolean, permanentlyDenied: Boolean) -> Unit,
  onPermissionGrantedOnResume: () -> Unit,
  onUseMantraInSession: () -> Unit,
  onUpgradeToPro: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var hasRequestedOnce by remember { mutableStateOf(false) }
  var deleteConfirmKind by remember { mutableStateOf<AudioKind?>(null) }

  val linkedFreq =
    remember(mantra.linkedFrequencyId) {
      mantra.linkedFrequencyId?.let { ChakraCatalog.findById(it) }
        ?: ChakraCatalog.findById("chakra_528")
    }
  val comfortGainPct = (SoundModeEngine.comfortGainForHz(linkedFreq.hz.toDouble()) * 100).toInt()

  val infiniteTransition = rememberInfiniteTransition(label = "mantra_studio_flash")
  val flashProgress by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "mantra_studio_flash_progress",
    )

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
      if (isGranted) {
        onStartRecording()
      } else {
        val activity = context.findHostActivity()
        val canAskAgain =
          activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(
              activity,
              Manifest.permission.RECORD_AUDIO,
            )
        onPermissionResult(false, hasRequestedOnce && !canAskAgain)
      }
    }

  val voicePickerLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onImportAudio(AudioKind.VOICE, uri)
    }

  val musicPickerLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri ->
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

  fun requestMicOrStart() {
    val granted =
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    if (granted) {
      onStartRecording()
    } else {
      hasRequestedOnce = true
      permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  val isPlayingMusic =
    previewState.playingMantraId == mantra.id && previewState.playingKind == AudioKind.MUSIC
  val isRecordingNow = studioState.phase == StudioPhase.RECORDING

  Scaffold(
    containerColor = NightIndigoBg,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      if (isRecordingNow) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = DeepNightCard,
          shadowElevation = 10.dp,
          border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.28f)),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Button(
                onClick = onStopAndSaveRecording,
                modifier =
                  Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("btn_mantra_guardar_barra"),
                shape = RoundedCornerShape(14.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = HealingGreenDarkEnd,
                    contentColor = Color.White,
                  ),
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("GUARDAR GRABACIÓN", fontSize = 13.5.sp, fontWeight = FontWeight.Black)
              }

              OutlinedButton(
                onClick = onCancelRecording,
                modifier = Modifier.height(50.dp).testTag("btn_mantra_cancelar_barra"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.5f)),
              ) {
                Text("Cancelar", color = MutedLavender, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 520.dp)
            .fillMaxSize(),
      ) {
        ChakraTopBar(
          backLabel = "Atrás",
          backTestTag = "btn_mantra_studio_volver",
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
          // Header mirroring CustomFrequencyScreen
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = mantra.title,
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "${mantra.bijaOrTag} · ${linkedFreq.hz} Hz · ${linkedFreq.spanishName}",
              fontSize = 12.sp,
              color = CreamText.copy(alpha = 0.85f),
              textAlign = TextAlign.Center,
            )
          }

          // 1. Mantra Guide & Linked Frequency Card
          MantraStudioCard(title = "1. Mantra y frecuencia vinculada") {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = CircleShape,
                color = linkedFreq.color.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, linkedFreq.color.copy(alpha = 0.7f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(linkedFreq.color)
                  )
                  Text(
                    text = "${linkedFreq.hz} Hz · ${linkedFreq.sanskritName}",
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }

              Surface(
                modifier = Modifier.testTag("badge_mantra_voz_estado"),
                shape = CircleShape,
                color =
                  when {
                    isRecordingNow -> RecordCoral.copy(alpha = 0.25f)
                    studioState.hasExistingVoice -> SuccessEmerald.copy(alpha = 0.22f)
                    else -> NightIndigoBg
                  },
                border =
                  BorderStroke(
                    1.dp,
                    when {
                      isRecordingNow -> RecordCoral
                      studioState.hasExistingVoice -> SuccessEmerald
                      else -> Color.White.copy(alpha = 0.18f)
                    },
                  ),
              ) {
                Text(
                  text =
                    when {
                      isRecordingNow -> "● Grabando"
                      studioState.hasExistingVoice -> "✅ Voz lista"
                      studioState.hasExistingMusic -> "🎵 Audio listo"
                      else -> "Sin audio"
                    },
                  color =
                    when {
                      isRecordingNow -> Color(0xFFFFD5DC)
                      studioState.hasExistingVoice -> Color(0xFFA7F3D0)
                      studioState.hasExistingMusic -> MoonGold
                      else -> MutedLavender
                    },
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
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.42f)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(
                  text = "Recita con calma, lento y profundo:",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = MutedLavender,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = "“${mantra.text}”",
                  fontSize = 17.sp,
                  lineHeight = 23.sp,
                  fontWeight = FontWeight.ExtraBold,
                  fontStyle = FontStyle.Italic,
                  color = MoonGold,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = mantra.meaning,
                  fontSize = 12.sp,
                  color = CreamText.copy(alpha = 0.85f),
                  textAlign = TextAlign.Center,
                )
              }
            }

            Text(
              text = "Sonoridad confortable automática: $comfortGainPct% · ${linkedFreq.purpose}",
              fontSize = 11.sp,
              color = MutedLavender,
              lineHeight = 15.sp,
            )
          }

          // 2. Voice Recording & Preview Card (mirrors CustomFrequencyScreen voice section)
          MantraStudioCard(title = "2. Acompañamiento con mi voz") {
            if (!canUseVoice) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NightIndigoBg,
                border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.42f)),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "👑 Grabar tu propia voz es parte del Plan PRO",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MoonGold,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = "Puedes leer este mantra en pantalla o subir tu audio/música en la sección 3.",
                    fontSize = 11.5.sp,
                    color = CreamText.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                  )
                  Button(
                    onClick = onUpgradeToPro,
                    colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp).testTag("btn_mantra_ver_pro"),
                  ) {
                    Text("Ver Plan PRO", color = Color.White, fontWeight = FontWeight.Bold)
                  }
                }
              }
            } else if (studioState.phase == StudioPhase.PERMISSION_NEEDED) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NightIndigoBg,
                border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.45f)),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text =
                      if (studioState.isPermissionPermanentlyDenied) "Micrófono bloqueado en ajustes"
                      else "Necesitamos permiso de micrófono",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MoonGold,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = "Tu voz se guarda únicamente en este dispositivo para tus sesiones de mantras.",
                    fontSize = 12.sp,
                    color = CreamText.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                  )
                  if (studioState.isPermissionPermanentlyDenied) {
                    Button(
                      onClick = {
                        val intent =
                          Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                          )
                        context.startActivity(intent)
                      },
                      modifier = Modifier.fillMaxWidth().height(48.dp),
                      shape = RoundedCornerShape(14.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = MoonGoldWarm),
                    ) {
                      Icon(Icons.Rounded.Settings, contentDescription = null, tint = DeepNightCard)
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Abrir Ajustes", color = DeepNightCard, fontWeight = FontWeight.Black)
                    }
                  } else {
                    Button(
                      onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                      modifier = Modifier.fillMaxWidth().height(48.dp),
                      shape = RoundedCornerShape(14.dp),
                      colors = ButtonDefaults.buttonColors(containerColor = RecordCoral),
                    ) {
                      Icon(Icons.Rounded.Mic, contentDescription = null, tint = Color.White)
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Permitir micrófono", color = Color.White, fontWeight = FontWeight.Black)
                    }
                  }
                }
              }
            } else {
              Text(
                text =
                  if (studioState.hasExistingVoice) "Tu voz grabada lista con fade suave y nivel automático"
                  else "Graba tu mantra con fade suave y limpieza automática de silencio",
                fontSize = 11.5.sp,
                color = MutedLavender,
              )

              MantraWaveformView(
                amplitudes = studioState.amplitudes,
                isRecording = isRecordingNow,
                isSaved = studioState.hasExistingVoice,
                isPlayingPreview = studioState.isPlayingPreview,
                previewProgress = studioState.previewProgress,
              )

              if (isRecordingNow || studioState.elapsedMs > 0L) {
                val totalSecs = (studioState.elapsedMs / 1000L).toInt()
                val timerText =
                  "${(totalSecs / 60).toString().padStart(2, '0')}:${(totalSecs % 60).toString().padStart(2, '0')}"
                Text(
                  text = timerText,
                  modifier = Modifier.fillMaxWidth(),
                  textAlign = TextAlign.Center,
                  style =
                    TextStyle(
                      fontSize = 24.sp,
                      fontWeight = FontWeight.Black,
                      fontFeatureSettings = "tnum",
                      color = if (isRecordingNow) Color.White else MoonGoldWarm,
                    ),
                )
              }

              studioState.errorMessage?.let { err ->
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  color = RecordCoral.copy(alpha = 0.16f),
                  border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.5f)),
                ) {
                  Text(
                    text = err,
                    color = Color(0xFFFFD5DC),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp),
                  )
                }
              }

              studioState.statusMessage?.let { msg ->
                if (studioState.errorMessage == null) {
                  Text(
                    text = msg,
                    color = if (studioState.hasExistingVoice) Color(0xFFA7F3D0) else MutedLavender,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }

              if (isRecordingNow) {
                Button(
                  onClick = onStopAndSaveRecording,
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(50.dp)
                      .testTag("btn_mantra_detener"),
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = HealingGreenDarkEnd,
                      contentColor = Color.White,
                    ),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Detener y guardar voz", fontSize = 14.sp, fontWeight = FontWeight.Black)
                }
              } else if (studioState.hasExistingVoice) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  OutlinedButton(
                    onClick = { requestMicOrStart() },
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .testTag("btn_mantra_grabar"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, SuccessEmerald),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Refresh,
                      contentDescription = null,
                      tint = SuccessEmerald,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Regrabar voz",
                      color = Color(0xFFA7F3D0),
                      fontSize = 12.sp,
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
                        .height(50.dp)
                        .testTag("btn_mantra_escuchar_voz"),
                    shape = RoundedCornerShape(14.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = if (studioState.isPlayingPreview) RecordCoral else SuccessEmerald,
                        contentColor = Color.White,
                      ),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                  ) {
                    Icon(
                      imageVector = if (studioState.isPlayingPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                      contentDescription = null,
                      modifier = Modifier.size(17.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = if (studioState.isPlayingPreview) "Detener" else "Escuchar voz",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                    )
                  }

                  OutlinedButton(
                    onClick = { deleteConfirmKind = AudioKind.VOICE },
                    modifier =
                      Modifier
                        .minimumInteractiveComponentSize()
                        .height(50.dp)
                        .testTag("btn_mantra_borrar_voz"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.65f)),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Borrar voz",
                      tint = Color(0xFFFCA5A5),
                      modifier = Modifier.size(19.dp),
                    )
                  }
                }

                if (studioState.isPlayingPreview) {
                  LinearProgressIndicator(
                    progress = { studioState.previewProgress },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                    color = MoonGold,
                    trackColor = Color.White.copy(alpha = 0.15f),
                  )
                }
              } else {
                OutlinedButton(
                  onClick = { requestMicOrStart() },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .testTag("btn_mantra_grabar"),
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

              if (!isRecordingNow) {
                TextButton(
                  onClick = { voicePickerLauncher.launch(arrayOf("audio/*")) },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .testTag("btn_mantra_subir_voz"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = MoonGoldWarm,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "O subir grabación de voz existente",
                    color = MoonGoldWarm,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }

          // 3. Audio / Music Card (dark unified style matching CustomFrequencyScreen)
          MantraStudioCard(title = "3. Audio o música del mantra (opcional)") {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "MP3 / M4A de mantras cantados, cuencos o música suave",
                fontSize = 11.5.sp,
                color = MutedLavender,
                modifier = Modifier.weight(1f),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                shape = CircleShape,
                color = if (studioState.hasExistingMusic) SuccessEmerald.copy(alpha = 0.24f) else NightIndigoBg,
                border =
                  BorderStroke(
                    1.dp,
                    if (studioState.hasExistingMusic) SuccessEmerald else Color.White.copy(alpha = 0.16f),
                  ),
              ) {
                Text(
                  text = if (studioState.hasExistingMusic) "✅ Cargado" else "Opcional",
                  color = if (studioState.hasExistingMusic) Color(0xFFA7F3D0) else MutedLavender,
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedButton(
                onClick = { musicPickerLauncher.launch(arrayOf("audio/*")) },
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("btn_mantra_subir_musica"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, MoonGoldWarm.copy(alpha = 0.72f)),
                contentPadding = PaddingValues(horizontal = 8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.FolderOpen,
                  contentDescription = null,
                  tint = MoonGoldWarm,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = if (studioState.hasExistingMusic) "Cambiar audio" else "Subir audio/música",
                  color = MoonGoldWarm,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }

              if (studioState.hasExistingMusic) {
                Button(
                  onClick = onToggleMusicPreview,
                  modifier =
                    Modifier
                      .weight(0.85f)
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .testTag("btn_mantra_escuchar_musica"),
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = if (isPlayingMusic) RecordCoral else SuccessEmerald,
                      contentColor = Color.White,
                    ),
                  contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                  Icon(
                    imageVector = if (isPlayingMusic) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = if (isPlayingMusic) "Parar" else "Oír",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                }

                OutlinedButton(
                  onClick = { deleteConfirmKind = AudioKind.MUSIC },
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .height(48.dp)
                      .testTag("btn_mantra_borrar_musica"),
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.65f)),
                  contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Borrar música",
                    tint = Color(0xFFFCA5A5),
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
            }

            if (isPlayingMusic) {
              LinearProgressIndicator(
                progress = { previewState.progress },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = MoonGold,
                trackColor = Color.White.copy(alpha = 0.15f),
              )
            }
          }

          // 4. Sound Mode Card (matching CustomFrequencyScreen section 2)
          MantraStudioCard(title = "4. Modo de sonido para probar y usar (${linkedFreq.hz} Hz)") {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              ChakraAudioStyle.entries.forEach { style ->
                val selected = audioStyle == style
                val label =
                  when (style) {
                    ChakraAudioStyle.PURE_SOLFEGGIO -> "Puro"
                    ChakraAudioStyle.SOLFEGGIO_BINAURAL -> "Binaural"
                    ChakraAudioStyle.SOLFEGGIO_8D -> "8D 360°"
                  }
                MantraSelectablePill(
                  label = label,
                  selected = selected,
                  flashProgress = flashProgress,
                  onClick = { onSelectAudioStyle(style) },
                  testTag = "chip_mantra_style_${style.name.lowercase()}",
                )
              }
            }

            when (audioStyle) {
              ChakraAudioStyle.SOLFEGGIO_BINAURAL -> {
                val (fL, fR) =
                  SoundModeEngine.binauralFrequencies(linkedFreq.hz.toDouble(), binauralPreset.beatHz)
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
                    MantraSelectablePill(
                      label = preset.label,
                      selected = binauralPreset == preset,
                      flashProgress = flashProgress,
                      onClick = { onSelectBinauralPreset(preset) },
                      testTag = "chip_mantra_beat_${preset.name.lowercase()}",
                    )
                  }
                }
              }
              ChakraAudioStyle.SOLFEGGIO_8D -> {
                Text(
                  text = "Velocidad de órbita 360°:",
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = MoonGoldWarm,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Spatial8DSpeed.entries.forEach { speed ->
                    MantraSelectablePill(
                      label = speed.label,
                      selected = spatial8DSpeed == speed,
                      flashProgress = flashProgress,
                      onClick = { onSelect8DSpeed(speed) },
                      testTag = "chip_mantra_orbit_${speed.name.lowercase()}",
                    )
                  }
                }
              }
              ChakraAudioStyle.PURE_SOLFEGGIO -> {
                Text(
                  text = "Onda senoidal exacta en ambos oídos (${linkedFreq.hz} Hz). Ideal con o sin audífonos.",
                  fontSize = 11.sp,
                  color = MutedLavender,
                )
              }
            }
          }

          // Action buttons mirroring CustomFrequencyScreen bottom section
          OutlinedButton(
            onClick = { onToggleSoundPreview(linkedFreq) },
            modifier =
              Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .testTag("btn_mantra_probar_sonido"),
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
                else "Probar sonido ${linkedFreq.hz} Hz (4 seg)",
              color = if (soundPreviewState.isPreviewing) RecordCoral else MoonGoldWarm,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
            )
          }

          Button(
            onClick = onUseMantraInSession,
            modifier =
              Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(54.dp)
                .testTag("btn_mantra_studio_usar_sesion"),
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
              text = "Usar en sesión (${linkedFreq.hz} Hz)",
              fontSize = 15.5.sp,
              fontWeight = FontWeight.Black,
            )
          }

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }

  deleteConfirmKind?.let { kind ->
    AlertDialog(
      onDismissRequest = { deleteConfirmKind = null },
      containerColor = DeepNightCard,
      titleContentColor = Color.White,
      textContentColor = CreamText,
      title = {
        Text(
          text =
            if (kind == AudioKind.VOICE) "¿Borrar tu voz de este mantra?"
            else "¿Borrar el audio/música de este mantra?",
          fontWeight = FontWeight.Bold,
        )
      },
      text = { Text("Podrás grabar o subir otro audio cuando quieras.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteAudio(kind)
            deleteConfirmKind = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = RecordCoral),
          modifier = Modifier.testTag("btn_confirmar_borrar_audio_mantra"),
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
}

@Composable
private fun MantraStudioCard(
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
private fun MantraSelectablePill(
  label: String,
  selected: Boolean,
  flashProgress: Float,
  onClick: () -> Unit,
  testTag: String,
) {
  val brightGold = lerp(MoonGold, Color.White, 0.36f)
  val bgColor =
    if (selected) lerp(MoonAmber, brightGold, flashProgress)
    else NightIndigoBg
  val borderColor =
    if (selected) lerp(MoonGold, Color.White, flashProgress)
    else Color.White.copy(alpha = 0.20f)
  val textColor = if (selected) NightIndigoBg else CreamText

  Surface(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = CircleShape,
    color = bgColor,
    shadowElevation = if (selected) (2f + 4f * flashProgress).dp else 0.dp,
    border =
      BorderStroke(
        if (selected) (1.5f + 0.7f * flashProgress).dp else 1.dp,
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
        fontWeight = FontWeight.Bold,
        color = textColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun MantraWaveformView(
  amplitudes: List<Float>,
  isRecording: Boolean,
  isSaved: Boolean,
  isPlayingPreview: Boolean = false,
  previewProgress: Float = 0f,
) {
  val currentLevel =
    if (isRecording) (amplitudes.lastOrNull() ?: 0f).coerceIn(0f, 1f) else 0f
  val borderColor =
    when {
      isRecording -> lerp(RecordCoral.copy(alpha = 0.35f), MoonGoldWarm.copy(alpha = 0.9f), currentLevel)
      isPlayingPreview -> SuccessEmerald.copy(alpha = 0.80f)
      isSaved -> SuccessEmerald.copy(alpha = 0.35f)
      else -> Color.White.copy(alpha = 0.14f)
    }
  val borderWidth = if (isRecording) (1f + 1.2f * currentLevel).dp else 1.dp

  Surface(
    modifier = Modifier.fillMaxWidth().height(50.dp),
    shape = RoundedCornerShape(14.dp),
    color = NightIndigoBg,
    border = BorderStroke(borderWidth, borderColor),
  ) {
    Canvas(
      modifier = Modifier.fillMaxWidth().height(50.dp).padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
      val count = amplitudes.size.coerceAtLeast(1)
      val slotWidth = size.width / count
      val barWidth = (slotWidth * 0.56f).coerceAtLeast(3.dp.toPx())
      val minHeightPx = 4.5.dp.toPx()
      val centerY = size.height / 2f
      val clampedProgress = previewProgress.coerceIn(0f, 1f)

      amplitudes.forEachIndexed { index, rawAmp ->
        val barFraction = if (count > 1) index.toFloat() / (count - 1).toFloat() else 0f
        val amp =
          when {
            isRecording -> rawAmp.coerceIn(0f, 1f)
            isPlayingPreview -> {
              val wave =
                0.45f + 0.48f * abs(sin((barFraction * 3.5 + clampedProgress * 6.0) * PI)).toFloat()
              if (barFraction <= clampedProgress) wave.coerceIn(0.28f, 0.95f) else (0.18f + 0.12f * wave)
            }
            isSaved -> 0.24f
            else -> 0.12f
          }
        val barHeight = (minHeightPx + (size.height - minHeightPx) * amp).coerceIn(minHeightPx, size.height)
        val x = index * slotWidth + (slotWidth - barWidth) / 2f
        val y = centerY - barHeight / 2f

        val barColor =
          when {
            isRecording -> {
              if (amp > 0.35f) {
                val t = ((amp - 0.35f) / 0.65f).coerceIn(0f, 1f)
                lerp(RecordCoral, MoonGoldWarm, t)
              } else {
                RecordCoral
              }
            }
            isPlayingPreview -> {
              if (barFraction <= clampedProgress) SuccessEmerald
              else SuccessEmerald.copy(alpha = 0.32f)
            }
            isSaved -> SuccessEmerald
            else -> MoonGold.copy(alpha = 0.45f)
          }

        if (isRecording && amp > 0.32f) {
          val haloPadX = 2.dp.toPx()
          val haloPadY = 2.5.dp.toPx()
          val haloWidth = barWidth + haloPadX * 2f
          val haloHeight = (barHeight + haloPadY * 2f).coerceAtMost(size.height)
          drawRoundRect(
            color = barColor.copy(alpha = 0.24f),
            topLeft = Offset(x - haloPadX, centerY - haloHeight / 2f),
            size = Size(haloWidth, haloHeight),
            cornerRadius = CornerRadius(haloWidth / 2f, haloWidth / 2f),
          )
        }

        drawRoundRect(
          color = barColor,
          topLeft = Offset(x, y),
          size = Size(barWidth, barHeight),
          cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
        )
      }
    }
  }
}

private tailrec fun Context.findHostActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
  }
