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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CustomFrequencyPreset
import com.example.model.ProtocolCategory
import com.example.model.SolfeggioCatalog
import com.example.model.TreatmentProtocol
import com.example.model.formatHz
import com.example.ui.components.TutaKillaCompactHeader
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

@Composable
fun PresetsScreen(
  savedTreatments: List<CustomFrequencyPreset> = emptyList(),
  onBack: () -> Unit,
  onSelectProtocol: (TreatmentProtocol) -> Unit,
  onSelectSavedTreatment: (CustomFrequencyPreset) -> Unit = {},
  onDeleteSavedTreatment: (String) -> Unit = {},
) {
  BackHandler { onBack() }

  var selectedCategory by remember { mutableStateOf(ProtocolCategory.ALL) }
  var showSavedOnly by remember { mutableStateOf(false) }
  var detailProtocol by remember { mutableStateOf<TreatmentProtocol?>(null) }

  val filteredProtocols =
    remember(selectedCategory) {
      if (selectedCategory == ProtocolCategory.ALL) {
        SolfeggioCatalog.protocols
      } else {
        SolfeggioCatalog.protocols.filter { it.category == selectedCategory }
      }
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
      Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        TutaKillaCompactHeader()
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "10 Tratamientos Rápidos",
          fontSize = 20.sp,
          fontWeight = FontWeight.Black,
          color = MoonGold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Protocolos preestablecidos con Hz, sonido y luz sincronizados",
          fontSize = 12.sp,
          color = CreamText.copy(alpha = 0.85f),
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Filterable category chips + Guardados chip
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
          item {
            val active = showSavedOnly
            Surface(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .clickable { showSavedOnly = true }
                  .testTag("chip_cat_saved"),
              shape = CircleShape,
              color = if (active) Color(0xFF7C3AED) else Color(0xFF281B4A),
              border =
                BorderStroke(
                  1.dp,
                  if (active) MoonGold else Color(0xFFA78BFA).copy(alpha = 0.7f),
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(text = "⭐", fontSize = 13.5.sp)
                Text(
                  text = if (savedTreatments.isEmpty()) "Guardados" else "Guardados (${savedTreatments.size})",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  maxLines = 1,
                )
              }
            }
          }
          items(ProtocolCategory.entries) { cat ->
            val active = !showSavedOnly && selectedCategory == cat
            Surface(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .clickable {
                    showSavedOnly = false
                    selectedCategory = cat
                  }
                  .testTag("chip_cat_${cat.name.lowercase()}"),
              shape = CircleShape,
              color = if (active) MoonGold else DeepNightCard,
              border =
                BorderStroke(
                  1.dp,
                  if (active) MoonGold else MoonAmber.copy(alpha = 0.4f),
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(text = cat.emoji, fontSize = 14.sp)
                Text(
                  text = cat.label,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (active) NightIndigoBg else CreamText,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (showSavedOnly) {
          if (savedTreatments.isEmpty()) {
            item {
              Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                shape = RoundedCornerShape(18.dp),
                color = DeepNightCard,
                border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.45f)),
              ) {
                Column(
                  modifier = Modifier.padding(18.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = "⭐", fontSize = 28.sp)
                  Text(
                    text = "Aún no tienes tratamientos guardados",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MoonGold,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text =
                      "Guarda cualquier tratamiento creado por el Asistente Terapéutico IA o una Frecuencia Personalizada para repetirlos aquí con 1 toque.",
                    fontSize = 12.5.sp,
                    color = MutedLavender,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                  )
                }
              }
            }
          } else {
            items(savedTreatments, key = { it.id }) { preset ->
              SavedTreatmentCard(
                preset = preset,
                onRepeat = { onSelectSavedTreatment(preset) },
                onDelete = { onDeleteSavedTreatment(preset.id) },
              )
            }
          }
        } else {
          items(filteredProtocols, key = { it.id }) { protocol ->
            TreatmentProtocolCard(
              protocol = protocol,
              onShowDescription = { detailProtocol = protocol },
              onGoToTreatment = { onSelectProtocol(protocol) },
            )
          }
        }
        item { Spacer(modifier = Modifier.height(18.dp)) }
      }
    }
  }

  detailProtocol?.let { protocol ->
    TreatmentDetailDialog(
      protocol = protocol,
      onDismiss = { detailProtocol = null },
      onStartNow = {
        detailProtocol = null
        onSelectProtocol(protocol)
      },
    )
  }
}

