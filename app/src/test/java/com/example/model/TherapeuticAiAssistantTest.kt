package com.example.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TherapeuticAiAssistantTest {

  @Test
  fun generatesFourIndependentPhasesWithinSafeBounds() {
    val msg = TherapeuticAiAssistant.processUserQuery("No puedo dormir por insomnio y ansiedad")
    assertEquals(AiResponseSource.OFFLINE_ENGINE, msg.source)
    val protocol = msg.recommendedProtocol
    assertNotNull(protocol)
    val phases = protocol!!.multiPhaseSteps
    assertEquals(4, phases.size)
    assertEquals(listOf("Entrada", "Núcleo 1", "Núcleo 2", "Cierre"), phases.map { it.phaseTitle })
    phases.forEach { phase ->
      assertTrue("carrierHz out of safe range: ${phase.carrierHz}", phase.carrierHz in 80.0..1200.0)
      assertTrue("beatHz out of safe range: ${phase.beatHz}", phase.beatHz in 0.5..40.0)
      assertTrue("duration must be positive", phase.durationMinutes >= 1)
    }
    assertEquals(phases.sumOf { it.durationMinutes }, protocol.durationMinutes)
  }

  @Test
  fun detectsMedicalRedFlagSafetyAlert() {
    val (isFlag, alert) = TherapeuticAiAssistant.detectSafetyAlert("Tengo dolor de pecho fuerte y falta de aire")
    assertTrue(isFlag)
    assertNotNull(alert)

    val (safeFlag, safeAlert) = TherapeuticAiAssistant.detectSafetyAlert("Necesito concentración para estudiar")
    assertFalse(safeFlag)
    assertEquals(null, safeAlert)
  }

  @Test
  fun avoidsRepeatingRecentMantras() {
    val used = mutableSetOf<String>()
    repeat(3) {
      val msg = TherapeuticAiAssistant.processUserQuery("Siento mucha ansiedad y estrés", used)
      val mantra = msg.generatedMantra!!
      assertFalse("Mantra repeated prematurely: $mantra", mantra in used)
      used.add(mantra)
    }
  }
}
