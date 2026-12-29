package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

enum class SoundMode(
  val key: String,
  val displayName: String,
  val shortLabel: String,
  val requiresHeadphones: Boolean,
  val badgeText: String,
) {
  PURE_TONE(
    key = "pure",
    displayName = "Tono Puro Solfeggio",
    shortLabel = "Tono Puro",
    requiresHeadphones = false,
    badgeText = "🔊 Sin audífonos obligatorios",
  ),
  BINAURAL(
    key = "binaural",
    displayName = "Portadora + Pulso Binaural",
    shortLabel = "Binaural",
    requiresHeadphones = true,
    badgeText = "🎧 Usar audífonos",
  ),
  EIGHT_D(
    key = "8d",
    displayName = "8D Envolvente 360°",
    shortLabel = "8D 360°",
    requiresHeadphones = true,
    badgeText = "🎧 Audífonos para 360°",
  );

  companion object {
    fun fromKey(key: String): SoundMode = entries.firstOrNull { it.key == key } ?: PURE_TONE
  }
}

enum class BinauralPreset(
  val beatHz: Double,
  val label: String,
  val subtitle: String,
) {
  DELTA(2.0, "Delta 2.0 Hz", "Sueño y descanso"),
  THETA(6.0, "Theta 6.0 Hz", "Meditación profunda"),
  SCHUMANN(7.83, "Schumann 7.83 Hz", "Armonía terrestre"),
  ALFA(10.0, "Alfa 10.0 Hz", "Calma y enfoque"),
  GAMMA(40.0, "Gamma 40.0 Hz", "Cognición y lucidez");

  companion object {
    fun matchingOrNull(beatHz: Double): BinauralPreset? =
      entries.firstOrNull { abs(it.beatHz - beatHz) < 0.05 }
  }
}

enum class OrbitSpeed(
  val key: String,
  val seconds: Double,
  val label: String,
) {
  SLOW("slow", 12.0, "Suave (12s)"),
  HARMONIC("harmonic", 8.0, "Armónico (8s)"),
  ACTIVE("active", 5.0, "Activo (5s)");

  companion object {
    fun fromKey(key: String): OrbitSpeed = entries.firstOrNull { it.key == key } ?: SLOW
  }
}

enum class ProtocolCategory(val label: String, val emoji: String) {
  ALL("Todos", "✨"),
  SALUD("Salud", "🌿"),
  MENTE("Mente", "🧠"),
  AMOR("Amor", "❤️"),
  DINERO("Dinero", "💰"),
}

data class LightColorOption(
  val key: String,
  val name: String,
  val hex: String,
  val color: Color,
  val secondaryColor: Color? = null,
  val isSoftDark: Boolean = false,
)

data class TherapyPhaseStep(
  val phaseIndex: Int,
  val phaseTitle: String,
  val carrierHz: Double,
  val soundMode: SoundMode,
  val beatHz: Double = 7.83,
  val orbitSpeed: OrbitSpeed = OrbitSpeed.SLOW,
  val durationMinutes: Int,
  val lightColorHex: String,
  val lightColorName: String,
  val lightColor: Color,
  val purpose: String = "",
  val breathGuide: String = "",
  val mantra: String = "",
) {
  fun soundSpecLabel(): String {
    val hzText = formatHz(carrierHz)
    return when (soundMode) {
      SoundMode.PURE_TONE -> "$hzText Hz · Tono Puro"
      SoundMode.BINAURAL -> {
        val preset = BinauralPreset.matchingOrNull(beatHz)?.label ?: "${formatHz(beatHz)} Hz"
        "$hzText Hz · Binaural $preset"
      }
      SoundMode.EIGHT_D -> "$hzText Hz · 8D ${orbitSpeed.label}"
    }
  }
}

