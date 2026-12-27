package org.ligi.passandroid.functions

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Point
import androidx.core.graphics.scale
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import org.ligi.passandroid.model.pass.BarCode
import org.ligi.passandroid.model.pass.PassBarCodeFormat
import timber.log.Timber
import zxingcpp.BarcodeReader
import zxingcpp.BarcodeReader.Format
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * A code found in a photo. [corners] are x, y of the code's top left, top right, bottom right and
 * bottom left corner (as the code is oriented, without its quiet zone), relative to the photo size.
 */
class PhotoCode(val barCode: BarCode, val corners: List<Float>)

private const val LATIN_1 = "ISO-8859-1"
private const val FNC1 = '\u00f1'          // how the ZXing Code 128 writer wants the GS1 separator
private const val GROUP_SEPARATOR = '\u001d'
private val GS1_IDENTIFIERS = setOf("]C1", "]Q3", "]Q4", "]d2")

/** Smaller averages away noise and the moiré of photographed screens, larger helps with tiny codes. */
private val SCALES = listOf(1f, 0.7f, 0.5f, 0.35f, 1.5f)
private const val MAX_SEARCHED_PIXELS = 16_000_000

/** What the decoder can find and [PassBarCodeFormat] can draw. UPC-A is an EAN-13 that starts with 0. */
private val FORMATS = mapOf(
        Format.AZTEC to PassBarCodeFormat.AZTEC,
        Format.AZTEC_CODE to PassBarCodeFormat.AZTEC,
        Format.CODE_39 to PassBarCodeFormat.CODE_39,
        Format.CODE_39_STD to PassBarCodeFormat.CODE_39,
        Format.CODE_128 to PassBarCodeFormat.CODE_128,
        Format.DATA_MATRIX to PassBarCodeFormat.DATA_MATRIX,
        Format.EAN_8 to PassBarCodeFormat.EAN_8,
        Format.EAN_13 to PassBarCodeFormat.EAN_13,
        Format.ISBN to PassBarCodeFormat.EAN_13,
        Format.UPC_A to PassBarCodeFormat.EAN_13,
        Format.ITF to PassBarCodeFormat.ITF,
        Format.ITF_14 to PassBarCodeFormat.ITF,
        Format.PDF_417 to PassBarCodeFormat.PDF_417,
        Format.QR_CODE to PassBarCodeFormat.QR_CODE,
        Format.QR_CODE_MODEL_2 to PassBarCodeFormat.QR_CODE
)

private fun reader() = BarcodeReader(BarcodeReader.Options(
        formats = FORMATS.keys,
        tryHarder = true,
        tryRotate = true,
        tryInvert = true,
        tryDownscale = true,
        tryDenoise = true,
        textMode = BarcodeReader.TextMode.PLAIN
))

/** Finds a code that can be drawn again with exactly the same content, or null. */
fun findCodeInPhoto(photo: Bitmap): PhotoCode? = try {
    // the decoder reads the memory of the bitmap directly
    val image = if (photo.config == Bitmap.Config.ARGB_8888) photo else photo.copy(Bitmap.Config.ARGB_8888, false)
    val reader = reader()
    SCALES.asSequence()
            .filter { it * it * image.width * image.height <= MAX_SEARCHED_PIXELS }
            .firstNotNullOfOrNull { findCode(reader, if (it == 1f) image else image.scaledBy(it)) }
} catch (e: RuntimeException) {
    Timber.w(e, "could not search photo for codes")
    null
} catch (e: LinkageError) {
    // no native library for this device: the photo is still worth keeping
    Timber.w(e, "no decoder")
    null
}

private fun Bitmap.scaledBy(factor: Float) =
    scale(max(1, (width * factor).toInt()), max(1, (height * factor).toInt()))

private fun findCode(reader: BarcodeReader, image: Bitmap): PhotoCode? =
    reader.read(image)
            .sortedWith(compareBy({ isLinear(FORMATS[it.format]) }, { -area(it.position) }))
            .firstNotNullOfOrNull { toPhotoCode(reader, image, it) }

