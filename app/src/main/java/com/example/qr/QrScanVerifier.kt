package com.example.qr

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.BackgroundStyle
import com.example.model.ModuleStyle
import com.example.model.QrDesignSpec
import com.example.model.ScanVerificationResult
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object QrScanVerifier {
    private val decodeHints = mapOf(
        DecodeHintType.TRY_HARDER to true,
        DecodeHintType.CHARACTER_SET to "UTF-8",
    )

    suspend fun verifyRenderedDesign(
        bitmap: Bitmap,
        expectedPayload: String,
    ): ScanVerificationResult = withContext(Dispatchers.Default) {
        val fullDecoded = decodeBitmap(bitmap)
        val printSizeBitmap = Bitmap.createScaledBitmap(bitmap, 280, 326, true)
        val printDecoded = try {
            decodeBitmap(printSizeBitmap)
        } finally {
            if (printSizeBitmap !== bitmap) printSizeBitmap.recycle()
        }

        val fullMatches = fullDecoded == expectedPayload
        val printMatches = printDecoded == expectedPayload
        val errorMsg = when {
            fullDecoded == null -> "تعذر فك ترميز رمز QR. جرّب زيادة التباين أو تصغير الشعار."
            !fullMatches -> "الرابط المستخرج لا يطابق الرابط المطلوب بدقة."
            !printMatches -> "نجح المسح بالحجم الكبير لكنه فشل بالحجم الفعلي للطباعة. يُنصح بتحسين الوضوح."
            else -> null
        }

        ScanVerificationResult(
            isFullSizeVerified = fullMatches,
            isPrintSizeVerified = printMatches,
            decodedText = fullDecoded ?: printDecoded,
            expectedText = expectedPayload,
            errorReasonAr = errorMsg,
        )
    }

    suspend fun decodeAnyBitmap(bitmap: Bitmap): String? = withContext(Dispatchers.Default) {
        decodeBitmap(bitmap)
    }

    private fun decodeBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return null
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // Try direct HybridBinarizer, then GlobalHistogramBinarizer, then full-frame crop fallback.
        val source = RGBLuminanceSource(width, height, pixels)
        val reader = MultiFormatReader().apply { setHints(decodeHints) }

        val attempts = listOf(
            { BinaryBitmap(HybridBinarizer(source)) },
            { BinaryBitmap(GlobalHistogramBinarizer(source)) },
            { BinaryBitmap(HybridBinarizer(source.invert())) },
        )
        for (makeBinary in attempts) {
            try {
                val result = reader.decodeWithState(makeBinary())
                if (!result.text.isNullOrEmpty()) return result.text
            } catch (_: NotFoundException) {
                reader.reset()
            } catch (_: Exception) {
                reader.reset()
            }
        }
        return null
    }

    /** Produces a high-contrast, maximum-reliability version when a scan check fails. */
    fun buildAutoFixedSpec(spec: QrDesignSpec): QrDesignSpec {
        val contrastPrimary = ensureHighContrastDark(spec.primaryColor)
        return spec.copy(
            primaryColor = contrastPrimary,
            backgroundColor = Color.WHITE,
            backgroundStyle = if (spec.backgroundStyle == BackgroundStyle.REFERENCE_TINT) {
                BackgroundStyle.SOLID
            } else {
                spec.backgroundStyle
            },
            referenceOpacity = spec.referenceOpacity.coerceAtMost(0.08f),
            moduleStyle = if (spec.moduleStyle == ModuleStyle.DOTS || spec.moduleStyle == ModuleStyle.DIAMOND) {
                ModuleStyle.ROUNDED
            } else {
                spec.moduleStyle
            },
            logoScale = spec.logoScale.coerceAtMost(0.15f),
            errorCorrectionLevel = "H",
            quietZoneModules = maxOf(spec.quietZoneModules, 4),
        )
    }

    private fun ensureHighContrastDark(color: Int): Int {
        val luminance = (
            0.299 * Color.red(color) +
                0.587 * Color.green(color) +
                0.114 * Color.blue(color)
            ) / 255.0
        return if (luminance > 0.35) Color.parseColor("#0F172A") else color
    }
}
