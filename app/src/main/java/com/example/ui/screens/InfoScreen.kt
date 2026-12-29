package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TutaKillaCompactHeader
import com.example.ui.theme.AmberPhraseBorder
import com.example.ui.theme.DeepNightCard
import com.example.ui.theme.MoonAmber
import com.example.ui.theme.MoonGold
import com.example.ui.theme.MoonGoldWarm
import com.example.ui.theme.NightIndigoBg
import com.example.ui.theme.WarningYellowBg
import com.example.ui.theme.WarningYellowBorder

@Composable
fun InfoScreen(onBackToPortada: () -> Unit) {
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
          .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      TutaKillaCompactHeader()

      Surface(
        modifier =
          Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onBackToPortada)
            .testTag("btn_info_volver"),
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MoonGoldWarm.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "← REGRESAR A LA PANTALLA PRINCIPAL",
            color = MoonGoldWarm,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "VOLVER A LA PORTADA • LUNA + TÍTULO",
            color = MoonGoldWarm.copy(alpha = 0.7f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            textAlign = TextAlign.Center,
          )
        }
      }

      InfoCard(title = "✅ Cómo utilizarlo (Paso a paso)") {
        InfoParagraph(
          "1. En la portada elige tu sesión: Sueño Profundo, Antiestrés o Bienestar (opcional: graba tus frases en Grabar mi voz o añade tu música).\n2. Ponte audífonos (indispensables para el efecto binaural).\n3. Apaga la luz del cuarto y coloca el teléfono boca arriba cerca de ti, con la pantalla hacia ti.\n4. Cierra los ojos o déjalos entreabiertos y respira lento.\n5. No mires el celular; déjalo trabajar solo hasta terminar."
        )
        InfoMini(
          "Úsalo 1 vez al día, de preferencia en la noche. Desde los primeros días ya se siente la calma y con 7 días seguidos se nota mucho más."
        )
      }

      InfoCard(title = "🎙️ Cómo grabar tu propia voz (y música)") {
        InfoParagraph(
          "1. En la portada entra al tratamiento que desees (Sueño Profundo, Antiestrés o Bienestar) y toca el botón 🎙️ Grabar arriba a la derecha.\n2. Elige el día de la semana que quieres grabar (el día de hoy aparece resaltado).\n3. Verás la frase sugerida en pantalla: presiona grabar, léela despacio con voz calma y detén al terminar (o sube un audio que ya tengas).\n4. En esa misma pantalla también puedes cargar tu música suave favorita.\n5. Al iniciar tu sesión, elige 🔊 Ejecutar con voz (tu grabación sonará cada 45 segundos sobre el tono binaural), 🎵 Ejecutar con música o ✨ solo pantalla."
        )
        InfoMini(
          "Tu voz grabada está disponible en los 7 días de prueba y en el Plan PRO. En el Plan Básico puedes usar música suave o solo pantalla."
        )
      }

      // Elegant distinct card: Asistente Terapéutico IA
      LuxuryGuideCard(
        badgeText = "100% OFFLINE • IA EN TU CELULAR",
        badgeBg = Color(0xFF7C3AED).copy(alpha = 0.42f),
        badgeTextColor = Color(0xFFEDE9FE),
        title = "🤖 Asistente Terapéutico IA",
        titleColor = MoonGold,
        subtitle =
          "Tu guía naturópata personal en frecuencias Solfeggio, ondas cerebrales y tonos de sanación. Funciona sin internet directamente dentro de tu teléfono.",
        subtitleColor = Color(0xFFE9E2FF),
        borderColor = Color(0xFFA78BFA),
        gradientColors = listOf(Color(0xFF1F123B), Color(0xFF34205E), Color(0xFF231542)),
        testTag = "guide_card_ai_assistant",
      ) {
        DarkStepItem(
          number = "1",
          title = "Describe cómo te sientes",
          body =
            "Escribe en el chat tus dolencias, emociones o bloqueos (ej. insomnio, ansiedad, dolor muscular, estómago cerrado, tristeza o enfoque) o toca una sugerencia rápida.",
          accentColor = Color(0xFFC4B5FD),
        )
        DarkStepItem(
          number = "2",
          title = "Recibe tu tratamiento + mantra único",
          body =
            "El asistente analiza tus palabras y selecciona el protocolo ideal (frecuencia Hz, modo de sonido y color de luz) junto con un mantra personalizado.",
          accentColor = Color(0xFFC4B5FD),
        )
        DarkStepItem(
          number = "3",
          title = "Carga, graba tu voz o guarda para repetir",
          body =
            "Toca «Cargar Tratamiento y Grabar Mantra» para ajustar tiempo, grabar tu voz y probar el sonido. Si deseas repetirlo otro día, toca «⭐ Guardar» en el chat o antes de iniciar.",
          accentColor = Color(0xFFC4B5FD),
        )
        Text(
          text = "Privacidad total: todas las consultas y mantras se procesan en tu dispositivo sin enviar tus datos a internet.",
          fontSize = 11.5.sp,
          lineHeight = 16.sp,
          color = Color(0xFFDDD6FE).copy(alpha = 0.85f),
          fontStyle = FontStyle.Italic,
        )
      }

      // Distinct oceanic teal card: Frecuencia Personalizada
      LuxuryGuideCard(
        badgeText = "80–1200 Hz • 3 MODOS DE SONIDO",
        badgeBg = Color(0xFF0D9488).copy(alpha = 0.42f),
        badgeTextColor = Color(0xFFCCFBF1),
        title = "🎛️ Frecuencia Personalizada",
        titleColor = Color(0xFF6EE7E7),
        subtitle =
          "Diseña tu propia sesión eligiendo frecuencia exacta, accesos rápidos Solfeggio, ondas especiales, tipo de sonido, duración, luz en pantalla y tu voz grabada.",
        subtitleColor = Color(0xFFE0F7F6),
        borderColor = Color(0xFF40E0D0),
        gradientColors = listOf(Color(0xFF0B2530), Color(0xFF134150), Color(0xFF0D2E3A)),
        testTag = "guide_card_custom_frequency",
      ) {
        DarkStepItem(
          number = "1",
          title = "Elige tu frecuencia o acceso rápido",
          body =
            "Escribe o desliza entre 80 y 1200 Hz, o pulsa una frecuencia Solfeggio (174 a 963 Hz) o 432 Hz. Si seleccionas Schumann (7.83 Hz) o Gamma (40 Hz), la app activa solo el modo Binaural automáticamente.",
          accentColor = Color(0xFF5EEAD4),
        )
        DarkStepItem(
          number = "2",
          title = "Escoge el modo de sonido y la luz",
          body =
            "• Tono Puro: igual en ambos oídos (con o sin audífonos).\n• Binaural: pulso cerebral entre oído izq. y der. (usa audífonos).\n• 8D 360°: sonido envolvente en órbita lenta, armónica o activa (usa audífonos).\nLuego ajusta minutos y color de luz (incluye modo suave/oscuro).",
          accentColor = Color(0xFF5EEAD4),
        )
        DarkStepItem(
          number = "3",
          title = "Graba tu voz, prueba y guarda",
          body =
            "Activa «Acompañar con mi voz» si quieres incluir tu mantra grabado. Usa «Probar sonido 4 seg» antes de iniciar, o toca «⭐ Guardar» para repetir esa combinación con 1 toque.",
          accentColor = Color(0xFF5EEAD4),
        )
      }

      // Gold-accented guide: Cómo guardar y repetir tratamientos
      LuxuryGuideCard(
        badgeText = "MIS TRATAMIENTOS GUARDADOS",
        badgeBg = MoonAmber.copy(alpha = 0.25f),
        badgeTextColor = MoonGold,
        title = "⭐ Cómo guardar y repetir tus tratamientos",
        titleColor = MoonGold,
        subtitle =
          "Tanto los tratamientos creados por el Asistente Terapéutico IA como tus Frecuencias Personalizadas se guardan en tu teléfono para repetirlos cuando quieras.",
        subtitleColor = Color(0xFFF6EFDC),
        borderColor = MoonAmber.copy(alpha = 0.78f),
        gradientColors = listOf(DeepNightCard, Color(0xFF231F3A), DeepNightCard),
        testTag = "guide_card_save_treatments",
      ) {
        DarkStepItem(
          number = "IA",
          title = "Guardar un tratamiento creado por IA",
          body =
            "En el chat del Asistente Terapéutico IA pulsa «⭐ Guardar» dentro de la tarjeta del tratamiento recomendado (o antes de iniciarlo). Escribe un nombre fácil de recordar y se guardará con su frecuencia, luz y mantra único.",
          accentColor = MoonGold,
        )
        DarkStepItem(
          number = "Hz",
          title = "Guardar una Frecuencia Personalizada",
          body =
            "Configura tus Hz, modo de sonido, pulso, duración y color de luz. Pulsa el botón «⭐ Guardar» junto a «Probar sonido 4 seg» y asígnale un nombre.",
          accentColor = MoonGold,
        )
        DarkStepItem(
          number = "↺",
          title = "Dónde encontrarlos para repetir",
          body =
            "Abre «⭐ Guardados» arriba dentro del Asistente IA, entra a la pestaña «⭐ Guardados» en 10 Tratamientos Rápidos, o baja a la lista de Favoritos en Frecuencia Personalizada. Puedes repetirlos con 1 toque o eliminarlos cuando gustes.",
          accentColor = MoonGold,
        )
      }

      InfoCard(title = "🧠 Tu cerebro funciona por ondas") {
        InfoParagraph(
          "Tu cerebro no está siempre igual. Cambia de ritmo según lo que haces: cuando estás alerta, cuando te relajas, cuando meditas y cuando duermes profundo."
        )
        InfoParagraph(
          "Esos ritmos se miden en Hz (veces por segundo). TUTA KILLA CHAKRAS te guía suavemente de un ritmo a otro, como bajar las escaleras del día hacia el sueño."
        )
        InfoMini(
          "Esto se llama arrastre cerebral o entrainment: si le das al cerebro un ritmo constante y suave, tiende a seguirlo. Es el mismo principio por el que te da sueño con el sonido de la lluvia."
        )
      }

      InfoCard(title = "🌊 Los 4 estados de tu cerebro") {
        ColorDotRow(
          dotColor = Color(0xFFFFF8D6),
          title = "⚡ BETA 12 - 14 Hz - Alerta",
          description =
            "Atención, concentración, pensamiento. Es el estado en el que empiezas la sesión.",
        )
        HorizontalDivider(color = Color(0xFFEEEEEE))
        ColorDotRow(
          dotColor = Color(0xFF40E0D0),
          title = "☁️ ALFA 8 - 12 Hz - Relajación despierta",
          description =
            "Calma mental, sin tensión. El puente entre estar despierto y dormirse. Aquí baja el estrés.",
        )
        HorizontalDivider(color = Color(0xFFEEEEEE))
        ColorDotRow(
          dotColor = Color(0xFF3F51B5),
          title = "💜 THETA 4 - 8 Hz - Meditación profunda",
          description = "Ensoñación, intuición, creatividad. El cerebro ya suelta el día.",
        )
        HorizontalDivider(color = Color(0xFFEEEEEE))
        ColorDotRow(
          dotColor = Color(0xFF050828),
          title = "🌙 DELTA 0.5 - 4 Hz - Sueño profundo",
          description = "Recuperación, sanación, descanso real. Aquí el cuerpo se repara.",
        )
        Spacer(modifier = Modifier.height(6.dp))
        InfoMini("Regla fácil: frecuencia alta = más alerta, frecuencia baja = más descanso.")
      }

      InfoCard(title = "⏱️ ¿Por qué estos tiempos?") {
        InfoParagraph(
          "🌙 Sueño 30 min: Tu cerebro empieza a seguir el ritmo a los 6-10 min. Con 30 min tienes tiempo de bajar Beta → Alfa → Theta → Delta y quedarte en Delta. Con 20 min te corta justo cuando por fin entras en sueño profundo."
        )
        InfoParagraph(
          "💙 Antiestrés 15 min: 10 min apenas te calma, 15 min te deja en la meseta de Alfa/Theta donde baja la tensión, sin dejarte dormido."
        )
        InfoParagraph(
          "🌿 Bienestar 10 min: Calma sin somnolencia, para concentrarte. Más tiempo te daría sueño y ya no es bienestar."
        )
      }

      InfoCard(title = "🎧 ¿Cómo lo hace el sonido?") {
        StepBox(
          title = "1. Sonido binaural",
          body =
            "Tu oído izquierdo escucha 200 Hz y el derecho 214 Hz. Tu cerebro escucha la diferencia: 14 Hz. Esa diferencia es la que te guía.",
        )
        StepBox(
          title = "2. La frecuencia baja poco a poco",
          body =
            "No es un salto. En Sueño Profundo baja de 14 Hz a 2 Hz en 30 minutos, para que tu cerebro la siga sin darse cuenta.",
        )
        StepBox(
          title = "3. Necesitas audífonos",
          body =
            "Sin audífonos no funciona el efecto binaural. Con audífonos, en 5 minutos ya se siente la calma.",
        )
      }

      InfoCard(title = "💡 ¿Por qué cambia el color y parpadea la luz?") {
        InfoParagraph("La luz no es decoración. Es la segunda señal para tu cerebro.")
        ColorDotRow(
          dotColor = Color(0xFFFFD164),
          title = "Colores cálidos = alerta",
          description = "Amarillo / naranja en BETA te mantienen despierto al inicio.",
        )
        HorizontalDivider(color = Color(0xFFEEEEEE))
        ColorDotRow(
          dotColor = Color(0xFF40E0D0),
          title = "Colores fríos = calma",
          description = "Turquesa / verde en ALFA equilibran el sistema nervioso.",
        )
        HorizontalDivider(color = Color(0xFFEEEEEE))
        ColorDotRow(
          dotColor = Color(0xFF1A237E),
          title = "Colores oscuros = sueño",
          description =
            "Índigo / azul oscuro en THETA y DELTA bajan el ritmo cardíaco y favorecen la melatonina.",
        )
        Spacer(modifier = Modifier.height(6.dp))
        InfoParagraph(
          "El parpadeo (flicker) va a la misma frecuencia que el sonido. Si estás en 10 Hz, la luz parpadea 10 veces por segundo. Oído + vista reciben el mismo mensaje, por eso el efecto es más fuerte que solo escuchar."
        )
        InfoMini("Principio: colores cálidos → mayor alerta. Colores fríos → mayor relajación.")
      }

      InfoCard(title = "🎙️ ¿Por qué MI VOZ funciona más?") {
        InfoParagraph(
          "Tu cerebro reconoce tu voz como tuya y confía más en ella. Por eso una frase dicha por ti te calma más que la misma frase dicha por otra persona."
        )
        InfoParagraph(
          "Son 7 frases, una por día. Cada día cambias de frase para que tu cerebro no se aburra y vuelva a escucharla. A los 7 días completas tu ritual."
        )
        InfoMini("Lunes Soltar • Martes Descanso • Miércoles Cuerpo • Jueves Mente • Viernes Gratitud • Sábado Profundo • Domingo Nuevo")
      }

      InfoCard(title = "🌿 ¿Qué hace por tu bienestar?") {
        InfoParagraph(
          "🌙 TUTA KILLA - Sueño Profundo 30 min: Te baja de BETA a DELTA para que te duermas más rápido y descanses de verdad."
        )
        InfoParagraph(
          "💙 SAMAY - Antiestrés 15 min: Te baja de BETA a THETA y te sube a ALFA turquesa. Suelta la tensión y te deja tranquilo, sin dejarte dormido. Ideal después del trabajo."
        )
        InfoParagraph(
          "🌿 ALLI KAWSAY - Bienestar 10 min: Te mantiene en ALFA suave, calma sin somnolencia, para concentrarte tranquilo."
        )
        InfoParagraph(
          "En resumen: menos vueltas en la cama, menos mente acelerada, más calma, mejor sueño y mejor descanso."
        )
      }


      InfoCard(title = "💬 Lo que dicen quienes ya lo usan") {
        TestimonialBox(
          quote =
            "\"Antes me demoraba casi una hora en dormirme dando vueltas. Con TUTA KILLA me quedo dormida antes de que termine la sesión. Ahora es mi ritual de cada noche.\"",
          author = "María C. - Quito",
          session = "🌙 TUTA KILLA - Sueño Profundo",
        )
        TestimonialBox(
          quote =
            "\"Llego del trabajo con la cabeza a mil. Pongo SAMAY 15 minutos con audífonos y siento como se me baja la tensión del cuello. Me deja tranquilo, sin darme sueño.\"",
          author = "Carlos V. - Guayaquil",
          session = "💙 SAMAY - Antiestrés",
        )
        TestimonialBox(
          quote =
            "\"Yo no creía en estas cosas, pero ALLI KAWSAY me ayuda a concentrarme sin sentirme acelerada. Lo uso en la mañana antes de estudiar y me rinde mucho más.\"",
          author = "Daniela P. - Cuenca",
          session = "🌿 ALLI KAWSAY - Bienestar",
        )
        InfoMini("⭐ 4.9 / 5 - Basado en las primeras personas que probaron TUTA KILLA CHAKRAS.")
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = WarningYellowBg,
        border = BorderStroke(1.dp, WarningYellowBorder),
      ) {
        Text(
          text =
            "⚠️ Importante: Es una herramienta de bienestar y relajación, no es tratamiento médico. Si tienes epilepsia fotosensible, migraña con aura, o usas marcapasos, no uses la luz parpadeante. Si te marea, detén la sesión.",
          color = Color(0xFF333333),
          fontSize = 13.sp,
          lineHeight = 19.sp,
          modifier = Modifier.padding(14.dp),
        )
      }

      Text(
        text = "TUTA KILLA CHAKRAS • Noche de Luna • Luz + Audio sincronizados",
        fontSize = 12.5.sp,
        color = Color(0xFF888888),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      )
    }
  }
}

