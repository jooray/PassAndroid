package org.ligi.passandroid

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.Test
import org.ligi.passandroid.functions.findCodeInPhoto
import org.ligi.passandroid.functions.modules
import org.ligi.passandroid.model.pass.BarCode
import org.ligi.passandroid.model.pass.PassBarCodeFormat
import org.ligi.passandroid.model.pass.PassBarCodeFormat.*
import org.ligi.passandroid.model.pass.PassImpl
import org.ligi.passandroid.ui.PhotoWithCodeDrawable
import zxingcpp.BarcodeReader
import java.util.*

private const val WIDTH = 1200
private const val HEIGHT = 1600

class ThePhotoCode {

    private val messages = mapOf(
            AZTEC to "M1DOE/JOHN EABC123 VIEFRAOS 0121",
            CODE_39 to "TICKET-4711",
            CODE_128 to "Gate-A7-000123",
            DATA_MATRIX to "seat 14F row 3 hall B",
            EAN_8 to "96385074",
            EAN_13 to "4006381333931",
            ITF to "12345678901231",
            PDF_417 to "M1DOE/JOHN EABC123 VIEFRAOS 0121 100Y014F0042",
            QR_CODE to "https://example.com/ticket/8d1f2c3b4a"
    )

    /** Where the code is in the photo; slightly tilted and in perspective, as held by hand. */
    private fun quad(format: PassBarCodeFormat) = when (format) {
        QR_CODE, AZTEC, DATA_MATRIX -> floatArrayOf(330f, 500f, 850f, 520f, 870f, 1050f, 310f, 1010f)
        PDF_417 -> floatArrayOf(200f, 600f, 1000f, 615f, 1000f, 875f, 200f, 860f)
        else -> floatArrayOf(250f, 600f, 950f, 625f, 939f, 925f, 239f, 900f)
    }

