/*
 * My Painter: A graphic design and image manipulation application for Android.
 * Copyright (C) 2026 Yasin Adnan
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.yasin.mypainter.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object TemplateBitmapRenderer {

    private const val EMERALD = 0xFF0F6B5C.toInt()
    private const val EMERALD_DARK = 0xFF073B33.toInt()
    private const val EMERALD_NIGHT = 0xFF05241F.toInt()
    private const val EMERALD_SOFT = 0xFFD5EDE7.toInt()
    private const val GOLD = 0xFFD9A62E.toInt()
    private const val GOLD_LIGHT = 0xFFF3D57C.toInt()
    private const val IVORY = 0xFFFAF6EE.toInt()
    private const val CHARCOAL = 0xFF161C1B.toInt()

    fun render(
        template: StarterTemplate,
        useBengali: Boolean,
        targetWidth: Int = template.width,
        targetHeight: Int = template.height
    ): Bitmap {
        val w = targetWidth.coerceAtLeast(64)
        val h = targetHeight.coerceAtLeast(64)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val headline = if (useBengali) template.headlineBn else template.headlineEn
        val subtitle = if (useBengali) template.subtitleBn else template.subtitleEn

        when (template.style) {
            TemplateStyle.EID_ARCH -> drawEidArch(canvas, w, h, headline, subtitle)
            TemplateStyle.RAMADAN_LANTERN -> drawRamadanLantern(canvas, w, h, headline, subtitle)
            TemplateStyle.JUMUAH_IVORY -> drawJumuahIvory(canvas, w, h, headline, subtitle)
            TemplateStyle.GREETING_RIBBON -> drawGreetingRibbon(canvas, w, h, headline, subtitle)
            TemplateStyle.SALE_POSTER -> drawSalePoster(canvas, w, h, headline, subtitle)
            TemplateStyle.YOUTUBE_THUMB -> drawYoutubeThumb(canvas, w, h, headline, subtitle)
            TemplateStyle.MINIMAL_QUOTE -> drawMinimalQuote(canvas, w, h, headline, subtitle)
            TemplateStyle.EVENT_BANNER -> drawEventBanner(canvas, w, h, headline, subtitle)
        }
        return bitmap
    }

    private fun drawEidArch(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        fillVerticalGradient(c, w, h, EMERALD, EMERALD_NIGHT)
        val pad = w * 0.07f
        drawPointedArchFrame(c, pad, pad, w - pad, h - pad, GOLD, w * 0.008f)
        drawPointedArchFrame(c, pad * 1.45f, pad * 1.45f, w - pad * 1.45f, h - pad * 1.45f, GOLD_LIGHT, w * 0.003f)
        drawCrescent(c, w * 0.5f, h * 0.27f, w * 0.095f, GOLD_LIGHT, EMERALD_DARK)
        drawStar(c, w * 0.63f, h * 0.22f, w * 0.022f, GOLD_LIGHT)
        drawStar(c, w * 0.35f, h * 0.25f, w * 0.015f, GOLD)
        drawCenteredText(c, title, w * 0.5f, h * 0.54f, w * 0.095f, GOLD_LIGHT, bold = true)
        drawDividerLine(c, w * 0.5f, h * 0.60f, w * 0.28f, GOLD)
        drawCenteredText(c, subtitle, w * 0.5f, h * 0.67f, w * 0.042f, Color.WHITE, bold = false)
    }

    private fun drawRamadanLantern(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        fillVerticalGradient(c, w, h, EMERALD_DARK, EMERALD_NIGHT)
        drawDoubleBorder(c, w, h, GOLD, w * 0.06f)
        drawLantern(c, w * 0.22f, h * 0.06f, w * 0.055f, h * 0.22f)
        drawLantern(c, w * 0.78f, h * 0.06f, w * 0.055f, h * 0.22f)
        drawCrescent(c, w * 0.5f, h * 0.26f, w * 0.085f, GOLD_LIGHT, EMERALD_DARK)
        drawStar(c, w * 0.61f, h * 0.21f, w * 0.02f, GOLD_LIGHT)
        drawCenteredText(c, title, w * 0.5f, h * 0.56f, w * 0.088f, GOLD_LIGHT, bold = true)
        drawDividerLine(c, w * 0.5f, h * 0.63f, w * 0.32f, GOLD)
        drawCenteredText(c, subtitle, w * 0.5f, h * 0.71f, w * 0.042f, EMERALD_SOFT, bold = false)
    }

    private fun drawJumuahIvory(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        c.drawColor(IVORY)
        val pad = w * 0.07f
        drawDoubleBorder(c, w, h, EMERALD, pad)
        drawCornerDiamonds(c, w, h, pad * 1.35f, w * 0.022f, GOLD)
        drawPointedArchFrame(c, w * 0.16f, h * 0.14f, w * 0.84f, h * 0.86f, GOLD, w * 0.005f)
        drawStar(c, w * 0.5f, h * 0.29f, w * 0.036f, EMERALD)
        drawCenteredText(c, title, w * 0.5f, h * 0.52f, w * 0.088f, EMERALD_DARK, bold = true)
        drawDividerLine(c, w * 0.5f, h * 0.59f, w * 0.26f, GOLD)
        drawCenteredText(c, subtitle, w * 0.5f, h * 0.67f, w * 0.042f, EMERALD, bold = false)
    }

    private fun drawGreetingRibbon(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        fillVerticalGradient(c, w, h, EMERALD_SOFT, IVORY)
        val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = EMERALD }
        c.drawRect(0f, 0f, w.toFloat(), h * 0.18f, ribbonPaint)
        c.drawRect(0f, h * 0.88f, w.toFloat(), h.toFloat(), ribbonPaint)

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD }
        c.drawRect(0f, h * 0.18f, w.toFloat(), h * 0.195f, accentPaint)
        c.drawRect(0f, h * 0.865f, w.toFloat(), h * 0.88f, accentPaint)

        val cardRect = RectF(w * 0.1f, h * 0.27f, w * 0.9f, h * 0.77f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        c.drawRoundRect(cardRect, w * 0.04f, w * 0.04f, cardPaint)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            style = Paint.Style.STROKE
            strokeWidth = w * 0.006f
        }
        c.drawRoundRect(cardRect, w * 0.04f, w * 0.04f, strokePaint)

        drawStar(c, w * 0.5f, h * 0.37f, w * 0.032f, GOLD)
        drawCenteredText(c, title, w * 0.5f, h * 0.52f, w * 0.082f, EMERALD_DARK, bold = true)
        drawDividerLine(c, w * 0.5f, h * 0.58f, w * 0.24f, GOLD)
        drawCenteredText(c, subtitle, w * 0.5f, h * 0.65f, w * 0.038f, EMERALD, bold = false)
    }

    private fun drawSalePoster(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        fillVerticalGradient(c, w, h, EMERALD, EMERALD_DARK)
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(35, 255, 255, 255)
        }
        c.drawCircle(w * 0.88f, h * 0.16f, w * 0.24f, circlePaint)
        c.drawCircle(w * 0.12f, h * 0.86f, w * 0.20f, circlePaint)

        val badgeRect = RectF(w * 0.16f, h * 0.26f, w * 0.84f, h * 0.54f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD }
        c.drawRoundRect(badgeRect, w * 0.04f, w * 0.04f, badgePaint)

        drawCenteredText(c, title, w * 0.5f, h * 0.43f, w * 0.095f, CHARCOAL, bold = true)
        drawCenteredText(c, subtitle, w * 0.5f, h * 0.68f, w * 0.046f, Color.WHITE, bold = true)
        drawDoubleBorder(c, w, h, GOLD_LIGHT, w * 0.045f)
    }

    private fun drawYoutubeThumb(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        fillVerticalGradient(c, w, h, CHARCOAL, EMERALD_NIGHT)
        val slash = Path().apply {
            moveTo(w * 0.58f, 0f)
            lineTo(w.toFloat(), 0f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(w * 0.44f, h.toFloat())
            close()
        }
        val slashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = EMERALD }
        c.drawPath(slash, slashPaint)

        val stripe = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            strokeWidth = h * 0.025f
        }
        c.drawLine(w * 0.58f, 0f, w * 0.44f, h.toFloat(), stripe)

        val pillRect = RectF(w * 0.06f, h * 0.20f, w * 0.48f, h * 0.38f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD }
        c.drawRoundRect(pillRect, h * 0.04f, h * 0.04f, pillPaint)

        drawCenteredText(c, title, w * 0.27f, h * 0.32f, h * 0.085f, CHARCOAL, bold = true)
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = h * 0.095f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.LEFT
        }
        c.drawText(subtitle, w * 0.06f, h * 0.62f, subPaint)

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD_LIGHT
            style = Paint.Style.STROKE
            strokeWidth = h * 0.014f
        }
        c.drawRect(w * 0.02f, h * 0.03f, w * 0.98f, h * 0.97f, framePaint)
    }

    private fun drawMinimalQuote(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        c.drawColor(IVORY)
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = EMERALD }
        c.drawRoundRect(RectF(w * 0.12f, h * 0.22f, w * 0.145f, h * 0.78f), w * 0.01f, w * 0.01f, barPaint)
        drawDoubleBorder(c, w, h, GOLD, w * 0.055f)

        val quoteMark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            textSize = w * 0.18f
            typeface = Typeface.SERIF
        }
        c.drawText("“", w * 0.19f, h * 0.36f, quoteMark)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = EMERALD_DARK
            textSize = w * 0.082f
            typeface = Typeface.DEFAULT_BOLD
        }
        c.drawText(title, w * 0.20f, h * 0.50f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CHARCOAL
            textSize = w * 0.044f
        }
        c.drawText(subtitle, w * 0.20f, h * 0.60f, subPaint)
    }

    private fun drawEventBanner(c: Canvas, w: Int, h: Int, title: String, subtitle: String) {
        fillVerticalGradient(c, w, h, EMERALD_DARK, EMERALD)
        val pad = h * 0.10f
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            style = Paint.Style.STROKE
            strokeWidth = h * 0.012f
        }
        c.drawRoundRect(RectF(pad, pad, w - pad, h - pad), h * 0.06f, h * 0.06f, borderPaint)
        drawStar(c, w * 0.13f, h * 0.5f, h * 0.09f, GOLD_LIGHT)
        drawStar(c, w * 0.87f, h * 0.5f, h * 0.09f, GOLD_LIGHT)
        drawCenteredText(c, title, w * 0.5f, h * 0.47f, h * 0.17f, GOLD_LIGHT, bold = true)
        drawDividerLine(c, w * 0.5f, h * 0.58f, w * 0.24f, GOLD)
        drawCenteredText(c, subtitle, w * 0.5f, h * 0.74f, h * 0.085f, Color.WHITE, bold = false)
    }

    private fun fillVerticalGradient(c: Canvas, w: Int, h: Int, topColor: Int, bottomColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h.toFloat(), topColor, bottomColor, Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    }

    private fun drawDoubleBorder(c: Canvas, w: Int, h: Int, color: Int, inset: Float) {
        val outer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = min(w, h) * 0.007f
        }
        c.drawRect(inset, inset, w - inset, h - inset, outer)
        val innerInset = inset * 1.32f
        outer.strokeWidth = min(w, h) * 0.003f
        c.drawRect(innerInset, innerInset, w - innerInset, h - innerInset, outer)
    }

    private fun drawPointedArchFrame(
        c: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        color: Int,
        strokeWidth: Float
    ) {
        val midX = (left + right) * 0.5f
        val archSpringY = top + (bottom - top) * 0.22f
        val path = Path().apply {
            moveTo(left, bottom)
            lineTo(left, archSpringY)
            quadTo(left, top + (archSpringY - top) * 0.35f, midX, top)
            quadTo(right, top + (archSpringY - top) * 0.35f, right, archSpringY)
            lineTo(right, bottom)
            close()
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
        }
        c.drawPath(path, paint)
    }

    private fun drawCrescent(c: Canvas, cx: Float, cy: Float, radius: Float, fg: Int, bg: Int) {
        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fg }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg }
        c.drawCircle(cx, cy, radius, fgPaint)
        c.drawCircle(cx + radius * 0.38f, cy - radius * 0.12f, radius * 0.84f, bgPaint)
    }

    private fun drawLantern(c: Canvas, cx: Float, topY: Float, radius: Float, stringLen: Float) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GOLD
            strokeWidth = radius * 0.08f
        }
        val bodyTop = topY + stringLen * 0.55f
        c.drawLine(cx, topY, cx, bodyTop, linePaint)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD }
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GOLD_LIGHT }
        val rect = RectF(cx - radius, bodyTop, cx + radius, bodyTop + radius * 1.9f)
        c.drawRoundRect(rect, radius * 0.55f, radius * 0.55f, bodyPaint)
        c.drawCircle(cx, rect.centerY(), radius * 0.45f, glowPaint)
    }

    private fun drawStar(c: Canvas, cx: Float, cy: Float, outerR: Float, color: Int) {
        val innerR = outerR * 0.42f
        val path = Path()
        for (i in 0 until 8) {
            val angle = Math.toRadians((i * 45 - 90).toDouble())
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        c.drawPath(path, paint)
    }

    private fun drawCornerDiamonds(c: Canvas, w: Int, h: Int, inset: Float, r: Float, color: Int) {
        val corners = listOf(
            inset to inset,
            (w - inset) to inset,
            inset to (h - inset),
            (w - inset) to (h - inset)
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        for ((x, y) in corners) {
            val p = Path().apply {
                moveTo(x, y - r)
                lineTo(x + r, y)
                lineTo(x, y + r)
                lineTo(x - r, y)
                close()
            }
            c.drawPath(p, paint)
        }
    }

    private fun drawDividerLine(c: Canvas, cx: Float, y: Float, halfWidth: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = (halfWidth * 0.025f).coerceAtLeast(2f)
            strokeCap = Paint.Cap.ROUND
        }
        c.drawLine(cx - halfWidth, y, cx + halfWidth, y, paint)
    }

    private fun drawCenteredText(
        c: Canvas,
        text: String,
        cx: Float,
        baselineY: Float,
        textSize: Float,
        color: Int,
        bold: Boolean
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            textAlign = Paint.Align.CENTER
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        c.drawText(text, cx, baselineY, paint)
    }
}
