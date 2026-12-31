package com.example.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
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

    val redFlagMsg = TherapeuticAiAssistant.processUserQuery("Tengo dolor de pecho fuerte y falta de aire")
    assertTrue(redFlagMsg.isRedFlag)
    assertNull("Red flags must not generate audio treatment", redFlagMsg.recommendedProtocol)

    val (safeFlag, safeAlert) = TherapeuticAiAssistant.detectSafetyAlert("Necesito concentración para estudiar")
    assertFalse(safeFlag)
    assertEquals(null, safeAlert)
  }

  @Test
  fun rejectsIncoherentUnrelatedWordsWithoutGeneratingTreatment() {
    val incoherentInputs = listOf(
      "perro",
      "mesa",
      "sillae",
      "mentira",
      "automovil rojo",
      "receta de arroz",
      "12345",
      "asdfgh",
    )
    incoherentInputs.forEach { query ->
      val msg = TherapeuticAiAssistant.processUserQuery(query)
      assertNull("Incoherent input '$query' must not produce a treatment", msg.recommendedProtocol)
      assertNull("Incoherent input '$query' must not produce a mantra", msg.generatedMantra)
      assertTrue(msg.text.isNotBlank())
    }
  }

  @Test
  fun handlesGreetingsAndVagueRequestsWithoutForcingProtocol() {
    val conversationalInputs = listOf(
      "hola",
      "buenos dias",
      "gracias",
      "como funciona esto",
      "para que sirven los audifonos",
      "me siento mal",
      "tengo dolor",
    )
    conversationalInputs.forEach { query ->
      val msg = TherapeuticAiAssistant.processUserQuery(query)
      assertNull("Conversational/vague input '$query' should clarify before prescribing", msg.recommendedProtocol)
      assertTrue(msg.text.isNotBlank())
    }
  }

  @Test
  fun handlesMinorTyposAndAllSampleSuggestions() {
    val typoInsomnia = TherapeuticAiAssistant.processUserQuery("tengo mucho insomio")
    assertEquals("sueno_profundo", typoInsomnia.recommendedProtocol?.id)

    val typoAnxiety = TherapeuticAiAssistant.processUserQuery("siento mucha anciedad")
    assertEquals("antiestres_samay", typoAnxiety.recommendedProtocol?.id)

    val typoStomach = TherapeuticAiAssistant.processUserQuery("dolor de estomgo")
    assertEquals("armonia_digestiva", typoStomach.recommendedProtocol?.id)

    TherapeuticAiAssistant.sampleSuggestions.forEach { suggestion ->
      val msg = TherapeuticAiAssistant.processUserQuery(suggestion)
      assertNotNull("Sample suggestion '$suggestion' must produce a protocol", msg.recommendedProtocol)
      assertEquals(4, msg.recommendedProtocol!!.multiPhaseSteps.size)
    }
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

  @Test
  fun rejectsAbsurdPainTargetsAndNonHumanSubjects() {
    val absurdInputs = listOf(
      "me duele la mesa y la silla",
      "me duele el gato",
      "me duele mucho la silla",
      "tengo dolor de zapato",
      "dolor en la pared",
      "mi perro tiene insomnio",
      "mi gato esta triste",
      "la silla tiene ansiedad",
      "me arde la mesa",
      "tengo ansiedad de silla",
      "los zapatos tienen estres",
      "como limpiar mi cama",
      "cuanto cuesta una mesa para dormir",
    )
    absurdInputs.forEach { query ->
      val msg = TherapeuticAiAssistant.processUserQuery(query)
      assertNull("Absurd input '$query' must not produce a treatment", msg.recommendedProtocol)
      assertNull("Absurd input '$query' must not produce a mantra", msg.generatedMantra)
      assertFalse(
        "Absurd input '$query' should explain non-human/non-anatomical rejection, got: ${msg.text}",
        msg.text.contains("¿Qué te ocurre exactamente?")
      )
    }
  }

  @Test
  fun acceptsValidAnatomicalPainQueries() {
    val validQueries = listOf(
      "me duele la cabeza",
      "me duele mucho la cabeza y el cuello",
      "me duele el estomago",
      "tengo dolor de espalda baja",
      "me duele la rodilla",
    )
    validQueries.forEach { query ->
      val msg = TherapeuticAiAssistant.processUserQuery(query)
      assertNotNull("Valid query '$query' must produce a protocol", msg.recommendedProtocol)
      assertEquals(4, msg.recommendedProtocol!!.multiPhaseSteps.size)
    }
  }

  @Test
  fun respectsNegationsWhilePreservingDeficiencySymptoms() {
    val noInsomniaOnlyFatigue = TherapeuticAiAssistant.processUserQuery("no tengo insomnio, solo cansancio")
    assertEquals("vitalidad_fatiga", noInsomniaOnlyFatigue.clinicalDomainId)

    val notStressButSad = TherapeuticAiAssistant.processUserQuery("no es estres, es tristeza")
    assertEquals("emocional_tristeza", notStressButSad.clinicalDomainId)

    val noEnergy = TherapeuticAiAssistant.processUserQuery("no tengo energia")
    assertEquals("vitalidad_fatiga", noEnergy.clinicalDomainId)

    val cantSleep = TherapeuticAiAssistant.processUserQuery("no puedo dormir")
    assertEquals("sueno_insomnio", cantSleep.clinicalDomainId)
  }

  @Test
  fun supportsMultiTurnConversationalFollowUps() {
    val initial = TherapeuticAiAssistant.processUserQuery("Tengo mucha ansiedad y estrés")
    assertNotNull(initial.recommendedProtocol)
    val history = listOf(
      ChatMessage(id = "u1", sender = MessageSender.USER, text = "Tengo mucha ansiedad y estrés"),
      initial,
    )

    val askHeadphones = TherapeuticAiAssistant.processUserQuery("necesito audifonos?", emptySet(), history)
    assertNull(askHeadphones.recommendedProtocol)
    assertTrue(askHeadphones.text.contains("Binaural") || askHeadphones.text.contains("audífonos"))

    val speakerAdapted = TherapeuticAiAssistant.processUserQuery("sin audifonos", emptySet(), history)
    assertNotNull(speakerAdapted.recommendedProtocol)
    assertTrue(speakerAdapted.recommendedProtocol!!.multiPhaseSteps.all { it.soundMode == SoundMode.PURE_TONE })

    val shorter = TherapeuticAiAssistant.processUserQuery("hazlo mas corto", emptySet(), history)
    assertNotNull(shorter.recommendedProtocol)
    assertTrue(shorter.recommendedProtocol!!.durationMinutes < initial.recommendedProtocol!!.durationMinutes)

    val thanksBetter = TherapeuticAiAssistant.processUserQuery("me siento mejor, gracias", emptySet(), history)
    assertNull(thanksBetter.recommendedProtocol)
    assertTrue(thanksBetter.text.contains("sientes mejor"))
  }
}
