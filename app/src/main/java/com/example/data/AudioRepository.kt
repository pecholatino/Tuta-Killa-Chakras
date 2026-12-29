package com.example.data

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import com.example.audio.AudioDspProcessor
import com.example.model.MantraCategory
import com.example.model.MantraItem
import com.example.model.SessionType
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class AudioRepository(private val context: Context) {

  private val baseDir: File by lazy {
    File(context.filesDir, "tuta_killa_pro_audio").apply { mkdirs() }
  }

  private fun voiceWavFile(session: SessionType, dayIndex: Int): File =
    File(baseDir, "voz_${session.key}_$dayIndex.wav")

  private fun legacyVoiceM4aFile(session: SessionType, dayIndex: Int): File =
    File(baseDir, "voz_${session.key}_$dayIndex.m4a")

  fun voiceFile(session: SessionType, dayIndex: Int): File {
    val wav = voiceWavFile(session, dayIndex)
    if (wav.exists() && wav.length() > 0L) return wav
    val legacy = legacyVoiceM4aFile(session, dayIndex)
    if (legacy.exists() && legacy.length() > 0L) return legacy
    return wav
  }

  fun tempVoiceFile(): File = File(baseDir, "temp_recording.wav")

  fun musicFile(session: SessionType, dayIndex: Int): File =
    File(baseDir, "musica_${session.key}_$dayIndex.audio")

  fun hasVoice(session: SessionType, dayIndex: Int): Boolean {
    val file = voiceFile(session, dayIndex)
    return file.exists() && file.length() > 0L
  }

  fun hasMusic(session: SessionType, dayIndex: Int): Boolean {
    val file = musicFile(session, dayIndex)
    return file.exists() && file.length() > 0L
  }

  fun getVoiceStatusForWeek(session: SessionType): List<Boolean> =
    (0..6).map { hasVoice(session, it) }

  fun getMusicStatusForWeek(session: SessionType): List<Boolean> =
    (0..6).map { hasMusic(session, it) }

  fun availableMusicFile(session: SessionType, preferredDay: Int): File? {
    val todayFile = musicFile(session, preferredDay)
    if (todayFile.exists() && todayFile.length() > 0L) return todayFile
    for (i in 0..6) {
      val candidate = musicFile(session, i)
      if (candidate.exists() && candidate.length() > 0L) return candidate
    }
    return null
  }

  fun commitTempRecording(session: SessionType, dayIndex: Int): Result<File> = runCatching {
    val temp = tempVoiceFile()
    require(temp.exists() && temp.length() > 44L) {
      "No se capturó audio suficiente. Intenta hablar un poco más cerca del micrófono."
    }
    val dest = voiceWavFile(session, dayIndex)
    if (dest.exists()) dest.delete()
    legacyVoiceM4aFile(session, dayIndex).let { if (it.exists()) it.delete() }
    if (!temp.renameTo(dest)) {
      temp.copyTo(dest, overwrite = true)
      temp.delete()
    }
    dest
  }

  fun discardTempRecording() {
    runCatching {
      val temp = tempVoiceFile()
      if (temp.exists()) temp.delete()
    }
  }

  suspend fun importAudioFromUri(
    session: SessionType,
    dayIndex: Int,
    isVoice: Boolean,
    uri: Uri,
  ): Result<File> =
    withContext(Dispatchers.IO) {
      runCatching {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val isWav = mime.contains("wav", ignoreCase = true) || uri.toString().endsWith(".wav", ignoreCase = true)
        val dest =
          when {
            isVoice && isWav -> voiceWavFile(session, dayIndex)
            isVoice -> legacyVoiceM4aFile(session, dayIndex)
            else -> musicFile(session, dayIndex)
          }
        val temp = File(baseDir, "import_temp_${System.currentTimeMillis()}")
        context.contentResolver.openInputStream(uri)?.use { input ->
          FileOutputStream(temp).use { output ->
            input.copyTo(output)
          }
        } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
        if (temp.length() <= 0L) {
          temp.delete()
          throw IllegalStateException("El archivo de audio está vacío.")
        }
        if (dest.exists()) dest.delete()
        if (isVoice) {
          val other = if (isWav) legacyVoiceM4aFile(session, dayIndex) else voiceWavFile(session, dayIndex)
          if (other.exists()) other.delete()
        }
        if (!temp.renameTo(dest)) {
          temp.copyTo(dest, overwrite = true)
          temp.delete()
        }
        dest
      }
    }

  private fun sanitizeProtocolId(protocolId: String): String =
    protocolId.lowercase().replace(Regex("[^a-z0-9_]+"), "_").ifBlank { "custom_frequency" }

  private fun protocolVoiceWavFile(protocolId: String): File =
    File(baseDir, "voz_protocol_${sanitizeProtocolId(protocolId)}.wav")

  private fun legacyProtocolVoiceM4aFile(protocolId: String): File =
    File(baseDir, "voz_protocol_${sanitizeProtocolId(protocolId)}.m4a")

  fun protocolVoiceFile(protocolId: String): File {
    val wav = protocolVoiceWavFile(protocolId)
    if (wav.exists() && wav.length() > 0L) return wav
    val legacy = legacyProtocolVoiceM4aFile(protocolId)
    if (legacy.exists() && legacy.length() > 0L) return legacy
    return wav
  }

  fun hasProtocolVoice(protocolId: String): Boolean {
    val file = protocolVoiceFile(protocolId)
    return file.exists() && file.length() > 0L
  }

  fun commitTempProtocolRecording(protocolId: String): Result<File> = runCatching {
    val temp = tempVoiceFile()
    require(temp.exists() && temp.length() > 44L) {
      "No se capturó audio suficiente. Intenta hablar un poco más cerca del micrófono."
    }
    val dest = protocolVoiceWavFile(protocolId)
    if (dest.exists()) dest.delete()
    legacyProtocolVoiceM4aFile(protocolId).let { if (it.exists()) it.delete() }
    if (!temp.renameTo(dest)) {
      temp.copyTo(dest, overwrite = true)
      temp.delete()
    }
    dest
  }

  suspend fun importProtocolVoiceFromUri(protocolId: String, uri: Uri): Result<File> =
    withContext(Dispatchers.IO) {
      runCatching {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val isWav = mime.contains("wav", ignoreCase = true) || uri.toString().endsWith(".wav", ignoreCase = true)
        val dest =
          if (isWav) protocolVoiceWavFile(protocolId) else legacyProtocolVoiceM4aFile(protocolId)
        val temp = File(baseDir, "import_proto_${System.currentTimeMillis()}")
        context.contentResolver.openInputStream(uri)?.use { input ->
          FileOutputStream(temp).use { output ->
            input.copyTo(output)
          }
        } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
        if (temp.length() <= 0L) {
          temp.delete()
          throw IllegalStateException("El archivo de audio está vacío.")
        }
        if (dest.exists()) dest.delete()
        val other =
          if (isWav) legacyProtocolVoiceM4aFile(protocolId) else protocolVoiceWavFile(protocolId)
        if (other.exists()) other.delete()
        if (!temp.renameTo(dest)) {
          temp.copyTo(dest, overwrite = true)
          temp.delete()
        }
        dest
      }
    }

  fun deleteProtocolVoice(protocolId: String) {
    runCatching {
      protocolVoiceWavFile(protocolId).let { if (it.exists()) it.delete() }
      legacyProtocolVoiceM4aFile(protocolId).let { if (it.exists()) it.delete() }
    }
  }

  fun deleteVoice(session: SessionType, dayIndex: Int) {
    runCatching {
      voiceWavFile(session, dayIndex).let { if (it.exists()) it.delete() }
      legacyVoiceM4aFile(session, dayIndex).let { if (it.exists()) it.delete() }
    }
  }

  fun deleteMusic(session: SessionType, dayIndex: Int) {
    runCatching {
      val file = musicFile(session, dayIndex)
      if (file.exists()) file.delete()
    }
  }

  fun optionalWelcomeFile(session: SessionType): File? {
    val candidates =
      listOf(
        File(baseDir, "bienvenida_${session.key}.wav"),
        File(baseDir, "bienvenida_${session.key}.m4a"),
        File(baseDir, "bienvenida.wav"),
        File(baseDir, "bienvenida.m4a"),
      )
    return candidates.firstOrNull { it.exists() && it.length() > 0L }
  }

  fun optionalClosingFile(session: SessionType): File? {
    val candidates =
      listOf(
        File(baseDir, "cierre_${session.key}.wav"),
        File(baseDir, "cierre_${session.key}.m4a"),
        File(baseDir, "cierre.wav"),
        File(baseDir, "cierre.m4a"),
      )
    return candidates.firstOrNull { it.exists() && it.length() > 0L }
  }

  // --- Inti Chakras Mantra Voice, Music & Custom Mantras (isolated directory) ---

  private val mantraDir: File by lazy {
    File(context.filesDir, "inti_chakras_mantras").apply { mkdirs() }
  }

  private val customMantrasFile: File by lazy {
    File(mantraDir, "custom_mantras.json")
  }

  private val treatmentAudioDir: File by lazy {
    File(context.filesDir, "inti_chakras_treatment_audio").apply { mkdirs() }
  }

  private fun safeMantraKey(id: String): String =
    id.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(48).ifBlank { "mantra" }

  private fun mantraVoiceWavFile(mantraId: String): File =
    File(mantraDir, "mvoz_${safeMantraKey(mantraId)}.wav")

  private fun legacyMantraVoiceM4aFile(mantraId: String): File =
    File(mantraDir, "mvoz_${safeMantraKey(mantraId)}.m4a")

  fun mantraVoiceFile(mantraId: String): File {
    val wav = mantraVoiceWavFile(mantraId)
    if (wav.exists() && wav.length() > 44L) return wav
    val legacy = legacyMantraVoiceM4aFile(mantraId)
    if (legacy.exists() && legacy.length() > 0L) return legacy
    return wav
  }

  fun mantraMusicFile(mantraId: String): File =
    File(mantraDir, "mmusica_${safeMantraKey(mantraId)}.audio")

  fun tempMantraVoiceFile(): File = File(mantraDir, "temp_mantra_recording.wav")

  fun hasMantraVoice(mantraId: String): Boolean {
    val file = mantraVoiceFile(mantraId)
    return file.exists() && file.length() > 44L
  }

  fun hasMantraMusic(mantraId: String): Boolean {
    val file = mantraMusicFile(mantraId)
    return file.exists() && file.length() > 0L
  }

  fun availableMantraMusicFile(preferredMantraId: String, allMantraIds: List<String>): File? {
    val exact = mantraMusicFile(preferredMantraId)
    if (exact.exists() && exact.length() > 0L) return exact
    for (id in allMantraIds) {
      val candidate = mantraMusicFile(id)
      if (candidate.exists() && candidate.length() > 0L) return candidate
    }
    return null
  }

  fun commitTempMantraRecording(mantraId: String): Result<File> = runCatching {
    val temp = tempMantraVoiceFile()
    require(temp.exists() && temp.length() > 44L) {
      "No se capturó audio suficiente. Intenta hablar un poco más cerca del micrófono."
    }
    val dest = mantraVoiceWavFile(mantraId)
    if (dest.exists()) dest.delete()
    legacyMantraVoiceM4aFile(mantraId).let { if (it.exists()) it.delete() }
    if (!temp.renameTo(dest)) {
      temp.copyTo(dest, overwrite = true)
      temp.delete()
    }
    dest
  }

  fun discardTempMantraRecording() {
    runCatching {
      val temp = tempMantraVoiceFile()
      if (temp.exists()) temp.delete()
    }
  }

  suspend fun importMantraAudioFromUri(
    mantraId: String,
    isVoice: Boolean,
    uri: Uri,
  ): Result<File> =
    withContext(Dispatchers.IO) {
      runCatching {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val isWav =
          mime.contains("wav", ignoreCase = true) ||
            uri.toString().endsWith(".wav", ignoreCase = true)
        val dest =
          when {
            isVoice && isWav -> mantraVoiceWavFile(mantraId)
            isVoice -> legacyMantraVoiceM4aFile(mantraId)
            else -> mantraMusicFile(mantraId)
          }
        val temp = File(mantraDir, "import_mantra_${System.currentTimeMillis()}")
        context.contentResolver.openInputStream(uri)?.use { input ->
          FileOutputStream(temp).use { output ->
            input.copyTo(output)
          }
        } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
        if (temp.length() <= 0L) {
          temp.delete()
          throw IllegalStateException("El archivo de audio está vacío.")
        }
        if (dest.exists()) dest.delete()
        if (isVoice) {
          val other =
            if (isWav) legacyMantraVoiceM4aFile(mantraId) else mantraVoiceWavFile(mantraId)
          if (other.exists()) other.delete()
        }
        if (!temp.renameTo(dest)) {
          temp.copyTo(dest, overwrite = true)
          temp.delete()
        }
        if (isVoice && isWav) {
          AudioDspProcessor.boostExistingVoiceIfQuiet(dest)
        }
        dest
      }
    }

  fun deleteMantraVoice(mantraId: String) {
    runCatching {
      mantraVoiceWavFile(mantraId).let { if (it.exists()) it.delete() }
      legacyMantraVoiceM4aFile(mantraId).let { if (it.exists()) it.delete() }
    }
  }

  fun deleteMantraMusic(mantraId: String) {
    runCatching {
      val file = mantraMusicFile(mantraId)
      if (file.exists()) file.delete()
    }
  }

  fun loadCustomMantras(): List<MantraItem> =
    runCatching {
      if (!customMantrasFile.exists()) return emptyList()
      val arr = JSONArray(customMantrasFile.readText())
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          add(
            MantraItem(
              id = obj.getString("id"),
              title = obj.getString("title"),
              bijaOrTag = obj.optString("tag", "PROPIO"),
              text = obj.getString("text"),
              meaning = obj.optString("meaning", "Mantra personal creado por ti"),
              category = MantraCategory.CUSTOM,
              linkedFrequencyId = obj.optString("linkedFrequencyId", "").ifBlank { null },
              accentColor = Color(0xFFF5D36F),
            )
          )
        }
      }
    }.getOrDefault(emptyList())

  fun saveCustomMantras(mantras: List<MantraItem>) {
    runCatching {
      val arr = JSONArray()
      mantras.forEach { m ->
        arr.put(
          JSONObject().apply {
            put("id", m.id)
            put("title", m.title)
            put("tag", m.bijaOrTag)
            put("text", m.text)
            put("meaning", m.meaning)
            put("linkedFrequencyId", m.linkedFrequencyId ?: "")
          }
        )
      }
      customMantrasFile.writeText(arr.toString())
    }
  }

  // --- Treatment Welcome (Inicio) & Closing (Cierre) Custom Audio Slots ---

  private fun welcomeWavFile(): File = File(treatmentAudioDir, "tratamiento_bienvenida.wav")
  private fun welcomeAnyFile(): File = File(treatmentAudioDir, "tratamiento_bienvenida.audio")
  private fun closingWavFile(): File = File(treatmentAudioDir, "tratamiento_cierre.wav")
  private fun closingAnyFile(): File = File(treatmentAudioDir, "tratamiento_cierre.audio")

  fun treatmentAudioFile(isWelcome: Boolean): File {
    val wav = if (isWelcome) welcomeWavFile() else closingWavFile()
    if (wav.exists() && wav.length() > 44L) return wav
    val other = if (isWelcome) welcomeAnyFile() else closingAnyFile()
    if (other.exists() && other.length() > 0L) return other
    return wav
  }

  fun hasWelcomeAudio(): Boolean {
    val file = treatmentAudioFile(isWelcome = true)
    return file.exists() && file.length() > 44L
  }

  fun hasClosingAudio(): Boolean {
    val file = treatmentAudioFile(isWelcome = false)
    return file.exists() && file.length() > 44L
  }

  suspend fun importTreatmentAudioFromUri(isWelcome: Boolean, uri: Uri): Result<File> =
    withContext(Dispatchers.IO) {
      runCatching {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val isWav =
          mime.contains("wav", ignoreCase = true) ||
            uri.toString().endsWith(".wav", ignoreCase = true)
        val dest =
          when {
            isWelcome && isWav -> welcomeWavFile()
            isWelcome -> welcomeAnyFile()
            isWav -> closingWavFile()
            else -> closingAnyFile()
          }
        val other =
          when {
            isWelcome && isWav -> welcomeAnyFile()
            isWelcome -> welcomeWavFile()
            isWav -> closingAnyFile()
            else -> closingWavFile()
          }
        val temp = File(treatmentAudioDir, "import_treat_${System.currentTimeMillis()}")
        context.contentResolver.openInputStream(uri)?.use { input ->
          FileOutputStream(temp).use { output ->
            input.copyTo(output)
          }
        } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
        if (temp.length() <= 0L) {
          temp.delete()
          throw IllegalStateException("El archivo de audio está vacío.")
        }
        if (dest.exists()) dest.delete()
        if (other.exists()) other.delete()
        if (!temp.renameTo(dest)) {
          temp.copyTo(dest, overwrite = true)
          temp.delete()
        }
        if (isWav) {
          AudioDspProcessor.boostExistingVoiceIfQuiet(dest)
        }
        dest
      }
    }

  fun deleteTreatmentAudio(isWelcome: Boolean) {
    runCatching {
      if (isWelcome) {
        welcomeWavFile().let { if (it.exists()) it.delete() }
        welcomeAnyFile().let { if (it.exists()) it.delete() }
      } else {
        closingWavFile().let { if (it.exists()) it.delete() }
        closingAnyFile().let { if (it.exists()) it.delete() }
      }
    }
  }
}
