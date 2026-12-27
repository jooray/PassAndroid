package org.ligi.passandroid.unittest

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.within
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.ligi.passandroid.App
import org.ligi.passandroid.functions.CameraPhoto
import org.ligi.passandroid.functions.readPhoto
import org.ligi.passandroid.model.InputStreamWithSource
import org.ligi.passandroid.model.PassStore
import org.ligi.passandroid.model.pass.BarCode
import org.ligi.passandroid.model.pass.PassBarCodeFormat
import org.ligi.passandroid.model.pass.PassImpl
import org.ligi.passandroid.ui.PhotoWithCodeDrawable
import org.ligi.passandroid.ui.UnzipPassController
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Everything but finding the code, which needs a device: see ThePhotoCode in androidTest. */
@RunWith(RobolectricTestRunner::class)
@Config(application = App::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThePhotoImport {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val store: PassStore = GlobalContext.get().get()

    @After
    fun tearDown() = stopKoin()

    private fun bitmap(width: Int, height: Int): Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    private fun jpeg(photo: Bitmap, orientation: Int = ExifInterface.ORIENTATION_NORMAL): File {
        val file = File(context.cacheDir, "photo.jpg")
        file.outputStream().use { photo.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        if (orientation != ExifInterface.ORIENTATION_NORMAL) {
            ExifInterface(file.path).apply { setAttribute(ExifInterface.TAG_ORIENTATION, "$orientation") }.saveAttributes()
        }
        return file
    }

    private fun import(file: File): PassImpl {
        var id: String? = null
        UnzipPassController.processInputStream(UnzipPassController.InputStreamUnzipControllerSpec(
                InputStreamWithSource("test", file.inputStream(), "Ticket"), context, store,
                object : UnzipPassController.SuccessCallback {
                    override fun call(uuid: String) { id = uuid }
                }, null))
        return reload(id!!)
    }

    /** As after a restart of the app. */
    private fun reload(id: String): PassImpl {
        (store.passMap as MutableMap).clear()
        return store.getPassbookForId(id) as PassImpl
    }

    @Test
    fun aPhotoWithoutCodeIsJustThePhoto() {
        val file = jpeg(bitmap(400, 300).apply { eraseColor(Color.GRAY) })
        val pass = import(file)
        assertThat(pass.description).isEqualTo("Ticket")
        assertThat(pass.barCode).isNull()
        assertThat(pass.codeCorners).isNull()
        // small upright pictures are kept as they came
        assertThat(File(store.getPathForID(pass.id), "strip.png").readBytes()).isEqualTo(file.readBytes())
    }

    @Test
    fun theCodeAndItsPlaceAreStoredWithThePass() {
        val pass = import(jpeg(bitmap(400, 300)))
        pass.barCode = BarCode(PassBarCodeFormat.AZTEC, "\u00ff\u0001").apply { encoding = "ISO-8859-1" }
        pass.codeCorners = listOf(.1f, .1f, .2f, .1f, .2f, .2f, .1f, .2f)
        store.save(pass)

        val restored = reload(pass.id)
        assertThat(restored.barCode!!.message).isEqualTo("\u00ff\u0001")
        assertThat(restored.barCode!!.encoding).isEqualTo("ISO-8859-1")
        assertThat(restored.codeCorners).isEqualTo(pass.codeCorners)
        assertThat(PhotoWithCodeDrawable.of(restored, store)).isNotNull
    }

    @Test
    fun aPhotoWithExifRotationIsStoredUpright() {
        // the camera was held upright: the top left of the scene is at the bottom left of the file
        val sideways = bitmap(300, 200)
        Canvas(sideways).drawRect(0f, 100f, 100f, 200f, Paint().apply { color = Color.WHITE })
        val stored = import(jpeg(sideways, ExifInterface.ORIENTATION_ROTATE_90)).getBitmap(store, "strip")!!
        assertThat(stored.width to stored.height).isEqualTo(200 to 300)
        assertThat(Color.red(stored.getPixel(10, 10))).isGreaterThan(200)
        assertThat(Color.red(stored.getPixel(190, 290))).isLessThan(50)
    }

    @Test
    fun hugePhotosAreStoredSmaller() {
        val photo = readPhoto(jpeg(bitmap(4000, 3000)))!!.bitmap
        assertThat(photo.width * photo.height).isLessThanOrEqualTo(6_500_000)
        assertThat(photo.width / photo.height.toFloat()).isCloseTo(4 / 3f, within(0.01f))
    }

    @Test
    fun whatIsNoPictureIsNotReadAsOne() {
        assertThat(readPhoto(File(context.cacheDir, "text").apply { writeText("%PDF") })).isNull()
    }

    @Test
    fun onlyAPictureThatWasTakenIsImported() {
        CameraPhoto.prepare(context)
        assertThat(CameraPhoto.taken(context)).isNull()

        val uri = CameraPhoto.prepare(context)
        File(context.cacheDir, "camera/${uri.lastPathSegment}").writeText("picture")
        assertThat(CameraPhoto.taken(context)).isEqualTo(uri)
        CameraPhoto.delete(context)
        assertThat(CameraPhoto.taken(context)).isNull()
    }
}
