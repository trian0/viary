package com.trian0.viary.data.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min

private const val MAX_IMAGE_DIMENSION = 2048
private const val JPEG_QUALITY = 75

fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val bitmap = decodeDownsampled(context, uri) ?: return null
        val upright = applyExifOrientation(context, uri, bitmap)
        val file = File(context.filesDir, "viary_image_${UUID.randomUUID()}.jpg")

        FileOutputStream(file).use { output ->
            upright.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        }
        upright.recycle()

        file.absolutePath
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        Log.e("FileUtil", "Erro ao salvar imagem", e)
        null
    }
}

private fun decodeDownsampled(context: Context, uri: Uri): Bitmap? {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }

    val longestSide = max(options.outWidth, options.outHeight)
    if (longestSide <= 0) return null

    var sampleSize = 1
    while (longestSide / (sampleSize * 2) >= MAX_IMAGE_DIMENSION) sampleSize *= 2

    options.inJustDecodeBounds = false
    options.inSampleSize = sampleSize
    options.inDensity = longestSide / sampleSize
    options.inTargetDensity = min(options.inDensity, MAX_IMAGE_DIMENSION)

    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

private fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
    val exif = context.contentResolver.openInputStream(uri)?.use { ExifInterface(it) } ?: return bitmap
    if (exif.rotationDegrees == 0 && !exif.isFlipped) return bitmap

    val matrix = Matrix().apply {
        if (exif.isFlipped) postScale(-1f, 1f)
        postRotate(exif.rotationDegrees.toFloat())
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        .also { if (it !== bitmap) bitmap.recycle() }
}

fun Date.elapsedTime(): String {
    val now = Date()
    val diffMillis = now.time - this.time

    val hours = TimeUnit.MILLISECONDS.toHours(diffMillis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(diffMillis) % 60

    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}