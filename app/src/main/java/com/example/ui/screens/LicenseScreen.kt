package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.licensing.EffectiveTier
import com.example.licensing.LicenseDuration
import com.example.licensing.LicenseManager
import com.example.licensing.LicensePlan
import com.example.licensing.LicenseStatus
import com.example.licensing.PackOption
import com.example.licensing.RemoteConfig
import com.example.licensing.UpdateCheckResult
import com.example.model.TherapistPackSummary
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
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SuccessEmerald

private enum class LicenseSubView {
  HUB,
  REQUEST_BASIC,
  REQUEST_PRO,
  REQUEST_PACKS,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LicenseScreen(
  licenseStatus: LicenseStatus,
  remoteConfig: RemoteConfig = RemoteConfig(),
  remoteConfigFeedback: String? = null,
  isRefreshingRemoteConfig: Boolean = false,
  activationFeedback: Pair<Boolean, String>?,
  therapistSummary: TherapistPackSummary? = null,
  packFeedback: Pair<Boolean, String>? = null,
  updateResult: UpdateCheckResult,
  initialSelectedPlan: LicensePlan = LicensePlan.PRO,
  onActivateCode: (String) -> Unit,
  onRedeemPackCode: (String) -> Unit = {},
  onClearPackFeedback: () -> Unit = {},
  onCheckUpdates: () -> Unit,
  onClearFeedback: () -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  var subView by remember { mutableStateOf(LicenseSubView.HUB) }
  var selectedPack by remember { mutableStateOf(PackOption.PACK_25) }
  var packCodeInput by remember { mutableStateOf("") }
  var selectedDuration by remember { mutableStateOf(LicenseDuration.DAYS_90) }
  var codeInput by remember { mutableStateOf("") }
  var copiedDeviceId by remember { mutableStateOf(false) }
  var showSurveyDialog by remember { mutableStateOf(false) }
  var surveyStars by remember { mutableStateOf(5) }
  var surveySession by remember { mutableStateOf("🌙 Sueño") }
  var surveyComment by remember { mutableStateOf("") }

  val handleBackAction: () -> Unit = {
    if (subView != LicenseSubView.HUB) {
      subView = LicenseSubView.HUB
    } else {
      onBack()
    }
  }
  BackHandler(onBack = handleBackAction)

  val durationOptions = remember {
    listOf(
      LicenseDuration.DAYS_30,
      LicenseDuration.DAYS_90,
      LicenseDuration.DAYS_365,
      LicenseDuration.LIFETIME,
    )
  }

  val statusColor =
    when (licenseStatus.tier) {
      EffectiveTier.EXPIRED -> RecordCoral
      EffectiveTier.TRIAL_PRO -> MoonGoldWarm
      EffectiveTier.PAID_BASIC -> HealingGreenDarkEnd
      EffectiveTier.PAID_PRO -> SuccessEmerald
    }

  val statusHeadline =
    when (licenseStatus.tier) {
      EffectiveTier.EXPIRED -> "Tu prueba gratuita de ${remoteConfig.trialDays} días terminó"
      EffectiveTier.TRIAL_PRO ->
        if (licenseStatus.daysRemaining <= 1) "Último día de tu prueba gratis"
        else "Prueba gratis activa • ${licenseStatus.daysRemaining} días restantes"
      EffectiveTier.PAID_BASIC ->
        if (licenseStatus.isLifetime) "Plan Básico activo • Permanente"
        else "Plan Básico activo • ${licenseStatus.daysRemaining} días restantes"
      EffectiveTier.PAID_PRO ->
        if (licenseStatus.isLifetime) "Plan PRO activo • Permanente"
        else "Plan PRO activo • ${licenseStatus.daysRemaining} días restantes"
    }

  val statusSubtext =
    when (licenseStatus.tier) {
      EffectiveTier.EXPIRED ->
        "Tus audios grabados siguen guardados en tu teléfono. Elige un plan y pide tu código por WhatsApp para seguir usando TUTA KILLA CHAKRAS."
      EffectiveTier.TRIAL_PRO ->
        "Tienes todas las funciones desbloqueadas durante ${remoteConfig.trialDays} días. Cuando quieras, activa tu Plan Básico o PRO sin perder tus grabaciones."
      EffectiveTier.PAID_BASIC ->
        "Tienes Sueño, Antiestrés y Bienestar con música y pantalla. No incluye Asistente IA, Frecuencia Personalizada ni voz; sube a Plan PRO para desbloquearlos."
      EffectiveTier.PAID_PRO ->
        "Tienes acceso completo: todas las terapias, Asistente IA, Frecuencia Personalizada, estudio de voz, música y actualizaciones."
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
          .widthIn(max = 420.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      TutaKillaCompactHeader()

      if (subView == LicenseSubView.HUB) {
        Surface(
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable(onClick = onBack)
              .testTag("btn_licencia_retornar"),
          shape = CircleShape,
          color = SlateCardSurface,
          border = BorderStroke(1.2.dp, MoonGoldWarm.copy(alpha = 0.78f)),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "← VOLVER A PORTADA",
              color = MoonGoldWarm,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      } else {
        val screenTitle =
          when (subView) {
            LicenseSubView.REQUEST_BASIC -> "Adquirir Plan Básico"
            LicenseSubView.REQUEST_PRO -> "👑 Adquirir Plan PRO"
            LicenseSubView.REQUEST_PACKS -> "📦 Adquirir Packs para Usuarios"
            LicenseSubView.HUB -> ""
          }
        Text(
          text = screenTitle,
          color = MoonGold,
          fontSize = 16.5.sp,
          fontWeight = FontWeight.Black,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        CompactDeviceCodeCard(
          deviceCode = licenseStatus.deviceCode,
          copied = copiedDeviceId,
          onCopy = {
            clipboardManager.setText(AnnotatedString(licenseStatus.deviceCode))
            copiedDeviceId = true
          },
        )
      }

      if (subView == LicenseSubView.HUB) {
      // Current License Status Card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DeepNightCard,
        border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.7f)),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Surface(shape = CircleShape, color = statusColor.copy(alpha = 0.18f)) {
            Text(
              text = statusHeadline,
              color = statusColor,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Black,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = statusSubtext,
            color = Color(0xFFE8EAF6),
            fontSize = 12.sp,
            lineHeight = 16.5.sp,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(8.dp))

          CompactDeviceCodeCard(
            deviceCode = licenseStatus.deviceCode,
            copied = copiedDeviceId,
            onCopy = {
              clipboardManager.setText(AnnotatedString(licenseStatus.deviceCode))
              copiedDeviceId = true
            },
            containerColor = NightIndigoBg,
            codeTestTag = "txt_device_code",
            copyTestTag = "btn_copiar_device_code",
          )

          if (licenseStatus.tier == EffectiveTier.TRIAL_PRO || licenseStatus.tier == EffectiveTier.EXPIRED) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
              onClick = { showSurveyDialog = true },
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("btn_encuesta_3_dias"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MoonGold.copy(alpha = 0.65f)),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = null,
                tint = MoonGold,
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "🎁 Califica en 10 seg y gana +3 días gratis",
                color = MoonGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }

      // Hub Acquire Action Bars -> each goes to its dedicated request screen
      val basicPriceHint =
        remoteConfig.formattedPrice(LicensePlan.BASIC, LicenseDuration.DAYS_30)?.let { "Desde $it · " }.orEmpty()
      val proPriceHint =
        remoteConfig.formattedPrice(LicensePlan.PRO, LicenseDuration.DAYS_30)?.let { "Desde $it · " }.orEmpty()
      val creditsRemHub = therapistSummary?.creditsRemaining ?: 0

      AcquireOptionBar(
        icon = Icons.Rounded.Shield,
        title = "Adquirir Plan Básico",
        subtitle = "${basicPriceHint}3 terapias con luz, binaural y música",
        accentColor = HealingGreenDarkEnd,
        testTag = "bar_adquirir_basico",
        onClick = {
          onClearFeedback()
          subView = LicenseSubView.REQUEST_BASIC
        },
      )

      AcquireOptionBar(
        icon = Icons.Rounded.WorkspacePremium,
        title = "Adquirir Plan PRO",
        subtitle = "${proPriceHint}Todo incluido: IA, Frecuencia Personalizada y tu voz",
        accentColor = MoonGold,
        testTag = "bar_adquirir_pro",
        onClick = {
          onClearFeedback()
          subView = LicenseSubView.REQUEST_PRO
        },
      )

      AcquireOptionBar(
        icon = Icons.Rounded.QrCode2,
        title = "Adquirir Packs para Usuarios",
        subtitle = "Envíos QR diarios a pacientes · Disponibles: $creditsRemHub",
        accentColor = SuccessEmerald,
        testTag = "bar_adquirir_packs",
        onClick = {
          onClearPackFeedback()
          subView = LicenseSubView.REQUEST_PACKS
        },
      )
      } else if (subView == LicenseSubView.REQUEST_PACKS) {
        val creditsRem = therapistSummary?.creditsRemaining ?: 0
        val totalSent = therapistSummary?.totalSentCount ?: 0
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = Color.White,
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Paquetes de envíos QR",
                  fontSize = 14.5.sp,
                  fontWeight = FontWeight.Black,
                  color = Color(0xFF111111),
                )
                Text(
                  text = "Enviados hasta hoy: $totalSent",
                  fontSize = 11.5.sp,
                  color = Color(0xFF4B5563),
                )
              }
              Surface(
                shape = CircleShape,
                color = if (creditsRem > 0) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                border = BorderStroke(1.dp, if (creditsRem > 0) SuccessEmerald else RecordCoral),
              ) {
                Text(
                  text = "$creditsRem disp.",
                  color = if (creditsRem > 0) Color(0xFF14532D) else Color(0xFF7F1D1D),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Black,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Text(
              text = "1. Elige un pack para tus consultantes:",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF111111),
            )
            val menuFlash = com.example.ui.components.rememberSelectionFlash("license_menu_flash")
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              PackOption.entries.forEach { opt ->
                val isSelected = selectedPack == opt
                Surface(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(CircleShape)
                      .clickable { selectedPack = opt }
                      .testTag("license_pack_${opt.treatmentsCount}"),
                  shape = CircleShape,
                  color =
                    if (isSelected) androidx.compose.ui.graphics.lerp(DeepNightCard, Color(0xFF1F2A56), menuFlash)
                    else Color(0xFFF3F4F6),
                  border =
                    if (isSelected) BorderStroke((1.5f + 0.8f * menuFlash).dp, androidx.compose.ui.graphics.lerp(MoonGoldWarm, MoonGold, menuFlash))
                    else BorderStroke(1.dp, Color(0xFFD1D5DB)),
                ) {
                  Box(
                    modifier = Modifier.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "+${opt.treatmentsCount}",
                      color = if (isSelected) MoonGold else Color(0xFF111111),
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Black,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
            Text(
              text = selectedPack.label,
              color = HealingGreenDarkStart,
              fontSize = 12.sp,
              fontWeight = FontWeight.ExtraBold,
            )

            Button(
              onClick = {
                val msg =
                  "Hola, quiero adquirir un *Pack para usuarios* en TUTA KILLA CHAKRAS.\n" +
                    "• Código de teléfono: ${licenseStatus.deviceCode}\n" +
                    "• Pack elegido: ${selectedPack.label}\n" +
                    "Por favor envíame los datos para activar la recarga."
                val waUri =
                  Uri.parse(
                    "https://wa.me/${remoteConfig.sanitizedWhatsappNumber()}?text=${Uri.encode(msg)}"
                  )
                context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
              },
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pedir_pack_wa"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
            ) {
              Text(
                text = "📲 Pedir pack por WhatsApp",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
              )
            }

            HorizontalDivider(color = Color(0xFFE5E7EB))

            Text(
              text = "2. Código de recarga recibido:",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF111111),
            )

            OutlinedTextField(
              value = packCodeInput,
              onValueChange = {
                packCodeInput = it.uppercase()
                onClearPackFeedback()
              },
              modifier = Modifier.fillMaxWidth().testTag("input_licencia_codigo_pack"),
              placeholder = {
                Text(
                  text = "XXXX-XXXX-XXXX-XXXX",
                  color = Color(0xFF9CA3AF),
                  fontWeight = FontWeight.SemiBold,
                )
              },
              singleLine = true,
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedTextColor = Color(0xFF111111),
                  unfocusedTextColor = Color(0xFF111111),
                  focusedBorderColor = HealingGreenDarkStart,
                  unfocusedBorderColor = Color(0xFFCCCCCC),
                ),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = {
                  val clip = clipboardManager.getText()?.text?.trim().orEmpty()
                  if (clip.isNotEmpty()) {
                    packCodeInput = clip.uppercase()
                    onClearPackFeedback()
                  }
                },
                modifier = Modifier.weight(0.95f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HealingGreenDarkStart),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
              ) {
                Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = HealingGreenDarkStart, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Pegar", color = HealingGreenDarkStart, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
              }

              val canRedeem = packCodeInput.trim().length >= 16
              Button(
                onClick = { onRedeemPackCode(packCodeInput) },
                enabled = canRedeem,
                modifier = Modifier.weight(1.25f).height(48.dp).testTag("btn_activar_pack_licencia"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = DeepNightCard,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFE5E7EB),
                    disabledContentColor = Color(0xFF4B5563),
                  ),
              ) {
                Text("ACTIVAR PACK", fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
              }
            }

            packFeedback?.let { (ok, msg) ->
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = if (ok) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                border = BorderStroke(1.dp, if (ok) SuccessEmerald else RecordCoral),
              ) {
                Text(
                  text = msg,
                  color = if (ok) Color(0xFF14532D) else Color(0xFF7F1D1D),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(9.dp),
                )
              }
            }
          }
        }

