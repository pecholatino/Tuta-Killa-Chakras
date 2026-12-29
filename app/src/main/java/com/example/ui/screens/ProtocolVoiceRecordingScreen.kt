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
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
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
import androidx.compose.ui.draw.alpha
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
import com.example.ui.ProtocolVoiceStudioState
import com.example.ui.StudioPhase
import com.example.ui.components.TutaKillaCompactHeader
import com.example.ui.theme.AmberPhraseBg
import com.example.ui.theme.AmberPhraseBorder
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SuccessEmerald
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun ProtocolVoiceRecordingScreen(
  studioState: ProtocolVoiceStudioState,
  onReturn: () -> Unit,
  onStartRecording: () -> Unit,
  onStopAndSaveRecording: () -> Unit,
  onCancelRecording: () -> Unit,
  onToggleVoicePreview: () -> Unit,
  onImportAudio: (Uri) -> Unit,
  onDeleteVoice: () -> Unit,
  onPermissionResult: (granted: Boolean, permanentlyDenied: Boolean) -> Unit,
  onPermissionGrantedOnResume: () -> Unit,
) {
  BackHandler { onReturn() }

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var hasRequestedOnce by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
      if (isGranted) {
        onStartRecording()
      } else {
        val activity = context.findProtoActivity()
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
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) onImportAudio(uri)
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

  Box(
    modifier = Modifier.fillMaxSize().background(NightIndigoBg),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 440.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TutaKillaCompactHeader()

      // Clear "Retornar" button to go back to pre-treatment screen
      Surface(
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onReturn)
            .testTag("btn_proto_rec_retornar"),
        shape = CircleShape,
        color = HealingGreenDarkEnd,
        border = BorderStroke(1.dp, SuccessEmerald),
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (studioState.isMantra) "← Retornar al mantra" else "← Retornar al tratamiento",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = DeepNightCard,
        border = BorderStroke(1.5.dp, MoonGoldWarm.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ProtoStudioBadge(phase = studioState.phase, hasVoice = studioState.hasVoice)

          Text(
            text = "${studioState.emoji} ${studioState.title}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = MoonGold,
            textAlign = TextAlign.Center,
          )

          // High-contrast Mantra teleprompter card
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = AmberPhraseBg,
            border = BorderStroke(2.dp, AmberPhraseBorder),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = "Lee este mantra lento y con voz suave:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7A5620),
                textAlign = TextAlign.Center,
              )
              Text(
                text = "“${studioState.mantra}”",
                fontSize = 15.5.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                color = Color(0xFF111111),
                textAlign = TextAlign.Center,
              )
            }
          }

          if (studioState.phase == StudioPhase.PERMISSION_NEEDED) {
            ProtoMicPermissionCard(
              permanentlyDenied = studioState.isPermissionPermanentlyDenied,
              onRequestAgain = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
              onOpenAppSettings = {
                val intent =
                  Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                  )
                context.startActivity(intent)
              },
              onPickExistingAudio = { voicePickerLauncher.launch(arrayOf("audio/*")) },
            )
          } else {
            ProtoAudioWaveform(
              amplitudes = studioState.amplitudes,
              isRecording = studioState.phase == StudioPhase.RECORDING,
              isSaved = studioState.hasVoice,
              isPlayingPreview = studioState.isPlayingPreview,
              previewProgress = studioState.previewProgress,
            )

            if (studioState.phase == StudioPhase.RECORDING || studioState.elapsedMs > 0L) {
              val totalSecs = (studioState.elapsedMs / 1000L).toInt()
              val timerText =
                "${(totalSecs / 60).toString().padStart(2, '0')}:${(totalSecs % 60).toString().padStart(2, '0')}"
              Text(
                text = timerText,
                style =
                  TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum",
                    color = if (studioState.phase == StudioPhase.RECORDING) Color.White else MoonGoldWarm,
                  ),
              )
            }

            studioState.errorMessage?.let { err ->
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = RecordCoral.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.55f)),
              ) {
                Text(
                  text = err,
                  color = Color(0xFFFFD5DC),
                  fontSize = 12.sp,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }

            if (studioState.statusMessage != null && studioState.hasVoice && studioState.phase != StudioPhase.RECORDING) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = SuccessEmerald.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.6f)),
              ) {
                Text(
                  text = studioState.statusMessage,
                  color = Color(0xFFA7F3D0),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }

            if (studioState.phase == StudioPhase.RECORDING) {
              Button(
                onClick = onStopAndSaveRecording,
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_proto_rec_detener"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
              ) {
                Icon(imageVector = Icons.Rounded.Stop, contentDescription = null, tint = RecordCoral, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "DETENER Y GUARDAR", fontSize = 15.sp, fontWeight = FontWeight.Black)
              }
              TextButton(
                onClick = onCancelRecording,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_proto_rec_cancelar"),
              ) {
                Text("Cancelar grabación", color = MutedLavender, fontSize = 12.5.sp)
              }
            } else {
              Button(
                onClick = { requestMicOrStart() },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(46.dp).testTag("btn_proto_rec_grabar"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RecordCoral, contentColor = Color.White),
              ) {
                Icon(
                  imageVector = if (studioState.hasVoice) Icons.Rounded.Refresh else Icons.Rounded.Mic,
                  contentDescription = null,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (studioState.hasVoice) "GRABAR OTRA VEZ" else "TOCAR PARA GRABAR",
                  fontSize = 14.5.sp,
                  fontWeight = FontWeight.Black,
                )
              }

              if (studioState.hasVoice) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = onToggleVoicePreview,
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().height(44.dp).testTag("btn_proto_rec_escuchar"),
                    shape = RoundedCornerShape(13.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = if (studioState.isPlayingPreview) RecordCoral else SuccessEmerald,
                        contentColor = Color.White,
                      ),
                  ) {
                    Icon(
                      imageVector = if (studioState.isPlayingPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                      contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = if (studioState.isPlayingPreview) "Detener" else "Escuchar mi voz",
                      fontSize = 13.5.sp,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.minimumInteractiveComponentSize().height(44.dp).testTag("btn_proto_rec_borrar"),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.7f)),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Borrar voz",
                      tint = Color(0xFFFCA5A5),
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
              }

              TextButton(
                onClick = { voicePickerLauncher.launch(arrayOf("audio/*")) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_proto_rec_subir"),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.FolderOpen,
                  contentDescription = null,
                  tint = MutedLavender,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "O subir un audio ya grabado",
                  color = MutedLavender,
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
    }
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      containerColor = DeepNightCard,
      titleContentColor = Color.White,
      textContentColor = CreamText,
      title = { Text("¿Borrar tu voz de este tratamiento?", fontWeight = FontWeight.Bold) },
      text = { Text("Podrás volver a grabar tu mantra cuando quieras.") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteVoice()
            showDeleteConfirm = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = RecordCoral),
        ) {
          Text("Sí, borrar", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) {
          Text("Cancelar", color = MoonGoldWarm)
        }
      },
    )
  }
}

