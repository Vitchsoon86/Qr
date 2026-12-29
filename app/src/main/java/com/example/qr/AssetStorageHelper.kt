package com.example.qr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object AssetStorageHelper {
    private const val ASSETS_DIR = "qr_assets"

    suspend fun importImageToInternalStorage(
        context: Context,
        uri: Uri,
        prefix: String,
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, ASSETS_DIR).apply { mkdirs() }
            val target = File(dir, "${prefix}_${UUID.randomUUID().toString().take(8)}.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val rawBitmap = BitmapFactory.decodeStream(input) ?: return@withContext null
                val scaled = scaleDownBitmap(rawBitmap, 768)
                FileOutputStream(target).use { out ->
                    scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                if (scaled !== rawBitmap) rawBitmap.recycle()
                scaled.recycle()
            } ?: return@withContext null
            target.absolutePath
        }.getOrNull()
    }

    fun loadBitmapFromPath(path: String?, maxDimension: Int = 512): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    suspend fun decodeUriBitmap(context: Context, uri: Uri, maxDimension: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            }.getOrNull()
        }

    private fun scaleDownBitmap(source: Bitmap, maxDim: Int): Bitmap {
        val largest = maxOf(source.width, source.height)
        if (largest <= maxDim) return source
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (source.width * ratio).toInt().coerceAtLeast(1)
        val h = (source.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        while (width / sample > maxDim * 2 || height / sample > maxDim * 2) {
            sample *= 2
        }
        return sample
    }
}
