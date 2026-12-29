package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter

/**
 * Generates a high-contrast QR bitmap from an encoded prescription or share payload using ZXing.
 */
fun generatePrescriptionQrBitmap(content: String, sizePx: Int = 720): ImageBitmap? =
  runCatching {
    val hints =
      mapOf(
        EncodeHintType.MARGIN to 3,
        EncodeHintType.CHARACTER_SET to "UTF-8",
      )
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    for (x in 0 until sizePx) {
      for (y in 0 until sizePx) {
        bitmap.setPixel(x, y, if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
      }
    }
    bitmap.asImageBitmap()
  }.getOrNull()

/**
 * Decodes a QR payload from a gallery image URI (zero-permission Android Photo Picker friendly).
 */
fun decodeQrFromImageUri(context: Context, uri: Uri): String? =
  runCatching {
    context.contentResolver.openInputStream(uri)?.use { stream ->
      val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
      val rawBitmap = BitmapFactory.decodeStream(stream, null, opts) ?: return@use null
      val scaled =
        if (rawBitmap.width > 1200 || rawBitmap.height > 1200) {
          val ratio = minOf(1200f / rawBitmap.width, 1200f / rawBitmap.height)
          Bitmap.createScaledBitmap(
            rawBitmap,
            (rawBitmap.width * ratio).toInt().coerceAtLeast(1),
            (rawBitmap.height * ratio).toInt().coerceAtLeast(1),
            true,
          )
        } else {
          rawBitmap
        }
      val w = scaled.width
      val h = scaled.height
      val pixels = IntArray(w * h)
      scaled.getPixels(pixels, 0, w, 0, 0, w, h)
      val source = RGBLuminanceSource(w, h, pixels)
      val binary = BinaryBitmap(HybridBinarizer(source))
      val hints = mapOf(DecodeHintType.TRY_HARDER to true)
      QRCodeReader().decode(binary, hints).text
    }
  }.getOrNull()
