package org.ligi.passandroid.unittest

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.test.core.app.ApplicationProvider
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.ligi.passandroid.App
import org.ligi.passandroid.R
import org.ligi.passandroid.model.pass.BarCode
import org.ligi.passandroid.model.pass.PassBarCodeFormat
import org.ligi.passandroid.model.pass.PassImpl
import org.ligi.passandroid.ui.PhotoViewModes
import org.ligi.passandroid.ui.PhotoWithCodeDrawable
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = App::class)
class ThePhotoViewModes {

    private val context = ContextThemeWrapper(ApplicationProvider.getApplicationContext<Context>(), R.style.AppTheme)

    @After
    fun tearDown() = stopKoin()

    private fun page(layout: Int, pass: PassImpl, modes: PhotoViewModes = PhotoViewModes(GlobalContext.get().get())): View {
        val root = LayoutInflater.from(context).inflate(layout, null)
        root.findViewById<ImageView>(R.id.strip_img_view).setImageBitmap(Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888))
        modes.show(root, pass)
        return root
    }

    private val View.image get() = findViewById<ImageView>(R.id.strip_img_view)
    private val View.code get() = findViewById<View>(R.id.barcode_container)
    private val View.modes get() = findViewById<View>(R.id.photo_modes)

    private fun photoPass() = PassImpl("photo").apply {
        barCode = BarCode(PassBarCodeFormat.QR_CODE, "foo")
        codeCorners = listOf(.2f, .2f, .4f, .2f, .4f, .5f, .2f, .5f)
    }

    @Test
    fun aPhotoWithCodeHasThreeViews() {
        for (layout in listOf(R.layout.pass_view_extra_data, R.layout.pkpass_view_extra_data)) {
            val page = page(layout, photoPass())
            assertThat(page.modes.isVisible).isTrue
            assertThat(page.image.drawable).isInstanceOf(PhotoWithCodeDrawable::class.java)
            assertThat(page.code.isVisible).isFalse

            page.findViewById<View>(R.id.photo_mode_code).performClick()
            assertThat(page.image.isVisible).isFalse
            assertThat(page.code.isVisible).isTrue

            page.findViewById<View>(R.id.photo_mode_original).performClick()
            assertThat(page.image.isVisible).isTrue
            assertThat(page.image.drawable).isInstanceOf(BitmapDrawable::class.java)
            assertThat(page.code.isVisible).isFalse
        }
    }

    @Test
    fun theChosenViewStaysWhenThePageIsShownAgain() {
        val modes = PhotoViewModes(GlobalContext.get().get())
        page(R.layout.pass_view_extra_data, photoPass(), modes).findViewById<View>(R.id.photo_mode_code).performClick()
        assertThat(page(R.layout.pass_view_extra_data, photoPass(), modes).code.isVisible).isTrue
    }

    @Test
    fun aPhotoWithoutCodeIsJustThePhoto() {
        val page = page(R.layout.pass_view_extra_data, PassImpl("photo"))
        assertThat(page.modes.isVisible).isFalse
        assertThat(page.code.isVisible).isFalse
        assertThat(page.image.isVisible).isTrue
    }

    @Test
    fun otherPassesShowImageAndCodeAsBefore() {
        val page = page(R.layout.pass_view_extra_data, PassImpl("ticket").apply { barCode = BarCode(PassBarCodeFormat.QR_CODE, "foo") })
        assertThat(page.modes.isVisible).isFalse
        assertThat(page.code.isVisible).isTrue
        assertThat(page.image.isVisible).isTrue
    }
}
