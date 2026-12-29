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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.components.ChakraTopBar
import com.example.ui.components.TutaOptionPill
import com.example.ui.components.rememberSelectionFlash
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.HealingGreenDarkEnd
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.SuccessEmerald

private enum class ChakraFilter(val label: String) {
  ALL("Todos (9)"),
  CHAKRAS("7 Chakras"),
  BASE("Base 174·285"),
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
  val flashProgress = rememberSelectionFlash("chakra_explorer_flash")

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
          .widthIn(max = 520.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      ChakraTopBar(
        backLabel = "Atrás",
        backTestTag = "btn_chakras_volver",
        onBack = onBackToPortada,
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "7 Chakras y Solfeggio",
              fontSize = 20.sp,
              fontWeight = FontWeight.Black,
              color = MoonGold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Elige una frecuencia y pulsa Continuar para configurar tu sesión",
              fontSize = 12.sp,
              lineHeight = 16.sp,
              color = CreamText.copy(alpha = 0.85f),
              textAlign = TextAlign.Center,
            )
          }
        }

        // Flashing filter pills row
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
              TutaOptionPill(
                label = filter.label,
                selected = selectedFilter == filter,
                flashProgress = flashProgress,
                onClick = { selectedFilter = filter },
                testTag = "filter_chakra_${filter.name.lowercase()}",
              )
            }
          }
        }

        // Compact Armonización Vital shortcut card
        item {
          Surface(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenVitalHarmony)
                .testTag("card_explorer_vital_harmony"),
            shape = RoundedCornerShape(18.dp),
            color = DeepNightCard,
            border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.45f)),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                      Brush.horizontalGradient(ChakraCatalog.sevenChakras.map { it.color })
                    )
              )
              Row(
                modifier = Modifier.padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  modifier = Modifier.size(44.dp),
                  shape = RoundedCornerShape(12.dp),
                  color = NightIndigoBg,
                  border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.45f)),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.AutoAwesome,
                      contentDescription = null,
                      tint = MoonGold,
                      modifier = Modifier.size(21.dp),
                    )
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Armonización Vital",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                  )
                  Text(
                    text = "Recorrido completo de todos los chakras",
                    fontSize = 11.5.sp,
                    color = MutedLavender,
                  )
                }
                Button(
                  onClick = onOpenVitalHarmony,
                  modifier = Modifier.minimumInteractiveComponentSize().height(48.dp),
                  shape = RoundedCornerShape(12.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = HealingGreenDarkEnd,
                      contentColor = Color.White,
                    ),
                ) {
                  Text("Continuar", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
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
            onContinue = { onSelectFrequency(freq) },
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
  onContinue: () -> Unit,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onContinue)
        .testTag("card_freq_${freq.hz}"),
    shape = RoundedCornerShape(18.dp),
    color = DeepNightCard,
    border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.28f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(freq.color.copy(alpha = 0.85f))
      )

      Column(
        modifier = Modifier.padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(13.dp),
            color = NightIndigoBg,
            border = BorderStroke(1.2.dp, freq.color.copy(alpha = 0.65f)),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = "${freq.hz}",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
              )
              Text(
                text = "Hz",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = freq.color,
              )
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "${freq.sanskritName} · ${freq.spanishName}",
              fontSize = 14.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
            )
            Text(
              text = freq.purpose,
              fontSize = 11.5.sp,
              lineHeight = 15.sp,
              color = MutedLavender,
              maxLines = 2,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FlowRow(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = NightIndigoBg,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(freq.color)
                )
                Text(
                  text = freq.bijaMantra,
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = CreamText,
                )
              }
            }

            if (hasVoice) {
              Surface(
                shape = CircleShape,
                color = NightIndigoBg,
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.55f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(11.dp),
                  )
                  Text(
                    text = "Voz",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFA7F3D0),
                  )
                }
              }
            }

            if (hasMusic) {
              Surface(
                shape = CircleShape,
                color = NightIndigoBg,
                border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.45f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = MoonGoldWarm,
                    modifier = Modifier.size(11.dp),
                  )
                  Text(
                    text = "Audio",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MoonGoldWarm,
                  )
                }
              }
            }
          }

          // Single clean Continuar action
          OutlinedButton(
            onClick = onContinue,
            modifier = Modifier.minimumInteractiveComponentSize().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.2.dp, MoonAmber.copy(alpha = 0.72f)),
            contentPadding = PaddingValues(horizontal = 12.dp),
          ) {
            Text(
              text = "Continuar",
              color = MoonGold,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = MoonGold,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
}
