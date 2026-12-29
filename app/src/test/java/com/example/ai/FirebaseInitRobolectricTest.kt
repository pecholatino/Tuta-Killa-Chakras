package com.example.ai

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FirebaseInitRobolectricTest {

  @Test
  fun firebaseOptionsAndInitializationResolveCorrectly() {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val options = FirebaseOptions.fromResource(context)
    assertNotNull("Expected FirebaseOptions.fromResource to be non-null", options)
    assertEquals("gen-lang-client-0858200332", options!!.projectId)
    assertEquals("1:653421896299:android:ffc76420d3a35a50c1072e", options.applicationId)

    val app = ensureFirebaseInitialized(context)
    assertNotNull("Expected ensureFirebaseInitialized to return a FirebaseApp", app)
    assertEquals("gen-lang-client-0858200332", FirebaseApp.getInstance().options.projectId)
  }
}