private fun isLinear(format: PassBarCodeFormat?) = when (format) {
    PassBarCodeFormat.QR_CODE, PassBarCodeFormat.AZTEC, PassBarCodeFormat.DATA_MATRIX, PassBarCodeFormat.PDF_417 -> false
    else -> true
}

private fun area(position: BarcodeReader.Position): Int = with(position) {
    val points = listOf(topLeft, topRight, bottomRight, bottomLeft)
    abs(points.indices.sumOf { val a = points[it]; val b = points[(it + 1) % 4]; a.x * b.y - b.x * a.y }) / 2
}

private fun toPhotoCode(reader: BarcodeReader, image: Bitmap, result: BarcodeReader.Result): PhotoCode? {
    val format = FORMATS[result.format] ?: return null
    val barCode = toBarCode(result, format) ?: return null
    val modules = barCode.modules() ?: return null

    // A gate compares bytes. What would not read back the same is not redrawn.
    val redrawn = reader.read(print(modules)).firstOrNull { FORMATS[it.format] == format } ?: return null
    if (!redrawn.bytes.contentEquals(result.bytes) || redrawn.isGs1() != result.isGs1()) return null

    val corners = with(result.position) {
        if (isLinear(format)) {
            locateLinear(image, middle(topLeft, bottomLeft), middle(topRight, bottomRight), modules.width)
        } else {
            listOf(topLeft, topRight, bottomRight, bottomLeft).flatMap { listOf(it.x.toFloat(), it.y.toFloat()) }
        }
    } ?: return null
    return PhotoCode(barCode, corners.mapIndexed { i, value -> value / if (i % 2 == 0) image.width else image.height })
}

private fun BarcodeReader.Result.isGs1() = symbologyIdentifier in GS1_IDENTIFIERS

private fun toBarCode(result: BarcodeReader.Result, format: PassBarCodeFormat): BarCode? {
    val bytes = result.bytes?.takeIf { it.isNotEmpty() } ?: return null
    val raw = String(bytes, Charsets.ISO_8859_1)
    return when {
        format == PassBarCodeFormat.CODE_128 && result.isGs1() -> BarCode(format, FNC1 + raw.replace(GROUP_SEPARATOR, FNC1))
        format == PassBarCodeFormat.EAN_13 -> BarCode(format, raw.padStart(13, '0'))
        bytes.all { it >= 0 } -> BarCode(format, raw)
        else -> {
            val text = String(bytes, Charsets.UTF_8)
            if (text.toByteArray().contentEquals(bytes)) {
                BarCode(format, text)
            } else {
                // binary content, as on some rail tickets
                BarCode(format, raw).apply { encoding = LATIN_1 }
            }
        }
    }
}

