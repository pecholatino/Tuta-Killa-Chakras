package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.licensing.IssuePrescriptionResult
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.ChakraCatalog
import com.example.model.ClientRecord
import com.example.model.GeneratedPrescriptionRecord
import com.example.model.PatientPrescription
import com.example.model.PrescriptionSourceTab
import com.example.model.RecommendedProgramType
import com.example.model.SessionType
import com.example.model.SolfeggioCatalog
import com.example.model.SoundMode
import com.example.model.Spatial8DSpeed
import com.example.model.TherapistPackSummary
import com.example.model.VitalJourneyMode
import com.example.ui.components.ChakraTopBar
import com.example.ui.components.PackRechargeDialog
import com.example.ui.components.TutaOptionPill
import com.example.ui.components.TutaSectionCard
import com.example.ui.components.TutaSummaryRow
import com.example.ui.components.generatePrescriptionQrBitmap
import com.example.ui.components.rememberSelectionFlash
import com.example.ui.theme.CreamText
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.RecordCoral
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SuccessEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PatientPlanDraft(
  val sourceTab: PrescriptionSourceTab = PrescriptionSourceTab.QUICK_BASE,
  val isLockedTreatment: Boolean = false,
  val prescription: PatientPrescription =
    PatientPrescription(
      rxId = "",
      patientName = "",
      therapistName = "",
      therapistWhatsapp = "",
      title = SolfeggioCatalog.protocols.first().title,
      programType = RecommendedProgramType.CHAKRA,
      frequencyId =
        ChakraCatalog.findIdForHzOrNull(SolfeggioCatalog.protocols.first().carrierHz)
          ?: "solfeggio_174",
      customCarrierHz = SolfeggioCatalog.protocols.first().carrierHz,
      customBeatHz = SolfeggioCatalog.protocols.first().beatHz,
      audioStyle = ChakraAudioStyle.SOLFEGGIO_BINAURAL,
      binauralPreset = BinauralWavePreset.DELTA,
      durationMinutes = SolfeggioCatalog.protocols.first().durationMinutes,
      mantraTitle = "Mantra del protocolo",
      mantraText = SolfeggioCatalog.protocols.first().mantra,
      guidanceNote = SolfeggioCatalog.protocols.first().consultantGuide.take(260),
      lightColorHex = SolfeggioCatalog.protocols.first().lightColorHex,
      emoji = SolfeggioCatalog.protocols.first().emoji,
      totalDoses = 7,
      validDays = 15,
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatientPlanGeneratorScreen(
  deviceCode: String,
  whatsappAdminNumber: String,
  summary: TherapistPackSummary,
  initialDraft: PatientPlanDraft,
  clients: List<ClientRecord>,
  selectedClient: ClientRecord?,
  packFeedback: Pair<Boolean, String>?,
  issueResult: IssuePrescriptionResult?,
  onSelectClient: (String?) -> Unit,
  onOpenClientRegistry: () -> Unit,
  onUpdateTherapistProfile: (String, String) -> Unit,
  onRedeemPackCode: (String) -> Unit,
  onClearPackFeedback: () -> Unit,
  onIssuePrescription: (PatientPrescription) -> Unit,
  onClearIssueResult: () -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val flash = rememberSelectionFlash("rx_gen_flash")

  var activeTab by remember(initialDraft) { mutableStateOf(initialDraft.sourceTab) }
  var draft by remember(initialDraft) { mutableStateOf(initialDraft.prescription) }
  var therapistName by remember(summary.therapistName) { mutableStateOf(summary.therapistName) }
  var therapistWa by remember(summary.therapistWhatsapp) { mutableStateOf(summary.therapistWhatsapp) }
  var patientName by remember(selectedClient?.id) {
    mutableStateOf(selectedClient?.fullName ?: initialDraft.prescription.patientName)
  }
  var showPackDialog by remember { mutableStateOf(false) }
  var previewRecord by remember { mutableStateOf<GeneratedPrescriptionRecord?>(null) }
  var fullscreenQrPayload by remember { mutableStateOf<Pair<String, String>?>(null) }
  var copiedToast by remember { mutableStateOf(false) }

  LaunchedEffect(selectedClient?.id) {
    if (selectedClient != null) {
      patientName = selectedClient.fullName
    }
  }

  val activeIssued = (issueResult as? IssuePrescriptionResult.Success)
  val displayedCode = previewRecord?.encodedCode ?: activeIssued?.encodedCode
  val displayedTitle = previewRecord?.title ?: activeIssued?.prescription?.title ?: draft.title
  val displayedPatient =
    previewRecord?.patientName ?: activeIssued?.prescription?.patientName?.ifBlank { "Consultante" } ?: patientName.ifBlank { "Consultante" }
  val displayedDoses = previewRecord?.totalDoses ?: activeIssued?.prescription?.totalDoses ?: draft.totalDoses
  val displayedValidDays = previewRecord?.validDays ?: activeIssued?.prescription?.validDays ?: draft.validDays

  val qrBitmap = remember(displayedCode) {
    displayedCode?.let { generatePrescriptionQrBitmap(it, sizePx = 760) }
  }

  val isShowingQrOnly = displayedCode != null && qrBitmap != null
  val handleTopBack: () -> Unit = {
    if (isShowingQrOnly) {
      previewRecord = null
      copiedToast = false
      onClearIssueResult()
    } else {
      onBack()
    }
  }

  BackHandler(onBack = handleTopBack)

  val doseOptions = remember { listOf(1, 3, 5, 7, 10, 14, 21, 30) }
  val validDaysOptions = remember { listOf(0 to "Sin límite", 7 to "7 d", 15 to "15 d", 30 to "30 d", 60 to "60 d") }

  Box(
    modifier = Modifier.fillMaxSize().background(NightIndigoBg),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      ChakraTopBar(
        backLabel = if (isShowingQrOnly) "Volver" else "Atrás",
        backTestTag = "btn_rx_gen_back",
        onBack = handleTopBack,
      )

      if (isShowingQrOnly && displayedCode != null && qrBitmap != null) {
        val shareText =
          buildString {
            appendLine("🌙 *PLAN DIARIO · TUTA KILLA CHAKRAS*")
            appendLine("Consultante: $displayedPatient")
            appendLine("Tratamiento: $displayedTitle")
            appendLine("Sesiones incluidas: $displayedDoses")
            if (displayedValidDays > 0) appendLine("Vigencia: $displayedValidDays días")
            appendLine("Centro: ${therapistName.ifBlank { summary.therapistName }}")
            appendLine()
            appendLine("Código de activación:")
            append(displayedCode)
          }

        Column(
          modifier =
            Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(2.dp, SuccessEmerald),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "✅ PLAN QR LISTO",
                color = Color(0xFF14532D),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
              )
              Text(
                text = displayedPatient,
                color = Color(0xFF111827),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
              )
              Text(
                text =
                  "$displayedTitle · $displayedDoses sesiones" +
                    if (displayedValidDays > 0) " · Vigencia $displayedValidDays d" else " · Sin caducidad",
                color = Color(0xFF374151),
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
              )

              Surface(
                modifier =
                  Modifier
                    .size(250.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { fullscreenQrPayload = displayedCode to "$displayedPatient • $displayedTitle" },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(0xFF111111)),
              ) {
                Image(
                  bitmap = qrBitmap,
                  contentDescription = "Código QR del plan diario para $displayedPatient",
                  filterQuality = FilterQuality.None,
                  modifier = Modifier.fillMaxSize().padding(12.dp).testTag("img_rx_qr_code"),
                )
              }

              Text(
                text = "🔍 Toca el QR para ampliarlo en pantalla completa",
                color = Color(0xFF047857),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(displayedCode))
                    copiedToast = true
                  },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_rx_copiar"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.2.dp, DeepNightCard),
                ) {
                  Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = DeepNightCard, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(if (copiedToast) "Copiado" else "Copiar", color = DeepNightCard, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }

                Button(
                  onClick = {
                    val intent =
                      Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                      }
                    context.startActivity(Intent.createChooser(intent, "Compartir Plan Diario"))
                  },
                  modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_rx_compartir"),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = DeepNightCard),
                ) {
                  Icon(Icons.Rounded.Share, contentDescription = null, tint = MoonGold, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(5.dp))
                  Text("Compartir", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
              }

              Button(
                onClick = {
                  val waPhone = selectedClient?.normalizedWhatsAppPhone().orEmpty()
                  val url =
                    if (waPhone.isNotBlank()) "https://wa.me/$waPhone?text=${Uri.encode(shareText)}"
                    else "https://api.whatsapp.com/send?text=${Uri.encode(shareText)}"
                  runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_rx_whatsapp"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
              ) {
                Text(
                  text =
                    if (selectedClient != null && selectedClient.normalizedWhatsAppPhone().isNotBlank())
                      "📲 Enviar por WhatsApp a ${selectedClient.fullName.substringBefore(" ")}"
                    else "📲 Enviar plan por WhatsApp",
                  color = Color.White,
                  fontWeight = FontWeight.Black,
                  fontSize = 13.5.sp,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          OutlinedButton(
            onClick = handleTopBack,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_rx_volver_form"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, MoonGold.copy(alpha = 0.65f)),
          ) {
            Text(
              text = if (previewRecord != null) "Cerrar vista previa" else "Volver a editar / generar otro",
              color = MoonGold,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
      ) {
        // Header + Balance Card
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = DeepNightCard,
            border = BorderStroke(1.2.dp, MoonGold.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "📲 Plan Diario QR para Usuario",
                    color = MoonGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                  )
                  Text(
                    text = "Crea un código firmado offline con dosis controladas",
                    color = MutedLavender,
                    fontSize = 11.5.sp,
                  )
                }
                Surface(
                  shape = CircleShape,
                  color =
                    if (summary.creditsRemaining > 0) SuccessEmerald.copy(alpha = 0.2f)
                    else RecordCoral.copy(alpha = 0.2f),
                  border =
                    BorderStroke(
                      1.dp,
                      if (summary.creditsRemaining > 0) SuccessEmerald else RecordCoral,
                    ),
                ) {
                  Text(
                    text = "${summary.creditsRemaining} disp.",
                    color = if (summary.creditsRemaining > 0) Color(0xFF86EFAC) else Color(0xFFFECDD3),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Enviados: ${summary.totalSentCount} · Adquiridos: ${summary.totalAcquiredTreatments}",
                  color = CreamText,
                  fontSize = 11.5.sp,
                  modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                  onClick = {
                    onClearPackFeedback()
                    showPackDialog = true
                  },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("btn_rx_recargar_pack"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.7f)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AddCard,
                    contentDescription = null,
                    tint = MoonGold,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = "Recargar pack",
                    color = MoonGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }

        // Selected Treatment Summary OR Full Source Protocol Picker
        item {
          if (initialDraft.isLockedTreatment) {
            TutaSectionCard(title = "Tratamiento configurado") {
              TutaSummaryRow(label = "Protocolo", value = draft.title, valueColor = MoonGold)
              TutaSummaryRow(label = "Parámetros", value = draft.technicalSummary)
              if (draft.mantraText.isNotBlank()) {
                TutaSummaryRow(
                  label = "Mantra",
                  value = draft.mantraText.take(90),
                  valueColor = CreamText,
                )
              }
            }
          } else {
            TutaSectionCard(title = "1. Elige el tratamiento a prescribir") {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              PrescriptionSourceTab.entries.forEach { tab ->
                TutaOptionPill(
                  label = tab.label,
                  selected = activeTab == tab,
                  flashProgress = flash,
                  testTag = "rx_tab_${tab.name.lowercase()}",
                  onClick = {
                    activeTab = tab
                    previewRecord = null
                    draft = applySourceTabDefault(tab, draft)
                  },
                )
              }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (activeTab) {
              PrescriptionSourceTab.QUICK_BASE -> {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  SolfeggioCatalog.protocols.forEach { p ->
                    val isSelected = draft.title == p.title && draft.programType == RecommendedProgramType.CHAKRA
                    TutaOptionPill(
                      label = "${p.number}. ${p.emoji} ${p.title.substringBefore(" (").take(18)}",
                      selected = isSelected,
                      flashProgress = flash,
                      onClick = {
                        val style =
                          when (p.soundMode) {
                            SoundMode.PURE_TONE -> ChakraAudioStyle.PURE_SOLFEGGIO
                            SoundMode.BINAURAL -> ChakraAudioStyle.SOLFEGGIO_BINAURAL
                            SoundMode.EIGHT_D -> ChakraAudioStyle.SOLFEGGIO_8D
                          }
                        val preset =
                          BinauralWavePreset.entries.minByOrNull { kotlin.math.abs(it.beatHz - p.beatHz) }
                            ?: BinauralWavePreset.THETA
                        val speed =
                          when (p.orbitSpeed) {
                            com.example.model.OrbitSpeed.SLOW -> Spatial8DSpeed.SLOW
                            com.example.model.OrbitSpeed.HARMONIC -> Spatial8DSpeed.MEDIUM
                            com.example.model.OrbitSpeed.ACTIVE -> Spatial8DSpeed.DYNAMIC
                          }
                        draft =
                          draft.copy(
                            title = p.title,
                            programType =
                              if (p.isClassicSleepShortcut) RecommendedProgramType.TUTA_KILLA
                              else RecommendedProgramType.CHAKRA,
                            frequencyId =
                              if (p.isClassicSleepShortcut) "chakra_528"
                              else ChakraCatalog.findIdForHzOrNull(p.carrierHz) ?: "chakra_528",
                            customCarrierHz = if (p.isClassicSleepShortcut) 0.0 else p.carrierHz,
                            customBeatHz = if (style == ChakraAudioStyle.SOLFEGGIO_BINAURAL) p.beatHz else 0.0,
                            audioStyle = style,
                            binauralPreset = preset,
                            spatial8DSpeed = speed,
                            durationMinutes = p.durationMinutes,
                            mantraTitle = "Mantra del protocolo",
                            mantraText = p.mantra,
                            guidanceNote = p.consultantGuide.take(260),
                            lightColorHex = p.lightColorHex,
                            emoji = p.emoji,
                            multiPhaseSteps = emptyList(),
                          )
                      },
                    )
                  }
                }
              }
              PrescriptionSourceTab.VITAL_HARMONY -> {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  VitalJourneyMode.entries.forEach { mode ->
                    TutaOptionPill(
                      label = "${mode.emoji} ${mode.shortLabel}",
                      selected = draft.programType == RecommendedProgramType.VITAL_HARMONY && draft.vitalJourneyMode == mode,
                      flashProgress = flash,
                      onClick = {
                        draft =
                          draft.copy(
                            title = mode.title,
                            programType = RecommendedProgramType.VITAL_HARMONY,
                            vitalJourneyMode = mode,
                            customCarrierHz = 0.0,
                            durationMinutes = draft.durationMinutes.coerceIn(1, 5),
                          )
                      },
                    )
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Minutos por chakra:", color = MutedLavender, fontSize = 11.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOf(1, 2, 3, 5).forEach { m ->
                    TutaOptionPill(
                      label = "$m min",
                      selected = draft.durationMinutes == m,
                      flashProgress = flash,
                      onClick = { draft = draft.copy(durationMinutes = m) },
                    )
                  }
                }
              }
              PrescriptionSourceTab.CHAKRAS -> {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  ChakraCatalog.allFrequencies.forEach { freq ->
                    TutaOptionPill(
                      label = "${freq.hz} Hz · ${freq.spanishName}",
                      selected = draft.programType == RecommendedProgramType.CHAKRA && draft.frequencyId == freq.id && draft.customCarrierHz < 40.0,
                      leadingDotColor = freq.color,
                      flashProgress = flash,
                      onClick = {
                        draft =
                          draft.copy(
                            title = "${freq.hz} Hz • ${freq.spanishName}",
                            programType = RecommendedProgramType.CHAKRA,
                            frequencyId = freq.id,
                            customCarrierHz = 0.0,
                            customBeatHz = 0.0,
                            mantraTitle = "${freq.bijaMantra} · ${freq.hz} Hz",
                            mantraText = freq.defaultMantraText,
                            guidanceNote = freq.purpose.take(260),
                            lightColorHex = freq.hexColor,
                            emoji = freq.emoji,
                            multiPhaseSteps = emptyList(),
                          )
                      },
                    )
                  }
                }
              }
              PrescriptionSourceTab.TUTA_KILLA -> {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  SessionType.entries.forEach { sess ->
                    TutaOptionPill(
                      label = "${sess.emoji} ${sess.title}",
                      selected = draft.programType == RecommendedProgramType.TUTA_KILLA && draft.tutaKillaSession == sess,
                      flashProgress = flash,
                      onClick = {
                        draft =
                          draft.copy(
                            title = "${sess.title} (${sess.subtitle})",
                            programType = RecommendedProgramType.TUTA_KILLA,
                            tutaKillaSession = sess,
                            customCarrierHz = 0.0,
                            customBeatHz = 0.0,
                            durationMinutes = sess.durationMinutes,
                            emoji = sess.emoji,
                            multiPhaseSteps = emptyList(),
                          )
                      },
                    )
                  }
                }
              }
            }

            if (draft.programType != RecommendedProgramType.TUTA_KILLA) {
              HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
              Text("Modo de sonido:", color = MutedLavender, fontSize = 11.5.sp)
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TutaOptionPill(
                  label = "Puro",
                  selected = draft.audioStyle == ChakraAudioStyle.PURE_SOLFEGGIO,
                  flashProgress = flash,
                  onClick = { draft = draft.copy(audioStyle = ChakraAudioStyle.PURE_SOLFEGGIO) },
                )
                TutaOptionPill(
                  label = "Binaural",
                  selected = draft.audioStyle == ChakraAudioStyle.SOLFEGGIO_BINAURAL,
                  flashProgress = flash,
                  onClick = { draft = draft.copy(audioStyle = ChakraAudioStyle.SOLFEGGIO_BINAURAL) },
                )
                TutaOptionPill(
                  label = "8D 360°",
                  selected = draft.audioStyle == ChakraAudioStyle.SOLFEGGIO_8D,
                  flashProgress = flash,
                  onClick = { draft = draft.copy(audioStyle = ChakraAudioStyle.SOLFEGGIO_8D) },
                )
              }
            }
            }
          }
        }

        // Patient & Therapist Details
        item {
          TutaSectionCard(
            title =
              if (initialDraft.isLockedTreatment) "1. Datos del consultante y terapeuta"
              else "2. Datos del consultante y terapeuta",
          ) {
            if (clients.isNotEmpty()) {
              Text("Consultante registrado:", color = MutedLavender, fontSize = 11.5.sp)
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                TutaOptionPill(
                  label = "Manual",
                  selected = selectedClient == null,
                  flashProgress = flash,
                  onClick = { onSelectClient(null) },
                )
                clients.forEach { c ->
                  TutaOptionPill(
                    label = c.fullName.substringBefore(" "),
                    selected = selectedClient?.id == c.id,
                    flashProgress = flash,
                    onClick = { onSelectClient(c.id) },
                  )
                }
              }
            }

            OutlinedTextField(
              value = patientName,
              onValueChange = { patientName = it.take(28) },
              label = { Text("Nombre del consultante") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("input_rx_patient_name"),
              colors = darkFieldColors(),
            )
            OutlinedTextField(
              value = therapistName,
              onValueChange = { therapistName = it.take(36) },
              label = { Text("Tu nombre o centro terapéutico") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              colors = darkFieldColors(),
            )
            OutlinedTextField(
              value = therapistWa,
              onValueChange = { therapistWa = it.filter { ch -> ch.isDigit() || ch == '+' }.take(18) },
              label = { Text("Tu WhatsApp (opcional, ej. 59399...)") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              colors = darkFieldColors(),
            )
            OutlinedTextField(
              value = draft.guidanceNote,
              onValueChange = { draft = draft.copy(guidanceNote = it.take(260)) },
              label = { Text("Indicación breve (opcional)") },
              maxLines = 2,
              modifier = Modifier.fillMaxWidth(),
              colors = darkFieldColors(),
            )

            OutlinedButton(
              onClick = onOpenClientRegistry,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_rx_open_clients"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MoonAmber.copy(alpha = 0.55f)),
            ) {
              Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = MoonGoldWarm, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Abrir Registro de Consultantes", color = MoonGoldWarm, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
          }
        }

        // Doses & Validity + Generate Button
        item {
          TutaSectionCard(
            title =
              if (initialDraft.isLockedTreatment) "2. Dosis, vigencia y generación"
              else "3. Dosis, vigencia y generación",
          ) {
            Text("Sesiones autorizadas:", color = MutedLavender, fontSize = 11.5.sp)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              doseOptions.forEach { d ->
                TutaOptionPill(
                  label = "$d",
                  selected = draft.totalDoses == d,
                  flashProgress = flash,
                  onClick = { draft = draft.copy(totalDoses = d) },
                )
              }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Vigencia en días:", color = MutedLavender, fontSize = 11.5.sp)
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              validDaysOptions.forEach { (days, label) ->
                TutaOptionPill(
                  label = label,
                  selected = draft.validDays == days,
                  flashProgress = flash,
                  onClick = { draft = draft.copy(validDays = days) },
                )
              }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            TutaSummaryRow(label = "Protocolo", value = draft.title, valueColor = MoonGold)
            TutaSummaryRow(label = "Resumen", value = draft.technicalSummary)
            TutaSummaryRow(
              label = "Control",
              value = "${draft.totalDoses} sesiones" + if (draft.validDays > 0) " • ${draft.validDays} d" else " • Sin límite",
              valueColor = Color(0xFF86EFAC),
            )

            if (issueResult is IssuePrescriptionResult.InsufficientCredits) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = RecordCoral.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RecordCoral),
              ) {
                Text(
                  text = issueResult.message,
                  color = Color(0xFFFECDD3),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }

            Button(
              onClick = {
                previewRecord = null
                copiedToast = false
                onUpdateTherapistProfile(therapistName, therapistWa)
                onIssuePrescription(
                  draft.copy(
                    patientName = patientName.trim(),
                    therapistName = therapistName.trim(),
                    therapistWhatsapp = therapistWa.filter { it.isDigit() },
                  )
                )
              },
              modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("btn_generar_plan_qr"),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
            ) {
              Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  if (summary.creditsRemaining > 0) "Generar Plan Diario QR (usa 1 envío)"
                  else "Saldo agotado · Recargar pack",
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Black,
              )
            }
          }
        }

        // Issued History
        if (summary.history.isNotEmpty()) {
          item {
            Text(
              text = "📋 Historial de planes emitidos (${summary.history.size})",
              color = MoonGold,
              fontSize = 14.sp,
              fontWeight = FontWeight.ExtraBold,
              modifier = Modifier.padding(top = 4.dp),
            )
          }
          items(summary.history, key = { it.rxId }) { rec ->
            val dateStr =
              remember(rec.createdAtMs) {
                runCatching {
                  SimpleDateFormat("dd/MM HH:mm", Locale("es", "ES")).format(Date(rec.createdAtMs))
                }.getOrDefault("")
              }
            Surface(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable {
                    copiedToast = false
                    onClearIssueResult()
                    previewRecord = rec
                  },
              shape = RoundedCornerShape(14.dp),
              color = SlateCardSurface,
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${rec.patientName} • #${rec.rxId}",
                    color = MoonGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${rec.title} · ${rec.totalDoses} ses. · $dateStr",
                    color = CreamText,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = "Ver QR",
                  color = Color(0xFF86EFAC),
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Black,
                )
              }
            }
          }
        }
      }
      }
    }
  }

  if (showPackDialog) {
    PackRechargeDialog(
      deviceCode = deviceCode,
      currentCredits = summary.creditsRemaining,
      whatsappNumber = whatsappAdminNumber,
      feedback = packFeedback,
      onRedeemCode = onRedeemPackCode,
      onClearFeedback = onClearPackFeedback,
      onDismiss = { showPackDialog = false },
    )
  }

  fullscreenQrPayload?.let { (code, label) ->
    val bigBmp = remember(code) { generatePrescriptionQrBitmap(code, sizePx = 1024) }
    if (bigBmp != null) {
      Dialog(
        onDismissRequest = { fullscreenQrPayload = null },
        properties = DialogProperties(usePlatformDefaultWidth = false),
      ) {
        Surface(
          modifier = Modifier.fillMaxSize().clickable { fullscreenQrPayload = null },
          color = Color.White,
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(text = label, color = Color.Black, fontSize = 17.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Image(
              bitmap = bigBmp,
              contentDescription = "QR ampliado",
              filterQuality = FilterQuality.None,
              modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = { fullscreenQrPayload = null },
              colors = ButtonDefaults.buttonColors(containerColor = DeepNightCard),
            ) {
              Text("Cerrar", color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

private fun applySourceTabDefault(tab: PrescriptionSourceTab, current: PatientPrescription): PatientPrescription =
  when (tab) {
    PrescriptionSourceTab.QUICK_BASE -> {
      val first = SolfeggioCatalog.protocols.first()
      current.copy(
        title = first.title,
        programType = RecommendedProgramType.CHAKRA,
        frequencyId = ChakraCatalog.findIdForHzOrNull(first.carrierHz) ?: "solfeggio_174",
        customCarrierHz = first.carrierHz,
        customBeatHz = first.beatHz,
        audioStyle = ChakraAudioStyle.SOLFEGGIO_BINAURAL,
        binauralPreset = BinauralWavePreset.DELTA,
        durationMinutes = first.durationMinutes,
        mantraTitle = "Mantra del protocolo",
        mantraText = first.mantra,
        guidanceNote = first.consultantGuide.take(260),
        lightColorHex = first.lightColorHex,
        emoji = first.emoji,
        multiPhaseSteps = emptyList(),
      )
    }
    PrescriptionSourceTab.VITAL_HARMONY ->
      current.copy(
        title = VitalJourneyMode.SEVEN_CHAKRAS_ASC.title,
        programType = RecommendedProgramType.VITAL_HARMONY,
        vitalJourneyMode = VitalJourneyMode.SEVEN_CHAKRAS_ASC,
        customCarrierHz = 0.0,
        customBeatHz = 0.0,
        durationMinutes = 2,
        emoji = VitalJourneyMode.SEVEN_CHAKRAS_ASC.emoji,
        multiPhaseSteps = emptyList(),
      )
    PrescriptionSourceTab.CHAKRAS -> {
      val f = ChakraCatalog.findById("chakra_528")
      current.copy(
        title = "${f.hz} Hz • ${f.spanishName}",
        programType = RecommendedProgramType.CHAKRA,
        frequencyId = f.id,
        customCarrierHz = 0.0,
        customBeatHz = 0.0,
        durationMinutes = 10,
        mantraTitle = "${f.bijaMantra} · ${f.hz} Hz",
        mantraText = f.defaultMantraText,
        guidanceNote = f.purpose.take(260),
        lightColorHex = f.hexColor,
        emoji = f.emoji,
        multiPhaseSteps = emptyList(),
      )
    }
    PrescriptionSourceTab.TUTA_KILLA ->
      current.copy(
        title = "${SessionType.SUENIO.title} (${SessionType.SUENIO.subtitle})",
        programType = RecommendedProgramType.TUTA_KILLA,
        tutaKillaSession = SessionType.SUENIO,
        customCarrierHz = 0.0,
        customBeatHz = 0.0,
        durationMinutes = SessionType.SUENIO.durationMinutes,
        emoji = SessionType.SUENIO.emoji,
        multiPhaseSteps = emptyList(),
      )
  }

@Composable
private fun darkFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = MoonGold,
    unfocusedBorderColor = Color.White.copy(alpha = 0.24f),
    focusedLabelColor = MoonGold,
    unfocusedLabelColor = MutedLavender,
  )
