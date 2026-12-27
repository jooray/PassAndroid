package org.ligi.passandroid.ui

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.MenuItem
import android.view.WindowManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.graphics.drawable.toDrawable

class TouchImageActivity : PassAndroidActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Light mode + full brightness for zooming into PDF/image tickets (#366)
        delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_NO
        super.onCreate(savedInstanceState)

        val pass = passStore.currentPass
        val image: Drawable? = when (val name = intent.getStringExtra("IMAGE")) {
            null -> null
            PHOTO_WITH_CODE -> pass?.let { PhotoWithCodeDrawable.of(it, passStore) }
            else -> pass?.getBitmap(passStore, name)?.toDrawable(resources)
        }

        if (image == null) {
            finish()
            return
        }

        if (settings.isAutomaticLightEnabled()) {
            val params = window.attributes
            params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
            window.attributes = params
        }

        val imageView = ZoomableImageView(this).apply {
            setBackgroundColor(Color.WHITE)
            setImageDrawable(image)
        }

        setContentView(imageView)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        android.R.id.home -> {
            finish()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    companion object {
        /** Value of the IMAGE extra for the strip image with the code drawn over it. */
        const val PHOTO_WITH_CODE = "photo_with_code"
    }
}