/** The code as it would be printed: some pixels per module and a quiet zone. */
private fun print(modules: BitMatrix): Bitmap {
    val scale = 4
    val quiet = 10
    val linear = modules.height == 1
    val rows = if (linear) 30 else modules.height
    val width = (modules.width + 2 * quiet) * scale
    val height = (rows + 2 * quiet) * scale
    val pixels = IntArray(width * height) {
        val x = it % width / scale - quiet
        val y = it / width / scale - quiet
        val dark = x in 0 until modules.width && y in 0 until rows && modules[x, if (linear) 0 else y]
        if (dark) Color.BLACK else Color.WHITE
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

/** The code as one pixel per module without quiet zone; a linear code is one row. */
fun BarCode.modules(): BitMatrix? {
    val text = message?.takeIf { it.isNotEmpty() } ?: return null
    return try {
        val matrix = getBitMatrix(text, format ?: PassBarCodeFormat.QR_CODE, encoding)
        val (left, top, width, height) = (matrix.enclosingRectangle ?: return null).toList()
        BitMatrix(width, height).also {
            for (y in 0 until height) for (x in 0 until width) if (matrix[left + x, top + y]) it.set(x, y)
        }
    } catch (e: WriterException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    } catch (e: ArrayIndexOutOfBoundsException) {
        null
    }
}

private fun middle(a: Point, b: Point) = (a.x + b.x) / 2f to (a.y + b.y) / 2f

/**
 * The decoder reports the rows it has read of a linear code, not the whole height. That is as far up and down as the picture
 * repeats that line, following the bars when the photo is tilted. Text that happens to decode does
 * not repeat, which weeds out false hits of the formats without a check digit.
 */
private fun locateLinear(image: Bitmap, start: Pair<Float, Float>, end: Pair<Float, Float>, modules: Int): List<Float>? {
    val (x0, y0) = start
    val (x1, y1) = end
    val length = hypot(x1 - x0, y1 - y0)
    if (length < modules / 2f || length < 20) return null
    val ux = (x1 - x0) / length
    val uy = (y1 - y0) / length
    val vx = -uy
    val vy = ux
    val samples = length.toInt()
    val module = length / modules

    val pixels = IntArray(image.width * image.height).also { image.getPixels(it, 0, image.width, 0, 0, image.width, image.height) }

    /** Brightness of the nearest pixel, or -1 outside of the picture. */
    fun at(x: Float, y: Float): Int {
        val column = x.roundToInt()
        val row = y.roundToInt()
        if (column !in 0 until image.width || row !in 0 until image.height) return -1
        val color = pixels[row * image.width + column]
        return (Color.red(color) * 306 + Color.green(color) * 601 + Color.blue(color) * 117) shr 10
    }

    fun gray(along: Float, across: Float) = at(x0 + ux * along + vx * across, y0 + uy * along + vy * across)
    fun profile(across: Float, shift: Float) = FloatArray(samples) { max(0, gray(it + shift, across)).toFloat() }

    val reference = profile(0f, 0f)
    val threshold = ((reference.maxOrNull() ?: 0f) + (reference.minOrNull() ?: 0f)) / 2

    /** Last matching row in the given direction and how far the bars have moved sideways there. */
    fun follow(direction: Int): Pair<Float, Float> {
        val maxMisses = max(2, samples / 50)
        var best = 0f to 0f
        var shift = 0f
        var misses = 0
        var row = 1
        while (misses <= maxMisses && row < samples * 2) {
            val across = (row * direction).toFloat()
            val (similarity, candidate) = listOf(shift, shift - 1, shift + 1, shift - .5f, shift + .5f)
                    .map { correlation(reference, profile(across, it)) to it }
                    .maxByOrNull { it.first }!!
            if (similarity > 0.5f) {
                shift = candidate
                best = across to shift
                misses = 0
            } else {
                misses++
            }
            row++
        }
        return best
    }

    /** To the last dark pixel before the quiet zone. */
    fun outerEdge(start: Float, direction: Int): Float {
        var edge = 0f
        var distance = 0f
        while (distance < 12 * module && distance - edge < 5 * module) {
            val value = gray(start + direction * distance, 0f)
            if (value < 0) break
            if (value < threshold) edge = distance
            distance += 0.5f
        }
        return start + direction * edge
    }

    val (top, topShift) = follow(-1)
    val (bottom, bottomShift) = follow(1)
    val left = outerEdge(0f, -1)
    val right = outerEdge(length, 1)

    // the bars run along (shift, row); the code itself is square to them
    val barX = bottomShift - topShift
    val barY = bottom - top
    val height = hypot(barX, barY)
    if (height < 6 || height < length * 0.04f) return null
    val downX = barX / height
    val downY = barY / height
    val halfWidth = (right - left) * downY / 2
    val centreX = (left + right) / 2 + (topShift + bottomShift) / 2
    val centreY = (top + bottom) / 2

    fun corner(side: Int, end: Int): List<Float> {
        val along = centreX + side * halfWidth * downY + end * downX * height / 2
        val across = centreY - side * halfWidth * downX + end * downY * height / 2
        return listOf(x0 + ux * along + vx * across, y0 + uy * along + vy * across)
    }
    return corner(-1, -1) + corner(1, -1) + corner(1, 1) + corner(-1, 1)
}

private fun correlation(a: FloatArray, b: FloatArray): Float {
    val meanA = a.average().toFloat()
    val meanB = b.average().toFloat()
    var ab = 0f
    var aa = 0f
    var bb = 0f
    for (i in a.indices) {
        val da = a[i] - meanA
        val db = b[i] - meanB
        ab += da * db
        aa += da * da
        bb += db * db
    }
    return if (aa <= 0f || bb <= 0f) 0f else ab / sqrt(aa * bb)
}
