package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.ChakraCatalog
import com.example.model.ChakraFrequency
import com.example.ui.components.IntiChakrasCompactHeader
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.SuccessEmerald

private val ExplorerCardBg = Color(0xFF141933)
private val ExplorerMetaBg = Color(0xFF2D2546)
private val ExplorerVioletBg = Color(0xFF282046)
private val ExplorerVioletBorder = Color(0xFF8B6CF6)
private val ExplorerEmerald = Color(0xFF2E9E6E)

private enum class ChakraFilter(val emoji: String, val label: String) {
  ALL("✨", "Todos (9)"),
  CHAKRAS("🌈", "7 Chakras"),
  BASE("🪨", "Base 174·285"),
}

@Composable
fun ChakraExplorerScreen(
  mantraVoiceSet: Set<String>,
  mantraMusicSet: Set<String>,
  onSelectFrequency: (ChakraFrequency) -> Unit,
  onOpenVitalHarmony: () -> Unit,
  onOpenMantras: () -> Unit,
  onBackToPortada: () -> Unit,
) {
  BackHandler { onBackToPortada() }

  var selectedFilter by remember { mutableStateOf(ChakraFilter.ALL) }

  val displayed =
    remember(selectedFilter) {
      when (selectedFilter) {
        ChakraFilter.ALL -> ChakraCatalog.allFrequencies
        ChakraFilter.CHAKRAS -> ChakraCatalog.sevenChakras
        ChakraFilter.BASE -> ChakraCatalog.baseSolfeggio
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
          .widthIn(max = 460.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      // Unified top bar matching 10 Tratamientos Rápidos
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
              .testTag("btn_chakras_volver"),
          shape = RoundedCornerShape(14.dp),
          color = ExplorerCardBg,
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

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "7 Chakras y Solfeggio",
              fontSize = 21.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Elige una frecuencia con luz cromática, sonido y mantra guía",
              fontSize = 13.sp,
              lineHeight = 18.sp,
              color = MutedLavender,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 12.dp),
            )
          }
        }

        // Filter strip matching 10 Tratamientos Rápidos
        item {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ChakraFilter.entries.forEach { filter ->
              val active = selectedFilter == filter
              Surface(
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { selectedFilter = filter }
                    .testTag("filter_chakra_${filter.name.lowercase()}"),
                shape = CircleShape,
                color = if (active) MoonGold else ExplorerCardBg,
                border =
                  BorderStroke(
                    width = 1.dp,
                    color = if (active) MoonGold else Color.White.copy(alpha = 0.22f),
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = filter.emoji, fontSize = 13.sp)
                  Text(
                    text = filter.label,
                    color = if (active) DeepNightCard else Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                  )
                }
              }
            }

            // Quick shortcut chip to Mantras & Mi Voz
            Surface(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .clickable(onClick = onOpenMantras)
                  .testTag("btn_chakras_ir_mantras"),
              shape = CircleShape,
              color = ExplorerVioletBg,
              border = BorderStroke(1.dp, ExplorerVioletBorder.copy(alpha = 0.72f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(text = "🕉️", fontSize = 13.sp)
                Text(
                  text = "Mantras",
                  color = Color.White,
                  fontSize = 12.5.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }
            }
          }
        }

        // Featured Armonización Vital card using the same 10 Tratamientos card style
        item {
          Surface(
            modifier =
              Modifier
                .fillMaxWidth()
                .testTag("card_explorer_vital_harmony"),
            shape = RoundedCornerShape(20.dp),
            color = ExplorerCardBg,
            shadowElevation = 4.dp,
            border = BorderStroke(1.2.dp, MoonGold.copy(alpha = 0.65f)),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                      Brush.horizontalGradient(ChakraCatalog.sevenChakras.map { it.color })
                    )
              )
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MoonGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MoonGold.copy(alpha = 0.48f)),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MoonGold,
                        modifier = Modifier.size(26.dp),
                      )
                    }
                  }
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Surface(shape = CircleShape, color = ExplorerMetaBg) {
                      Text(
                        text = "Sesión completa • 7 Chakras",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD6CCFF),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                      )
                    }
                    Text(
                      text = "Armonización Vital",
                      fontSize = 16.5.sp,
                      fontWeight = FontWeight.Black,
                      color = Color.White,
                    )
                  }
                }

                Text(
                  text = "Recorrido continuo por todos los chakras con transición suave de luz, Hz y voz.",
                  fontSize = 13.sp,
                  lineHeight = 18.sp,
                  color = CreamText.copy(alpha = 0.9f),
                )

                Button(
                  onClick = onOpenVitalHarmony,
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                  shape = RoundedCornerShape(13.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = ExplorerEmerald,
                      contentColor = Color.White,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Abrir Armonización Vital",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }

        items(displayed, key = { it.id }) { freq ->
          val defaultMantraId = ChakraCatalog.defaultMantraFor(freq).id
          ChakraFrequencyCard(
            freq = freq,
            hasVoice = mantraVoiceSet.contains(defaultMantraId),
            hasMusic = mantraMusicSet.contains(defaultMantraId),
            onClick = { onSelectFrequency(freq) },
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChakraFrequencyCard(
  freq: ChakraFrequency,
  hasVoice: Boolean,
  hasMusic: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("card_freq_${freq.hz}"),
    shape = RoundedCornerShape(20.dp),
    color = ExplorerCardBg,
    border = BorderStroke(1.2.dp, freq.color.copy(alpha = 0.55f)),
    shadowElevation = 4.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(freq.color)
      )

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            modifier = Modifier.size(54.dp),
            shape = RoundedCornerShape(14.dp),
            color = freq.color.copy(alpha = 0.22f),
            border = BorderStroke(1.1.dp, freq.color.copy(alpha = 0.72f)),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = "${freq.hz}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
              )
              Text(
                text = "Hz",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = CreamText.copy(alpha = 0.9f),
              )
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Surface(shape = CircleShape, color = ExplorerMetaBg) {
                Text(
                  text = freq.orderLabel,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFD6CCFF),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }

              if (hasVoice) {
                Surface(shape = CircleShape, color = SuccessEmerald.copy(alpha = 0.25f)) {
                  Text(
                    text = "Voz lista",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA7F3D0),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                  )
                }
              }

              if (hasMusic) {
                Surface(shape = CircleShape, color = ExplorerVioletBg) {
                  Text(
                    text = "Audio",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD6CCFF),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                  )
                }
              }
            }

            Text(
              text = freq.sanskritName,
              fontSize = 16.5.sp,
              lineHeight = 21.sp,
              fontWeight = FontWeight.Black,
              color = Color.White,
            )
          }
        }

        Text(
          text = freq.purpose,
          fontSize = 13.sp,
          lineHeight = 18.sp,
          color = CreamText.copy(alpha = 0.9f),
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = NightIndigoBg.copy(alpha = 0.7f),
            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.25f)),
          ) {
            Text(
              text = "${freq.hz} Hz · Mantra ${freq.bijaMantra}",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          Surface(
            shape = CircleShape,
            color = freq.color.copy(alpha = 0.14f),
            border = BorderStroke(0.9.dp, freq.color.copy(alpha = 0.72f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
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
                text = "Luz ${freq.sanskritName}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
              )
            }
          }
        }

        Button(
          onClick = onClick,
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(13.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ExplorerEmerald,
              contentColor = Color.White,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = "Configurar ${freq.hz} Hz",
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Ir a sesión ${freq.hz} Hz",
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
