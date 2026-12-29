package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.model.CustomFrequencyPreset
import com.example.model.OrbitSpeed
import com.example.model.SoundMode
import com.example.model.TherapyPhaseStep
import org.json.JSONArray
import org.json.JSONObject

class CustomPresetRepository(context: Context) {
  private val prefs =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  companion object {
    private const val PREFS_NAME = "tuta_killa_pro_prefs"
    private const val KEY_CUSTOM_PRESETS = "custom_frequency_presets_json"
    private const val MAX_PRESETS = 40
  }

  fun loadPresets(): List<CustomFrequencyPreset> {
    val raw = prefs.getString(KEY_CUSTOM_PRESETS, null).orEmpty()
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val id = obj.optString("id", "").ifBlank { continue }
          val name = obj.optString("name", "Favorito").ifBlank { "Favorito" }
          val carrierHz = obj.optDouble("carrierHz", 528.0).coerceIn(80.0, 1200.0)
          val mode = SoundMode.fromKey(obj.optString("soundMode", SoundMode.PURE_TONE.key))
          val beatHz = obj.optDouble("beatHz", 7.83).coerceIn(0.5, 40.0)
          val orbit = OrbitSpeed.fromKey(obj.optString("orbitSpeed", OrbitSpeed.SLOW.key))
          val duration = obj.optInt("durationMinutes", 15).coerceIn(5, 60)
          val hex = obj.optString("lightColorHex", "#141A33")
          val colorName = obj.optString("lightColorName", "Suave / Oscura")
          val softDark = obj.optBoolean("isSoftDarkLight", false)
          val sourceType = obj.optString("sourceType", "CUSTOM").ifBlank { "CUSTOM" }
          val emoji = obj.optString("emoji", if (sourceType == "AI") "🤖" else "🎛️").ifBlank { "🎛️" }
          val mantra = obj.optString("mantra", "")
          val guideNote = obj.optString("guideNote", "")
          val protocolId = obj.optString("protocolId", "custom_frequency").ifBlank { "custom_frequency" }
          val secondaryHex = obj.optString("secondaryLightColorHex", "").takeIf { it.isNotBlank() }
          val phases = parsePhases(obj.optJSONArray("multiPhaseSteps"))
          add(
            CustomFrequencyPreset(
              id = id,
              name = name,
              carrierHz = carrierHz,
              soundMode = mode,
              beatHz = beatHz,
              orbitSpeed = orbit,
              durationMinutes = duration,
              lightColorHex = hex,
              lightColorName = colorName,
              isSoftDarkLight = softDark,
              sourceType = sourceType,
              emoji = emoji,
              mantra = mantra,
              guideNote = guideNote,
              protocolId = protocolId,
              secondaryLightColorHex = secondaryHex,
              multiPhaseSteps = phases,
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun parsePhases(array: JSONArray?): List<TherapyPhaseStep> {
    if (array == null || array.length() == 0) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val hex = obj.optString("lightColorHex", "#40E0D0")
        val color = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color(0xFF40E0D0))
        add(
          TherapyPhaseStep(
            phaseIndex = obj.optInt("phaseIndex", i),
            phaseTitle = obj.optString("phaseTitle", "Fase ${i + 1}"),
            carrierHz = obj.optDouble("carrierHz", 528.0).coerceIn(80.0, 1200.0),
            soundMode = SoundMode.fromKey(obj.optString("soundMode", SoundMode.PURE_TONE.key)),
            beatHz = obj.optDouble("beatHz", 7.83).coerceIn(0.5, 40.0),
            orbitSpeed = OrbitSpeed.fromKey(obj.optString("orbitSpeed", OrbitSpeed.SLOW.key)),
            durationMinutes = obj.optInt("durationMinutes", 3).coerceIn(1, 20),
            lightColorHex = hex,
            lightColorName = obj.optString("lightColorName", "Luz suave"),
            lightColor = color,
            purpose = obj.optString("purpose", ""),
            breathGuide = obj.optString("breathGuide", ""),
            mantra = obj.optString("mantra", ""),
          )
        )
      }
    }
  }

  fun savePreset(preset: CustomFrequencyPreset): List<CustomFrequencyPreset> {
    val current = loadPresets().filterNot { it.id == preset.id }.toMutableList()
    current.add(0, preset)
    val trimmed = current.take(MAX_PRESETS)
    persist(trimmed)
    return trimmed
  }

  fun deletePreset(presetId: String): List<CustomFrequencyPreset> {
    val updated = loadPresets().filterNot { it.id == presetId }
    persist(updated)
    return updated
  }

  private fun persist(list: List<CustomFrequencyPreset>) {
    val arr = JSONArray()
    for (p in list) {
      val obj =
        JSONObject()
          .put("id", p.id)
          .put("name", p.name)
          .put("carrierHz", p.carrierHz)
          .put("soundMode", p.soundMode.key)
          .put("beatHz", p.beatHz)
          .put("orbitSpeed", p.orbitSpeed.key)
          .put("durationMinutes", p.durationMinutes)
          .put("lightColorHex", p.lightColorHex)
          .put("lightColorName", p.lightColorName)
          .put("isSoftDarkLight", p.isSoftDarkLight)
          .put("sourceType", p.sourceType)
          .put("emoji", p.emoji)
          .put("mantra", p.mantra)
          .put("guideNote", p.guideNote)
          .put("protocolId", p.protocolId)
      if (!p.secondaryLightColorHex.isNullOrBlank()) {
        obj.put("secondaryLightColorHex", p.secondaryLightColorHex)
      }
      if (p.multiPhaseSteps.isNotEmpty()) {
        val phasesArr = JSONArray()
        p.multiPhaseSteps.forEach { step ->
          phasesArr.put(
            JSONObject()
              .put("phaseIndex", step.phaseIndex)
              .put("phaseTitle", step.phaseTitle)
              .put("carrierHz", step.carrierHz)
              .put("soundMode", step.soundMode.key)
              .put("beatHz", step.beatHz)
              .put("orbitSpeed", step.orbitSpeed.key)
              .put("durationMinutes", step.durationMinutes)
              .put("lightColorHex", step.lightColorHex)
              .put("lightColorName", step.lightColorName)
              .put("purpose", step.purpose)
              .put("breathGuide", step.breathGuide)
              .put("mantra", step.mantra)
          )
        }
        obj.put("multiPhaseSteps", phasesArr)
      }
      arr.put(obj)
    }
    prefs.edit().putString(KEY_CUSTOM_PRESETS, arr.toString()).apply()
  }
}
