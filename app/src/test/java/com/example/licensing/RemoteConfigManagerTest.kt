package com.example.licensing

import android.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RemoteConfigManagerTest {

  @Test
  fun parseConfigJsonReadsAllFieldsAndSanitizesPhone() {
    val json = """
      {
        "appId": "tuta-killa-pro",
        "whatsappNumero": "+593 98-765-4321",
        "whatsappNombre": "Soporte",
        "moneda": "USD",
        "diasPruebaGratis": 10,
        "qrDescargaUrl": "https://example.com/tutakillapro.apk",
        "avisoPortada": "Promo especial",
        "avisoUrl": "https://example.com/promo",
        "mensajePromoPlanes": "20% de descuento",
        "precios": {
          "basico": {
            "30": "2.99",
            "90": "7.99",
            "365": "24.99",
            "permanente": "49.99"
          },
          "pro": {
            "30": "4.99",
            "90": "$12.99",
            "365": "39.99 USD",
            "permanente": ""
          }
        }
      }
    """.trimIndent()

    val cfg = RemoteConfigManager.parseConfigJson(json, fetchedAtMs = 1234L)
    assertNotNull(cfg)
    cfg!!
    assertEquals("593987654321", cfg.sanitizedWhatsappNumber())
    assertEquals("Soporte", cfg.whatsappName)
    assertEquals(10, cfg.trialDays)
    assertEquals("https://example.com/tutakillapro.apk", cfg.safeQrUrl())
    assertEquals("Promo especial", cfg.homeNotice)
    assertEquals("https://example.com/promo", cfg.safeNoticeUrlOrNull())
    assertEquals("20% de descuento", cfg.plansPromoMessage)
    assertEquals("$2.99 USD", cfg.formattedPrice(LicensePlan.BASIC, LicenseDuration.DAYS_30))
    assertEquals("$12.99 USD", cfg.formattedPrice(LicensePlan.PRO, LicenseDuration.DAYS_90))
    assertEquals("39.99 USD", cfg.formattedPrice(LicensePlan.PRO, LicenseDuration.DAYS_365))
    assertNull(cfg.formattedPrice(LicensePlan.PRO, LicenseDuration.LIFETIME))
  }

  @Test
  fun parseConfigJsonParsesProFileWithAllEightPrices() {
    val json = """
      {
        "appId": "tuta-killa-pro",
        "whatsappNumero": "593992928543",
        "whatsappNombre": "OMAR",
        "moneda": "USD",
        "diasPruebaGratis": 7,
        "qrDescargaUrl": "https://github.com/pecholatino/Tuta-Killa-Chakras/releases/download/pro-latest/TutaKillaPro.apk",
        "avisoPortada": "",
        "avisoUrl": "",
        "mensajePromoPlanes": "",
        "precios": {
          "basico": {
            "30": "5",
            "90": "10",
            "365": "20",
            "permanente": "30"
          },
          "pro": {
            "30": "8",
            "90": "16",
            "365": "30",
            "permanente": "40"
          }
        }
      }
    """.trimIndent()

    val cfg = RemoteConfigManager.parseConfigJson(json)
    assertNotNull(cfg)
    cfg!!
    assertEquals(8, cfg.activePriceCount())
    assertEquals("$5 USD", cfg.formattedPrice(LicensePlan.BASIC, LicenseDuration.DAYS_30))
    assertEquals("$40 USD", cfg.formattedPrice(LicensePlan.PRO, LicenseDuration.LIFETIME))
  }

  @Test
  fun parseConfigJsonRejectsLegacyOrMismatchedAppId() {
    val missingAppId = """{"whatsappNumero":"593992928543","moneda":"USD"}"""
    val wrongAppId = """{"appId":"tuta-killa","whatsappNumero":"593992928543","moneda":"USD"}"""
    assertNull(RemoteConfigManager.parseConfigJson(missingAppId))
    assertNull(RemoteConfigManager.parseConfigJson(wrongAppId))
  }

  @Test
  fun parseConfigJsonAcceptsNumericPricesAndGitHubBase64Envelope() {
    val inner = """{"appId":"tuta-killa-pro","whatsappNumero":"593992928543","moneda":"USD","precios":{"basico":{"30":5,"permanente":30.5}}}"""
    val encoded = Base64.encodeToString(inner.toByteArray(Charsets.UTF_8), Base64.DEFAULT)
    val envelope = """{"name":"config_pro.json","encoding":"base64","content":"${encoded.replace("\n", "\\n")}"}"""

    val cfg = RemoteConfigManager.parseConfigJson(envelope)
    assertNotNull(cfg)
    cfg!!
    assertEquals("$5 USD", cfg.formattedPrice(LicensePlan.BASIC, LicenseDuration.DAYS_30))
    assertEquals("$30.5 USD", cfg.formattedPrice(LicensePlan.BASIC, LicenseDuration.LIFETIME))
  }

  @Test
  fun parseConfigJsonRejectsUnsafeUrlsUnrelatedJsonAndClampsTrialDays() {
    val json = """
      {
        "appId": "tuta-killa-pro",
        "whatsappNumero": "123",
        "diasPruebaGratis": 999,
        "qrDescargaUrl": "javascript:alert(1)",
        "avisoUrl": "file:///etc/passwd"
      }
    """.trimIndent()

    val cfg = RemoteConfigManager.parseConfigJson(json)
    assertNotNull(cfg)
    cfg!!
    assertEquals(LicenseManager.WHATSAPP_NUMBER_INTL, cfg.sanitizedWhatsappNumber())
    assertEquals(RemoteConfig.MAX_TRIAL_DAYS, cfg.trialDays)
    assertEquals(UpdateChecker.FALLBACK_APK_URL, cfg.safeQrUrl())
    assertNull(cfg.safeNoticeUrlOrNull())

    assertNull(RemoteConfigManager.parseConfigJson("""{"foo":"bar"}"""))
    assertNull(RemoteConfigManager.parseConfigJson("{bad json"))
  }

  @Test
  fun loadCachedReplacesStaleEmptyCacheWithBundledProPrices() {
    val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val prefs = context.getSharedPreferences("tuta_killa_pro_remote_config_prefs", android.content.Context.MODE_PRIVATE)
    prefs.edit().clear().putString("cached_config_json", """{"appId":"tuta-killa-pro","whatsappNumero":"593992928543","precios":{}}""").commit()

    val manager = RemoteConfigManager(context)
    val loaded = manager.loadCached()
    assertEquals(8, loaded.activePriceCount())
    assertEquals("$5 USD", loaded.formattedPrice(LicensePlan.BASIC, LicenseDuration.DAYS_30))
    assertEquals("$40 USD", loaded.formattedPrice(LicensePlan.PRO, LicenseDuration.LIFETIME))
  }

  @Test
  fun updateCheckerRejectsOtherAppManifestsAndUnsafeUrls() {
    val wrongApp = """{"appId":"tuta-killa","versionCode":99,"versionName":"9.9","apkUrl":"https://example.com/other.apk"}"""
    val resWrong = UpdateChecker.parseVersionManifest(wrongApp, currentVersionCode = 9, currentVersionName = "1.8")
    assertTrue(resWrong is UpdateCheckResult.Error)

    val validUnsafeUrl = """{"appId":"tuta-killa-pro","versionCode":10,"versionName":"1.9","notes":"Mejoras","apkUrl":"javascript:alert(1)"}"""
    val resSafe = UpdateChecker.parseVersionManifest(validUnsafeUrl, currentVersionCode = 9, currentVersionName = "1.8")
    assertTrue(resSafe is UpdateCheckResult.UpdateAvailable)
    assertEquals(UpdateChecker.FALLBACK_APK_URL, (resSafe as UpdateCheckResult.UpdateAvailable).apkUrl)
  }
}
