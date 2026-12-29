package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.licensing.UpdateChecker
import com.example.model.ClientRecord
import com.example.model.SessionType
import com.example.ui.components.TutaKillaCompactHeader
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.HealingGreenDarkStart
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SuccessEmerald
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private enum class QuickVisualTest {
  NONE,
  FLICKER_67HZ,
  COLOR_SEQUENCE,
}

private enum class QrPayloadMode {
  APP_LINK,
  CLIENT_CARD,
}

@Composable
fun QrTestScreen(
  qrUrl: String,
  onUrlChange: (String) -> Unit,
  onStartQuickSessionTest: (SessionType) -> Unit,
  onBack: () -> Unit,
  initialFocusTests: Boolean = false,
  selectedClient: ClientRecord? = null,
  clients: List<ClientRecord> = emptyList(),
  recommendedPlanHint: String = "",
  onSelectClient: (String?) -> Unit = {},
  onOpenClientRegistry: () -> Unit = {},
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  var activeVisualTest by remember { mutableStateOf(QuickVisualTest.NONE) }
  var visualTestColor by remember { mutableStateOf(NightIndigoBg) }
  var visualTestLabel by remember { mutableStateOf("") }
  var showFullscreenQr by remember { mutableStateOf(false) }
  var qrPayloadMode by remember(selectedClient?.id) {
    mutableStateOf(QrPayloadMode.APP_LINK)
  }

  // Visual tests (6.7 Hz flicker & 4-color sequence) matching original #panelTest
  LaunchedEffect(activeVisualTest) {
    when (activeVisualTest) {
      QuickVisualTest.FLICKER_67HZ -> {
        val startMs = System.currentTimeMillis()
        var lastMs = startMs
        var phase = 0.0
        while (activeVisualTest == QuickVisualTest.FLICKER_67HZ) {
          val now = System.currentTimeMillis()
          val elapsedSec = (now - startMs) / 1000.0
          if (elapsedSec > 5.0) {
            activeVisualTest = QuickVisualTest.NONE
            break
          }
          var dt = (now - lastMs) / 1000.0
          if (dt > 0.05 || dt < 0.0) dt = 0.016
          lastMs = now
          phase += 6.7 * dt
          val pulso = if ((phase % 1.0) < 0.5) 1.0 else 0.45
          val factor = ((1.0 - 0.55) + (0.55 * pulso)).coerceAtLeast(0.35)
          visualTestColor =
            Color(
              (55 * factor).roundToInt(),
              (70 * factor).roundToInt(),
              (170 * factor).roundToInt(),
            )
          visualTestLabel = "👁️ Probando 6.7 Hz (${(5.0 - elapsedSec).roundToInt()}s)"
          delay(16L)
        }
      }
      QuickVisualTest.COLOR_SEQUENCE -> {
        val steps =
          listOf(
            Color(255, 248, 214) to "⚡ BETA — Amarillo cálido",
            Color(64, 224, 208) to "☁️ ALFA — Turquesa calma",
            Color(63, 81, 181) to "💜 THETA — Índigo meditación",
            Color(5, 8, 40) to "🌙 DELTA — Azul noche profundo",
          )
        for ((color, label) in steps) {
          if (activeVisualTest != QuickVisualTest.COLOR_SEQUENCE) break
          visualTestColor = color
          visualTestLabel = label
          delay(1000L)
        }
        activeVisualTest = QuickVisualTest.NONE
      }
      QuickVisualTest.NONE -> Unit
    }
  }

  val trimmedUrl = qrUrl.trim()
  val qrPayloadText =
    if (qrPayloadMode == QrPayloadMode.CLIENT_CARD && selectedClient != null) {
      selectedClient.displaySummaryForQr(trimmedUrl, recommendedPlanHint)
    } else {
      trimmedUrl
    }
  val qrBitmap by
    produceState<ImageBitmap?>(initialValue = null, key1 = qrPayloadText) {
      value =
        if (qrPayloadText.isNotEmpty()) {
          withContext(Dispatchers.Default) { generateQrBitmap(qrPayloadText, 768) }
        } else {
          null
        }
    }

  if (activeVisualTest != QuickVisualTest.NONE) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(visualTestColor)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .clickable { activeVisualTest = QuickVisualTest.NONE }
          .padding(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Black.copy(alpha = 0.65f),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = visualTestLabel,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Toca la pantalla para detener",
            color = MoonGoldWarm,
            fontSize = 13.sp,
          )
        }
      }
    }
    return
  }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(NightIndigoBg),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier =
        Modifier
          .widthIn(max = 420.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item {
        TutaKillaCompactHeader()
      }

      item {
        Surface(
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable(onClick = onBack)
              .testTag("btn_qr_retornar"),
          shape = CircleShape,
          color = Color.Transparent,
          border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.55f)),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "← RETORNAR",
              color = MoonGoldWarm,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      if (!initialFocusTests) {
      // Card 0: Linked Consultant Selector
      item {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("card_qr_consultante"),
          shape = RoundedCornerShape(18.dp),
          color = DeepNightCard,
          border =
            BorderStroke(
              1.2.dp,
              if (selectedClient != null) MoonGold.copy(alpha = 0.7f)
              else MoonAmber.copy(alpha = 0.35f),
            ),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "👤 CONSULTANTE VINCULADO",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = MoonGold,
              )
              Surface(
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onOpenClientRegistry)
                    .testTag("btn_qr_abrir_registro"),
                shape = CircleShape,
                color = Color(0xFF2E9E6E),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = "Gestionar consultantes",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = if (clients.isEmpty()) "Registrar" else "Registro (${clients.size})",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            if (selectedClient != null) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = NightIndigoBg,
                border = BorderStroke(0.9.dp, SuccessEmerald.copy(alpha = 0.55f)),
              ) {
                Column(
                  modifier = Modifier.padding(11.dp),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = selectedClient.fullName,
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Black,
                  )
                  val details =
                    buildList {
                      if (selectedClient.idNumber.isNotBlank()) add("C.I. ${selectedClient.idNumber}")
                      if (selectedClient.phone.isNotBlank()) add("Tel. ${selectedClient.phone}")
                    }.joinToString("  ·  ")
                  if (details.isNotBlank()) {
                    Text(text = details, color = CreamText, fontSize = 11.5.sp)
                  }
                  val effectivePlan = selectedClient.recommendedPlan.ifBlank { recommendedPlanHint }
                  if (effectivePlan.isNotBlank()) {
                    Text(
                      text = "Plan: $effectivePlan",
                      color = MoonGold,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  if (selectedClient.consultationReason.isNotBlank()) {
                    Text(
                      text = "Objetivo: ${selectedClient.consultationReason}",
                      color = MutedLavender,
                      fontSize = 11.sp,
                    )
                  }
                }
              }

              // Toggle between App download URL vs full Consultant card in QR
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf(
                  QrPayloadMode.APP_LINK to "QR Descarga App",
                  QrPayloadMode.CLIENT_CARD to "QR Ficha + Plan",
                ).forEach { (mode, label) ->
                  val active = qrPayloadMode == mode
                  Surface(
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { qrPayloadMode = mode }
                        .testTag("chip_qr_mode_${mode.name.lowercase()}"),
                    shape = CircleShape,
                    color = if (active) MoonGold else NightIndigoBg,
                    border = BorderStroke(1.dp, if (active) MoonGold else Color.White.copy(alpha = 0.2f)),
                  ) {
                    Box(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = label,
                        color = if (active) DeepNightCard else CreamText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                      )
                    }
                  }
                }
              }
            } else {
              Text(
                text =
                  if (clients.isEmpty()) {
                    "Opcional: registra nombre, cédula y teléfono de tu consultante para personalizar el QR y enviarlo por WhatsApp."
                  } else {
                    "Selecciona un consultante abajo para enlazar sus datos a este QR y mensaje:"
                  },
                fontSize = 11.5.sp,
                color = MutedLavender,
                lineHeight = 16.sp,
              )
            }

            if (clients.isNotEmpty()) {
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Surface(
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .clip(CircleShape)
                      .clickable { onSelectClient(null) }
                      .testTag("chip_qr_sin_consultante"),
                  shape = CircleShape,
                  color = if (selectedClient == null) MoonGold else NightIndigoBg,
                  border = BorderStroke(1.dp, if (selectedClient == null) MoonGold else Color.White.copy(alpha = 0.2f)),
                ) {
                  Text(
                    text = "General",
                    color = if (selectedClient == null) DeepNightCard else MutedLavender,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                  )
                }
                clients.forEach { client ->
                  val active = selectedClient?.id == client.id
                  Surface(
                    modifier =
                      Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectClient(client.id) }
                        .testTag("chip_qr_cliente_${client.id}"),
                    shape = CircleShape,
                    color = if (active) SuccessEmerald.copy(alpha = 0.30f) else NightIndigoBg,
                    border = BorderStroke(1.dp, if (active) SuccessEmerald else Color.White.copy(alpha = 0.2f)),
                  ) {
                    Text(
                      text = client.fullName.substringBefore(" "),
                      color = if (active) Color(0xFFA7F3D0) else CreamText,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Card 1: Instant QR Code for Group Sharing & Testing
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = Color.White,
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text =
                if (qrPayloadMode == QrPayloadMode.CLIENT_CARD && selectedClient != null) {
                  "📋 FICHA QR · ${selectedClient.fullName.uppercase()}"
                } else {
                  "📲 COMPARTE TUTA KILLA PRO POR QR"
                },
              fontSize = 16.sp,
              fontWeight = FontWeight.Black,
              color = Color(0xFF111111),
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text =
                if (qrPayloadMode == QrPayloadMode.CLIENT_CARD && selectedClient != null) {
                  "Al escanear este QR aparecerán la ficha del consultante (nombre, cédula, plan y notas) junto al enlace de descarga."
                } else {
                  "Escanea este código con la cámara de otro celular Android para bajar la app directo (7 días gratis). Ideal para grupos, colegios o consultorios."
                },
              fontSize = 12.5.sp,
              lineHeight = 18.sp,
              color = Color(0xFF444444),
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // High-contrast QR container front and center
            val bmp = qrBitmap
            if (bmp != null) {
              Surface(
                modifier =
                  Modifier
                    .size(216.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showFullscreenQr = true },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFF111111)),
                shadowElevation = 4.dp,
              ) {
                Image(
                  bitmap = bmp,
                  contentDescription = "Código QR para descargar TUTA KILLA PRO",
                  filterQuality = FilterQuality.None,
                  modifier = Modifier.fillMaxSize().padding(12.dp).testTag("img_qr_code"),
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "🔍 Toca el QR para ampliarlo a pantalla completa",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = HealingGreenDarkStart,
                textAlign = TextAlign.Center,
              )
            } else {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF3F4F6),
                border = BorderStroke(1.5.dp, Color(0xFFD1D5DB)),
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = "Esperando enlace para generar QR",
                    tint = Color(0xFF111111),
                    modifier = Modifier.size(48.dp),
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "Pega un enlace abajo o restaura el enlace oficial",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111111),
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = qrUrl,
              onValueChange = onUrlChange,
              modifier = Modifier.fillMaxWidth().testTag("input_qr_url"),
              label = { Text("Enlace de descarga o prueba") },
              placeholder = { Text("https://...") },
              singleLine = true,
              trailingIcon = {
                if (qrUrl.isNotEmpty()) {
                  IconButton(
                    onClick = { onUrlChange("") },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Clear,
                      contentDescription = "Limpiar enlace",
                      tint = Color(0xFF666666),
                    )
                  }
                }
              },
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedTextColor = Color(0xFF111111),
                  unfocusedTextColor = Color(0xFF111111),
                  focusedBorderColor = HealingGreenDarkStart,
                  unfocusedBorderColor = Color(0xFFCCCCCC),
                  focusedLabelColor = HealingGreenDarkStart,
                  unfocusedLabelColor = Color(0xFF666666),
                ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  val clipText = clipboardManager.getText()?.text?.trim().orEmpty()
                  if (clipText.isNotEmpty()) {
                    onUrlChange(clipText)
                  }
                },
                modifier = Modifier.weight(1f).height(46.dp).testTag("btn_qr_pegar"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HealingGreenDarkStart),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentPaste,
                  contentDescription = null,
                  tint = HealingGreenDarkStart,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "Pegar",
                  color = HealingGreenDarkStart,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                )
              }

              if (trimmedUrl.isNotEmpty() || selectedClient != null) {
                Button(
                  onClick = {
                    val shareText =
                      if (selectedClient != null) {
                        selectedClient.shareableMessage(trimmedUrl, recommendedPlanHint)
                      } else {
                        "🌙 Te recomiendo TUTA KILLA PRO (Luz + sonido binaural para dormir y bajar el estrés). Pruébala 7 días gratis aquí:\n$trimmedUrl"
                      }
                    val shareIntent =
                      Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                      }
                    context.startActivity(
                      Intent.createChooser(shareIntent, "Compartir TUTA KILLA PRO")
                    )
                  },
                  modifier = Modifier.weight(1.2f).height(48.dp).testTag("btn_qr_compartir"),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = DeepNightCard),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = if (selectedClient != null) "Enviar ficha" else "Enviar enlace",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            if (selectedClient != null && selectedClient.normalizedWhatsAppPhone().isNotBlank()) {
              Spacer(modifier = Modifier.height(8.dp))
              Button(
                onClick = {
                  val message = selectedClient.shareableMessage(trimmedUrl, recommendedPlanHint)
                  val digits = selectedClient.normalizedWhatsAppPhone()
                  val encoded = Uri.encode(message)
                  val waIntent =
                    Intent(
                      Intent.ACTION_VIEW,
                      Uri.parse("https://wa.me/$digits?text=$encoded"),
                    )
                  runCatching { context.startActivity(waIntent) }
                    .onFailure {
                      val fallback =
                        Intent(Intent.ACTION_SEND).apply {
                          type = "text/plain"
                          putExtra(Intent.EXTRA_TEXT, message)
                        }
                      context.startActivity(
                        Intent.createChooser(fallback, "Enviar a ${selectedClient.fullName}")
                      )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_qr_whatsapp"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E9E6E)),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Chat,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Enviar por WhatsApp a ${selectedClient.fullName.substringBefore(" ")}",
                  color = Color.White,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }
            }

            if (trimmedUrl != UpdateChecker.FALLBACK_APK_URL) {
              Spacer(modifier = Modifier.height(8.dp))
              OutlinedButton(
                onClick = { onUrlChange(UpdateChecker.FALLBACK_APK_URL) },
                modifier = Modifier.fillMaxWidth().height(42.dp).testTag("btn_qr_enlace_oficial"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF9CA3AF)),
              ) {
                Text(
                  text = "🔗 Restaurar enlace oficial TUTA KILLA PRO",
                  color = Color(0xFF111111),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      }

      // Card 2: Quick 60-second device tests (from original #panelTest)
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = DeepNightCard,
          border = BorderStroke(1.dp, RecordCoral.copy(alpha = 0.65f)),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "🧪 PRUEBAS RÁPIDAS (60 SEG)",
              fontSize = 15.sp,
              fontWeight = FontWeight.Black,
              color = Color.White,
            )
            Text(
              text = "Prueba toda la curva de frecuencias y colores en 1 minuto sin esperar.",
              fontSize = 12.5.sp,
              color = Color(0xFFD6D9EE),
            )

            QuickTestButton(
              label = "🌙 TEST Sueño Profundo (60 seg)",
              bgColor = RecordCoral,
              fgColor = Color.White,
              testTag = "btn_test_suenio_60",
              onClick = { onStartQuickSessionTest(SessionType.SUENIO) },
            )
            QuickTestButton(
              label = "💙 TEST Antiestrés (60 seg)",
              bgColor = RecordCoral,
              fgColor = Color.White,
              testTag = "btn_test_estres_60",
              onClick = { onStartQuickSessionTest(SessionType.ESTRES) },
            )
            QuickTestButton(
              label = "🌿 TEST Bienestar (60 seg)",
              bgColor = RecordCoral,
              fgColor = Color.White,
              testTag = "btn_test_bienestar_60",
              onClick = { onStartQuickSessionTest(SessionType.BIENESTAR) },
            )
            QuickTestButton(
              label = "👁️ Probar parpadeo 6.7 Hz (5 seg)",
              bgColor = Color.White,
              fgColor = Color.Black,
              testTag = "btn_test_67hz",
              onClick = { activeVisualTest = QuickVisualTest.FLICKER_67HZ },
            )
            QuickTestButton(
              label = "🎨 Probar secuencia de colores",
              bgColor = HealingGreenDarkEnd,
              fgColor = Color.White,
              testTag = "btn_test_colores",
              onClick = { activeVisualTest = QuickVisualTest.COLOR_SEQUENCE },
            )
          }
        }
      }

      if (initialFocusTests) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "📲 COMPARTE TUTA KILLA PRO POR QR",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF111111),
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Escanea este código con la cámara de otro celular Android para bajar la app directo (7 días gratis).",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color(0xFF444444),
                textAlign = TextAlign.Center,
              )
              val bmp = qrBitmap
              if (bmp != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                  modifier =
                    Modifier
                      .size(180.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .clickable { showFullscreenQr = true },
                  shape = RoundedCornerShape(14.dp),
                  color = Color.White,
                  border = BorderStroke(2.dp, Color(0xFF111111)),
                ) {
                  Image(
                    bitmap = bmp,
                    contentDescription = "Código QR para descargar TUTA KILLA PRO",
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                  )
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(20.dp)) }
    }
  }

  val fullscreenBmp = qrBitmap
  if (showFullscreenQr && fullscreenBmp != null) {
    Dialog(
      onDismissRequest = { showFullscreenQr = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        modifier =
          Modifier
            .fillMaxSize()
            .clickable { showFullscreenQr = false },
        color = Color.White,
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text =
              if (selectedClient != null) "${selectedClient.fullName}${if (selectedClient.idNumber.isNotBlank()) " · C.I. ${selectedClient.idNumber}" else ""}"
              else "Escanea con la cámara de tu teléfono",
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            color = Color.Black,
            textAlign = TextAlign.Center,
          )
          if (selectedClient != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                if (qrPayloadMode == QrPayloadMode.CLIENT_CARD) "Ficha personalizada + enlace de descarga"
                else "Escanea para descargar TUTA KILLA PRO",
              fontSize = 12.5.sp,
              color = Color(0xFF4B5563),
              textAlign = TextAlign.Center,
            )
          }
          Spacer(modifier = Modifier.height(20.dp))
          Image(
            bitmap = fullscreenBmp,
            contentDescription = "Código QR ampliado",
            filterQuality = FilterQuality.None,
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
          )
          Spacer(modifier = Modifier.height(20.dp))
          Button(
            onClick = { showFullscreenQr = false },
            colors = ButtonDefaults.buttonColors(containerColor = DeepNightCard),
          ) {
            Text("Cerrar vista grande", color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun QuickTestButton(
  label: String,
  bgColor: Color,
  fgColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Button(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().height(48.dp).testTag(testTag),
    shape = RoundedCornerShape(12.dp),
    colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = fgColor),
  ) {
    Text(
      text = label,
      fontSize = 13.5.sp,
      fontWeight = FontWeight.ExtraBold,
    )
  }
}

private fun generateQrBitmap(content: String, sizePx: Int): ImageBitmap? =
  runCatching {
    val hints = mapOf(EncodeHintType.MARGIN to 1)
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    for (x in 0 until sizePx) {
      for (y in 0 until sizePx) {
        bitmap.setPixel(x, y, if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
      }
    }
    bitmap.asImageBitmap()
  }.getOrNull()
