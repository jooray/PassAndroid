package org.ligi.passandroid.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.Drawable
import com.google.zxing.common.BitMatrix
import org.ligi.passandroid.functions.modules
import org.ligi.passandroid.model.PassBitmapDefinitions
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.pass.Pass
import org.ligi.passandroid.model.pass.PassBarCodeFormat
import kotlin.math.hypot
import kotlin.math.min

/**
 * A photo with its code drawn anew in the same place and perspective. Drawing it here instead of
 * into the picture keeps the code sharp at every zoom, however small it is in the photo.
 */
class PhotoWithCodeDrawable private constructor(
    private val photo: Bitmap,
    modules: BitMatrix,
    format: PassBarCodeFormat,
    corners: FloatArray
) : Drawable() {

    private val code = Bitmap.createBitmap(modules.width, modules.height, Bitmap.Config.ARGB_8888).apply {
        for (y in 0 until height) for (x in 0 until width) setPixel(x, y, if (modules[x, y]) Color.BLACK else Color.WHITE)
    }
    private val photoPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val codePaint = Paint().apply { isFilterBitmap = false }
    private val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    // all in modules; toPhoto puts them where the code is in the photo
    private val codeArea: RectF
    private val quietZone: RectF
    private val toPhoto = Matrix()

    init {
        val linear = modules.height == 1
        val width = modules.width.toFloat()
        val ratio = (side(corners, 0, 3) + side(corners, 1, 2)) / (side(corners, 0, 1) + side(corners, 3, 2))
        val height = if (format.isQuadratic()) width else width * ratio

        codeArea = if (linear || format.isQuadratic() || format == PassBarCodeFormat.PDF_417) {
            RectF(0f, 0f, width, height)
        } else {
            // the new code can have another shape than the old one, its modules have to stay square
            val scale = min(1f, height / modules.height)
            val w = width * scale
            val h = modules.height * scale
            RectF((width - w) / 2, (height - h) / 2, (width + w) / 2, (height + h) / 2)
        }
        quietZone = RectF(0f, 0f, width, height).apply {
            // just enough to scan: what is printed next to the code should stay visible
            if (linear) inset(-10f, -1f) else inset(-2f, -2f)
        }
        val pixels = FloatArray(8) { corners[it] * if (it % 2 == 0) photo.width else photo.height }
        toPhoto.setPolyToPoly(floatArrayOf(0f, 0f, width, 0f, width, height, 0f, height), 0, pixels, 0, 4)
    }

    private fun side(corners: FloatArray, a: Int, b: Int) = hypot(
        (corners[a * 2] - corners[b * 2]) * photo.width,
        (corners[a * 2 + 1] - corners[b * 2 + 1]) * photo.height
    )

    override fun getIntrinsicWidth() = photo.width
    override fun getIntrinsicHeight() = photo.height

    override fun draw(canvas: Canvas) {
        val saved = canvas.save()
        canvas.clipRect(bounds)
        canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
        canvas.scale(bounds.width().toFloat() / photo.width, bounds.height().toFloat() / photo.height)
        canvas.drawBitmap(photo, null, RectF(0f, 0f, photo.width.toFloat(), photo.height.toFloat()), photoPaint)
        canvas.concat(toPhoto)
        canvas.drawRect(quietZone, whitePaint)
        canvas.drawBitmap(code, null, codeArea, codePaint)
        canvas.restoreToCount(saved)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    companion object {

        /** Null when the pass has no photo, no code, or it is not known where in the photo the code is. */
        fun of(pass: Pass, photo: Bitmap?): PhotoWithCodeDrawable? {
            val corners = pass.codeCorners?.takeIf { it.size == 8 } ?: return null
            val barCode = pass.barCode ?: return null
            val modules = barCode.modules() ?: return null
            if (photo == null) return null
            return PhotoWithCodeDrawable(photo, modules, barCode.format ?: PassBarCodeFormat.QR_CODE, corners.toFloatArray())
        }

        fun of(pass: Pass, passStore: PassStore): PhotoWithCodeDrawable? {
            if (pass.codeCorners == null) return null
            return of(pass, pass.getBitmap(passStore, PassBitmapDefinitions.BITMAP_STRIP))
        }
    }
}
