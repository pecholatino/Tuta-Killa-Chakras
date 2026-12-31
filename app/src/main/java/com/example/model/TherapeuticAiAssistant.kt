package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

enum class AiResponseSource(val badgeLabel: String) {
  GEMINI_CLOUD("Gemini · Multifase"),
  OFFLINE_ENGINE("IA Experta Offline · Tuta Killa"),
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
  val clinicalDomainId: String? = null,
)

enum class MessageSender {
  USER,
  AI_EXPERT,
}

object TherapeuticAiAssistant {

  val sampleSuggestions = listOf(
    "No puedo dormir por la noche y tengo insomnio",
    "Siento mucha ansiedad y estrés en el trabajo",
    "Me duele la cabeza y tengo tensión en el cuello",
    "Tengo gastritis nerviosa y nudo en el estómago",
    "Aprieto la mandíbula y tengo bruxismo al despertar",
    "Siento tristeza profunda, duelo y falta de ánimo",
    "Necesito concentración y memoria para estudiar",
    "Tengo fatiga crónica y falta de energía vital",
    "Busco prosperidad, abundancia y seguridad",
    "Quiero sanar mi corazón, soltar rencor y perdonar",
    "Bloqueo creativo y miedo al hablar en público",
    "Quiero meditar profundamente y conectar con mis chakras",
  )

  private val redFlagKeywords = listOf(
    "dolor de pecho",
    "dolor en el pecho",
    "opresión en el pecho",
    "opresion en el pecho",
    "no puedo respirar",
    "falta de aire",
    "dificultad respiratoria",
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
    "embarazo de riesgo",
    "infarto",
    "derrame",
    "pérdida de visión",
    "perdida de vision",
  )

  fun getInitialGreeting(): ChatMessage {
    return ChatMessage(
      id = "greeting_0",
      sender = MessageSender.AI_EXPERT,
      text = """
        Bienvenido a tu espacio terapéutico Tuta Killa.

        Estoy preparado con un **motor naturopático y psicoacústico avanzado** en tu dispositivo para diseñar sesiones personalizadas según tus necesidades de hoy:

        • **Sueño y Descanso:** Insomnio, desvelo nocturno, bruxismo.
        • **Serenidad:** Alivio de estrés, sobrecarga, calma vagal.
        • **Alivio Físico:** Tensión en cuello, espalda, cefaleas tensionales.
        • **Bienestar Digestivo:** Nudos de estómago, digestión emocional.
        • **Paz Interior:** Procesos de duelo, desánimo, perdón y autoestima.
        • **Claridad Mental:** Enfoque para estudio, disipación de niebla mental.
        • **Energía y Armonía:** Recarga vital, equilibrio de chakras y Samay andino.

        Cuéntame cómo te sientes o qué deseas trabajar hoy. Crearé para ti un **tratamiento secuencial de 4 fases** con sus frecuencias y un mantra dedicado.
      """.trimIndent(),
      source = AiResponseSource.OFFLINE_ENGINE,
    )
  }

  fun detectSafetyAlert(query: String): Pair<Boolean, String?> {
    val q = normalize(query)
    val hasSuicidal = q.contains("suicid") || q.contains("quitarme la vida") || q.contains("autolesi") || q.contains("hacerme daño") || q.contains("hacerme dano")
    if (hasSuicidal) {
      return true to "Aviso prioritario: si estás atravesando un momento de crisis o sufrimiento extremo, busca apoyo inmediato de personas de confianza, una línea local de ayuda psicológica o servicios de urgencias. Este asistente es solo un acompañamiento complementario de relajación sonora."
    }
    val hasRedFlag = redFlagKeywords.any { q.contains(normalize(it)) }
    if (hasRedFlag) {
      return true to "Aviso de seguridad médica: los síntomas descritos sugieren una condición física que requiere valoración presencial por un profesional de la salud. La psicoacústica no sustituye la medicina clínica ni diagnósticos formales."
    }
    return false to null
  }

  private fun normalize(text: String): String {
    val lower = text.lowercase()
    return lower
      .replace('á', 'a')
      .replace('é', 'e')
      .replace('í', 'i')
      .replace('ó', 'o')
      .replace('ú', 'u')
      .replace('ü', 'u')
      .replace('ñ', 'n')
  }

  data class ClinicalDomain(
    val id: String,
    val baseProtocolId: String,
    val category: ProtocolCategory,
    val emoji: String,
    val baseTitle: String,
    val summary: String,
    val benefits: String,
    val guide: String,
    val rationale: String,
    val defaultKeywords: List<Pair<String, Int>>,
    val phaseTemplates: List<PhaseTemplate>,
    val mantras: List<String>,
  )

  data class PhaseTemplate(
    val title: String,
    val carrierHz: Double,
    val soundMode: SoundMode,
    val beatHz: Double,
    val orbitSpeed: OrbitSpeed,
    val durationMinutes: Int,
    val hexColor: String,
    val colorName: String,
    val purpose: String,
    val breathGuide: String,
    val defaultMantra: String,
  )

  private val clinicalDomains: List<ClinicalDomain> = listOf(
    // 1. INSOMNIO INICIAL & DIFICULTAD PARA DORMIR
    ClinicalDomain(
      id = "sueno_insomnio",
      baseProtocolId = "sueno_profundo",
      category = ProtocolCategory.SALUD,
      emoji = "🌙",
      baseTitle = "Descenso al Sueño Profundo y Reparador",
      summary = "Dificultad para conciliar, rumiación mental nocturna y sobrealerta.",
      benefits = "Desconecta la hiperactividad cortical mediante inducción 8D relajante y desciende las ondas cerebrales hacia ritmo Theta (5 Hz) y Delta reparador (2 Hz).",
      guide = "Atenúa la iluminación del dormitorio, ponte audífonos confortables, acuéstate boca arriba y deja que tu respiración se ralentice sin esfuerzo.",
      rationale = "Transición EEG progresiva Alfa (8D) → Theta profundo → Delta regenerador con portadoras armónicas cálidas (432 Hz y 136.1 Hz Ohm).",
      defaultKeywords = listOf(
        "insomnio" to 6, "dormir" to 5, "sueno" to 5, "desvelo" to 5, "noche" to 4,
        "acostar" to 4, "cama" to 3, "dormirme" to 5, "no puedo dormir" to 6, "conciliar" to 5,
        "mente activa de noche" to 5, "trasnochar" to 4, "vigilia" to 4,
        "no pego el ojo" to 6, "duermo mal" to 6, "mal dormir" to 5, "desvelado" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#3B82F6", "Azul crepúsculo", "Desacelerar el flujo mental", "Inhala 4 s · exhala 6 s", "Dejo ir todo pendiente del día; mi mente se aquieta."),
        PhaseTemplate("Núcleo 1", 200.0, SoundMode.BINAURAL, 5.0, OrbitSpeed.SLOW, 6, "#4F46E5", "Índigo profundo", "Transición hipnagógica Theta", "Exhala largo y suelta los párpados", "Cada respiración me sumerge en una calma profunda y segura."),
        PhaseTemplate("Núcleo 2", 136.1, SoundMode.BINAURAL, 2.0, OrbitSpeed.SLOW, 6, "#1E1B4B", "Azul noche", "Inducción Delta de sueño", "Respira suave y natural sin forzar", "Mi cuerpo descansa liviano, confiado y en completa paz."),
        PhaseTemplate("Cierre", 174.0, SoundMode.PURE_TONE, 1.5, OrbitSpeed.SLOW, 3, "#141A33", "Luz tenue nocturna", "Integración y descanso", "Deja el teléfono a un lado y descansa", "Me entrego a un sueño reparador y profundo hasta el amanecer.")
      ),
      mantras = listOf(
        "Suelto el peso del día; mi mente desciende suavemente hacia el descanso profundo.",
        "La noche me envuelve en calma; mi cuerpo se entrega al sueño reparador.",
        "Cada exhalación disuelve la vigilia; duermo sereno y amanezco renovado.",
        "El silencio acuna mis pensamientos; el descanso llega sin esfuerzo.",
        "Confío en el ritmo de la noche; mi mente se apaga en completa paz.",
        "Estoy a salvo aquí en mi cama; permito que el sueño me abrace con ternura.",
        "Libero los pensamientos inconclusos; mañana será un nuevo despertar en calma."
      )
    ),

    // 2. DESVELO DE MADRUGADA & SUEÑO INTERRUMPIDO
    ClinicalDomain(
      id = "sueno_desvelo",
      baseProtocolId = "sueno_profundo",
      category = ProtocolCategory.SALUD,
      emoji = "🌌",
      baseTitle = "Retorno Sereno al Sueño de Madrugada",
      summary = "Despertar entre 2 y 4 AM con taquicardia o pensamientos intrusivos.",
      benefits = "Frena el pico nocturno de cortisol mediante resonancia Ohm 136.1 Hz y pulso Delta profundo continuo sin estímulos auditivos invasivos.",
      guide = "No mires el reloj ni enciendas luces brillantes. Mantén los ojos cerrados y escucha a volumen mínimo concentrándote en el peso de tu cuerpo.",
      rationale = "Uso directo de portadoras muy bajas en tono puro y binaural Delta (1.5-2.0 Hz) para evitar sobreestimulación.",
      defaultKeywords = listOf(
        "madrugada" to 5, "despierto a las" to 5, "despertar de noche" to 5, "desvelo a las 3" to 6,
        "interrumpido" to 4, "sueno ligero" to 4, "pesadillas" to 4, "sobresalto" to 4, "despertarme" to 4
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 136.1, SoundMode.PURE_TONE, 2.5, OrbitSpeed.SLOW, 3, "#1E1B4B", "Azul noche", "Frenar la sobrealerta nocturna", "Inhala lento · exhala largo", "Todo está bien; este es mi espacio sagrado de descanso."),
        PhaseTemplate("Núcleo 1", 174.0, SoundMode.BINAURAL, 2.0, OrbitSpeed.SLOW, 6, "#141A33", "Sombra nocturna", "Reinducción Delta 2 Hz", "Siente el peso de tu cabeza en la almohada", "No necesito resolver nada ahora; me entrego a la noche."),
        PhaseTemplate("Núcleo 2", 128.0, SoundMode.BINAURAL, 1.5, OrbitSpeed.SLOW, 6, "#0F172A", "Negro índigo", "Profundización del sueño", "Respiración casi imperceptible", "El descanso me envuelve de nuevo con calidez y protección."),
        PhaseTemplate("Cierre", 432.0, SoundMode.PURE_TONE, 2.0, OrbitSpeed.SLOW, 3, "#1E293B", "Crepúsculo íntimo", "Sellado hipnótico", "Suelta el cuerpo por completo", "Duermo tranquilo y en paz hasta el nuevo día.")
      ),
      mantras = listOf(
        "La noche sigue siendo mi refugio; suelto la necesidad de velar y descanso.",
        "Mi mente regresa a la quietud; el sueño vuelve a mí de manera natural.",
        "No hay urgencias a esta hora; confío en el reposo sagrado de mi cuerpo.",
        "Inhalo el silencio de la madrugada; exhalo toda duda y vuelvo a dormir."
      )
    ),

