package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

data class ChatMessage(
  val id: String,
  val sender: MessageSender,
  val text: String,
  val timestamp: Long = System.currentTimeMillis(),
  val recommendedProtocol: TreatmentProtocol? = null,
  val suggestedFrequencyLabel: String? = null,
  val generatedMantra: String? = null,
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

  fun getInitialGreeting(): ChatMessage {
    return ChatMessage(
      id = "greeting_0",
      sender = MessageSender.AI_EXPERT,
      text = "Hola. Soy tu Asistente Terapéutico IA 100% offline, especializado en naturopatía, frecuencias de Solfeggio, ondas cerebrales y luz de sanación.\n\nCuéntame qué dolencia, emoción o bloqueo experimentas hoy (por ejemplo: insomnio, estrés, dolor muscular, tristeza o falta de concentración), y diseñaré el tratamiento perfecto para ti junto con un mantra sanador único.",
    )
  }

  fun processUserQuery(query: String): ChatMessage {
    val q = query.lowercase().trim()
    val allProtocols = SolfeggioCatalog.protocols

    // Match keywords with specific visceral/sleep/cardiac keywords before generic pain
    val matchedProtocol = when {
      q.contains("estómago") || q.contains("estomago") || q.contains("digestión") || q.contains("digestion") || q.contains("digestiv") || q.contains("gastrit") || q.contains("abdomen") || q.contains("panza") || q.contains("vientre") ->
        allProtocols.first { it.id == "armonia_digestiva" }
      q.contains("dormir") || q.contains("insomnio") || q.contains("sueño") || q.contains("sueno") || q.contains("desvelo") || q.contains("noche") ->
        allProtocols.first { it.id == "sueno_profundo" }
      q.contains("cardíac") || q.contains("cardiac") || q.contains("presión") || q.contains("presion") || q.contains("pulso") || q.contains("palpitac") ->
        allProtocols.first { it.id == "equilibrio_vascular" }
      q.contains("dolor") || q.contains("cabeza") || q.contains("muscular") || q.contains("espalda") || q.contains("cuello") || q.contains("inflamación") || q.contains("inflamacion") || q.contains("físico") || q.contains("fisico") ->
        allProtocols.first { it.id == "dolor_fisico" }
      q.contains("estrés") || q.contains("estres") || q.contains("ansiedad") || q.contains("nervios") || q.contains("calma") || q.contains("agobio") || q.contains("tensión") || q.contains("tension") ->
        allProtocols.first { it.id == "antiestres_samay" }
      q.contains("triste") || q.contains("desánimo") || q.contains("desanimo") || q.contains("apatía") || q.contains("apatia") || q.contains("llorar") || q.contains("melancol") || q.contains("tristeza") || q.contains("depres") ->
        allProtocols.first { it.id == "liberacion_tristeza" }
      q.contains("concentra") || q.contains("estudio") || q.contains("enfoque") || q.contains("memoria") || q.contains("mente") || q.contains("claridad") || q.contains("examen") ->
        allProtocols.first { it.id == "claridad_mental" }
      q.contains("dinero") || q.contains("prosper") || q.contains("abundancia") || q.contains("escasez") || q.contains("finan") || q.contains("riqueza") || q.contains("empleo") ->
        allProtocols.first { it.id == "prosperidad_material" }
      q.contains("amor") || q.contains("pareja") || q.contains("perdón") || q.contains("perdon") || q.contains("corazón") || q.contains("corazon") || q.contains("relación") || q.contains("relacion") || q.contains("duelo") || q.contains("soledad") ->
        allProtocols.first { it.id == "amor_propio_perdon" }
      q.contains("fatiga") || q.contains("cansancio") || q.contains("energía") || q.contains("energia") || q.contains("vital") || q.contains("agotad") || q.contains("debilidad") ->
        allProtocols.first { it.id == "vitalidad_total" }
      else ->
        allProtocols.first { it.id == "antiestres_samay" }
    }

    val mantra = generateUniqueMantra(q, matchedProtocol)
    val aiText = buildExpertExplanation(matchedProtocol, q, mantra)

    return ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      sender = MessageSender.AI_EXPERT,
      text = aiText,
      recommendedProtocol = matchedProtocol,
      suggestedFrequencyLabel = matchedProtocol.soundSpecLabel(),
      generatedMantra = mantra,
    )
  }

  private fun generateUniqueMantra(query: String, protocol: TreatmentProtocol): String {
    val hash = abs(query.hashCode() + (System.currentTimeMillis() % 10000).toInt())
    val pool = when {
      query.contains("estómago") || query.contains("estomago") || query.contains("digestión") || query.contains("digestion") || query.contains("abdomen") || query.contains("panza") || query.contains("vientre") -> listOf(
        "Mi centro vital está tibio y receptivo; asimilo la vida con paz y ligereza.",
        "Libero todo nudo y tensión en mi vientre; la digestión y la armonía fluyen en mí.",
        "Mi estómago descansa de toda preocupación; el equilibrio natural ha retornado."
      )
      query.contains("dormir") || query.contains("insomnio") || query.contains("sueño") || query.contains("sueno") || query.contains("noche") -> listOf(
        "Suelto el peso del día; mi mente desciende suavemente hacia el descanso profundo.",
        "La noche me envuelve en su manto de paz; mi cuerpo se entrega al sueño reparador.",
        "Cada exhalación me libera de vigilias; duermo en calma y despierto renovado.",
        "El silencio de la luna acuna mis pensamientos; sueño con absoluta tranquilidad.",
        "Confío en el ritmo del descanso; mi mente descansa y se regenera en la oscuridad."
      )
      query.contains("estrés") || query.contains("estres") || query.contains("ansiedad") || query.contains("nervios") || query.contains("tension") || query.contains("tensión") -> listOf(
        "Inhalo luz y serenidad; exhalo toda prisa, exigencia y tensión acumulada.",
        "Mi mente es un río cristalino; las preocupaciones fluyen y se alejan sin tocarme.",
        "Estoy anclado en el presente; aquí y ahora todo está bien en mi interior.",
        "Suelto el control excesivo; el universo sostiene mis pasos con infinita bondad.",
        "Mi respiración es mi refugio; cada latido me devuelve al centro de mi paz."
      )
      query.contains("dolor") || query.contains("cabeza") || query.contains("muscular") || query.contains("espalda") || query.contains("cuello") || query.contains("físico") || query.contains("fisico") -> listOf(
        "Envío ondas de calor y alivio a cada fibra de mi cuerpo; la salud se restablece.",
        "Mi cuerpo es un templo sabio; el dolor se disuelve ante la frecuencia de la armonía.",
        "Suelto toda coraza y rigidez física; el bienestar circula libre por mis venas.",
        "Mío es el derecho a vivir sin cargas físicas; mi organismo vibra en perfecta salud.",
        "Acepto el mensaje de mi cuerpo y lo transformo en alivio, ligereza y bienestar."
      )
      query.contains("estómago") || query.contains("digestión") || query.contains("abdomen") -> listOf(
        "Mi centro vital está tibio y receptivo; asimilo la vida con paz y ligereza.",
        "Libero todo nudo y tensión en mi vientre; la digestión y la armonía fluyen en mí.",
        "Mi estómago descansa de toda preocupación; el equilibrio natural ha retornado."
      )
      query.contains("triste") || query.contains("desánimo") || query.contains("apatía") || query.contains("llorar") -> listOf(
        "La luz de la esperanza amanece en mi pecho; la tristeza se disuelve en comprensión.",
        "Merezco sentir alegría y vitalidad; mi espíritu se eleva con suavidad y gracia.",
        "Acepto mis lágrimas como lluvia fértil; después de la tormenta renace mi fortaleza.",
        "El sol interior vuelve a brillar en mi alma; cada célula se llena de nueva ilusión."
      )
      query.contains("concentra") || query.contains("estudio") || query.contains("enfoque") || query.contains("mente") || query.contains("claridad") -> listOf(
        "Mi mente está lúcida, enfocada y despejada de toda neblina mental.",
        "Comprendo con facilidad, retengo con solidez y decido con absoluta claridad.",
        "Cada pensamiento mío es preciso, ordenado y alineado con mi mayor propósito."
      )
      query.contains("dinero") || query.contains("prosper") || query.contains("abundancia") || query.contains("escasez") -> listOf(
        "La abundancia fluye hacia mi vida en perfecta armonía y gratitud.",
        "Suelto el miedo a la carencia; mis talentos generan prosperidad con facilidad.",
        "Merezco bienestar material y espiritual; actúo con firmeza, seguridad y fe."
      )
      query.contains("amor") || query.contains("pareja") || query.contains("perdón") || query.contains("corazón") -> listOf(
        "Mi corazón está abierto al amor puro, al perdón genuino y a los vínculos sanos.",
        "Me amo tal como soy; al sanar mi interior, atraigo respeto y afecto sincero.",
        "Suelto todo rencor del pasado; el amor fluye libre y generoso en mi vida."
      )
      query.contains("fatiga") || query.contains("cansancio") || query.contains("energía") || query.contains("vital") -> listOf(
        "Cada célula de mi ser se recarga con la energía vital del universo.",
        "El agotamiento se desvanece; la fuerza y la vitalidad renuevan todo mi cuerpo.",
        "Renazco en cada latido; una fuente inagotable de energía habita en mi interior."
      )
      else -> listOf(
        protocol.mantra,
        "Cultivo la armonía, la salud y la gratitud en cada latido de mi existencia.",
        "Mi vibración se alinea con el orden perfecto del universo; estoy en paz y sanando.",
        "La frecuencia de la luz y el sonido guían mis pasos hacia la plenitud."
      )
    }
    return pool[hash % pool.size]
  }

  private fun buildExpertExplanation(protocol: TreatmentProtocol, query: String, mantra: String): String {
    return buildString {
      append("Como experto en naturopatía, frecuencias de Solfeggio y biocuántica sonora, he analizado detalladamente tu consulta (\"$query\").\n\n")
      append("Para armonizar tu campo energético y restaurar tu bienestar, he seleccionado el tratamiento **${protocol.emoji} ${protocol.title}**.\n\n")
      append("• **Frecuencia y Sonido:** ${protocol.soundSpecLabel()}\n")
      append("• **Duración recomendada:** ${protocol.durationMinutes} minutos con ${protocol.lightColorName}.\n")
      append("• **Base naturopática:** ${protocol.benefits}\n\n")
      append("✨ **Mantra Sanador Exclusivo para Tu Pedido:**\n\"$mantra\"\n\n")
      append("Toca el botón inferior para **Cargar este tratamiento y grabar tu mantra** con tu propia voz para iniciar la terapia.")
    }
  }
}
