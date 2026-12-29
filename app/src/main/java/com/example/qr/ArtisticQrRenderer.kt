package com.example.qr

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.model.BackgroundStyle
import com.example.model.CreativeMotif
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.model.QrDesignSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Renders a real, scannable ZXing QR matrix framed inside bespoke artistic vector
 * illustrations tailored to the user's business motif and integration mode.
 * Art elements NEVER cover the QR modules or protected quiet zone.
 */
object ArtisticQrRenderer {
    suspend fun render(
        spec: QrDesignSpec,
        widthPx: Int = 900,
        heightPx: Int = 1050,
    ): Bitmap = withContext(Dispatchers.Default) {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        val scale = w / 800f

        val bgRect = RectF(0f, 0f, w, h)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (spec.backgroundStyle) {
            BackgroundStyle.GRADIENT -> {
                bgPaint.shader = LinearGradient(
                    0f, 0f, w, h,
                    spec.backgroundColor,
                    spec.cardAccentColor,
                    Shader.TileMode.CLAMP,
                )
            }
            else -> bgPaint.color = spec.backgroundColor
        }
        canvas.drawRoundRect(bgRect, 44f * scale, 44f * scale, bgPaint)

        // Optional ambient reference photo backdrop (always kept subtle so QR scans reliably)
        if (!spec.referenceImagePath.isNullOrBlank()) {
            val refBitmap = AssetStorageHelper.loadBitmapFromPath(spec.referenceImagePath, 600)
            if (refBitmap != null) {
                val alphaInt = ((spec.referenceOpacity.coerceIn(0.05f, 0.28f)) * 255).toInt()
                val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = alphaInt }
                val destRect = RectF(0f, 0f, w, h)
                val path = Path().apply { addRoundRect(destRect, 44f * scale, 44f * scale, Path.Direction.CW) }
                canvas.save()
                canvas.clipPath(path)
                val src = Rect(0, 0, refBitmap.width, refBitmap.height)
                canvas.drawBitmap(refBitmap, src, destRect, refPaint)
                canvas.restore()
                refBitmap.recycle()
            }
        }

