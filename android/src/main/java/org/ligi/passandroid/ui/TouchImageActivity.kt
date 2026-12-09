package org.ligi.passandroid.ui

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.WindowManager
import androidx.appcompat.app.AppCompatDelegate

class TouchImageActivity : PassAndroidActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Light mode + full brightness for zooming into PDF/image tickets (#366)
        delegate.localNightMode = AppCompatDelegate.MODE_NIGHT_NO
        super.onCreate(savedInstanceState)

        val bitmap = intent.getStringExtra("IMAGE")?.let { imageFromExtra ->
            passStore.currentPass?.getBitmap(passStore, imageFromExtra)
        }

        if (bitmap == null) {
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
            setImageBitmap(bitmap)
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
}