data class TreatmentProtocol(
  val id: String,
  val number: Int,
  val emoji: String,
  val title: String,
  val category: ProtocolCategory,
  val summary: String,
  val benefits: String,
  val mantra: String,
  val consultantGuide: String,
  val carrierHz: Double,
  val soundMode: SoundMode,
  val beatHz: Double = 7.83,
  val orbitSpeed: OrbitSpeed = OrbitSpeed.SLOW,
  val durationMinutes: Int,
  val lightColorHex: String,
  val lightColorName: String,
  val lightColor: Color,
  val secondaryLightColor: Color? = null,
  val isClassicSleepShortcut: Boolean = false,
  val multiPhaseSteps: List<TherapyPhaseStep> = emptyList(),
) {
  val isMultiPhase: Boolean
    get() = multiPhaseSteps.size >= 2

  fun soundSpecLabel(): String {
    if (isClassicSleepShortcut) return "14→2 Hz · Delta progresivo"
    if (isMultiPhase) {
      val totalMin = multiPhaseSteps.sumOf { it.durationMinutes.coerceAtLeast(1) }
      return "${multiPhaseSteps.size} fases · $totalMin min (modos independientes)"
    }
    val hzText = formatHz(carrierHz)
    return when (soundMode) {
      SoundMode.PURE_TONE -> "$hzText Hz · Tono Puro"
      SoundMode.BINAURAL -> {
        val preset = BinauralPreset.matchingOrNull(beatHz)?.label ?: "${formatHz(beatHz)} Hz"
        "$hzText Hz · Binaural $preset"
      }
      SoundMode.EIGHT_D -> "$hzText Hz · 8D ${orbitSpeed.label}"
    }
  }
}

data class CustomFrequencyPreset(
  val id: String,
  val name: String,
  val carrierHz: Double,
  val soundMode: SoundMode,
  val beatHz: Double,
  val orbitSpeed: OrbitSpeed,
  val durationMinutes: Int,
  val lightColorHex: String,
  val lightColorName: String,
  val isSoftDarkLight: Boolean,
  val sourceType: String = "CUSTOM",
  val emoji: String = "🎛️",
  val mantra: String = "",
  val guideNote: String = "",
  val protocolId: String = "custom_frequency",
  val secondaryLightColorHex: String? = null,
  val multiPhaseSteps: List<TherapyPhaseStep> = emptyList(),
) {
  val isAiTreatment: Boolean
    get() = sourceType == "AI"
}

data class ProtocolSessionConfig(
  val protocolId: String = "custom_frequency",
  val title: String,
  val subtitle: String,
  val emoji: String,
  val carrierHz: Double,
  val soundMode: SoundMode,
  val beatHz: Double,
  val orbitSpeed: OrbitSpeed,
  val durationMinutes: Int,
  val lightColor: Color,
  val secondaryLightColor: Color? = null,
  val lightColorHex: String,
  val lightColorName: String,
  val isSoftDarkLight: Boolean = false,
  val useRecordedVoice: Boolean = false,
  val voiceIntervalSeconds: Int = 45,
  val affirmationText: String = "",
  val guideNote: String = "",
  val journeySteps: List<ChakraFrequency> = emptyList(),
  val multiPhaseSteps: List<TherapyPhaseStep> = emptyList(),
  val minutesPerStep: Int = 2,
  val musicFilePath: String? = null,
  val voiceFileOverridePath: String? = null,
  val introVoiceEnabled: Boolean = false,
  val introVoiceKey: IntroVoiceKey? = null,
  val customWelcomeAudioPath: String? = null,
  val customClosingAudioPath: String? = null,
)

fun formatHz(value: Double): String =
  if (value % 1.0 == 0.0) value.toLong().toString()
  else if ((value * 10.0) % 1.0 == 0.0) "%.1f".format(value)
  else "%.2f".format(value)

enum class QuickTabKind {
  CARRIER_HZ,
  BINAURAL_BEAT_HZ,
}

data class QuickFrequencyTab(
  val id: String,
  val hzLabel: String,
  val valueHz: Double,
  val subtitle: String,
  val accentColor: Color,
  val kind: QuickTabKind = QuickTabKind.CARRIER_HZ,
)

