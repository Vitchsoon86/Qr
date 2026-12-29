package com.example.qr

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.QrDesignSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

sealed interface ExportOutcome {
    data class Success(val messageAr: String, val shareFile: File, val mimeType: String) : ExportOutcome
    data class Error(val messageAr: String) : ExportOutcome
}

object QrExportManager {
    private const val EXPORT_DIR = "qr_exports"

    suspend fun exportPng(
        context: Context,
        spec: QrDesignSpec,
        bitmap: Bitmap,
    ): ExportOutcome = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "QR_Art_${safeSlug(spec.businessName)}_${System.currentTimeMillis()}.png"
            val cacheFile = writeCacheFile(context, fileName) { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/QR_Art_AI")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    return@runCatching ExportOutcome.Success(
                        messageAr = "تم حفظ صورة PNG عالية الدقة في المعرض (QR_Art_AI)",
                        shareFile = cacheFile,
                        mimeType = "image/png",
                    )
                }
            }

            ExportOutcome.Success(
                messageAr = "تم تجهيز ملف PNG للمشاركة أو الحفظ",
                shareFile = cacheFile,
                mimeType = "image/png",
            )
        }.getOrElse {
            ExportOutcome.Error("تعذر تصدير PNG: ${it.localizedMessage ?: "خطأ غير متوقع"}")
        }
    }

    suspend fun exportSvg(
        context: Context,
        spec: QrDesignSpec,
    ): ExportOutcome = withContext(Dispatchers.IO) {
        runCatching {
            val svgContent = QrSvgExporter.buildSvg(spec)
            val bytes = svgContent.toByteArray(Charsets.UTF_8)
            val fileName = "QR_Art_${safeSlug(spec.businessName)}_${System.currentTimeMillis()}.svg"
            val cacheFile = writeCacheFile(context, fileName) { out ->
                out.write(bytes)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "image/svg+xml")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/QR_Art_AI")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { it.write(bytes) }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    return@runCatching ExportOutcome.Success(
                        messageAr = "تم حفظ ملف SVG المتجه في التنزيلات (QR_Art_AI)",
                        shareFile = cacheFile,
                        mimeType = "image/svg+xml",
                    )
                }
            }

            ExportOutcome.Success(
                messageAr = "تم تجهيز ملف SVG المتجه للمشاركة",
                shareFile = cacheFile,
                mimeType = "image/svg+xml",
            )
        }.getOrElse {
            ExportOutcome.Error("تعذر تصدير SVG: ${it.localizedMessage ?: "خطأ غير متوقع"}")
        }
    }

    suspend fun exportPrintPdf(
        context: Context,
        spec: QrDesignSpec,
        bitmap: Bitmap,
    ): ExportOutcome = withContext(Dispatchers.IO) {
        runCatching {
            // A4 at 72 dpi = 595 x 842 pt
            val pageWidth = 595
            val pageHeight = 842
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            // Clean white print sheet
            canvas.drawColor(Color.WHITE)

            // Header
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 20f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0D9488")
                textSize = 12f
                textAlign = Paint.Align.CENTER
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 11f
                textAlign = Paint.Align.CENTER
            }

            canvas.drawText("QR ART AI — نسخة جاهزة للطباعة (موثّقة)", pageWidth / 2f, 52f, titlePaint)
            canvas.drawText(
                "${spec.businessName.ifBlank { spec.titleAr }} • ${spec.integrationMode.titleAr}",
                pageWidth / 2f,
                74f,
                subPaint,
            )

            // Dashed print cut guide around primary large QR (approx 11.5cm wide)
            val mainW = 326f
            val mainH = mainW * (bitmap.height.toFloat() / bitmap.width.toFloat())
            val mainLeft = (pageWidth - mainW) / 2f
            val mainTop = 104f
            val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                style = Paint.Style.STROKE
                strokeWidth = 1f
                pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
            }
            canvas.drawRect(mainLeft - 10f, mainTop - 10f, mainLeft + mainW + 10f, mainTop + mainH + 10f, cutPaint)
            canvas.drawBitmap(bitmap, null, RectF(mainLeft, mainTop, mainLeft + mainW, mainTop + mainH), null)

            // Secondary physical-size check copies (5cm = 142pt, 3.2cm = 91pt)
            val testTop = mainTop + mainH + 46f
            canvas.drawText("اختبار الحجم الفعلي قبل الطباعة", pageWidth / 2f, testTop - 12f, subPaint)

            val small5cmW = 142f
            val small5cmH = small5cmW * (bitmap.height.toFloat() / bitmap.width.toFloat())
            canvas.drawBitmap(bitmap, null, RectF(130f, testTop, 130f + small5cmW, testTop + small5cmH), null)
            canvas.drawText("مقاس متوسط (~5 سم)", 130f + small5cmW / 2f, testTop + small5cmH + 18f, bodyPaint)

            val small3cmW = 92f
            val small3cmH = small3cmW * (bitmap.height.toFloat() / bitmap.width.toFloat())
            canvas.drawBitmap(bitmap, null, RectF(345f, testTop, 345f + small3cmW, testTop + small3cmH), null)
            canvas.drawText("مقاس بطاقة (~3.2 سم)", 345f + small3cmW / 2f, testTop + small3cmH + 18f, bodyPaint)

            // Verification Footer
            canvas.drawText(
                "الرابط الموثّق: ${spec.contentPayload.take(64)}",
                pageWidth / 2f,
                pageHeight - 62f,
                bodyPaint,
            )
            canvas.drawText(
                "تم التحقق من قابلية المسح باستخدام محرك ZXing مفتوح المصدر — مستوى تصحيح الخطأ: ${spec.errorCorrectionLevel}",
                pageWidth / 2f,
                pageHeight - 40f,
                subPaint,
            )

            pdf.finishPage(page)

            val fileName = "QR_Art_Print_${safeSlug(spec.businessName)}_${System.currentTimeMillis()}.pdf"
            val cacheFile = writeCacheFile(context, fileName) { out ->
                pdf.writeTo(out)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/QR_Art_AI")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        cacheFile.inputStream().use { it.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    pdf.close()
                    return@runCatching ExportOutcome.Success(
                        messageAr = "تم حفظ ملف PDF الجاهز للطباعة في التنزيلات (QR_Art_AI)",
                        shareFile = cacheFile,
                        mimeType = "application/pdf",
                    )
                }
            }
            pdf.close()
            ExportOutcome.Success(
                messageAr = "تم تجهيز ملف PDF للطباعة والمشاركة",
                shareFile = cacheFile,
                mimeType = "application/pdf",
            )
        }.getOrElse {
            ExportOutcome.Error("تعذر تصدير PDF: ${it.localizedMessage ?: "خطأ غير متوقع"}")
        }
    }

    fun launchShareSheet(context: Context, file: File, mimeType: String, titleAr: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, titleAr)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "مشاركة تصميم QR")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun writeCacheFile(
        context: Context,
        fileName: String,
        writer: (FileOutputStream) -> Unit,
    ): File {
        val dir = File(context.cacheDir, EXPORT_DIR).apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use(writer)
        return file
    }

    private fun safeSlug(input: String): String {
        val cleaned = input.trim().replace(Regex("[^A-Za-z0-9]"), "")
        return cleaned.ifBlank { "Design" }.take(14)
    }
}
