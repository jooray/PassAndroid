package org.ligi.passandroid.functions

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.graphics.scale
import org.ligi.passandroid.R
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.sqrt

private const val MAX_DECODED_PIXELS = 16_000_000L
private const val MAX_STORED_PIXELS = 6_500_000L

/** A picture as it is stored in a pass; [isOriginal] when the file can be kept as it came. */
class ImportedPhoto(val bitmap: Bitmap, private val isOriginal: Boolean) {

    fun writeTo(target: File, source: File) {
        if (isOriginal) {
            source.copyTo(target, overwrite = true)
            return
        }
        FileOutputStream(target).use { out ->
            // a file that says .png but holds a JPEG is fine, Android looks at the content
            val format = if (bitmap.hasAlpha()) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            if (!bitmap.compress(format, 92, out)) throw IOException("cannot write $target")
        }
    }
}

/** Reads a picture upright (cameras only note the rotation in EXIF) and not larger than useful; null if it is none. */
fun readPhoto(file: File): ImportedPhoto? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val options = BitmapFactory.Options().apply { inSampleSize = 1 }
    val pixels = bounds.outWidth.toLong() * bounds.outHeight
    while (pixels / options.inSampleSize / options.inSampleSize > MAX_DECODED_PIXELS) options.inSampleSize *= 2

    val decoded = BitmapFactory.decodeFile(file.path, options) ?: return null
    // HEIF is turned by the decoder already
    val exif = if (bounds.outMimeType == "image/jpeg") exifMatrix(file) else Matrix()
    val factor = sqrt(MAX_STORED_PIXELS.toFloat() / (decoded.width.toFloat() * decoded.height))

    if (exif.isIdentity && factor >= 1f) return ImportedPhoto(decoded, options.inSampleSize == 1)

    val small = if (factor < 1f) {
        decoded.scale((decoded.width * factor).toInt().coerceAtLeast(1), (decoded.height * factor).toInt().coerceAtLeast(1))
    } else {
        decoded
    }
    return ImportedPhoto(Bitmap.createBitmap(small, 0, 0, small.width, small.height, exif, true), false)
}

private fun exifMatrix(file: File) = Matrix().apply {
    val orientation = try {
        ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    } catch (e: IOException) {
        Timber.w(e, "no EXIF")
        ExifInterface.ORIENTATION_NORMAL
    }
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(-90f); postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(-90f)
    }
}

/**
 * Where the camera app puts its picture until it is imported. There is at most one, so it is found
 * again even if this app was killed while the camera was open.
 */
object CameraPhoto {

    private fun directory(context: Context) = File(context.cacheDir, "camera")

    private fun uri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, context.getString(R.string.authority_fileprovider), file)

    fun prepare(context: Context): Uri {
        delete(context)
        val directory = directory(context).apply { mkdirs() }
        // becomes the title of the pass
        val time = SimpleDateFormat("yyyy-MM-dd HH.mm", Locale.US).format(Date())
        return uri(context, File(directory, "${context.getString(R.string.photo)} $time.jpg"))
    }

    fun taken(context: Context): Uri? =
        directory(context).listFiles()?.firstOrNull { it.length() > 0 }?.let { uri(context, it) }

    fun isCameraPhoto(context: Context, intent: Intent?): Boolean =
        intent?.data != null && intent.data == taken(context)

    fun delete(context: Context) {
        directory(context).deleteRecursively()
    }
}
