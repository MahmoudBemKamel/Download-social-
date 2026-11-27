package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.LogoSettings
import com.example.data.model.LogoStyle

object BinKamelLogoRenderer {

    fun renderLogoBitmap(
        context: Context,
        settings: LogoSettings,
        width: Int = 640,
        height: Int = 220
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.TRANSPARENT)

        val cairoTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.cairo)
        }.getOrNull() ?: Typeface.DEFAULT_BOLD

        val boldArabicTypeface = Typeface.create(cairoTypeface, Typeface.BOLD)
        val regularTypeface = Typeface.create(cairoTypeface, Typeface.NORMAL)

        val goldLight = Color.parseColor("#FFF4C2")
        val goldMid = Color.parseColor("#D4AF37")
        val goldDeep = Color.parseColor("#9E7716")
        val ivoryColor = Color.parseColor("#F8FAFC")
        val obsidianBackdrop = Color.parseColor("#D90D1218")
        val shadowColor = Color.parseColor("#99000000")

        val isRoyalBadge = settings.style == LogoStyle.ROYAL_BADGE
        val isPureIvory = settings.style == LogoStyle.PURE_IVORY

        // Optional royal frosted badge background
        if (isRoyalBadge) {
            val badgeRect = RectF(10f, 14f, width - 10f, height - 14f)
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = obsidianBackdrop
            }
            canvas.drawRoundRect(badgeRect, 42f, 42f, bgPaint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(goldLight, goldMid, goldDeep),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(badgeRect, 42f, 42f, borderPaint)
        }

        // Draw stylized geometric falcon-wing + play-triangle emblem on the left
        val emblemCenterX = 112f
        val emblemCenterY = height / 2f

        val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            if (isPureIvory) {
                color = ivoryColor
            } else {
                shader = LinearGradient(
                    emblemCenterX - 55f, emblemCenterY - 60f,
                    emblemCenterX + 60f, emblemCenterY + 60f,
                    intArrayOf(goldLight, goldMid, goldDeep),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            if (!isRoyalBadge) {
                setShadowLayer(8f, 0f, 3f, shadowColor)
            }
        }

        // Outer diamond ring frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4.5f
            if (isPureIvory) {
                color = Color.argb(210, 248, 250, 252)
            } else {
                shader = LinearGradient(
                    emblemCenterX - 64f, emblemCenterY - 64f,
                    emblemCenterX + 64f, emblemCenterY + 64f,
                    intArrayOf(goldLight, goldMid, goldDeep),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
        }
        val framePath = Path().apply {
            moveTo(emblemCenterX, emblemCenterY - 68f)
            lineTo(emblemCenterX + 68f, emblemCenterY)
            lineTo(emblemCenterX, emblemCenterY + 68f)
            lineTo(emblemCenterX - 68f, emblemCenterY)
            close()
        }
        canvas.drawPath(framePath, framePaint)

        // Inner stylized wing + play chevron motif
        val wingPath = Path().apply {
            // Sweeping falcon wing crest
            moveTo(emblemCenterX - 38f, emblemCenterY - 30f)
            cubicTo(
                emblemCenterX - 10f, emblemCenterY - 46f,
                emblemCenterX + 22f, emblemCenterY - 26f,
                emblemCenterX + 42f, emblemCenterY
            )
            cubicTo(
                emblemCenterX + 18f, emblemCenterY + 24f,
                emblemCenterX - 12f, emblemCenterY + 42f,
                emblemCenterX - 38f, emblemCenterY + 30f
            )
            lineTo(emblemCenterX - 16f, emblemCenterY)
            close()
        }
        canvas.drawPath(wingPath, crestPaint)

        // Crisp inner play-accent notch
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (isRoyalBadge) Color.parseColor("#0D1218") else Color.argb(230, 15, 20, 28)
        }
        val innerCut = Path().apply {
            moveTo(emblemCenterX - 8f, emblemCenterY - 14f)
            lineTo(emblemCenterX + 18f, emblemCenterY)
            lineTo(emblemCenterX - 8f, emblemCenterY + 14f)
            close()
        }
        canvas.drawPath(innerCut, accentPaint)

        // Arabic Title: "بن كامل"
        val titleX = 396f
        val titleY = if (settings.showTagline) 114f else 132f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldArabicTypeface
            textSize = 84f
            textAlign = Paint.Align.CENTER
            if (isPureIvory) {
                color = ivoryColor
            } else {
                shader = LinearGradient(
                    220f, 30f, 560f, 140f,
                    intArrayOf(goldLight, goldMid, goldLight),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            if (!isRoyalBadge) {
                setShadowLayer(10f, 0f, 3f, shadowColor)
            }
        }
        canvas.drawText("بن كامل", titleX, titleY, titlePaint)

        if (settings.showTagline) {
            // Delicate divider rule
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeWidth = 2f
                color = if (isPureIvory) Color.argb(140, 248, 250, 252) else Color.argb(170, 212, 175, 55)
            }
            canvas.drawLine(235f, 136f, 558f, 136f, linePaint)

            val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = regularTypeface
                textSize = 24f
                letterSpacing = 0.28f
                textAlign = Paint.Align.CENTER
                color = if (isPureIvory) Color.argb(220, 248, 250, 252) else ivoryColor
                if (!isRoyalBadge) {
                    setShadowLayer(6f, 0f, 2f, shadowColor)
                }
            }
            canvas.drawText("BIN KAMEL • STUDIO", titleX, 172f, taglinePaint)
        }

        return bitmap
    }
}
