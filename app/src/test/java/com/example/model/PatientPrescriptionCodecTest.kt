package com.example.model

import com.example.licensing.LicenseCrypto
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.Inflater
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PatientPrescriptionCodecTest {

  private fun independentIntiUsuarioHmacHex(message: String): String {
    val key = "OmarIntiChakras#2026!SolSolfeggio\$EC593"
    val mac = Mac.getInstance("HmacSHA256")
    mac.init(SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA256"))
    return mac.doFinal(message.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
  }

  private fun independentInflate(compressed: ByteArray): String {
    val inflater = Inflater(false)
    inflater.setInput(compressed)
    val out = ByteArrayOutputStream()
    val buf = ByteArray(256)
    while (!inflater.finished()) {
      val count = inflater.inflate(buf)
      if (count == 0) {
        if (inflater.needsInput() || inflater.needsDictionary()) break
      } else {
        out.write(buf, 0, count)
      }
    }
    inflater.end()
    return String(out.toByteArray(), Charsets.UTF_8)
  }

  @Test
  fun icrx1TokenMatchesIntiUsuarioKeyCompressionJsonAndOrdinals() {
    val rx =
      PatientPrescription(
        rxId = "RX123456",
        patientName = "Ana Pérez",
        therapistName = "Centro Tuta Killa Chakras",
        therapistWhatsapp = "+593 99-292-8543",
        title = "Armonización Chakra Corazón",
        programType = RecommendedProgramType.CHAKRA,
        frequencyId = "chakra_639",
        customCarrierHz = 0.0,
        vitalJourneyMode = VitalJourneyMode.FULL_SOLFEGGIO_9,
        tutaKillaSession = SessionType.ESTRES,
        audioStyle = ChakraAudioStyle.SOLFEGGIO_8D,
        binauralPreset = BinauralWavePreset.ALPHA,
        spatial8DSpeed = Spatial8DSpeed.DYNAMIC,
        durationMinutes = 20,
        voiceRepeatSeconds = 45,
        mantraTitle = "YAM",
        mantraText = "Abro mi corazón con gratitud",
        guidanceNote = "Usar audífonos en calma",
        totalDoses = 7,
        validDays = 14,
        issuedAtMs = 1_760_000_000_000L,
      )

    val token = PatientPrescriptionCodec.encode(rx)
    assertTrue(token.startsWith("ICRX1:"))
    val body = token.removePrefix("ICRX1:")
    val dotIdx = body.lastIndexOf('.')
    assertTrue(dotIdx > 0)

    val payloadB64 = body.substring(0, dotIdx)
    val sig = body.substring(dotIdx + 1)

    // Base64 URL-safe without padding
    assertFalse(payloadB64.contains('='))
    assertTrue(payloadB64.all { it in "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_" })

    // Exact 12-char uppercase HMAC using Inti Usuario secret key
    val expectedSig = independentIntiUsuarioHmacHex("ICRX1|$payloadB64").take(12).uppercase()
    assertEquals(expectedSig, sig)

    // Must remain strictly distinct from TKP1 license HMAC helper
    val tkpSig = LicenseCrypto.hmacHex("ICRX1|$payloadB64").take(12).uppercase()
    assertNotEquals(tkpSig, sig)

    // Independent zlib inflate + exact base 20 JSON keys when optional extras are omitted
    val compressed = Base64.getUrlDecoder().decode(payloadB64)
    val json = JSONObject(independentInflate(compressed))
    val expectedKeys =
      setOf(
        "id", "pn", "tn", "tw", "ti", "pt", "fid", "vj", "tk", "as",
        "bp", "sp", "du", "vr", "mt", "mx", "gn", "ds", "vd", "ts",
      )
    val actualKeys = json.keys().asSequence().toSet()
    assertEquals(expectedKeys, actualKeys)
    assertFalse(json.has("chz"))

    // Verify exact values and sanitizations
    assertEquals("RX123456", json.getString("id"))
    assertEquals("593992928543", json.getString("tw"))
    assertEquals(0, json.getInt("pt")) // CHAKRA
    assertEquals("chakra_639", json.getString("fid"))
    assertEquals(1, json.getInt("vj")) // FULL_SOLFEGGIO_9
    assertEquals(1, json.getInt("tk")) // ESTRES
    assertEquals(2, json.getInt("as")) // SOLFEGGIO_8D
    assertEquals(3, json.getInt("bp")) // ALPHA
    assertEquals(2, json.getInt("sp")) // DYNAMIC
    assertEquals(20, json.getInt("du"))
    assertEquals(45, json.getInt("vr"))
    assertEquals(7, json.getInt("ds"))
    assertEquals(14, json.getInt("vd"))
    assertEquals(1_760_000_000_000L, json.getLong("ts"))

    // Round-trip decode embedded in text
    val whatsappText = "Hola Ana, aquí tu plan:\n$token\nGracias."
    val decoded = PatientPrescriptionCodec.decode(whatsappText)
    assertTrue(decoded is PatientPrescriptionCodec.DecodeOutcome.Valid)
    val decodedRx = (decoded as PatientPrescriptionCodec.DecodeOutcome.Valid).prescription
    assertEquals(RecommendedProgramType.CHAKRA, decodedRx.programType)
    assertEquals("chakra_639", decodedRx.frequencyId)

    // Tampered signature must be rejected
    val tampered = token.dropLast(1) + if (token.last() == 'A') 'B' else 'A'
    assertTrue(PatientPrescriptionCodec.decode(tampered) is PatientPrescriptionCodec.DecodeOutcome.TamperedOrWrongKey)
  }

  @Test
  fun icrx1SerializesCustomFrequencyBeatLightAndMultiPhaseSteps() {
    val customRx =
      PatientPrescription(
        rxId = "RX777777",
        patientName = "Luis",
        therapistName = "Centro Sol",
        therapistWhatsapp = "593991112222",
        title = "Frecuencia 432 Hz + Gamma",
        programType = RecommendedProgramType.CHAKRA,
        customCarrierHz = 432.0,
        customBeatHz = 40.0,
        audioStyle = ChakraAudioStyle.SOLFEGGIO_BINAURAL,
        durationMinutes = 25,
        lightColorHex = "#40E0D0",
        emoji = "🎛️",
        multiPhaseSteps =
          listOf(
            RxPhaseStep(
              phaseTitle = "Calma Inicial",
              carrierHz = 174.0,
              audioStyle = ChakraAudioStyle.PURE_SOLFEGGIO,
              durationMinutes = 5,
              lightColorHex = "#D96B27",
              purpose = "Soltar tensión",
            ),
            RxPhaseStep(
              phaseTitle = "Enfoque 432 Hz",
              carrierHz = 432.0,
              audioStyle = ChakraAudioStyle.SOLFEGGIO_BINAURAL,
              beatHz = 40.0,
              durationMinutes = 10,
              lightColorHex = "#40E0D0",
              purpose = "Claridad mental",
            ),
          ),
      )

    val token = PatientPrescriptionCodec.encode(customRx)
    val decoded = PatientPrescriptionCodec.decode(token)
    assertTrue(decoded is PatientPrescriptionCodec.DecodeOutcome.Valid)
    val rxOut = (decoded as PatientPrescriptionCodec.DecodeOutcome.Valid).prescription
    assertEquals(432.0, rxOut.customCarrierHz, 0.01)
    assertEquals(40.0, rxOut.customBeatHz, 0.01)
    assertEquals("#40E0D0", rxOut.lightColorHex)
    assertEquals("🎛️", rxOut.emoji)
    assertEquals(2, rxOut.multiPhaseSteps.size)
    assertEquals(174.0, rxOut.multiPhaseSteps[0].carrierHz, 0.01)
    assertEquals(432.0, rxOut.multiPhaseSteps[1].carrierHz, 0.01)
    assertEquals(15, rxOut.effectiveDurationMinutes)
  }

  @Test
  fun enumOrdinalsMatchIntiUsuarioSpecification() {
    assertEquals(0, RecommendedProgramType.CHAKRA.ordinal)
    assertEquals(1, RecommendedProgramType.VITAL_HARMONY.ordinal)
    assertEquals(2, RecommendedProgramType.TUTA_KILLA.ordinal)

    assertEquals(0, VitalJourneyMode.SEVEN_CHAKRAS_ASC.ordinal)
    assertEquals(1, VitalJourneyMode.FULL_SOLFEGGIO_9.ordinal)
    assertEquals(2, VitalJourneyMode.SEVEN_CHAKRAS_DESC.ordinal)

    assertEquals(0, SessionType.SUENIO.ordinal)
    assertEquals(1, SessionType.ESTRES.ordinal)
    assertEquals(2, SessionType.BIENESTAR.ordinal)

    assertEquals(0, ChakraAudioStyle.PURE_SOLFEGGIO.ordinal)
    assertEquals(1, ChakraAudioStyle.SOLFEGGIO_BINAURAL.ordinal)
    assertEquals(2, ChakraAudioStyle.SOLFEGGIO_8D.ordinal)

    assertEquals(0, BinauralWavePreset.DELTA.ordinal)
    assertEquals(1, BinauralWavePreset.THETA.ordinal)
    assertEquals(2, BinauralWavePreset.SCHUMANN.ordinal)
    assertEquals(3, BinauralWavePreset.ALPHA.ordinal)

    assertEquals(0, Spatial8DSpeed.SLOW.ordinal)
    assertEquals(1, Spatial8DSpeed.MEDIUM.ordinal)
    assertEquals(2, Spatial8DSpeed.DYNAMIC.ordinal)
  }
}
