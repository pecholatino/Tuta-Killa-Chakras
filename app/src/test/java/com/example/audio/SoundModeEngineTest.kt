package com.example.audio

import com.example.model.OrbitSpeed
import com.example.model.ProtocolCategory
import com.example.model.SolfeggioCatalog
import com.example.model.SoundMode
import kotlin.math.PI
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundModeEngineTest {

  @Test
  fun comfortGainCurveMatchesRequestedBreakpoints() {
    assertEquals(0.58, SoundModeEngine.comfortGainForHz(80.0), 1e-6)
    assertEquals(0.58, SoundModeEngine.comfortGainForHz(210.0), 1e-6)
    assertEquals(0.50, SoundModeEngine.comfortGainForHz(211.0), 1e-6)
    assertEquals(0.50, SoundModeEngine.comfortGainForHz(300.0), 1e-6)
    assertEquals(0.42, SoundModeEngine.comfortGainForHz(396.0), 1e-6)
    assertEquals(0.42, SoundModeEngine.comfortGainForHz(430.0), 1e-6)
    assertEquals(0.36, SoundModeEngine.comfortGainForHz(528.0), 1e-6)
    assertEquals(0.36, SoundModeEngine.comfortGainForHz(550.0), 1e-6)
    assertEquals(0.31, SoundModeEngine.comfortGainForHz(639.0), 1e-6)
    assertEquals(0.31, SoundModeEngine.comfortGainForHz(660.0), 1e-6)
    assertEquals(0.27, SoundModeEngine.comfortGainForHz(741.0), 1e-6)
    assertEquals(0.27, SoundModeEngine.comfortGainForHz(770.0), 1e-6)
    assertEquals(0.24, SoundModeEngine.comfortGainForHz(852.0), 1e-6)
    assertEquals(0.24, SoundModeEngine.comfortGainForHz(880.0), 1e-6)
    assertEquals(0.21, SoundModeEngine.comfortGainForHz(963.0), 1e-6)
    assertEquals(0.21, SoundModeEngine.comfortGainForHz(1200.0), 1e-6)
  }

  @Test
  fun binauralSplitsCarrierSymmetrically() {
    val (l, r) = SoundModeEngine.binauralFrequencies(528.0, 10.0)
    assertEquals(523.0, l, 1e-6)
    assertEquals(533.0, r, 1e-6)
    assertEquals(10.0, r - l, 1e-6)

    val (ls, rs) = SoundModeEngine.binauralFrequencies(639.0, 7.83)
    assertEquals(7.83, rs - ls, 1e-6)

    val (lg, rg) = SoundModeEngine.binauralFrequencies(432.0, 40.0)
    assertEquals(412.0, lg, 1e-6)
    assertEquals(452.0, rg, 1e-6)
    assertEquals(40.0, rg - lg, 1e-6)
  }

  @Test
  fun quickTabsIncludeNineSolfeggioAndThreeSpecialTabs() {
    assertEquals(9, SolfeggioCatalog.solfeggioQuickTabs.size)
    assertEquals(3, SolfeggioCatalog.specialQuickTabs.size)
    assertTrue(SolfeggioCatalog.solfeggioQuickTabs.all { it.subtitle.isNotBlank() })
    assertTrue(SolfeggioCatalog.specialQuickTabs.all { it.subtitle.isNotBlank() })
    assertEquals(7.83, SolfeggioCatalog.specialQuickTabs[0].valueHz, 1e-6)
    assertEquals(40.0, SolfeggioCatalog.specialQuickTabs[1].valueHz, 1e-6)
    assertEquals(432.0, SolfeggioCatalog.specialQuickTabs[2].valueHz, 1e-6)
  }

  @Test
  fun allTenTreatmentsHaveUniqueNonBlankMantras() {
    val mantras = SolfeggioCatalog.protocols.map { it.mantra.trim() }
    assertEquals(10, mantras.size)
    assertTrue(mantras.all { it.isNotBlank() })
    assertEquals(10, mantras.toSet().size)
  }

  @Test
  fun eightDParametersStayWithinSpatialBounds() {
    val sr = 44100
    val maxDelay = SoundModeEngine.MAX_ITD_SECONDS * sr
    for (step in 0..36) {
      val rad = (step / 36.0) * 2.0 * PI
      val p = SoundModeEngine.computeEightDParams(rad, 528.0, sr)
      val powerSum = p.panLeftGain * p.panLeftGain + p.panRightGain * p.panRightGain
      assertEquals(1.0, powerSum, 1e-6)
      assertTrue(p.depthEnvelope in 0.799..1.001)
      assertTrue(abs(p.itdDelaySamples) <= maxDelay + 1e-6)
      assertTrue(p.fundamentalWeight in 0.86..0.90)
      assertTrue(p.subOctaveWeight in 0.10..0.14)
      assertEquals(1.0, p.fundamentalWeight + p.subOctaveWeight, 1e-6)
    }
  }

  @Test
  fun solfeggioCatalogContainsExactTenProtocols() {
    val list = SolfeggioCatalog.protocols
    assertEquals(10, list.size)

    assertEquals(174.0, list[0].carrierHz, 1e-6)
    assertEquals(SoundMode.BINAURAL, list[0].soundMode)
    assertEquals(2.0, list[0].beatHz, 1e-6)
    assertEquals(ProtocolCategory.SALUD, list[0].category)

    assertEquals(528.0, list[2].carrierHz, 1e-6)
    assertEquals(SoundMode.PURE_TONE, list[2].soundMode)

    assertTrue(list[3].isClassicSleepShortcut)
    assertEquals(30, list[3].durationMinutes)

    assertEquals(SoundMode.EIGHT_D, list[4].soundMode)
    assertEquals(OrbitSpeed.SLOW, list[4].orbitSpeed)

    assertEquals(ProtocolCategory.DINERO, list[6].category)
    assertEquals(396.0, list[6].carrierHz, 1e-6)

    assertEquals(ProtocolCategory.AMOR, list[7].category)
    assertEquals(6.0, list[7].beatHz, 1e-6)

    assertEquals(SoundMode.EIGHT_D, list[8].soundMode)
    assertEquals(OrbitSpeed.ACTIVE, list[8].orbitSpeed)

    assertEquals(285.0, list[9].carrierHz, 1e-6)
    assertEquals(7.83, list[9].beatHz, 1e-6)
  }

  @Test
  fun therapeuticAiAssistantProducesRelevantAndDifferentProtocolsForDistinctSymptoms() {
    val sleepMsg = com.example.model.TherapeuticAiAssistant.processUserQuery("Tengo insomnio y no puedo dormir")
    val stressMsg = com.example.model.TherapeuticAiAssistant.processUserQuery("Siento mucha ansiedad y estrés en el trabajo")
    val painMsg = com.example.model.TherapeuticAiAssistant.processUserQuery("Tengo dolor de espalda y dolor muscular fuerte")
    val stomachMsg = com.example.model.TherapeuticAiAssistant.processUserQuery("Tengo dolor de estómago y mala digestión")

    assertEquals("sueno_profundo", sleepMsg.recommendedProtocol?.id)
    assertEquals("antiestres_samay", stressMsg.recommendedProtocol?.id)
    assertEquals("dolor_fisico", painMsg.recommendedProtocol?.id)
    assertEquals("armonia_digestiva", stomachMsg.recommendedProtocol?.id)

    assertTrue(sleepMsg.generatedMantra!!.isNotBlank())
    assertTrue(stressMsg.generatedMantra!!.isNotBlank())
    assertTrue(painMsg.generatedMantra!!.isNotBlank())
    assertTrue(stomachMsg.generatedMantra!!.isNotBlank())

    // Ensure distinct ailments do not receive identical mantras
    val distinctMantras = setOf(
      sleepMsg.generatedMantra,
      stressMsg.generatedMantra,
      painMsg.generatedMantra,
      stomachMsg.generatedMantra
    )
    assertEquals(4, distinctMantras.size)
  }

  @Test
  fun savedTreatmentModelDistinguishesAiAndCustomPresets() {
    val custom = com.example.model.CustomFrequencyPreset(
      id = "c1",
      name = "Mi 528 Hz",
      carrierHz = 528.0,
      soundMode = SoundMode.PURE_TONE,
      beatHz = 7.83,
      orbitSpeed = OrbitSpeed.SLOW,
      durationMinutes = 15,
      lightColorHex = "#141A33",
      lightColorName = "Suave / Oscura",
      isSoftDarkLight = true,
    )
    val ai = custom.copy(
      id = "a1",
      name = "IA · Sueño",
      sourceType = "AI",
      emoji = "🌙",
      mantra = "Descanso en calma y luz serena.",
      protocolId = "ai_123",
    )
    assertEquals(false, custom.isAiTreatment)
    assertEquals("CUSTOM", custom.sourceType)
    assertEquals(true, ai.isAiTreatment)
    assertEquals("Descanso en calma y luz serena.", ai.mantra)
  }

  @Test
  fun recommendedLightKeyMapsSolfeggioIntermediateAndSpecialWaves() {
    assertEquals("terracotta", SolfeggioCatalog.recommendedLightKeyForHz(174.0))
    assertEquals("solar_gold", SolfeggioCatalog.recommendedLightKeyForHz(285.0))
    assertEquals("ruby_red", SolfeggioCatalog.recommendedLightKeyForHz(396.0))
    assertEquals("vital_orange", SolfeggioCatalog.recommendedLightKeyForHz(417.0))
    assertEquals("turquoise", SolfeggioCatalog.recommendedLightKeyForHz(432.0))
    assertEquals("golden_yellow", SolfeggioCatalog.recommendedLightKeyForHz(528.0))
    assertEquals("emerald", SolfeggioCatalog.recommendedLightKeyForHz(639.0))
    assertEquals("sky_blue", SolfeggioCatalog.recommendedLightKeyForHz(741.0))
    assertEquals("rose_emerald", SolfeggioCatalog.recommendedLightKeyForHz(852.0))
    assertEquals("rose_emerald", SolfeggioCatalog.recommendedLightKeyForHz(963.0))
    // Intermediate frequency snaps to nearest anchor
    assertEquals("golden_yellow", SolfeggioCatalog.recommendedLightKeyForHz(520.0))
    // Special waves override carrier frequency color
    assertEquals("turquoise", SolfeggioCatalog.recommendedLightKeyForHz(528.0, specialWaveHz = 7.83))
    assertEquals("sky_blue", SolfeggioCatalog.recommendedLightKeyForHz(528.0, specialWaveHz = 40.0))
  }
}