    // 3. BRUXISMO & TENSIÓN MANDIBULAR (ATM)
    ClinicalDomain(
      id = "dolor_bruxismo",
      baseProtocolId = "dolor_fisico",
      category = ProtocolCategory.SALUD,
      emoji = "🦷",
      baseTitle = "Desbloqueo Mandibular y Alivio de Bruxismo",
      summary = "Apretar dientes, tensión en mandíbula, dolor de oído y maseteros rígidos.",
      benefits = "Favorece la descompresión de la articulación temporomandibular (ATM) acoplando 174 Hz y 128 Hz con relajación del nervio trigémino.",
      guide = "Separa ligeramente los labios y deja caer la lengua en el piso de la boca. Al exhalar, siente cómo se afloja la mandíbula y los pómulos.",
      rationale = "Las portadoras bajas de 174 Hz y 128 Hz resuenan en tejido óseo y fascial ayudando a relajar la contracción refleja involuntaria.",
      defaultKeywords = listOf(
        "bruxismo" to 6, "apretar dientes" to 6, "mandibula" to 5, "masetero" to 5, "atm" to 5,
        "dientes" to 4, "rechinamiento" to 5, "aprieto" to 4, "morder" to 3, "masticar" to 3
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#F59E0B", "Ámbar cálido", "Aflojar el rostro", "Inhala por nariz · suelta el aire por boca", "Permito que mi mandíbula se separe y caiga relajada."),
        PhaseTemplate("Núcleo 1", 174.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#D96B27", "Terracota", "Descompresión muscular ATM", "Punta de la lengua suave detrás de los dientes", "Libero toda la tensión que guardaba en mi boca."),
        PhaseTemplate("Núcleo 2", 128.0, SoundMode.BINAURAL, 3.5, OrbitSpeed.SLOW, 5, "#B45309", "Cobre sereno", "Descarga neurofascial", "Respira inflando el vientre, suelta la cara", "Suelto la necesidad de resistir; mi expresión se suaviza."),
        PhaseTemplate("Cierre", 528.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#FBBF24", "Dorado reparador", "Regeneración y calma", "Traga saliva suavemente y reposa", "Mi boca, cuello y mente descansan en perfecta liviandad.")
      ),
      mantras = listOf(
        "Suelto la presión de mis mandíbulas; permito que mi boca descanse en paz.",
        "No necesito apretar para sostener mi vida; suelto y confío.",
        "Mi rostro se ablanda; el alivio penetra profundamente en cada músculo.",
        "Libero las palabras no dichas y la tensión guardada; hoy elijo soltar."
      )
    ),

    // 4. ANSIEDAD AGUDA, CRISIS & AGOBIO
    ClinicalDomain(
      id = "estres_ansiedad_aguda",
      baseProtocolId = "antiestres_samay",
      category = ProtocolCategory.SALUD,
      emoji = "🌿",
      baseTitle = "Rescate Vagal y Calma Inmediata",
      summary = "Crisis de angustia, sensación de ahogo, taquicardia nerviosa y agobio.",
      benefits = "Estimula la rama parasimpática del nervio vago combinando órbita 8D suave de anclaje, resonancia Schumann 7.83 Hz y frecuencias Solfeggio 528 Hz.",
      guide = "Pon tus manos en el pecho o abdomen. Inhala en 4 segundos, haz una breve pausa y exhala en 6 segundos por la boca como empañando un espejo.",
      rationale = "El audio 8D rompe la espiral de rumiación cognitiva mientras el pulso binaural Schumann reajusta la frecuencia biológica del sistema nervioso.",
      defaultKeywords = listOf(
        "ansiedad" to 6, "panico" to 6, "crisis" to 5, "agobio" to 5, "asfixia" to 4,
        "taquicardia" to 5, "nervios" to 4, "angustia" to 5, "miedo repentino" to 5,
        "abrumad" to 4, "desesperad" to 4, "nerviosismo" to 4, "palpitac" to 4,
        "miedo" to 4, "hablar en publico" to 5, "sobrepensar" to 5, "temblor" to 4, "estresado" to 4
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 528.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#40E0D0", "Turquesa sereno", "Contención sonora envolvente", "Inhala 4 s · exhala 6 s", "Aquí y ahora estoy a salvo; esta sensación pasará."),
        PhaseTemplate("Núcleo 1", 432.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#2DD4BF", "Menta restaurador", "Sintonización vagal Schumann", "Exhala largo dejando caer los hombros", "Mi pulso se acompasa con la calma de la tierra."),
        PhaseTemplate("Núcleo 2", 256.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#38BDF8", "Azul cielo", "Descenso a relajación Theta", "Respira suave sin prisa", "La tormenta en mi mente se disipa; regresa la quietud."),
        PhaseTemplate("Cierre", 639.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#34D399", "Esmeralda suave", "Integración y seguridad", "Siente tus pies firmes en el suelo", "Habito mi cuerpo con serenidad, confianza y amor.")
      ),
      mantras = listOf(
        "Inhalo calma y presencia; exhalo todo miedo y urgencia irreal.",
        "Mi respiración es un ancla segura; este instante está lleno de paz.",
        "Estoy a salvo en mi cuerpo; permito que la serenidad vuelva a mí.",
        "La ansiedad es solo una ola pasajera; yo soy el océano profundo y en calma.",
        "Paso a paso, respiro a respiro, el equilibrio se restablece en mi ser."
      )
    ),

    // 5. ESTRÉS LABORAL, BURNOUT & SATURACIÓN
    ClinicalDomain(
      id = "estres_burnout",
      baseProtocolId = "antiestres_samay",
      category = ProtocolCategory.MENTE,
      emoji = "⚡",
      baseTitle = "Descompresión de Burnout y Sobrecarga Mental",
      summary = "Sobreesfuerzo laboral, multitarea extenuante y saturación mental.",
      benefits = "Desactiva el estado de alerta simpática constante devolviendo al cerebro el ritmo Alfa (10 Hz) para recuperar perspectiva y serenidad ejecutiva.",
      guide = "Cierra la computadora o aléjate de pantallas. Quítate zapatos, apoya pies en el suelo y escucha con audífonos mientras tomas unos sorbos de agua.",
      rationale = "Protocolo de descompresión secuencial que drena la saturación cognitiva antes de anclar en tono puro estabilizador.",
      defaultKeywords = listOf(
        "burnout" to 6, "estres" to 5, "trabajo" to 4, "saturad" to 5, "sobrecarga" to 5,
        "laboral" to 4, "agotamiento mental" to 5, "colapso" to 4, "mucho trabajo" to 4,
        "jefe" to 3, "oficina" to 3, "presion" to 4, "plazos" to 3
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.SLOW, 3, "#60A5FA", "Azul calma", "Drenar el ruido de la jornada", "Inhala 4 s · exhala 4 s pausado", "Pongo una pausa sagrada a mis obligaciones."),
        PhaseTemplate("Núcleo 1", 528.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 5, "#FBBF24", "Oro ámbar", "Reorganización mental Alfa", "Suelta el entrecejo y los brazos", "Mi mente se aclara; elijo lo esencial y suelto lo superfluo."),
        PhaseTemplate("Núcleo 2", 396.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 4, "#E53935", "Rojo rubí enraizante", "Soltar la autoexigencia", "Siente el apoyo firme de la silla", "Mi valor no depende del cansancio ni de la prisa."),
        PhaseTemplate("Cierre", 432.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 3, "#40E0D0", "Turquesa lúcido", "Claridad y equilibrio", "Estira suavemente la espalda", "Retomo mis tareas desde la serenidad y la lucidez.")
      ),
      mantras = listOf(
        "Tengo derecho a descansar; mi paz mental es mi mayor prioridad.",
        "Hago una cosa a la vez con calma, orden y claridad.",
        "Suelto la urgencia ajena; camino con mi propio ritmo sostenible.",
        "Renuncio a la autoexigencia destructiva y elijo la excelencia serena."
      )
    ),

    // 6. CEFALEA TENSIONAL & MIGRAÑA
    ClinicalDomain(
      id = "dolor_cefalea",
      baseProtocolId = "dolor_fisico",
      category = ProtocolCategory.SALUD,
      emoji = "💆",
      baseTitle = "Alivio Neurosensorial de Cefalea y Migraña",
      summary = "Dolor pulsátil de cabeza, sienes apretadas, fotofobia y pesadez craneal.",
      benefits = "Reduce la hiperreactividad trigémino-vascular empleando 174 Hz (frecuencia anestésica Solfeggio) y 128 Hz en ondas Theta sedantes.",
      guide = "Habitación a oscuras. Coloca una toalla fresca en la frente o nuca. Volumen muy bajo para no saturar los tímpanos.",
      rationale = "Las frecuencias sonoras muy graves reducen la vasodilatación dolorosa sin provocar rebote acústico.",
      defaultKeywords = listOf(
        "dolor de cabeza" to 6, "cefalea" to 6, "migrana" to 6, "cabeza" to 5, "sienes" to 5, "frente" to 4,
        "jaqueca" to 6, "pesadez en la cabeza" to 5, "craneo" to 4, "ojos cansados" to 4, "nuca" to 4
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.PURE_TONE, 6.0, OrbitSpeed.SLOW, 3, "#475569", "Gris suave sedante", "Atenuar estímulos sensoriales", "Respira lento y fresco por la nariz", "Permito que la pesadez de mi cabeza empiece a disolverse."),
        PhaseTemplate("Núcleo 1", 174.0, SoundMode.BINAURAL, 5.0, OrbitSpeed.SLOW, 5, "#D96B27", "Terracota cálido", "Sedación neuroacústica Solfeggio", "Exhala hacia los hombros y nuca", "El dolor se ablanda y pierde intensidad con cada respiro."),
        PhaseTemplate("Núcleo 2", 128.0, SoundMode.BINAURAL, 3.5, OrbitSpeed.SLOW, 5, "#B45309", "Cobre tierra", "Descarga de presión craneal", "Imagina un flujo fresco que limpia tu frente", "La presión cede; la frescura y el espacio regresan a mí."),
        PhaseTemplate("Cierre", 285.0, SoundMode.PURE_TONE, 6.0, OrbitSpeed.SLOW, 2, "#F5D36F", "Oro tenue", "Regeneración y confort", "Descansa en quietud absoluta", "Mi mente descansa en alivio, claridad y serenidad.")
      ),
      mantras = listOf(
        "Aflojo la presión de mi cabeza; el aire fresco despeja mi mente.",
        "Doy permiso a mis pensamientos para callar y a mi cabeza para descansar.",
        "La molestia se disuelve en el silencio; la calma se instala en mis sienes.",
        "Respiro alivio; cada célula craneal encuentra reposo y alivio profundo."
      )
    ),

    // 7. DOLOR DE CUELLO, ESPALDA & CONTRACTURAS
    ClinicalDomain(
      id = "dolor_espalda",
      baseProtocolId = "dolor_fisico",
      category = ProtocolCategory.SALUD,
      emoji = "🪨",
      baseTitle = "Liberación Miofascial de Cuello y Espalda",
      summary = "Trapecios contraídos, cuello tieso, lumbalgia y nudos musculares.",
      benefits = "Emite vibración profunda de 174 Hz y 285 Hz que actúa sobre los husos neuromusculares para desactivar el reflejo miotático hipertónico.",
      guide = "Recuéstate sobre una superficie firme con rodillas flexionadas. Respira dirigiendo el aire hacia la zona que duele y exhala aflojando.",
      rationale = "La combinación de 174 Hz Solfeggio con pulsos Delta (2.5 Hz) facilita la despolarización de la placa motora muscular.",
      defaultKeywords = listOf(
        "espalda" to 5, "cuello" to 5, "trapecios" to 5, "lumbar" to 5, "lumbago" to 6,
        "contractura" to 5, "nudo" to 4, "muscular" to 5, "rigidez" to 4, "columna" to 4,
        "ciatica" to 5, "torticulis" to 5, "hombro" to 4, "hombros" to 4, "tension" to 4,
        "calambre" to 4, "articulac" to 4, "rodilla" to 5, "rodillas" to 5, "pierna" to 5,
        "piernas" to 5, "brazo" to 5, "brazos" to 5, "tobillo" to 5, "tobillos" to 5,
        "muneca" to 5, "codo" to 5, "cadera" to 5, "musculo" to 5, "tendon" to 5,
        "pie" to 4, "pies" to 4, "dolor fisico" to 6, "dolor corporal" to 6
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#F59E0B", "Ámbar cálido", "Aclimatación y calor corporal", "Inhala 4 s · exhala 6 s soltando hombros", "Permito que la coraza de mi espalda comience a ceder."),
        PhaseTemplate("Núcleo 1", 174.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#D96B27", "Terracota", "Desactivación de nudos tensionales", "Envía el aire hacia el punto de dolor", "El calor relajante afloja cada fibra y ligamento tenso."),
        PhaseTemplate("Núcleo 2", 128.0, SoundMode.BINAURAL, 2.5, OrbitSpeed.SLOW, 5, "#B45309", "Cobre profundo", "Descompresión neuromuscular Delta", "Suelta el peso del cuerpo en el suelo", "Libero las cargas ajenas que cargaba sobre mi espalda."),
        PhaseTemplate("Cierre", 285.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 2, "#F5D36F", "Oro regenerador", "Restauración de flexibilidad", "Mueve lentamente los dedos de pies y manos", "Mi cuerpo recupera flexibilidad, soporte y ligereza natural.")
      ),
      mantras = listOf(
        "Suelto las cargas que no me corresponden; mi espalda se aligera y descansa.",
        "Cada fibra muscular se afloja; la fluidez y el alivio recorren mi columna.",
        "Permito que mi cuerpo descanse de toda tensión sostenida.",
        "Mi columna es flexible, fuerte y libre de dolor."
      )
    ),

    // 8. GASTRITIS NERVIOSA, NUDO ESTOMACAL & COLON IRRITABLE
    ClinicalDomain(
      id = "digestivo_nervioso",
      baseProtocolId = "armonia_digestiva",
      category = ProtocolCategory.SALUD,
      emoji = "🍵",
      baseTitle = "Armonía Digestiva y Alivio del Plexo Solar",
      summary = "Nudo en el estómago, gastritis emocional, acidez y colon espasmódico.",
      benefits = "Restaura el tono motor gástrico e intestinal sincronizando el eje intestino-cerebro a través de la frecuencia Solfeggio 528 Hz y pulso Schumann.",
      guide = "Coloca tu mano derecha tibia sobre la boca del estómago y la izquierda sobre el ombligo. Respira inflando suavemente el vientre al inhalar.",
      rationale = "La frecuencia 528 Hz (Plexo Solar Manipura) asociada a ondas Theta/Schumann reduce la liberación de acetilcolina espasmogénica.",
      defaultKeywords = listOf(
        "estomago" to 5, "gastritis" to 6, "digestion" to 5, "mala digestion" to 6, "indigestion" to 6,
        "colon" to 5, "nudo en el estomago" to 6, "dolor de estomago" to 6,
        "acidez" to 5, "reflujo" to 4, "panza" to 4, "vientre" to 4, "hinchazon" to 4,
        "gases" to 4, "espasmo" to 4, "intestino" to 4, "pesadez estomacal" to 5, "nauseas" to 4, "colico" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 528.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#FBBF24", "Dorado suave", "Distensión gástrica envolvente", "Inhala inflando vientre · exhala lento", "Llevo calidez y serenidad al centro de mi abdomen."),
        PhaseTemplate("Núcleo 1", 432.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#FDD835", "Amarillo solar", "Regulación parasimpática Schumann", "Mano tibia en el plexo solar", "Mi estómago se relaja y suelta toda prisa nerviosa."),
        PhaseTemplate("Núcleo 2", 528.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 4, "#F59E0B", "Ámbar dorado", "Restauración de mucosa y digestión", "Exhala como un suspiro suave", "Digiero la vida con calma, facilidad y amabilidad."),
        PhaseTemplate("Cierre", 256.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#40E0D0", "Turquesa claro", "Integración metabólica", "Permanece quieto sintiendo la ligereza", "Mi centro digestivo está templado, sereno y en armonía.")
      ),
      mantras = listOf(
        "Asimilo las experiencias con calma; mi estómago digiere en perfecta paz.",
        "Suelto los nudos del vientre; el calor reconfortante habita en mi centro.",
        "Mi sistema digestivo funciona con armonía, suavidad y bienestar.",
        "No trago nada que me dañe; elijo nutrirme de paz y tranquilidad."
      )
    ),

    // 9. DUELO, RUPTURA & CORAZÓN ROTO
    ClinicalDomain(
      id = "emocional_duelo",
      baseProtocolId = "amor_propio_perdon",
      category = ProtocolCategory.AMOR,
      emoji = "🥀",
      baseTitle = "Bálsamo para el Duelo y Sanación del Corazón",
      summary = "Pérdida de un ser querido, separación sentimental y llanto contenido.",
      benefits = "Acompaña el proceso de pérdida con compasión mediante la vibración de 639 Hz (Anahata / Corazón) y 432 Hz en frecuencias Theta cálidas.",
      guide = "Permítete llorar o sentir sin juicio. Cruza tus brazos sobre el pecho en un abrazo suave y escucha con audífonos a volumen confortable.",
      rationale = "Ofrece contención neuroacústica segura sin exigir euforia prematura, facilitando el procesamiento límbico del dolor afectivo.",
      defaultKeywords = listOf(
        "duelo" to 6, "luto" to 6, "fallec" to 5, "separac" to 5, "ruptura" to 5,
        "corazon roto" to 6, "llorar" to 4, "dolor en el alma" to 5, "extrano" to 4,
        "perdida" to 5, "desamor" to 5, "abandono" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#FDBA74", "Durazno cálido", "Abrazo sonoro de contención", "Respira hondo hacia el centro del pecho", "Me permito sentir y honro el amor que vive en mí."),
        PhaseTemplate("Núcleo 1", 639.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#43A047", "Verde consuelo", "Sanación de la herida afectiva Theta", "Exhala suavemente el nudo del esternón", "Acepto el dolor con ternura; el amor no desaparece, se transforma."),
        PhaseTemplate("Núcleo 2", 432.0, SoundMode.EIGHT_D, 6.0, OrbitSpeed.SLOW, 4, "#EC4899", "Rosa compasión", "Cobijo y abrazo envolvente", "Respira lento como recibiendo un bálsamo", "Envuelvo mi herida en respeto, paciencia y quietud."),
        PhaseTemplate("Cierre", 528.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#34D399", "Esmeralda esperanza", "Apertura a la vida paso a paso", "Mano en el corazón, siente tu propio latido", "Poco a poco, la paz y la luz volverán a brotar en mi interior.")
      ),
      mantras = listOf(
        "Honro lo vivido y bendigo el amor que compartí; hoy me abrazo con compasión.",
        "Mi corazón tiene espacio para sanar a su propio tiempo y ritmo.",
        "La herida se cura con ternura, paciencia y verdad; no estoy solo.",
        "Respiro paz; confío en que la serenidad volverá a habitar en mi alma."
      )
    ),

    // 10. TRISTEZA, DESÁNIMO & DEPRESIÓN REACTIVA
    ClinicalDomain(
      id = "emocional_tristeza",
      baseProtocolId = "liberacion_tristeza",
      category = ProtocolCategory.SALUD,
      emoji = "🌅",
      baseTitle = "Renacimiento del Ánimo y Esperanza Interior",
      summary = "Tristeza profunda, falta de ganas, desmotivación y días grises.",
      benefits = "Despierta gradualmente la dopamina y la vitalidad emocional mediante 417 Hz (transmutación de bloqueos) y 528 Hz en ondas Alfa luminosas (10 Hz).",
      guide = "Abre cortinas o busca una ventana iluminada. Siéntate erguido y haz tres respiraciones profundas alargando la inhalación de energía fresca.",
      rationale = "Elevación progresiva: se contiene primero el dolor con Theta para luego elevar el tono neuroquímico con Alfa y frecuencias ascendentes.",
      defaultKeywords = listOf(
        "tristeza" to 6, "triste" to 5, "desanimo" to 5, "depres" to 5, "sin ganas" to 5,
        "apatia" to 5, "vacio" to 4, "melancolia" to 4, "desmotiv" to 4, "desgano" to 5,
        "no tengo fuerzas" to 5, "desesperanza" to 5, "me siento solo" to 6, "me siento sola" to 6,
        "soledad" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#FDBA74", "Durazno suave", "Aceptación compasiva", "Inhala lento · exhala sin juicio", "Acepto cómo me siento hoy con infinita amabilidad."),
        PhaseTemplate("Núcleo 1", 417.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#FB8C00", "Naranja transmutación", "Disolver el estancamiento Theta", "Exhala la pesadez y abre los hombros", "La niebla pesada comienza a disolverse; hay un nuevo comienzo para mí."),
        PhaseTemplate("Núcleo 2", 528.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.HARMONIC, 4, "#F5D36F", "Oro solar naciente", "Activación de vitalidad Alfa", "Inhala profundo llenando el pecho", "Una chispa de entusiasmo y fuerza limpia se enciende en mi ser."),
        PhaseTemplate("Cierre", 639.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 3, "#43A047", "Verde renacer", "Estabilización del ánimo", "Sonríe suavemente hacia adentro", "Renazco paso a paso; la luz de la esperanza vive en mí.")
      ),
      mantras = listOf(
        "Aún en los días más grises, mi fuerza interior permanece viva y lista para renacer.",
        "Merezco sentir alegría y ligereza; hoy doy un paso amable hacia mi bienestar.",
        "Mis emociones son nubes pasajeras; el sol de mi ser siempre sigue brillando.",
        "Elijo la esperanza; cada respiración me conecta con una nueva oportunidad."
      )
    ),

    // 11. ENFOQUE, CONCENTRACIÓN & ESTUDIO PARA EXÁMENES
    ClinicalDomain(
      id = "cognitivo_enfoque",
      baseProtocolId = "claridad_mental",
      category = ProtocolCategory.MENTE,
      emoji = "🎯",
      baseTitle = "Enfoque Láser y Retención Cognitiva",
      summary = "Estudio intensivo, exámenes, dispersión mental y necesidad de memoria.",
      benefits = "Induce sincronización hemisférica frontal mediante ondas Alfa (10 Hz) y Gamma (40 Hz breve) con frecuencias Solfeggio de claridad 741 Hz y 512 Hz.",
      guide = "Siéntate con espalda recta en tu escritorio. Usa audífonos a volumen medio-bajo y ten agua a mano. Evita revisar el móvil durante la sesión.",
      rationale = "El ritmo Alfa de 10 Hz reduce los distractores internos, mientras que una breve estimulación Gamma a 40 Hz consolida la potenciación a largo plazo (LTP) neuronal.",
      defaultKeywords = listOf(
        "concentra" to 6, "estudiar" to 6, "estudio" to 5, "examen" to 6, "oposicion" to 5,
        "memoria" to 5, "enfoque" to 5, "distra" to 4, "leer" to 3, "retencion" to 5,
        "aprender" to 4, "comprender" to 4, "claridad mental" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.HARMONIC, 2, "#38BDF8", "Celeste lúcido", "Despejar distracciones", "Inhala 4 s · exhala 4 s", "Dejo fuera todo lo accesorio; elijo un solo foco de atención."),
        PhaseTemplate("Núcleo 1", 741.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 5, "#1E88E5", "Azul cobalto", "Sintonización ejecutiva Alfa", "Postura firme, mirada despejada", "Mi mente está ordenada, lúcida y profundamente receptiva."),
        PhaseTemplate("Núcleo 2", 512.0, SoundMode.BINAURAL, 40.0, OrbitSpeed.SLOW, 4, "#7C3AED", "Violeta cognición", "Agilidad nemotécnica Gamma", "Respiración uniforme y tranquila", "Asimilo conceptos con precisión y los retengo con seguridad."),
        PhaseTemplate("Cierre", 528.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 2, "#2DD4BF", "Turquesa nítido", "Consolidación serena", "Tres respiraciones de confirmación", "Confío plenamente en mi memoria, agilidad y preparación.")
      ),
      mantras = listOf(
        "Mi atención es un rayo claro y constante; comprendo y memorizo con soltura.",
        "Tengo la capacidad, el tiempo y la calma para dominar lo que estudio.",
        "Cada dato se organiza con orden en mi mente; confío en mi claridad mental.",
        "Estudio con serenidad; mi mente retiene con facilidad y precisión."
      )
    ),

    // 12. NIEBLA MENTAL, DISPERSIÓN & TDAH
    ClinicalDomain(
      id = "cognitivo_niebla",
      baseProtocolId = "claridad_mental",
      category = ProtocolCategory.MENTE,
      emoji = "🌫️",
      baseTitle = "Disipación de Niebla Mental y Orden Interior",
      summary = "Sensación de mente nublada (brain fog), hiperactividad caótica y dispersión.",
      benefits = "Reorganiza los patrones de coherencia interhemisférica mediante 741 Hz (resolución de bloqueos) y ritmo sensorial Schumann 7.83 Hz a Alfa 10 Hz.",
      guide = "Bebe un vaso de agua antes de iniciar. Lava tu rostro con agua fresca, siéntate erguido y permite que el sonido barra la pesadez mental.",
      rationale = "Drenaje de la sobrecarga dopaminérgica y reconstrucción de la red neuronal por defecto (DMN) equilibrada.",
      defaultKeywords = listOf(
        "niebla" to 6, "brain fog" to 6, "dispersion" to 5, "tdah" to 6, "desconcentrad" to 5,
        "aturdido" to 5, "aturdimiento" to 5, "embotado" to 5, "embotamiento" to 5,
        "mente nublada" to 6, "desorganizad" to 4, "caos mental" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 528.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#38BDF8", "Azul agua", "Barrer la pesadez estancada", "Inhala profundo · exhala lento", "Limpio el espacio mental; el aire fresco entra en mi cabeza."),
        PhaseTemplate("Núcleo 1", 741.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 5, "#0284C7", "Azul zafiro", "Estructuración y claridad Alfa", "Siente el entrecejo amplio y relajado", "La confusión se retira; el orden y el discernimiento se imponen."),
        PhaseTemplate("Núcleo 2", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 4, "#2DD4BF", "Menta lúcido", "Estabilización de atención sostenida", "Atiende al sonido puro sin distraerte", "Mi mente funciona con fluidez, precisión y calma natural."),
        PhaseTemplate("Cierre", 256.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 3, "#40E0D0", "Turquesa diamante", "Integración y lucidez", "Abre los ojos y observa con nitidez", "Mi pensamiento es claro, directo y transparente como el agua.")
      ),
      mantras = listOf(
        "La niebla se disipa; mi mente es un lago transparente y en calma.",
        "Pienso con orden, claridad y serenidad; elijo una cosa a la vez.",
        "Tengo la capacidad de enfocarme con facilidad y sin esfuerzo.",
        "El orden reina en mi mente; actúo con lucidez y calma."
      )
    ),

    // 13. PROSPERIDAD, ABUNDANCIA & DESBLOQUEO MATERIAL
    ClinicalDomain(
      id = "prosperidad_abundancia",
      baseProtocolId = "prosperidad_material",
      category = ProtocolCategory.DINERO,
      emoji = "💰",
      baseTitle = "Enraizamiento de Prosperidad y Certeza Material",
      summary = "Miedo a la escasez, bloqueos económicos, ansiedad por dinero y deudas.",
      benefits = "Disuelve el patrón limitante de miedo ancestral en Chakra Raíz (396 Hz) y despierta magnetismo de poder creador con 528 Hz y 136.1 Hz Ohm.",
      guide = "Siéntate con los pies descalzos tocando el suelo. Imagina raíces profundas que te sostienen mientras afirmas con convicción y gratitud.",
      rationale = "Enraizamiento en portadora de baja frecuencia para neutralizar la amígdala antes de proyectar metas claras en Alfa ejecutivo.",
      defaultKeywords = listOf(
        "dinero" to 6, "prosperidad" to 6, "abundancia" to 6, "escasez" to 6, "deuda" to 5,
        "finanzas" to 5, "financier" to 5, "riqueza" to 5, "empleo" to 4, "negocio" to 4,
        "falta de dinero" to 6, "bloqueo economico" to 6, "economi" to 5, "clientes" to 4
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#B91C1C", "Rubí tierra", "Estabilizar seguridad basal", "Pies firmes en el suelo · respira hondo", "Suelto el miedo a la carencia; la tierra me sostiene con firmeza."),
        PhaseTemplate("Núcleo 1", 396.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#E53935", "Rojo rubí", "Liberar bloqueos de supervivencia", "Exhala toda duda y limitación pasada", "Reconozco mi derecho a prosperar y recibir con dignidad."),
        PhaseTemplate("Núcleo 2", 528.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 5, "#FDD835", "Oro abundante", "Claridad y acción creadora Alfa", "Visualiza un logro concreto con gratitud", "Mis talentos generan valor real, bienestar y abundancia."),
        PhaseTemplate("Cierre", 432.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.SLOW, 2, "#F5C86B", "Ámbar solar", "Fijar certeza y gratitud", "Tres respiraciones de profunda gratitud", "Agradezco la prosperidad que fluye hoy en mi vida con orden.")
      ),
      mantras = listOf(
        "Merezco vivir en tranquilidad y abundancia; confío en mi capacidad de generar valor.",
        "Suelto el miedo a la escasez; el universo provee cuando actúo con orden y fe.",
        "Mis decisiones financieras son sabias, claras y prósperas.",
        "Agradezco todo lo que tengo hoy y abro mis manos a nuevas bendiciones materiales.",
        "La prosperidad llega a mi vida como resultado de mi servicio, amor y disciplina."
      )
    ),

    // 14. PERDÓN, AMOR PROPIO & SANACIÓN DE VÍNCULOS
    ClinicalDomain(
      id = "amor_perdon",
      baseProtocolId = "amor_propio_perdon",
      category = ProtocolCategory.AMOR,
      emoji = "💖",
      baseTitle = "Apertura del Corazón, Autoestima y Perdón",
      summary = "Rencor, dificultad para perdonar, heridas de infancia y desamor propio.",
      benefits = "Abre el vórtice del Chakra Corazón (639 Hz) y disuelve armaduras afectivas mediante 528 Hz y 432 Hz en un entorno envolvente Theta.",
      guide = "Coloca ambas manos en el centro del pecho. Siente el calor de tus palmas y repite el mantra sintiendo que te perdonas primero a ti mismo.",
      rationale = "La frecuencia 639 Hz facilita la comunicación interpersonal compasiva y ayuda a liberar resentimiento enquistado.",
      defaultKeywords = listOf(
        "perdon" to 6, "perdonar" to 6, "amor propio" to 6, "autoestima" to 6, "rencor" to 5,
        "pareja" to 4, "relacion" to 4, "odio" to 4, "resentimiento" to 5, "corazon" to 5,
        "amargura" to 4, "quererme" to 5, "valorarme" to 5, "amor" to 4
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#F472B6", "Rosa suave", "Suavizar defensas del pecho", "Inhala al centro del pecho · exhala soltando", "Abro mi corazón al perdón, a la verdad y al amor incondicional."),
        PhaseTemplate("Núcleo 1", 639.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#EC4899", "Rosa armonía", "Desbloqueo de rencor Theta", "Mano tibia en el pecho, suelta el rencor", "Perdono y me libero del peso del pasado; elijo mi libertad interior."),
        PhaseTemplate("Núcleo 2", 528.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 4, "#43A047", "Verde esmeralda", "Coherencia y amor propio", "Inhala 5 s · exhala 5 s", "Me trato con respeto, compasión y profundo aprecio."),
        PhaseTemplate("Cierre", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#34D399", "Esmeralda claro", "Anclaje afectivo", "Siente tus latidos en paz", "Mi corazón reposa seguro, libre y lleno de amor.")
      ),
      mantras = listOf(
        "Perdonar es mi regalo de libertad para mí mismo; suelto el rencor y avanzo en paz.",
        "Merezco amarme tal como soy; me acepto, me honro y me cuido.",
        "Suelto el deseo de cambiar el pasado; hoy elijo la paz de mi corazón.",
        "El amor y la comprensión fluyen a través de mí sin obstáculos ni condiciones."
      )
    ),

    // 15. FATIGA CRÓNICA, AGOTAMIENTO ADRENAL & RECUPERACIÓN VITAL
    ClinicalDomain(
      id = "vitalidad_fatiga",
      baseProtocolId = "vitalidad_total",
      category = ProtocolCategory.SALUD,
      emoji = "⚡",
      baseTitle = "Restauración Celular y Recarga Adrenal",
      summary = "Cansancio crónico, despertar agotado, sobreentrenamiento y falta de vigor.",
      benefits = "Promueve la bioestimulación mitocondrial con 285 Hz (regeneración de tejidos) y 136.1 Hz Ohm, activando suavemente el tono simpático matutino.",
      guide = "Realízalo preferentemente por la mañana o después de comer. Hidrátate con agua y sales minerales y haz respiraciones completas.",
      rationale = "No hiperestimula con cafeína sonora; primero recarga la reserva bioenergética en Schumann para luego elevar la frecuencia a Alfa.",
      defaultKeywords = listOf(
        "fatiga" to 6, "cansancio" to 6, "agotad" to 6, "sin energia" to 6, "debilidad" to 5,
        "pesadez" to 4, "energia" to 5, "vitalidad" to 5, "adrenal" to 5, "agotamiento" to 6,
        "sin fuerzas" to 6, "despertar cansado" to 6, "convalecenc" to 4
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 2, "#D96B27", "Terracota raíz", "Enraizar antes de recargar", "Inhala por nariz · exhala firme", "Conecto con la tierra y recupero la base de mi vitalidad."),
        PhaseTemplate("Núcleo 1", 285.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 4, "#F5D36F", "Oro regenerador", "Bioestimulación celular Schumann", "Respiración profunda hacia el plexo", "Mis células se recargan de energía limpia, fresca y constante."),
        PhaseTemplate("Núcleo 2", 417.0, SoundMode.BINAURAL, 12.0, OrbitSpeed.SLOW, 4, "#FB8C00", "Naranja vital", "Despertar metabólico Beta suave", "Alarga la inhalación suavemente", "El impulso de vida recorre mis músculos y mi sistema nervioso."),
        PhaseTemplate("Cierre", 528.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.HARMONIC, 2, "#40E0D0", "Turquesa brillante", "Integración de vigor", "Estira hombros y sonríe", "Avanzo hoy con energía serena, presencia y bienestar absoluto.")
      ),
      mantras = listOf(
        "Mi cuerpo tiene una capacidad infinita de renovación y descanso.",
        "Inhalo vitalidad y vigor limpio; exhalo todo agotamiento antiguo.",
        "Respeto los tiempos de mi cuerpo y permito que la fuerza regrese a mí.",
        "Hoy camino con ligereza, resistencia y energía serena."
      )
    ),

    // 16. CHAKRA RAÍZ & ENRAIZAMIENTO (MULADHARA / URIN PACHA)
    ClinicalDomain(
      id = "chakra_raiz",
      baseProtocolId = "dolor_fisico",
      category = ProtocolCategory.SALUD,
      emoji = "🔴",
      baseTitle = "Alineación de Chakra Raíz (Muladhara): Firmeza y Base",
      summary = "Miedo a no pertenecer, inseguridad física, pies fríos y desamparo.",
      benefits = "Fortalece el soporte bioenergético en el perineo y piernas acoplando 396 Hz Solfeggio con la frecuencia de la Tierra 194.18 Hz / 136.1 Hz.",
      guide = "Siéntate con espalda recta y pies bien apoyados en el piso. Visualiza una luz roja brillante en la base de tu columna que echa raíces.",
      rationale = "El trabajo en frecuencias graves otorga seguridad biológica y estabilidad ante cambios bruscos.",
      defaultKeywords = listOf(
        "chakra raiz" to 6, "muladhara" to 6, "primer chakra" to 6, "enraizamiento" to 5,
        "tierra" to 4, "pies" to 3, "supervivencia" to 5, "seguridad basica" to 5, "urin pacha" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#991B1B", "Rojo tierra", "Conexión elemental", "Siente el peso en los glúteos y pies", "Estoy aquí, en este cuerpo y en este momento."),
        PhaseTemplate("Núcleo 1", 396.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#DC2626", "Rojo rubí brillante", "Disolución de miedo ancestral", "Exhala hacia el centro de la tierra", "Suelto el miedo a la existencia; la tierra me nutre y me protege."),
        PhaseTemplate("Núcleo 2", 194.18, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 4, "#B91C1C", "Rojo basal", "Frecuencia terrestre de rotación", "Inhala fuerza desde el suelo", "Tengo un lugar seguro y digno en este mundo."),
        PhaseTemplate("Cierre", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#E53935", "Rojo estabilidad", "Consolidación de estructura", "Respira tranquilo y siente tu firmeza", "Camino con pies firmes, corazón seguro y paz profunda.")
      ),
      mantras = listOf(
        "Estoy a salvo en la tierra; tengo raíces firmes, profundas e inquebrantables.",
        "Confío en mi sustento; el universo apoya mi existencia aquí y ahora.",
        "Suelto todo miedo a la supervivencia; soy fuerte, estable y seguro.",
        "Habito mi cuerpo con orgullo, gratitud y profunda estabilidad."
      )
    ),

    // 17. CHAKRA CORONA & CONEXIÓN ESPIRITUAL (SAHASRARA / HANAQ PACHA)
    ClinicalDomain(
      id = "chakra_corona",
      baseProtocolId = "claridad_mental",
      category = ProtocolCategory.MENTE,
      emoji = "👑",
      baseTitle = "Apertura de Chakra Corona (Sahasrara): Trascendencia",
      summary = "Búsqueda espiritual, meditación mística, trascendencia y silencio sagrado.",
      benefits = "Expande la percepción transpersonal mediante la vibración de 963 Hz (frecuencia de la Unidad y glándula pineal) en ondas Theta místicas (4.5 Hz).",
      guide = "Siéntate en postura meditativa con la coronilla apuntando al cielo. Mantén los ojos entornados y siente la coronilla receptiva.",
      rationale = "963 Hz produce una resonancia acústica pura en cavidad craneal alta favoreciendo la quietud meditativa más profunda.",
      defaultKeywords = listOf(
        "chakra corona" to 6, "sahasrara" to 6, "septimo chakra" to 6, "chakra" to 5, "chakras" to 5,
        "meditar" to 5, "meditacion" to 5, "espiritual" to 5,
        "conexion cosmica" to 5, "meditacion profunda" to 5, "unidad" to 5, "hanaq pacha" to 5,
        "iluminacion" to 4, "trascendencia" to 5, "silencio interior" to 5, "paz divina" to 5, "pineal" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 528.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.SLOW, 3, "#A855F7", "Violeta etéreo", "Silenciar el ruido mundano", "Inhala 4 s · exhala 6 s", "Dejo fuera el bullicio; me abro al silencio sagrado."),
        PhaseTemplate("Núcleo 1", 963.0, SoundMode.BINAURAL, 4.5, OrbitSpeed.SLOW, 5, "#D946EF", "Magenta cósmico", "Sintonización pineal Theta", "Atención suave en la coronilla", "Soy uno con el origen de toda vida; todo está en perfecta armonía."),
        PhaseTemplate("Núcleo 2", 852.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 4, "#7E22CE", "Púrpura trascendente", "Despertar intuitivo espiritual", "Respira la luz que desciende sobre ti", "La sabiduría superior guía cada uno de mis pasos."),
        PhaseTemplate("Cierre", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#E879F9", "Luz blanca violeta", "Integración luminosa", "Tres respiraciones de reverencia y paz", "Llevo la serenidad cósmica a mi vida cotidiana en este plano.")
      ),
      mantras = listOf(
        "Soy uno con la fuente infinita de paz, sabiduría y vida.",
        "En el silencio de mi ser encuentro la respuesta y el consuelo divino.",
        "Trascendió las limitaciones del ego y reposo en la luz de la verdad.",
        "Mi mente es un templo de paz; la serenidad universal habita en mí."
      )
    ),

    // 18. EQUILIBRIO ANDINO SAMAY & ALLIN KAWSAY
    ClinicalDomain(
      id = "andino_samay",
      baseProtocolId = "antiestres_samay",
      category = ProtocolCategory.SALUD,
      emoji = "🪶",
      baseTitle = "Respiración Sagrada Samay y Armonía Allin Kawsay",
      summary = "Desconexión con la naturaleza, respiración pesada, falta de paz andina.",
      benefits = "Restaura el Samay (aliento vital andino) fusionando la frecuencia de la Pachamama (136.1 Hz Ohm / 432 Hz) con frecuencias de limpieza Sami 528 Hz.",
      guide = "Inhala pensando en recibir Sami (energía ligera) y exhala liberando Hucha (energía densa o pesada) hacia la tierra para que la transmute.",
      rationale = "Medicina tradicional andina integrada a la psicoacústica moderna para la armonización energética integral.",
      defaultKeywords = listOf(
        "samay" to 6, "allin kawsay" to 6, "andina" to 5, "pachamama" to 6, "tuta killa" to 5,
        "chacras andinas" to 5, "sami" to 5, "hucha" to 5, "respiracion andina" to 6, "munay" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 136.1, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#059669", "Verde Pachamama", "Conexión con la Madre Tierra", "Inhala Sami ligero · exhala Hucha densa", "Conecto mi corazón con el corazón sagrado de la Pachamama."),
        PhaseTemplate("Núcleo 1", 528.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 5, "#F59E0B", "Dorado solar Inti", "Limpieza energética y transformación", "Siente la luz dorada barriendo tu energía", "El aliento sagrado de la vida (Samay) purifica todo mi ser."),
        PhaseTemplate("Núcleo 2", 432.0, SoundMode.EIGHT_D, 7.83, OrbitSpeed.HARMONIC, 4, "#0284C7", "Azul Killa nocturno", "Circulación armónica 8D", "Respira en sincronía con el cosmos", "Vivo en Allin Kawsay: en armonía conmigo, con los demás y con la tierra."),
        PhaseTemplate("Cierre", 256.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#10B981", "Esmeralda andino", "Integración de equilibrio", "Pon una mano en tu pecho y di gracias", "Mi aliento es paz, mi andar es firmeza y mi corazón es amor sagrado.")
      ),
      mantras = listOf(
        "Respiro el Samay sagrado de la vida; soy ligero, limpio y pleno.",
        "Agradezco a la Pachamama su amor y soporte; camino en Allin Kawsay.",
        "Mi corazón late en Munay (amor); vivo en armonía con todo lo que existe.",
        "Libero toda pesadez a la tierra; renazco en fuerza, luz y equilibrio."
      )
    ),

    // 19. CREATIVIDAD & BLOQUEO EXPRESIVO
    ClinicalDomain(
      id = "cognitivo_creatividad",
      baseProtocolId = "claridad_mental",
      category = ProtocolCategory.MENTE,
      emoji = "🎨",
      baseTitle = "Desbloqueo Creativo y Fluidez Expresiva",
      summary = "Bloqueo de inspiración, miedo a escribir o crear, rigidez mental.",
      benefits = "Abre el estado hipnagógico creativo Theta (6.5 Hz) acoplado a 741 Hz (solución intuitiva) y 417 Hz (transmutación de estancamiento).",
      guide = "Ten libreta o boceto cerca. Cierra los ojos durante la sesión y permite que las imágenes mentales pasen sin juzgarlas.",
      rationale = "Las ondas Theta facilitan asociaciones no lineales y pensamiento divergente entre ambos hemisferios.",
      defaultKeywords = listOf(
        "creativ" to 6, "inspirac" to 5, "escribir" to 5, "pintar" to 4, "arte" to 4,
        "bloqueo creativo" to 6, "ideas" to 4, "inventar" to 4, "musica" to 3, "diseno" to 4
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 432.0, SoundMode.EIGHT_D, 10.0, OrbitSpeed.SLOW, 3, "#38BDF8", "Azul cielo", "Soltar la rigidez del juicio", "Inhala profundo · exhala soltando", "Doy permiso a mi imaginación para explorar sin miedo."),
        PhaseTemplate("Núcleo 1", 417.0, SoundMode.BINAURAL, 6.5, OrbitSpeed.SLOW, 5, "#FB8C00", "Naranja creativo", "Desbloqueo de ideas Theta", "Deja que vengan imágenes libres", "La fuente de inspiración es inagotable dentro de mí."),
        PhaseTemplate("Núcleo 2", 741.0, SoundMode.BINAURAL, 10.0, OrbitSpeed.SLOW, 4, "#1E88E5", "Azul expresión", "Claridad para dar forma a la idea", "Siente la soltura en manos y mente", "Mis ideas encuentran su cauce natural, auténtico y brillante."),
        PhaseTemplate("Cierre", 528.0, SoundMode.PURE_TONE, 10.0, OrbitSpeed.SLOW, 3, "#40E0D0", "Turquesa destello", "Materialización creadora", "Toma el lápiz y comienza suave", "Creo con alegría, libertad y confianza en mi propia voz.")
      ),
      mantras = listOf(
        "La creatividad fluye libremente a través de mí; suelto la necesidad de perfección.",
        "Tengo ideas valiosas y el talento para darles vida con amor y originalidad.",
        "Me permito experimentar, jugar y crear sin el peso de la crítica.",
        "Mi canal creativo está abierto, fresco y listo para manifestar belleza."
      )
    ),

    // 20. IRA, FRUSTRACIÓN & LIBERACIÓN DE RESENTIMIENTO
    ClinicalDomain(
      id = "emocional_ira",
      baseProtocolId = "liberacion_tristeza",
      category = ProtocolCategory.SALUD,
      emoji = "🔥",
      baseTitle = "Transmutación de Ira, Cólera y Frustración",
      summary = "Ataques de rabia, impaciencia destructiva, mandíbula tensa por cólera.",
      benefits = "Drena el calor neurovegetativo simpático con tonos puros de enraizamiento y modulación en ondas Alfa/Theta con 639 Hz y 396 Hz.",
      guide = "Siéntate cómodo. Al exhalar, emite un suspiro largo y desinfla los hombros. No intentes reprimir la emoción; déjala evaporarse con el sonido.",
      rationale = "La catarsis suave mediante tonos graves evita el pico de noradrenalina y restaura el control de la corteza prefrontal.",
      defaultKeywords = listOf(
        "ira" to 6, "rabia" to 6, "colera" to 6, "enojad" to 5, "enojo" to 5,
        "frustrac" to 5, "impacienc" to 5, "furios" to 5, "molest" to 4, "agresiv" to 4,
        "coraje" to 5, "irritab" to 5, "impaciente" to 5
      ),
      phaseTemplates = listOf(
        PhaseTemplate("Entrada", 396.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#991B1B", "Rojo tierra", "Descargar el fuego interno a tierra", "Inhala profundo · exhala con fuerza por la boca", "Suelto la necesidad de luchar; descargo este calor a la tierra."),
        PhaseTemplate("Núcleo 1", 417.0, SoundMode.BINAURAL, 6.0, OrbitSpeed.SLOW, 5, "#D97706", "Ámbar templado", "Transmutación de la amargura", "Afloja el cuello y abre las palmas de las manos", "La ira se apacigua; comprendo la herida y elijo la serenidad."),
        PhaseTemplate("Núcleo 2", 639.0, SoundMode.BINAURAL, 7.83, OrbitSpeed.SLOW, 4, "#059669", "Verde apaciguador", "Reconexión empática", "Inhala 5 s · exhala 5 s", "Elijo responder con sabiduría en lugar de reaccionar con cólera."),
        PhaseTemplate("Cierre", 432.0, SoundMode.PURE_TONE, 7.83, OrbitSpeed.SLOW, 3, "#0D9488", "Azul sereno", "Paz interior restaurada", "Respira en calma y reposa", "Soy dueño de mis emociones; habito en perfecta calma y templanza.")
      ),
      mantras = listOf(
        "Elijo la paz por encima de tener la razón; mi calma vale más que cualquier discusión.",
        "Respiro hondo y desactivo la reactividad; soy dueño de mi mente y de mi tiempo.",
        "Suelto la frustración; acepto lo que no puedo cambiar y actúo con templanza.",
        "Mi poder reside en mi serenidad, no en mi cólera."
      )
    )
  )

  private data class ScoredDomain(
    val domain: ClinicalDomain,
    val score: Int,
  )

  private val wordRegex = Regex("[a-z0-9]+")
  private val vowelsRegex = Regex("[aeiou]")
  private val repeatSpamRegex = Regex("(.)\\1{3,}")

  private const val MIN_CLINICAL_SCORE = 8

  fun processUserQuery(
    query: String,
    recentMantras: Set<String> = emptySet(),
    conversationHistory: List<ChatMessage> = emptyList(),
  ): ChatMessage {
    val cleanQuery = query.trim()
    val qNorm = normalize(cleanQuery)
    val tokens = wordRegex.findAll(qNorm).map { it.value }.toList()
    val (isRedFlag, safetyAlert) = detectSafetyAlert(cleanQuery)

    // 1. Urgencias médicas o crisis graves: priorizar seguridad y NO recetar audio como sustituto
    if (isRedFlag && !safetyAlert.isNullOrBlank()) {
      return ChatMessage(
        id = "msg_${System.currentTimeMillis()}",
        sender = MessageSender.AI_EXPERT,
        text = buildString {
          append("He leído con suma atención tu mensaje: *\"$cleanQuery\"*.\n\n")
          append("⚠️ **Prioridad de Cuidado:**\n")
          append("Por los síntomas que describes, no corresponde generar una sesión de audio en este momento. Por favor busca atención médica presencial o comunícate con servicios de urgencias / una persona de confianza de inmediato.")
        },
        recommendedProtocol = null,
        generatedMantra = null,
        source = AiResponseSource.OFFLINE_ENGINE,
        safetyAlert = safetyAlert,
        isRedFlag = true,
        rationale = "Protocolo omitido por prioridad clínica de seguridad.",
      )
    }

    // 2. Ruido, símbolos o texto sin sentido (ej. "1234", "asdfg", "xxx")
    if (isNoiseOrGibberish(qNorm, tokens)) {
      return conversationalReply(
        text = buildString {
          append("No logré interpretar un mensaje claro en *\"$cleanQuery\"*.\n\n")
          append("Por favor cuéntame con tus palabras qué molestia física, emocional, problema para dormir o meta de bienestar te gustaría trabajar hoy.")
        }
      )
    }

    // 2b. Coherencia anatómica, sujeto humano y preguntas prácticas no terapéuticas
    detectAbsurdOrNonHumanReply(cleanQuery, qNorm)?.let { replyText ->
      return conversationalReply(text = replyText)
    }

    // 2c. Seguimiento conversacional multi-turno (ajustes al protocolo activo, dudas sobre la sesión o aclaraciones)
    handleConversationalFollowUp(
      cleanQuery = cleanQuery,
      qNorm = qNorm,
      tokens = tokens,
      recentMantras = recentMantras,
      conversationHistory = conversationHistory,
    )?.let { followUpReply ->
      return followUpReply
    }

    // 3. Evaluación semántica clínica considerando negaciones ("no es estrés, es cansancio")
    val effectiveNorm = stripNegatedClauses(qNorm)
    val effectiveTokens = wordRegex.findAll(effectiveNorm).map { it.value }.toList()
    val scored = scoreDomains(effectiveNorm, effectiveTokens)
    val best = scored.firstOrNull()
    val secondary = scored.getOrNull(1)?.takeIf { it.score >= MIN_CLINICAL_SCORE && it.domain.id != best?.domain?.id }

    // Si no alcanza el umbral clínico mínimo, clasificar conversación natural o rechazar incoherencia
    if (best == null || best.score < MIN_CLINICAL_SCORE) {
      // 3a. Saludo puro
      if (isPureGreeting(tokens, qNorm)) {
        return conversationalReply(
          text = buildString {
            append("¡Hola! Qué gusto saludarte. Estoy listo para acompañarte.\n\n")
            append("Cuéntame cómo te sientes hoy o qué necesitas trabajar (por ejemplo: dificultad para dormir, estrés, dolor muscular o de cabeza, digestión nerviosa o enfoque para estudiar) y prepararé tu sesión a medida.")
          }
        )
      }

      // 3b. Agradecimiento / despedida / confirmación corta / reporte de mejoría
      if (isCourtesyOrClosing(tokens, qNorm)) {
        val positiveFeedback = hasAnyToken(tokens, setOf("mejor", "alivio", "sirvio", "ayudo", "funciono", "relajado", "relajada", "tranquilo", "tranquila"))
        return conversationalReply(
          text = if (positiveFeedback) {
            "Me alegra mucho saber que te sientes mejor. Puedes guardar esta sesión en ⭐ **Guardados** o volver cuando necesites ajustarla."
          } else {
            "Con mucho gusto. Aquí estoy cuando necesites conversar, ajustar una sesión o consultar otro síntoma."
          }
        )
      }

      // 3c. Pregunta informativa sobre el uso de la app o las frecuencias
      if (isEducationalQuestion(tokens, qNorm)) {
        return conversationalReply(
          text = buildEducationalAnswer(qNorm)
        )
      }

      // 3d. Intención terapéutica válida pero demasiado vaga ("me siento mal", "tengo dolor", "ayuda")
      if (isVagueTherapeuticIntent(tokens, qNorm)) {
        val isPhysicalHint = hasAnyToken(tokens, setOf("fisico", "cuerpo", "dolor", "duele", "molestia"))
        val isEmotionalHint = hasAnyToken(tokens, setOf("emocional", "animo", "tristeza", "mente"))
        return conversationalReply(
          text = buildString {
            append("Entiendo tu pedido (*\"$cleanQuery\"*), pero necesito un poco más de detalle para elegir las frecuencias exactas.\n\n")
            when {
              isPhysicalHint -> {
                append("**¿En qué parte del cuerpo sientes la molestia?** Por ejemplo: cabeza, cuello, espalda, mandíbula, estómago, rodilla o musculatura general.")
              }
              isEmotionalHint -> {
                append("**¿Qué predomina hoy en tu estado de ánimo?** Por ejemplo: ansiedad/nervios, estrés laboral, tristeza/duelo, enojo o falta de sueño.")
              }
              else -> {
                append("**¿Qué te ocurre exactamente?** Por ejemplo:\n")
                append("• ¿Es un dolor físico en alguna zona (cabeza, cuello, espalda, estómago, mandíbula)?\n")
                append("• ¿Se trata de insomnio, ansiedad, cansancio o carga emocional?\n\n")
                append("En cuanto me des ese detalle, diseñaré tu protocolo de 4 fases.")
              }
            }
          }
        )
      }

      // 3e. Entrada incoherente o fuera de dominio ("perro", "mesa", "sillae", etc.)
      return conversationalReply(
        text = buildString {
          append("No identifiqué ningún síntoma físico, estado emocional, problema de sueño ni objetivo de bienestar en *\"$cleanQuery\"*.\n\n")
          append("Como asistente terapéutico de Tuta Killa, solo diseño protocolos cuando existe una necesidad real de salud integral o armonización (como insomnio, estrés, ansiedad, migraña, contracturas, digestión nerviosa, duelo, enfoque o chakras).\n\n")
          append("¿Cómo te sientes hoy o qué molestia deseas aliviar?")
        }
      )
    }

    val domain = best.domain
    val isNocturnal = hasAnyToken(effectiveTokens, setOf("noche", "dormir", "cama", "madrugada", "insomnio", "acostar", "desvelo"))
    val isDiurnal = hasAnyToken(effectiveTokens, setOf("manana", "estudiar", "estudio", "trabajar", "trabajo", "dia", "examen", "oficina"))
    val isExpress = hasAnyToken(effectiveTokens, setOf("rapido", "corto", "expres")) || effectiveNorm.contains("pocos minutos")
    val isDeep = hasAnyToken(effectiveTokens, setOf("profundo", "largo", "fuerte", "cronico", "cronica"))
    val speakerOnly = effectiveNorm.contains("sin audifon") || effectiveNorm.contains("sin auricular") ||
      hasAnyToken(effectiveTokens, setOf("altavoz", "parlante", "bocina"))

    return buildProtocolMessage(
      domain = domain,
      query = cleanQuery,
      recentMantras = recentMantras,
      secondaryDomain = secondary?.domain,
      safetyAlert = safetyAlert,
      isNocturnal = isNocturnal,
      isDiurnal = isDiurnal,
      isExpress = isExpress,
      isDeep = isDeep,
      speakerOnly = speakerOnly,
    )
  }

  private fun buildProtocolMessage(
    domain: ClinicalDomain,
    query: String,
    recentMantras: Set<String>,
    secondaryDomain: ClinicalDomain? = null,
    safetyAlert: String? = null,
    isNocturnal: Boolean = false,
    isDiurnal: Boolean = false,
    isExpress: Boolean = false,
    isDeep: Boolean = false,
    speakerOnly: Boolean = false,
    customIntro: String? = null,
  ): ChatMessage {
    val phases = synthesizePhases(domain, isNocturnal, isDiurnal, isExpress, isDeep, speakerOnly)
    val totalMinutes = phases.sumOf { it.durationMinutes }
    val mantra = pickSynthesizedMantra(domain, query, recentMantras)
    val title = generateDynamicTitle(domain, query)
    val corePhase = phases.getOrNull(1) ?: phases[0]

    val multiPhaseProtocol = TreatmentProtocol(
      id = domain.baseProtocolId,
      number = 0,
      emoji = domain.emoji,
      title = title,
      category = domain.category,
      summary = domain.summary,
      benefits = domain.benefits,
      mantra = mantra,
      consultantGuide = domain.guide,
      carrierHz = corePhase.carrierHz,
      soundMode = corePhase.soundMode,
      beatHz = corePhase.beatHz,
      orbitSpeed = corePhase.orbitSpeed,
      durationMinutes = totalMinutes,
      lightColorHex = corePhase.lightColorHex,
      lightColorName = corePhase.lightColorName,
      lightColor = corePhase.lightColor,
      secondaryLightColor = phases.firstOrNull()?.lightColor,
      multiPhaseSteps = phases.mapIndexed { idx, step ->
        if (idx == 0) step.copy(mantra = mantra) else step
      },
    )

    val aiText = buildClinicalExplanation(
      protocol = multiPhaseProtocol,
      query = query,
      domain = domain,
      secondaryDomain = secondaryDomain,
      mantra = mantra,
      phases = phases,
      safetyAlert = safetyAlert,
      isNocturnal = isNocturnal,
      isDiurnal = isDiurnal,
      customIntro = customIntro,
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
      isRedFlag = false,
      rationale = domain.rationale,
      clinicalDomainId = domain.id,
    )
  }

  private fun conversationalReply(text: String): ChatMessage =
    ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      sender = MessageSender.AI_EXPERT,
      text = text,
      recommendedProtocol = null,
      generatedMantra = null,
      source = AiResponseSource.OFFLINE_ENGINE,
    )

  private fun hasAnyToken(tokens: List<String>, candidates: Set<String>): Boolean =
    tokens.any { it in candidates }

  private fun isNoiseOrGibberish(qNorm: String, tokens: List<String>): Boolean {
    val lettersOnly = qNorm.filter { it in 'a'..'z' }
    if (lettersOnly.length < 2) return true
    if (repeatSpamRegex.containsMatchIn(lettersOnly)) return true
    if (!vowelsRegex.containsMatchIn(lettersOnly)) return true
    val allowedShort = setOf("ok", "si", "no", "fe", "paz", "atm")
    if (tokens.size == 1 && tokens[0].length <= 2 && tokens[0] !in allowedShort) return true
    // Detect random consonant clusters like "sxzq" or overly consonant-heavy nonsense
    val hasValidToken = tokens.any { tok ->
      tok.length >= 2 && vowelsRegex.containsMatchIn(tok)
    }
    return !hasValidToken
  }

  private val humanPainTargets = setOf(
    // Cabeza, rostro, boca y cuello
    "cabeza", "craneo", "frente", "sien", "sienes", "nuca", "cuello", "cervical", "cervicales",
    "garganta", "amigdalas", "oido", "oidos", "oreja", "orejas", "ojo", "ojos", "vista",
    "cara", "rostro", "pomulo", "pomulos", "mejilla", "mejillas", "mandibula", "quijada",
    "diente", "dientes", "muela", "muelas", "encia", "encias", "boca", "lengua", "nariz",
    // Torso, espalda y extremidades
    "hombro", "hombros", "trapecio", "trapecios", "omoplato", "omoplatos", "clavicula",
    "brazo", "brazos", "antebrazo", "codo", "codos", "muneca", "munecas", "mano", "manos",
    "dedo", "dedos", "palma", "espalda", "columna", "lumbar", "lumbares", "dorsal",
    "cintura", "ciatica", "costilla", "costillas", "pecho", "torax", "corazon", "seno", "senos",
    "pulmon", "pulmones", "estomago", "panza", "vientre", "abdomen", "barriga", "tripa", "tripas",
    "colon", "intestino", "intestinos", "higado", "vesicula", "rinon", "rinones", "vejiga",
    "cadera", "caderas", "pelvis", "ingle", "gluteo", "gluteos", "nalga", "nalgas",
    "pierna", "piernas", "muslo", "muslos", "rodilla", "rodillas", "pantorrilla", "pantorrillas",
    "gemelo", "gemelos", "espinilla", "tobillo", "tobillos", "pie", "pies", "talon", "talones",
    "planta", "empeine",
    // Tejidos, localizadores anatómicos y plano emocional válido
    "musculo", "musculos", "tendon", "tendones", "ligamento", "ligamentos",
    "hueso", "huesos", "articulacion", "articulaciones", "nervio", "nervios",
    "piel", "cuerpo", "organismo", "mente", "alma", "espiritu", "vida", "ser",
    "parte", "zona", "area", "region", "lado", "costado", "centro", "base", "punta", "fondo",
    "mitad", "borde", "interior", "perdida", "ausencia", "separacion", "soledad", "tristeza",
    "regla", "menstruacion", "colico", "colicos", "migrana", "cefalea", "gastritis", "lumbago",
    // Pronombres / cuantificadores generales válidos después de "me duele"
    "todo", "toda", "todos", "todas", "mucho", "mucha", "bastante", "demasiado",
    "algo", "poco", "nada", "aqui", "aca", "ahi", "alli", "eso", "esto"
  )

  private val painQualifiers = setOf(
    "fuerte", "intenso", "intensa", "horrible", "terrible", "agudo", "aguda",
    "cronico", "cronica", "leve", "constante", "punzante", "muscular", "musculares",
    "fisico", "fisica", "articular", "emocional", "profundo", "profunda",
    "insoportable", "persistente", "general", "generalizado", "nocturno", "diurno",
    "el", "la", "los", "las", "un", "una", "unos", "unas", "mi", "mis", "tu", "tus", "su", "sus"
  )

  private val nonHumanSubjects = setOf(
    "perro", "perra", "perrito", "perrita", "cachorro", "cachorra",
    "gato", "gata", "gatito", "gatita", "michi", "michis",
    "mascota", "mascotas", "conejo", "hamster", "loro", "pajaro", "canario",
    "pez", "peces", "tortuga", "caballo", "vaca", "cerdo", "gallina", "pollo",
    "mesa", "silla", "sillon", "sofa", "escritorio", "estante", "armario", "puerta", "ventana",
    "pared", "techo", "piso", "escalera", "alfombra", "cortina", "mueble", "muebles",
    "carro", "auto", "coche", "camion", "moto", "bicicleta", "llanta",
    "telefono", "celular", "computadora", "laptop", "tablet", "televisor", "tele", "nevera",
    "refrigerador", "licuadora", "lavadora", "zapato", "zapatos", "tenis", "camisa", "pantalon",
    "plato", "vaso", "cuchara", "tenedor", "cuchillo", "olla", "sarten", "llave", "llaves",
    "cuaderno", "libro", "lapiz", "boligrafo", "piedra", "roca", "pelota", "muneco", "juguete",
    "arbol", "maceta"
  )

  private val painWithDeterminerRegex = Regex(
    """\b(?:me\s+(?:duelen?|arden?|pican?|punzan?)|te\s+duelen?|le\s+duelen?|(?:dolor|ardor|contractura|calambre|inflamacion)(?:\s+(?:muy|tan|super|bastante|fuerte|intenso))?\s+(?:de|en))\s+(?:(?:mucho|mucha|bastante|demasiado|horrible|terrible)\s+)?(?:el|la|los|las|mi|mis|tu|tus|su|sus|un|una|unos|unas)\s+([a-z0-9]+)(?:\s+(?:y|e|o)\s+(?:el|la|los|las|mi|mis|tu|tus|su|sus|un|una|unos|unas)\s+([a-z0-9]+))?"""
  )

  private val bareDolorDeRegex = Regex(
    """\b(?:dolor|ardor)\s+de\s+([a-z0-9]+)\b"""
  )

  private val nonHumanSubjectRegex = Regex(
    """\b(?:el|la|los|las|mi|mis|tu|tus|su|sus|un|una|este|esta|estos|estas)\s+(${nonHumanSubjects.joinToString("|")})(?:s|es)?\s+(?:me\s+duele|le\s+duele|tiene|tienen|siente|sienten|sufre|sufren|padece|padecen|esta|estan|anda|andan|llora|lloran|duerme|duermen|no\s+puede\s+dormir|no\s+duerme|necesita(?:\s+(?:terapia|tratamiento|frecuencias|ayuda))?)\b"""
  )

  private val nonHumanClinicalModifierRegex = Regex(
    """\b(?:ansiedad|estres|insomnio|dolor|depresion|tristeza|terapia|tratamiento|frecuencia)\s+(?:de|para)\s+(?:el|la|los|las|mi|mis|un|una)?\s*(${nonHumanSubjects.joinToString("|")})(?:s|es)?\b"""
  )

  private val practicalNonTherapyActionRegex = Regex(
    """\b(?:comprar|vender|precio|cuanto\s+cuesta|limpiar|lavar|reparar|arreglar|cocinar|receta|construir|pintar)\b.*\b(?:cama|colchon|almohada|mesa|silla|carro|auto|coche|casa|zapato|ropa|arroz|pollo|comida|computadora|telefono)\b"""
  )

  private val firstPersonHumanSymptomRegex = Regex(
    """\b(?:yo\s+(?:tengo|siento|estoy)|me\s+siento|estoy\s+(?:muy\s+)?(?:triste|mal|ansioso|ansiosa|estresado|estresada|preocupado|preocupada|desesperado|desesperada|en\s+duelo)|tengo\s+(?:mucha\s+)?(?:ansiedad|tristeza|pena|duelo|estres|angustia|insomnio))\b"""
  )

  private val negationClauseRegex = Regex(
    """\b(?:no\s+(?:tengo|siento|es|son|sufro|padezco|quiero|necesito|busco)|tampoco\s+(?:tengo|siento|es)|sin|nada\s+de)\s+(?:mucho\s+|mucha\s+)?([a-z0-9]+(?:\s+(?:de|en)\s+[a-z0-9]+)?)"""
  )

  private val deficiencyProtectedWords = setOf(
    "energia", "fuerza", "fuerzas", "ganas", "animo", "dormir", "sueno",
    "paz", "calma", "concentracion", "enfoque", "dinero", "alivio", "descanso"
  )

  private fun stripNegatedClauses(qNorm: String): String {
    var result = qNorm
    negationClauseRegex.findAll(qNorm).forEach { match ->
      val targetPhrase = match.groupValues.getOrNull(1).orEmpty().trim()
      val targetWords = targetPhrase.split(' ')
      val isDeficiencySymptom = targetWords.any { it in deficiencyProtectedWords }
      if (!isDeficiencySymptom) {
        result = result.replace(match.value, " ")
      }
    }
    return result.replace(Regex("\\s+"), " ").trim().ifBlank { qNorm }
  }

  private fun isValidHumanPainTarget(target: String): Boolean {
    if (target.isBlank()) return true
    if (target in humanPainTargets || target in painQualifiers) return true
    if (target in nonHumanSubjects) return false
    return target.length >= 5 && humanPainTargets.any { anatomy ->
      anatomy.length >= 5 &&
        abs(anatomy.length - target.length) <= 1 &&
        damerauLevenshtein(target, anatomy) <= 1
    }
  }

  private fun detectAbsurdOrNonHumanReply(cleanQuery: String, qNorm: String): String? {
    val invalidPainTargets = linkedSetOf<String>()

    painWithDeterminerRegex.findAll(qNorm).forEach { match ->
      val firstTarget = match.groupValues.getOrNull(1).orEmpty()
      val secondTarget = match.groupValues.getOrNull(2).orEmpty()
      if (!isValidHumanPainTarget(firstTarget)) {
        invalidPainTargets.add(firstTarget)
      }
      if (!isValidHumanPainTarget(secondTarget)) {
        invalidPainTargets.add(secondTarget)
      }
    }

    bareDolorDeRegex.findAll(qNorm).forEach { match ->
      val target = match.groupValues.getOrNull(1).orEmpty()
      if (!isValidHumanPainTarget(target)) {
        invalidPainTargets.add(target)
      }
    }

    if (invalidPainTargets.isNotEmpty()) {
      val joinedTargets = invalidPainTargets.joinToString(" / ")
      return buildString {
        append("En tu mensaje *\"$cleanQuery\"* mencionas molestia o dolor en **$joinedTargets**, pero eso no corresponde a una parte del cuerpo humano ni a un síntoma terapéutico real.\n\n")
        append("Como asistente de bienestar Tuta Killa, necesito un síntoma físico real (por ejemplo: cabeza, cuello, espalda, mandíbula, estómago) o una necesidad emocional o de descanso (insomnio, ansiedad, estrés, cansancio) para diseñar un tratamiento válido.")
      }
    }

    val clinicalMashupMatch = nonHumanClinicalModifierRegex.find(qNorm)
    if (clinicalMashupMatch != null) {
      val subject = clinicalMashupMatch.groupValues[1]
      return buildString {
        append("En tu mensaje *\"$cleanQuery\"* asocias un síntoma con **$subject**, lo cual no corresponde a una condición humana real.\n\n")
        append("Los protocolos de Tuta Killa están diseñados exclusivamente para el bienestar físico, emocional y del descanso en personas. Cuéntame qué sientes tú y con gusto preparo tu sesión.")
      }
    }

    val nonHumanMatch = nonHumanSubjectRegex.find(qNorm)
    if (nonHumanMatch != null && !firstPersonHumanSymptomRegex.containsMatchIn(qNorm)) {
      val subject = nonHumanMatch.groupValues[1]
      return buildString {
        append("En tu mensaje *\"$cleanQuery\"* haces referencia a **$subject**, y no a un síntoma en una persona.\n\n")
        append("Los protocolos de Tuta Killa están pensados exclusivamente para el equilibrio físico, emocional y el descanso en seres humanos. Si tú personalmente sientes ansiedad, cansancio, insomnio o alguna molestia, cuéntame cómo te sientes y con gusto preparo tu sesión.")
      }
    }

    if (practicalNonTherapyActionRegex.containsMatchIn(qNorm)) {
      return buildString {
        append("Tu consulta *\"$cleanQuery\"* parece referirse a una tarea práctica o de objetos cotidianos, no a una molestia física ni emocional.\n\n")
        append("Cuéntame cómo te sientes tú o qué estado de bienestar deseas trabajar hoy y con gusto preparo tu protocolo de 4 fases.")
      }
    }

    return null
  }

  private fun handleConversationalFollowUp(
    cleanQuery: String,
    qNorm: String,
    tokens: List<String>,
    recentMantras: Set<String>,
    conversationHistory: List<ChatMessage>,
  ): ChatMessage? {
    if (conversationHistory.isEmpty()) return null
    val lastProtocolMsg = conversationHistory.lastOrNull { it.sender == MessageSender.AI_EXPERT && it.recommendedProtocol != null }
    val lastDomain = lastProtocolMsg?.clinicalDomainId?.let { id -> clinicalDomains.firstOrNull { it.id == id } }
      ?: lastProtocolMsg?.recommendedProtocol?.let { proto -> clinicalDomains.firstOrNull { it.baseProtocolId == proto.id } }

    // Si el usuario inicia una consulta clínica nueva y distinta, no interceptar como ajuste del protocolo anterior
    val directClinicalMatch = scoreDomains(stripNegatedClauses(qNorm), tokens).firstOrNull()?.takeIf { it.score >= MIN_CLINICAL_SCORE }

    if (lastProtocolMsg != null && lastDomain != null && tokens.size <= 9) {
      val wantsExpress = hasAnyToken(tokens, setOf("corto", "corta", "rapido", "rapida", "expres", "breve")) || qNorm.contains("menos tiempo") || qNorm.contains("mas corto")
      val wantsDeep = hasAnyToken(tokens, setOf("largo", "larga", "profundo", "profunda")) || qNorm.contains("mas tiempo") || qNorm.contains("mas largo")
      val wantsNocturnal = qNorm.contains("para la noche") || qNorm.contains("para dormir") || qNorm.contains("antes de dormir") || hasAnyToken(tokens, setOf("nocturno", "nocturna"))
      val wantsDiurnal = qNorm.contains("para el dia") || qNorm.contains("sin dormirme") || hasAnyToken(tokens, setOf("diurno", "diurna"))
      val wantsSpeakerOnly = qNorm.contains("sin audifon") || qNorm.contains("sin auricular") || hasAnyToken(tokens, setOf("altavoz", "parlante", "bocina"))
      val wantsNewMantra = qNorm.contains("otro mantra") || qNorm.contains("cambia el mantra") || qNorm.contains("otra afirmacion") || qNorm.contains("nueva frase")

      if (wantsExpress || wantsDeep || wantsNocturnal || wantsDiurnal || wantsSpeakerOnly || wantsNewMantra) {
        if (directClinicalMatch == null || directClinicalMatch.domain.id == lastDomain.id || wantsSpeakerOnly || wantsExpress || wantsDeep || wantsNewMantra) {
          val modeNote = when {
            wantsSpeakerOnly -> "Adapté todas las fases de tu sesión a **Tono Puro armónico** para que puedas escucharla cómodamente por altavoz, sin necesidad de audífonos."
            wantsExpress -> "Ajusté tu sesión actual a una **versión exprés** más breve manteniendo la progresión de las 4 fases."
            wantsDeep -> "Amplié tu sesión actual a una **versión profunda** de mayor duración para reforzar la inmersión."
            wantsNocturnal -> "Adapté tu sesión al **modo nocturno** (pulsos Delta/Theta suaves) para acompañarte antes de dormir."
            wantsDiurnal -> "Adapté tu sesión al **modo diurno Alfa** para mantener calma lúcida sin provocar sueño."
            else -> "Generé una **nueva afirmación / mantra** dedicada para acompañar tu protocolo actual."
          }
          return buildProtocolMessage(
            domain = lastDomain,
            query = cleanQuery,
            recentMantras = recentMantras,
            isNocturnal = wantsNocturnal,
            isDiurnal = wantsDiurnal,
            isExpress = wantsExpress,
            isDeep = wantsDeep,
            speakerOnly = wantsSpeakerOnly,
            customIntro = "Perfecto, sobre tu consulta (*\"$cleanQuery\"*): $modeNote",
          )
        }
      }

      // Dudas sobre el protocolo recién generado ("necesito audifonos?", "por que?", "cuanto dura?")
      val asksAboutActiveProtocol = qNorm.contains("audifon") || qNorm.contains("auricular") ||
        qNorm.contains("por que") || qNorm.contains("para que") || qNorm.contains("cuanto dura") ||
        qNorm.contains("como lo uso") || qNorm.contains("como se usa") || qNorm.contains("altavoz")
      if (asksAboutActiveProtocol && directClinicalMatch == null) {
        val proto = lastProtocolMsg.recommendedProtocol!!
        val usesHeadphones = proto.multiPhaseSteps.any { it.soundMode == SoundMode.BINAURAL || it.soundMode == SoundMode.EIGHT_D }
        return conversationalReply(
          text = buildString {
            append("Sobre tu protocolo activo **${proto.title}** (${proto.durationMinutes} min):\n\n")
            append("• **Audífonos / Altavoz:** ")
            append(
              if (usesHeadphones) {
                "Incluye fases **Binaurales / 8D**, por lo que se recomienda escucharlo con audífonos estéreo a volumen suave. Si prefieres escucharlo sin audífonos, escríbeme *\"sin audífonos\"* y lo adapto a Tono Puro."
              } else {
                "Todas sus fases están en **Tono Puro**, así que puedes escucharlo libremente sin audífonos o con altavoz."
              }
            )
            append("\n• **Por qué funciona así:** ${lastDomain.rationale}\n")
            append("• **Cómo practicarlo:** ${lastDomain.guide}")
          }
        )
      }
    }

    return null
  }

  private fun isPureGreeting(tokens: List<String>, qNorm: String): Boolean {
    val greetingWords = setOf("hola", "buenos", "buenas", "dias", "tardes", "noches", "saludos", "hey", "holi", "alo")
    val fillerWords = setOf("como", "estas", "esta", "tal", "que", "todo", "bien", "amigo", "asistente", "doctor", "ia")
    if (tokens.isEmpty()) return false
    val hasGreeting = tokens.any { it in greetingWords } || qNorm.contains("que tal") || qNorm.contains("como estas")
    return hasGreeting && tokens.all { it in greetingWords || it in fillerWords }
  }

  private fun isCourtesyOrClosing(tokens: List<String>, qNorm: String): Boolean {
    val courtesyWords = setOf(
      "gracias", "muchas", "agradezco", "ok", "vale", "perfecto", "genial", "excelente",
      "entendido", "listo", "adios", "chao", "chau", "hasta", "luego", "nos", "vemos", "bien"
    )
    if (tokens.isEmpty()) return false
    val positiveWellnessPhrases = listOf(
      "me siento mejor", "estoy mejor", "me siento bien", "ya estoy bien",
      "me ayudo", "me sirvio", "funciono", "mucho mejor"
    )
    return tokens.all { it in courtesyWords } ||
      qNorm == "de acuerdo" ||
      positiveWellnessPhrases.any { qNorm.contains(it) }
  }

  private fun isEducationalQuestion(tokens: List<String>, qNorm: String): Boolean {
    val metaTriggers = listOf(
      "como funciona", "que es tuta killa", "quien eres", "que haces", "que puedes hacer",
      "para que sirve", "audifonos", "auriculares", "binaural", "solfeggio", "schumann",
      "sin internet", "offline", "como se usa", "como usar", "instrucciones", "que frecuencias"
    )
    return metaTriggers.any { qNorm.contains(it) } ||
      (hasAnyToken(tokens, setOf("528", "432", "396", "639", "741", "852", "963", "174", "285", "417", "hz", "hertz")) &&
        tokens.size <= 7)
  }

  private fun buildEducationalAnswer(qNorm: String): String =
    when {
      qNorm.contains("audifon") || qNorm.contains("auricular") || qNorm.contains("binaural") ->
        "Los **pulsos binaurales** requieren audífonos estéreo porque envían una frecuencia ligeramente distinta a cada oído para sincronizar las ondas cerebrales (Delta para dormir, Theta para calma profunda, Alfa para enfoque). El **Tono Puro**, en cambio, puedes escucharlo sin audífonos o con altavoz."
      qNorm.contains("528") || qNorm.contains("432") || qNorm.contains("solfeggio") || qNorm.contains("hz") || qNorm.contains("hertz") ->
        "Las **frecuencias Solfeggio y armónicas** (como 174 Hz para aliviar tensión física, 432 Hz para calma natural, 528 Hz para plexo solar y armonización, o 639 Hz para equilibrio emocional) se combinan en 4 fases secuenciales dentro de la app. Si me dices qué síntoma quieres tratar, te preparo la secuencia exacta."
      else ->
        "Soy el **Asistente Terapéutico de Tuta Killa**, integrado directamente en tu teléfono para funcionar incluso sin internet.\n\nAnalizo tus síntomas físicos, emocionales o de descanso y diseño **protocolos de 4 fases** (Entrada, Núcleo 1, Núcleo 2 y Cierre) con frecuencias armónicas, luz cromática y un mantra personalizado.\n\nCuéntame qué molestia o propósito quieres trabajar hoy."
    }

  private fun isVagueTherapeuticIntent(tokens: List<String>, qNorm: String): Boolean {
    val vagueSignals = setOf(
      "dolor", "duele", "molestia", "mal", "malestar", "enfermo", "enferma",
      "sintoma", "sintomas", "ayuda", "ayudame", "necesito", "tratamiento",
      "terapia", "protocolo", "frecuencia", "frecuencias", "consejo", "recomienda", "siento"
    )
    return tokens.any { it in vagueSignals } || qNorm.contains("me siento mal") || qNorm.contains("no me siento bien")
  }

  private fun scoreDomains(qNorm: String, tokens: List<String>): List<ScoredDomain> {
    val results = mutableListOf<ScoredDomain>()

    for (domain in clinicalDomains) {
      var score = 0
      for ((kw, weight) in domain.defaultKeywords) {
        val normKw = normalize(kw)
        if (normKw.contains(' ')) {
          val phraseRegex = Regex("""(?<![a-z0-9])${Regex.escape(normKw)}(?![a-z0-9])""")
          if (phraseRegex.containsMatchIn(qNorm)) {
            score += weight * 2
          } else {
            val parts = normKw.split(' ').filter { it.length >= 3 }
            if (parts.isNotEmpty() && parts.all { part -> tokens.any { it == part || (part.length >= 5 && it.startsWith(part)) } }) {
              score += weight + 2
            }
          }
        } else {
          val matchedExactOrStem =
            if (normKw.length <= 4) {
              tokens.any { it == normKw }
            } else {
              tokens.any { it == normKw || it.startsWith(normKw) }
            }

          if (matchedExactOrStem) {
            score += weight * 2
          } else if (normKw.length >= 5) {
            // Tolerancia controlada a errores tipográficos reales (ej. "insomio", "anciedad", "estomgo")
            val hasFuzzyMatch = tokens.any { token ->
              token.length >= 5 &&
                abs(token.length - normKw.length) <= 1 &&
                damerauLevenshtein(token, normKw) <= 1
            }
            if (hasFuzzyMatch) {
              score += weight + 3
            }
          }
        }
      }

      if (score > 0) {
        if (domain.category == ProtocolCategory.DINERO && hasAnyToken(tokens, setOf("dinero", "plata", "abundancia", "prosperidad", "deudas"))) {
          score += 6
        }
        if (domain.category == ProtocolCategory.AMOR && hasAnyToken(tokens, setOf("pareja", "perdon", "amor", "corazon", "duelo"))) {
          score += 6
        }
        results.add(ScoredDomain(domain, score))
      }
    }

    return results.sortedByDescending { it.score }
  }

  private fun damerauLevenshtein(a: String, b: String): Int {
    val n = a.length
    val m = b.length
    val dp = Array(n + 1) { IntArray(m + 1) }
    for (i in 0..n) dp[i][0] = i
    for (j in 0..m) dp[0][j] = j
    for (i in 1..n) {
      for (j in 1..m) {
        val cost = if (a[i - 1] == b[j - 1]) 0 else 1
        var v = minOf(
          dp[i - 1][j] + 1,
          dp[i][j - 1] + 1,
          dp[i - 1][j - 1] + cost
        )
        if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
          v = minOf(v, dp[i - 2][j - 2] + cost)
        }
        dp[i][j] = v
      }
    }
    return dp[n][m]
  }

  private fun synthesizePhases(
    domain: ClinicalDomain,
    isNocturnal: Boolean,
    isDiurnal: Boolean,
    isExpress: Boolean,
    isDeep: Boolean,
    speakerOnly: Boolean = false,
  ): List<TherapyPhaseStep> {
    val templates = domain.phaseTemplates.take(4)
    return templates.mapIndexed { idx, t ->
      var minutes = t.durationMinutes
      if (isExpress) {
        minutes = when (idx) {
          0 -> 2
          1 -> 4
          2 -> 4
          else -> 2
        }
      } else if (isDeep) {
        minutes = when (idx) {
          0 -> 3
          1 -> 6
          2 -> 6
          else -> 4
        }
      }

      var beat = t.beatHz
      if (isNocturnal && idx in 1..2 && beat > 4.0) {
        beat = if (idx == 1) 4.0 else 2.0
      } else if (isDiurnal && idx in 1..2 && beat < 8.0) {
        beat = if (idx == 1) 10.0 else 12.0
      }

      val resolvedMode = if (speakerOnly) SoundMode.PURE_TONE else t.soundMode

      TherapyPhaseStep(
        phaseIndex = idx,
        phaseTitle = t.title,
        carrierHz = t.carrierHz,
        soundMode = resolvedMode,
        beatHz = beat,
        orbitSpeed = t.orbitSpeed,
        durationMinutes = minutes.coerceIn(1, 10),
        lightColorHex = t.hexColor,
        lightColorName = t.colorName,
        lightColor = runCatching { Color(android.graphics.Color.parseColor(t.hexColor)) }.getOrDefault(Color(0xFF40E0D0)),
        purpose = t.purpose,
        breathGuide = t.breathGuide,
        mantra = t.defaultMantra,
      )
    }
  }

  private fun generateDynamicTitle(domain: ClinicalDomain, query: String): String {
    val qNorm = normalize(query)
    return when {
      qNorm.contains("insomnio") -> "Protocolo de Inducción Nocturna y Sueño Profundo"
      qNorm.contains("bruxismo") || qNorm.contains("dientes") -> "Protocolo de Alivio Mandibular y Bruxismo ATM"
      qNorm.contains("gastritis") || qNorm.contains("estomago") -> "Armonía Neurodigestiva del Plexo Solar"
      qNorm.contains("cefalea") || qNorm.contains("migrana") || qNorm.contains("cabeza") -> "Descompresión Neurosensorial de Cefalea y Sienes"
      qNorm.contains("espalda") || qNorm.contains("lumbar") || qNorm.contains("cuello") -> "Liberación Miofascial de Cuello y Columna"
      qNorm.contains("duelo") || qNorm.contains("separac") -> "Bálsamo del Corazón y Proceso de Duelo"
      qNorm.contains("ansiedad") || qNorm.contains("panico") -> "Sintonización Vagal y Alivio Inmediato de Ansiedad"
      qNorm.contains("examen") || qNorm.contains("estudi") -> "Claridad Cognitiva y Retención para Exámenes"
      qNorm.contains("dinero") || qNorm.contains("abundancia") -> "Enraizamiento de Prosperidad y Certeza Material"
      qNorm.contains("fatiga") || qNorm.contains("cansancio") -> "Restauración Celular y Recarga Vital"
      else -> domain.baseTitle
    }
  }

  private fun pickSynthesizedMantra(
    domain: ClinicalDomain,
    query: String,
    recentMantras: Set<String>,
  ): String {
    val normalizedRecent = recentMantras.map { normalize(it.trim()) }.toSet()
    val availableHandcrafted = domain.mantras.filterNot { normalize(it.trim()) in normalizedRecent }

    if (availableHandcrafted.isNotEmpty()) {
      val hash = abs((query + System.nanoTime().toString()).hashCode())
      return availableHandcrafted[hash % availableHandcrafted.size]
    }

    // Combinatorial generative synthesis if handcrafted ones were used
    val intros = listOf(
      "En este instante sagrado",
      "Con cada respiración consciente",
      "Desde el centro de mi tranquilidad",
      "Permito que esta frecuencia armónica",
      "Suelto toda prisa y",
      "En perfecta sincronía con mi ser",
      "Abro espacio a la calma y",
    )
    val verbs = listOf(
      "disuelve toda tensión acumulada en",
      "devuelve el orden y la ligereza natural a",
      "restaura la quietud y el bienestar en",
      "limpia cualquier bloqueo persistente en",
      "despierta un descanso seguro y reparador en",
      "sintoniza con infinita sabiduría el ritmo de",
    )
    val centers = listOf(
      "mi mente y mi sistema nervioso,",
      "mi cuerpo y mis pensamientos,",
      "mi respiración y mi centro vital,",
      "mi descanso y mi templo interior,",
      "cada célula y cada músculo,",
    )
    val closings = listOf(
      "permitiéndome vivir con plenitud, ligereza y serenidad.",
      "encontrando refugio en la paz inquebrantable del presente.",
      "despertando mi vitalidad limpia, constante y renovada.",
      "confiando en la sabiduría sanadora que habita en mí.",
      "caminando con certeza, dignidad y profundo agradecimiento.",
    )

    val seed = abs((query + System.currentTimeMillis().toString()).hashCode())
    val i1 = intros[seed % intros.size]
    val i2 = verbs[(seed / 7) % verbs.size]
    val i3 = centers[(seed / 13) % centers.size]
    val i4 = closings[(seed / 19) % closings.size]

    return "$i1 $i2 $i3 $i4"
  }

  private fun buildClinicalExplanation(
    protocol: TreatmentProtocol,
    query: String,
    domain: ClinicalDomain,
    secondaryDomain: ClinicalDomain? = null,
    mantra: String,
    phases: List<TherapyPhaseStep>,
    safetyAlert: String?,
    isNocturnal: Boolean,
    isDiurnal: Boolean,
    customIntro: String? = null,
  ): String {
    return buildString {
      if (!customIntro.isNullOrBlank()) {
        append("$customIntro\n\n")
      } else {
        append("He analizado con atención tu pedido: *\"$query\"*.\n\n")
      }

      if (!safetyAlert.isNullOrBlank()) {
        append("⚠️ **Aviso de Cuidado y Seguridad:**\n$safetyAlert\n\n")
      }

      append("🌿 **Criterio Psicoacústico y Enfoque:**\n")
      append("${domain.rationale}")
      if (secondaryDomain != null) {
        append(" Además, se integra apoyo complementario para ${secondaryDomain.summary.lowercase().trimEnd('.')}.")
      }
      append("\n\n")

      append("✨ **Beneficio Clave:**\n")
      append("${protocol.benefits}\n\n")

      append("🌙 **Momento y Postura Recomendada:**\n")
      append(if (isNocturnal) "Sesión nocturna antes de dormir o acostado en reposo." else if (isDiurnal) "Sesión diurna en postura cómoda con columna erguida." else "Sesión en un espacio tranquilo y libre de interrupciones.")
      append("\n\n")

      append("💡 **Guía de Práctica:**\n")
      append("${domain.guide}\n\n")

      append("💎 **Afirmación / Mantra Guía:**\n")
      append("\"$mantra\"")
    }
  }
}
