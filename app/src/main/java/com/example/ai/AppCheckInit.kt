package com.example.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

private fun readStringResource(context: Context, name: String): String? {
  val resId = context.resources.getIdentifier(name, "string", context.packageName)
  if (resId == 0) return null
  return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

fun ensureFirebaseInitialized(context: Context): FirebaseApp? {
  val appContext = context.applicationContext ?: context
  try {
    val existing = FirebaseApp.getApps(appContext).firstOrNull()
    if (existing != null) return existing
  } catch (_: Exception) {}

  try {
    val autoInit = FirebaseApp.initializeApp(appContext)
    if (autoInit != null) return autoInit
  } catch (_: Exception) {}

  return try {
    val appId = readStringResource(appContext, "google_app_id") ?: "1:653421896299:android:ffc76420d3a35a50c1072e"
    val apiKey = readStringResource(appContext, "google_api_key") ?: "AIzaSyDLVNBVGgTZO8hAmwv1gA5zDkEXRXTc6vM"
    val projectId = readStringResource(appContext, "project_id") ?: "gen-lang-client-0858200332"
    val senderId = readStringResource(appContext, "gcm_defaultSenderId") ?: "653421896299"
    val storageBucket = readStringResource(appContext, "google_storage_bucket") ?: "gen-lang-client-0858200332.firebasestorage.app"

    val options =
      FirebaseOptions.Builder()
        .setApplicationId(appId)
        .setApiKey(apiKey)
        .setProjectId(projectId)
        .setGcmSenderId(senderId)
        .setStorageBucket(storageBucket)
        .build()

    FirebaseApp.initializeApp(appContext, options)
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize FirebaseApp", e)
    try {
      FirebaseApp.getInstance()
    } catch (_: Exception) {
      null
    }
  }
}

fun configureAppCheck(context: Context, intent: Intent?) {
  try {
    val firebaseApp = ensureFirebaseInitialized(context)
    if (firebaseApp == null) return

    if (BuildConfig.DEBUG) {
      val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
        ?: "8f4e2b1a-9c3d-4e5f-a1b2-c3d4e5f6a7b8"

      val persistenceKey = firebaseApp.persistenceKey

      // Populate both known SharedPreferences storage locations and keys across Firebase BoM versions
      try {
        val prefs1 = context.getSharedPreferences(
          "com.google.firebase.appcheck.debug.store.$persistenceKey",
          Context.MODE_PRIVATE
        )
        prefs1.edit().putString("com.google.firebase.appcheck.debug.DEBUG_SECRET", debugToken).commit()
      } catch (_: Exception) {}

      try {
        val prefs2 = context.getSharedPreferences(
          "com.google.firebase.appcheck.debug_debug_token",
          Context.MODE_PRIVATE
        )
        prefs2.edit().putString("debug_token", debugToken).commit()
      } catch (_: Exception) {}

      FirebaseAppCheck.getInstance(firebaseApp).installAppCheckProviderFactory(
        DebugAppCheckProviderFactory.getInstance()
      )
      Log.d(TAG, "DebugAppCheckProviderFactory installed with synchronized debug token stores.")
    } else {
      val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
      if (resId != 0) {
        val siteKey = context.getString(resId)
        if (siteKey.isNotBlank()) {
          FirebaseAppCheck.getInstance(firebaseApp).installAppCheckProviderFactory(
            RecaptchaAppCheckProviderFactory.getInstance(siteKey)
          )
          Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
        }
      }
    }
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize Firebase App Check", e)
  }
}