@Composable
private fun InfoCard(title: String, content: @Composable () -> Unit) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = Color.White,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF111111),
      )
      content()
    }
  }
}

@Composable
private fun InfoParagraph(text: String) {
  Text(
    text = text,
    fontSize = 14.5.sp,
    lineHeight = 22.sp,
    color = Color(0xFF333333),
  )
}

@Composable
private fun InfoMini(text: String) {
  Text(
    text = text,
    fontSize = 12.5.sp,
    lineHeight = 19.sp,
    color = Color(0xFF666666),
  )
}

@Composable
private fun ColorDotRow(dotColor: Color, title: String, description: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Surface(
      modifier = Modifier.size(36.dp),
      shape = CircleShape,
      color = dotColor,
      border = BorderStroke(1.dp, Color(0xFFDDDDDD)),
    ) {}
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF111111),
      )
      Text(
        text = description,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = Color(0xFF555555),
      )
    }
  }
}

@Composable
private fun StepBox(title: String, body: String) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFFF2F2F7),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF111111),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = body,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        color = Color(0xFF444444),
      )
    }
  }
}

@Composable
private fun TestimonialBox(quote: String, author: String, session: String) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFFF8F8FF),
  ) {
    Row(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier
            .width(4.dp)
            .height(120.dp)
            .background(AmberPhraseBorder)
      )
      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = "★★★★★",
          color = AmberPhraseBorder,
          fontSize = 14.sp,
          letterSpacing = 2.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = quote,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          fontStyle = FontStyle.Italic,
          color = Color(0xFF333333),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = author,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color.Black,
        )
        Text(
          text = session,
          fontSize = 12.5.sp,
          color = Color(0xFF777777),
        )
      }
    }
  }
}

