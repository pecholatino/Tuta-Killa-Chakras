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
 * Ensures the default [FirebaseApp] is initialized even if FirebaseInitProvider did not run
 * or StringResourceValueReader failed to resolve resources in a given environment.
 * Returns null only if Firebase resource strings (google_app_id / google_api_key / project_id)
 * are genuinely absent from this APK build.
 */
fun ensureFirebaseInitialized(context: Context): FirebaseApp? {
  val appContext = context.applicationContext ?: context
  return try {
    val existing = FirebaseApp.getApps(appContext).firstOrNull()
    if (existing != null) return existing

    val autoInit = FirebaseApp.initializeApp(appContext)
    if (autoInit != null) {
      Log.d(TAG, "FirebaseApp initialized automatically for project=${autoInit.options.projectId}")
      return autoInit
    }

    val appId = readStringResource(appContext, "google_app_id")
    val apiKey = readStringResource(appContext, "google_api_key")
    val projectId = readStringResource(appContext, "project_id")
    val senderId = readStringResource(appContext, "gcm_defaultSenderId")
    val storageBucket = readStringResource(appContext, "google_storage_bucket")

    if (appId.isNullOrBlank() || apiKey.isNullOrBlank() || projectId.isNullOrBlank()) {
      Log.e(
        TAG,
        "Missing Firebase resources in APK (pkg=${appContext.packageName}): " +
          "hasAppId=${!appId.isNullOrBlank()}, hasApiKey=${!apiKey.isNullOrBlank()}, hasProjectId=${!projectId.isNullOrBlank()}",
      )
      return null
    }

    val options =
      FirebaseOptions.Builder()
        .setApplicationId(appId)
        .setApiKey(apiKey)
        .setProjectId(projectId)
        .apply {
          if (!senderId.isNullOrBlank()) setGcmSenderId(senderId)
          if (!storageBucket.isNullOrBlank()) setStorageBucket(storageBucket)
        }
        .build()

    val manualInit = FirebaseApp.initializeApp(appContext, options)
    Log.d(TAG, "FirebaseApp initialized via explicit FirebaseOptions for project=$projectId")
    manualInit
  } catch (e: Exception) {
    Log.e(TAG, "Failed to initialize FirebaseApp", e)
    null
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
