package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

enum class AiResponseSource(val badgeLabel: String) {
  GEMINI_CLOUD("Gemini · Multifase"),
  OFFLINE_ENGINE("Offline · Multifase"),
}

data class ChatMessage(
  val id: String,
  val sender: MessageSender,
  val text: String,
  val timestamp: Long = System.currentTimeMillis(),
  val recommendedProtocol: TreatmentProtocol? = null,
  val suggestedFrequencyLabel: String? = null,
  val generatedMantra: String? = null,
  val source: AiResponseSource? = null,
  val safetyAlert: String? = null,
  val isRedFlag: Boolean = false,
  val rationale: String? = null,
)

enum class MessageSender {
  USER,
  AI_EXPERT,
}

object TherapeuticAiAssistant {

  val sampleSuggestions = listOf(
    "No puedo dormir por la noche y tengo insomnio",
    "Siento mucha ansiedad y estrés en el trabajo",
    "Me duele la cabeza y tengo tensión muscular",
    "Tengo el estómago cerrado por nervios",
    "Siento tristeza y falta de ánimo",
    "Necesito concentración para estudiar",
    "Busco abundancia y prosperidad",
    "Quiero sanar mi corazón y perdonar",
    "Tengo fatiga extrema y falta de energía",
  )

  private val redFlagKeywords = listOf(
    "dolor de pecho",
    "dolor en el pecho",
    "opresión en el pecho",
    "opresion en el pecho",
    "no puedo respirar",
    "falta de aire",
    "ahogo",
    "desmayo",
    "desmayar",
    "sangrado",
    "hemorragia",
    "fiebre alta",
    "convuls",
    "parálisis",
    "paralisis",
    "suicid",
    "quitarme la vida",
    "autolesi",
    "hacerme daño",
    "hacerme dano",
    "embarazo",
    "infarto",
    "derrame",
    "pérdida de visión",
    "perdida de vision",
  )

  fun getInitialGreeting(): ChatMessage {
    return ChatMessage(
      id = "greeting_0",
      sender = MessageSender.AI_EXPERT,
      text = "Hola. Soy tu **Asistente Terapéutico Híbrido IA** (Gemini en la nube + motor multifase offline), especializado en naturopatía, psicoacústica, Solfeggio y ondas cerebrales.\n\nCuéntame tus síntomas, emociones o meta de bienestar. Diseñaré un **plan de 4 fases independientes** (Entrada → Núcleo 1 → Núcleo 2 → Cierre), sin mezclar 8D sobre binaural, con un **mantra único** y criterios de seguridad.",
      source = AiResponseSource.GEMINI_CLOUD,
    )
  }

  fun detectSafetyAlert(query: String): Pair<Boolean, String?> {
    val q = query.lowercase()
    val hasSuicidal = q.contains("suicid") || q.contains("quitarme la vida") || q.contains("autolesi") || q.contains("hacerme daño") || q.contains("hacerme dano")
    if (hasSuicidal) {
      return true to "Aviso prioritario: si estás atravesando un momento de crisis o peligro, busca apoyo inmediato de un familiar cercano, una línea de crisis local o los servicios de emergencia. Esta app es solo acompañamiento de relajación y no sustituye atención profesional."
    }
    val hasRedFlag = redFlagKeywords.any { q.contains(it) }
    if (hasRedFlag) {
      return true to "Aviso de seguridad: los síntomas descritos requieren valoración médica presencial prioritaria. Este protocolo sonoro es únicamente un apoyo complementario de calma y no diagnostica ni trata condiciones médicas."
    }
    return false to null
  }