@Composable
private fun SavedTreatmentCard(
  preset: CustomFrequencyPreset,
  onRepeat: () -> Unit,
  onDelete: () -> Unit,
) {
  val isAi = preset.isAiTreatment
  val accent = if (isAi) Color(0xFFA78BFA) else Color(0xFF40E0D0)
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("saved_treatment_card_${preset.id}"),
    shape = RoundedCornerShape(18.dp),
    color = DeepNightCard,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
    shadowElevation = 4.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          modifier = Modifier.size(44.dp),
          shape = RoundedCornerShape(12.dp),
          color = accent.copy(alpha = 0.18f),
          border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(text = preset.emoji, fontSize = 22.sp)
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = accent.copy(alpha = 0.25f),
            ) {
              Text(
                text = if (isAi) "Asistente IA" else "Frec. Personalizada",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
            Text(
              text = "${preset.durationMinutes} min",
              color = MutedLavender,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = preset.name,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
          )
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("btn_del_saved_${preset.id}")) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Eliminar ${preset.name}",
            tint = RecordCoral.copy(alpha = 0.9f),
          )
        }
      }
      Text(
        text = "${formatHz(preset.carrierHz)} Hz · ${preset.soundMode.shortLabel} · ${preset.lightColorName}",
        fontSize = 12.sp,
        color = MoonGoldWarm,
        fontWeight = FontWeight.SemiBold,
      )
      if (preset.mantra.isNotBlank()) {
        Text(
          text = "“${preset.mantra}”",
          fontSize = 12.sp,
          color = CreamText.copy(alpha = 0.85f),
          lineHeight = 16.sp,
        )
      }
      Button(
        onClick = onRepeat,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MoonGold, contentColor = NightIndigoBg),
      ) {
        Text("Siguiente", color = NightIndigoBg, fontWeight = FontWeight.Black, fontSize = 13.5.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = NightIndigoBg, modifier = Modifier.size(18.dp))
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TreatmentProtocolCard(
  protocol: TreatmentProtocol,
  onShowDescription: () -> Unit,
  onGoToTreatment: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("protocol_card_${protocol.id}"),
    shape = RoundedCornerShape(18.dp),
    color = DeepNightCard,
    border = BorderStroke(1.dp, protocol.lightColor.copy(alpha = 0.55f)),
    shadowElevation = 4.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Subtle top accent strip showing treatment light color
      val stripBrush =
        if (protocol.secondaryLightColor != null) {
          Brush.horizontalGradient(listOf(protocol.lightColor, protocol.secondaryLightColor))
        } else {
          Brush.horizontalGradient(listOf(protocol.lightColor, protocol.lightColor.copy(alpha = 0.45f)))
        }
      Box(modifier = Modifier.fillMaxWidth().height(5.dp).background(stripBrush))

      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(12.dp),
            color = protocol.lightColor.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, protocol.lightColor.copy(alpha = 0.65f)),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(text = protocol.emoji, fontSize = 24.sp)
            }
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = SlateCardSurface,
              ) {
                Text(
                  text = "#${protocol.number} · ${protocol.category.label}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = MoonGoldWarm,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
              Surface(
                shape = CircleShape,
                color = protocol.lightColor.copy(alpha = 0.20f),
              ) {
                Text(
                  text = "${protocol.durationMinutes} min",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = protocol.title,
              fontSize = 15.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              lineHeight = 20.sp,
            )
          }
        }

        Text(
          text = protocol.summary,
          fontSize = 12.5.sp,
          lineHeight = 17.5.sp,
          color = CreamText.copy(alpha = 0.90f),
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SpecPill(text = protocol.soundSpecLabel(), borderColor = MoonGold.copy(alpha = 0.45f))
          SpecPill(
            text = protocol.lightColorName,
            dotColor = protocol.lightColor,
            borderColor = protocol.lightColor.copy(alpha = 0.5f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onShowDescription,
            modifier =
              Modifier
                .weight(0.95f)
                .minimumInteractiveComponentSize()
                .testTag("btn_desc_${protocol.id}"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.65f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = MoonGoldWarm,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "Descripción",
              color = MoonGoldWarm,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }

          Button(
            onClick = onGoToTreatment,
            modifier =
              Modifier
                .weight(1.25f)
                .minimumInteractiveComponentSize()
                .testTag("btn_ir_${protocol.id}"),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MoonGold,
                contentColor = NightIndigoBg,
              ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
          ) {
            Text(
              text = "Siguiente",
              color = NightIndigoBg,
              fontSize = 13.sp,
              fontWeight = FontWeight.Black,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = NightIndigoBg,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SpecPill(
  text: String,
  dotColor: Color? = null,
  borderColor: Color,
) {
  Surface(
    shape = CircleShape,
    color = NightIndigoBg,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (dotColor != null) {
        Box(
          modifier =
            Modifier
              .size(9.dp)
              .clip(CircleShape)
              .background(dotColor)
        )
      }
      Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = CreamText,
      )
    }
  }
}

@Composable
private fun TreatmentDetailDialog(
  protocol: TreatmentProtocol,
  onDismiss: () -> Unit,
  onStartNow: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DeepNightCard,
    titleContentColor = MoonGold,
    textContentColor = CreamText,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(text = protocol.emoji, fontSize = 24.sp)
        Text(
          text = protocol.title,
          fontSize = 17.sp,
          fontWeight = FontWeight.Black,
          lineHeight = 22.sp,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = NightIndigoBg,
          border = BorderStroke(1.dp, protocol.lightColor.copy(alpha = 0.55f)),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "⚙️ Configuración exacta",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MoonGoldWarm,
            )
            Text(text = "• Sonido: ${protocol.soundSpecLabel()}", fontSize = 12.5.sp, color = Color.White)
            Text(text = "• Duración: ${protocol.durationMinutes} minutos", fontSize = 12.5.sp, color = Color.White)
            Text(
              text = "• Luz: ${protocol.lightColorName} (${protocol.lightColorHex})",
              fontSize = 12.5.sp,
              color = Color.White,
            )
            Text(
              text = "• Audífonos: ${if (protocol.soundMode.requiresHeadphones) "Recomendados / indispensables" else "Opcionales (funciona con o sin audífonos)"}",
              fontSize = 12.5.sp,
              color = MutedLavender,
            )
          }
        }

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = com.example.ui.theme.AmberPhraseBg,
          border = BorderStroke(1.5.dp, com.example.ui.theme.AmberPhraseBorder),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = "🕉️ Mantra del tratamiento",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF7A5620),
            )
            Text(
              text = "“${protocol.mantra}”",
              fontSize = 13.5.sp,
              lineHeight = 19.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF1A1F3A),
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "✨ ¿Para qué sirve?",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MoonGold,
          )
          Text(
            text = protocol.benefits,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = CreamText,
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "🧭 Guía para el consultante",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MoonGold,
          )
          Text(
            text = protocol.consultantGuide,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = CreamText,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onStartNow,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_modal_ir_tratamiento"),
        colors = ButtonDefaults.buttonColors(containerColor = MoonGold, contentColor = NightIndigoBg),
      ) {
        Text("Siguiente", color = NightIndigoBg, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = NightIndigoBg,
          modifier = Modifier.size(16.dp),
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text("Cerrar", color = MoonGoldWarm)
      }
    },
  )
}
