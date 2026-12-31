package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.licensing.LicensePlan
import com.example.model.BinauralWavePreset
import com.example.model.ChakraAudioStyle
import com.example.model.PatientPrescription
import com.example.model.PlaybackMode
import com.example.model.PrescriptionSourceTab
import com.example.model.RecommendedProgramType
import com.example.model.SoundMode
import com.example.model.Spatial8DSpeed
import com.example.ui.AudioKind
import com.example.ui.ChakraViewModel
import com.example.ui.ClientViewModel
import com.example.ui.ProtocolSessionViewModel
import com.example.ui.ProtocolVoiceStudioViewModel
import com.example.ui.TherapeuticAiViewModel
import com.example.ui.TutaKillaViewModel
import com.example.ui.components.FloatingBackTab
import com.example.ui.screens.ActiveSessionScreen
import com.example.ui.screens.AsistenteTerapeuticoScreen
import com.example.ui.screens.ChakraConfigScreen
import com.example.ui.screens.ChakraExplorerScreen
import com.example.ui.screens.ClientRegistryScreen
import com.example.ui.screens.CustomFrequencyScreen
import com.example.ui.screens.DayDetailRecordingScreen
import com.example.ui.screens.InfoScreen
import com.example.ui.screens.InicioFinScreen
import com.example.ui.screens.LicenseScreen
import com.example.ui.screens.MantraDetailStudioScreen
import com.example.ui.screens.MantraHubScreen
import com.example.ui.screens.PatientPlanDraft
import com.example.ui.screens.PatientPlanGeneratorScreen
import com.example.ui.screens.PortadaScreen
import com.example.ui.screens.PresetsScreen
import com.example.ui.screens.ProtocolSessionScreen
import com.example.ui.screens.ProtocolVoiceRecordingScreen
import com.example.ui.screens.QrTestScreen
import com.example.ui.screens.RecordingScreen
import com.example.ui.screens.SessionSelectScreen
import com.example.ui.screens.VitalHarmonyScreen
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.TutaKillaTheme
import kotlinx.coroutines.delay

object TutaKillaRoutes {
  const val PORTADA = "portada"
  const val SESSION_SELECT = "session_select"
  const val RECORDING = "recording"
  const val DAY_RECORDING = "day_recording"
  const val INFO = "info"
  const val INICIO_FIN = "inicio_fin"
  const val QR_TEST = "qr_test"
  const val QUICK_TESTS = "quick_tests"
  const val ACTIVE_SESSION = "active_session"
  const val LICENSE = "license"
  const val PRESETS = "presets"
  const val CUSTOM_FREQ = "custom_freq"
  const val PROTOCOL_SESSION = "protocol_session"
  const val PROTOCOL_RECORDING = "protocol_recording"
  const val THERAPEUTIC_AI = "therapeutic_ai"
  const val VITAL_HARMONY = "vital_harmony"
  const val CHAKRA_EXPLORER = "chakra_explorer"
  const val CHAKRA_CONFIG = "chakra_config"
  const val MANTRA_HUB = "mantra_hub"
  const val MANTRA_STUDIO = "mantra_studio"
  const val CLIENT_REGISTRY = "client_registry"
  const val PATIENT_PLAN_QR = "patient_plan_qr"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent {
      TutaKillaTheme {
        TutaKillaApp()
      }
    }
  }
}

