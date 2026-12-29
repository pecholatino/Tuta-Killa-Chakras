package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.licensing.LicenseManager
import com.example.licensing.PackOption
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PackRechargeDialog(
  deviceCode: String,
  currentCredits: Int,
  whatsappNumber: String = LicenseManager.WHATSAPP_NUMBER_INTL,
  feedback: Pair<Boolean, String>?,
  onRedeemCode: (String) -> Unit,
  onClearFeedback: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val flash = rememberSelectionFlash("pack_dialog_flash")
  var selectedPack by remember { mutableStateOf(PackOption.PACK_25) }
  var packCodeInput by remember { mutableStateOf("") }
  val packChoices = remember { PackOption.entries.toList() }
  val safeWa = remember(whatsappNumber) {
    whatsappNumber.filter { it.isDigit() }.ifBlank { LicenseManager.WHATSAPP_NUMBER_INTL }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DeepNightCard,
    titleContentColor = MoonGold,
    textContentColor = CreamText,
    title = {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Adquirir packs para usuarios", fontWeight = FontWeight.Black, fontSize = 17.sp)
        Text(
          text = "Saldo actual: $currentCredits envíos • ID: $deviceCode",
          color = MutedLavender,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "1. Elige un pack y solicítalo por WhatsApp:",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val brightGold = lerp(MoonGold, Color.White, 0.35f)
          packChoices.forEach { opt ->
            val selected = selectedPack == opt
            Surface(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .clickable { selectedPack = opt }
                  .testTag("dialog_pack_${opt.treatmentsCount}"),
              shape = CircleShape,
              color =
                if (selected) lerp(MoonAmber, brightGold, flash)
                else NightIndigoBg,
              border =
                BorderStroke(
                  width = if (selected) (1.5f + 0.6f * flash).dp else 1.dp,
                  color =
                    if (selected) lerp(MoonGold, Color.White, flash)
                    else Color.White.copy(alpha = 0.22f),
                ),
            ) {
              Text(
                text = "+${opt.treatmentsCount}",
                color = if (selected) NightIndigoBg else CreamText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              )
            }
          }
        }
        Text(
          text = selectedPack.label,
          color = Color(0xFF86EFAC),
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
        )

        Button(
          onClick = {
            val msg =
              "Hola, quiero adquirir un *Pack para usuarios* en TUTA KILLA CHAKRAS.\n" +
                "• Mi código de teléfono: $deviceCode\n" +
                "• Pack elegido: ${selectedPack.label}\n" +
                "Por favor envíame los datos para activar la recarga."
            val uri = Uri.parse("https://wa.me/$safeWa?text=${Uri.encode(msg)}")
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
          },
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_pack_dialog_wa"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
        ) {
          Text(
            text = "📲 Pedir Pack por WhatsApp",
            color = Color.White,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            softWrap = false,
          )
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

        Text(
          text = "2. Pega tu código de recarga:",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        OutlinedTextField(
          value = packCodeInput,
          onValueChange = {
            packCodeInput = it.uppercase()
            onClearFeedback()
          },
          modifier = Modifier.fillMaxWidth().testTag("input_codigo_pack"),
          placeholder = { Text("XXXX-XXXX-XXXX-XXXX", color = MutedLavender.copy(alpha = 0.65f)) },
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedBorderColor = MoonGold,
              unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
            ),
        )

        feedback?.let { (ok, msg) ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (ok) SuccessEmerald.copy(alpha = 0.18f) else RecordCoral.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, if (ok) SuccessEmerald else RecordCoral),
          ) {
            Text(
              text = msg,
              color = if (ok) Color(0xFFBBF7D0) else Color(0xFFFECDD3),
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(9.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OutlinedButton(
            onClick = {
              val clip = clipboardManager.getText()?.text?.trim().orEmpty()
              if (clip.isNotEmpty()) {
                packCodeInput = clip.uppercase()
                onClearFeedback()
              }
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_pack_dialog_pegar"),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.7f)),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentPaste,
              contentDescription = null,
              tint = MoonGoldWarm,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "Pegar",
              color = MoonGoldWarm,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              maxLines = 1,
              softWrap = false,
            )
          }

          Button(
            onClick = { onRedeemCode(packCodeInput) },
            enabled = packCodeInput.trim().length >= 16,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_pack_dialog_activar"),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = SuccessEmerald,
                contentColor = Color.White,
                disabledContainerColor = Color.White.copy(alpha = 0.14f),
                disabledContentColor = MutedLavender,
              ),
          ) {
            Text(
              text = "Activar",
              fontWeight = FontWeight.Black,
              fontSize = 12.sp,
              maxLines = 1,
              softWrap = false,
            )
          }

          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_pack_dialog_cerrar"),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
          ) {
            Text(
              text = "Cerrar",
              color = CreamText,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              maxLines = 1,
              softWrap = false,
            )
          }
        }
      }
    },
    confirmButton = {},
    dismissButton = {},
  )
}
