package com.example.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object BarcodeGenerator {

    fun generateQrBitmap(
        content: String,
        sizePx: Int = 512,
        foregroundColor: Int = Color.parseColor("#141414"),
        backgroundColor: Int = Color.WHITE
    ): Bitmap {
        val safeContent = content.ifBlank { "Rumah Tahfizh Baitul Qur'an" }
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1
        )
        val matrix = MultiFormatWriter().encode(
            safeContent,
            BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
            hints
        )
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(x, y, if (matrix[x, y]) foregroundColor else backgroundColor)
            }
        }
        return bitmap
    }

    fun generateBirthDateBarcodeBitmap(
        birthDateCode: String,
        widthPx: Int = 540,
        heightPx: Int = 140
    ): Bitmap {
        val safeValue = birthDateCode.trim().ifBlank { "01-01-2010" }
        val barAreaHeight = (heightPx * 0.72f).toInt().coerceAtLeast(50)
        val matrix = runCatching {
            MultiFormatWriter().encode(
                safeValue,
                BarcodeFormat.CODE_128,
                widthPx,
                barAreaHeight,
                mapOf(EncodeHintType.MARGIN to 2)
            )
        }.getOrElse {
            MultiFormatWriter().encode(
                "01012010",
                BarcodeFormat.CODE_128,
                widthPx,
                barAreaHeight
            )
        }

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val black = Color.parseColor("#141414")
        for (x in 0 until widthPx) {
            for (y in 0 until barAreaHeight) {
                if (matrix[x, y]) {
                    bitmap.setPixel(x, y, black)
                }
            }
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = (heightPx * 0.20f).coerceIn(14f, 28f)
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(
            safeValue,
            widthPx / 2f,
            heightPx - (heightPx * 0.06f),
            textPaint
        )
        return bitmap
    }
}