object SolfeggioCatalog {
  val quickFrequenciesHz: List<Int> = listOf(174, 285, 396, 417, 528, 639, 741, 852, 963)
  val durationOptionsMinutes: List<Int> = listOf(5, 10, 15, 20, 30)

  val solfeggioQuickTabs: List<QuickFrequencyTab> =
    listOf(
      QuickFrequencyTab("hz_174", "174 Hz", 174.0, "Base · Alivio", Color(0xFFD96B27)),
      QuickFrequencyTab("hz_285", "285 Hz", 285.0, "Vitalidad", Color(0xFFF5D36F)),
      QuickFrequencyTab("hz_396", "396 Hz", 396.0, "Raíz", Color(0xFFE53935)),
      QuickFrequencyTab("hz_417", "417 Hz", 417.0, "Sacral", Color(0xFFFB8C00)),
      QuickFrequencyTab("hz_528", "528 Hz", 528.0, "Plexo Solar", Color(0xFFFDD835)),
      QuickFrequencyTab("hz_639", "639 Hz", 639.0, "Corazón", Color(0xFF43A047)),
      QuickFrequencyTab("hz_741", "741 Hz", 741.0, "Garganta", Color(0xFF1E88E5)),
      QuickFrequencyTab("hz_852", "852 Hz", 852.0, "Tercer Ojo", Color(0xFF7E57C2)),
      QuickFrequencyTab("hz_963", "963 Hz", 963.0, "Corona", Color(0xFFD946EF)),
    )

  val specialQuickTabs: List<QuickFrequencyTab> =
    listOf(
      QuickFrequencyTab(
        id = "wave_schumann",
        hzLabel = "7.83 Hz",
        valueHz = 7.83,
        subtitle = "Schumann",
        accentColor = Color(0xFF2DD4BF),
        kind = QuickTabKind.BINAURAL_BEAT_HZ,
      ),
      QuickFrequencyTab(
        id = "wave_gamma",
        hzLabel = "40 Hz",
        valueHz = 40.0,
        subtitle = "Gamma",
        accentColor = Color(0xFFA78BFA),
        kind = QuickTabKind.BINAURAL_BEAT_HZ,
      ),
      QuickFrequencyTab(
        id = "hz_432",
        hzLabel = "432 Hz",
        valueHz = 432.0,
        subtitle = "Universo",
        accentColor = Color(0xFFF5C86B),
        kind = QuickTabKind.CARRIER_HZ,
      ),
    )

  val customLightColors: List<LightColorOption> =
    listOf(
      LightColorOption("soft_dark", "Suave / Oscura", "#141A33", Color(0xFF141A33), Color(0xFF283566), isSoftDark = true),
      LightColorOption("solar_gold", "Oro solar", "#F5D36F", Color(0xFFF5D36F)),
      LightColorOption("terracotta", "Terracota", "#D96B27", Color(0xFFD96B27)),
      LightColorOption("emerald", "Verde esmeralda", "#43A047", Color(0xFF43A047)),
      LightColorOption("turquoise", "Ámbar / Turquesa", "#40E0D0", Color(0xFF40E0D0), Color(0xFFF5C86B)),
      LightColorOption("sky_blue", "Azul cielo", "#1E88E5", Color(0xFF1E88E5)),
      LightColorOption("golden_yellow", "Amarillo dorado", "#FDD835", Color(0xFFFDD835)),
      LightColorOption("ruby_red", "Rojo rubí", "#E53935", Color(0xFFE53935)),
      LightColorOption("rose_emerald", "Rosa / Esmeralda", "#EC4899", Color(0xFFEC4899), Color(0xFF43A047)),
      LightColorOption("vital_orange", "Naranja vital", "#FB8C00", Color(0xFFFB8C00)),
    )

