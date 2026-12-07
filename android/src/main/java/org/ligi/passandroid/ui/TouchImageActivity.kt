package org.ligi.passandroid.ui

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.WindowManager
import android.widget.ImageView
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.AppCompatImageView

class TouchImageActivity : PassAndroidActivity() {

    private var scaleFactor = 1.0f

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

        val imageView = object : AppCompatImageView(this) {
            private val scaleDetector = ScaleGestureDetector(
                context,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        scaleFactor = (scaleFactor * detector.scaleFactor).coerceIn(1.0f, 5.0f)
                        scaleX = scaleFactor
                        scaleY = scaleFactor
                        return true
                    }
                }
            )

            override fun onTouchEvent(event: MotionEvent): Boolean {
                scaleDetector.onTouchEvent(event)
                return true
            }
        }.apply {
            setBackgroundColor(Color.WHITE)
            scaleType = ImageView.ScaleType.FIT_CENTER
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