@Composable
fun TutaKillaApp(
  viewModel: TutaKillaViewModel = viewModel(),
  protocolViewModel: ProtocolSessionViewModel = viewModel(),
  protocolVoiceViewModel: ProtocolVoiceStudioViewModel = viewModel(),
  chakraViewModel: ChakraViewModel = viewModel(),
  clientViewModel: ClientViewModel = viewModel(),
  therapeuticAiViewModel: TherapeuticAiViewModel = viewModel(),
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
  val voiceDays by viewModel.voiceDays.collectAsStateWithLifecycle()
  val musicDays by viewModel.musicDays.collectAsStateWithLifecycle()
  val previewState by viewModel.previewState.collectAsStateWithLifecycle()
  val studioState by viewModel.studioState.collectAsStateWithLifecycle()
  val therapyState by viewModel.therapyState.collectAsStateWithLifecycle()
  val qrTestUrl by viewModel.qrTestUrl.collectAsStateWithLifecycle()
  val voiceIntervalSeconds by viewModel.voiceIntervalSeconds.collectAsStateWithLifecycle()
  val licenseStatus by viewModel.licenseStatus.collectAsStateWithLifecycle()
  val therapistSummary by viewModel.therapistSummary.collectAsStateWithLifecycle()
  val packFeedback by viewModel.packFeedback.collectAsStateWithLifecycle()
  val lastIssueResult by viewModel.lastIssueResult.collectAsStateWithLifecycle()
  val remoteConfig by viewModel.remoteConfig.collectAsStateWithLifecycle()
  val remoteConfigFeedback by viewModel.remoteConfigFeedback.collectAsStateWithLifecycle()
  val isRefreshingRemoteConfig by viewModel.isRefreshingRemoteConfig.collectAsStateWithLifecycle()
  val activationFeedback by viewModel.activationFeedback.collectAsStateWithLifecycle()
  val updateResult by viewModel.updateResult.collectAsStateWithLifecycle()
  val userBanner by viewModel.userBanner.collectAsStateWithLifecycle()
  val customGenState by protocolViewModel.customState.collectAsStateWithLifecycle()
  val protocolSessionState by protocolViewModel.sessionState.collectAsStateWithLifecycle()
  val protocolVoiceState by protocolVoiceViewModel.state.collectAsStateWithLifecycle()
  val isPlayingSessionPreview by viewModel.isPlayingSessionPreview.collectAsStateWithLifecycle()
  val vitalConfig by chakraViewModel.vitalConfig.collectAsStateWithLifecycle()
  val chakraConfig by chakraViewModel.chakraConfig.collectAsStateWithLifecycle()
  val customMantras by chakraViewModel.customMantras.collectAsStateWithLifecycle()
  val mantraVoiceSet by chakraViewModel.mantraVoiceSet.collectAsStateWithLifecycle()
  val mantraMusicSet by chakraViewModel.mantraMusicSet.collectAsStateWithLifecycle()
  val introVoiceEnabled by chakraViewModel.introVoiceEnabled.collectAsStateWithLifecycle()
  val introVoiceState by chakraViewModel.introVoiceState.collectAsStateWithLifecycle()
  val hasCustomIntroAudio by chakraViewModel.hasCustomIntroAudio.collectAsStateWithLifecycle()
  val chakraPreviewState by chakraViewModel.previewState.collectAsStateWithLifecycle()
  val chakraSoundPreviewState by chakraViewModel.soundPreviewState.collectAsStateWithLifecycle()
  val chakraStudioState by chakraViewModel.studioState.collectAsStateWithLifecycle()
  val chakraFeedbackBanner by chakraViewModel.feedbackBanner.collectAsStateWithLifecycle()
  val registeredClients by clientViewModel.clients.collectAsStateWithLifecycle()
  val selectedClientId by clientViewModel.selectedClientId.collectAsStateWithLifecycle()
  val clientSearchQuery by clientViewModel.searchQuery.collectAsStateWithLifecycle()
  val recommendedPlanHint by clientViewModel.recommendedPlanHint.collectAsStateWithLifecycle()
  val clientFeedbackBanner by clientViewModel.feedbackBanner.collectAsStateWithLifecycle()
  val therapeuticAiState by therapeuticAiViewModel.uiState.collectAsStateWithLifecycle()
  var initialLicensePlan by remember { mutableStateOf(LicensePlan.PRO) }
  var patientPlanDraft by remember { mutableStateOf(PatientPlanDraft()) }

  LaunchedEffect(Unit) {
    viewModel.refreshLicenseStatus()
    viewModel.refreshRemoteConfig(silent = true)
  }

  LaunchedEffect(userBanner) {
    if (userBanner != null) {
      delay(3000L)
      viewModel.clearBanner()
    }
  }

  LaunchedEffect(chakraFeedbackBanner) {
    if (chakraFeedbackBanner != null) {
      delay(3000L)
      chakraViewModel.clearBanner()
    }
  }

  LaunchedEffect(clientFeedbackBanner) {
    if (clientFeedbackBanner != null) {
      delay(3000L)
      clientViewModel.clearBanner()
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    NavHost(
      navController = navController,
      startDestination = TutaKillaRoutes.PORTADA,
    ) {
    composable(TutaKillaRoutes.PORTADA) {
      PortadaScreen(
        licenseStatus = licenseStatus,
        remoteConfig = remoteConfig,
        onSelectSession = { session ->
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            protocolViewModel.stopAll()
            viewModel.selectSession(session)
            navController.navigate(TutaKillaRoutes.SESSION_SELECT)
          } else {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onOpenPresets = {
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            navController.navigate(TutaKillaRoutes.PRESETS)
          } else {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onOpenCustomFrequency = {
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            viewModel.stopPreviewPlayback()
            navController.navigate(TutaKillaRoutes.CUSTOM_FREQ)
          } else {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onOpenTherapeuticAi = {
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            viewModel.stopPreviewPlayback()
            navController.navigate(TutaKillaRoutes.THERAPEUTIC_AI)
          } else {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onOpenVitalHarmony = {
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            viewModel.stopPreviewPlayback()
            protocolViewModel.stopPreview()
            chakraViewModel.refreshAllMantraStatuses()
            navController.navigate(TutaKillaRoutes.VITAL_HARMONY)
          } else {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onOpenChakraExplorer = {
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            viewModel.stopPreviewPlayback()
            protocolViewModel.stopPreview()
            chakraViewModel.refreshAllMantraStatuses()
            navController.navigate(TutaKillaRoutes.CHAKRA_EXPLORER)
          } else {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onOpenMantraHub = {
          viewModel.stopPreviewPlayback()
          protocolViewModel.stopPreview()
          chakraViewModel.refreshAllMantraStatuses()
          navController.navigate(TutaKillaRoutes.MANTRA_HUB)
        },
        onOpenClientRegistry = {
          viewModel.stopPreviewPlayback()
          protocolViewModel.stopPreview()
          navController.navigate(TutaKillaRoutes.CLIENT_REGISTRY)
        },
        onOpenInfo = {
          navController.navigate(TutaKillaRoutes.INFO)
        },
        onOpenInicioFin = {
          navController.navigate(TutaKillaRoutes.INICIO_FIN)
        },
        onOpenTests = {
          navController.navigate(TutaKillaRoutes.QUICK_TESTS)
        },
        onOpenQrTest = {
          navController.navigate(TutaKillaRoutes.QR_TEST)
        },
        onOpenLicense = {
          viewModel.refreshLicenseStatus()
          initialLicensePlan = LicensePlan.PRO
          navController.navigate(TutaKillaRoutes.LICENSE)
        },
      )
    }

    composable(TutaKillaRoutes.THERAPEUTIC_AI) {
      LaunchedEffect(customGenState.feedbackMessage) {
        if (customGenState.feedbackMessage != null) {
          delay(2800L)
          protocolViewModel.clearCustomFeedback()
        }
      }
      AsistenteTerapeuticoScreen(
        aiState = therapeuticAiState,
        savedTreatments = customGenState.favorites,
        feedbackMessage = customGenState.feedbackMessage,
        onSendQuery = { therapeuticAiViewModel.sendQuery(it) },
        onToggleCloudMode = { therapeuticAiViewModel.setUseCloudAi(it) },
        onRetryLastOffline = { therapeuticAiViewModel.runOfflineFallbackFor(it) },
        onDismissError = { therapeuticAiViewModel.dismissError() },
        onBack = { navController.popBackStack() },
        onLoadProtocolAndRecord = { protocol, mantra ->
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          protocolViewModel.loadTreatmentProtocol(protocol)
          protocolViewModel.updateLoadedMantra(mantra)
          navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
        },
        onSaveAiTreatment = { protocol, mantra, name ->
          protocolViewModel.saveAiProtocolAsFavorite(protocol, mantra, name)
        },
        onLoadSavedTreatment = { preset ->
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          protocolViewModel.loadSavedTreatment(preset)
          navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
        },
        onDeleteSavedTreatment = { id ->
          protocolViewModel.deleteFavorite(id)
        },
      )
    }

    composable(TutaKillaRoutes.SESSION_SELECT) {
      val todayIndex = com.example.model.TutaKillaAffirmations.todayDayIndex()
      val hasTodayVoice = voiceDays.getOrNull(todayIndex) == true
      val hasAvailableMusic = musicDays.any { it }
      val isPlayingVoicePreview =
        previewState.playingKind == com.example.ui.AudioKind.VOICE &&
          previewState.playingDayIndex != null
      val isPlayingMusicPreview =
        previewState.playingKind == com.example.ui.AudioKind.MUSIC &&
          previewState.playingDayIndex != null
      SessionSelectScreen(
        sessionType = activeSession,
        canUseVoice = licenseStatus.canUseVoice,
        hasTodayVoice = hasTodayVoice,
        hasAvailableMusic = hasAvailableMusic,
        isPlayingVoicePreview = isPlayingVoicePreview,
        isPlayingMusicPreview = isPlayingMusicPreview,
        isPlayingSoundPreview = isPlayingSessionPreview,
        previewProgress = previewState.progress,
        voiceIntervalSeconds = voiceIntervalSeconds,
        onVoiceIntervalChange = { viewModel.setVoiceIntervalSeconds(it) },
        onBackToPortada = {
          viewModel.stopPreviewPlayback()
          navController.popBackStack(TutaKillaRoutes.PORTADA, inclusive = false)
        },
        onOpenRecording = {
          viewModel.stopPreviewPlayback()
          viewModel.refreshWeekStatus()
          navController.navigate(TutaKillaRoutes.RECORDING)
        },
        onOpenQrTest = {
          viewModel.stopPreviewPlayback()
          viewModel.clearLastIssueResult()
          patientPlanDraft =
            PatientPlanDraft(
              sourceTab = PrescriptionSourceTab.TUTA_KILLA,
              isLockedTreatment = true,
              prescription =
                PatientPrescription(
                  rxId = "",
                  patientName = registeredClients.firstOrNull { it.id == selectedClientId }?.fullName.orEmpty(),
                  therapistName = therapistSummary.therapistName,
                  therapistWhatsapp = therapistSummary.therapistWhatsapp,
                  title = "${activeSession.title} (${activeSession.subtitle})",
                  programType = RecommendedProgramType.TUTA_KILLA,
                  tutaKillaSession = activeSession,
                  durationMinutes = activeSession.durationMinutes,
                  emoji = activeSession.emoji,
                  mantraTitle = "Mantra del día",
                  mantraText = com.example.model.TutaKillaAffirmations.forToday(activeSession).text,
                  totalDoses = 7,
                  validDays = 15,
                ),
            )
          navController.navigate(TutaKillaRoutes.PATIENT_PLAN_QR)
        },
        onUpgradeToPro = {
          viewModel.stopPreviewPlayback()
          initialLicensePlan = LicensePlan.PRO
          navController.navigate(TutaKillaRoutes.LICENSE)
        },
        onToggleVoicePreview = { viewModel.toggleTodayVoicePreview() },
        onToggleMusicPreview = { viewModel.toggleAvailableMusicPreview() },
        onToggleSoundPreview = { viewModel.toggleSessionSoundPreview(activeSession) },
        onStartSession = { mode ->
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseSessions) {
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            viewModel.startTherapySession(activeSession, mode, isTestMode = false)
            navController.navigate(TutaKillaRoutes.ACTIVE_SESSION)
          }
        },
      )
    }

    composable(TutaKillaRoutes.RECORDING) {
      RecordingScreen(
        sessionType = activeSession,
        voiceDays = voiceDays,
        musicDays = musicDays,
        onBack = {
          navController.popBackStack()
        },
        onSelectDay = { dayIndex ->
          viewModel.openRecordingStudio(dayIndex)
          navController.navigate(TutaKillaRoutes.DAY_RECORDING)
        },
      )
    }

    composable(TutaKillaRoutes.DAY_RECORDING) {
      val dayIdx = studioState.dayIndex.coerceIn(0, 6)
      DayDetailRecordingScreen(
        sessionType = activeSession,
        studioState = studioState,
        hasVoice = voiceDays.getOrNull(dayIdx) == true,
        hasMusic = musicDays.getOrNull(dayIdx) == true,
        previewState = previewState,
        onBackToDays = {
          viewModel.closeRecordingStudio()
          navController.popBackStack()
        },
        onSwitchDay = { newDay -> viewModel.openRecordingStudio(newDay) },
        onStartRecording = { viewModel.startInAppRecording() },
        onStopAndSaveRecording = { viewModel.stopAndSaveInAppRecording() },
        onCancelRecording = { viewModel.cancelActiveRecording() },
        onToggleVoicePreview = { viewModel.toggleStudioPreview() },
        onImportAudio = { kind, uri -> viewModel.importAudioForDay(dayIdx, kind, uri) },
        onDeleteAudio = { kind -> viewModel.deleteAudioForDay(dayIdx, kind) },
        onToggleMusicPreview = { viewModel.toggleCardPreview(dayIdx, AudioKind.MUSIC) },
        onPermissionResult = { granted, permanentlyDenied ->
          if (!granted) {
            viewModel.showMicrophonePermissionHelp(permanentlyDenied)
          }
        },
        onPermissionGrantedOnResume = {
          viewModel.dismissPermissionHelp()
          viewModel.startInAppRecording()
        },
      )
    }

    composable(TutaKillaRoutes.INFO) {
      InfoScreen(
        onBackToPortada = {
          navController.popBackStack(TutaKillaRoutes.PORTADA, inclusive = false)
        }
      )
    }

    composable(TutaKillaRoutes.INICIO_FIN) {
      val activity = LocalContext.current as? ComponentActivity
      InicioFinScreen(
        onOpenInfo = {
          navController.navigate(TutaKillaRoutes.INFO)
        },
        onOpenTests = {
          navController.navigate(TutaKillaRoutes.QUICK_TESTS)
        },
        onBack = {
          navController.popBackStack(TutaKillaRoutes.PORTADA, inclusive = false)
        },
        onExitApp = {
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          activity?.finish()
        },
      )
    }

    composable(TutaKillaRoutes.QR_TEST) {
      val selectedClient =
        remember(selectedClientId, registeredClients) {
          registeredClients.firstOrNull { it.id == selectedClientId }
        }
      QrTestScreen(
        qrUrl = qrTestUrl,
        onUrlChange = { viewModel.updateQrTestUrl(it) },
        onStartQuickSessionTest = { sessionType ->
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            viewModel.startTherapySession(sessionType, PlaybackMode.SCREEN_ONLY, isTestMode = true)
            navController.navigate(TutaKillaRoutes.ACTIVE_SESSION)
          } else {
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onBack = { navController.popBackStack() },
        initialFocusTests = false,
        selectedClient = selectedClient,
        clients = registeredClients,
        recommendedPlanHint = recommendedPlanHint,
        onSelectClient = { clientViewModel.selectClient(it) },
        onOpenClientRegistry = {
          navController.navigate(TutaKillaRoutes.CLIENT_REGISTRY)
        },
      )
    }

    composable(TutaKillaRoutes.QUICK_TESTS) {
      QrTestScreen(
        qrUrl = qrTestUrl,
        onUrlChange = { viewModel.updateQrTestUrl(it) },
        onStartQuickSessionTest = { sessionType ->
          viewModel.refreshLicenseStatus()
          if (viewModel.licenseStatus.value.canUseSessions) {
            viewModel.startTherapySession(sessionType, PlaybackMode.SCREEN_ONLY, isTestMode = true)
            navController.navigate(TutaKillaRoutes.ACTIVE_SESSION)
          } else {
            navController.navigate(TutaKillaRoutes.LICENSE)
          }
        },
        onBack = { navController.popBackStack() },
        initialFocusTests = true,
      )
    }

    composable(TutaKillaRoutes.LICENSE) {
      LicenseScreen(
        licenseStatus = licenseStatus,
        remoteConfig = remoteConfig,
        remoteConfigFeedback = remoteConfigFeedback,
        isRefreshingRemoteConfig = isRefreshingRemoteConfig,
        activationFeedback = activationFeedback,
        therapistSummary = therapistSummary,
        packFeedback = packFeedback,
        updateResult = updateResult,
        initialSelectedPlan = initialLicensePlan,
        onActivateCode = { viewModel.activateLicenseCode(it) },
        onRedeemPackCode = { viewModel.redeemPackCode(it) },
        onClearPackFeedback = { viewModel.clearPackFeedback() },
        onOpenPatientPlanQr = {
          viewModel.clearLastIssueResult()
          patientPlanDraft = PatientPlanDraft(isLockedTreatment = false)
          navController.navigate(TutaKillaRoutes.PATIENT_PLAN_QR)
        },
        onCheckUpdates = { viewModel.checkForUpdates() },
        onClearFeedback = { viewModel.clearActivationFeedback() },
        onBack = {
          viewModel.clearActivationFeedback()
          viewModel.clearPackFeedback()
          navController.popBackStack(TutaKillaRoutes.PORTADA, inclusive = false)
        },
      )
    }

    composable(TutaKillaRoutes.ACTIVE_SESSION) {
      ActiveSessionScreen(
        state = therapyState,
        onPause = { viewModel.pauseTherapySession() },
        onResume = { viewModel.resumeTherapySession() },
        onExit = {
          viewModel.stopTherapySession()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.PRESETS) {
      PresetsScreen(
        savedTreatments = customGenState.favorites,
        onBack = { navController.popBackStack() },
        onSelectProtocol = { protocol ->
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseSessions) {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else if (protocol.isClassicSleepShortcut) {
            protocolViewModel.stopAll()
            viewModel.selectSession(com.example.model.SessionType.SUENIO)
            navController.navigate(TutaKillaRoutes.SESSION_SELECT)
          } else {
            viewModel.stopTherapySession()
            viewModel.stopPreviewPlayback()
            protocolViewModel.loadTreatmentProtocol(protocol)
            navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
          }
        },
        onSelectSavedTreatment = { preset ->
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseSessions) {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            viewModel.stopTherapySession()
            viewModel.stopPreviewPlayback()
            protocolViewModel.loadSavedTreatment(preset)
            navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
          }
        },
        onDeleteSavedTreatment = { protocolViewModel.deleteFavorite(it) },
      )
    }

    composable(TutaKillaRoutes.CUSTOM_FREQ) {
      LaunchedEffect(Unit) {
        protocolViewModel.refreshCustomVoiceStatus()
      }
      LaunchedEffect(customGenState.feedbackMessage) {
        if (customGenState.feedbackMessage != null) {
          delay(2800L)
          protocolViewModel.clearCustomFeedback()
        }
      }
      CustomFrequencyScreen(
        state = customGenState,
        canUseVoiceOption = customGenState.hasVoice || protocolViewModel.hasTodayVoiceAvailable(),
        onCarrierSliderChange = { protocolViewModel.updateCarrierFromSlider(it) },
        onCarrierTextChange = { protocolViewModel.updateCarrierFromText(it) },
        onQuickTabSelect = { protocolViewModel.selectQuickTab(it) },
        onSoundModeSelect = { protocolViewModel.selectSoundMode(it) },
        onBeatHzSelect = { protocolViewModel.selectBeatHz(it) },
        onOrbitSpeedSelect = { protocolViewModel.selectOrbitSpeed(it) },
        onDurationSelect = { protocolViewModel.selectDurationMinutes(it) },
        onLightSelect = { protocolViewModel.selectLightOption(it) },
        onVoiceToggle = { protocolViewModel.setCustomUseRecordedVoice(it) },
        onPreviewToggle = {
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          protocolViewModel.togglePreview(protocolViewModel.buildConfigFromCustomState())
        },
        onStartSession = {
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseSessions) {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            viewModel.stopTherapySession()
            viewModel.stopPreviewPlayback()
            protocolViewModel.startSession(protocolViewModel.buildConfigFromCustomState())
            navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
          }
        },
        onSaveFavorite = { protocolViewModel.saveCurrentAsFavorite(it) },
        onApplyFavorite = { protocolViewModel.applyFavorite(it) },
        onDeleteFavorite = { protocolViewModel.deleteFavorite(it) },
        onOpenSavedAiTreatment = { preset ->
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          protocolViewModel.loadSavedTreatment(preset)
          navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
        },
        onOpenRecordVoice = {
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseVoice) {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            protocolViewModel.stopPreview()
            protocolVoiceViewModel.openForProtocol(
              protocolId = "custom_frequency",
              title = "Frecuencia Personalizada",
              emoji = "🎛️",
              mantra = "Respiro lento y permito que esta vibración me acompañe en calma y bienestar.",
            )
            navController.navigate(TutaKillaRoutes.PROTOCOL_RECORDING)
          }
        },
        onToggleVoicePreview = { protocolViewModel.toggleCustomVoicePreview() },
        canSendToPatient = licenseStatus.canUseSessions,
        onSendToPatient = {
          protocolViewModel.stopPreview()
          viewModel.clearLastIssueResult()
          val style =
            when (customGenState.soundMode) {
              SoundMode.PURE_TONE -> ChakraAudioStyle.PURE_SOLFEGGIO
              SoundMode.BINAURAL -> ChakraAudioStyle.SOLFEGGIO_BINAURAL
              SoundMode.EIGHT_D -> ChakraAudioStyle.SOLFEGGIO_8D
            }
          val preset =
            BinauralWavePreset.entries.minByOrNull { kotlin.math.abs(it.beatHz - customGenState.beatHz) }
              ?: BinauralWavePreset.THETA
          val speed =
            when (customGenState.orbitSpeed) {
              com.example.model.OrbitSpeed.SLOW -> Spatial8DSpeed.SLOW
              com.example.model.OrbitSpeed.HARMONIC -> Spatial8DSpeed.MEDIUM
              com.example.model.OrbitSpeed.ACTIVE -> Spatial8DSpeed.DYNAMIC
            }
          val selectedLight =
            com.example.model.SolfeggioCatalog.customLightColors.firstOrNull {
              it.key == customGenState.selectedLightKey
            }
          patientPlanDraft =
            PatientPlanDraft(
              sourceTab = PrescriptionSourceTab.QUICK_BASE,
              isLockedTreatment = true,
              prescription =
                PatientPrescription(
                  rxId = "",
                  patientName = registeredClients.firstOrNull { it.id == selectedClientId }?.fullName.orEmpty(),
                  therapistName = therapistSummary.therapistName,
                  therapistWhatsapp = therapistSummary.therapistWhatsapp,
                  title = "Frecuencia ${com.example.model.formatHz(customGenState.carrierHz)} Hz",
                  programType = RecommendedProgramType.CHAKRA,
                  frequencyId = com.example.model.ChakraCatalog.findIdForHzOrNull(customGenState.carrierHz) ?: "chakra_528",
                  customCarrierHz = customGenState.carrierHz,
                  customBeatHz = if (style == ChakraAudioStyle.SOLFEGGIO_BINAURAL) customGenState.beatHz else 0.0,
                  audioStyle = style,
                  binauralPreset = preset,
                  spatial8DSpeed = speed,
                  durationMinutes = customGenState.durationMinutes,
                  mantraTitle = "Decreto de sesión",
                  mantraText = "Respiro lento y permito que esta vibración me acompañe en calma y bienestar.",
                  guidanceNote = style.subtitle.take(260),
                  lightColorHex = selectedLight?.hex.orEmpty(),
                  emoji = "🎛️",
                  totalDoses = 7,
                  validDays = 15,
                ),
            )
          navController.navigate(TutaKillaRoutes.PATIENT_PLAN_QR)
        },
        onBack = {
          protocolViewModel.stopPreview()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.PROTOCOL_SESSION) {
      LaunchedEffect(Unit) {
        protocolViewModel.refreshProtocolVoiceStatus()
      }
      LaunchedEffect(customGenState.feedbackMessage) {
        if (customGenState.feedbackMessage != null) {
          delay(2800L)
          protocolViewModel.clearCustomFeedback()
        }
      }
      ProtocolSessionScreen(
        state = protocolSessionState,
        canUseVoiceOption = protocolViewModel.hasTodayVoiceAvailable(),
        onDurationChange = { protocolViewModel.updateLoadedDuration(it) },
        onVoiceToggle = { protocolViewModel.updateLoadedVoiceToggle(it) },
        onOpenRecordVoice = {
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseVoice) {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            protocolSessionState.config?.let { cfg ->
              protocolViewModel.stopPreview()
              protocolVoiceViewModel.openForProtocol(
                protocolId = cfg.protocolId,
                title = cfg.title,
                emoji = cfg.emoji,
                mantra = cfg.affirmationText,
              )
              navController.navigate(TutaKillaRoutes.PROTOCOL_RECORDING)
            }
          }
        },
        onToggleVoicePreview = { protocolViewModel.toggleProtocolVoicePreview() },
        onPreviewToggle = {
          protocolSessionState.config?.let { cfg ->
            viewModel.stopTherapySession()
            viewModel.stopPreviewPlayback()
            protocolViewModel.togglePreview(cfg)
          }
        },
        onSaveTreatment = { name -> protocolViewModel.saveCurrentLoadedAsFavorite(name) },
        savedFeedbackMessage = customGenState.feedbackMessage,
        onStart = {
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseSessions) {
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            protocolSessionState.config?.let { cfg ->
              viewModel.stopTherapySession()
              viewModel.stopPreviewPlayback()
              protocolViewModel.startSession(cfg)
            }
          }
        },
        onPause = { protocolViewModel.pauseSession() },
        canSendToPatient = licenseStatus.canUseSessions,
        onSendToPatient = {
          protocolSessionState.config?.let { cfg ->
            protocolViewModel.stopPreview()
            viewModel.clearLastIssueResult()
            val style =
              when (cfg.soundMode) {
                SoundMode.PURE_TONE -> ChakraAudioStyle.PURE_SOLFEGGIO
                SoundMode.BINAURAL -> ChakraAudioStyle.SOLFEGGIO_BINAURAL
                SoundMode.EIGHT_D -> ChakraAudioStyle.SOLFEGGIO_8D
              }
            val preset =
              BinauralWavePreset.entries.minByOrNull { kotlin.math.abs(it.beatHz - cfg.beatHz) }
                ?: BinauralWavePreset.THETA
            val speed =
              when (cfg.orbitSpeed) {
                com.example.model.OrbitSpeed.SLOW -> Spatial8DSpeed.SLOW
                com.example.model.OrbitSpeed.HARMONIC -> Spatial8DSpeed.MEDIUM
                com.example.model.OrbitSpeed.ACTIVE -> Spatial8DSpeed.DYNAMIC
              }
            val isJourney = cfg.journeySteps.isNotEmpty()
            val rxPhases =
              cfg.multiPhaseSteps.map { step ->
                val stepStyle =
                  when (step.soundMode) {
                    SoundMode.PURE_TONE -> ChakraAudioStyle.PURE_SOLFEGGIO
                    SoundMode.BINAURAL -> ChakraAudioStyle.SOLFEGGIO_BINAURAL
                    SoundMode.EIGHT_D -> ChakraAudioStyle.SOLFEGGIO_8D
                  }
                val stepSpeed =
                  when (step.orbitSpeed) {
                    com.example.model.OrbitSpeed.SLOW -> Spatial8DSpeed.SLOW
                    com.example.model.OrbitSpeed.HARMONIC -> Spatial8DSpeed.MEDIUM
                    com.example.model.OrbitSpeed.ACTIVE -> Spatial8DSpeed.DYNAMIC
                  }
                com.example.model.RxPhaseStep(
                  phaseTitle = step.phaseTitle,
                  carrierHz = step.carrierHz,
                  audioStyle = stepStyle,
                  beatHz = step.beatHz,
                  spatial8DSpeed = stepSpeed,
                  durationMinutes = step.durationMinutes,
                  lightColorHex = step.lightColorHex,
                  purpose = step.purpose,
                  mantra = step.mantra,
                )
              }
            val effectiveStyle =
              when {
                rxPhases.size >= 2 && rxPhases.any { it.audioStyle == ChakraAudioStyle.SOLFEGGIO_8D } ->
                  ChakraAudioStyle.SOLFEGGIO_8D
                rxPhases.size >= 2 && rxPhases.any { it.audioStyle == ChakraAudioStyle.SOLFEGGIO_BINAURAL } ->
                  ChakraAudioStyle.SOLFEGGIO_BINAURAL
                else -> style
              }
            val effectiveCarrierHz =
              if (isJourney) 0.0
              else if (rxPhases.size >= 2) rxPhases.first().carrierHz
              else cfg.carrierHz
            patientPlanDraft =
              PatientPlanDraft(
                sourceTab = if (isJourney) PrescriptionSourceTab.VITAL_HARMONY else PrescriptionSourceTab.QUICK_BASE,
                isLockedTreatment = true,
                prescription =
                  PatientPrescription(
                    rxId = "",
                    patientName = registeredClients.firstOrNull { it.id == selectedClientId }?.fullName.orEmpty(),
                    therapistName = therapistSummary.therapistName,
                    therapistWhatsapp = therapistSummary.therapistWhatsapp,
                    title = cfg.title,
                    programType = if (isJourney) RecommendedProgramType.VITAL_HARMONY else RecommendedProgramType.CHAKRA,
                    frequencyId =
                      if (isJourney) "chakra_528"
                      else com.example.model.ChakraCatalog.findIdForHzOrNull(effectiveCarrierHz) ?: "chakra_528",
                    customCarrierHz = effectiveCarrierHz,
                    customBeatHz = if (effectiveStyle == ChakraAudioStyle.SOLFEGGIO_BINAURAL) cfg.beatHz else 0.0,
                    audioStyle = effectiveStyle,
                    binauralPreset = preset,
                    spatial8DSpeed = speed,
                    durationMinutes = if (isJourney) cfg.minutesPerStep else cfg.durationMinutes,
                    mantraTitle = if (rxPhases.size >= 2) "Mantra terapéutico" else "Mantra del tratamiento",
                    mantraText = cfg.affirmationText,
                    guidanceNote = cfg.guideNote.take(260),
                    lightColorHex = cfg.lightColorHex,
                    emoji = cfg.emoji,
                    multiPhaseSteps = rxPhases,
                    totalDoses = 7,
                    validDays = 15,
                  ),
              )
            navController.navigate(TutaKillaRoutes.PATIENT_PLAN_QR)
          }
        },
        onResume = { protocolViewModel.resumeSession() },
        onStopAndBack = {
          protocolViewModel.stopAll()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.PROTOCOL_RECORDING) {
      ProtocolVoiceRecordingScreen(
        studioState = protocolVoiceState,
        onReturn = {
          val wasMantra = protocolVoiceState.isMantra
          val recordedId = protocolVoiceState.protocolId
          protocolVoiceViewModel.closeStudio()
          protocolViewModel.refreshProtocolVoiceStatus()
          protocolViewModel.refreshCustomVoiceStatus()
          if (wasMantra) {
            chakraViewModel.refreshAllMantraStatuses()
            if (recordedId.isNotBlank()) chakraViewModel.openMantraStudio(recordedId)
          }
          navController.popBackStack()
        },
        onStartRecording = { protocolVoiceViewModel.startRecording() },
        onStopAndSaveRecording = {
          protocolVoiceViewModel.stopAndSaveRecording {
            if (protocolVoiceState.isMantra) {
              chakraViewModel.refreshAllMantraStatuses()
              chakraViewModel.toggleChakraUseRecordedVoice(true)
              if (protocolVoiceState.protocolId.isNotBlank()) {
                chakraViewModel.openMantraStudio(protocolVoiceState.protocolId)
              }
            } else {
              protocolViewModel.refreshProtocolVoiceStatus(autoEnableIfPresent = true)
              protocolViewModel.refreshCustomVoiceStatus(autoEnableIfPresent = true)
            }
          }
        },
        onCancelRecording = { protocolVoiceViewModel.cancelRecording() },
        onToggleVoicePreview = { protocolVoiceViewModel.toggleVoicePreview() },
        onImportAudio = { uri ->
          protocolVoiceViewModel.importVoiceFromUri(uri) {
            if (protocolVoiceState.isMantra) {
              chakraViewModel.refreshAllMantraStatuses()
              chakraViewModel.toggleChakraUseRecordedVoice(true)
              if (protocolVoiceState.protocolId.isNotBlank()) {
                chakraViewModel.openMantraStudio(protocolVoiceState.protocolId)
              }
            } else {
              protocolViewModel.refreshProtocolVoiceStatus(autoEnableIfPresent = true)
              protocolViewModel.refreshCustomVoiceStatus(autoEnableIfPresent = true)
            }
          }
        },
        onDeleteVoice = {
          protocolVoiceViewModel.deleteVoice {
            if (protocolVoiceState.isMantra) {
              chakraViewModel.refreshAllMantraStatuses()
              if (protocolVoiceState.protocolId.isNotBlank()) {
                chakraViewModel.openMantraStudio(protocolVoiceState.protocolId)
              }
            } else {
              protocolViewModel.refreshProtocolVoiceStatus()
              protocolViewModel.refreshCustomVoiceStatus()
            }
          }
        },
        onPermissionResult = { granted, permanentlyDenied ->
          if (!granted) {
            protocolVoiceViewModel.showMicrophonePermissionHelp(permanentlyDenied)
          }
        },
        onPermissionGrantedOnResume = {
          protocolVoiceViewModel.dismissPermissionHelp()
          protocolVoiceViewModel.startRecording()
        },
      )
    }

    composable(TutaKillaRoutes.VITAL_HARMONY) {
      LaunchedEffect(Unit) {
        chakraViewModel.refreshAllMantraStatuses()
      }
      VitalHarmonyScreen(
        config = vitalConfig,
        hasAnyMusic = mantraMusicSet.isNotEmpty(),
        canSendToPatient = licenseStatus.canUseSessions,
        introVoiceEnabled = introVoiceEnabled,
        introVoiceState = introVoiceState,
        hasCustomIntroAudio = hasCustomIntroAudio,
        soundPreviewState = chakraSoundPreviewState,
        onSelectJourneyMode = { chakraViewModel.selectVitalJourneyMode(it) },
        onSelectMinutesPerChakra = { chakraViewModel.selectVitalMinutesPerChakra(it) },
        onSelectAudioStyle = { chakraViewModel.selectVitalAudioStyle(it) },
        onSelectBinauralPreset = { chakraViewModel.selectVitalBinauralPreset(it) },
        onSelect8DSpeed = { chakraViewModel.selectVital8DSpeed(it) },
        onToggleIntroVoice = { chakraViewModel.toggleIntroVoice(it) },
        onPreviewIntroVoice = { chakraViewModel.previewIntroVoice(it) },
        onImportCustomIntroAudio = { chakraViewModel.importCustomIntroAudio(it) },
        onDeleteCustomIntroAudio = { chakraViewModel.deleteCustomIntroAudio() },
        onToggleSoundPreview = {
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          val firstFreq = vitalConfig.journeyMode.sequence().first()
          chakraViewModel.toggleSoundPreview(
            frequency = firstFreq,
            audioStyle = vitalConfig.audioStyle,
            binauralPreset = vitalConfig.binauralPreset,
            spatial8DSpeed = vitalConfig.spatial8DSpeed,
          )
        },
        onSendToPatient = {
          chakraViewModel.stopAllPreviews()
          viewModel.clearLastIssueResult()
          patientPlanDraft =
            PatientPlanDraft(
              sourceTab = PrescriptionSourceTab.VITAL_HARMONY,
              isLockedTreatment = true,
              prescription =
                PatientPrescription(
                  rxId = "",
                  patientName = registeredClients.firstOrNull { it.id == selectedClientId }?.fullName.orEmpty(),
                  therapistName = therapistSummary.therapistName,
                  therapistWhatsapp = therapistSummary.therapistWhatsapp,
                  title = vitalConfig.journeyMode.title,
                  programType = RecommendedProgramType.VITAL_HARMONY,
                  vitalJourneyMode = vitalConfig.journeyMode,
                  audioStyle = vitalConfig.audioStyle,
                  binauralPreset = vitalConfig.binauralPreset,
                  spatial8DSpeed = vitalConfig.spatial8DSpeed,
                  durationMinutes = vitalConfig.minutesPerChakra,
                  emoji = vitalConfig.journeyMode.emoji,
                  guidanceNote = vitalConfig.journeyMode.subtitle.take(260),
                  totalDoses = 7,
                  validDays = 15,
                ),
            )
          navController.navigate(TutaKillaRoutes.PATIENT_PLAN_QR)
        },
        onStartVitalSession = { mode ->
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseSessions) {
            chakraViewModel.stopAllPreviews()
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            viewModel.stopTherapySession()
            viewModel.stopPreviewPlayback()
            chakraViewModel.stopAllPreviews()
            val cfg = chakraViewModel.buildVitalHarmonySessionConfig(mode)
            protocolViewModel.startSession(cfg)
            navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
          }
        },
        onOpenMantras = {
          chakraViewModel.stopAllPreviews()
          navController.navigate(TutaKillaRoutes.MANTRA_HUB)
        },
        onBackToPortada = {
          chakraViewModel.stopAllPreviews()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.CHAKRA_EXPLORER) {
      LaunchedEffect(Unit) {
        chakraViewModel.refreshAllMantraStatuses()
      }
      ChakraExplorerScreen(
        mantraVoiceSet = mantraVoiceSet,
        mantraMusicSet = mantraMusicSet,
        onSelectFrequency = { freq ->
          chakraViewModel.selectChakraFrequency(freq)
          val defaultMantra = com.example.model.ChakraCatalog.defaultMantraFor(freq)
          chakraViewModel.openMantraStudio(defaultMantra.id)
          navController.navigate(TutaKillaRoutes.CHAKRA_CONFIG)
        },
        onOpenVitalHarmony = {
          chakraViewModel.stopAllPreviews()
          navController.navigate(TutaKillaRoutes.VITAL_HARMONY)
        },
        onOpenMantras = {
          chakraViewModel.stopAllPreviews()
          navController.navigate(TutaKillaRoutes.MANTRA_HUB)
        },
        onBackToPortada = {
          chakraViewModel.stopAllPreviews()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.CHAKRA_CONFIG) {
      LaunchedEffect(Unit) {
        chakraViewModel.refreshAllMantraStatuses()
      }
      val allMantrasList =
        remember(customMantras) { chakraViewModel.allMantras() }
      val selectedMantra =
        remember(chakraConfig.mantraId, customMantras) {
          chakraViewModel.findMantraById(chakraConfig.mantraId)
        }
      val isPlayingVoicePreview =
        chakraPreviewState.playingMantraId == selectedMantra.id &&
          chakraPreviewState.playingKind == AudioKind.VOICE
      val isPlayingMusicPreview =
        chakraPreviewState.playingMantraId == selectedMantra.id &&
          chakraPreviewState.playingKind == AudioKind.MUSIC
      LaunchedEffect(selectedMantra.id) {
        chakraViewModel.openMantraStudio(selectedMantra.id)
      }
      ChakraConfigScreen(
        config = chakraConfig,
        selectedMantra = selectedMantra,
        allMantras = allMantrasList,
        mantraVoiceSet = mantraVoiceSet,
        mantraMusicSet = mantraMusicSet,
        canUseVoice = licenseStatus.canUseVoice,
        canSendToPatient = licenseStatus.canUseSessions,
        isPlayingVoicePreview = isPlayingVoicePreview,
        isPlayingMusicPreview = isPlayingMusicPreview,
        previewProgress = chakraPreviewState.progress,
        introVoiceEnabled = introVoiceEnabled,
        introVoiceState = introVoiceState,
        studioState = chakraStudioState,
        soundPreviewState = chakraSoundPreviewState,
        onSelectAudioStyle = { chakraViewModel.selectChakraAudioStyle(it) },
        onSelectBinauralPreset = { chakraViewModel.selectChakraBinauralPreset(it) },
        onSelect8DSpeed = { chakraViewModel.selectChakra8DSpeed(it) },
        onSelectDuration = { chakraViewModel.selectChakraDuration(it) },
        onSelectVoiceRepeat = { chakraViewModel.selectChakraVoiceRepeat(it) },
        onSelectMantra = { mantraId ->
          chakraViewModel.selectChakraMantraId(mantraId)
          chakraViewModel.openMantraStudio(mantraId)
        },
        onToggleUseRecordedVoice = { chakraViewModel.toggleChakraUseRecordedVoice(it) },
        onToggleIntroVoice = { chakraViewModel.toggleIntroVoice(it) },
        onPreviewIntroVoice = { chakraViewModel.previewIntroVoice(it) },
        onOpenMantraStudio = { mantraId ->
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseVoice) {
            chakraViewModel.stopAllPreviews()
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            chakraViewModel.stopAllPreviews()
            val mantra = chakraViewModel.findMantraById(mantraId)
            protocolVoiceViewModel.openForMantra(
              mantraId = mantra.id,
              title = mantra.title,
              emoji = chakraConfig.frequency.emoji,
              mantra = mantra.text,
            )
            navController.navigate(TutaKillaRoutes.PROTOCOL_RECORDING)
          }
        },
        onStartRecording = { chakraViewModel.startRecording() },
        onStopAndSaveRecording = { chakraViewModel.stopAndSaveRecording() },
        onCancelRecording = { chakraViewModel.cancelRecording() },
        onImportAudio = { kind, uri -> chakraViewModel.importMantraAudio(kind, uri) },
        onDeleteAudio = { kind -> chakraViewModel.deleteMantraAudio(kind) },
        onPermissionResult = { granted, permanentlyDenied ->
          if (!granted) {
            chakraViewModel.showMicrophonePermissionHelp(permanentlyDenied)
          }
        },
        onPermissionGrantedOnResume = {
          chakraViewModel.dismissPermissionHelp()
          chakraViewModel.startRecording()
        },
        onToggleSoundPreview = {
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          chakraViewModel.toggleSoundPreview(
            frequency = chakraConfig.frequency,
            audioStyle = chakraConfig.audioStyle,
            binauralPreset = chakraConfig.binauralPreset,
            spatial8DSpeed = chakraConfig.spatial8DSpeed,
          )
        },
        onToggleVoicePreview = {
          chakraViewModel.toggleMantraPreview(selectedMantra.id, AudioKind.VOICE)
        },
        onToggleMusicPreview = {
          chakraViewModel.toggleMantraPreview(selectedMantra.id, AudioKind.MUSIC)
        },
        onUpgradeToPro = {
          chakraViewModel.stopAllPreviews()
          initialLicensePlan = LicensePlan.PRO
          navController.navigate(TutaKillaRoutes.LICENSE)
        },
        onSendToPatient = {
          chakraViewModel.stopAllPreviews()
          viewModel.clearLastIssueResult()
          val f = chakraConfig.frequency
          patientPlanDraft =
            PatientPlanDraft(
              sourceTab = PrescriptionSourceTab.CHAKRAS,
              isLockedTreatment = true,
              prescription =
                PatientPrescription(
                  rxId = "",
                  patientName = registeredClients.firstOrNull { it.id == selectedClientId }?.fullName.orEmpty(),
                  therapistName = therapistSummary.therapistName,
                  therapistWhatsapp = therapistSummary.therapistWhatsapp,
                  title = "${f.hz} Hz • ${f.spanishName}",
                  programType = RecommendedProgramType.CHAKRA,
                  frequencyId = f.id,
                  audioStyle = chakraConfig.audioStyle,
                  binauralPreset = chakraConfig.binauralPreset,
                  spatial8DSpeed = chakraConfig.spatial8DSpeed,
                  durationMinutes = chakraConfig.durationMinutes,
                  voiceRepeatSeconds = chakraConfig.voiceRepeatSeconds,
                  mantraTitle = selectedMantra.title,
                  mantraText = selectedMantra.text,
                  guidanceNote = f.purpose.take(260),
                  lightColorHex = f.hexColor,
                  emoji = f.emoji,
                  totalDoses = 7,
                  validDays = 15,
                ),
            )
          navController.navigate(TutaKillaRoutes.PATIENT_PLAN_QR)
        },
        onStartSession = { mode ->
          viewModel.refreshLicenseStatus()
          if (!viewModel.licenseStatus.value.canUseSessions) {
            chakraViewModel.stopAllPreviews()
            initialLicensePlan = LicensePlan.PRO
            navController.navigate(TutaKillaRoutes.LICENSE)
          } else {
            viewModel.stopTherapySession()
            viewModel.stopPreviewPlayback()
            chakraViewModel.stopAllPreviews()
            val cfg = chakraViewModel.buildChakraSessionConfig(mode)
            protocolViewModel.startSession(cfg)
            navController.navigate(TutaKillaRoutes.PROTOCOL_SESSION)
          }
        },
        onBack = {
          chakraViewModel.stopAllPreviews()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.MANTRA_HUB) {
      LaunchedEffect(Unit) {
        chakraViewModel.refreshAllMantraStatuses()
      }
      MantraHubScreen(
        customMantras = customMantras,
        mantraVoiceSet = mantraVoiceSet,
        mantraMusicSet = mantraMusicSet,
        onOpenMantraStudio = { mantra ->
          chakraViewModel.selectMantraForChakra(mantra)
          chakraViewModel.openMantraStudio(mantra.id)
          navController.navigate(TutaKillaRoutes.CHAKRA_CONFIG)
        },
        onUseMantraInSession = { mantra ->
          chakraViewModel.selectMantraForChakra(mantra)
          chakraViewModel.openMantraStudio(mantra.id)
          navController.navigate(TutaKillaRoutes.CHAKRA_CONFIG)
        },
        onCreateCustomMantra = { title, tag, text, meaning ->
          chakraViewModel.createCustomMantra(title, tag, text, meaning)
        },
        onDeleteCustomMantra = { id ->
          chakraViewModel.deleteCustomMantra(id)
        },
        onBackToPortada = {
          chakraViewModel.stopAllPreviews()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.MANTRA_STUDIO) {
      val currentMantra =
        remember(chakraStudioState.mantraId, customMantras) {
          chakraViewModel.findMantraById(chakraStudioState.mantraId)
        }
      MantraDetailStudioScreen(
        mantra = currentMantra,
        studioState = chakraStudioState,
        previewState = chakraPreviewState,
        soundPreviewState = chakraSoundPreviewState,
        audioStyle = chakraConfig.audioStyle,
        binauralPreset = chakraConfig.binauralPreset,
        spatial8DSpeed = chakraConfig.spatial8DSpeed,
        canUseVoice = licenseStatus.canUseVoice,
        onSelectAudioStyle = { chakraViewModel.selectChakraAudioStyle(it) },
        onSelectBinauralPreset = { chakraViewModel.selectChakraBinauralPreset(it) },
        onSelect8DSpeed = { chakraViewModel.selectChakra8DSpeed(it) },
        onToggleSoundPreview = { freq ->
          viewModel.stopTherapySession()
          viewModel.stopPreviewPlayback()
          chakraViewModel.toggleSoundPreview(
            frequency = freq,
            audioStyle = chakraConfig.audioStyle,
            binauralPreset = chakraConfig.binauralPreset,
            spatial8DSpeed = chakraConfig.spatial8DSpeed,
          )
        },
        onStartRecording = { chakraViewModel.startRecording() },
        onStopAndSaveRecording = { chakraViewModel.stopAndSaveRecording() },
        onCancelRecording = { chakraViewModel.cancelRecording() },
        onToggleVoicePreview = {
          chakraViewModel.toggleMantraPreview(currentMantra.id, AudioKind.VOICE)
        },
        onToggleMusicPreview = {
          chakraViewModel.toggleMantraPreview(currentMantra.id, AudioKind.MUSIC)
        },
        onImportAudio = { kind, uri -> chakraViewModel.importMantraAudio(kind, uri) },
        onDeleteAudio = { kind -> chakraViewModel.deleteMantraAudio(kind) },
        onPermissionResult = { granted, permanentlyDenied ->
          if (!granted) {
            chakraViewModel.showMicrophonePermissionHelp(permanentlyDenied)
          }
        },
        onPermissionGrantedOnResume = {
          chakraViewModel.dismissPermissionHelp()
          chakraViewModel.startRecording()
        },
        onUseMantraInSession = {
          chakraViewModel.closeMantraStudio()
          chakraViewModel.selectMantraForChakra(currentMantra)
          navController.navigate(TutaKillaRoutes.CHAKRA_CONFIG)
        },
        onUpgradeToPro = {
          chakraViewModel.closeMantraStudio()
          initialLicensePlan = LicensePlan.PRO
          navController.navigate(TutaKillaRoutes.LICENSE)
        },
        onBack = {
          chakraViewModel.closeMantraStudio()
          navController.popBackStack()
        },
      )
    }

    composable(TutaKillaRoutes.CLIENT_REGISTRY) {
      ClientRegistryScreen(
        clients = registeredClients,
        selectedClientId = selectedClientId,
        searchQuery = clientSearchQuery,
        recommendedPlanHint = recommendedPlanHint,
        onSearchChange = { clientViewModel.setSearchQuery(it) },
        onSaveClient = { editingId, fullName, idNumber, phone, email, reason, plan, notes ->
          clientViewModel.saveClient(
            editingId = editingId,
            fullName = fullName,
            idNumber = idNumber,
            phone = phone,
            email = email,
            consultationReason = reason,
            recommendedPlan = plan,
            notes = notes,
          )
        },
        onDeleteClient = { clientViewModel.deleteClient(it) },
        onSelectClientForQr = { client ->
          clientViewModel.selectClient(client.id)
          val poppedToQr = navController.popBackStack(TutaKillaRoutes.QR_TEST, inclusive = false)
          if (!poppedToQr) {
            navController.navigate(TutaKillaRoutes.QR_TEST)
          }
        },
        onBack = { navController.popBackStack() },
      )
    }
    composable(TutaKillaRoutes.PATIENT_PLAN_QR) {
      LaunchedEffect(Unit) {
        viewModel.refreshTherapistSummary()
      }
      val selectedClient =
        remember(selectedClientId, registeredClients) {
          registeredClients.firstOrNull { it.id == selectedClientId }
        }
      PatientPlanGeneratorScreen(
        deviceCode = licenseStatus.deviceCode,
        whatsappAdminNumber = remoteConfig.sanitizedWhatsappNumber(),
        summary = therapistSummary,
        initialDraft = patientPlanDraft,
        clients = registeredClients,
        selectedClient = selectedClient,
        packFeedback = packFeedback,
        issueResult = lastIssueResult,
        onSelectClient = { clientViewModel.selectClient(it) },
        onOpenClientRegistry = {
          navController.navigate(TutaKillaRoutes.CLIENT_REGISTRY)
        },
        onUpdateTherapistProfile = { name, wa ->
          viewModel.updateTherapistProfile(name, wa)
        },
        onRedeemPackCode = { viewModel.redeemPackCode(it) },
        onClearPackFeedback = { viewModel.clearPackFeedback() },
        onIssuePrescription = { rx ->
          viewModel.issuePatientPrescription(rx)
        },
        onClearIssueResult = { viewModel.clearLastIssueResult() },
        onBack = {
          viewModel.clearPackFeedback()
          navController.popBackStack()
        },
      )
    }
  }

    val usesUnifiedTopBar =
      currentRoute == TutaKillaRoutes.VITAL_HARMONY ||
        currentRoute == TutaKillaRoutes.CHAKRA_EXPLORER ||
        currentRoute == TutaKillaRoutes.CHAKRA_CONFIG ||
        currentRoute == TutaKillaRoutes.MANTRA_HUB ||
        currentRoute == TutaKillaRoutes.MANTRA_STUDIO ||
        currentRoute == TutaKillaRoutes.CLIENT_REGISTRY ||
        currentRoute == TutaKillaRoutes.PATIENT_PLAN_QR ||
        currentRoute == TutaKillaRoutes.CUSTOM_FREQ ||
        currentRoute == TutaKillaRoutes.THERAPEUTIC_AI ||
        (currentRoute == TutaKillaRoutes.PROTOCOL_SESSION && !protocolSessionState.isRunning)

    val canNavigateBack =
      currentRoute != null &&
        currentRoute != TutaKillaRoutes.PORTADA &&
        !usesUnifiedTopBar &&
        navController.previousBackStackEntry != null

    FloatingBackTab(
      visible = canNavigateBack,
      isSubtle =
        currentRoute == TutaKillaRoutes.ACTIVE_SESSION ||
          (currentRoute == TutaKillaRoutes.PROTOCOL_SESSION && protocolSessionState.isRunning),
      onClick = {
        when (currentRoute) {
          TutaKillaRoutes.ACTIVE_SESSION -> {
            viewModel.stopTherapySession()
            navController.popBackStack()
          }
          TutaKillaRoutes.PROTOCOL_SESSION -> {
            protocolViewModel.stopAll()
            navController.popBackStack()
          }
          TutaKillaRoutes.PROTOCOL_RECORDING -> {
            val wasMantra = protocolVoiceState.isMantra
            val recordedId = protocolVoiceState.protocolId
            protocolVoiceViewModel.closeStudio()
            protocolViewModel.refreshProtocolVoiceStatus()
            protocolViewModel.refreshCustomVoiceStatus()
            if (wasMantra) {
              chakraViewModel.refreshAllMantraStatuses()
              if (recordedId.isNotBlank()) chakraViewModel.openMantraStudio(recordedId)
            }
            navController.popBackStack()
          }
          TutaKillaRoutes.CUSTOM_FREQ -> {
            protocolViewModel.stopPreview()
            navController.popBackStack()
          }
          TutaKillaRoutes.DAY_RECORDING -> {
            viewModel.closeRecordingStudio()
            navController.popBackStack()
          }
          TutaKillaRoutes.SESSION_SELECT -> {
            viewModel.stopPreviewPlayback()
            navController.popBackStack(TutaKillaRoutes.PORTADA, inclusive = false)
          }
          TutaKillaRoutes.RECORDING -> {
            viewModel.stopPreviewPlayback()
            navController.popBackStack()
          }
          TutaKillaRoutes.LICENSE -> {
            viewModel.clearActivationFeedback()
            navController.popBackStack()
          }
          TutaKillaRoutes.INICIO_FIN -> {
            navController.popBackStack(TutaKillaRoutes.PORTADA, inclusive = false)
          }
          else -> {
            navController.popBackStack()
          }
        }
      },
      modifier = Modifier.align(Alignment.TopStart),
    )

    val activeBanner = userBanner ?: chakraFeedbackBanner ?: clientFeedbackBanner

    AnimatedVisibility(
      visible = activeBanner != null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
      activeBanner?.let { msg ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = DeepNightCard.copy(alpha = 0.96f),
          border = androidx.compose.foundation.BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.65f)),
          shadowElevation = 6.dp,
        ) {
          Text(
            text = msg,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
          )
        }
      }
    }
  }
}
