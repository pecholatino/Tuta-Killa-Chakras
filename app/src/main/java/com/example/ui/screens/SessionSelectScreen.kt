package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlaybackMode
import com.example.model.SessionType
import com.example.model.TutaKillaAffirmations
import com.example.ui.components.TutaKillaCompactHeader
import com.example.ui.theme.AmberPhraseBg
import com.example.ui.theme.AmberPhraseBorder
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.HealingMintEnd
import com.example.ui.theme.HealingMintText
import com.example.ui.theme.HealingSageEnd
import com.example.ui.theme.HealingSageText
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SuccessEmerald

@Composable
fun SessionSelectScreen(
  sessionType: SessionType,
  canUseVoice: Boolean,
  hasTodayVoice: Boolean,
  hasAvailableMusic: Boolean,
  isPlayingVoicePreview: Boolean,
  isPlayingMusicPreview: Boolean,
  isPlayingSoundPreview: Boolean = false,
  previewProgress: Float,
  voiceIntervalSeconds: Int = 45,
  onVoiceIntervalChange: (Int) -> Unit = {},
  onBackToPortada: () -> Unit,
  onOpenRecording: () -> Unit,
  onOpenQrTest: () -> Unit,
  onUpgradeToPro: () -> Unit,
  onToggleVoicePreview: () -> Unit,
  onToggleMusicPreview: () -> Unit,
  onToggleSoundPreview: () -> Unit = {},
  onStartSession: (PlaybackMode) -> Unit,
) {
  val todayAffirmation = remember(sessionType) { TutaKillaAffirmations.forToday(sessionType) }
  var showProUpgradeDialog by remember { mutableStateOf(false) }
  var useVoiceState by remember(hasTodayVoice) { mutableStateOf(hasTodayVoice) }

  val waveSubtitle =
    when (sessionType) {
      SessionType.SUENIO -> "Sueño Profundo · Tono Binaural Delta 2.0 Hz"
      SessionType.ESTRES -> "Antiestrés · Tono Binaural Theta 6.0 Hz"
      SessionType.BIENESTAR -> "Bienestar y Vitalidad · Tono Binaural Alpha 10.0 Hz"
    }

  val guideText =
    when (sessionType) {
      SessionType.SUENIO ->
        "Colócate cómodo, usa audífonos y ubica la pantalla frente a ti con luz tenue. Inhala lento en 4 seg y exhala en 6 soltando todo tu cuerpo para un descanso profundo y reparador."
      SessionType.ESTRES ->
        "Colócate cómodo, usa audífonos y respira profundo. Suelta los hombros y la mandíbula mientras la frecuencia Theta y la luz calman tu mente."
      SessionType.BIENESTAR ->
        "Siéntate con la espalda recta, usa audífonos y mantén una respiración suave y constante, revitalizando y armonizando todo tu ser."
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
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TutaKillaCompactHeader()

      // Top return pill bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable(onClick = onBackToPortada)
              .testTag("btn_back_portada"),
          shape = CircleShape,
          color = MoonGoldWarm.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.45f)),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "← Retorno pantalla principal",
              color = MoonGoldWarm,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
          }
        }

        Surface(
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable(onClick = onOpenQrTest)
              .testTag("btn_open_qr"),
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.10f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "📲 QR",
              color = Color.White,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Card 1: Treatment Info Card matching ProtocolActiveScreen design
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = DeepNightCard,
        border = BorderStroke(1.5.dp, sessionType.cardColor.copy(alpha = 0.7f)),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(text = sessionType.emoji, fontSize = 32.sp)
          Text(
            text = sessionType.title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
          )
          Text(
            text = waveSubtitle,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MoonGold,
            textAlign = TextAlign.Center,
          )
          Surface(
            shape = CircleShape,
            color = NightIndigoBg,
            border = BorderStroke(1.dp, sessionType.cardColor.copy(alpha = 0.6f)),
          ) {
            Text(
              text = "🎧 Usar audífonos",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = CreamText,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }

          // Mantra card
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("session_mantra_card"),
            shape = RoundedCornerShape(12.dp),
            color = AmberPhraseBg,
            border = BorderStroke(1.5.dp, AmberPhraseBorder),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "🕉️ Mantra de hoy (${todayAffirmation.dayName} • ${todayAffirmation.theme})",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7A5620),
              )
              Text(
                text = "“${todayAffirmation.text}”",
                fontSize = 12.5.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1A1F3A),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
              )
            }
          }

          // Guide note
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = NightIndigoBg,
          ) {
            Text(
              text = "🧭 $guideText",
              fontSize = 11.sp,
              lineHeight = 14.5.sp,
              color = MutedLavender,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            )
          }
        }
      }

      // Card 2: Voice Accompaniment Card (no time selector chips, as duration is fixed)
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DeepNightCard,
        border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.3f)),
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            val isVoiceActive = useVoiceState && hasTodayVoice
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text =
                  if (hasTodayVoice) "🎙️ Reproducir mi voz grabada"
                  else "🎙️ Acompañar con mi voz de hoy",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isVoiceActive) Color.White else Color.White.copy(alpha = 0.42f),
              )
              Text(
                text =
                  if (hasTodayVoice) "Tu voz de hoy (${todayAffirmation.dayName}) lista con fade suave"
                  else "Graba tus mensajes para acompañar la sesión",
                fontSize = 10.5.sp,
                color = if (isVoiceActive) MutedLavender else MutedLavender.copy(alpha = 0.42f),
              )
            }
            Switch(
              checked = useVoiceState && hasTodayVoice,
              onCheckedChange = { checked ->
                if (!canUseVoice) {
                  showProUpgradeDialog = true
                } else if (hasTodayVoice) {
                  useVoiceState = checked
                } else {
                  onOpenRecording()
                }
              },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = NightIndigoBg,
                  checkedTrackColor = MoonGold,
                ),
            )
          }

          if (hasTodayVoice) {
            // Interval selector
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Repetir cada:",
                color = MutedLavender,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
              )
              val intervalFlash = com.example.ui.components.rememberSelectionFlash("session_interval_flash")
              listOf(20, 30, 45).forEach { sec ->
                com.example.ui.components.TutaOptionPill(
                  label = "${sec}s",
                  selected = voiceIntervalSeconds == sec,
                  flashProgress = intervalFlash,
                  onClick = { onVoiceIntervalChange(sec) },
                  testTag = "chip_intervalo_${sec}s",
                )
              }
            }

            // Voice buttons: Regravar días & Escuchar voz
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onOpenRecording,
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(42.dp)
                    .testTag("btn_ready_regravar_dias"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, SuccessEmerald),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Mic,
                  contentDescription = null,
                  tint = SuccessEmerald,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = "Regravar días",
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
                    .height(42.dp)
                    .testTag("btn_escuchar_voz_hoy"),
                shape = RoundedCornerShape(12.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = if (isPlayingVoicePreview) RecordCoral else SuccessEmerald,
                    contentColor = Color.White,
                  ),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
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
            }
          } else {
            // Not recorded yet: Grabar mi voz (7 días)
            OutlinedButton(
              onClick = {
                if (canUseVoice) onOpenRecording() else showProUpgradeDialog = true
              },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .height(42.dp)
                  .testTag("btn_open_grabar"),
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
                text = if (canUseVoice) "Grabar mi voz (7 días)" else "🔒 Grabar mi voz (Plan PRO)",
                color = Color(0xFFFFD5DC),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      // Action Button 1: Probar sesión 4 seg
      OutlinedButton(
        onClick = onToggleSoundPreview,
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(42.dp)
            .testTag("btn_probar_sesion"),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (isPlayingSoundPreview) RecordCoral else MoonGoldWarm),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
      ) {
        Icon(
          imageVector = if (isPlayingSoundPreview) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
          contentDescription = null,
          tint = if (isPlayingSoundPreview) RecordCoral else MoonGoldWarm,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isPlayingSoundPreview) "Detener prueba" else "Probar sesión 4 seg",
          color = if (isPlayingSoundPreview) RecordCoral else MoonGoldWarm,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
        )
      }

      // Action Button 2: Iniciar tratamiento
      Button(
        onClick = {
          val mode =
            if (useVoiceState && hasTodayVoice) PlaybackMode.VOICE else PlaybackMode.SCREEN_ONLY
          onStartSession(mode)
        },
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("btn_iniciar_con_voz"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = HealingGreenDarkEnd),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Iniciar tratamiento (${sessionType.durationMinutes} min)",
          color = Color.White,
          fontSize = 14.sp,
          fontWeight = FontWeight.Black,
        )
      }

      // Action Button 3: Enviar plan diario a usuario (QR)
      OutlinedButton(
        onClick = onOpenQrTest,
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("btn_session_enviar_paciente"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.7f)),
      ) {
        Icon(
          imageVector = Icons.Rounded.QrCode2,
          contentDescription = null,
          tint = MoonGold,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
          text = "Enviar plan diario a usuario (QR)",
          color = MoonGold,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
      }

      // Secondary options: Con música & Solo pantalla
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                if (hasAvailableMusic) onStartSession(PlaybackMode.MUSIC) else onOpenRecording()
              }
              .testTag("btn_iniciar_con_musica"),
          shape = RoundedCornerShape(12.dp),
          color = NightIndigoBg,
          border =
            BorderStroke(
              1.dp,
              if (hasAvailableMusic) HealingSageEnd.copy(alpha = 0.6f)
              else Color.White.copy(alpha = 0.15f),
            ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = if (hasAvailableMusic) "🎵 Con música" else "🎵 Subir música",
              color = if (hasAvailableMusic) HealingSageText else MutedLavender,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Surface(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onStartSession(PlaybackMode.SCREEN_ONLY) }
              .testTag("btn_iniciar_solo_pantalla"),
          shape = RoundedCornerShape(12.dp),
          color = NightIndigoBg,
          border = BorderStroke(1.dp, HealingMintEnd.copy(alpha = 0.5f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = "✨ Solo pantalla",
              color = HealingMintText,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }

  if (showProUpgradeDialog) {
    AlertDialog(
      onDismissRequest = { showProUpgradeDialog = false },
      containerColor = DeepNightCard,
      titleContentColor = MoonGoldWarm,
      textContentColor = Color(0xFFE8EAF6),
      title = {
        Text(
          text = "👑 Función del Plan PRO",
          fontWeight = FontWeight.Black,
        )
      },
      text = {
        Text(
          text =
            "Tu Plan Básico incluye luz sincronizada, tono binaural y música en las 3 sesiones.\n\nPara grabar y escuchar tus 7 frases con tu propia voz, actualiza al Plan PRO."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showProUpgradeDialog = false
            onUpgradeToPro()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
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