  private val frequencyColorAnchors: List<Pair<Double, String>> =
    listOf(
      174.0 to "terracotta",
      285.0 to "solar_gold",
      396.0 to "ruby_red",
      417.0 to "vital_orange",
      432.0 to "turquoise",
      528.0 to "golden_yellow",
      639.0 to "emerald",
      741.0 to "sky_blue",
      852.0 to "rose_emerald",
      963.0 to "rose_emerald",
    )

  fun recommendedLightKeyForHz(carrierHz: Double, specialWaveHz: Double? = null): String {
    if (specialWaveHz != null) {
      return when {
        kotlin.math.abs(specialWaveHz - 7.83) < 0.05 -> "turquoise"
        kotlin.math.abs(specialWaveHz - 40.0) < 0.05 -> "sky_blue"
        else -> "turquoise"
      }
    }
    return frequencyColorAnchors.minByOrNull { kotlin.math.abs(it.first - carrierHz) }?.second
      ?: "golden_yellow"
  }

  val protocols: List<TreatmentProtocol> =
    listOf(
      TreatmentProtocol(
        id = "dolor_fisico",
        number = 1,
        emoji = "🪨",
        title = "Alivio de Dolor Físico e Inflamación",
        category = ProtocolCategory.SALUD,
        summary = "Tensión muscular, cuello/espalda, pesadez tensional y fatiga física.",
        benefits = "Favorece la relajación profunda del tejido muscular y disminuye la percepción de tensión física acumulada mediante la portadora grave de 174 Hz acoplada al ritmo Delta de 2.0 Hz.",
        mantra = "Mi cuerpo se afloja, respira profundo y libera toda tensión en paz.",
        consultantGuide = "Colócate cómodo, usa audífonos y ubica la luz terracota frente a ti en un cuarto tenue. Inhala lento en 4 segundos y exhala en 6 soltando hombros y espalda.",
        carrierHz = 174.0,
        soundMode = SoundMode.BINAURAL,
        beatHz = 2.0,
        durationMinutes = 15,
        lightColorHex = "#D96B27",
        lightColorName = "Luz terracota",
        lightColor = Color(0xFFD96B27),
      ),
      TreatmentProtocol(
        id = "equilibrio_vascular",
        number = 2,
        emoji = "💚",
        title = "Equilibrio Vascular y Calma Cardíaca",
        category = ProtocolCategory.SALUD,
        summary = "Tensión nerviosa, pulso acelerado y calma vagal.",
        benefits = "Combina la frecuencia armónica de 639 Hz con el pulso terrestre Schumann (7.83 Hz) para invitar al sistema nervioso autónomo a desacelerar y recuperar coherencia.",
        mantra = "Mi corazón late sereno; cada respiro me devuelve equilibrio y calma.",
        consultantGuide = "Usa audífonos y mantén respiración rítmica pausada (5 segundos al inhalar, 5 al exhalar) observando suavemente la luz verde esmeralda sin forzar la vista.",
        carrierHz = 639.0,
        soundMode = SoundMode.BINAURAL,
        beatHz = 7.83,
        durationMinutes = 15,
        lightColorHex = "#43A047",
        lightColorName = "Luz verde esmeralda",
        lightColor = Color(0xFF43A047),
      ),
      TreatmentProtocol(
        id = "armonia_digestiva",
        number = 3,
        emoji = "💛",
        title = "Armonía Digestiva y Alivio Estomacal",
        category = ProtocolCategory.SALUD,
        summary = "Nudo en el estómago por estrés y pesadez digestiva (con o sin audífonos).",
        benefits = "Utiliza tono puro Solfeggio de 528 Hz sin modulación binaural para una experiencia suave y uniforme, ideal para soltar la tensión abdominal tras comidas o situaciones de estrés.",
        mantra = "Mi abdomen está cálido, liviano y en perfecta armonía.",
        consultantGuide = "No requiere audífonos obligatorios. Recuéstate o siéntate recto con una mano suave sobre el abdomen, respira inflando el vientre al inhalar y siente calidez con la luz amarillo dorado.",
        carrierHz = 528.0,
        soundMode = SoundMode.PURE_TONE,
        durationMinutes = 15,
        lightColorHex = "#FDD835",
        lightColorName = "Luz amarillo dorado",
        lightColor = Color(0xFFFDD835),
      ),
      TreatmentProtocol(
        id = "sueno_profundo",
        number = 4,
        emoji = "🌙",
        title = "Sueño Profundo e Insomnio",
        category = ProtocolCategory.MENTE,
        summary = "Sesión clásica de Tuta Killa (14→2 Hz, Delta progresivo, 30 min).",
        benefits = "Desciende gradualmente tu ritmo cerebral desde Beta (14 Hz) hasta Alfa, Theta y Delta profundo (2 Hz) sincronizado con una transición de luz cálida a oscuridad total.",
        mantra = "Suelto el día con gratitud; descanso profundo y amanezco renovado.",
        consultantGuide = "Apaga las luces del cuarto, usa audífonos y deja el celular boca arriba cerca de ti. Conecta directo con el protocolo clásico completo (incluye voz grabada de 7 días o música suave).",
        carrierHz = 200.0,
        soundMode = SoundMode.BINAURAL,
        beatHz = 2.0,
        durationMinutes = 30,
        lightColorHex = "#1A237E",
        lightColorName = "Azul noche a oscuridad",
        lightColor = Color(0xFF1A237E),
        isClassicSleepShortcut = true,
      ),
      TreatmentProtocol(
        id = "antiestres_samay",
        number = 5,
        emoji = "🌀",
        title = "Antiestrés y Serenidad Emocional (Samay)",
        category = ProtocolCategory.MENTE,
        summary = "Agobio, mente saturada y calma rápida con sonido envolvente 8D.",
        benefits = "La frecuencia de 528 Hz gira lentamente en 360° (órbita suave de 12 s) junto con luz ámbar/turquesa para despejar el exceso de pensamiento y devolver serenidad inmediata.",
        mantra = "Aquí y ahora estoy a salvo; mi mente se aquieta y fluye en paz.",
        consultantGuide = "Indispensable usar audífonos para percibir el movimiento circular 8D. Cierra los ojos y sigue con suavidad el viaje del sonido mientras sueltas la tensión de la mandíbula.",
        carrierHz = 528.0,
        soundMode = SoundMode.EIGHT_D,
        orbitSpeed = OrbitSpeed.SLOW,
        durationMinutes = 15,
        lightColorHex = "#40E0D0",
        lightColorName = "Luz ámbar/turquesa",
        lightColor = Color(0xFF40E0D0),
        secondaryLightColor = Color(0xFFF5C86B),
      ),
      TreatmentProtocol(
        id = "claridad_mental",
        number = 6,
        emoji = "🎯",
        title = "Claridad Mental y Concentración",
        category = ProtocolCategory.MENTE,
        summary = "Niebla mental, estudio y toma de decisiones.",
        benefits = "La portadora nítida de 741 Hz con pulso Alfa (10.0 Hz) favorece la vigilia serena, el enfoque sostenido y la lucidez sin somnolencia ni sobreestimulación.",
        mantra = "Mi mente está clara, enfocada y toma decisiones con serenidad.",
        consultantGuide = "Úsala con audífonos a volumen bajo-medio antes de estudiar, planificar o tomar decisiones importantes. Mantén una postura erguida frente a la luz azul cielo.",
        carrierHz = 741.0,
        soundMode = SoundMode.BINAURAL,
        beatHz = 10.0,
        durationMinutes = 10,
        lightColorHex = "#1E88E5",
        lightColorName = "Luz azul cielo",
        lightColor = Color(0xFF1E88E5),
      ),
      TreatmentProtocol(
        id = "prosperidad_material",
        number = 7,
        emoji = "💰",
        title = "Prosperidad y Seguridad Material",
        category = ProtocolCategory.DINERO,
        summary = "Miedo a la escasez, bloqueos y determinación.",
        benefits = "La frecuencia fundamental de 396 Hz orientada a soltar temores se une al pulso Alfa (10.0 Hz) para estabilizar la confianza, la firmeza interior y la claridad en metas financieras.",
        mantra = "Merezco abundancia; actúo con firmeza, confianza y gratitud.",
        consultantGuide = "Con audífonos y luz rojo rubí en calma, dedica el inicio a definir una meta concreta y respirar con seguridad dejando atrás pensamientos de escasez o bloqueo.",
        carrierHz = 396.0,
        soundMode = SoundMode.BINAURAL,
        beatHz = 10.0,
        durationMinutes = 15,
        lightColorHex = "#E53935",
        lightColorName = "Luz rojo rubí",
        lightColor = Color(0xFFE53935),
      ),
      TreatmentProtocol(
        id = "amor_propio_perdon",
        number = 8,
        emoji = "❤️",
        title = "Amor Propio, Pareja y Perdón",
        category = ProtocolCategory.AMOR,
        summary = "Duelos afectivos, rencor y apertura del corazón.",
        benefits = "639 Hz acompaña la armonía en los vínculos mientras la onda Theta (6.0 Hz) facilita soltar cargas emocionales profundas bajo una luz rosa/esmeralda suave.",
        mantra = "Me amo, perdono con el corazón abierto y cultivo vínculos sanos.",
        consultantGuide = "Usa audífonos en un espacio íntimo y sin interrupciones. Apoya la mano en el centro del pecho y repite mentalmente palabras de gratitud, compasión o perdón.",
        carrierHz = 639.0,
        soundMode = SoundMode.BINAURAL,
        beatHz = 6.0,
        durationMinutes = 15,
        lightColorHex = "#EC4899",
        lightColorName = "Luz rosa/esmeralda",
        lightColor = Color(0xFFEC4899),
        secondaryLightColor = Color(0xFF43A047),
      ),
      TreatmentProtocol(
        id = "liberacion_tristeza",
        number = 9,
        emoji = "🧡",
        title = "Liberación de Tristeza y Desánimo",
        category = ProtocolCategory.AMOR,
        summary = "Apatía, desgano y elevación suave del ánimo.",
        benefits = "417 Hz combinada con una órbita 8D activa de 5 segundos estimula suavemente la atención sensorial y ayuda a movilizar emociones estancadas bajo luz naranja vital.",
        mantra = "Dejo ir la pesadez; la luz, el ánimo y la esperanza renacen en mí.",
        consultantGuide = "Utiliza audífonos para sentir la rotación envolvente 360°. Empieza con respiración energizante suave (inhala profundo, exhala liberando) y permite que el ánimo se eleve gradualmente.",
        carrierHz = 417.0,
        soundMode = SoundMode.EIGHT_D,
        orbitSpeed = OrbitSpeed.ACTIVE,
        durationMinutes = 15,
        lightColorHex = "#FB8C00",
        lightColorName = "Luz naranja vital",
        lightColor = Color(0xFFFB8C00),
      ),
      TreatmentProtocol(
        id = "vitalidad_total",
        number = 10,
        emoji = "🌟",
        title = "Vitalidad Total y Renovación Energética",
        category = ProtocolCategory.SALUD,
        summary = "Agotamiento extremo y recarga vital.",
        benefits = "La frecuencia cálida de 285 Hz junto al pulso Schumann (7.83 Hz) promueve la sensación de recuperación integral y renovación serena bajo una luz oro solar.",
        mantra = "Cada célula de mi ser se recarga de energía, fuerza y bienestar.",
        consultantGuide = "Ideal a media mañana o tarde con audífonos a volumen moderado. Durante 10 minutos, prioriza descanso sin pantallas adicionales y respira hondo sintiendo recarga.",
        carrierHz = 285.0,
        soundMode = SoundMode.BINAURAL,
        beatHz = 7.83,
        durationMinutes = 10,
        lightColorHex = "#F5D36F",
        lightColorName = "Luz oro solar",
        lightColor = Color(0xFFF5D36F),
      ),
    )
}