  fun processUserQuery(
    query: String,
    recentMantras: Set<String> = emptySet(),
  ): ChatMessage {
    val cleanQuery = query.trim()
    val q = cleanQuery.lowercase()
    val (isRedFlag, safetyAlert) = detectSafetyAlert(q)
    val domain = classifyBestDomain(q)
    val baseProtocol = SolfeggioCatalog.protocols.first { it.id == domain.protocolId }
    val phases = buildFourPhaseSequence(domain)
    val totalMinutes = phases.sumOf { it.durationMinutes }
    val mantra = pickNonRepeatingMantra(domain.id, q, recentMantras, baseProtocol.mantra)

    val multiPhaseProtocol =
      baseProtocol.copy(
        id = baseProtocol.id,
        title = domain.displayTitle,
        summary = domain.summary,
        benefits = domain.benefits,
        mantra = mantra,
        consultantGuide = domain.guide,
        carrierHz = phases[1].carrierHz,
        soundMode = phases[1].soundMode,
        beatHz = phases[1].beatHz,
        orbitSpeed = phases[1].orbitSpeed,
        durationMinutes = totalMinutes,
        lightColorHex = phases[1].lightColorHex,
        lightColorName = phases[1].lightColorName,
        lightColor = phases[1].lightColor,
        secondaryLightColor = phases[0].lightColor,
        multiPhaseSteps = phases.mapIndexed { idx, step ->
          if (idx == 0) step.copy(mantra = mantra) else step
        },
      )

    val aiText = buildExpertExplanation(
      protocol = multiPhaseProtocol,
      query = cleanQuery,
      mantra = mantra,
      phases = phases,
      rationale = domain.rationale,
      safetyAlert = safetyAlert,
    )

    return ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      sender = MessageSender.AI_EXPERT,
      text = aiText,
      recommendedProtocol = multiPhaseProtocol,
      suggestedFrequencyLabel = multiPhaseProtocol.soundSpecLabel(),
      generatedMantra = mantra,
      source = AiResponseSource.OFFLINE_ENGINE,
      safetyAlert = safetyAlert,
      isRedFlag = isRedFlag,
      rationale = domain.rationale,
    )
  }

  private data class OfflineDomain(
    val id: String,
    val protocolId: String,
    val displayTitle: String,
    val summary: String,
    val benefits: String,
    val guide: String,
    val rationale: String,
    val keywords: List<Pair<String, Int>>,
  )

  private val domains = listOf(
    OfflineDomain(
      id = "digestivo",
      protocolId = "armonia_digestiva",
      displayTitle = "Armonía Digestiva Multifase",
      summary = "Alivio de nudo abdominal, nervios estomacales y pesadez.",
      benefits = "Favorece la relajación del eje intestino-cerebro combinando inducción 8D suave, pulso terrestre Schumann y tono puro abdominal.",
      guide = "Recuéstate o siéntate cómodo con una mano sobre el abdomen. Usa audífonos en las fases binaural/8D y respira inflando suavemente el vientre.",
      rationale = "Secuencia descendente para activar el sistema parasimpático vagal sin mezclar 8D sobre binaural.",
      keywords = listOf("estómago" to 4, "estomago" to 4, "digestión" to 4, "digestion" to 4, "digestiv" to 3, "gastrit" to 4, "abdomen" to 3, "panza" to 3, "vientre" to 3, "nudo" to 2, "náusea" to 3, "nausea" to 3, "reflujo" to 3),
    ),
    OfflineDomain(
      id = "sueno",
      protocolId = "sueno_profundo",
      displayTitle = "Descenso al Sueño Profundo (4 fases)",
      summary = "Insomnio, desvelo y mente activa en la noche.",
      benefits = "Acompaña la transición gradual desde vigilia serena (Alfa) hacia relajación profunda (Theta) y descanso reparador (Delta 2 Hz).",
      guide = "Atenúa luces, usa audífonos cómodos y evita pantallas brillantes. Permite que cada etapa desacelere tu respiración.",
      rationale = "Progresión EEG natural Alfa → Theta → Delta sobre portadoras cálidas graves (432 Hz, 200 Hz, 136.1 Hz).",
      keywords = listOf("dormir" to 4, "insomnio" to 5, "sueño" to 4, "sueno" to 4, "desvelo" to 4, "noche" to 2, "madrugada" to 3, "despertar" to 2, "descansar" to 2),
    ),
    OfflineDomain(
      id = "vascular",
      protocolId = "equilibrio_vascular",
      displayTitle = "Coherencia Cardíaca y Calma Vagal",
      summary = "Palpitaciones por estrés, pulso acelerado y agitación.",
      benefits = "Sincroniza la respiración rítmica con portadoras cálidas y la resonancia terrestre Schumann (7.83 Hz) para recuperar serenidad.",
      guide = "Inhala en 5 segundos y exhala en 5 segundos con audífonos a volumen bajo. (Si hay dolor de pecho real, consulta primero a un médico.)",
      rationale = "Anclaje 8D suave seguido de binaural Schumann y cierre en tono puro coherente.",
      keywords = listOf("cardíac" to 4, "cardiac" to 4, "presión" to 3, "presion" to 3, "pulso" to 4, "palpitac" to 4, "taquicard" to 4, "agitado" to 2, "agitada" to 2),
    ),
    OfflineDomain(
      id = "dolor",
      protocolId = "dolor_fisico",
      displayTitle = "Alivio de Tensión y Dolor Muscular",
      summary = "Cefalea tensional, cuello rígido, espalda y sobrecarga física.",
      benefits = "Alterna portadora grave de enraizamiento (128 Hz y 174 Hz) con pulso Theta/Delta suave para invitar a soltar la coraza muscular.",
      guide = "Afloja mandíbula, hombros y entrecejo al exhalar. Mantén el volumen suave y confortable.",
      rationale = "Portadoras graves (174 Hz / 128 Hz) resultan menos fatigantes ante cefalea o tensión corporal.",
      keywords = listOf("dolor" to 3, "cabeza" to 4, "migraña" to 4, "migrana" to 4, "muscular" to 4, "espalda" to 4, "cuello" to 4, "hombro" to 3, "inflamación" to 3, "inflamacion" to 3, "contractur" to 4, "articul" to 3, "físico" to 2, "fisico" to 2),
    ),
    OfflineDomain(
      id = "estres",
      protocolId = "antiestres_samay",
      displayTitle = "Serenidad Samay Antiestrés",
      summary = "Ansiedad laboral, mente saturada, agobio y nerviosismo.",
      benefits = "Desacelera el ruido mental mediante órbita 8D suave, onda Alfa/Schumann de regulación y cierre estable en 432 Hz puro.",
      guide = "Cierra los ojos en las fases con audífonos. Exhala más largo de lo que inhalas (4 s / 6 s).",
      rationale = "Entrar con 8D rompe la rumiación mental; luego binaural Alfa/Schumann estabiliza el sistema nervioso.",
      keywords = listOf("estrés" to 4, "estres" to 4, "ansiedad" to 5, "nervios" to 3, "calma" to 2, "agobio" to 4, "tensión" to 2, "tension" to 2, "pánico" to 4, "panico" to 4, "preocup" to 3, "abrumad" to 4),
    ),
    OfflineDomain(
      id = "tristeza",
      protocolId = "liberacion_tristeza",
      displayTitle = "Renovación Emocional y Ánimo",
      summary = "Tristeza, apatía, desgano o sobrecarga emocional.",
      benefits = "Acompaña con calidez sin forzar euforia: contención emocional en 639 Hz, apertura suave en 417 Hz y luminosidad serena en Alfa.",
      guide = "Permite sentir sin juzgar. Apoya una mano en el pecho durante la fase de cierre en tono puro.",
      rationale = "Contención primero (Theta suave + 639 Hz) antes de movilizar energía con 8D activo suave (417 Hz).",
      keywords = listOf("triste" to 4, "desánimo" to 4, "desanimo" to 4, "apatía" to 4, "apatia" to 4, "llorar" to 3, "melancol" to 4, "tristeza" to 4, "depres" to 4, "vacío" to 3, "vacio" to 3, "desgano" to 4),
    ),
    OfflineDomain(
      id = "enfoque",
      protocolId = "claridad_mental",
      displayTitle = "Enfoque Lúcido y Estudio Activo",
      summary = "Niebla mental, dispersión, exámenes o trabajo creativo.",
      benefits = "Ordena la atención con Alfa (10 Hz) estable, refuerza la memoria de trabajo con Gamma suave (40 Hz breve) y cierra en 528 Hz claro.",
      guide = "Usa audífonos a volumen bajo-medio mientras lees, planificas o estudias con postura erguida.",
      rationale = "Fase Alfa de preparación seguida de núcleo breve de claridad cognitiva y aterrizaje sin fatiga.",
      keywords = listOf("concentra" to 5, "estudio" to 4, "estudiar" to 4, "enfoque" to 4, "memoria" to 4, "claridad" to 3, "examen" to 4, "niebla" to 3, "distra" to 3, "productiv" to 3),
    ),
    OfflineDomain(
      id = "prosperidad",
      protocolId = "prosperidad_material",
      displayTitle = "Firmeza Interior y Prosperidad",
      summary = "Miedo a la escasez, bloqueo en metas y seguridad personal.",
      benefits = "Trabaja confianza basal (396 Hz + 136.1 Hz Ohm), enfoque en decisiones (Alfa 10 Hz) y determinación serena.",
      guide = "Define una sola acción concreta antes de iniciar y repite tu mantra con voz firme al finalizar.",
      rationale = "Enraizamiento en portadora grave antes de inducir foco ejecutivo Alfa y cierre de confianza.",
      keywords = listOf("dinero" to 4, "prosper" to 5, "abundancia" to 5, "escasez" to 4, "finan" to 4, "riqueza" to 4, "empleo" to 3, "trabajo" to 2, "negocio" to 3, "meta" to 2, "éxito" to 3, "exito" to 3),
    ),
    OfflineDomain(
      id = "amor",
      protocolId = "amor_propio_perdon",
      displayTitle = "Apertura del Corazón y Perdón",
      summary = "Duelo afectivo, rencor, heridas de pareja o autoestima.",
      benefits = "Combina la calidez de 639 Hz y 432 Hz con ondas Theta suaves para facilitar compasión, perdón y descanso emocional.",
      guide = "Busca un espacio íntimo y silencioso. Coloca ambas manos en el centro del pecho en las fases de tono puro.",
      rationale = "Ambiente envolvente suave, núcleo emocional Theta + 639 Hz y cierre de integración cálida.",
      keywords = listOf("amor" to 4, "pareja" to 4, "perdón" to 5, "perdon" to 5, "corazón" to 4, "corazon" to 4, "relación" to 3, "relacion" to 3, "duelo" to 5, "soledad" to 4, "rencor" to 4, "autoestima" to 4),
    ),
    OfflineDomain(
      id = "vitalidad",
      protocolId = "vitalidad_total",
      displayTitle = "Recarga Vital y Energía Serena",
      summary = "Agotamiento, pesadez matinal y falta de impulso.",
      benefits = "Reactiva suavemente el tono vital combinando 285 Hz, resonancia Ohm (136.1 Hz) y pulso Alfa ascendente sin sobreestimular.",
      guide = "Ideal por la mañana o a media tarde, hidratándote antes y respirando amplio.",
      rationale = "Transición progresiva desde descanso hacia alerta serena (Schumann → Alfa → 8D activo leve).",
      keywords = listOf("fatiga" to 5, "cansancio" to 4, "energía" to 3, "energia" to 3, "vital" to 3, "agotad" to 5, "debilidad" to 3, "sueño de día" to 3, "sin fuerzas" to 4),
    ),
    OfflineDomain(
      id = "respiracion",
      protocolId = "antiestres_samay",
      displayTitle = "Expansión Respiratoria y Calma Torácica",
      summary = "Tensión al respirar por estrés, suspiros constantes o rigidez.",
      benefits = "Establece un ritmo respiratorio amplio y fluido mediante 8D lento, Schumann (7.83 Hz) y cierre cálido en 432 Hz.",
      guide = "Abre los hombros suavemente y alarga la exhalación sin forzar el aire.",
      rationale = "Frecuencias armónicas suaves acompañadas de conteo respiratorio 4-2-6 para soltar el diafragma.",
      keywords = listOf("respir" to 4, "pecho apretado" to 4, "suspir" to 3, "diafragma" to 4, "aire" to 2, "pulmón" to 3, "pulmon" to 3),
    ),
    OfflineDomain(
      id = "expresion",
      protocolId = "claridad_mental",
      displayTitle = "Claridad Expresiva y Creatividad",
      summary = "Bloqueo creativo, inseguridad al hablar o garganta tensa.",
      benefits = "Armoniza la expresión y la fluidez creativa combinando 741 Hz, 417 Hz y ondas Alfa/Theta de inspiración tranquila.",
      guide = "Relaja lengua y mandíbula; tararea suavemente durante la fase final en tono puro.",
      rationale = "Fase de suelta 8D, núcleo Theta creativo + 417 Hz, claridad en 741 Hz y cierre en tono puro.",
      keywords = listOf("creativ" to 4, "hablar" to 3, "voz" to 3, "garganta" to 4, "expres" to 4, "comunic" to 3, "escribir" to 3, "inspirac" to 4),
    ),
  )

  private fun classifyBestDomain(q: String): OfflineDomain {
    var best = domains.first { it.id == "estres" }
    var bestScore = -1
    for (domain in domains) {
      var score = 0
      for ((kw, weight) in domain.keywords) {
        if (q.contains(kw)) score += weight
      }
      if (score > bestScore) {
        bestScore = score
        best = domain
      }
    }
    return best
  }

  private fun buildFourPhaseSequence(domain: OfflineDomain): List<TherapyPhaseStep> =
    when (domain.id) {
      "sueno" -> listOf(
        step(0, "Entrada", 432.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#3B82F6", "Azul crepúsculo", "Desacelerar el ruido mental", "Inhala 4 s · exhala 6 s", "Suelto todo pendiente del día; mi mente se aquieta."),
        step(1, "Núcleo 1", 200.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 6, "#4F46E5", "Índigo profundo", "Descenso a calma Theta", "Exhala largo y suelta los párpados", "Cada respiración me lleva a un silencio reparador."),
        step(2, "Núcleo 2", 136.1, SoundMode.BINAURAL, 2.0, OrbitSpeed.SLOW, 6, "#1E1B4B", "Azul noche", "Inducción Delta de descanso", "Respira suave y natural sin contar", "Mi cuerpo descansa seguro, liviano y en paz."),
        step(3, "Cierre", 174.0, SoundMode.PURE_TONE, 2.0, OrbitSpeed.SLOW, 3, "#141A33", "Luz tenue nocturna", "Integración hacia el sueño", "Deja el teléfono y descansa", "Confío en la noche y me entrego al descanso profundo."),
      )
      "dolor" -> listOf(
        step(0, "Entrada", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#F59E0B", "Ámbar cálido", "Preparar el cuerpo y bajar alerta", "Inhala 4 s · exhala 6 s soltando hombros", "Permito que mi cuerpo se afloje suavemente."),
        step(1, "Núcleo 1", 174.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#D96B27", "Terracota", "Relajación profunda del tejido tenso", "Suelta mandíbula y frente al exhalar", "El calor y la calma envuelven cada músculo tenso."),
        step(2, "Núcleo 2", 128.0, SoundMode.BINAURAL, 2.5, OrbitSpeed.SLOW, 5, "#B45309", "Cobre sereno", "Descarga física progresiva", "Respiración baja hacia el abdomen", "Libero toda carga física; el alivio fluye en mí."),
        step(3, "Cierre", 285.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 2, "#F5D36F", "Oro solar", "Integración y confort corporal", "Mueve dedos suavemente al terminar", "Mi organismo recupera ligereza, equilibrio y bienestar."),
      )
      "digestivo" -> listOf(
        step(0, "Entrada", 528.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#FBBF24", "Dorado suave", "Soltar tensión nerviosa mental", "Inhala 4 s · exhala 6 s", "Suelto la prisa y llevo calma a mi centro."),
        step(1, "Núcleo 1", 432.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#FDD835", "Amarillo dorado", "Regulación parasimpática Schumann", "Mano cálida sobre el abdomen", "Mi vientre se relaja y respira en armonía."),
        step(2, "Núcleo 2", 528.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 4, "#F59E0B", "Ámbar solar", "Estabilización abdominal pura", "Respiración diafragmática lenta", "Asimilo este momento con suavidad y ligereza."),
        step(3, "Cierre", 256.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#40E0D0", "Turquesa claro", "Integración tranquila", "Exhala suave sin apretar", "Mi centro vital está sereno, tibio y en paz."),
      )
      "enfoque" -> listOf(
        step(0, "Entrada", 432.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.HARMONIC, 2, "#38BDF8", "Celeste claro", "Despejar distracciones", "Inhala 4 s · exhala 4 s", "Dejo fuera el ruido; elijo un solo foco."),
        step(1, "Núcleo 1", 741.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 5, "#1E88E5", "Azul cielo", "Vigilia serena Alfa", "Postura erguida y mirada descansada", "Mi mente está ordenada, lúcida y receptiva."),
        step(2, "Núcleo 2", 512.0, SoundMode.BINAURAL, 40.0, OrbitSpeed.SLOW, 4, "#7C3AED", "Violeta claro", "Claridad cognitiva Gamma breve", "Respiración uniforme y tranquila", "Conecto ideas con precisión y serenidad."),
        step(3, "Cierre", 528.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 2, "#2DD4BF", "Turquesa nítido", "Fijar aprendizaje sin fatiga", "Tres exhalaciones lentas", "Confío en mi memoria, criterio y claridad."),
      )
      "amor" -> listOf(
        step(0, "Entrada", 432.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#F472B6", "Rosa suave", "Suavizar defensas emocionales", "Inhala al pecho · exhala soltando", "Abro espacio para la calma y la compasión."),
        step(1, "Núcleo 1", 639.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#EC4899", "Rosa armonía", "Apertura emocional Theta", "Mano suave en el centro del pecho", "Perdono con serenidad y honro mi historia."),
        step(2, "Núcleo 2", 528.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 4, "#43A047", "Verde esmeralda", "Coherencia afectiva pura", "Inhala 5 s · exhala 5 s", "Me trato con respeto, ternura y gratitud."),
        step(3, "Cierre", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#34D399", "Esmeralda claro", "Enraizamiento cálido", "Siente los pies firmes en el suelo", "Mi corazón descansa en paz y amor genuino."),
      )
      "tristeza" -> listOf(
        step(0, "Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#FDBA74", "Durazno cálido", "Contención suave sin forzar", "Respiración cálida y pausada", "Acepto cómo me siento hoy con amabilidad."),
        step(1, "Núcleo 1", 639.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#43A047", "Verde esperanza", "Alivio emocional Theta", "Exhala soltando el nudo en el pecho", "La pesadez se transforma en comprensión."),
        step(2, "Núcleo 2", 417.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.HARMONIC, 4, "#FB8C00", "Naranja vital", "Movilizar ánimo con suavidad", "Inhala profundo abriendo hombros", "Una luz nueva y tranquila amanece en mí."),
        step(3, "Cierre", 528.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 3, "#F5D36F", "Oro solar", "Integración luminosa", "Sonrisa suave interna al exhalar", "Renazco paso a paso con esperanza y fuerza."),
      )
      "vitalidad" -> listOf(
        step(0, "Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 2, "#D96B27", "Terracota", "Enraizar antes de recargar", "Inhala por nariz · exhala firme", "Conecto con la tierra y recupero base."),
        step(1, "Núcleo 1", 285.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 4, "#F5D36F", "Oro solar", "Recuperación armónica Schumann", "Respiración profunda y constante", "Mi cuerpo se nutre de energía limpia y serena."),
        step(2, "Núcleo 2", 417.0, SoundMode.BINAURAL, 12.0, OrbitSpeed.SLOW, 4, "#FB8C00", "Naranja vital", "Activación Beta baja sin estrés", "Alarga suavemente la inhalación", "La vitalidad circula clara por todo mi ser."),
        step(3, "Cierre", 528.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.HARMONIC, 2, "#40E0D0", "Turquesa brillante", "Integrar frescura y foco", "Estira hombros suavemente al acabar", "Avanzo hoy con calma, energía y presencia."),
      )
      "prosperidad" -> listOf(
        step(0, "Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#B91C1C", "Rubí tierra", "Estabilizar seguridad basal", "Pies firmes y respiración estable", "Suelto el miedo; estoy firme y presente."),
        step(1, "Núcleo 1", 396.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#E53935", "Rojo rubí", "Liberar bloqueo y tensión", "Exhala toda duda o escasez", "Reconozco mi valor y mi capacidad real."),
        step(2, "Núcleo 2", 528.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 5, "#FDD835", "Dorado claro", "Claridad en decisiones Alfa", "Visualiza una meta concreta de hoy", "Actúo con orden, determinación y confianza."),
        step(3, "Cierre", 432.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.SLOW, 2, "#F5C86B", "Ámbar solar", "Integrar serenidad y abundancia", "Tres respiraciones profundas de gratitud", "La prosperidad llega cuando actúo en equilibrio."),
      )
      "vascular" -> listOf(
        step(0, "Entrada", 432.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#2DD4BF", "Turquesa sereno", "Desacelerar el ritmo mental", "Inhala 4 s · exhala 6 s", "Bajo el ritmo; estoy seguro en este instante."),
        step(1, "Núcleo 1", 639.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#43A047", "Verde esmeralda", "Coherencia Schumann vagal", "Inhala 5 s · exhala 5 s rítmico", "Mi pulso acompaña la calma de mi respiración."),
        step(2, "Núcleo 2", 256.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 4, "#0D9488", "Verde agua", "Descenso parasimpático Theta", "Exhala suave sin contener el aire", "Todo mi pecho se abre en serenidad."),
        step(3, "Cierre", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#6EE7B7", "Menta suave", "Estabilización final", "Respira natural y reposa un minuto", "Recupero equilibrio, calma y estabilidad interior."),
      )
      "expresion" -> listOf(
        step(0, "Entrada", 432.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.SLOW, 3, "#38BDF8", "Azul cielo", "Soltar rigidez mental", "Relaja mandíbula y hombros", "Permito que mis ideas fluyan sin presión."),
        step(1, "Núcleo 1", 417.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 4, "#FB8C00", "Naranja suave", "Imaginación creativa Theta", "Respira hondo y deja venir imágenes", "Mi creatividad nace libre, clara y auténtica."),
        step(2, "Núcleo 2", 741.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 5, "#1E88E5", "Azul claro", "Expresión ordenada Alfa", "Siente la garganta amplia y suelta", "Expreso mi verdad con serenidad y firmeza."),
        step(3, "Cierre", 639.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 3, "#40E0D0", "Turquesa armónico", "Integrar comunicación amable", "Tararea suave si lo deseas", "Mi voz transmite claridad, calma y confianza."),
      )
      else -> listOf(
        step(0, "Entrada", 528.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.SLOW, 3, "#40E0D0", "Ámbar / Turquesa", "Romper la rumiación con 8D suave", "Inhala 4 s · exhala 6 s", "Suelto la urgencia; aquí y ahora estoy a salvo."),
        step(1, "Núcleo 1", 432.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#2DD4BF", "Turquesa", "Regulación nerviosa Schumann", "Exhala más largo de lo que inhalas", "Mi sistema nervioso vuelve a su ritmo natural."),
        step(2, "Núcleo 2", 256.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#60A5FA", "Azul calma", "Descarga mental Theta profunda", "Afloja entrecejo, cuello y manos", "Cada pensamiento pasa como una nube serena."),
        step(3, "Cierre", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 2, "#F5C86B", "Ámbar cálido", "Integración estable y lúcida", "Tres respiraciones tranquilas", "Regreso al presente en equilibrio y paz."),
      )
    }

  private fun step(
    index: Int,
    title: String,
    carrierHz: Double,
    mode: SoundMode,
    beatHz: Double,
    orbit: OrbitSpeed,
    minutes: Int,
    hex: String,
    colorName: String,
    purpose: String,
    breath: String,
    mantra: String,
  ): TherapyPhaseStep =
    TherapyPhaseStep(
      phaseIndex = index,
      phaseTitle = title,
      carrierHz = carrierHz,
      soundMode = mode,
      beatHz = beatHz,
      orbitSpeed = orbit,
      durationMinutes = minutes,
      lightColorHex = hex,
      lightColorName = colorName,
      lightColor = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color(0xFF40E0D0)),
      purpose = purpose,
      breathGuide = breath,
      mantra = mantra,
    )

  private fun pickNonRepeatingMantra(
    domainId: String,
    query: String,
    recentMantras: Set<String>,
    fallback: String,
  ): String {
    val pool = when (domainId) {
      "digestivo" -> listOf(
        "Mi centro vital está tibio y receptivo; asimilo la vida con paz y ligereza.",
        "Libero todo nudo y tensión en mi vientre; la armonía fluye suavemente en mí.",
        "Mi estómago descansa de toda preocupación; el equilibrio natural retorna.",
        "Respiro profundo hacia el abdomen; cada exhalación suelta la pesadez interna.",
        "Mi cuerpo procesa el día con serenidad, calidez y calma digestiva.",
      )
      "sueno" -> listOf(
        "Suelto el peso del día; mi mente desciende suavemente hacia el descanso profundo.",
        "La noche me envuelve en calma; mi cuerpo se entrega al sueño reparador.",
        "Cada exhalación disuelve la vigilia; duermo sereno y amanezco renovado.",
        "El silencio acuna mis pensamientos; el descanso llega sin esfuerzo.",
        "Confío en el ritmo de la noche; mi mente se apaga en completa paz.",
      )
      "estres" -> listOf(
        "Inhalo luz y serenidad; exhalo toda prisa, exigencia y tensión acumulada.",
        "Mi mente es un río cristalino; las preocupaciones pasan sin detenerme.",
        "Estoy anclado en el presente; aquí y ahora tengo espacio para respirar.",
        "Suelto el control excesivo; camino con serenidad paso a paso.",
        "Mi respiración es mi refugio; cada latido me devuelve al centro.",
      )
      "dolor" -> listOf(
        "Envío calma y alivio a cada fibra de mi cuerpo; la tensión se disuelve.",
        "Aflojo toda coraza muscular; la ligereza circula suave por mi espalda y cuello.",
        "Respiro hacia el alivio; mi cuerpo suelta la rigidez y descansa.",
        "Escucho el mensaje de mi cuerpo y le respondo con quietud y cuidado.",
        "Cada exhalación ablanda la molestia y devuelve confort natural.",
      )
      "tristeza" -> listOf(
        "La esperanza amanece suave en mi pecho; acepto este momento con ternura.",
        "Merezco sentir calma y alivio; mi ánimo se eleva paso a paso.",
        "Mis emociones pasan como lluvia fértil; mi fortaleza renace en silencio.",
        "Permito que una luz cálida abrace mi corazón y alivie la pesadez.",
        "Aún en días grises, la paz interior permanece disponible para mí.",
      )
      "enfoque" -> listOf(
        "Mi mente está lúcida, enfocada y despejada de toda neblina mental.",
        "Elijo una tarea a la vez; comprendo con facilidad y decido con calma.",
        "Cada pensamiento se ordena con precisión, claridad y serenidad.",
        "Mi atención permanece firme y tranquila sin prisa ni agotamiento.",
        "Aprendo con soltura y confío en la claridad de mi criterio.",
      )
      "prosperidad" -> listOf(
        "La abundancia llega a mi vida cuando actúo con orden, firmeza y gratitud.",
        "Suelto el miedo a la carencia; mis talentos crean valor real cada día.",
        "Merezco bienestar integral; tomo decisiones financieras con serenidad.",
        "Abro puertas nuevas con constancia, claridad y confianza interior.",
        "Construyo estabilidad paso a paso con calma y determinación.",
      )
      "amor" -> listOf(
        "Mi corazón está abierto al perdón genuino y a los vínculos sanos.",
        "Me trato con respeto y compasión; cultivo paz dentro de mí.",
        "Suelto el rencor pasado; doy espacio al afecto sincero y equilibrado.",
        "Honro lo vivido y me abro con serenidad a nuevas etapas.",
        "Merezco relaciones tranquilas, claras y recíprocas.",
      )
      "vitalidad" -> listOf(
        "Mi cuerpo se recarga con energía limpia, serena y constante.",
        "El cansancio se suaviza; mi respiración despierta fuerza tranquila.",
        "Recupero impulso paso a paso sin forzar ni agotarme.",
        "Cada célula descansa primero y luego renueva su vitalidad.",
        "Avanzo hoy con presencia, claridad y ritmo equilibrado.",
      )
      else -> listOf(
        fallback,
        "Cultivo armonía, pausa y gratitud en cada respiración consciente.",
        "Mi vibración se ordena con suavidad; hoy elijo calma y equilibrio.",
        "Escucho el silencio y permito que el sonido me devuelva claridad.",
      )
    }

    val normalizedRecent = recentMantras.map { it.trim().lowercase() }.toSet()
    val candidates = pool.filterNot { it.trim().lowercase() in normalizedRecent }
    val activePool = if (candidates.isNotEmpty()) candidates else pool
    val hash = abs((query + System.nanoTime().toString()).hashCode())
    return activePool[hash % activePool.size]
  }

  private fun buildExpertExplanation(
    protocol: TreatmentProtocol,
    query: String,
    mantra: String,
    phases: List<TherapyPhaseStep>,
    rationale: String,
    safetyAlert: String?,
  ): String {
    val totalMin = phases.sumOf { it.durationMinutes }
    return buildString {
      append("He analizado tu consulta (\"$query\") y diseñé un **protocolo multifase de ${phases.size} etapas** ($totalMin min) usando modos de audio **independientes** en cada fase.\n\n")
      if (!safetyAlert.isNullOrBlank()) {
        append("⚠️ **Seguridad prioritaria:** $safetyAlert\n\n")
      }
      append("**${protocol.emoji} ${protocol.title}**\n")
      append("• **Criterio:** $rationale\n")
      append("• **Beneficio esperado:** ${protocol.benefits}\n\n")
      append("🎼 **Secuencia de fases:**\n")
      phases.forEachIndexed { idx, p ->
        append("${idx + 1}. **${p.phaseTitle}** (${p.durationMinutes} min): ${p.soundSpecLabel()} — ${p.purpose}\n")
      }
      append("\n✨ **Mantra Único para Esta Sesión:**\n\"$mantra\"\n\n")
      append("Pulsa **Siguiente · Configurar tratamiento** para revisar el resumen, grabar tu voz o enviarlo por QR.")
    }
  }
}
