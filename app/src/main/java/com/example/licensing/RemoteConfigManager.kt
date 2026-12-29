package com.example.licensing

import android.content.Context
import android.util.Base64
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class RemoteConfig(
  val whatsappNumberIntl: String = LicenseManager.WHATSAPP_NUMBER_INTL,
  val whatsappName: String = "OMAR",
  val currency: String = "USD",
  val trialDays: Int = DEFAULT_TRIAL_DAYS,
  val qrDownloadUrl: String = UpdateChecker.FALLBACK_APK_URL,
  val homeNotice: String = "",
  val homeNoticeUrl: String = "",
  val plansPromoMessage: String = "",
  val basicPrices: Map<LicenseDuration, String> = emptyMap(),
  val proPrices: Map<LicenseDuration, String> = emptyMap(),
  val lastUpdatedMs: Long = 0L,
  val sourceLabel: String = "Base local",
) {
  companion object {
    const val DEFAULT_TRIAL_DAYS = 7
    const val MIN_TRIAL_DAYS = 1
    const val MAX_TRIAL_DAYS = 60
  }

  fun sanitizedWhatsappNumber(): String {
    val digits = whatsappNumberIntl.filter { it.isDigit() }
    return if (digits.length >= 7) digits else LicenseManager.WHATSAPP_NUMBER_INTL
  }

  fun safeNoticeUrlOrNull(): String? = safeHttpUrlOrNull(homeNoticeUrl)

  fun safeQrUrl(): String = safeHttpUrlOrNull(qrDownloadUrl) ?: UpdateChecker.FALLBACK_APK_URL

  fun priceFor(plan: LicensePlan, duration: LicenseDuration): String =
    when (plan) {
      LicensePlan.BASIC -> basicPrices[duration].orEmpty().trim()
      LicensePlan.PRO -> proPrices[duration].orEmpty().trim()
    }

  fun formattedPrice(plan: LicensePlan, duration: LicenseDuration): String? {
    val raw = priceFor(plan, duration)
    if (raw.isBlank()) return null
    val curr = currency.trim()
    return when {
      curr.isBlank() -> raw
      raw.contains(curr, ignoreCase = true) -> raw
      raw.startsWith("$") -> "$raw $curr"
      else -> "$$raw $curr"
    }
  }

  fun activePriceCount(): Int =
    basicPrices.values.count { it.isNotBlank() } + proPrices.values.count { it.isNotBlank() }

  fun summaryLabel(): String {
    val parts = mutableListOf<String>()
    parts.add("WhatsApp: ${sanitizedWhatsappNumber()}")
    parts.add("precios: ${activePriceCount()}/8")
    if (homeNotice.isNotBlank()) parts.add("aviso portada")
    if (plansPromoMessage.isNotBlank()) parts.add("oferta planes")
    parts.add("prueba: $trialDays d")
    return parts.joinToString(" · ")
  }
}

sealed class RemoteConfigResult {
  data class Updated(val config: RemoteConfig) : RemoteConfigResult()
  data class Failed(val message: String, val cached: RemoteConfig) : RemoteConfigResult()
}

private fun safeHttpUrlOrNull(raw: String): String? {
  val trimmed = raw.trim()
  if (trimmed.isEmpty()) return null
  return if (
    trimmed.startsWith("https://", ignoreCase = true) ||
      trimmed.startsWith("http://", ignoreCase = true)
  ) {
    trimmed
  } else {
    null
  }
}