    private fun photograph(barCode: BarCode, quad: FloatArray = quad(barCode.format!!), dark: Int = 0xFF303030.toInt(), light: Int = 0xFFD8D4C8.toInt()): Bitmap {
        val modules = barCode.modules()!!
        val code = Bitmap.createBitmap(modules.width, modules.height, Bitmap.Config.ARGB_8888)
        for (y in 0 until modules.height) for (x in 0 until modules.width) code.setPixel(x, y, if (modules[x, y]) dark else light)
        val photo = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(photo)
        canvas.drawColor(0xFF6F7F8F.toInt())
        canvas.drawRect(80f, 300f, 1120f, 1250f, Paint().apply { color = light })
        canvas.drawText("Platform 7", 200f, 400f, Paint().apply { color = dark; textSize = 60f })
        val matrix = Matrix()
        val w = modules.width.toFloat()
        val h = modules.height.toFloat()
        matrix.setPolyToPoly(floatArrayOf(0f, 0f, w, 0f, w, h, 0f, h), 0, quad, 0, 4)
        canvas.concat(matrix)
        canvas.drawBitmap(code, null, RectF(0f, 0f, w, h), Paint())

        // sensor noise and some defocus
        val random = Random(1)
        val pixels = IntArray(WIDTH * HEIGHT)
        photo.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT)
        val blurred = IntArray(pixels.size)
        for (y in 1 until HEIGHT - 1) for (x in 1 until WIDTH - 1) {
            var sum = 0
            for (dy in -1..1) for (dx in -1..1) sum += Color.green(pixels[(y + dy) * WIDTH + x + dx])
            val gray = (sum / 9 + random.nextGaussian() * 12).toInt().coerceIn(0, 255)
            blurred[y * WIDTH + x] = Color.rgb(gray, gray, gray)
        }
        photo.setPixels(blurred, 0, WIDTH, 0, 0, WIDTH, HEIGHT)
        return photo
    }

    private fun render(pass: PassImpl, photo: Bitmap, scale: Int = 1): Bitmap {
        val target = Bitmap.createBitmap(photo.width * scale, photo.height * scale, Bitmap.Config.ARGB_8888)
        PhotoWithCodeDrawable.of(pass, photo)!!.apply { setBounds(0, 0, target.width, target.height) }.draw(Canvas(target))
        return target
    }

    /** What a scanner at the gate would read. */
    private fun scan(bitmap: Bitmap): List<String?> =
        BarcodeReader(BarcodeReader.Options(tryHarder = true, tryRotate = true)).read(bitmap).map { it.text }

    private fun turned(photo: Bitmap, degrees: Float) =
        Bitmap.createBitmap(photo, 0, 0, photo.width, photo.height, Matrix().apply { setRotate(degrees) }, true)

    private fun checkRedrawn(photo: Bitmap, format: PassBarCodeFormat, message: String, name: String) {
        val found = findCodeInPhoto(photo)
        assertThat(found).describedAs(name).isNotNull
        assertThat(found!!.barCode.format).describedAs(name).isEqualTo(format)
        assertThat(found.barCode.message).describedAs(name).isEqualTo(message)

        val pass = PassImpl("photo").apply { barCode = found.barCode; codeCorners = found.corners }
        val redrawn = render(pass, photo)
        assertThat(scan(redrawn)).describedAs(name).containsExactly(message)
        // the surroundings are still the photo
        assertThat(redrawn.getPixel(20, 20)).isEqualTo(photo.getPixel(20, 20))
    }

    @Test
    fun everyFormatIsFoundWhereItIsAndRedrawn() {
        for ((format, message) in messages) {
            val photo = photograph(BarCode(format, message))
            checkRedrawn(photo, format, message, format.name)

            val corners = findCodeInPhoto(photo)!!.corners
            // Aztec and Data Matrix are drawn square whatever corner comes first
            if (format != AZTEC) quad(format).forEachIndexed { i, expected ->
                val actual = corners[i] * if (i % 2 == 0) WIDTH else HEIGHT
                assertThat(actual).describedAs("$format corner $i").isCloseTo(expected, within(20f))
            }
        }
    }

    @Test
    fun turnedPhotosWork() {
        for (format in listOf(QR_CODE, CODE_128, PDF_417, AZTEC, DATA_MATRIX, EAN_13)) {
            for (degrees in listOf(90f, 180f, 270f)) {
                val photo = turned(photograph(BarCode(format, messages[format])), degrees)
                checkRedrawn(photo, format, messages[format]!!, "$format-${degrees.toInt()}")
            }
        }
    }

    @Test
    fun aLightCodeOnADarkScreenIsRedrawnBlackOnWhite() {
        val photo = photograph(BarCode(QR_CODE, "dark mode"), dark = 0xFFE0E0E0.toInt(), light = 0xFF202020.toInt())
        checkRedrawn(photo, QR_CODE, "dark mode", "inverted")
    }

    @Test
    fun aTinyCodeIsSharpWhenZoomed() {
        val message = "tiny"
        val photo = photograph(BarCode(QR_CODE, message), floatArrayOf(500f, 700f, 584f, 700f, 584f, 784f, 500f, 784f))
        val found = findCodeInPhoto(photo)!!
        val pass = PassImpl("photo").apply { barCode = found.barCode; codeCorners = found.corners }
        assertThat(scan(render(pass, photo, 3))).containsExactly(message)
    }

    @Test
    fun binaryContentKeepsItsBytes() {
        val bytes = String(ByteArray(60) { (it * 37 + 129).toByte() }, Charsets.ISO_8859_1)
        for (format in listOf(QR_CODE, AZTEC)) {
            val found = findCodeInPhoto(photograph(BarCode(format, bytes).apply { encoding = "ISO-8859-1" }))!!
            assertThat(found.barCode.message).describedAs(format.name).isEqualTo(bytes)
            assertThat(found.barCode.encoding).describedAs(format.name).isEqualTo("ISO-8859-1")
        }
    }

    @Test
    fun textWithAccentsStaysReadable() {
        val message = "Žilina – Košice, vozeň č. 5"
        val found = findCodeInPhoto(photograph(BarCode(QR_CODE, message)))!!
        assertThat(found.barCode.message).isEqualTo(message)

        // the same without the marker that says it is UTF-8
        val raw = String(message.toByteArray(), Charsets.ISO_8859_1)
        val unmarked = findCodeInPhoto(photograph(BarCode(QR_CODE, raw).apply { encoding = "ISO-8859-1" }))!!
        assertThat(unmarked.barCode.message).isEqualTo(message)
        assertThat(unmarked.barCode.encoding).isNull()
    }

    @Test
    fun gs1CodesKeepTheirSeparators() {
        val message = "\u00f1" + "0104006381333931" + "10ABC" + "\u00f1" + "21X7"
        val found = findCodeInPhoto(photograph(BarCode(CODE_128, message)))!!
        assertThat(found.barCode.message).isEqualTo(message)
    }

    @Test
    fun aPictureWithoutCodeHasNone() {
        val photo = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(photo)
        canvas.drawColor(Color.WHITE)
        val paint = Paint().apply { textSize = 34f }
        val random = Random(7)
        for (line in 1..40) {
            canvas.drawText((1..60).map { "abcdefilmnorstuv IIll|||HHN 0123456789"[random.nextInt(38)] }.joinToString(""), 20f, line * 39f, paint)
        }
        assertThat(findCodeInPhoto(photo)).isNull()
    }
}