        // Geometric background pattern
        if (spec.backgroundStyle == BackgroundStyle.PATTERN) {
            val patternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = adjustAlpha(spec.secondaryColor, 0.085f)
                style = Paint.Style.FILL
            }
            val spacing = 54f * scale
            var y = 32f * scale
            var row = 0
            while (y < h - 24f * scale) {
                var x = if (row % 2 == 0) 28f * scale else 55f * scale
                while (x < w - 24f * scale) {
                    canvas.drawCircle(x, y, 3.6f * scale, patternPaint)
                    x += spacing
                }
                y += spacing
                row++
            }
        }

        // Outer hairline studio border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = adjustAlpha(spec.secondaryColor, 0.22f)
            style = Paint.Style.STROKE
            strokeWidth = 3f * scale
        }
        canvas.drawRoundRect(
            RectF(18f * scale, 18f * scale, w - 18f * scale, h - 18f * scale),
            34f * scale,
            34f * scale,
            borderPaint,
        )

        // Subtle mode header badge (A / B / C)
        drawModeBadge(canvas, spec, scale, w)

        // Bespoke decorative vector illustration (drawn strictly behind the protected QR card)
        drawMotifArtwork(canvas, spec, w, h, scale)

        // Compute QR safe box geometry
        val qrBoxSize = when (spec.integrationMode) {
            IntegrationMode.INSIDE_SHAPE -> 430f * scale
            IntegrationMode.INTEGRATED_ART -> 448f * scale
            IntegrationMode.BRAND_IDENTITY -> 476f * scale
        }
        val qrLeft = (w - qrBoxSize) / 2f
        val qrTop = when (spec.integrationMode) {
            IntegrationMode.INSIDE_SHAPE -> 236f * scale
            IntegrationMode.INTEGRATED_ART -> 220f * scale
            IntegrationMode.BRAND_IDENTITY -> 204f * scale
        }
        val quietPad = 14f * scale
        val qrCardRect = RectF(
            qrLeft - quietPad,
            qrTop - quietPad,
            qrLeft + qrBoxSize + quietPad,
            qrTop + qrBoxSize + quietPad,
        )

        // Drop shadow under QR card for depth
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = adjustAlpha(spec.primaryColor, 0.12f)
            setShadowLayer(22f * scale, 0f, 10f * scale, adjustAlpha(spec.primaryColor, 0.18f))
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(qrCardRect, 28f * scale, 28f * scale, shadowPaint)

        // Crisp pure white protected quiet zone card (guarantees scan reliability)
        val whiteCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(qrCardRect, 28f * scale, 28f * scale, whiteCardPaint)

        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = adjustAlpha(spec.secondaryColor, 0.30f)
            style = Paint.Style.STROKE
            strokeWidth = 2.6f * scale
        }
        canvas.drawRoundRect(qrCardRect, 28f * scale, 28f * scale, cardStroke)

        // Real ZXing Matrix rendering
        val matrixData = QrMatrixGenerator.generate(spec.contentPayload, spec.errorCorrectionLevel)
        val totalModules = matrixData.size + spec.quietZoneModules * 2
        val cell = qrBoxSize / totalModules.toFloat()
        val offsetX = qrLeft + spec.quietZoneModules * cell
        val offsetY = qrTop + spec.quietZoneModules * cell

        val logoBitmap = AssetStorageHelper.loadBitmapFromPath(spec.logoPath, 320)
        val hasLogo = logoBitmap != null && spec.logoScale > 0.01f

        val modulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.primaryColor
            style = Paint.Style.FILL
        }

        for (my in 0 until matrixData.size) {
            for (mx in 0 until matrixData.size) {
                if (!matrixData.isDark(mx, my)) continue
                if (matrixData.isFinderZone(mx, my)) continue
                if (hasLogo && matrixData.isLogoZone(mx, my, spec.logoScale)) continue

                val left = offsetX + mx * cell
                val top = offsetY + my * cell
                when (spec.moduleStyle) {
                    ModuleStyle.SQUARE -> {
                        canvas.drawRect(left, top, left + cell + 0.5f, top + cell + 0.5f, modulePaint)
                    }
                    ModuleStyle.ROUNDED -> {
                        val pad = cell * 0.05f
                        canvas.drawRoundRect(
                            RectF(left + pad, top + pad, left + cell - pad, top + cell - pad),
                            cell * 0.28f,
                            cell * 0.28f,
                            modulePaint,
                        )
                    }
                    ModuleStyle.DOTS -> {
                        canvas.drawCircle(
                            left + cell / 2f,
                            top + cell / 2f,
                            cell * 0.43f,
                            modulePaint,
                        )
                    }
                    ModuleStyle.DIAMOND -> {
                        val cx = left + cell / 2f
                        val cy = top + cell / 2f
                        val d = cell * 0.48f
                        val diamond = Path().apply {
                            moveTo(cx, cy - d)
                            lineTo(cx + d, cy)
                            lineTo(cx, cy + d)
                            lineTo(cx - d, cy)
                            close()
                        }
                        canvas.drawPath(diamond, modulePaint)
                    }
                }
            }
        }

        // Crisp stylized Finder Eyes (exact 7-5-3 proportion for universal camera compatibility)
        val finders = listOf(0 to 0, (matrixData.size - 7) to 0, 0 to (matrixData.size - 7))
        val eyeOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.primaryColor }
        val eyeWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val eyeCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = spec.secondaryColor }

        for ((fx, fy) in finders) {
            val x = offsetX + fx * cell
            val y = offsetY + fy * cell
            val outerR = if (spec.moduleStyle == ModuleStyle.SQUARE) 0f else cell * 1.45f
            val innerR = if (spec.moduleStyle == ModuleStyle.SQUARE) 0f else cell * 0.8f
            canvas.drawRoundRect(RectF(x, y, x + cell * 7f, y + cell * 7f), outerR, outerR, eyeOuterPaint)
            canvas.drawRoundRect(
                RectF(x + cell, y + cell, x + cell * 6f, y + cell * 6f),
                outerR * 0.65f,
                outerR * 0.65f,
                eyeWhitePaint,
            )
            canvas.drawRoundRect(
                RectF(x + cell * 2f, y + cell * 2f, x + cell * 5f, y + cell * 5f),
                innerR,
                innerR,
                eyeCenterPaint,
            )
        }

        // Optional Logo Medallion inside center safe zone
        if (hasLogo && logoBitmap != null) {
            val centerX = qrLeft + qrBoxSize / 2f
            val centerY = qrTop + qrBoxSize / 2f
            val logoDiameter = qrBoxSize * spec.logoScale.coerceIn(0.08f, 0.22f)
            val haloRadius = logoDiameter / 2f + 10f * scale

            canvas.drawCircle(centerX, centerY, haloRadius, whiteCardPaint)
            val haloStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = adjustAlpha(spec.secondaryColor, 0.55f)
                style = Paint.Style.STROKE
                strokeWidth = 3f * scale
            }
            canvas.drawCircle(centerX, centerY, haloRadius, haloStroke)

            val circularLogo = cropCenterCircle(logoBitmap, logoDiameter.toInt().coerceAtLeast(16))
            canvas.drawBitmap(
                circularLogo,
                centerX - circularLogo.width / 2f,
                centerY - circularLogo.height / 2f,
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
            )
            circularLogo.recycle()
            logoBitmap.recycle()
        } else {
            logoBitmap?.recycle()
        }

        // Footer Identity Typography
        drawFooterLabels(canvas, spec, qrCardRect.bottom, w, h, scale)

        bitmap
    }

    private fun drawModeBadge(canvas: Canvas, spec: QrDesignSpec, scale: Float, w: Float) {
        val pillWidth = 230f * scale
        val pillHeight = 42f * scale
        val left = (w - pillWidth) / 2f
        val top = 46f * scale
        val rect = RectF(left, top, left + pillWidth, top + pillHeight)
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = adjustAlpha(spec.secondaryColor, 0.14f)
        }
        canvas.drawRoundRect(rect, 21f * scale, 21f * scale, pillBg)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.secondaryColor
            textSize = 18f * scale
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val label = "${spec.integrationMode.code} • ${spec.motif.labelAr}"
        canvas.drawText(label, w / 2f, top + 28f * scale, textPaint)
    }

    private fun drawMotifArtwork(
        canvas: Canvas,
        spec: QrDesignSpec,
        w: Float,
        h: Float,
        scale: Float,
    ) {
        val p = spec.primaryColor
        val s = spec.secondaryColor
        val a = spec.cardAccentColor
        val fillPrimary = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(p, 0.14f) }
        val fillSecondary = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(s, 0.18f) }
        val fillAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(a, 0.85f) }
        val strokeSecondary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = adjustAlpha(s, 0.65f)
            style = Paint.Style.STROKE
            strokeWidth = 9f * scale
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val strokePrimary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = adjustAlpha(p, 0.28f)
            style = Paint.Style.STROKE
            strokeWidth = 6f * scale
            strokeCap = Paint.Cap.ROUND
        }

        when (spec.motif) {
            CreativeMotif.TOWER -> {
                // Architectural skyline & sleek luxury residential tower crown
                val leftTower = Path().apply {
                    moveTo(70f * scale, 700f * scale)
                    lineTo(70f * scale, 220f * scale)
                    lineTo(148f * scale, 145f * scale)
                    lineTo(226f * scale, 220f * scale)
                    lineTo(226f * scale, 700f * scale)
                    close()
                }
                val rightTower = Path().apply {
                    moveTo(w - 226f * scale, 700f * scale)
                    lineTo(w - 226f * scale, 200f * scale)
                    lineTo(w - 148f * scale, 125f * scale)
                    lineTo(w - 70f * scale, 200f * scale)
                    lineTo(w - 70f * scale, 700f * scale)
                    close()
                }
                canvas.drawPath(leftTower, fillSecondary)
                canvas.drawPath(rightTower, fillPrimary)

                val crown = Path().apply {
                    moveTo(230f * scale, 196f * scale)
                    lineTo(w / 2f, 108f * scale)
                    lineTo(w - 230f * scale, 196f * scale)
                }
                canvas.drawPath(crown, strokeSecondary)

                // Lit architectural windows
                val winPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(Color.WHITE, 0.72f) }
                for (row in 0..5) {
                    val wy = (260f + row * 62f) * scale
                    canvas.drawRoundRect(RectF(100f * scale, wy, 130f * scale, wy + 34f * scale), 5f * scale, 5f * scale, winPaint)
                    canvas.drawRoundRect(RectF(146f * scale, wy, 176f * scale, wy + 34f * scale), 5f * scale, 5f * scale, winPaint)
                    canvas.drawRoundRect(RectF(w - 176f * scale, wy - 14f * scale, w - 146f * scale, wy + 20f * scale), 5f * scale, 5f * scale, winPaint)
                    canvas.drawRoundRect(RectF(w - 130f * scale, wy - 14f * scale, w - 100f * scale, wy + 20f * scale), 5f * scale, 5f * scale, winPaint)
                }
                // Ground horizon accent
                canvas.drawLine(64f * scale, 728f * scale, w - 64f * scale, 728f * scale, strokePrimary)
            }
            CreativeMotif.TOOTH -> {
                // Sculpted modern dental tooth frame around QR code
                val toothPath = Path().apply {
                    moveTo(230f * scale, 142f * scale)
                    cubicTo(155f * scale, 142f * scale, 104f * scale, 210f * scale, 122f * scale, 315f * scale)
                    cubicTo(142f * scale, 435f * scale, 126f * scale, 575f * scale, 172f * scale, 690f * scale)
                    cubicTo(205f * scale, 755f * scale, 270f * scale, 750f * scale, 314f * scale, 702f * scale)
                    lineTo(w / 2f, 668f * scale)
                    lineTo(w - 314f * scale, 702f * scale)
                    cubicTo(w - 270f * scale, 750f * scale, w - 205f * scale, 755f * scale, w - 172f * scale, 690f * scale)
                    cubicTo(w - 126f * scale, 575f * scale, w - 142f * scale, 435f * scale, w - 122f * scale, 315f * scale)
                    cubicTo(w - 104f * scale, 210f * scale, w - 155f * scale, 142f * scale, w - 230f * scale, 142f * scale)
                    cubicTo(w - 310f * scale, 142f * scale, w / 2f + 40f * scale, 170f * scale, w / 2f, 182f * scale)
                    cubicTo(w / 2f - 40f * scale, 170f * scale, 310f * scale, 142f * scale, 230f * scale, 142f * scale)
                    close()
                }
                canvas.drawPath(toothPath, fillAccent)
                canvas.drawPath(toothPath, strokeSecondary)
                // Clinical sparkle accents
                drawSparkle(canvas, 146f * scale, 152f * scale, 20f * scale, s)
                drawSparkle(canvas, w - 146f * scale, 170f * scale, 16f * scale, s)
            }
            CreativeMotif.HOSPITAL -> {
                // Modern hospital wing & medical cross crest
                canvas.drawRoundRect(
                    RectF(96f * scale, 168f * scale, w - 96f * scale, 718f * scale),
                    36f * scale,
                    36f * scale,
                    fillAccent,
                )
                canvas.drawRoundRect(
                    RectF(96f * scale, 168f * scale, w - 96f * scale, 718f * scale),
                    36f * scale,
                    36f * scale,
                    strokeSecondary,
                )
                // Clean medical cross emblem above QR
                val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s }
                val cx = w / 2f
                val cy = 148f * scale
                canvas.drawCircle(cx, cy, 44f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                canvas.drawRoundRect(RectF(cx - 10f * scale, cy - 28f * scale, cx + 10f * scale, cy + 28f * scale), 5f * scale, 5f * scale, crossPaint)
                canvas.drawRoundRect(RectF(cx - 28f * scale, cy - 10f * scale, cx + 28f * scale, cy + 10f * scale), 5f * scale, 5f * scale, crossPaint)
                // Subtle heartbeat pulse line on footer wings
                val pulse = Path().apply {
                    moveTo(76f * scale, 725f * scale)
                    lineTo(155f * scale, 725f * scale)
                    lineTo(175f * scale, 695f * scale)
                    lineTo(195f * scale, 750f * scale)
                    lineTo(215f * scale, 725f * scale)
                }
                canvas.drawPath(pulse, strokePrimary)
            }
            CreativeMotif.SPORTS_CAR -> {
                // Aerodynamic sports car silhouette & speed streaks
                val roof = Path().apply {
                    moveTo(64f * scale, 198f * scale)
                    lineTo(220f * scale, 120f * scale)
                    lineTo(w - 220f * scale, 120f * scale)
                    lineTo(w - 64f * scale, 198f * scale)
                }
                canvas.drawPath(roof, strokeSecondary)

                val lowerAero = Path().apply {
                    moveTo(62f * scale, 650f * scale)
                    lineTo(170f * scale, 722f * scale)
                    lineTo(w - 170f * scale, 722f * scale)
                    lineTo(w - 62f * scale, 650f * scale)
                }
                canvas.drawPath(lowerAero, strokePrimary)

                // Dynamic side speed stripes
                for (i in 0..2) {
                    val y = (275f + i * 38f) * scale
                    canvas.drawLine(46f * scale, y, 132f * scale, y - 16f * scale, strokeSecondary.apply { strokeWidth = (7 - i) * scale })
                    canvas.drawLine(w - 132f * scale, y - 16f * scale, w - 46f * scale, y, strokeSecondary)
                }
                // Wheel ring accents
                canvas.drawCircle(132f * scale, 206f * scale, 22f * scale, fillSecondary)
                canvas.drawCircle(w - 132f * scale, 206f * scale, 22f * scale, fillSecondary)
            }
            CreativeMotif.ROSE -> {
                // Soft layered botanical rose petals & green leaves framing QR
                val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(s, 0.24f) }
                val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(p, 0.16f) }
                val petalCore = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(p, 0.28f) }

                canvas.drawCircle(145f * scale, 190f * scale, 86f * scale, petalPaint)
                canvas.drawCircle(w - 145f * scale, 190f * scale, 86f * scale, leafPaint)
                canvas.drawCircle(145f * scale, 655f * scale, 88f * scale, leafPaint)
                canvas.drawCircle(w - 145f * scale, 655f * scale, 88f * scale, petalPaint)

                // Crown rose blossom centered above QR
                val rcx = w / 2f
                val rcy = 148f * scale
                for (k in 0..4) {
                    val angle = Math.toRadians((k * 72).toDouble())
                    val px = rcx + (24f * scale * kotlin.math.cos(angle)).toFloat()
                    val py = rcy + (20f * scale * kotlin.math.sin(angle)).toFloat()
                    canvas.drawCircle(px, py, 24f * scale, petalCore)
                }
                canvas.drawCircle(rcx, rcy, 15f * scale, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s })
            }
            CreativeMotif.SCALES -> {
                // Classical legal balance scales & formal architectural frame
                val cx = w / 2f
                canvas.drawLine(cx, 108f * scale, cx, 198f * scale, strokeSecondary)
                canvas.drawLine(210f * scale, 146f * scale, w - 210f * scale, 146f * scale, strokeSecondary)
                canvas.drawCircle(210f * scale, 174f * scale, 22f * scale, strokePrimary)
                canvas.drawCircle(w - 210f * scale, 174f * scale, 22f * scale, strokePrimary)
                canvas.drawRoundRect(
                    RectF(104f * scale, 192f * scale, w - 104f * scale, 720f * scale),
                    30f * scale,
                    30f * scale,
                    strokePrimary,
                )
            }
            CreativeMotif.COMPASS -> {
                // Travel compass dashed orbit & north arrow
                val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = adjustAlpha(s, 0.45f)
                    style = Paint.Style.STROKE
                    strokeWidth = 5f * scale
                    pathEffect = DashPathEffect(floatArrayOf(18f * scale, 12f * scale), 0f)
                }
                canvas.drawCircle(w / 2f, 456f * scale, 326f * scale, dashPaint)
                val arrow = Path().apply {
                    moveTo(w / 2f, 100f * scale)
                    lineTo(w / 2f + 26f * scale, 172f * scale)
                    lineTo(w / 2f, 156f * scale)
                    lineTo(w / 2f - 26f * scale, 172f * scale)
                    close()
                }
                canvas.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s })
            }
            CreativeMotif.COFFEE -> {
                // Warm aromatic coffee steam curves & cozy cafe rounded frame
                for (dx in listOf(-64f, 0f, 64f)) {
                    val steam = Path().apply {
                        val x = w / 2f + dx * scale
                        moveTo(x, 184f * scale)
                        cubicTo(x - 24f * scale, 150f * scale, x + 24f * scale, 126f * scale, x, 104f * scale)
                    }
                    canvas.drawPath(steam, strokeSecondary)
                }
                canvas.drawRoundRect(
                    RectF(108f * scale, 194f * scale, w - 108f * scale, 718f * scale),
                    56f * scale,
                    56f * scale,
                    fillAccent,
                )
                // Cup handle accent on right side
                val handle = RectF(w - 134f * scale, 360f * scale, w - 58f * scale, 515f * scale)
                canvas.drawArc(handle, -90f, 180f, false, strokeSecondary)
            }
            CreativeMotif.TECH_CIRCUIT -> {
                // Subtle circuit board nodes around corners
                val nodePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s }
                val lines = listOf(
                    floatArrayOf(64f, 240f, 160f, 240f),
                    floatArrayOf(64f, 290f, 140f, 290f),
                    floatArrayOf(w / scale - 160f, 240f, w / scale - 64f, 240f),
                    floatArrayOf(w / scale - 140f, 290f, w / scale - 64f, 290f),
                    floatArrayOf(64f, 610f, 160f, 610f),
                    floatArrayOf(w / scale - 160f, 610f, w / scale - 64f, 610f),
                )
                lines.forEach { l ->
                    canvas.drawLine(l[0] * scale, l[1] * scale, l[2] * scale, l[3] * scale, strokePrimary)
                    canvas.drawCircle(l[0] * scale, l[1] * scale, 9f * scale, nodePaint)
                }
            }
            CreativeMotif.ARABESQUE -> {
                // Elegant rotated double-square geometric arabesque frame
                canvas.save()
                canvas.rotate(45f, w / 2f, 456f * scale)
                val diamond = RectF(
                    w / 2f - 270f * scale,
                    456f * scale - 270f * scale,
                    w / 2f + 270f * scale,
                    456f * scale + 270f * scale,
                )
                canvas.drawRoundRect(diamond, 40f * scale, 40f * scale, fillSecondary)
                canvas.drawRoundRect(diamond, 40f * scale, 40f * scale, strokePrimary)
                canvas.restore()
            }
            CreativeMotif.CUSTOM_GEOMETRIC -> {
                // Bespoke luxury studio corner brackets & diamond crest
                val pad = 104f * scale
                val rect = RectF(pad, 178f * scale, w - pad, 720f * scale)
                canvas.drawRoundRect(rect, 48f * scale, 48f * scale, strokeSecondary)
                val crest = Path().apply {
                    moveTo(w / 2f, 108f * scale)
                    lineTo(w / 2f + 36f * scale, 146f * scale)
                    lineTo(w / 2f, 184f * scale)
                    lineTo(w / 2f - 36f * scale, 146f * scale)
                    close()
                }
                canvas.drawPath(crest, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = adjustAlpha(s, 0.72f) })
                drawSparkle(canvas, 130f * scale, 146f * scale, 18f * scale, s)
                drawSparkle(canvas, w - 130f * scale, 146f * scale, 18f * scale, p)
            }
        }
    }

    private fun drawFooterLabels(
        canvas: Canvas,
        spec: QrDesignSpec,
        cardBottom: Float,
        w: Float,
        h: Float,
        scale: Float,
    ) {
        val title = spec.businessName.ifBlank { spec.titleAr }.take(28)
        val urlText = spec.contentPayload.take(44)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.primaryColor
            textSize = 36f * scale
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = spec.secondaryColor
            textSize = 21f * scale
            textAlign = Paint.Align.CENTER
            typeface = Typeface.MONOSPACE
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = adjustAlpha(spec.primaryColor, 0.45f)
            textSize = 17f * scale
            textAlign = Paint.Align.CENTER
        }

        val yTitle = (cardBottom + 78f * scale).coerceAtMost(h - 140f * scale)
        canvas.drawText(title, w / 2f, yTitle, titlePaint)
        canvas.drawText(urlText, w / 2f, yTitle + 46f * scale, subtitlePaint)
        canvas.drawText("QR ART AI • استوديو مجاني متجه قابل للمسح", w / 2f, h - 46f * scale, brandPaint)
    }

    private fun drawSparkle(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val path = Path().apply {
            moveTo(cx, cy - r)
            quadTo(cx, cy, cx + r, cy)
            quadTo(cx, cy, cx, cy + r)
            quadTo(cx, cy, cx - r, cy)
            quadTo(cx, cy, cx, cy - r)
            close()
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun cropCenterCircle(src: Bitmap, diameter: Int): Bitmap {
        val scaled = Bitmap.createScaledBitmap(src, diameter, diameter, true)
        val output = Bitmap.createBitmap(diameter, diameter, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val r = diameter / 2f
        canvas.drawCircle(r, r, r, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, 0f, 0f, paint)
        if (scaled !== src) scaled.recycle()
        return output
    }

    private fun adjustAlpha(color: Int, factor: Float): Int {
        val alpha = (Color.alpha(color) * factor).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
