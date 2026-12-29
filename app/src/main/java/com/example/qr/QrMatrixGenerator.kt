package com.example.qr

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

data class QrMatrixData(
    val matrix: BitMatrix,
    val size: Int,
) {
    fun isDark(x: Int, y: Int): Boolean {
        if (x !in 0 until size || y !in 0 until size) return false
        return matrix.get(x, y)
    }

    /** Returns true if module (x, y) belongs to one of the three 7x7 finder patterns. */
    fun isFinderZone(x: Int, y: Int): Boolean {
        val inTopLeft = x in 0..6 && y in 0..6
        val inTopRight = x in (size - 7) until size && y in 0..6
        val inBottomLeft = x in 0..6 && y in (size - 7) until size
        return inTopLeft || inTopRight || inBottomLeft
    }

    /** Returns true if module lies inside the central logo safe zone (when logo is enabled). */
    fun isLogoZone(x: Int, y: Int, logoScale: Float): Boolean {
        if (logoScale <= 0.01f) return false
        val center = size / 2f
        val halfSpan = (size * logoScale * 0.56f)
        return x >= center - halfSpan && x <= center + halfSpan &&
            y >= center - halfSpan && y <= center + halfSpan
    }
}

object QrMatrixGenerator {
    fun generate(
        content: String,
        errorCorrection: String = "H",
    ): QrMatrixData {
        val safeContent = content.ifBlank { "https://qrart.studio" }
        val ecl = when (errorCorrection.uppercase()) {
            "L" -> ErrorCorrectionLevel.L
            "M" -> ErrorCorrectionLevel.M
            "Q" -> ErrorCorrectionLevel.Q
            else -> ErrorCorrectionLevel.H
        }
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ecl,
            EncodeHintType.MARGIN to 0,
        )
        val matrix = QRCodeWriter().encode(
            safeContent,
            BarcodeFormat.QR_CODE,
            1,
            1,
            hints,
        )
        return QrMatrixData(matrix = matrix, size = matrix.width)
    }
}
