package com.convertx.app.presentation.components

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import androidx.core.content.FileProvider
import com.convertx.app.domain.model.Category
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

object ShareCardGenerator {

    fun generateAndShare(
        context: Context,
        fromValue: String,
        fromUnit: String,
        toValue: String,
        toUnit: String,
        category: Category,
        categoryEmoji: String
    ) {
        val bitmap = createShareCard(
            fromValue, fromUnit, toValue, toUnit, categoryEmoji
        )
        saveBitmapAndShare(context, bitmap)
    }

    private fun createShareCard(
        fromValue: String,
        fromUnit: String,
        toValue: String,
        toUnit: String,
        emoji: String
    ): Bitmap {
        val width = 1080
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background gradient
        val gradientPaint = Paint()
        val gradient = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(
                Color.parseColor("#5B4FCF"),
                Color.parseColor("#7C6FE0"),
                Color.parseColor("#00897B")
            ),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        gradientPaint.shader = gradient
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradientPaint)

        // White card in center
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 230
        }
        val cardRect = RectF(80f, 200f, 1000f, 880f)
        canvas.drawRoundRect(cardRect, 60f, 60f, cardPaint)

        // Emoji
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 120f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(emoji, width / 2f, 360f, emojiPaint)

        // From value
        val fromPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1B1F")
            textSize = 72f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(
            "$fromValue $fromUnit",
            width / 2f, 480f, fromPaint
        )

        // Arrow
        val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5B4FCF")
            textSize = 60f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("=", width / 2f, 560f, arrowPaint)

        // To value
        val toPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5B4FCF")
            textSize = 90f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(
            "$toValue $toUnit",
            width / 2f, 680f, toPaint
        )

        // Divider
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#E0E0E0")
            strokeWidth = 2f
        }
        canvas.drawLine(160f, 730f, 920f, 730f, dividerPaint)

        // Branding
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5B4FCF")
            textSize = 40f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("⚡ ConvertX", width / 2f, 820f, brandPaint)

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#79747E")
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "500+ Units • Free on Play Store",
            width / 2f, 865f, tagPaint
        )

        // Top branding strip
        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Converted with ConvertX", width / 2f, 100f, topPaint)

        return bitmap
    }

    private fun saveBitmapAndShare(context: Context, bitmap: Bitmap) {
        val fileName = "convertx_share_${System.currentTimeMillis()}.png"
        val file = File(context.cacheDir, fileName)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out this conversion! ⚡\n\nDownload ConvertX: https://play.google.com/store/apps/details?id=com.convertx.app"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }
}