class RemoteConfigManager(private val context: Context) {

  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  companion object {
    const val EXPECTED_APP_ID = "tuta-killa-pro"
    const val GITHUB_REPO = "pecholatino/Tuta-Killa-Chakras"
    const val CONFIG_FILE_NAME = "config_pro.json"
    const val REMOTE_CONFIG_API_URL =
      "https://api.github.com/repos/$GITHUB_REPO/contents/$CONFIG_FILE_NAME?ref=main"
    const val REMOTE_CONFIG_URL =
      "https://raw.githubusercontent.com/$GITHUB_REPO/main/$CONFIG_FILE_NAME"

    private const val PREFS_NAME = "tuta_killa_pro_remote_config_prefs"
    private const val KEY_CACHED_JSON = "cached_config_json"
    private const val KEY_LAST_UPDATED_MS = "last_updated_ms"
    private const val KEY_SOURCE_LABEL = "source_label"
    private const val KEY_SEED_VERSION = "seed_version"
    private const val CURRENT_SEED_VERSION = 3

    private val EXPECTED_KEYS =
      listOf(
        "appId",
        "whatsappNumero",
        "whatsappNombre",
        "moneda",
        "diasPruebaGratis",
        "qrDescargaUrl",
        "avisoPortada",
        "mensajePromoPlanes",
        "precios",
      )

    fun extractConfigJsonText(rawResponse: String): String {
      val cleaned = rawResponse.trimStart('\uFEFF').trim()
      val candidate = runCatching { JSONObject(cleaned) }.getOrNull() ?: return cleaned
      val hasConfigKey = EXPECTED_KEYS.any { candidate.has(it) }
      if (hasConfigKey) return cleaned

      val encoding = candidate.optString("encoding", "")
      val encodedContent = candidate.optString("content", "")
      if (encoding.equals("base64", ignoreCase = true) && encodedContent.isNotBlank()) {
        val compact = encodedContent.replace("\n", "").replace("\r", "").trim()
        val decodedBytes = runCatching { Base64.decode(compact, Base64.DEFAULT) }.getOrNull()
        if (decodedBytes != null) {
          return String(decodedBytes, Charsets.UTF_8).trimStart('\uFEFF').trim()
        }
      }
      return cleaned
    }

    fun parseConfigJson(
      rawJson: String,
      fetchedAtMs: Long = System.currentTimeMillis(),
      sourceLabel: String = "GitHub",
    ): RemoteConfig? {
      return runCatching {
        val cleanedJson = extractConfigJsonText(rawJson)
        val json = JSONObject(cleanedJson)
        val appId = json.optString("appId", "").trim()
        if (appId != EXPECTED_APP_ID) {
          return@runCatching null
        }

        val rawPhone = json.optString("whatsappNumero", LicenseManager.WHATSAPP_NUMBER_INTL)
        val cleanPhone =
          rawPhone.filter { it.isDigit() }.takeIf { it.length >= 7 }
            ?: LicenseManager.WHATSAPP_NUMBER_INTL
        val waName =
          json.optString("whatsappNombre", "OMAR").trim().ifBlank { "OMAR" }
        val currency =
          json.optString("moneda", "USD").trim().ifBlank { "USD" }
        val trialDays =
          json
            .optInt("diasPruebaGratis", RemoteConfig.DEFAULT_TRIAL_DAYS)
            .coerceIn(RemoteConfig.MIN_TRIAL_DAYS, RemoteConfig.MAX_TRIAL_DAYS)
        val qrUrl =
          safeHttpUrlOrNull(json.optString("qrDescargaUrl", ""))
            ?: UpdateChecker.FALLBACK_APK_URL
        val homeNotice = json.optString("avisoPortada", "").trim()
        val homeNoticeUrl = safeHttpUrlOrNull(json.optString("avisoUrl", "")).orEmpty()
        val plansPromo = json.optString("mensajePromoPlanes", "").trim()

        val pricesObj = json.optJSONObject("precios")
        val basicPrices = parsePlanPrices(pricesObj?.optJSONObject("basico"))
        val proPrices = parsePlanPrices(pricesObj?.optJSONObject("pro"))

        RemoteConfig(
          whatsappNumberIntl = cleanPhone,
          whatsappName = waName,
          currency = currency,
          trialDays = trialDays,
          qrDownloadUrl = qrUrl,
          homeNotice = homeNotice,
          homeNoticeUrl = homeNoticeUrl,
          plansPromoMessage = plansPromo,
          basicPrices = basicPrices,
          proPrices = proPrices,
          lastUpdatedMs = fetchedAtMs,
          sourceLabel = sourceLabel,
        )
      }.getOrNull()
    }

    private fun parsePlanPrices(obj: JSONObject?): Map<LicenseDuration, String> {
      if (obj == null) return emptyMap()
      val result = mutableMapOf<LicenseDuration, String>()
      val mapping =
        listOf(
          "30" to LicenseDuration.DAYS_30,
          "90" to LicenseDuration.DAYS_90,
          "365" to LicenseDuration.DAYS_365,
          "permanente" to LicenseDuration.LIFETIME,
        )
      for ((key, duration) in mapping) {
        if (!obj.has(key) || obj.isNull(key)) continue
        val rawVal = obj.opt(key)
        val value =
          when (rawVal) {
            is Number -> {
              val d = rawVal.toDouble()
              if (d % 1.0 == 0.0) d.toLong().toString() else rawVal.toString()
            }
            else -> rawVal?.toString().orEmpty().trim()
          }
        if (value.isNotEmpty() && !value.equals("null", ignoreCase = true)) {
          result[duration] = value
        }
      }
      return result
    }
  }