@Composable
private fun ProtoStudioBadge(phase: StudioPhase, hasVoice: Boolean) {
  val infinite = rememberInfiniteTransition(label = "proto_rec_pulse")
  val pulseAlpha by
    infinite.animateFloat(
      initialValue = 1f,
      targetValue = 0.3f,
      animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
      label = "proto_dot_alpha",
    )
  val dotColor =
    when {
      phase == StudioPhase.RECORDING -> RecordCoral
      phase == StudioPhase.PERMISSION_NEEDED -> AmberPhraseBorder
      hasVoice -> SuccessEmerald
      else -> MutedLavender
    }
  val bgColor by animateColorAsState(targetValue = dotColor.copy(alpha = 0.18f), label = "proto_badge_bg")
  val text =
    when {
      phase == StudioPhase.RECORDING -> "GRABANDO AHORA"
      phase == StudioPhase.PERMISSION_NEEDED -> "Permiso necesario"
      hasVoice -> "✅ Voz guardada"
      else -> "Listo para grabar tu mantra"
    }

  Surface(
    shape = CircleShape,
    color = bgColor,
    border = BorderStroke(1.dp, dotColor.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier
            .size(9.dp)
            .alpha(if (phase == StudioPhase.RECORDING) pulseAlpha else 1f)
            .clip(CircleShape)
            .background(dotColor)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
  }
}

@Composable
private fun ProtoAudioWaveform(
  amplitudes: List<Float>,
  isRecording: Boolean,
  isSaved: Boolean,
  isPlayingPreview: Boolean,
  previewProgress: Float,
) {
  val currentLevel = amplitudes.lastOrNull()?.coerceIn(0f, 1f) ?: 0f
  val borderColor =
    when {
      isRecording -> lerp(RecordCoral.copy(alpha = 0.45f), MoonGoldWarm.copy(alpha = 0.9f), currentLevel)
      isPlayingPreview -> SuccessEmerald.copy(alpha = 0.85f)
      isSaved -> SuccessEmerald.copy(alpha = 0.35f)
      else -> Color.White.copy(alpha = 0.12f)
    }
  Surface(
    modifier = Modifier.fillMaxWidth().height(42.dp),
    shape = RoundedCornerShape(12.dp),
    color = NightIndigoBg,
    border = BorderStroke(if (isRecording) 1.5.dp else 1.dp, borderColor),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp)) {
      val count = amplitudes.size.coerceAtLeast(1)
      val slotWidth = size.width / count
      val barWidth = (slotWidth * 0.55f).coerceAtLeast(3.dp.toPx())
      val minBarHeight = 4.5.dp.toPx().coerceAtMost(size.height)
      val centerY = size.height / 2f
      val clampedProgress = previewProgress.coerceIn(0f, 1f)
      val activePreviewCount = (clampedProgress * count).toInt()

      amplitudes.forEachIndexed { index, rawAmp ->
        val normalizedAmp =
          when {
            isRecording -> rawAmp.coerceIn(0f, 1f)
            isPlayingPreview -> {
              val wave = 0.38f + 0.32f * abs(sin((index * 0.65f + clampedProgress * 12f).toDouble())).toFloat()
              if (index <= activePreviewCount) wave.coerceIn(0.18f, 0.95f) else 0.22f
            }
            isSaved -> 0.24f
            else -> 0.10f
          }
        val barHeight = minBarHeight + (size.height - minBarHeight) * normalizedAmp
        val x = index * slotWidth + (slotWidth - barWidth) / 2f
        val y = centerY - barHeight / 2f
        val barColor =
          when {
            isRecording -> if (normalizedAmp > 0.35f) lerp(RecordCoral, MoonGoldWarm, ((normalizedAmp - 0.35f) / 0.65f).coerceIn(0f, 1f)) else RecordCoral
            isPlayingPreview -> if (index <= activePreviewCount) SuccessEmerald else SuccessEmerald.copy(alpha = 0.28f)
            isSaved -> SuccessEmerald.copy(alpha = 0.7f)
            else -> MoonGold.copy(alpha = 0.45f)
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

@Composable
private fun ProtoMicPermissionCard(
  permanentlyDenied: Boolean,
  onRequestAgain: () -> Unit,
  onOpenAppSettings: () -> Unit,
  onPickExistingAudio: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = NightIndigoBg,
    border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text =
          if (permanentlyDenied) "El micrófono está bloqueado en tu teléfono"
          else "Necesitamos permiso para escucharte",
        fontSize = 15.5.sp,
        fontWeight = FontWeight.Bold,
        color = MoonGold,
        textAlign = TextAlign.Center,
      )
      Text(
        text =
          if (permanentlyDenied) "Abre Ajustes → Permisos → Micrófono → Permitir y al regresar ya podrás grabar."
          else "Tu voz se guarda solo en tu teléfono y nadie más la escucha.",
        fontSize = 13.sp,
        color = CreamText,
        textAlign = TextAlign.Center,
      )
      if (permanentlyDenied) {
        Button(
          onClick = onOpenAppSettings,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(50.dp),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MoonGoldWarm, contentColor = DeepNightCard),
        ) {
          Icon(imageVector = Icons.Rounded.Settings, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Abrir Ajustes", fontWeight = FontWeight.Black)
        }
      } else {
        Button(
          onClick = onRequestAgain,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(50.dp),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = RecordCoral, contentColor = Color.White),
        ) {
          Icon(imageVector = Icons.Rounded.Mic, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Permitir micrófono", fontWeight = FontWeight.Black)
        }
      }
      OutlinedButton(
        onClick = onPickExistingAudio,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
      ) {
        Icon(imageVector = Icons.Rounded.FolderOpen, contentDescription = null, tint = Color.White)
        Spacer(modifier = Modifier.width(6.dp))
        Text("Subir audio ya grabado", color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}

private tailrec fun Context.findProtoActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findProtoActivity()
    else -> null
  }
