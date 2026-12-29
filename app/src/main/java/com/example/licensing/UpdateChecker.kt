package com.example.licensing

import com.example.BuildConfig
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

sealed class UpdateCheckResult {
  data object Idle : UpdateCheckResult()
  data object Checking : UpdateCheckResult()
  data class UpToDate(val currentVersionName: String) : UpdateCheckResult()
  data class UpdateAvailable(
    val versionName: String,
    val notes: String,
    val apkUrl: String,
  ) : UpdateCheckResult()
  data class Error(val message: String, val fallbackUrl: String) : UpdateCheckResult()
}

object UpdateChecker {
  const val EXPECTED_APP_ID = "tuta-killa-pro"
  const val VERSION_FILE_NAME = "version_pro.json"
  private const val VERSION_MANIFEST_URL =
    "https://raw.githubusercontent.com/${RemoteConfigManager.GITHUB_REPO}/main/$VERSION_FILE_NAME"
  const val FALLBACK_APK_URL =
    "https://github.com/${RemoteConfigManager.GITHUB_REPO}/releases/download/pro-latest/TutaKillaPro.apk"

  fun isSafeHttpUrl(raw: String): Boolean {
    val trimmed = raw.trim()
    return trimmed.startsWith("https://", ignoreCase = true) ||
      trimmed.startsWith("http://", ignoreCase = true)
  }

  fun parseVersionManifest(
    rawJson: String,
    currentVersionCode: Int = BuildConfig.VERSION_CODE,
    currentVersionName: String = BuildConfig.VERSION_NAME,
  ): UpdateCheckResult {
    return runCatching {
      val json = JSONObject(rawJson.trimStart('\uFEFF').trim())
      val appId = json.optString("appId", "").trim()
      if (appId != EXPECTED_APP_ID) {
        return@runCatching UpdateCheckResult.Error(
          message =
            "⚠️ $VERSION_FILE_NAME no corresponde a Tuta Killa Pro (appId inválido o de otra app).",
          fallbackUrl = FALLBACK_APK_URL,
        )
      }

      val remoteCode = json.optInt("versionCode", currentVersionCode)
      val remoteName = json.optString("versionName", currentVersionName).ifBlank { currentVersionName }
      val notes = json.optString("notes", "Nueva versión de Tuta Killa Pro con mejoras.")
      val rawApkUrl = json.optString("apkUrl", "").trim()
      val apkUrl = if (isSafeHttpUrl(rawApkUrl)) rawApkUrl else FALLBACK_APK_URL

      if (remoteCode > currentVersionCode) {
        UpdateCheckResult.UpdateAvailable(
          versionName = remoteName,
          notes = notes,
          apkUrl = apkUrl,
        )
      } else {
        UpdateCheckResult.UpToDate(currentVersionName)
      }
    }.getOrElse {
      UpdateCheckResult.Error(
        message = "⚠️ $VERSION_FILE_NAME tiene un error de formato.",
        fallbackUrl = FALLBACK_APK_URL,
      )
    }
  }

  suspend fun checkForUpdates(): UpdateCheckResult =
    withContext(Dispatchers.IO) {
      runCatching {
        val conn = (URL(VERSION_MANIFEST_URL).openConnection() as HttpURLConnection).apply {
          connectTimeout = 8000
          readTimeout = 8000
          requestMethod = "GET"
          useCaches = false
          setRequestProperty("Cache-Control", "no-cache")
          setRequestProperty("User-Agent", "TutaKillaPro-Android")
        }
        try {
          val code = conn.responseCode
          if (code !in 200..299) {
            return@withContext UpdateCheckResult.Error(
              message = "No se pudo consultar $VERSION_FILE_NAME ahora (código $code). Intenta de nuevo en un momento.",
              fallbackUrl = FALLBACK_APK_URL,
            )
          }
          val text = conn.inputStream.bufferedReader().use { it.readText() }
          parseVersionManifest(text)
        } finally {
          conn.disconnect()
        }
      }.getOrElse {
        UpdateCheckResult.Error(
          message = "Sin conexión a internet. Conéctate a Wi-Fi o datos para buscar actualizaciones.",
          fallbackUrl = FALLBACK_APK_URL,
        )
      }
    }
}
