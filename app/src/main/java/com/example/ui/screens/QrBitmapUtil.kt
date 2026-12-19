package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Generates a real, scannable QR code bitmap using ZXing (ErrorCorrectionLevel.H)
 * with a crisp centered CoinPay emblem badge so UPI apps (GPay/PhonePe/Paytm/BHIM)
 * scan it reliably.
 */
fun generateCoinPayQrBitmap(
    payload: String,
    sizePx: Int = 720,
    showCenterBadge: Boolean = true
): Bitmap {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
        EncodeHintType.MARGIN to 1,
        EncodeHintType.CHARACTER_SET to "UTF-8"
    )
    val matrix = QRCodeWriter().encode(payload.ifBlank { "coinpay://pay" }, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(sizePx * sizePx)
    for (y in 0 until sizePx) {
        val offset = y * sizePx
        for (x in 0 until sizePx) {
            pixels[offset + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
        }
    }
    bitmap.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)

    if (showCenterBadge) {
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f
        val boxHalf = sizePx * 0.115f
        val outerRect = RectF(center - boxHalf, center - boxHalf, center + boxHalf, center + boxHalf)
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(outerRect, sizePx * 0.03f, sizePx * 0.03f, whitePaint)

        val innerHalf = boxHalf * 0.78f
        val innerRect = RectF(center - innerHalf, center - innerHalf, center + innerHalf, center + innerHalf)
        val emeraldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00B86B") }
        canvas.drawRoundRect(innerRect, sizePx * 0.025f, sizePx * 0.025f, emeraldPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = innerHalf * 1.02f
            isFakeBoldText = true
        }
        val textY = center - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText("CP", center, textY, textPaint)
    }

    return bitmap
}

/**
 * Saves the QR card PNG directly to Pictures/CoinPay using MediaStore
 * (zero storage permissions required on Android 10+).
 */
fun saveQrBitmapToGallery(
    context: Context,
    bitmap: Bitmap,
    fileNamePrefix: String = "CoinPay_QR"
): Uri? {
    return try {
        val resolver = context.contentResolver
        val fileName = "${fileNamePrefix}_${System.currentTimeMillis()}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/CoinPay")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return null
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        Toast.makeText(context, "QR saved to Pictures/CoinPay", Toast.LENGTH_SHORT).show()
        uri
    } catch (_: Exception) {
        Toast.makeText(context, "Could not save QR image", Toast.LENGTH_SHORT).show()
        null
    }
}

fun shareQrDetails(
    context: Context,
    bitmap: Bitmap?,
    displayName: String,
    upiId: String,
    payLink: String
) {
    val shareText = buildString {
        append("Pay $displayName on CoinPay")
        if (upiId.isNotBlank()) append("\nUPI ID: $upiId")
        append("\n$payLink")
    }
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && bitmap != null) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "CoinPay_Share_QR_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/CoinPay")
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share CoinPay QR"))
                return
            }
        }
    } catch (_: Exception) {
        // Fallback to plain text share below
    }
    val textIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(textIntent, "Share CoinPay UPI"))
}
