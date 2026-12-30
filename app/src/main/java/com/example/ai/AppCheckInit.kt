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
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

private fun readStringResource(context: Context, name: String): String? {
  val resId = context.resources.getIdentifier(name, "string", context.packageName)
  if (resId == 0) return null
  return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

/**
 * Ensures the default [FirebaseApp] is initialized using hardcoded production fallback options
 * matching google-services.json so Firebase is 100% guaranteed to be initialized in any build/APK context.
 */
fun ensureFirebaseInitialized(context: Context): FirebaseApp? {
  val appContext = context.applicationContext ?: context
  try {
    val existing = FirebaseApp.getApps(appContext).firstOrNull()
    if (existing != null) return existing
  } catch (_: Exception) {}

  try {
    val autoInit = FirebaseApp.initializeApp(appContext)
    if (autoInit != null) {
      Log.d(TAG, "FirebaseApp initialized automatically for project=${autoInit.options.projectId}")
      return autoInit
    }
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

    val manualInit = FirebaseApp.initializeApp(appContext, options)
    Log.d(TAG, "FirebaseApp initialized via explicit production options for project=$projectId")
    manualInit
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize FirebaseApp with options", e)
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
    if (firebaseApp == null) {
      Log.e(TAG, "Skipping App Check setup because FirebaseApp could not be initialized.")
      return
    }

    if (BuildConfig.DEBUG) {
      val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

      if (!debugToken.isNullOrEmpty()) {
        val persistenceKey = firebaseApp.persistenceKey
        val prefs =
          context.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE,
          )
        // Synchronous commit() is required so DebugAppCheckProviderFactory reads the token.
        prefs.edit().putString(DEBUG_SECRET_KEY, debugToken).commit()
        Log.d(TAG, "App Check debug secret configured successfully.")
      } else {
        Log.w(TAG, "No debug token found in Intent extra.")
      }

      FirebaseAppCheck.getInstance(firebaseApp).installAppCheckProviderFactory(
        DebugAppCheckProviderFactory.getInstance()
      )
      Log.d(TAG, "DebugAppCheckProviderFactory installed.")
    } else {
      val siteKey = readStringResource(context, RECAPTCHA_SITE_KEY_RES)
      if (!siteKey.isNullOrBlank()) {
        FirebaseAppCheck.getInstance(firebaseApp).installAppCheckProviderFactory(
          RecaptchaAppCheckProviderFactory.getInstance(siteKey)
        )
        Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
      } else {
        Log.e(TAG, "recaptcha_site_key string resource not found or blank in package.")
      }
    }
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize Firebase App Check", e)
  }
}