        OutlinedButton(
          onClick = { subView = LicenseSubView.HUB },
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_packs_retornar"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.outlinedButtonColors(containerColor = SlateCardSurface),
          border = BorderStroke(1.2.dp, MoonGoldWarm.copy(alpha = 0.78f)),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            tint = MoonGold,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Retornar", color = MoonGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
      } else {
      // Dedicated Plan Request Screen (REQUEST_BASIC shows only Básico; REQUEST_PRO shows only PRO)
      val activePlan =
        if (subView == LicenseSubView.REQUEST_BASIC) LicensePlan.BASIC else LicensePlan.PRO
      val planAccent =
        if (activePlan == LicensePlan.BASIC) HealingGreenDarkEnd else SuccessEmerald
      val planDesc =
        if (activePlan == LicensePlan.BASIC) {
          "3 terapias (Sueño, Antiestrés, Bienestar) con luz, binaural y música."
        } else {
          "Todo incluido: Asistente IA, Frecuencia Personalizada, tu voz de 7 días y mejoras."
        }
      val planPriceHint =
        remoteConfig.formattedPrice(activePlan, LicenseDuration.DAYS_30)?.let { "Desde $it" }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // Chosen plan summary (single plan only, no redundant cross-plan option)
          Surface(
            modifier = Modifier.fillMaxWidth().testTag(if (activePlan == LicensePlan.BASIC) "plan_opt_basico" else "plan_opt_pro"),
            shape = RoundedCornerShape(12.dp),
            color = planAccent.copy(alpha = 0.11f),
            border = BorderStroke(1.5.dp, planAccent),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (activePlan == LicensePlan.BASIC) "Plan Básico" else "👑 Plan PRO",
                  fontSize = 13.5.sp,
                  fontWeight = FontWeight.Black,
                  color = planAccent,
                )
                if (!planPriceHint.isNullOrBlank()) {
                  Text(
                    text = planPriceHint,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = planAccent,
                  )
                }
              }
              Text(
                text = planDesc,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                color = Color(0xFF374151),
              )
            }
          }

          if (remoteConfig.plansPromoMessage.isNotBlank()) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFFFF8EC),
              border = BorderStroke(1.dp, MoonGoldWarm),
            ) {
              Text(
                text = remoteConfig.plansPromoMessage,
                color = Color(0xFF78350F),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              )
            }
          }

          Text(
            text = "1. Elige el tiempo y pide tu código:",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111111),
          )

          val licenseFlash = com.example.ui.components.rememberSelectionFlash("license_dur_flash")
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            durationOptions.chunked(2).forEach { rowDurations ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                rowDurations.forEach { dur ->
                  val isSelected = selectedDuration == dur
                  val priceLabel = remoteConfig.formattedPrice(activePlan, dur)
                  Surface(
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { selectedDuration = dur },
                    shape = CircleShape,
                    color =
                      if (isSelected) androidx.compose.ui.graphics.lerp(DeepNightCard, Color(0xFF1F2A56), licenseFlash)
                      else Color(0xFFF3F4F6),
                    border =
                      if (isSelected) BorderStroke((1.5f + 0.8f * licenseFlash).dp, androidx.compose.ui.graphics.lerp(MoonGoldWarm, MoonGold, licenseFlash))
                      else BorderStroke(1.dp, Color(0xFFD1D5DB)),
                  ) {
                    Box(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = if (priceLabel != null) "${dur.label} · $priceLabel" else dur.label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MoonGold else Color(0xFF374151),
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                      )
                    }
                  }
                }
              }
            }
          }

          val selectedPrice = remoteConfig.formattedPrice(activePlan, selectedDuration)
          if (selectedPrice != null) {
            Text(
              text = "Valor seleccionado: ${activePlan.displayName} · ${selectedDuration.label} — $selectedPrice",
              color = HealingGreenDarkStart,
              fontSize = 12.sp,
              fontWeight = FontWeight.ExtraBold,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          Button(
            onClick = {
              val priceLine =
                if (selectedPrice != null) "\n• Valor: $selectedPrice" else ""
              val msg =
                "Hola, quiero activar TUTA KILLA CHAKRAS.\n" +
                  "• Código de teléfono: ${licenseStatus.deviceCode}\n" +
                  "• Plan elegido: ${activePlan.displayName}\n" +
                  "• Tiempo: ${selectedDuration.label}" +
                  priceLine +
                  "\nPor favor envíame los datos para transferencia."
              val waUri =
                Uri.parse(
                  "https://wa.me/${remoteConfig.sanitizedWhatsappNumber()}?text=${Uri.encode(msg)}"
                )
              context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pedir_whatsapp"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
          ) {
            Text(
              text = "📲 Pedir código por WhatsApp",
              color = Color.White,
              fontSize = 14.sp,
              fontWeight = FontWeight.Black,
            )
          }

          HorizontalDivider(color = Color(0xFFE5E7EB))

          Text(
            text = "2. Código de activación recibido:",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111111),
          )

          OutlinedTextField(
            value = codeInput,
            onValueChange = {
              codeInput = it.uppercase()
              onClearFeedback()
            },
            modifier = Modifier.fillMaxWidth().testTag("input_codigo_activacion"),
            placeholder = {
              Text(
                text = "XXXX-XXXX-XXXX-XXXX",
                color = Color(0xFF9CA3AF),
                fontWeight = FontWeight.SemiBold,
              )
            },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF111111),
                unfocusedTextColor = Color(0xFF111111),
                focusedBorderColor = HealingGreenDarkStart,
                unfocusedBorderColor = Color(0xFFCCCCCC),
              ),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                val clip = clipboardManager.getText()?.text?.trim().orEmpty()
                if (clip.isNotEmpty()) {
                  codeInput = clip.uppercase()
                  onClearFeedback()
                }
              },
              modifier = Modifier.weight(0.95f).height(48.dp).testTag("btn_pegar_codigo"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, HealingGreenDarkStart),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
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
                maxLines = 1,
                softWrap = false,
              )
            }

            val canActivate = codeInput.trim().length >= 16
            Button(
              onClick = { onActivateCode(codeInput) },
              enabled = canActivate,
              modifier = Modifier.weight(1.25f).height(48.dp).testTag("btn_activar_codigo"),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = DeepNightCard,
                  contentColor = Color.White,
                  disabledContainerColor = Color(0xFFE5E7EB),
                  disabledContentColor = Color(0xFF4B5563),
                ),
            ) {
              Icon(
                imageVector = Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = if (canActivate) MoonGold else Color(0xFF6B7280),
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "ACTIVAR",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                softWrap = false,
              )
            }
          }

          activationFeedback?.let { (success, msg) ->
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              color = if (success) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
              border =
                BorderStroke(
                  1.dp,
                  if (success) SuccessEmerald else RecordCoral,
                ),
            ) {
              Text(
                text = msg,
                color = if (success) Color(0xFF14532D) else Color(0xFF7F1D1D),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(9.dp),
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = { subView = LicenseSubView.HUB },
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().height(48.dp).testTag("btn_plan_retornar"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SlateCardSurface),
        border = BorderStroke(1.2.dp, MoonGoldWarm.copy(alpha = 0.78f)),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = null,
          tint = MoonGold,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Retornar", color = MoonGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
      }
      }

      if (subView == LicenseSubView.HUB) {
      // App Update Checker Card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DeepNightCard,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Versión instalada: v${BuildConfig.VERSION_NAME}",
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Al actualizar conservas tu licencia y grabaciones.",
                color = MutedLavender,
                fontSize = 11.sp,
              )
            }

            val isBusy = updateResult is UpdateCheckResult.Checking || isRefreshingRemoteConfig
            OutlinedButton(
              onClick = onCheckUpdates,
              enabled = !isBusy,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.6f)),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_buscar_actualizacion"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                  color = MoonGoldWarm,
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.SystemUpdate,
                  contentDescription = null,
                  tint = MoonGoldWarm,
                  modifier = Modifier.size(16.dp),
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isBusy) "Actualizando..." else "Actualizar",
                color = MoonGoldWarm,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          when (updateResult) {
            is UpdateCheckResult.UpToDate -> {
              Text(
                text = "✅ Ya tienes la última versión (v${updateResult.currentVersionName}).",
                color = Color(0xFF86EFAC),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
              )
            }
            is UpdateCheckResult.UpdateAvailable -> {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = SuccessEmerald.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.6f)),
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(
                    text = "🎉 ¡Nueva versión v${updateResult.versionName} disponible!",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = updateResult.notes,
                    color = Color(0xFFD1FAE5),
                    fontSize = 11.5.sp,
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Button(
                    onClick = {
                      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateResult.apkUrl)))
                    },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                  ) {
                    Text(
                      text = "⬇️ Descargar nueva APK",
                      color = Color.White,
                      fontWeight = FontWeight.Black,
                    )
                  }
                }
              }
            }
            is UpdateCheckResult.Error -> {
              Text(
                text = updateResult.message,
                color = Color(0xFFFCA5A5),
                fontSize = 12.sp,
              )
            }
            else -> Unit
          }

          Text(
            text = "Activos (${remoteConfig.sourceLabel}): ${remoteConfig.summaryLabel()}",
            color = MutedLavender.copy(alpha = 0.9f),
            fontSize = 11.sp,
            lineHeight = 15.sp,
            modifier = Modifier.testTag("txt_config_activa_resumen"),
          )

          remoteConfigFeedback?.let { feedback ->
            val isSuccess = feedback.startsWith("✅")
            val isWarning = feedback.startsWith("⚠️")
            val tint =
              when {
                isSuccess -> Color(0xFF86EFAC)
                isWarning -> Color(0xFFFDE68A)
                else -> MutedLavender
              }
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              color = tint.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
            ) {
              Text(
                text = feedback,
                color = tint,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              )
            }
          }
        }
      }
      }
    }
  }

  if (showSurveyDialog) {
    val sessions = remember { listOf("🌙 Sueño", "💙 Antiestrés", "🌿 Bienestar") }
    AlertDialog(
      onDismissRequest = { showSurveyDialog = false },
      containerColor = DeepNightCard,
      titleContentColor = MoonGold,
      textContentColor = Color(0xFFE8EAF6),
      title = {
        Text(
          text = "🎁 Gana +3 días gratis",
          fontWeight = FontWeight.Black,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "1. ¿Qué calificación le das a TUTA KILLA CHAKRAS?",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            (1..5).forEach { star ->
              val active = star <= surveyStars
              Surface(
                modifier =
                  Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable { surveyStars = star },
                shape = CircleShape,
                color = if (active) MoonGold.copy(alpha = 0.22f) else NightIndigoBg,
                border = BorderStroke(1.dp, if (active) MoonGold else Color.White.copy(alpha = 0.2f)),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "$star estrellas",
                    tint = if (active) MoonGold else Color.White.copy(alpha = 0.35f),
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
            }
          }

          Text(
            text = "2. ¿Qué sesión usaste más?",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            sessions.forEach { label ->
              val chosen = surveySession == label
              Surface(
                modifier = Modifier.clip(CircleShape).clickable { surveySession = label },
                shape = CircleShape,
                color = if (chosen) MoonGold else NightIndigoBg,
                border = BorderStroke(1.dp, if (chosen) MoonGold else Color.White.copy(alpha = 0.25f)),
              ) {
                Text(
                  text = label,
                  color = if (chosen) DeepNightCard else Color.White,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }

          Text(
            text = "3. ¿Cómo te sentiste? (opcional)",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          OutlinedTextField(
            value = surveyComment,
            onValueChange = { surveyComment = it },
            placeholder = { Text("Ej. Dormí más rápido", color = MutedLavender) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = MoonGold,
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
              ),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showSurveyDialog = false
            val commentText =
              if (surveyComment.isBlank()) "Sin comentario adicional" else surveyComment.trim()
            val msg =
              "🎁 ENCUESTA TUTA KILLA CHAKRAS (+3 días gratis)\n" +
                "• Calificación: $surveyStars/5 ⭐\n" +
                "• Sesión más usada: $surveySession\n" +
                "• Experiencia: $commentText\n" +
                "• Código de teléfono: ${licenseStatus.deviceCode}\n" +
                "Por favor envíame mi código de regalo de 3 días."
            val waUri =
              Uri.parse(
                "https://wa.me/${remoteConfig.sanitizedWhatsappNumber()}?text=${Uri.encode(msg)}"
              )
            context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
        ) {
          Text("Enviar por WhatsApp", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSurveyDialog = false }) {
          Text("Cancelar", color = MoonGoldWarm)
        }
      },
    )
  }
}

@Composable
private fun CompactDeviceCodeCard(
  deviceCode: String,
  copied: Boolean,
  onCopy: () -> Unit,
  containerColor: Color = DeepNightCard,
  codeTestTag: String? = null,
  copyTestTag: String? = null,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = "Tu código de teléfono:",
          color = MutedLavender,
          fontSize = 10.5.sp,
        )
        Text(
          text = deviceCode,
          color = MoonGold,
          fontSize = 16.5.sp,
          fontWeight = FontWeight.Black,
          letterSpacing = 1.4.sp,
          modifier = if (codeTestTag != null) Modifier.testTag(codeTestTag) else Modifier,
        )
      }
      OutlinedButton(
        onClick = onCopy,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.6f)),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .then(if (copyTestTag != null) Modifier.testTag(copyTestTag) else Modifier),
      ) {
        Icon(
          imageVector = Icons.Rounded.ContentCopy,
          contentDescription = null,
          tint = MoonGoldWarm,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = if (copied) "Copiado" else "Copiar",
          color = MoonGoldWarm,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
private fun AcquireOptionBar(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(14.dp),
    color = DeepNightCard,
    border = BorderStroke(1.3.dp, accentColor.copy(alpha = 0.72f)),
    shadowElevation = 3.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.16f),
      ) {
        Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(19.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = title,
          color = Color.White,
          fontSize = 14.sp,
          fontWeight = FontWeight.Black,
        )
        Text(
          text = subtitle,
          color = CreamText.copy(alpha = 0.85f),
          fontSize = 11.5.sp,
          lineHeight = 14.5.sp,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = title,
        tint = accentColor,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
