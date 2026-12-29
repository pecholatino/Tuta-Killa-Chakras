package com.example.licensing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LicenseCryptoTest {

  @Test
  fun generatedCodeVerifiesForMatchingDeviceAndRejectsOthers() {
    val devCode = LicenseCrypto.deriveDeviceCode("android-test-seed-12345")
    val code =
      LicenseCrypto.generateActivationCode(
        deviceCode = devCode,
        plan = LicensePlan.PRO,
        duration = LicenseDuration.DAYS_90,
        salt = 12345,
        anyDevice = false,
      )

    val valid = LicenseCrypto.verifyActivationCode(code, devCode)
    assertTrue(valid is LicenseCrypto.VerifyOutcome.Valid)
    val payload = (valid as LicenseCrypto.VerifyOutcome.Valid).payload
    assertEquals(LicensePlan.PRO, payload.plan)
    assertEquals(LicenseDuration.DAYS_90, payload.duration)
    assertEquals(12345, payload.salt)

    val wrongDevice = LicenseCrypto.verifyActivationCode(code, "ZZZZ-YYYY")
    assertTrue(wrongDevice is LicenseCrypto.VerifyOutcome.WrongDeviceOrTampered)
  }

  @Test
  fun anyDeviceCodeAcceptsProPrefixAcrossDevices() {
    val code =
      LicenseCrypto.generateActivationCode(
        deviceCode = "IGNORED",
        plan = LicensePlan.BASIC,
        duration = LicenseDuration.DAYS_30,
        salt = 777,
        anyDevice = true,
      )

    val res = LicenseCrypto.verifyActivationCode("TKP-$code", "7K4M-9P2X")
    assertTrue(res is LicenseCrypto.VerifyOutcome.Valid)
    val payload = (res as LicenseCrypto.VerifyOutcome.Valid).payload
    assertEquals(LicensePlan.BASIC, payload.plan)
    assertEquals(LicenseDuration.DAYS_30, payload.duration)
    assertTrue(payload.anyDevice)
  }

  @Test
  fun rejectsLegacyTutaKillaCodes() {
    val legacyPro90 = LicenseCrypto.verifyActivationCode("CJCD-AQRK-53Z4-HRWF", "7K4M-9P2X")
    assertTrue(legacyPro90 is LicenseCrypto.VerifyOutcome.WrongDeviceOrTampered)

    val legacyAny30 = LicenseCrypto.verifyActivationCode("DEBS-GCL6-Y5SJ-7A5M", "ANYO-THER")
    assertTrue(legacyAny30 is LicenseCrypto.VerifyOutcome.WrongDeviceOrTampered)

    val legacySurvey3d = LicenseCrypto.verifyActivationCode("CJDT-B2JT-N3DS-KPB5", "7K4M-9P2X")
    assertTrue(legacySurvey3d is LicenseCrypto.VerifyOutcome.WrongDeviceOrTampered)

    val legacyPrefix = LicenseCrypto.verifyActivationCode("TK-CJCD-AQRK-53Z4-HRWF", "7K4M-9P2X")
    assertTrue(legacyPrefix is LicenseCrypto.VerifyOutcome.InvalidFormat)
  }
}