  private fun loadBundledDefault(): RemoteConfig {
    val assetJson =
      runCatching {
        context.assets.open(CONFIG_FILE_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
      }.getOrNull()
    if (!assetJson.isNullOrBlank()) {
      parseConfigJson(assetJson, fetchedAtMs = 0L, sourceLabel = "Integrado en app")?.let {
        return it
      }
    }
    return RemoteConfig(sourceLabel = "Valores por defecto")
  }

  fun loadCached(): RemoteConfig {
    val bundled = loadBundledDefault()
    val seedVersion = prefs.getInt(KEY_SEED_VERSION, 0)
    if (seedVersion < CURRENT_SEED_VERSION) {
      val oldJson = prefs.getString(KEY_CACHED_JSON, null)
      val oldParsed = oldJson?.let { parseConfigJson(it, sourceLabel = "GitHub") }
      val hasStaleRepoUrl = oldJson?.contains("pecholatino/tuta-killa-pro", ignoreCase = true) == true
      prefs.edit().putInt(KEY_SEED_VERSION, CURRENT_SEED_VERSION).apply()
      if (oldParsed == null || hasStaleRepoUrl || (oldParsed.activePriceCount() == 0 && bundled.activePriceCount() > 0)) {
        prefs
          .edit()
          .remove(KEY_CACHED_JSON)
          .remove(KEY_LAST_UPDATED_MS)
          .remove(KEY_SOURCE_LABEL)
          .apply()
        return bundled
      }
    }
    val cachedJson = prefs.getString(KEY_CACHED_JSON, null)
    val updatedMs = prefs.getLong(KEY_LAST_UPDATED_MS, 0L)
    val source = prefs.getString(KEY_SOURCE_LABEL, "Guardado") ?: "Guardado"
    if (cachedJson.isNullOrBlank()) return bundled
    return parseConfigJson(cachedJson, updatedMs, sourceLabel = source) ?: bundled
  }

  suspend fun fetchAndCache(): RemoteConfigResult =
    withContext(Dispatchers.IO) {
      val cached = loadCached()
      val ts = System.currentTimeMillis()
      val urls =
        listOf(
          "$REMOTE_CONFIG_API_URL&_t=$ts" to true,
          "$REMOTE_CONFIG_URL?ts=$ts" to false,
        )

      var lastErrorCode: Int? = null
      var sawNetworkError = false

      for ((url, isApi) in urls) {
        val outcome =
          runCatching {
            val conn =
              (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
                setRequestProperty("Pragma", "no-cache")
                setRequestProperty("Expires", "0")
                setRequestProperty("User-Agent", "TutaKillaPro-Android")
                if (isApi) {
                  setRequestProperty("Accept", "application/vnd.github.raw+json")
                }
              }
            try {
              val code = conn.responseCode
              if (code !in 200..299) {
                lastErrorCode = code
                return@runCatching null
              }
              conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
              conn.disconnect()
            }
          }.getOrElse {
            sawNetworkError = true
            null
          }

        if (outcome != null) {
          val now = System.currentTimeMillis()
          val cleanText = extractConfigJsonText(outcome)
          val parsed = parseConfigJson(cleanText, fetchedAtMs = now, sourceLabel = "GitHub")
          if (parsed == null) {
            return@withContext RemoteConfigResult.Failed(
              message =
                "⚠️ $CONFIG_FILE_NAME en GitHub no corresponde a Tuta Killa Pro (falta appId \"$EXPECTED_APP_ID\") o tiene un error de formato. Se conservan los datos actuales.",
              cached = cached,
            )
          }
          prefs
            .edit()
            .putString(KEY_CACHED_JSON, cleanText)
            .putLong(KEY_LAST_UPDATED_MS, now)
            .putString(KEY_SOURCE_LABEL, "GitHub")
            .putInt(KEY_SEED_VERSION, CURRENT_SEED_VERSION)
            .apply()
          return@withContext RemoteConfigResult.Updated(parsed)
        }
      }

      val msg =
        when {
          lastErrorCode == 404 ->
            "⚠️ No se encontró $CONFIG_FILE_NAME en el repositorio $GITHUB_REPO (o está privado). Se usan los valores guardados."
          lastErrorCode != null ->
            "⚠️ No se pudo leer $CONFIG_FILE_NAME en GitHub (código $lastErrorCode). Se usan los valores guardados."
          sawNetworkError ->
            "⚠️ Sin conexión a internet para consultar GitHub. Se usan los valores guardados."
          else ->
            "⚠️ No se pudo actualizar $CONFIG_FILE_NAME. Intenta de nuevo."
        }
      RemoteConfigResult.Failed(message = msg, cached = cached)
    }
}
