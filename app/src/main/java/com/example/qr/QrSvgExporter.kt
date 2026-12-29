package com.example.qr

import android.graphics.Color
import com.example.model.BackgroundStyle
import com.example.model.CreativeMotif
import com.example.model.IntegrationMode
import com.example.model.ModuleStyle
import com.example.model.QrDesignSpec
import java.util.Locale

/** Generates true scalable standalone SVG markup for artistic QR designs. */
object QrSvgExporter {
    fun buildSvg(spec: QrDesignSpec): String {
        val matrixData = QrMatrixGenerator.generate(spec.contentPayload, spec.errorCorrectionLevel)
        val width = 800f
        val height = 940f
        val primary = toHex(spec.primaryColor)
        val secondary = toHex(spec.secondaryColor)
        val bg = toHex(spec.backgroundColor)
        val accent = toHex(spec.cardAccentColor)

        val qrBoxSize = when (spec.integrationMode) {
            IntegrationMode.INSIDE_SHAPE -> 420f
            IntegrationMode.INTEGRATED_ART -> 440f
            IntegrationMode.BRAND_IDENTITY -> 470f
        }
        val qrLeft = (width - qrBoxSize) / 2f
        val qrTop = when (spec.integrationMode) {
            IntegrationMode.INSIDE_SHAPE -> 235f
            IntegrationMode.INTEGRATED_ART -> 215f
            IntegrationMode.BRAND_IDENTITY -> 195f
        }

        val totalModules = matrixData.size + spec.quietZoneModules * 2
        val cell = qrBoxSize / totalModules.toFloat()
        val hasLogoSpace = !spec.logoPath.isNullOrBlank() && spec.logoScale > 0.01f

        return buildString {
            appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
            appendLine("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${fmt(width)} ${fmt(height)}" width="800" height="940">""")
            appendLine("""  <defs>""")
            appendLine("""    <linearGradient id="bgGrad" x1="0" y1="0" x2="1" y2="1">""")
            appendLine("""      <stop offset="0%" stop-color="$bg"/>""")
            appendLine("""      <stop offset="100%" stop-color="$accent"/>""")
            appendLine("""    </linearGradient>""")
            appendLine("""    <linearGradient id="accentGrad" x1="0" y1="0" x2="1" y2="1">""")
            appendLine("""      <stop offset="0%" stop-color="$secondary"/>""")
            appendLine("""      <stop offset="100%" stop-color="$primary"/>""")
            appendLine("""    </linearGradient>""")
            appendLine("""  </defs>""")

            // Background card
            val bgFill = if (spec.backgroundStyle == BackgroundStyle.GRADIENT) "url(#bgGrad)" else bg
            appendLine("""  <rect x="0" y="0" width="${fmt(width)}" height="${fmt(height)}" rx="44" fill="$bgFill"/>""")
            appendLine("""  <rect x="20" y="20" width="${fmt(width - 40f)}" height="${fmt(height - 40f)}" rx="34" fill="none" stroke="$secondary" stroke-opacity="0.22" stroke-width="3"/>""")

            if (spec.backgroundStyle == BackgroundStyle.PATTERN) {
                for (row in 0..10) {
                    for (col in 0..8) {
                        val cx = 60f + col * 86f
                        val cy = 60f + row * 84f
                        appendLine("""  <circle cx="${fmt(cx)}" cy="${fmt(cy)}" r="4" fill="$secondary" fill-opacity="0.10"/>""")
                    }
                }
            }

            // Decorative vector motif layer (guaranteed behind QR quiet zone)
            appendLine(buildMotifSvg(spec.motif, spec.integrationMode, primary, secondary, accent))

            // Protected crisp white quiet zone behind real QR code
            appendLine(
                """  <rect x="${fmt(qrLeft - 14f)}" y="${fmt(qrTop - 14f)}" width="${fmt(qrBoxSize + 28f)}" height="${fmt(qrBoxSize + 28f)}" rx="28" fill="#FFFFFF" stroke="$secondary" stroke-opacity="0.28" stroke-width="3"/>"""
            )

            // Real QR data modules
            val offsetX = qrLeft + spec.quietZoneModules * cell
            val offsetY = qrTop + spec.quietZoneModules * cell

            for (y in 0 until matrixData.size) {
                for (x in 0 until matrixData.size) {
                    if (!matrixData.isDark(x, y)) continue
                    if (matrixData.isFinderZone(x, y)) continue
                    if (hasLogoSpace && matrixData.isLogoZone(x, y, spec.logoScale)) continue

                    val mx = offsetX + x * cell
                    val my = offsetY + y * cell
                    when (spec.moduleStyle) {
                        ModuleStyle.SQUARE -> {
                            appendLine("""  <rect x="${fmt(mx)}" y="${fmt(my)}" width="${fmt(cell + 0.35f)}" height="${fmt(cell + 0.35f)}" fill="$primary"/>""")
                        }
                        ModuleStyle.ROUNDED -> {
                            val r = cell * 0.28f
                            appendLine("""  <rect x="${fmt(mx + cell * 0.04f)}" y="${fmt(my + cell * 0.04f)}" width="${fmt(cell * 0.92f)}" height="${fmt(cell * 0.92f)}" rx="${fmt(r)}" fill="$primary"/>""")
                        }
                        ModuleStyle.DOTS -> {
                            val cx = mx + cell / 2f
                            val cy = my + cell / 2f
                            appendLine("""  <circle cx="${fmt(cx)}" cy="${fmt(cy)}" r="${fmt(cell * 0.43f)}" fill="$primary"/>""")
                        }
                        ModuleStyle.DIAMOND -> {
                            val cx = mx + cell / 2f
                            val cy = my + cell / 2f
                            val d = cell * 0.48f
                            appendLine("""  <polygon points="${fmt(cx)},${fmt(cy - d)} ${fmt(cx + d)},${fmt(cy)} ${fmt(cx)},${fmt(cy + d)} ${fmt(cx - d)},${fmt(cy)}" fill="$primary"/>""")
                        }
                    }
                }
            }

            // Styled Finder Eyes (strict 7x7 outer, 5x5 white, 3x3 inner proportions for 100% scannability)
            val finders = listOf(
                0 to 0,
                (matrixData.size - 7) to 0,
                0 to (matrixData.size - 7),
            )
            for ((fx, fy) in finders) {
                val x = offsetX + fx * cell
                val y = offsetY + fy * cell
                val outerR = if (spec.moduleStyle == ModuleStyle.SQUARE) 0f else cell * 1.4f
                val innerR = if (spec.moduleStyle == ModuleStyle.SQUARE) 0f else cell * 0.7f
                appendLine("""  <rect x="${fmt(x)}" y="${fmt(y)}" width="${fmt(cell * 7f)}" height="${fmt(cell * 7f)}" rx="${fmt(outerR)}" fill="$primary"/>""")
                appendLine("""  <rect x="${fmt(x + cell)}" y="${fmt(y + cell)}" width="${fmt(cell * 5f)}" height="${fmt(cell * 5f)}" rx="${fmt(outerR * 0.65f)}" fill="#FFFFFF"/>""")
                appendLine("""  <rect x="${fmt(x + cell * 2f)}" y="${fmt(y + cell * 2f)}" width="${fmt(cell * 3f)}" height="${fmt(cell * 3f)}" rx="${fmt(innerR)}" fill="$secondary"/>""")
            }

            // Footer Brand Identity Labels
            val title = escapeXml(spec.businessName.ifBlank { spec.titleAr })
            val subtitle = escapeXml(spec.contentPayload.take(44))
            appendLine("""  <text x="400" y="790" text-anchor="middle" font-family="sans-serif" font-size="34" font-weight="700" fill="$primary">$title</text>""")
            appendLine("""  <text x="400" y="838" text-anchor="middle" font-family="monospace" font-size="20" fill="$secondary">$subtitle</text>""")
            appendLine("""  <text x="400" y="886" text-anchor="middle" font-family="sans-serif" font-size="16" fill="#64748B">QR ART AI • SVG متجه قابل للمسح</text>""")
            appendLine("""</svg>""")
        }
    }

    private fun buildMotifSvg(
        motif: CreativeMotif,
        mode: IntegrationMode,
        primary: String,
        secondary: String,
        accent: String,
    ): String = when (motif) {
        CreativeMotif.TOWER -> """
          <path d="M100 680 L100 220 L170 150 L240 220 L240 680 Z" fill="$secondary" fill-opacity="0.16"/>
          <path d="M560 680 L560 200 L640 130 L700 200 L700 680 Z" fill="$primary" fill-opacity="0.13"/>
          <path d="M270 190 L400 72 L530 190" fill="none" stroke="$secondary" stroke-width="10" stroke-linecap="round" stroke-linejoin="round"/>
          <rect x="135" y="250" width="24" height="32" rx="4" fill="#FFFFFF" fill-opacity="0.7"/>
          <rect x="180" y="250" width="24" height="32" rx="4" fill="#FFFFFF" fill-opacity="0.7"/>
          <rect x="600" y="240" width="24" height="32" rx="4" fill="#FFFFFF" fill-opacity="0.7"/>
          <rect x="645" y="240" width="24" height="32" rx="4" fill="#FFFFFF" fill-opacity="0.7"/>
        """.trimIndent()
        CreativeMotif.TOOTH -> """
          <path d="M240 140 C175 140 130 205 145 295 C165 420 145 565 185 675 C215 745 275 735 315 680 L400 640 L485 680 C525 735 585 745 615 675 C655 565 635 420 655 295 C670 205 625 140 560 140 C495 140 445 165 400 185 C355 165 305 140 240 140 Z" fill="$accent" stroke="$secondary" stroke-width="10" stroke-opacity="0.65"/>
        """.trimIndent()
        CreativeMotif.HOSPITAL -> """
          <rect x="125" y="155" width="550" height="535" rx="40" fill="$accent" stroke="$secondary" stroke-width="6" stroke-opacity="0.45"/>
          <rect x="372" y="74" width="56" height="120" rx="12" fill="$secondary"/>
          <rect x="340" y="106" width="120" height="56" rx="12" fill="$secondary"/>
        """.trimIndent()
        CreativeMotif.SPORTS_CAR -> """
          <path d="M90 190 L260 95 L540 95 L710 190" fill="none" stroke="$secondary" stroke-width="12" stroke-linecap="round"/>
          <path d="M75 640 L170 705 L630 705 L725 640" fill="none" stroke="$primary" stroke-width="10" stroke-linecap="round" stroke-opacity="0.5"/>
          <circle cx="155" cy="195" r="24" fill="$secondary" fill-opacity="0.28"/>
          <circle cx="645" cy="195" r="24" fill="$secondary" fill-opacity="0.28"/>
        """.trimIndent()
        CreativeMotif.ROSE -> """
          <circle cx="180" cy="175" r="95" fill="$secondary" fill-opacity="0.16"/>
          <circle cx="620" cy="175" r="95" fill="$primary" fill-opacity="0.16"/>
          <circle cx="180" cy="645" r="95" fill="$primary" fill-opacity="0.14"/>
          <circle cx="620" cy="645" r="95" fill="$secondary" fill-opacity="0.18"/>
          <circle cx="400" cy="115" r="46" fill="$primary" fill-opacity="0.26"/>
        """.trimIndent()
        CreativeMotif.SCALES -> """
          <path d="M400 72 L400 185 M235 128 L565 128" stroke="$secondary" stroke-width="10" stroke-linecap="round"/>
          <circle cx="235" cy="150" r="28" fill="none" stroke="$secondary" stroke-width="6"/>
          <circle cx="565" cy="150" r="28" fill="none" stroke="$secondary" stroke-width="6"/>
          <rect x="130" y="175" width="540" height="535" rx="34" fill="none" stroke="$primary" stroke-width="5" stroke-opacity="0.25"/>
        """.trimIndent()
        CreativeMotif.COMPASS -> """
          <circle cx="400" cy="430" r="320" fill="none" stroke="$secondary" stroke-width="6" stroke-dasharray="16 12" stroke-opacity="0.45"/>
          <polygon points="400,66 426,148 400,132 374,148" fill="$secondary"/>
        """.trimIndent()
        CreativeMotif.COFFEE -> """
          <path d="M330 155 C310 120 350 95 330 68" fill="none" stroke="$secondary" stroke-width="8" stroke-linecap="round" stroke-opacity="0.65"/>
          <path d="M400 150 C380 112 420 88 400 58" fill="none" stroke="$primary" stroke-width="8" stroke-linecap="round" stroke-opacity="0.55"/>
          <path d="M470 155 C450 120 490 95 470 68" fill="none" stroke="$secondary" stroke-width="8" stroke-linecap="round" stroke-opacity="0.65"/>
          <rect x="135" y="190" width="530" height="520" rx="54" fill="$accent" stroke="$secondary" stroke-width="6" stroke-opacity="0.35"/>
        """.trimIndent()
        else -> {
            val strokeOp = if (mode == IntegrationMode.BRAND_IDENTITY) "0.5" else "0.35"
            """
              <rect x="115" y="145" width="570" height="570" rx="64" fill="none" stroke="$secondary" stroke-width="10" stroke-opacity="$strokeOp"/>
              <polygon points="400,65 442,115 400,152 358,115" fill="$secondary" fill-opacity="0.55"/>
            """.trimIndent()
        }
    }

    private fun toHex(color: Int): String = String.format(Locale.US, "#%06X", 0xFFFFFF and color)
    private fun fmt(v: Float): String = String.format(Locale.US, "%.1f", v)
    private fun escapeXml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