@Composable
private fun LuxuryGuideCard(
  badgeText: String,
  badgeBg: Color,
  badgeTextColor: Color,
  title: String,
  titleColor: Color,
  subtitle: String,
  subtitleColor: Color,
  borderColor: Color,
  gradientColors: List<Color>,
  testTag: String,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    shape = RoundedCornerShape(22.dp),
    color = Color.Transparent,
    border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.85f)),
    shadowElevation = 6.dp,
  ) {
    Column(
      modifier =
        Modifier
          .background(Brush.linearGradient(gradientColors))
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = badgeBg,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.55f)),
      ) {
        Text(
          text = badgeText,
          color = badgeTextColor,
          fontSize = 10.sp,
          fontWeight = FontWeight.Black,
          letterSpacing = 0.8.sp,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Text(
        text = title,
        fontSize = 18.5.sp,
        fontWeight = FontWeight.Black,
        color = titleColor,
      )
      Text(
        text = subtitle,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        color = subtitleColor,
      )
      content()
    }
  }
}

@Composable
private fun DarkStepItem(
  number: String,
  title: String,
  body: String,
  accentColor: Color,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = Color.White.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.padding(11.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Surface(
        modifier = Modifier.size(26.dp),
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = number,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Black,
            color = accentColor,
          )
        }
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = title,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        Text(
          text = body,
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = Color.White.copy(alpha = 0.86f),
        )
      }
    }
  }
}
